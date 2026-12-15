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

### Retention decision for review

Rechecked main at ee060d6 with level 3 architecture review. The mobile draft key lives in memory and is cleared on success or dismissal. That client behavior supplies no guaranteed upper limit for HTTP replay. The server locks the owner, compares the normalized request fingerprint and returns the stored creation response for a match. V29 keys receipts by owner and submission UUID. A transaction deletion leaves the receipt intact and an account deletion cascades to it.

Recommend account-lifetime retention as the current contract. Matching retries should continue to return the original creation result, including after transaction deletion. Altered input returns 409 and neither path recreates a transaction. Existing HTTP integration tests cover committed retries, concurrent submissions, altered input, transaction deletion and account deletion.

If storage measurements later justify expiry, propose stamping new receipts and replacing an expired snapshot with an owner-scoped fingerprint tombstone. Keep undated receipts replayable until an explicit policy covers them. At the approved UTC cutoff, a matching request would return 410, altered input would still return 409, and the key would stay reserved until account deletion. Test before, at and after the cutoff with an injected clock, plus concurrent replay and cleanup under the existing owner lock. Any client handling of 410 must avoid automatically resubmitting with a new key. Decide the retention window, tombstone lifetime and installed-client behavior before implementing expiry.

The updated synthetic fixture models the current nested creation response, including optional budget data. Its totals count compact UTF-8 JSON plus the 36-byte synthetic owner ID, 16-byte UUID and 64-byte fingerprint. PostgreSQL row and index overhead, compression and backups are outside the estimate. Run `python3 docs/benchmarks/contracts.py` to reproduce the estimate. The fixture produced 429 bytes for unbudgeted income and 549 bytes for a budgeted expense. For 10,000 owners at one, five or twenty receipts per owner per day, the annual raw estimate is 1.99–2.43 GB, 9.95–12.14 GB or 39.79–48.55 GB respectively. These scenarios describe synthetic workloads. The storage decision needs production aggregate sizing before a retention window can be justified.

### Follow-up on #51 at 01d438e

AC-3 Exercise the last valid replay immediately before owner deletion, including a conflicting retry after ledger deletion. Verify the old credentials cannot replay after deletion. Preserve the existing account boundary without a timed purge. Implementation and level 3 architecture assessment cover the owner lock, receipt privacy and installed clients.

The maintainer selected account-lifetime retention on 2026-12-14. [The contract](../architecture/transaction-receipts.md) supersedes the pending decision above. No TTL, migration or change in live behavior. Reverting removes documentation and test coverage only.

AC-1 through AC-3 on the working diff against 01d438e — python3 docs/benchmarks/contracts.py reproduced the estimates above. Java 17 Maven ArchitectureTest and ArchitecturePolicyTest passed all 32 checks including compilation of the extended TransactionSubmissionIntegrationTest. PostgreSQL shared memory was unavailable locally. See PR checks for committed HTTP coverage and independent review.
