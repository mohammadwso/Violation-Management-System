package com.example.violationmanagementsystem.repo;

import com.example.violationmanagementsystem.entity.Violation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ViolationRepo extends JpaRepository<Violation, Long> {

    @Override
    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
    Optional<Violation> findById(Long id);


    @EntityGraph(attributePaths = {"currentAssignment", "violationType"})
    Page<Violation> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "violationType",
            "currentAssignment", "currentAssignment.operator",
            "violationNotes", "violationNotes.user"
    })
    Optional<Violation> findWithDetailsById(Long id);

//    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
//    List<Violation> findByAssignedOperatorId(Long id);

//    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
//    Optional<Violation> findByIdAndAssignedOperatorId(Long id, Long assignedOperatorId);

    //    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
//    List<Violation> findByAssignedOperatorIdAndStatusId(Long id, Long StatusId);
    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
    List<Violation> findByCurrentAssignmentOperatorIdAndStatusId(Long id, Long StatusId);

    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
    List<Violation> findByCurrentAssignmentOperatorId(Long id);

    @EntityGraph(attributePaths = {"violationNotes", "violationNotes.user", "violationNotes.user.role"})
    Optional<Violation> findByIdAndCurrentAssignmentOperatorId(Long id, Long assignedOperatorId);

    /**
     * Picks and locks the next claimable violation, skipping rows other claimers hold.
     * Native and id-only on purpose: with JOINED inheritance a JPA lock puts READPAST on
     * violations_manual too, which can drop the subclass row and break entity loading.
     * Must run inside a transaction; load the entity with findById afterwards.
     * Uses ix_violations_claim_queue (changelog 035) so only one row is locked.
     */
    @Query(value = """
            SELECT TOP 1 id FROM violations WITH (UPDLOCK, ROWLOCK, READPAST)
            WHERE current_assignment_id IS NULL AND status_id = :statusId
            ORDER BY updated_at
            """, nativeQuery = true)
    Optional<Long> lockNextClaimableId(@Param("statusId") Long statusId);

    @Query("""
            SELECT v FROM Violation v
            JOIN FETCH v.currentAssignment ca
            WHERE v.status.id = :statusId
              AND ca.violation = v
              AND ca.assignedAt < :assignedAt
            """)
    List<Violation> findByStatusIdAndAssignedAtBefore(@Param("statusId") Long statusId,
                                                      @Param("assignedAt") Instant assignedAt);

    @EntityGraph(attributePaths = "currentAssignment")
    List<Violation> findByStatusIdInAndDecidedAtIsNullAndCreatedAtBefore(List<Long> statusIds, Date createdAt);

    @Query("""
        SELECT v from Violation v
        JOIN FETCH v.currentAssignment ca
        where ca.operator.id = :userId
        """)
    Page<Violation> findByOperatorId(Long userId, Pageable pageable);

}
