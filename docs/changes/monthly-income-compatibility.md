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
