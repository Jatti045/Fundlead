# Backend workflows and module facades

Originating request: adopt the supplied use case realization model throughout fintech-api. The workflow coordinates use cases when needed. Use cases call facades that hide module repositories, factories and entities. Audit the backend and make the necessary structural changes, using judgment about where the layers add value.

Type: refactor

## Requirements

- Use the controller, workflow, use case and module facade roles consistently, starting with the misnamed user facade.
- Define the convention for existing code and future growth. Keep cohesive existing ports and single-operation boundaries where they already perform the requested roles.
- Preserve API responses, authorization, installed-client compatibility and transaction behavior. Keep the legacy architecture baseline visible.

## Acceptance criteria

- AC-1. Accounts exposes a workflow above its use cases and a credential facade below the password change use case. Rotation, revocation and recovery challenge cleanup retain the same transaction and owner lock.
- AC-2. Historical categorization separates the transaction entry point from the module facade. Ledger import review identifies the workflow that coordinates user-selected review and transaction edits.
- AC-3. The repository documents the backend inventory and the decision about where workflows and facades belong. Architecture checks reject direct workflow-to-persistence and entry-point-to-internal-port dependencies, with counterexamples.
- AC-4. Relevant architecture, unit, HTTP and database checks are run where available, and any remaining legacy boundaries or verification limits are recorded.

## Design and implementation

Comprehensive architecture review and implementation. Base is `7a9aab5`, the latest locally available `origin/main` when work began. Development is isolated on `refactor/backend-workflows` in a separate local checkout because the original Git metadata is read-only in the session. The original working tree has unrelated mobile and release notes changes, and formatting changes in the Accounts service.

- AC-1. `UserWorkflow` owns propagation and delegates to `ChangePassword` and the existing account operations. `AccountCredentialsFacade` exposes the lock and rotation contract. The JPA adapter uses the same queries for the credential hash and version, the atomic native update, and reset challenge deletion. The HTTP mapper retains the existing error codes and response bodies.
- AC-2. The historical categorization workflow starts the existing transaction before the use case opens the facade's owner-scoped journal. The HTTP adapter translates the stale-preview rejection to 409. Ledger import coordinates the review use case and existing transaction edits through the same outer transaction.
- AC-3. [Backend workflows and module facades](../architecture/backend-workflows.md) records the audit and the phase boundary. The most consequential remaining debt is direct cross-module persistence in account deletion, categorization, ledger and budgeting. Existing banking and reporting API contracts remain examples of focused module boundaries. The architecture baseline has no added exceptions.

## Verification

- AC-1 to AC-4. The working tree passed 516 Java 17 tests including the architecture gate, workflow/facade counterexamples, credential use case tests, the revoked-session HTTP contract and historical apply unit tests. All integration test sources compiled.
- The Java formatter, diff whitespace check and Gitleaks scan of the change passed.
- A broader test selection reached three database-dependent classes outside the integration package and encountered PostgreSQL connection refusal. The Docker daemon was unavailable and local PostgreSQL could not allocate shared memory in the sandbox during the earlier disposable database attempt. The focused PostgreSQL and Redis integration suites for account concurrency, categorization, ledger import, banking revocation and financial cache require a working disposable environment.

## Risks, rollout and rollback

The public HTTP endpoints require no client rollout or schema change. Rollback is a source change. Verify PostgreSQL atomicity and Redis invalidation before integration because compilation and mock tests do not establish runtime transaction behavior.

## Independent review and disposition

The independent review of `34c2797` against `7a9aab5` found two AC-3 gaps:

- PR87-01 (medium, merge blocker). The architecture policy accepted a controller and a workflow calling the constructor-injected ledger storage port nested in `ApplyImportReview`. It also accepted a workflow using JDBC through `DataSource`. Close these gaps and retain support for workflows that supply a use case's execution callback.
- PR87-02 (low). The existing component naming guide still calls the removed operation wrappers facades. Align it with the new role definitions.

The reviewer verified 46 focused Java 17 tests, formatting, whitespace, secret scanning and change-record validation. [Engineering verification](https://github.com/Jatti045/Fundlead/actions/runs/49200490221) passed all four jobs for that candidate, including PostgreSQL and Redis integration verification. The user authorized remediation on PR #87 and integration after fresh verification and review.

The reviewer-authored follow-up recognizes standard JDBC types and constructor-injected interfaces nested in the owning use case. It uses the use case's constructor to distinguish a storage dependency from an execution callback. The component naming guide now uses the workflow and module facade roles. The legacy architecture baseline was unchanged.

Both new regression tests failed against the previous policy. With the fix, all 48 focused Java 17 tests passed, including the positive execution-callback case, both architecture suites, the account use cases, the revoked-session HTTP contract and historical apply. The change-record validator, Java formatter, whitespace check and Gitleaks scan passed.

A fresh independent reviewer inspected code revision `fc920eb72d565c1af2a7e9967a1ff6fcae95014b` against base `7a9aab57b85cdc7d54bcc1141f334c0a0ccc656b` and merge candidate `27c42612c47aa8d5a1df208563f954723aba8002` in a separate checkout. The reviewer independently ran the 48 focused Java 17 tests successfully, closed PR87-01 and PR87-02, and found no remaining code blockers. The existing mixed ledger and account-deletion boundaries remain documented in the inventory. This follow-up records the review. Integration is authorized once the final candidate passes its required checks.

[Engineering verification for the reviewed code revision](https://github.com/Jatti045/Fundlead/actions/runs/49201559704) records the PostgreSQL and Redis backend suite, client verification, release-image rehearsal and change-record check.
