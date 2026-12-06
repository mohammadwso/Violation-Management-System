# TODO

## In progress

- [x] Violation processing

## Next

### Error handling (leftovers, see `docs/ERRORS.md`)

- [x] 🔴 `GlobalExceptionHandler.handleInternalError` / `handleUnAuthorized` take a `NotFoundException ex` parameter.
  Spring can't bind an `InternalErrorException` / `UnauthorizedException` to it, so the handler fails and the request
  ends as a default 500 (a 401 becomes a 500). Change the parameter types
- [ ] Handlers hardcode the errorCode (`ErrorCode.NOT_FOUND`, `BAD_REQUEST`, …); use `ex.getErrorCode()` so
  `VIOLATION_NOT_FOUND` reaches the client. Better: one `@ExceptionHandler(AppException.class)` using `ex.getStatus()` +
  `ex.getErrorCode()` instead of one per class
- [ ] Known 500s: return a generic "Internal error" `detail` to the client, keep the real message in the log
- [x] `getViolation(Long)` (used by accept / reject) still calls `findById(...).get()` → 500 on a missing id; use
  `orElseThrow(NotFoundException, VIOLATION_NOT_FOUND)`
- [ ] `createViolation` still looks up the `MANUAL` source with `sourceRepo` + `BadRequestException`; use
  `getSource(SourceCode.MANUAL)`
- [x] `decideViolation`: "Violation Can't be processed" (wrong state) is `ForbiddenException`, should be
  `ConflictException` (409)
- [x] `storeImage`: staging key collision is `BadRequestException`, should be `ConflictException`; remove the outdated
  `// TODO: check if an object with this key already exists`
- [ ] Better messages for `REFERENCE_DATA_MISSING`: `getSource` says `"error"`, `getStatus` says
  `"new status not found status not found"`; include which code is missing
- [ ] `NotFoundException` default code is `ErrorCode.NOT_FOUND`; switch to `RESOURCE_NOT_FOUND` and delete `NOT_FOUND`
- [ ] `ErrorCode`: remove the wrong `// Generic` comments on `VIOLATION_NOT_FOUND` and `REFERENCE_DATA_MISSING`
- [x] `ApiResponse` always returns 200: add a status parameter so `POST /violations` and `POST /violations/images`
  return 201; remove `@ResponseStatus(CREATED)` from `GET /violations`
- [x] Remove the `violationDate.after(new Date())` check (duplicates `@PastOrPresent` on the DTO)
- [ ] Unused imports in exception classes (`ResponseStatus`, `ErrorResponse`)
- [ ] ❓ `ErrorCode` as an enum (optionally holding its `HttpStatus`) so only known codes can be passed

### Infrastructure

- [x] ❓ Fix the AWS SDK dependency in `pom.xml`: `software.amazon.awssdk:bom` is in `groupId` (needs more explanation)
- [ ] Add Kafka (KRaft, single broker) and `kafbat/kafka-ui` to `docker-compose.yml`
- [ ] Add `spring-kafka` to `pom.xml`
- [ ] Add a ports table to the README (API 12000/12100, SQL 12001, MinIO 12003/12004, Kafka, Kafka UI)

### Storage

- [x] `storage.s3.*` properties per profile (local / docker) + a `@ConfigurationProperties` record
- [x] S3 config: `S3Client` bean with endpoint override, path-style access, checksum `WHEN_REQUIRED`
- [x] `StorageService` interface + `S3StorageService` (upload to `staging/`, promote to `violations/`)
- [ ] `S3StorageService`: stream uploads instead of `getBytes()`, implement `download` and `delete`
- [ ] Raise multipart limits (`max-file-size`, `max-request-size`) for 4K images
- [ ] `POST /violations/images`: check the real image type from its first bytes and the size, return `{ imageKey }`

### Database

- [ ] Liquibase: `violation_images` table (`violation_id`, `image_key` unique, `image_type`, `sha256`, `created_at`)
- [ ] Liquibase: drop `violation_image_key` from `violations`

### Creating violations

- [ ] `ViolationService`: shared private `create(...)` + `createFromInspector` / `createFromCctv` / `createFromVim`
- [ ] Idempotency: insert, catch `DataIntegrityViolationException` on `image_key`, return or skip the existing violation
- [x] Check that image keys belong to the same source and are still in `staging/`
- [x] Inspector endpoint `POST /violations` → 201
- [ ] Ingest endpoint `POST /violations/ingest` → publish to `violation.detected` (key = `sourceId`) → 202
- [ ] Kafka listener + `DefaultErrorHandler` with retries + dead-letter topic (`violation.detected.DLT`)

### Reading

- [ ] `GET /violations/{id}/images/{imageId}`: stream the image through the API

### Cross-cutting

- [ ] Wrap all responses: success in `ApiResponse`, errors in `ErrorResponse` (every endpoint + exception handler)
- [ ] Logging AOP: aspect that logs method calls (args, result/exception, duration) for controllers/services

### Learning topics

- [ ] Logger
- [ ] Excel and PDF reports
- [ ] Entity auditing
- [ ] Custom validators
- [ ] Swagger
- [ ] RestTemplate
- [ ] RabbitMQ: producing and consuming
- [ ] RabbitMQ vs Kafka: correct use cases

### Cleanup

- [ ] Move secrets (DB password, JWT secret, MinIO keys) out of committed properties into `.env` or environment
  variables
- [ ] README: users table, running commands

## Ideas / later

- [ ] `GET /violations/ingest/{eventId}`: let machine clients check processing status
- [ ] ⏳ Move `login` from `UserService` into an `AuthService`

## Done

- [x] ADRs 0001–0003 accepted (image upload, Kafka ingestion, violation service design)
- [x] MinIO in docker-compose (`pgsty/minio`): one `violations` bucket with `staging/` and `violations/` prefixes, plus
  a 1-day cleanup rule on `staging/`
- [x] Violation detail tables, remove remarks
- [x] Tables setup
- [x] Exception handling
- [x] Seed main roles, add user endpoint
- [x] Fix `@PreAuthorize`
