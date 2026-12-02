# R4-D5C2 — Roth succession integration

## Status

Partial implementation. Accounts now exposes an explicit designated Roth 401(k) rollover confirmation. The existing engine still refuses unsupported Roth succession. Live Roth IRA ownership, opening-transfer and exact-growth dispatch, and independently replayable Roth execution remain incomplete. Native acceptance is premature.

## Baseline

Main tracked origin/main at ae652e6, with R4-D4 checkpoint 856be76 present. The starting index was empty. The previously modified RothIRA, Roth401K, AccountPortfolio and ProjectedPortfolio source, the untracked authorization, linkage and transfer components, component tests and four predecessor reports were preserved.

## Confirmation workflow

[AccountsView](src/main/java/com/daviddunn/retirementplanner/ui/views/AccountsView.java) displays a confirmation action when an original Roth 401(k) is selected. It uses the existing spousal admission inspection for the effective death year and final projection year and requires that the modeled death is the source owner's and that the following January is covered. The existing linkage service selects the first survivor-owned ordinary Roth IRA. The modal shows source, owner, recipient, destination and date. Confirming attests spouse entitlement, plan permission, distribution availability and full-balance eligibility after mandatory exclusions. It warns that administrator rules are outside application verification. Cancel does not change the portfolio.

Confirmation delegates to the previously tested linkage model and raises the ordinary plan-change callback. It creates no account or projected receipt. Durable identity and authorization live on the usual serialized accounts. Ordinary editing and conversion destination creation were preserved. A JSON round-trip test covers linkage persistence and stale or replaced destinations. Interactive confirmation and Save As have not been verified in this continuation.

## Execution and history still required

ProjectionEngine distinguishes normal scheduling from retained replay. Its opening employer payments precede annual growth and later spending, taxes and funding. The approved Roth transfer needs its own opening event and exact-growth selection without changing the traditional obligation calculation. ProjectedWithdrawalAllocator and IncomeSourceAttribution need effective Roth successor authority to refuse death-year draws and recognize the survivor in later years. No changes were applied to these pathways.

Existing retained policy identities and schemas 12 and 13 were preserved. No new policy or retained schema was activated. Independent reconstruction of the mixed financial graph, including applied authorization, transfer, ownership, growth and all cash and tax receipts, is still required. Do not use the UI confirmation alone to infer execution.

## Numerical controls

Existing component tests cover the 50,000 opening employer debit, 90,000 receiving principal and 94,500 closing value after 5% growth. Exact-growth tests compare occurrence sums and stress-cent results with independently computed values, including severe loss refusal. These establish component behavior. The requested mixed 40,000 mandatory minimum and 110,000 shared destination need certification in the live engine.

## Modeling Policy Documentation Impact

Reviewed the [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither needs a certified-status edit. The user-facing attestation can be captured, and the financial route remains future scope. After live integration, testing and native acceptance, reconcile confirmation requirements, death-year access, following-January succession and rollover, exact-growth scope, refusal boundaries and the versioned replay evidence.

## Native acceptance pending

When live execution and replay are complete, verify both death directions and elections, cancel and confirm, destination selection and invalidation, death-year restrictions and following-year balances. Exercise combined traditional obligations, R3/R4 conversions, tax and Medicare settlement, Save/Open, Save As, both Swap directions, History, PDF and legacy schema 12/13. A refused edit or projection must preserve the previous accepted result. These are acceptance targets, not evidence of native certification.

## Change control

This continuation changes AccountsView and adds this report. No personal plan was read. No files were staged or committed.

## Automated verification

- Focused final run exited 0 with 29 passed, zero failures, zero errors and zero skips. It selected SpousalRothRolloverLinkageTest, RothSuccessionGrowthTest, RolloverIraHistoricalBoundaryTest and CombinedSpousalExecutionTest.
- Bounded run used the unchanged target/r2a4-suite-selector.txt and exited 1. Of 5,934 tests, 5,898 passed, one failed, zero errored and 35 skipped.
- Stage5DComparisonTest.callbackFailureCleansUpOutstandingWorkers failed at its worker-cleanup assertion in the bounded run. The same method passed in isolation with Maven exit 0. The bounded result remains failed. No exclusion or expected value changed.
- Both Git whitespace checks passed. The two centralized documents and predecessor reports remain unmodified.
