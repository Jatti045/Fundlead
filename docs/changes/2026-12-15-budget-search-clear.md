# Keep active budget searches clearable across months

Issue or originating request: December 15 Toronto noon Fundleaf improvement
Type: fix

## Requirements

The Budgets tab preserves its search query when the reporting month changes. A month with no budget categories currently hides the search field and its clear button, leaving the user with an invisible filter when they return to a populated month. Keep the active filter visible and clearable after an empty report loads. Preserve the existing empty-month content and setup action. Scope is client presentation.

## Acceptance criteria

- AC-1. After searching on Budgets and changing to a loaded month with no budget categories, the search field still shows the query and offers the existing clear action along with the empty-month content.
- AC-2. Clearing the search in that month removes the filter. Returning to the populated month shows both matching and previously filtered categories.
- AC-3. A month without budget categories still uses its existing empty presentation when the query is empty.

## Design and implementation

Implementation and architecture review (level 2). The Budgets route owns the query via `useBudgetScreen`. `BudgetContent` uses the existing controlled search input in the empty branch when there is text to clear. Reusing the input preserves the query across months and keeps one clear action. The reporting request, response and financial presentation stay on their existing paths.

## Verification

- AC-1 through AC-3 passed in `BudgetScreen.test.tsx` against synthetic monthly reports through the Budgets route, Redux and RTK Query. The test types into Search budgets, opens the month selector, chooses the previous month, clears the query and returns to both categories. The new test reproduced the missing field before the fix.
- Client verification passed on Node 24.22.3 with 701 Jest tests across 72 suites, TypeScript, and Expo lint with zero warnings. The offline Android JavaScript bundle export passed with `https://example.invalid/api`.
- The Android emulator smoke check remains pending for release. This change touches only React Native presentation and tests. No backend suite was run locally.

## Risks, rollout and rollback

Client-only. The fix reaches installed Android users through the normal client release process. Revert this change to restore the previous empty-month layout.

## Independent review and disposition

Pending.
