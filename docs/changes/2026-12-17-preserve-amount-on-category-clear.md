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

### December 17 independent review

The evening reviewer applied the pull request review, level 2 architecture review, and implementation workflow for this record-only update. The reviewed code head was `02b0f83449e2050f8acef1b7caea80b6b6f1ace6` against `main` at `e28f3eece4fde54137eda214627beb83fcd16cc8`. GitHub's candidate `e828712f05e64cec4f2b65e0360761297fb3e481` had those exact parents and the same tree as the code head.

- AC-1 and AC-2: The two synthetic Expo Router Transactions regressions failed against the base because each control blanked the minimum input. Both passed against the candidate and verified the retained range and the all-category query with the same search and reporting period. Selecting All Categories also closed the sheet.
- AC-3: The dedicated reset cleared both amount inputs and the selected transaction kind, then requested unbounded, all-category results for the same search and period.
- The review traced category selection and the reset through the screen hook, query arguments, cache key, and existing API serialization. The handlers leave amount parsing, reporting scope, and the API contract intact. No material findings or code remediation resulted from the review.
- Local TypeScript, zero-warning Expo lint, whitespace validation, and the change-record validator with the actual PR metadata passed. The [original candidate's CI run](https://github.com/Jatti045/Fundleaf/actions/runs/50109997062) passed Change record, Backend verification, Client verification (707 tests and an Android JavaScript bundle), and Backend release image rehearsal.
- The first local full run passed 706 of 707 tests and hit the same Home report invalidation assertion reported at noon. The Transactions screen suite passed. The Home suite passed all 17 tests when run alone on both the unchanged base and the candidate tree. The Home test and the code it exercises are outside this diff.

Native Android interaction remains unverified. This follow-up records evidence for the reviewed code. See [PR #95](https://github.com/Jatti045/Fundleaf/pull/95/checks) for checks on the final revision. Integration requires James's approval of that revision.
