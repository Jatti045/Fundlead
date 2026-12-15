# Characterize the legacy monthly-income precision contract

Issue or originating request: #53
Type: documentation and test

## Requirements

Recheck current main and choose one bounded write path. Characterize rounding, signs, scale, FX, refunds and downstream projections. Bring a compatibility design and comparison fixtures to review. Implement after agreement on the money contract and verify fresh and upgraded data.

## Acceptance criteria

- AC-1 Document the migration boundary and verify that an existing numeric client can still write and read a USD sub-cent amount that the proposed decimal contract would reject.
- AC-2 Preserve effective-period and historical valuation behavior pending approval.

## Design and implementation

Implementation and detailed architecture review apply. The [monthly baseline proposal](audit-policy.md#exact-monthly-baseline-53-proposed-contract) limits the slice to expected income. Ledger flows retain responsibility for transaction signs, refunds and historical FX. The existing endpoint accepts finite nonnegative numbers and carries each baseline forward until the next period with a stored value. An integration case binds the 1.005 comparison fixture to the actual USD write, response, and later-period read. The proposal reserves currency-scale validation for opt-in decimal input and preserves the stored historical number.

## Verification

The synthetic comparison script passed, including the 1.005 USD precision case. The HTTP case is covered by the backend verification job. Local full verification is pending CI.

## Independent review and disposition

Pending independent review and agreement on the decimal write contract.

### Contract decision for review

Rechecked main at ee060d6 with level 3 architecture review. The first slice is the expected-income baseline written by `PATCH /api/users/me/monthly-income`. The numeric request accepts finite nonnegative amounts including USD 1.005. The stored value carries forward from its effective UTC month. Actual income is calculated from the ledger. Reports can use expected income when actual income is absent. Refund classification and historical FX remain ledger concerns. The account currency update path checks for existing monthly income before allowing a currency change, so a baseline must keep its recorded currency semantics.

Propose adding a distinct optional `monthlyIncomeDecimal` string to the existing request. Require exactly one of it and the numeric `monthlyIncome` field. Keep the existing numeric request, validation and response behavior for installed clients. For the decimal input, use plain decimal notation, accept zero, reject negatives and reject excess precision without rounding. Trailing zeros may be normalized before checking scale. Resolve the allowed scale from the authenticated account's currency and reject values that cannot round-trip through the existing numeric response. The synthetic fixture exercises illustrative scales of 0, 2 and 3. Approval must define the supported currency-to-scale mapping before implementation.

On approval, add nullable decimal and currency fields alongside the existing baseline. Keep pre-upgrade rows as legacy values. Write the decimal and compatibility number atomically under the existing owner lock. A numeric overwrite of the same effective month clears the decimal metadata. Keep readers on the legacy field during the first rollout and compare expected income, budget remaining and percentages before switching any report. Existing routes that write a baseline, including account setup, must preserve or clear metadata according to the write contract.

Verify fresh and populated PostgreSQL schemas. Cover the December-to-January boundary, carry-forward, explicit zero superseding an earlier baseline, numeric overwrite, failed-write rollback and unchanged historical FX and refund-derived projections. The existing HTTP tests already cover numeric sub-cent carry-forward, owner isolation and actual income lookup. Review the request shape and scale mapping before introducing storage or API changes.

### Comparison fixture verification

Ran `python3 docs/benchmarks/contracts.py` against the documented proposal. It checks legacy and proposed acceptance independently across zero, negatives, sub-cent USD, representative scales, trailing zeros, nonfinite strings, scientific notation and values that lose precision in a numeric response.

### Approved first slice for #53

On 2026-12-14 the maintainer approved opt-in decimal monthly income using ISO currency scales, rejecting excess precision and preserving legacy numbers. AC-3 covers fresh and upgraded storage, numeric overwrite, rollback, zero and year-boundary carry-forward. Implementation and level 3 architecture review apply.

PATCH /api/users/me/monthly-income accepts one non-null amount. Example body
`{"monthlyIncomeDecimal":"12.30","month":11,"year":2024}`.
Use unsigned plain decimal strings up to 512 characters. The locked owner's Java ISO currency must define fraction digits. Require exact rescaling and numeric response round-trip, otherwise return 400. Numeric clients keep their original sub-cent behavior.

The transactional update uses the existing monthly income service. V37 leaves old rows untouched. The adapter flushes the numeric baseline before attaching exact amount and currency via JDBC in the same transaction. A trigger clears metadata on old-binary income updates. Even unchanged numeric writes through the new adapter clear it. Roll out V37 before enabling decimal clients and drain old replicas first. Disable decimal clients before rollback and retain the additive schema. Existing expected and actual income readers, refunds, historical FX and report projections remain unchanged. A report cutover needs separate comparisons and approval.

Verification for AC-1 through AC-3 — python3 docs/benchmarks/contracts.py passed on 01d438e. An early local architecture run rejected cross-module port access and new legacy ORM annotations. The revision restores the existing service boundary and leaves the mapped model unchanged. Local execution disconnected before retest. See PR CI for ExactIncomeTest, MonthlyIncomeUpdateIntegrationTest, DatabaseMigrationsIntegrationTest and architecture verification. Independent review pending.
