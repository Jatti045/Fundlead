# Authentication boundaries

Originating request from maintainer, refactor the AuthController flow and open a PR.

## Requirements
Separate HTTP translation, authentication, recovery, quota storage and notification delivery. Expose income through its owning API. Keep existing Google binding policy unchanged.

## Acceptance criteria
- AC-1 Preserve login, signup, Google and current profile responses, UTC income and session behavior.
- AC-2 Preserve rate windows, generic responses, attempt commits, after-commit mail and atomic reset.
- AC-3 Enforce application boundaries and retire resolved legacy exceptions.

## Design and implementation

Implementation and Level 3 architecture review against 614eabb. See [workflow conventions](../architecture/backend-workflows.md). The web adapter maps results after each transaction returns. Using a rejection result for a wrong code keeps the failure counter durable without making HTTP errors control rollback. Quota decisions use their own transaction before recovery. The existing locked account adapter still rotates credentials and consumes challenges together. Google verification precedes the account transaction. Profile income uses the same baseline and ledger queries through an owner-scoped API.

## Verification

On the feature tree before commit, 83 Java 17 tests passed with zero skips. AC-1 covers authentication, identity verification, controller security and income profile tests. AC-2 covers recovery unit tests including wrong attempts, verification without consumption, cooldown, reset and delivery ordering. AC-3 covers ArchitectureTest and ArchitecturePolicyTest with 60 legacy exception lines removed. Database and Redis verification awaits CI because Docker was unavailable and local PostgreSQL shared memory setup was denied.

## Risks, rollout and rollback

No migration or client update. Check real transaction commits, quota races, email dispatch and session revocation in CI before merging. Revert the change to roll back. Existing Google subject enrollment remains deferred.

## Independent review and disposition

Pending independent review of the published revision and human integration approval.
