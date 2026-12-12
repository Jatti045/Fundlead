# Characterize account deletion and transaction receipts

Issue or originating request: #51
Type: documentation and test

## Requirements

Trace retry lifetime, receipt contents, growth and deletion on current main. Document an approved replay and retention contract before expiring data. Any expiry implementation must cover retries, conflicts, deleted transactions, account deletion and the retention boundary.

## Acceptance criteria

- AC-1 Verify that account deletion purges a committed receipt, including when the ledger transaction was already deleted.
- AC-2 Preserve the existing retry behavior while a retention decision is pending.

## Design and implementation

Implementation and detailed architecture review apply. [The prior assessment](audit-policy.md#receipt-lifetime-51-decision-requested) records the client retry scope, synthetic growth estimate and possible expiry behavior. On the current main baseline, V29 scopes snapshots to the owner and deletes them with the account. The transaction deletion path leaves the snapshot available to retries. The new test exercises both lifetimes in one committed HTTP flow.

## Verification

The existing synthetic comparison script passed. The committed HTTP flow is covered by the backend verification job. Local full verification is pending CI.

## Independent review and disposition

Pending independent review and a retention policy decision.
