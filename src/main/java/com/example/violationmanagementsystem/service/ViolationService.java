package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.dto.internal.ViolationDraft;
import com.example.violationmanagementsystem.dto.request.CreateViolationRequest;
import com.example.violationmanagementsystem.dto.request.DecideViolationRequest;
import com.example.violationmanagementsystem.dto.response.CreateViolationResponse;
import com.example.violationmanagementsystem.dto.response.GetViolationResponse;

import com.example.violationmanagementsystem.dto.response.ViolationImageResponse;
import com.example.violationmanagementsystem.entity.*;
import com.example.violationmanagementsystem.enums.Outcome;
import com.example.violationmanagementsystem.enums.SourceCode;
import com.example.violationmanagementsystem.enums.StatusCode;
import com.example.violationmanagementsystem.enums.UserRole;
import com.example.violationmanagementsystem.exception.*;
import com.example.violationmanagementsystem.repo.*;
import com.example.violationmanagementsystem.security.AuthUser;
import jakarta.validation.constraints.Null;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.ConnectException;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
public class ViolationService {

    @Autowired
    StorageService storageService;

    @Autowired
    RegionRepo regionRepo;

    @Autowired
    ViolationTypeRepo violationTypeRepo;

    @Autowired
    SourceRepo sourceRepo;

    @Autowired
    StatusRepo statusRepo;

    @Autowired
    ViolationRepo violationRepo;

    @Autowired
    ManualViolationRepo manualViolationRepo;

    @Autowired
    UserService userService;
    @Autowired
    ViolationAssignmentHistoryRepo assignmentHistoryRepo;

    public ViolationImageResponse storeImage(MultipartFile image, AuthUser userDetails) throws IOException {
        // A write (uploads a file): check the account against the DB, not just the token
        userService.requireActiveUser(userDetails);
        Source source = getSource(SourceCode.MANUAL);
        String key = storageService.createStagingKey(source.toSourceCode());
        boolean exists = this.storageService.exists(key);
        if (exists) {
            throw new ConflictException("image already exists");
        }
        String imageKey = this.storageService.upload(key, image, image.getSize(), image.getContentType());
        return new ViolationImageResponse(true, imageKey);
    }

    @Transactional
    public CreateViolationResponse createViolation(CreateViolationRequest request, AuthUser userDetails) {
        log.info("Request: {}", request);
        log.info("Inspector Notes: {}", request.inspectorNote());

        // ENUMS
        Region region = regionRepo.findById(request.regionId())
                .filter(Region::isActive)
                .orElseThrow(() -> new BadRequestException("region doesn't exist"));
        ViolationType violationType = violationTypeRepo.findById(request.violationTypeId())
                .filter(ViolationType::isActive)
                .orElseThrow(() -> new BadRequestException("violation type doesn't exist or is inactive"));
        Status status = Status.from(StatusCode.NEW);
        // use code or change violation table fk to use code
        Source source = sourceRepo.findByCode(SourceCode.MANUAL.name())
                .orElseThrow(() -> new InternalErrorException("manual source doesnt exists", ErrorCode.REFERENCE_DATA_MISSING));

        // A write: check the account against the DB, not just the token
        User user = userService.requireActiveUser(userDetails);

        // VIOLATION DATA CHECKING

        if (request.latitude() < 15.0 || request.latitude() > 33) {
            throw new BadRequestException("latitude out of KSA bounds");
        }
        if (request.longitude() < 33.0 || request.longitude() > 57) {
            throw new BadRequestException("longitude out of KSA bounds");
        }

        String stagingKey = request.violationImageKey();

        boolean exists = storageService.exists(stagingKey);
        if (!exists) {
            throw new BadRequestException("image doesn't exists");
        }
        if (!storageService.isStagingKey(stagingKey) || !storageService.isSameSourceKey(stagingKey, SourceCode.MANUAL)) {
            throw new BadRequestException("invalid image!");
        }

        // String plateNumber,
        // String violatorId,

        ManualViolation violation = new ManualViolation(
                request.latitude(),
                request.longitude(),
                request.plateNumber(),
                request.violatorId(),
                request.violationDate(),
                violationType,
                region,
                status,
                source,
                user
        );

        if (request.inspectorNote() != null) {
            ViolationNote violationNote = new ViolationNote();
            violationNote.setUser(user);
            violationNote.setViolationNote(request.inspectorNote());
            violation.addNote(violationNote);
        }

        String finalKey = storageService.promote(stagingKey, source.toSourceCode());
        registerImageCleanup(stagingKey, finalKey);
        violation.setViolationImageKey(finalKey);
        ManualViolation saved = manualViolationRepo.save(violation);

        return new CreateViolationResponse(true, saved.getId());
    }

    @Transactional
    public <T extends Violation> T create(ViolationDraft draft, T entity) {

        if (draft.latitude() < 15.0 || draft.latitude() > 33) {
            throw new BadRequestException("latitude out of KSA bounds");
        }
        if (draft.longitude() < 33.0 || draft.longitude() > 57) {
            throw new BadRequestException("longitude out of KSA bounds");
        }

        // ENUMS
        Region region = regionRepo.findByCode(draft.regionCode())
                .filter(Region::isActive)
                .orElseThrow(() -> new InternalErrorException("region doesn't exist"));

        ViolationType violationType = violationTypeRepo.findByCode((draft.violationTypeCode()))
                .filter(ViolationType::isActive)
                .orElseThrow(() -> new InternalErrorException("violation type doesn't exist or is inactive"));
        Status status = Status.from(StatusCode.NEW);

        Source source = sourceRepo.findByCode(draft.source().name())
                .orElseThrow(() -> new InternalErrorException("Source doesnt exists: " + draft.source().name(), ErrorCode.REFERENCE_DATA_MISSING));


        // User user = userService.requireActiveUser(userDetails); move this to the factory or an if statement

        // VIOLATION DATA CHECKING
        if (!storageService.exists(draft.stagedImageKey())) {
            throw new BadRequestException(String.format(
                    "The image provided does not exist, image: %s,",
                    draft.stagedImageKey()
            ));
        }

        if (!storageService.isStagingKey(draft.stagedImageKey())) {
            throw new BadRequestException(String.format(
                    "The image provided is not valid, image: %s,",
                    draft.stagedImageKey()
            ));
        }

        if (!storageService.isSameSourceKey(draft.stagedImageKey(), draft.source())) {
            throw new BadRequestException(String.format(
                    "The image provided does not match the source, image key: %s, key %s",
                    draft.stagedImageKey(),
                    draft.source().name()
            ));
        }

        String finalKey = storageService.promote(draft.stagedImageKey(), draft.source());

        entity = applyDraft(entity, draft, region, status, source, violationType, finalKey);
        registerImageCleanup(draft.stagedImageKey(), finalKey);
        violationRepo.save(entity);

        return entity;
    }

    private <T extends Violation> T applyDraft(
            T violation,
            ViolationDraft violationDraft,
            Region region,
            Status status,
            Source source,
            ViolationType violationType,
            String finalImageKey
    ) {

        violation.setViolationDate(violationDraft.violationDate());
        violation.setLatitude(violationDraft.latitude());
        violation.setLongitude(violationDraft.longitude());
        violation.setPlateNumber(violationDraft.plateNumber());
        violation.setViolatorId(violationDraft.violatorId());

        violation.setStatus(status);
        violation.setRegion(region);
        violation.setViolationType(violationType);
        violation.setSource(source);
        violation.setViolationImageKey(finalImageKey);

        return violation;
    }

    /**
     *
     * @deprecated public List<GetViolationResponse> getViolations(AuthUser userDetails) {
     * User user = getUser(userDetails);
     * String userRole = user.getRole().getCode();
     * <p>
     * if (userRole.equals(UserRole.INSPECTOR.name())) {
     * log.info("getViolations - Inspector branch ");
     * List<GetViolationResponse> response = manualViolationRepo.findByInspectorId(userDetails.id()).stream().map(GetViolationResponse::from).toList();
     * log.info("Current Inspector Id: {}", user.getId());
     * response.forEach(v -> log.info("Violation Inspector id: {}", v.inspectorId()));
     * log.info("user={} id={} role={}", userDetails.getUsername(), userDetails.id(), userRole);
     * return response;
     * }
     * if (userRole.equals(UserRole.OPERATOR.name())) {
     * log.info("getViolations - operator branch ");
     * return violationRepo.findByCurrentAssignmentOperatorId(userDetails.id()).stream().map(
     * GetViolationResponse::from
     * ).toList();
     * }
     * <p>
     * log.info("getViolations - default branch ");
     * return violationRepo.findAll().stream().map(GetViolationResponse::from).toList();
     * }
     */

    public Page<GetViolationResponse> getViolationsPageV2(AuthUser userDetails, Pageable page) {
        String userRole = userDetails.role();

        if (userRole.equals(UserRole.INSPECTOR.name())) {
            log.info("getViolationsV2 - Inspector branch");
            log.info("Current Inspector Id: {}", userDetails.id());
            return manualViolationRepo.findByInspectorId(userDetails.id(), page).map(GetViolationResponse::from);
        }
        if (userRole.equals(UserRole.OPERATOR.name())) {
            log.info("getViolationsV2 - operator branch ");
            return violationRepo.findByOperatorId(userDetails.id(), page).map(
                    GetViolationResponse::from
            );
        }

        log.info("getViolationsV2 - default branch ");
        return violationRepo.findAll(page).map(GetViolationResponse::from);
    }

    @Transactional
    public Long claimViolations(AuthUser userDetails) {
        // A write: check the account against the DB, not just the token
        return assignViolations(userService.requireActiveUser(userDetails));
    }

    private Long assignViolations(User operator) {
        Long operatorId = operator.getId();
        Instant newInstant = Instant.now();
        // Get Violations assigned to operator with status NEW
        List<Violation> violations = violationRepo.findByCurrentAssignmentOperatorIdAndStatusId(operatorId, Status.from(StatusCode.ASSIGNED).getId());
        log.info("Currently Assigned Cases: {}", violations.stream().count());
        log.info("Currently Assigned Cases: {}", violations);

        // Get Violations unassigned cases
        // Lock the next free row first (id only), then load it; the row stays locked until commit
        Optional<Violation> optionalViolation =
                violationRepo.lockNextClaimableId(Status.from(StatusCode.NEW).getId())
                        .flatMap(violationRepo::findById);
        if (optionalViolation.isEmpty()) {
            log.info("No Unassigned Cases");
            return -1L;
        }
        Violation violation = optionalViolation.get();
        // Assigning the violation
        if (violation.getCurrentAssignment() != null) {
            endAssignmentHistory(violation.getCurrentAssignment().getId(), Outcome.RELEASED, newInstant);
            violation.setCurrentAssignment(null);
            violationRepo.save(violation);
        }
        violation.setStatus(Status.from(StatusCode.ASSIGNED));

        Violation savedViolation = violationRepo.save(violation);
        ViolationAssignmentHistory history = addNewAssignmentHistory(savedViolation, operator, newInstant, StatusCode.ASSIGNED);
        savedViolation.setCurrentAssignment(history);
        Violation saved2Violation = violationRepo.save(savedViolation);

        // removing other violation assignment
        if (!violations.isEmpty()) {
            violations.forEach(oldViolation -> {
                ViolationAssignmentHistory assignmentHistory = oldViolation.getCurrentAssignment();
                endAssignmentHistory(assignmentHistory.getId(), Outcome.RELEASED, newInstant);
                oldViolation.setCurrentAssignment(null);
                oldViolation.setStatus(Status.from(StatusCode.NEW));
                violationRepo.save(oldViolation);
                /* Optional<ViolationAssignmentHistory> assignmentHistory = assignmentHistoryRepo.findByViolationIdAndOperatorIdAndOutcomeIsNull(oldViolation.getId(), operatorId);
                if (assignmentHistory.isPresent()) {
                    updateAssignmentHistory(assignmentHistory.get().getId(), StatusCode.NEW, newInstant);
                } else {
                    log.warn("Violation with id: {}, was assigned but no assignment history");
                }*/
            });
        }
        log.info("Violation Assigned Successfully ");
        return saved2Violation.getId();
    }

    public GetViolationResponse getViolation(AuthUser userDetails, Long violationId) {
        /**
         * NOTE: going with multiple queries for each case will make the result less
         * but going with one query will make the Exception more accurate
         * e.g. FORBIDDEN for violations existing but not `created by inspector` or `assigned to operator`
         */
        String userRole = userDetails.role();

        if (userRole.equals(UserRole.INSPECTOR.name())) {
            log.info("getViolations - Inspector branch ");
            log.info("violation ID: {}", violationId);
            log.info("USERID: {}", userDetails.id());
            Violation violation = manualViolationRepo.findByIdAndInspectorId(violationId, userDetails.id()).orElseThrow(() -> new NotFoundException("Violation Not Found", ErrorCode.VIOLATION_NOT_FOUND));
            GetViolationResponse response = GetViolationResponse.from(violation);
            return response;
        }
        if (userRole.equals(UserRole.OPERATOR.name())) {
            log.info("getViolations - operator branch ");
            Violation violation = violationRepo.findByIdAndCurrentAssignmentOperatorId(violationId, userDetails.id()).orElseThrow(() -> new NotFoundException("Violation Not Found", ErrorCode.VIOLATION_NOT_FOUND));
            ;
            return GetViolationResponse.from(violation);
        }

        log.info("getViolations - default branch ");
        Violation violation = violationRepo.findById(violationId)
                .orElseThrow(() -> new NotFoundException("Violation Not Found", ErrorCode.VIOLATION_NOT_FOUND));
        return GetViolationResponse.from(violation);
    }

    public Violation getViolation(Long violationId) {
        return violationRepo.findById(violationId).orElseThrow(() -> new NotFoundException("Violation Not Found!", ErrorCode.VIOLATION_NOT_FOUND));

    }

    @Transactional
    public Null decideViolation(Long id, AuthUser userDetails, boolean approved, DecideViolationRequest operatorNotes) {
        // Setting Data
        Violation violation = getViolation(id);
        // A write: check the account against the DB, not just the token
        User user = userService.requireActiveUser(userDetails);
        String roleCode = user.getRole().getCode();
        Instant instant = Instant.now();

        log.info("Violation: {}", violation);

        // Validations

        if (!UserRole.OPERATOR.name().equals(roleCode)) {
            log.error("User Role: {}, Processing violation allowed only for: {}", roleCode, UserRole.OPERATOR.name());
            throw new ForbiddenException("You don't have the privilege to process violations");
        }
        ViolationAssignmentHistory history = violation.getCurrentAssignment();
        if (history == null) {
            if (violation.getStatus().getCode().equals(Status.from(StatusCode.ASSIGNED).getCode())) {
                throw new ConflictException("violation isn't assigned to you");
            } else {
                throw new ConflictException("violation isn't available for processing");
            }
        }

        User assignedOperator = history.getOperator();

        if (assignedOperator == null || !Objects.equals(assignedOperator.getId(), user.getId())) {
            log.warn("User {} tried to process violation {} assigned to {}",
                    user.getId(),
                    violation.getId(),
                    assignedOperator != null ? assignedOperator.getId() : null
            );
            throw new ForbiddenException("This violation is not assigned to you");
        }
        if (!StatusCode.ASSIGNED.name().equals(violation.getStatus().getCode())) {
            throw new ConflictException("Violation isn't available for processing");
        }

        Status decision = getStatus(approved ? StatusCode.APPROVED : StatusCode.REJECTED);

        // updating
        violation.setStatus(decision);
        violation.setDecidedAt(Date.from(instant));

        if (operatorNotes != null && operatorNotes.operatorNotes() != null) {
            ViolationNote violationNote = new ViolationNote();
            violationNote.setUser(user);
            violationNote.setViolationNote(operatorNotes.operatorNotes());
            violation.addNote(violationNote);
        }

        violationRepo.save(violation);
        endAssignmentHistory(history.getId(), Outcome.DECIDED, instant);
        return null;
    }

    public ViolationAssignmentHistory addNewAssignmentHistory(Violation v, User user, Instant instant, StatusCode statusCode) {
        ViolationAssignmentHistory history = new ViolationAssignmentHistory();
        history.setViolation(v);
        history.setOperator(user);
        history.setAssignedAt(instant);
        return assignmentHistoryRepo.save(history);
    }

    public void endAssignmentHistory(Long id, Outcome outcome, Instant instant) {
        ViolationAssignmentHistory history = assignmentHistoryRepo.getById(id);
        history.setEndedAt(instant);
        history.setOutcome(outcome.name());
        assignmentHistoryRepo.save(history);
    }

    private Source getSource(SourceCode sourceCode) {
        return sourceRepo.findByCode(sourceCode.name()).
                orElseThrow(() -> new InternalErrorException("Reference data missing, " + sourceCode, ErrorCode.REFERENCE_DATA_MISSING));
    }

    private Status getStatus(StatusCode statusCode) {
        return statusRepo.findByCode(statusCode.name())
                .orElseThrow(() -> new InternalErrorException("new status not found status not found, " + statusCode, ErrorCode.REFERENCE_DATA_MISSING));
    }


    private void registerImageCleanup(String stagingKey, String finalKey) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                switch (status) {
                    case STATUS_COMMITTED -> deleteQuietly(stagingKey, "staging");
                    case STATUS_ROLLED_BACK -> deleteQuietly(finalKey, "orphaned promoted");
                    default -> log.warn("Transaction outcome unknown, keeping images {} and {}", stagingKey, finalKey);
                }
            }
        });
    }

    private void deleteQuietly(String key, String what) {
        try {
            storageService.delete(key);
            log.info("Deleted {} image {}", what, key);
        } catch (Exception e) {
            // the DB outcome is already final; a failed cleanup must not change the response
            log.warn("Couldn't delete {} image {}", what, key, e);
        }
    }

    @Transactional
    public void releaseAssignedViolations() {
        Instant currentInstant = Instant.now();
        Instant cutOff = currentInstant.minusSeconds(6 * 60 * 60);

        List<Violation> violationList = violationRepo
                .findByStatusIdAndAssignedAtBefore(
                        Status.from(StatusCode.ASSIGNED).getId(),
                        cutOff
                );
        log.info("Releasing Violation List Length: {}", String.valueOf(violationList.size()));

        violationList.forEach(
                violation -> {
                    releaseViolationAssignment(violation, currentInstant, Outcome.EXPIRED.name());
                }
        );
    }

    private void releaseViolationAssignment(Violation violation, Instant instant, String outcome) {
        ViolationAssignmentHistory history = violation.getCurrentAssignment();
        history.setEndedAt(instant);
        history.setOutcome(outcome);
        violation.setStatus(Status.from(StatusCode.NEW));
        violation.setCurrentAssignment(null);
        violationRepo.save(violation);
        assignmentHistoryRepo.save(history);
    }

    @Transactional
    public void releaseExpiredViolations() {
        Instant currentInstant = Instant.now();
        Date cutOff = Date.from(currentInstant.minusSeconds(10 * 24 * 60 * 60));

        List<Violation> violationList = violationRepo
                .findByStatusIdInAndDecidedAtIsNullAndCreatedAtBefore(
                        List.of(Status.from(StatusCode.NEW).getId(), Status.from(StatusCode.ASSIGNED).getId()),
                        cutOff
                );
        log.info("Expired Violation List Length: {}", String.valueOf(violationList.size()));
        violationList.forEach(
                violation -> {
                    expireViolation(violation, currentInstant);
                }
        );
    }

    private void expireViolation(Violation violation, Instant instant) {
        if (violation.getCurrentAssignment() != null) {
            releaseViolationAssignment(violation, instant, Outcome.EXPIRED.name());
        }
        violation.setDecidedAt(Date.from(instant));
        violation.setStatus(Status.from(StatusCode.EXPIRED));
        violationRepo.save(violation);
    }

}
