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

The December 13 evening review applied the independent PR review workflow and a level 2 architecture assessment to [PR #86](https://github.com/Jatti045/fintech-platform/pull/86). It reviewed head `b1196d6fad897c5e40548d0aa49b12f45273c0f7` against `main` at `33ca206d1b14367a3b9db28a4d9b5cb7f48ced4c`. GitHub's test merge `c12436f5a7a8d408bde324359db5669431e69d17` had the same tree as the head.

- AC-1 through AC-3 passed in the isolated Home route suite on Node 22. All 12 tests passed. Re-running the new test with the original Home hook reproduced the missing bills 6–12. The card owns preview expansion and bill selection. The hook preserves API order while excluding dismissed bills. The backend still owns detection, sorting and the response limit. The review found no application blocker. Android device verification was unavailable.
- [Engineering verification](https://github.com/Jatti045/fintech-platform/actions/runs/49140375825) checked the test merge. Client verification passed type checking, lint, 697 tests and unsigned Android bundling. Backend verification and the backend release image rehearsal passed.
- PR86-01 is a confirmed merge blocker with high confidence and low implementation impact. The PR description links this record but omits the exact `Change record: docs/changes/home-all-upcoming-bills.md` line required by [the PR template](../../.github/pull_request_template.md). The [Change record job](https://github.com/Jatti045/fintech-platform/actions/runs/49140375825/job/151163659042) failed at the validator. The repository validator reproduced that result against the live PR event data and passed when the line was appended in a local copy of the event. The fix is to add that one line to the PR description and verify fresh CI.
- Disposition at review was changes required for the PR description. The implementation was reviewed independently at the code SHA above. The repository requires separate human authorization for integration once the current candidate has cleared its checks.
