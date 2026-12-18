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
