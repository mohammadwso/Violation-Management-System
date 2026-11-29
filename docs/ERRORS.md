# Errors

Every error is returned as an RFC 9457 `ProblemDetail`, built in `GlobalExceptionHandler.buildProblemDetail`.

## Response format

```json
{
  "type": "https://vms.example.com/errors/violation-not-found",
  "title": "Not Found",
  "status": 404,
  "detail": "Violation 42 not found",
  "instance": "/violations/42",
  "errorCode": "VIOLATION_NOT_FOUND",
  "traceId": "…",
  "timeStamp": "2026-11-29T10:15:30Z",
  "fieldErrors": null
}
```

- `type` is built from `errorCode` (lowercase, `_` → `-`).
- `fieldErrors` is filled only for `VALIDATION_FAILED` (`field → message`).
- Clients should branch on `errorCode`, not on `detail` (the message text can change).

## Rules

- **4xx**: the client can fix it (bad input, wrong id, no permission, wrong state).
- **5xx**: only for known server-side failures (listed below) or uncovered edge cases.
- One exception class per HTTP status; the specific `errorCode` is passed to the constructor, with a generic default.
- `errorCode` should say more than the status (`VIOLATION_NOT_FOUND`, not `NOT_FOUND`).

## Error codes

| errorCode | Status | Exception | When |
|---|---|---|---|
| `VALIDATION_FAILED` | 400 `BAD_REQUEST` | `MethodArgumentNotValidException` (Spring) | Request body fails Bean Validation (`@NotNull`, `@PastOrPresent`, …) |
| `BAD_REQUEST` | 400 `BAD_REQUEST` | `BadRequestException` | Input fails a business rule: coordinates outside the country, inactive region or violation type, image key not in `staging/` |
| — (Spring default body) | 400 `BAD_REQUEST` | `MethodArgumentTypeMismatchException` (Spring) | Path variable has the wrong type, e.g. `/violations/abc` |
| `UNAUTHORIZED` | 401 `UNAUTHORIZED` | `UnauthorizedException` | Valid token, but the user no longer exists in the DB |
| `FORBIDDEN` | 403 `FORBIDDEN` | `ForbiddenException` | Wrong role, or the violation is assigned to another operator |
| `RESOURCE_NOT_FOUND` | 404 `NOT_FOUND` | `NotFoundException` (default code) | Generic "not found" |
| `VIOLATION_NOT_FOUND` | 404 `NOT_FOUND` | `NotFoundException` | Violation doesn't exist, or isn't visible to this user (inspector: not theirs; operator: not assigned to them) |
| `DATA_CONFLICT` | 409 `CONFLICT` | `ConflictException` | Violation is in the wrong state for the action (e.g. deciding one that isn't `ASSIGNED`), staging image key collision |

## Known 500s

These should never happen in normal operation. Each one is a defensive check on data that Liquibase guarantees, so seeing one means the environment is broken, not the request.

The response `detail` stays generic ("Internal error"); the real cause goes to the log with the `traceId`.

| errorCode | Status | Exception | When | Cause / fix |
|---|---|---|---|---|
| `REFERENCE_DATA_MISSING` | 500 `INTERNAL_SERVER_ERROR` | `InternalErrorException` | A seeded reference row is missing: `MANUAL` source, or a status (`NEW`, `ASSIGNED`, `APPROVED`, `REJECTED`, `EXPIRED`) | Seed data broken. Check `ref_source` / `ref_status` and re-run the Liquibase changelogs (016–022, 030) |

### Unknown 500s

Anything not listed above (`NullPointerException`, `NoSuchElementException`, DB errors, …) is an uncovered edge case. Find it in the log by `traceId`, then either fix the bug or add a row to one of the tables above.

## Codes in `ErrorCode` to clean up

| errorCode | Note |
|---|---|
| `NOT_FOUND` | Duplicate of `RESOURCE_NOT_FOUND`; remove once nothing uses it |
| `EXTERNAL_SERVICE_ERROR` | Not used yet. Candidate for storage (S3/MinIO) failures, usually 502 `BAD_GATEWAY` or 503 `SERVICE_UNAVAILABLE` |
| `RESPONSE_STATUS_ERROR` | Not used; meaning unclear. Remove or document |
| `INTERNAL_SERVER_ERROR` | Not used; could be the code for the catch-all handler of unknown 500s |
