# Financial period validation

Issue or originating request: Reject invalid financial reporting periods; minimal fix on a new branch.
Type: fix

## Requirements
Preserve current UTC month when both parameters are absent. Reject malformed, out-of-range or incomplete periods. No unrelated refactoring.

## Acceptance criteria
- AC-1: Both omitted resolve to current UTC month.
- AC-2: Invalid or incomplete periods return HTTP 400.
- AC-3: Valid zero-based periods remain unchanged.

## Design and implementation
Implementation and architecture review (level 3, public contract): keep validation at the existing HTTP adapter boundary; no persistence, ownership or financial calculation changes. Preserve existing parsing and UTC convention.

## Verification
Pending execution; regression coverage planned.

## Risks, rollout and rollback
Clients relying on invalid input fallback will now receive 400. Revert branch commits to roll back.

## Independent review and disposition
Pending.
