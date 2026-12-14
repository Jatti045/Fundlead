# Retry loading imports in the review sheet

Issue or originating request: Dec. 14 Toronto noon Fundleaf improvement
Type: fix

## Requirements

A transient network failure while opening Transactions → Review imports currently
requires dismissing and reopening the sheet to fetch the same month's list.
Let the user recover in place and keep the original distinction between a failed
read and an unconfirmed categorization write. Keep the change to this client
flow and use synthetic data for verification.

## Acceptance criteria

- AC-1. When the selected month's list fails to load, the sheet remains open
  and displays a load error and an accessible Retry action. The failure is
  distinct from an empty result.
- AC-2. Pressing Retry requests the same month's list once using the existing
  read endpoint, with working feedback while the request is pending. A successful
  read replaces the error with selectable imports or the existing empty state.
  Another read failure leaves Retry available.
- AC-3. Retrying the list submits no categorization changes. The existing
  unconfirmed-write message still directs users to reopen and check current data.

## Design and implementation

Baseline `569aea6`. The change follows the Fundleaf implementation workflow
and level 2 architecture review. The Transactions route owns the selected
month and sheet lifetime. The sheet owns loading, error feedback and selection
state. Retry reruns the existing read effect with its cancellation and session
checks. The existing categorization submit flow and API contract are outside
the change scope.

## Verification

The checks below exercised the proposed diff in an isolated checkout using
Node 24. GitHub CI uses Node 22.

- AC-1 and AC-2. The Transactions route test opens Review imports, simulates
  two failed reads, retries the same February 2026 request and verifies the
  pending state, unchanged sheet instance and selectable synthetic import.
  A second route test covers an empty retry result.
- AC-3. The route test asserts that read retries send no writes. A separate
  synthetic categorization attempt that fails still shows the instruction to
  reopen and check current data.
- Both focused Transactions suites passed (33 tests), as did the full client
  suite (700 tests across 72 suites). TypeScript, Expo lint with zero warnings,
  and the staged secret scan passed.
- On the baseline with the new tests, both retry cases failed because the
  action was missing. The unconfirmed-write case already passed.
- The unsigned Android smoke bundle exported successfully with
  `https://example.invalid/api` as the API base URL.
- The route tests use React Native stubs and mocked HTTP responses. Native
  device interaction and live API behavior were outside local verification.

## Risks, rollout and rollback

Client-only and compatible with the existing API. Include it in the next
scheduled Android release. Revert the change to restore the existing recovery flow.

## Independent review and disposition

Pending independent evening review.
