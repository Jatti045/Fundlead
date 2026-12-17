# Preserve transaction amounts when clearing the category

Issue or originating request: December 17 Toronto noon Fundleaf improvement
Type: fix

## Requirements

People using an amount range on the Transactions tab should be able to broaden their results to all categories without reentering the range. Apply the same behavior to the All chip and the All Categories option in the category sheet. The separate Reset filters action must continue to clear the category and both amount fields. Keep the existing amount validation, search behavior, and reporting scope.

## Acceptance criteria

- AC-1. With a category or transaction kind and both amount bounds set, choosing All from the filter chips preserves the input values and requests all categories within the same bounds and reporting month.
- AC-2. Choosing All Categories in the category sheet has the same effect and closes the sheet.
- AC-3. The dedicated Reset filters action clears the category and both amount inputs and returns the ledger to the all-category, unbounded scope.

## Design and implementation

Applied the implementation workflow and level 2 standard architecture review to `origin/main` at `e28f3eece4fde54137eda214627beb83fcd16cc8`. GitHub showed no open issues or pull requests. The latest daily changes cover pagination retry, budget search recovery, and import review.

AR-01 (low severity, high confidence, confirmed client defect). The category-only controls both call the all-filter reset, so changing from a category to all categories also drops the amount constraints. The dedicated reset already exists. Use the category setter for category selection and keep the reset action wired to the all-filter handler. The Transactions hook remains responsible for translating selection and amount input into the existing query scope.

## Verification

The regression mounts the Expo Router Transactions tab with its real Redux query flow and synthetic transaction responses. Both cases failed on the baseline because the minimum input became blank. With the fix, each preserves both input values and requests page one for all categories with the same bounds, search, and reporting month. The sheet closes after selection and Reset filters still clears the category and both bounds (AC-1 through AC-3).

The standalone client run passed all 707 Jest tests across 72 suites. The first run, while the Android bundle was building, passed both regressions and failed one Home report invalidation assertion. The same Home test passed in the standalone run.

TypeScript, Expo lint with zero warnings allowed, and the offline Android JavaScript bundle with a synthetic API URL passed locally on Node 24. GitHub CI uses Node 22. This workspace has no Android emulator or device tooling, so native touch behavior and rendering remain unverified. Backend checks are delegated to the repository's PR CI.

## Risks, rollout and rollback

This is a mobile JavaScript interaction change. It uses the existing API, cache keys, and financial validation. Ship it through the normal mobile release process. Reverting the client change restores the previous controls.

## Independent review and disposition

Pending separate evening review.
