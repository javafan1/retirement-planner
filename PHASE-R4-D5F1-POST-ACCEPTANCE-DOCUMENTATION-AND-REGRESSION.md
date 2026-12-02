# R4-D5F1 — Post-acceptance documentation and regression

## Repository baseline

The phase began on `main` at `ae652e63a186a8a0091417c0c22d9166388ceda7`, tracking the local `origin/main` reference at the same commit (0 ahead, 0 behind). Git confirms the accepted R4-D4 checkpoint `856be76` is an ancestor. The index was empty. The working tree contained 16 tracked modifications (582 insertions and 57 deletions) and 26 untracked files. The candidate inventory below identifies that work and the three F1 documentation files. All prior changes and reports were preserved.

## Acceptance status and evidence

- **Account Projection Ledger through L1C — native Windows acceptance reported by the user.** The foundation, single-person compatibility, traditional authority mapping, and separation of ownership or recipient role from account status are recorded in the predecessor reports. [L1](PHASE-R4-D5L1-ACCOUNT-PROJECTION-LEDGER.md) · [L1A](PHASE-R4-D5L1A-SINGLE-PERSON-LEDGER-CERTIFICATION.md) · [L1B](PHASE-R4-D5L1B-TRADITIONAL-OWNER-ATTRIBUTION.md) · [L1C](PHASE-R4-D5L1C-LEDGER-OWNERSHIP-STATUS-AND-NET-CHANGE.md)
- **R4-D5C5 — implemented and automatically verified, independent native acceptance pending.** The reported ledger acceptance establishes acceptance of the reporting workflow. The C5 checklist separately exercises normal desktop execution and refusal, authorization, funding and historical behavior. No independent C5 native walkthrough or confirmation is recorded in the available evidence. [C5 implementation and native checklist](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md)

The earlier audits identified employer eligibility and account identity gaps. C through C3 introduced scoped linking, the confirmation workflow and internal execution in stages. C4 combined the live financial paths and kept desktop publication gated. C5 resolved the persistence gate by replaying the frozen graph before accepting a new desktop result. These reports describe their own phase boundaries. [D5 blocker](PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md) · [D5A account audit](PHASE-R4-D5A-AUTOMATIC-ROTH-ACCOUNT-AUDIT.md) · [D5B identity blocker](PHASE-R4-D5B-SPOUSAL-ROTH-INHERITANCE-IMPLEMENTATION.md) · [C linkage and growth](PHASE-R4-D5C-SPOUSAL-ROTH-LINKAGE-AND-EXECUTION.md) · [C2 confirmation](PHASE-R4-D5C2-ROTH-SUCCESSION-INTEGRATION.md) · [C3 internal execution](PHASE-R4-D5C3-ROTH-SUCCESSION-EXECUTION-AND-REPLAY.md) · [C4 composition](PHASE-R4-D5C4-LIVE-ROTH-SUCCESSION-INTEGRATION.md)

## Roth succession and historical compatibility

The bounded Florida Basic normal deterministic route supports one modeled spousal death with a following projection year. It assumes the survivor is the sole eligible beneficiary of an original Roth IRA and elects own-account treatment. January 1 death leaves that occurrence invested but unavailable for survivor spending or tax funding through the death year. Effective ownership begins the following January 1, with original lineage preserved. The transition creates no additional account, taxable receipt or lifetime Roth IRA RMD.

An original Roth 401(k) requires a source-specific planning attestation of entitlement, plan permission, distribution availability and full balance eligibility after required exclusions. An unresolved beneficiary minimum prevents execution. The existing ordinary survivor Roth IRA may have zero opening principal. Scoped durable source and destination identities bind authorization to the frozen occurrences. Incompatible ownership, identity, date or destination selection can require reconfirmation. Opening transfer on the following January 1 moves the actual eligible amount once before growth. The original employer account remains identifiable, and the Roth transfer generates no taxable conversion income, spending cash or traditional RMD offset.

Qualifying mixed plans preserve traditional IRA grouping, plan-specific employer minimums, separate survivor obligations and the applicable pre- or post-RBD treatment. The traditional election remains independent of Roth treatment. R3 Continue, Skip and Permanent schedules and R4 opt-in successor IRA authority retain separate evidence. Retained beneficiary and excluded employer-origin traditional proceeds gain no additional conversion authority. Exclusions also include third-party and retained Roth beneficiary arrangements, external inherited opening accounts, Roth 403(b), unsupported employer payout schedules and uncertified multiple deaths. [R4-D4](PHASE-R4-D4-COMBINED-IRA-401K-SPOUSAL-INHERITANCE.md) · [C4 execution](PHASE-R4-D5C4-LIVE-ROTH-SUCCESSION-INTEGRATION.md)

Schema 14 `FL-BASIC-SPOUSAL-ROTH-SUCCESSION-EXACT-GROWTH-V1` records actual IRA ownership transitions and employer transfer events, frozen authorization, source and destination occurrences, owners, dates, amounts and portfolio order. Independent replay reconstructs these events and compares the retained annual graph, including balances, traditional RMDs, taxable and nontaxable receipts, conversions, spending, taxes, funding and Medicare. Exact residual allocation applies within this revised route only. The last eligible positive-opening-balance occurrence in frozen order receives the exact remainder within the approved bound, and invalid negative principal is refused. Schemas 12 and 13 keep their existing dispatch and original arithmetic. The replay comparison does not require a separately persisted per-account growth journal. [Schema 14 evidence](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md)

## Ledger and evidence limitations

The ledger reads the selected frozen Current, Baseline or installed History result. Every occurrence remains visible in portfolio order across years, including identical names, zero balances, depleted and transferred-out accounts. The year dropdown, arrows, year slider and selected-account all-years view work for single-person and married households. The ledger displays original owner, effective authority or recipient, separate lifecycle status, balances, recorded movements and supported RMD, conversion and rollover detail. Save/Open, Save As and Swap use the existing selected frozen graph.

An incomplete account-level journal can leave contributions, other movements, independent investment growth and full reconciliation unavailable. Missing balances stay unavailable. Net change uses closing minus opening and includes all changes in account value. Older history can lack ownership or movement detail. Viewing the ledger leaves financial execution and inputs untouched. [Ledger presentation and limits](PHASE-R4-D5L1C-LEDGER-OWNERSHIP-STATUS-AND-NET-CHANGE.md)

## Tax assumptions and enforcement

Approved fully pretax treatment applies to supported traditional IRA, rollover IRA and traditional 401(k) balances and to future distinct SEP and SIMPLE IRA support. Supported traditional distributions and conversions are modeled as fully taxable as applicable. Known nondeductible IRA basis and non-Roth after-tax employer funds are outside model eligibility. There is no general basis input check, automated eligibility enforcement, basis tracking or Form 8606 pro-rata treatment. Tests that reject unsupported retained payload fields such as `afterTaxBasis` establish a wire validation boundary. They do not establish detection of real basis in an account balance entered by the user.

Future SIMPLE IRA support assumes the initial two-year participation period is completed, so no participation-date input or initial-period special rollover and conversion rules are planned for this scope. Balances within that period are unsupported. The current account enum and serialization mapping have no distinct SEP or SIMPLE implementation.

Qualified Roth treatment is a planning assumption covering ordinary Roth IRA and designated Roth employer withdrawals. The model excludes Roth qualification clocks, basis lots, nonqualified Roth earnings taxation and early-distribution penalties. Eligible Roth rollovers remain distinct from taxable pretax-to-Roth conversions.

## Automated verification

Java 25, IntelliJ bundled Maven and the project-local offline repository were used serially. The focused selector covered ledger reporting and navigation, Roth transfer and growth, mixed traditional execution and schema 12 through 14 history. The bounded selector was read unchanged from `target/r2a4-suite-selector.txt`.

The focused classes were `AccountProjectionLedgerTest`, `LedgerTraditionalAuthorityTest`, `SinglePersonAccountProjectionLedgerTest`, `MainWindowViewNavigationTest`, `RothSuccessionHistoryTest`, `CombinedSpousalExecutionTest`, `RolloverIraHistoricalBoundaryTest`, `RothEmployerSuccessionExecutionTest` and `RothSuccessionGrowthTest`. Both commands used `-o "-Dtest=$selector" test` with the project-local Maven repository override. The bounded selector's SHA-256 was `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`.

Existing synthetic controls verify three independent mandatory amounts of 10,000, 20,000 and 10,000, for a total of 40,000. A zero-growth shared destination reaches 110,000 from 40,000 opening, a 50,000 nontaxable transfer and a 20,000 taxable conversion. A separate 5% return control reaches 94,500 on 90,000 after the opening transfer. Mixed lifecycle tests cover both death directions and both elections, retained events, tamper rejection, Save As, reopen, two-way Swap and frozen PDF. The stale authorization test preserves the accepted UUID. [C5 test and oracle details](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md)

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| F1 focused | 78 | 0 | 0 | 0 | 0 |
| F1 unchanged bounded | 5,936 | 0 | 0 | 35 | 0 |
| Prior L1C unchanged bounded | 5,935 | 1 | 0 | 35 | 1 |
| Prior L1C isolated Stage5D rerun | 1 | 0 | 0 | 0 | 0 |

The prior callback cleanup failure was `Stage5DComparisonTest.callbackFailureCleansUpOutstandingWorkers`. The prior full run remains failed even though its isolated rerun passed. The failure did not recur in F1. All 23 `Stage5DComparisonTest` and seven `Stage5DCoordinatorTest` tests passed in the bounded run. The bounded run completed 5,971 test entries with the 35 established skips. Test exclusions, assertions and financial goldens were unchanged. Logs for the F1 runs are `target/r4-d5f1-focused.log` and `target/r4-d5f1-bounded.log`.

## Modeling Policy Documentation Impact

The central policy document updates account families, pretax and SIMPLE assumptions, Roth succession, historical scope and ledger disclosures. The DOC-1 reconciliation updates the Roth evidence gap and records the source, test and acceptance distinctions, including the absence of automated traditional basis enforcement. No financial policy or execution change occurred in F1. The C5 native certification label stays pending. Update both living documents after explicit C5 acceptance where the status or supporting evidence changes. [Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md)

## Remaining native acceptance and checkpoint readiness

Use synthetic plans to confirm both death directions and both traditional elections, death-year Roth access restrictions and following-January own-account treatment and employer transfers. Confirm authorization, existing eligible destination, compatible edits, invalidating edits and refusal preserving the prior UUID. Check exact growth, separate traditional RMDs, R3/R4 conversions, spending, tax and Medicare funding. Exercise Save/Open, Save As, both Swap directions, History and a frozen PDF, and compare retained schema 12 and 13 results. The ledger acceptance remains recorded independently.

The regression gate is clear. Independent C5 native acceptance remains the open gate for a fully accepted R4-D5 checkpoint. The candidate inventory is ready for review. Staging and the checkpoint require explicit authorization.

## Privacy and checkpoint inventory

Only synthetic financial inputs were used. No private saved plans were opened. The tracked diff and untracked candidates were reviewed for private plan details, identifiers, user-specific paths and generated artifacts. No such material was found in the candidates. Maven outputs are under ignored `target/`. No files were staged, committed or pushed. R4-D6 was left outside this phase.

Tracked and cached `git diff --check` passed, as did a no-index whitespace check of each untracked candidate and relative Markdown path and anchor validation for the three F1 documents. Final `main` and the local `origin/main` reference remain at the baseline. The index is empty. F1 changed only the two living documents and added this report. The checkpoint inventory contains 45 paths, including 18 unstaged tracked modifications and 27 untracked additions.

Tracked modifications (18)

~~~text
docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md
docs/DOC-1-POLICY-RECONCILIATION-REPORT.md
src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountPortfolio.java
src/main/java/com/daviddunn/retirementplanner/domain/financial/Roth401K.java
src/main/java/com/daviddunn/retirementplanner/domain/financial/RothIRA.java
src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionExecutionResult.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java
src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipDisposition.java
src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
src/main/java/com/daviddunn/retirementplanner/ui/views/AccountsView.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java
src/test/java/com/daviddunn/retirementplanner/ui/MainWindowViewNavigationTest.java
~~~

Untracked additions (27)

~~~text
PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md
PHASE-R4-D5A-AUTOMATIC-ROTH-ACCOUNT-AUDIT.md
PHASE-R4-D5B-SPOUSAL-ROTH-INHERITANCE-IMPLEMENTATION.md
PHASE-R4-D5C-SPOUSAL-ROTH-LINKAGE-AND-EXECUTION.md
PHASE-R4-D5C2-ROTH-SUCCESSION-INTEGRATION.md
PHASE-R4-D5C3-ROTH-SUCCESSION-EXECUTION-AND-REPLAY.md
PHASE-R4-D5C4-LIVE-ROTH-SUCCESSION-INTEGRATION.md
PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md
PHASE-R4-D5F1-POST-ACCEPTANCE-DOCUMENTATION-AND-REGRESSION.md
PHASE-R4-D5L1-ACCOUNT-PROJECTION-LEDGER.md
PHASE-R4-D5L1A-SINGLE-PERSON-LEDGER-CERTIFICATION.md
PHASE-R4-D5L1B-TRADITIONAL-OWNER-ATTRIBUTION.md
PHASE-R4-D5L1C-LEDGER-OWNERSHIP-STATUS-AND-NET-CHANGE.md
src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverAuthorization.java
src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkage.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccession.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionExecutionEvidence.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalRothOpeningTransfer.java
src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java
src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java
src/test/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkageTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccessionExecutionTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionGrowthTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionHistoryTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/SinglePersonAccountProjectionLedgerTest.java
~~~
