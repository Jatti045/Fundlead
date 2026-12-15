# Remove unused client and API code

Originating request from the maintainer, following the unused code inspection.
Type: refactor

## Requirements

Remove the 16 identified client exports and three backend types, clean up their legacy entries and correct the documentation.

## Acceptance criteria

- AC-1. Remove the identified declarations and their orphaned dependencies without changing active client behavior.
- AC-2. Remove the unused response records and category enum with their architecture exceptions. Preserve HTTP contracts and storage.
- AC-3. Describe shared settings accurately and document the existing 80% modal height.

## Design and implementation

Implementation and level 2 architecture review found no callers on main at 95fddd8. Removed unused settings, selectors, helpers, a fixture, an orphaned error formatter and type import. Removed AuthErrorResponse, CurrentUserResponse and TransactionCategory along with their three legacy entries. The current user endpoint uses UserDataResponse and transaction categories remain strings. Historical audit snapshots remain intact.

## Verification

Local change against 95fddd8 before commit.

- AC-1 and AC-2. No remaining references in either project. All 700 client tests passed across 72 suites with Watchman disabled. Client lint, TypeScript and secret checks passed after dependency setup completed. All 32 Java 17 architecture and policy tests passed. Full backend integration suite not run.
- AC-3. Diff inspection confirmed the 0.8 multiplier is unchanged and removed the stale overspend documentation.

## Risks, rollout and rollback

No changes to financial calculations in use, authorization, schema or wire formats. Revert this commit if an external consumer requires the removed types.

## Independent review and disposition

Pending independent review and CI.
