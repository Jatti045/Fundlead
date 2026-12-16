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
