# TAX-CONFIG-B2-EST-RESTORE-1 · State Tax Estimator Restoration

**26 December 2026 · Single-person T03 certified.** All 103 historical T03 single controls matched across absent, Basic and Advanced raw fields. Existing explicit plans can now edit and run the estimator through Results. No admission, financial formula, rule, evidence version or protected expectation changed. [Native Windows acceptance](TAX-CONFIG-B2-EST-RESTORE-1-NATIVE-WINDOWS-ACCEPTANCE.md) passed 3/3 by owner confirmation. Household and T04 integration remain open.

[Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Approved sequence](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) · [Modeling limits](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#independent-state-routing-and-estimator-coverage-b2-d-and-est-restore-1)

## Entry and reuse audit

At entry local HEAD on main, origin/main, live origin main and the local and remote peeled `aledrix-tax-config-b2-g2d-certified` tag matched `8188fd5ebf06cc617b0dbb82db189cb553ab642e`. Both annotated tag objects matched `26d826e006ad722783a3cd23869c438e19c9e9f0`. No tracked differences. Existing untracked reports, patches and the compatibility spreadsheet lock were left alone.

The [G crosswalk](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) already showed V4 for all 103 reviewed legacy V3 successes in all three forms. Sixteen standard independent IDs were in the register and 87 needed supplemental comparisons. The [B2-D evidence](../TAX-CONFIG-B2-D-INDEPENDENT-STATE-TAX-ROUTING-AND-CAPABILITY-EXPANSION.md) supplies product, order, RMD and cash controls. The pre-change controller comparison reproduced all 103. The missing functionality was in the desktop path.

| Finding | Implementation |
|---|---|
| **Reusable** | `TaxPolicyResolution.fresh` and `FinancialCapabilityResolution` select explicit policy and review. `beginIndependentTaxProjection` validates, freezes and runs V4. `projectIndependentEstimated` uses the same government binding and yearly engine as V3 with explicit NIIT OFF. No new calculator or synthetic mode. |
| **Required extension** | Results previously started independent calculations only for state OFF. The estimator button recognized only the legacy entry. On explicit T03, Recalculate now uses the existing controlled independent worker. Edits alone do not launch it. Planning Mode and controller Apply no longer require raw Basic for T03. The explicit editor offers all 50 residences even with the legacy preference on. A pending change still requires Apply and a mismatched review must be rebound. Detailed state choices and admission are unchanged. |
| **Missing protection and feedback** | The frozen plan document omits estimator assumptions. The old V4 success check compared the snapshot, but the earlier failure and shortfall checks lacked the V3 review guard. Controlled requests now compare the captured review before accepting work or presenting a delayed failure. A changed review marks the previous result outdated. Summary and restored status use the accepted independent disclosure. |
| **Still missing** | Household review and succession evidence, positive Social Security funding, conversion trial integration and NIIT-aware estimator funding and replay require separate decisions. No B3 selector, analyzer, T05/T06 or investment taxation work. |

## T03 evidence and limits

* **Population.** The 103 groups span 50 residences, all starting January 1, 2026 for two years. The 309 explicit runs supply 618 annual comparisons against the 103 V3 controls. This inventory has no partial opening year. No change to proration or opening data. All controls are primary-only. Fifteen include ordinary pensions and eight have 2027 minima. No death, survivor pension or succession is inferred from these controls.
* **Accounts.** Traditional and Rollover IRA, traditional 401(k) and 403(b), Checking, Savings, CD, Money Market, Treasury bills and Taxable Other. IRA aggregation and separate employer obligations use prior projected balances. Additional B2-D products still require Single filing, no opening RMD data, no positive cash plus pretax mix, no rollover plus employer mix and taxable-first ordering for multiple accounts. California exercises tax-deferred-first. Owner accessibility is a modeling assumption. Actual plan restrictions and early-distribution penalties remain outside scope.
* **Exclusions.** SEP, SIMPLE, pretax governmental 457(b), Roth IRA, all three designated Roth products, both standalone inherited IRAs and Brokerage remain outside estimator admission. Federal eligibility does not supply state funding, realized gains, successor or conversion evidence. Positive Social Security remains outside the funding proof even at zero state inclusion. Conditional receipts, annuities and active conversions including bracket fill remain refused. Owner/Beneficiary, rollover and Roth succession need exposed-owner processing beyond C23. No historical estimator success in these families was established by G. Older coverage beyond the inventories is unknown. These remain later estimator decisions, with investment classification deferred to its own phases. No approved capability was removed.
* **Settlement.** `AnnualStateTaxPolicy.Estimated` uses authoritative pension and Social Security inputs, typed receipts and annual filing status. `BasicEstimatedTaxFundingCover` allocates each trial, prices federal tax and the reviewed estimate and verifies the minimum covering cent. The engine reprices Medicare on funded AGI and uses the final portfolio and `HouseholdCashSettlement.settleMinimumSufficient` once. In California at 4%, the existing oracle gives $1,800.95 state tax and $5,023.81 funding each year. First-year federal tax is $3,222.8572, with $0.0028 retained. The next lower cent fails.
* **Evidence.** V3 and V4 retain schema 21. The legacy Basic marker is intentionally absent from independent annual sources. NIIT OFF has no rule binding or receipt. The test checks the G input fingerprints, legacy digest, historical evidence and replay using the existing G1H-4 reversal for prior MAGI, then compares unaltered current rows, settlement records, ledger, replay, access and survivorship flags. V4 evidence matches across raw forms. Each retains its own raw field, policy, accepted assumptions and government identity. No historical expectation was generated.
* **Lifecycle.** Tests cover Save, Save As, close/reopen via plan replacement and Open, Current/Baseline, both Swaps, review changes, cancellation, stale work, tamper rejection, Results Summary, ledger and both Results PDF actions. Rate-only edits keep identical plan documents but change the accepted digest. Each swapped role restores its own rate and annual evidence. The existing independent policy must already be present. Analyzer admission remains blocked, with no changes to saved associations. The owner also confirmed recalculation, review and history preservation, and residence validation on native Windows. Consolidated estimator certification remains open.

## Married T03 investigation

**Follow-up.** The findings below describe the EST-RESTORE-1 checkpoint. [EST-RESTORE-2](TAX-CONFIG-B2-EST-RESTORE-2-MARRIED-HOUSEHOLD-ESTIMATOR.md) records the subsequent owner decisions, certified independent V4 household scope, controls and remaining restrictions.

The [C23 inventory](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) and [original experiments](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-REMOVAL-EVALUATION.md) identified 25 completions among 150 married refusals. These were experimental only. All 25 still refused at controller and detached estimator admission. All 25 calculated and replayed when the same synthetic household was separately given explicit T01. This verifies reusable federal execution only.

| C23 population | Evidence and remaining question |
|---|---|
| 17 both alive | Five L02/I03 pairs cover ordinary, primary, spouse and both pensions and RMDs. Seven L02 controls add spouse Traditional IRA and spouse or joint Checking, Savings and Taxable Other. Verify exact account payer, ownership and household cash once. |
| Six primary deaths | Three paired cases have survivor-owned IRA only, with no pension, an ending pension or a survivor pension. Verify source owner, recipient, annual taxable pension and cash in death and later years. |
| Two spouse deaths | One paired control has no exposed decedent account. Add reverse survivor pensions and mirrored ownership before claiming symmetry. |

Removing both household gates alone previously allowed two cases. `unsupportedEstimatedAccount` also requires primary ownership. Keep household reference validation and `SpousalInheritanceAdmission.requireSafeLiveFallback` intact. Reuse the effective death view, pension and RMD workers, filing transition, Medicare and funding allocation. The current estimate has one residence, one inclusion set and one deduction, with no separate spouse or survivor schedule. The estimated settlement does not apply the ordinary successor withdrawal attribution callback. Exposed succession therefore needs a separate implementation and evidence review. The other 125 experimental cases included 48 conversion, 26 conditional, 18 exposed account and 32 other account barriers plus one MFS IRMAA error. G1H-4 now validates Single and MFJ at admission and execution. No missing bracket should be synthesized.

**Next proposed scope · EST-RESTORE-2, pending owner approval.** Decide whether one reviewed household estimate and one indexed annual deduction apply unchanged through first death, with MFJ through the death year and Single afterward. Confirm eligible spouse and joint products, actual payer and pension recipient treatment, whether a household change requires renewed review, and explicit V4 versus legacy V3 admission. Start with C23 plus mirrored controls, no exposed succession, and verify household, ledger and saved role evidence before broader work. No blanket owner or spouse gate removal. Separate later approvals are needed for exposed succession, Social Security, expanded accounts, conditional income, conversions and T04.

## T04 investigation

The 103 distinct I04 register inputs are a different population from the 103 G T03 controls. All 103 refuse at `IndependentPlanTaxPolicy.requireSupported`. For diagnosis only, the local Java 25 probe in `target/est-restore-1` iterated the primary I04 IDs from the permanent register. For each it created fresh `CompatibilityFixtures` twice, preserving raw field, preference, review and financial inputs. It changed only NIIT to OFF for one run and only state to OFF for the other. Each used `TaxCompatibilityTest.Session.observe`. Neither probe runs combined T04 pricing. Counts below are first outcomes and overlap across columns.

| Separate worker | Observed results |
|---|---|
| T03 | 19 accepted. 61 household refusals, nine account refusals (five Brokerage, two Roth IRA, one Roth 401(k), one SEP), six Social Security funding refusals, five conversion and three conditional refusals. |
| T02 | 59 accepted with one receipt per year, comprising 44 V4 strict, one V10 strict successor and 14 V10 bounded. The 44 refusals comprise 15 pension, eight taxable conditional, 18 succession profile, one cohort, one election and one growth restriction. The generic mode diagnostic can represent strict source, schedule or successor constraints in `requireFederalOnlySuccession`. It does not justify changing a raw field. |
| Both separately | 13 inputs, all zero NIIT. Twelve use strict V4 and `I04-MI-singleCashGrow` uses bounded V10. The other six T03 successes fail T02 pension qualification. Both positive T02 examples (`I04-FL-positive`, `I04-MI-positiveClean`) fail T03 household admission. No positive integrated proof exists. |

**Required architecture and owner decisions**

1. The current policy, detached estimator and frozen input validation block T04. The estimator builds explicit OFF pricing and its cover uses a fixed OFF federal calculator, rejects NIIT evidence and has no frozen NIIT pricing input. Reuse `FrozenNiitRules`, the certified strict federal calculator and established source checks. Apply them to every funding trial, final and lower cent, Medicare retry and any future bracket trial. Federal liability already includes NIIT. Prove cash conservation, monotonicity, shortages, threshold changes and both zero and positive receipts before admission.
2. Select the initial recognized-source scope and decide whether bounded pricing is included. Preserve exclusions for unqualified pension and conditional sources, cash growth and Brokerage. Strict and bounded evidence are distinct. `IndependentTaxProjection.forwardScope` currently requires state OFF. No retry, silent omission or classification by account label. A fair positive test needs a qualified income source admitted by both workers.
3. `BasicStateTaxIncome` can ignore NIIT metadata for AGI classification, but estimator annual sources currently come from candidate income. `BasicEstimatedStateTaxSettlement.validateAnnual` rejects NIIT and the independent estimator stamp and disclosure explicitly mean OFF. A T04 result needs its own truthful authority, frozen rules, scope, exactly one reconciled receipt even at zero and reporting. Decide versioning after proving what schema 21 can represent without weakening V3/V4. Require production save, reopen, replay, two-way Swap, tamper and Results PDF evidence. No new schema was introduced.

## Certification decision

Tag `aledrix-tax-config-b2-est-restore-1-certified` certifies existing explicit ESTIMATOR / NIIT OFF plans within the single-person limits above. The three native passes cover desktop workflows and add no new financial scenarios. The 25 married candidates and separate T04 probes remain diagnostic only.

No additional tests ran at certification. The implementation evidence below covers the changed desktop paths and protected comparisons. Certification changed documentation only. Cross-feature regression risk remains as household and NIIT support evolve. Consolidated bounded regression is deferred to estimator restoration closure.

## Reused implementation verification record

Windows, Temurin 25.0.4.1, IntelliJ Maven 3.9.9. Commands used the repository-local cache specified by AGENTS.md. The focused selector below passed **552/552** in isolation, no skips. A previous overlapping Maven compilation temporarily removed `MainWindowTestSupport` during the wizard run (22 errors). The identical selector passed sequentially without changing those checks. The four desktop cases passed again after adding rate-only history checks. They overlap the 552. The initial desktop tests reproduced disabled editing, restricted residence choices and missing recalculation before repair.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'EstimatorRestorationTest,EstimatorDesktopTest,BasicCandidateLifecycleTest,BasicStateTaxEstimatorPaneTest,BasicStateTaxReferencePaneTest,PlanningModeViewTest,AssumptionsViewTest,StateTaxWizardIntegrationTest,BasicStateTaxEstimatorTest,BasicEstimatedTaxFundingCoverTest,BasicStateTaxEstimatorConfigurationTest,BasicEstimatedGovernmentRulesTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,BasicStateTaxProductionCatalogTest,BasicStateTaxReferenceReaderTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,IndependentTaxPolicyPersistenceTest,MedicareSettlementHistoryTest,StateAdmissionTest,FederalRothDesktopTest,ProjectionPdfExportTest#independentEstimatorKeepsCertifiedFundingAcrossProductionHistoryAndPdf+stagedBasicRefusalAndCanceledWorkPreserveResultsViewAndSavePdf'
& $maven $repo "-Dtest=$focused" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
& $maven $repo '-Dtest=EstimatorDesktopTest' test
```

**Permanent harness passed.** 3,051 primary inputs (1,591 calculated, 1,460 expected refusals), 32 aliases and 12 supplements give 3,063 distinct and 3,095 attempts. All protected reversals passed. The implementation run matched all four G2D SHA-256 values.

| Stream | SHA-256 |
|---|---|
| Financial compatibility | `95383a7be170b17490d3cd122ab90c931e4cb3364e6ea3fdfe3a2c9d3dfb8e52` |
| Policy | `e21f5b7e750b26bbaa963d200c664b5a8f552ab3ab8ec333bce22a5093ca9f29` |
| Capability | `874f56d82e3c78e1fbdb5357e64bee779573e662c9a8438ec4febc736af03583` |
| Government rules | `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2` |

**Reused evidence.** The [G2D federal gate](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) covers 468 T01 and 366 T02 historical groups plus 21 controls and 48 restored groups. The retained [R1](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md) gap, cash, mixed, supplemental cases and NIIT files matched their published hashes. Federal domain, rules, persistence, dependencies and build remain identical to G2D. Shared UI and controller changes received fresh targeted verification. The previous bounded run recorded 7,539 passes, 35 inherited skips and two desktop errors, with 222/222 passing after correction. Two inherited `StateTaxPerformanceAuditTest` exclusions remain unresolved. These are historical observations. No full bounded rerun was needed for this desktop increment under the approved testing plan. Run it at estimator closure.

## File inventory

* Production under `src/main/java/com/daviddunn/retirementplanner/` — `app/projection/TaxPolicyResolution.java`, `ui/MainWindow.java`, `ui/controller/ApplicationController.java`, `ui/views/AssumptionsView.java`, `ui/views/BasicStateTaxEstimatorPane.java`, `ui/views/PlanningModeView.java`.
* Tests under `src/test/java/com/daviddunn/retirementplanner/ui/controller/` — `EstimatorRestorationTest.java` and `EstimatorDesktopTest.java`.
* Under `docs/` — this report, `TAX-CONFIG-B2-EST-RESTORE-1-NATIVE-WINDOWS-ACCEPTANCE.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv` (StateApplicability only), `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md` and `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`. The permanent compatibility register is unchanged.
