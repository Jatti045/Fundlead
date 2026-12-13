# Show all returned upcoming bills on Home

Issue or originating request: December 13, 2026 Fundleaf daily improvement.
Type: fix

## Requirements

Home’s “See all upcoming bills” action should show all visible estimates from the current API response. The Home hook currently keeps only the first five, so later estimates cannot be opened even though the server can return twelve. Keep the initial two-row preview, server ordering, and existing hidden-bill filtering. Scope the fix to Home presentation.

## Acceptance criteria

- AC-1. On the current-month Home route with twelve synthetic estimates, show only the first two initially. Tapping “See all upcoming bills” shows all twelve in API order, and the last estimate opens its details.
- AC-2. Tapping “Show fewer upcoming bills” returns to the two-row preview. Expansion and collapse use the loaded response without another recurring-payments request.
- AC-3. Existing Home behavior for hidden bills, undo and restore, historical months, and retry remains covered by the route suite.

## Design and implementation

The implementation workflow and level 2 architecture assessment apply. The [Home route](../../client/app/%28tabs%29/index.tsx) uses the [Home hook](../../client/hooks/home/useHomeScreen.ts) to filter dismissed bills. The [bill card](../../client/components/home/UpcomingBillsCard.tsx) owns the two-row preview and expanded state. The [recurring detector](../../fintech-api/src/main/java/com/fintechapp/fintech_api/recurring/domain/RecurringPaymentDetector.java) sorts by next expected date and caps the response at twelve. The fix removes the Home hook’s additional truncation and passes the entire filtered response to the card in server order.

## Verification

- Baseline `33ca206d1b14367a3b9db28a4d9b5cb7f48ced4c` with the new route test reproduced AC-1’s defect. Expansion rendered bills 1–5 and omitted bills 6–12.
- AC-1 and AC-2 pass in the [Home route integration suite](../../client/__tests__/home/Index.test.tsx) using the route, Redux and the recurring-payments query with a synthetic response. The test opens the twelfth bill, collapses the list, and confirms that the view used one request.
- AC-3 passes in the same suite, including retry, historical months, and hidden-bill undo and restore.
- The full Node 22 client suite passed 697 tests across 72 suites. Jest reported an open-handle warning after the tests and exited successfully.
- Node 22 TypeScript and Expo lint checks passed. The unsigned Android bundle exported with a synthetic API URL. An Android device or emulator was unavailable.

## Risks, rollout and rollback

The expanded card can render up to twelve returned estimates. Revert the client commit to restore the prior behavior. This change uses the existing response contract.

## Independent review and disposition

Pending independent evening review.
