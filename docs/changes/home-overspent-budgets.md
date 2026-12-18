# Show every over-budget category in Home details

Issue or originating request: December 18, 2026 Fundleaf daily improvement.
Type: fix

## Requirements

When four or more categories go over their monthly limits, Home counts all of them but the expanded Monthly budget card names only the first three. This recurs whenever someone reviews a month with several overages. They have to open Budgets to find out which other categories need attention. Show every over-budget category in the expanded card. Keep the usual three-row preview when fewer categories are over budget and preserve the current month selection and Budgets navigation.

## Acceptance criteria

- AC-1. On Home with at least four over-budget categories, opening Budget category details shows every over-budget category in order of largest overage. The collapsed card still shows the existing summary.
- AC-2. When fewer than three categories are over budget, the expanded preview still contains up to three positive-limit categories, with over-budget categories first. Zero-limit categories do not appear in the preview.
- AC-3. Closing the details hides the rows. View budgets still opens the Budgets tab with the shared reporting period, and opening and closing details uses the loaded report.

## Design and implementation

Level 2 architecture assessment under the implementation workflow. Home's Monthly budget card selects the preview rows using the larger of three and the number of over-budget categories. The existing urgency comparator orders those categories before the rest. The details component renders the selected rows. The report supplies limits, utilization, and remaining amounts. Open PR #96 concerns backend period input validation. Open issues #97–#101 cover notifications, transaction editing, and profile behaviors.

## Verification

- On base `7a91cda3fee917b2a885c96309d67d21518227ff`, the new route test reproduced AC-1's defect. Home counted four over-budget categories but omitted Fuel from the expanded rows.
- AC-1 through AC-3 passed in the Home route integration suite using Redux and synthetic API data for February 2026. The tests verified urgency order, the compact preview, zero-limit exclusion, collapse, Budgets navigation, and reuse of the same report.
- On Node 22.24.0, all 709 client tests across 72 suites passed. TypeScript and Expo lint with zero warnings passed. Native device verification was unavailable.

## Risks, rollout and rollback

The expanded card can grow when more than three categories are over budget. Positive-limit categories within budget remain available on the Budgets tab. A revert restores the prior preview size.

## Independent review and disposition

Pending separate evening review.

### December 18 independent review

- Reviewed PR #102 in a separate session under the pull request review workflow with a Level 2 architecture assessment. Reviewed code head `3955a6f01836e19cf799b6c4e537220cd4d7267b`, base and merge base `7a91cda3fee917b2a885c96309d67d21518227ff`, and merge candidate `666a630e00e5adca5bf6538ad3ab5dee51bb2c1b`. The candidate and reviewed head had identical trees.
- AC-1 and AC-2 are covered by the Home route tests and the preview selection logic. The positive-limit filter and urgency comparator still govern eligibility and order. For AC-3, the tests exercise expansion, collapse, the Budgets link, the retained reporting month, and reuse of the loaded report. The Budgets route reads that same calendar state. No material findings or code changes resulted from review.
- [Engineering verification](https://github.com/Jatti045/Fundleaf/actions/runs/50345679301) passed the Change record, Client verification, Backend verification, and Backend release image rehearsal jobs on the reviewed code candidate. Client CI passed 709 tests across 72 suites, TypeScript, lint, and the synthetic Android bundle smoke check. The local change-record validator also passed. Native device verification remains outstanding.
- The [GitHub Codex screening review](https://github.com/Jatti045/Fundleaf/pull/102#issuecomment-7847629686) completed on the reviewed code head with no findings. This follow-up records the separate engineering review and changes only this document. Integration awaits fresh CI on the updated candidate and explicit human approval of the final PR head.
