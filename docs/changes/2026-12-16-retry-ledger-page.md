# Retry loading older transactions in place

Issue or originating request: December 16 Toronto noon Fundleaf improvement
Type: fix

## Requirements

When Load More Transactions fails, let people retry from the footer and keep the ledger rows they already loaded. A temporary connection error should not send someone who is browsing older transactions back to page one. Preserve the active reporting month, search and filters, along with page-one recovery and intentional pull-to-refresh. Scope this to the mobile client.

## Acceptance criteria

- AC-1. When loading an older page fails, the Transactions tab keeps the earlier pages visible and offers an accessible retry for loading more transactions.
- AC-2. The footer retry requests the same next page for the active ledger scope. A successful retry appends its rows and clears the footer error. Repeated failure leaves the retry available.
- AC-3. A first-page failure still has a general retry. Pull-to-refresh still deliberately starts from page one.

## Design and implementation

Applied the implementation workflow and level 2 standard architecture review to current `origin/main` at `bbac04792fa383eaa3a8908dcf7d21213ce41da9`. GitHub showed no open issues or PRs. PR #69 established explicit page-one refresh semantics, while the recent Budgets search and import-review retries addressed separate flows.

AR-01 (low severity, high confidence, confirmed defect). The Transactions screen used the same page-one refresh for both a first-page failure and a footer failure. Because the cache replaces accumulated rows on page one, pressing Try again after a failed append could discard pages the user had already loaded. This affects browsing and searching longer ledgers.

The search hook uses the active RTK Query entry’s request page to distinguish a failed append. The pagination footer uses the existing next-page action, which reads the last successful page and the current scope from that same entry. The action already guards against pending requests. The error stays in the footer and the loading indicator replaces its retry control during the request. The screen continues to use its existing first-page recovery for the general ledger error.

## Verification

The regression mounts the Expo Router Transactions tab with its real Redux query flow and synthetic API responses. On the old logic it reached the generic ledger error when page three failed. With the fix it preserved pages one and two across repeated failures, retried page three in the same month and search, then showed all three pages (AC-1 and AC-2). The route suite also covers the first-page retry and deliberate pull-to-refresh resets the recovered search to page one (AC-3).

- Local Node 24 verification passed 702 Jest tests in 72 suites, TypeScript, and Expo lint with zero warnings allowed. CI uses Node 22.
- The Android JavaScript bundle exported offline with a synthetic API URL. The cloud checkout had no Android emulator or device, so native rendering and screen-reader announcements remain unverified. Backend checks were left to CI for this client-only change.
- The staged diff passed Git whitespace validation and Gitleaks.

## Risks, rollout and rollback

The fix ships with the mobile JavaScript client through the normal release process. It preserves the cache and API contracts, so existing installations can continue using the same backend. Revert the client commit to restore the prior footer behavior.

## Independent review and disposition

Pending separate evening review.

### December 16 evening review

Reviewed PR #94 using the independent pull request and level 2 standard architecture workflows. The base and merge base were `bbac04792fa383eaa3a8908dcf7d21213ce41da9`, the original head was `91d7698227096ded9bcf13f1eb62b876d1c8f753`, and GitHub's merge candidate was `a594f31af57b0654d10796f5f42b2e9959dcb06e`. [Original engineering verification](https://github.com/Jatti045/Fundleaf/actions/runs/49855381917) passed all four jobs.

AR-02 (medium severity, high confidence, confirmed client defect, blocks AC-2). `client/hooks/transaction/useTransactionSearch.ts:66` dispatches the next page without a forced refetch. `client/store/api/apiSlice.ts:297` allows a cache hit when the requested page matches the last request and the view has no search or filters. A failed append leaves that page in `originalArgs` while the last successful pages and fulfillment timestamp stay cached. The footer is visible, but pressing it can skip the request indefinitely. The active-search test exercises a path where the endpoint always refetches. The targeted remedy is to force the append only when retrying a failed page and exercise both scopes through the Transactions route. [Original automated finding](https://github.com/Jatti045/Fundleaf/pull/94#discussion_r4950004151)

Reviewer-authored remediation sets `forceRefetch` only for a failed append. The action still uses the last successful page to calculate the next page and reuses the active ledger query arguments. This keeps the request inside the existing client cache and API boundaries. The request-in-flight guard and the page-one reset path remain in use.

The synthetic route regression failed on the original implementation only in the unfiltered month: pressing retry produced no fourth API call. With the remediation, both unfiltered and search scenarios pass. Each asserts requests for pages `1, 2, 3, 3, 3`, preservation of the first two pages during failure and retry, and a deliberate refresh from page one. The existing page-one error recovery assertion also passes. Native rendering and screen-reader behavior were unavailable without an Android device or emulator.

Local verification on Node 24 passed all 703 Jest tests across 72 suites, TypeScript, Expo lint with zero warnings allowed, and the offline Android JavaScript bundle with a synthetic API URL.

Fresh engineering verification and independent re-review are required at the remediated revision before the human merge decision.

The fresh reviewer examined `89cf7b2ed5f6d9385fac2e60a65e2dca1ea7721f` and identified AR-03 (medium severity, high confidence, confirmed client defect). `client/hooks/transaction/useTransactionSearch.ts:68` treats every failure above page one as a failed append. Bank linking and import review also invalidate the Transactions tag. RTK Query can then refetch the last loaded page for a subscribed scope. If that request fails, the footer offers to load the following page or shows that there are no more transactions, losing the existing general retry. Classify the failure as an append only if the failed request matches the next page in the last successful response. Verify both incomplete and fully loaded feeds with a synthetic invalidation through the mounted Transactions route.

The fresh reviewer's two synthetic invalidation probes passed on `main` and failed on `89cf7b2ed5f6d9385fac2e60a65e2dca1ea7721f`. After narrowing the classification, all 17 Transactions route tests and 705 total Jest tests across 72 suites passed locally. Both new cases observed the failed revalidation of page two, verified that the two loaded rows remained readable, and exercised the general retry from page one. The existing failed-append tests still cover an actual retry of page three in the unfiltered and search scopes. TypeScript, Expo lint and the offline Android bundle also passed for the updated implementation. [First remediation's CI](https://github.com/Jatti045/Fundleaf/actions/runs/49928478068) was green on its candidate. The AR-03 fix requires a new run and a fresh independent review.
