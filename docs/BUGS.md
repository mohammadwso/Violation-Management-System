# Bugs

- [x] Operator assignment race: two operators can claim the same violation (`ViolationService.assignViolations`), needs locking or a conditional update
- [x] GET /violations assigns violations as a side effect, move to `POST /violations/claim`
- [x] `GetViolationResponse` has no `id`
- [x] NPE in `GetViolationResponse.from` when a manual violation has no inspector
- [x] `POST /violations` returns 200 instead of 201 (`ApiResponse` always uses `HttpStatus.OK`, which overrides `@ResponseStatus`)
- [ ] Image keys scoped by source code, not source id
- [ ] `getViolations` fallback returns `findAll()` for any unknown role, no paging
- [x] `assignViolations` loads all unassigned rows, ignores status, queries twice
- [ ] `@Data` on entities: `toString` loads lazy relations; `ManualViolation` equals ignores the parent class
- [x] `createViolation`: wrong "region doesn't exist" message for violation type, duplicate type lookup, `RuntimeException` → 500 instead of 400

## Current assignment refactor (changelogs 030–034)

Compiles, but claim and accept are broken at runtime.

### Rule: what `current_assignment` points to

`current_assignment` is the violation's **latest** assignment, not only an open one.

- **Unassigned** (`NEW`): pointer is `NULL`.
- **Claimed** (`ASSIGNED`): pointer → open history row (`ended_at IS NULL`, `outcome IS NULL`).
- **Released** (back to `NEW`): history row ends with `RELEASED`, pointer is set to `NULL`.
- **Decided** (`APPROVED` / `REJECTED`): pointer **stays** on the history row, which ends with `outcome = DECIDED`. Don't null it.

So "pointer is set" doesn't mean "still open". Use the violation status (or `ended_at`) to tell whether an assignment is open.

### P0: claim / accept don't work

- [x] Unassigned lookup uses `findByCurrentAssignmentOperatorId(null)`: the inner join through `currentAssignment` drops violations with no assignment, so it always returns "No Unassigned Cases". Use `findFirstByCurrentAssignmentIsNullAndStatusIdOrderByViolationDateAsc(NEW)`
- [x] `acceptViolation` checks status `NEW`, but claiming sets `ASSIGNED`, so every accept is rejected
- [x] `acceptViolation` calls `updateAssignmentHistory(violation.getId(), ...)`: passes the violation id as a history id. Use `history.getId()`
- [x] `@Data` on `Violation` ↔ `ViolationAssignmentHistory`: `toString`/`equals`/`hashCode` recurse forever (StackOverflowError on `log.info(..., violation)`). Add `@ToString.Exclude` + `@EqualsAndHashCode.Exclude` on both relation fields

### P1: wrong data

- [x] `GetViolationResponse.assignedOperatorId` returns the history row id (`getCurrentAssignment().getId()`), should be `getCurrentAssignment().getOperator().getId()`
- [x] Releasing old violations in `assignViolations` closes history and nulls the pointer but leaves status `ASSIGNED`; set it back to `NEW` or they are never picked up again
- [x] `acceptViolation` isn't `@Transactional`
- [x] `decideViolation` doesn't set `decidedAt` (the pointer is meant to stay after `DECIDED`, see the rule above)
- [x] Operator `GET /violations` (`findByCurrentAssignmentOperatorId`) has no status filter, so it also returns violations the operator already decided. **Intended:** an operator can view the violations they processed. This works because the pointer stays on the history row after `DECIDED` (see the rule above); released or expired violations drop out of the list because their pointer is `NULL`
- [x] `Status.from` has no `EXPIRED` case → id `null` → NOT NULL violation on `status_id`
- [x] Ending an assignment (history row + pointer + status) is done differently in each caller; move it into one helper, e.g. `endCurrentAssignment(violation, outcome, newStatus, now)` used by release / accept / reject

### P2: cleanup

- [ ] Redundant `save()` calls on managed entities inside `@Transactional` (dirty checking handles them); only new entities need `save()`
- [ ] Dead `if (violation.getCurrentAssignment() != null)` block in claim (an unassigned violation has no current assignment)
- [x] Concurrent claim hits `ux_vah_one_open_per_violation` → `DataIntegrityViolationException` → 500; catch it and return a clear message
- [ ] `addNewAssignmentHistory` has an unused `statusCode` param; `getById` is deprecated (use `getReferenceById`)
- [x] `throw new RuntimeException("some error")` when there is no current assignment; use a proper exception
- [ ] Leftover commented-out code, unused `Status` import in `ViolationRepo`, duplicate "Currently Assigned Cases" log line
