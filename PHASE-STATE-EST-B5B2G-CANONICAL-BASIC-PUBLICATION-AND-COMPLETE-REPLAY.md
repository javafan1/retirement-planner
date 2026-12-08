# B5-B2G canonical Basic publication and complete replay

## Status and preflight

**FAILED / NOT CERTIFIED for live activation.** The candidate published the supported financial cases in tests, independently replayed the complete graph, and passed both designated gates. The broader approved bounded selector exposed startup, new-plan, wizard, history and analyzer workflow failures. The context-aware candidate was withdrawn and the predecessor schema-21 publication barrier restored. Native Windows acceptance is deferred.

Branch `main`, HEAD and `origin/main` `23a3c6eea1866b65139be558b1711817adc2b2dd`; peeled B1–B4 tag at HEAD; peeled B0 tag `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty. B5-A through B5-B2F were present in the worktree. The nine patch paths matched the predecessor report's normalized Git preimages, including the expected absence of the new test. Context-aware `git apply --check` passed. The B5-B2F controller, UI and fixtures were applied through that verified patch.

<details>
<summary>Initial worktree inventory</summary>

```text
 M AGENTS.md
 M src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
 M src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxIncomeAttribution.java
 M src/main/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotComponents.java
 M src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeAcceptanceFixturesTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeHistoryTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementFoundationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraSpousalExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionHistoryTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/SpousalLiveAdmissionSafetyTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/roth/RothSchedulingConfigurationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/roth/RothSchedulingExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionFailureUiTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/ArkansasWorkflowUiTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/controller/ArkansasControlledWorkflowTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasSocialSecurityLaunchTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/CalculationModeUiTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/SpousalAdmissionFreshnessTest.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2B-IMMUTABLE-GOVERNMENT-RULES-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2C-LEGACY-HISTORY-FIXTURE-ISOLATION-AND-REGRESSION.md
?? PHASE-STATE-EST-B5B2D-FRESH-BASIC-POLICY-MIGRATION-AND-ARKANSAS-RECONCILIATION.md
?? PHASE-STATE-EST-B5B2E-FRESH-SPOUSAL-ROTH-ADMISSION-AND-ACCEPTED-RESULT-PRESERVATION.md
?? PHASE-STATE-EST-B5B2F-BASIC-UI-ADMISSION-ASYNC-LIFECYCLE-CERTIFICATION.md
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java
?? src/main/java/com/daviddunn/retirementplanner/domain/rules/BasicEstimatedGovernmentRules.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedGovernmentRulesTest.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedLiveProjectionTest.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixtureTest.java
?? src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java
```

</details>

## Execution and acceptance

| Fresh profile | Execution |
|---|---|
| Basic / state tax OFF | Existing federal-only path |
| Advanced / state tax OFF | Existing federal-only path |
| Advanced / state tax ON | Existing detailed path, including controlled Arkansas where admitted |
| Basic / state tax ON | Rules-bound Basic estimated worker |
| Frozen historical Detailed Basic | Original validation and execution policy |

The staged Basic worker accepts ordinarily supported single-person IRA and cash plans with accepted residence-bound Basic assumptions. Checking, Savings and Taxable Other cash can fund the same calculation as Traditional IRA distributions. Unsupported spouse, conditional benefits, conversions, bracket fill, and unsupported account types are refused before submission. The financial engine governs remaining rule-year and typed-income admissibility. Brokerage, Roth funding and unsupported Social Security or tax receipts remain **UNSUPPORTED**. No formulas, catalogs, B0 resources, thresholds or allocation priority were extended.

The worker freezes the accepted inputs and exact government rules before execution. The existing annual engine forms the external household cash pool from unspent recognized cash receipts. Post-spending portfolio cash is represented in the portfolio capacity, not added again to external funds. The covering solver receives each eligible account once and reprices the actual final receipts. Its adjacent-cent check precedes immutable annual capture. Fractional source debits and fractional retained cash carry forward. No duplicate estimator or funding solver was added.

Complete snapshot version 3 binds executable Basic policy to schema-21 annual evidence and a SHA-256-covered frozen envelope. The record constructor independently restores the original input and embedded rules, runs the entire detached horizon, rebuilds the retained years, asset history, summary and people, and rejects differences. It checks the same complete-document, horizon and account size limits as legacy snapshots. Legacy formats 1 and 2 still reject Basic estimated evidence. The version-3 restore path re-executes from retained rules. It never calls the new-run rule selector. Legacy digests continue to use their original documents.

The existing worker completion validates the owner thread, active ticket, revision, epoch, owner, tax preferences, canonical plan and accepted Basic assumptions before the existing `attachSnapshot` call. It builds the result and chart before owner acceptance. Cancel before worker start, cancel with pending work, supersession, closure, and cancellation between completion and owner acceptance protect the previous graph. Recalculate remains the explicit submission boundary. Fresh Basic analysis and analysis on an estimated current or baseline projection are blocked. Frozen detailed associations continue to use their existing admission paths. The Basic financial input digest incorporates the effective plan, accepted estimate policy and embedded rules. Save As can rebind a storage owner while preserving projection UUID and economic digest.

## Financial oracles and persistence

The controlled two-year case uses opening IRA 100,000, annual spending 40,000, zero growth and inflation, a 4% planning rate and full pretax inclusion. The live controller checks these independent expectations.

| Output | First year | Second year |
|---|---:|---:|
| IRA spending | 40,000.00 | 39,999.9972 |
| Tax funding | 5,023.81 | 5,023.81 |
| Federal AGI | 45,023.81 | 45,023.8072 |
| Federal tax | 3,222.8572 | 3,222.856864 |
| Basic estimate | 1,800.95 | 1,800.95 |
| Closing IRA | 54,976.19 | 9,952.3828 |
| Exact retained cash | 0.0028 | 0.003136 |

At 5,023.80 the independently computed federal plus rounded estimated state liability is greater than the draw in both years. The first retained residual funds 0.0028 of the second year's spending. The predecessor exact ledger checks remain in place.

Live tests exercise cash-funded estimates of 1,600, zero, and 1,200 with a 10,000 deduction. The mixed test checks a 1,680 state estimate and 4,540 funding debit. The admitted zero-rate case keeps the estimated schema. A second request with all cash removed verifies the covering failure retains the accepted result. The two-year path uses normal Save, Save As and reopen and compares frozen assumptions/rules, economic digest, annual graph, summary and chart. Four swap directions exercise estimated California history against frozen detailed Florida histories in both modes. California remains available only through an admitted estimator in these tests. The existing detailed policy correctly refused the first attempt to use California as the detailed fixture.

The rules test changes the selected new-run fixture without modifying production resources, reopens both saved results and requires the original rules payload and digest. The existing independent government-rules tests cover the federal, Medicare and RMD consequences of the alternative fixture. Version, policy, frozen input digest, embedded payload/digest, annual tax, account balance, cash residual, people, non-investable assets and summary mutations are rejected through deserialization and complete validation. B5-A annual mutation checks separately protect typed income evidence and settlement structure. The staged Results workflow retains accepted-source View and Save PDF after refusal and cancellation. Predecessor Results Summary, Year Details and PDF labels distinguish Basic estimated tax from detailed and OFF results.

## Test gates and worktree

The live integration selector passed 38 cases. Final Gate A passed 153 cases. Final Gate B passed 475 cases, including all 54 persistence, 33 original PDF, 31 B0 and 173 federal-only cases. The focused financial selector passed 635. Each run had zero failures, errors and skips, Maven exit 0.

The first swap fixture attempted detailed California and was correctly refused by the legacy route. Switching its detailed side to Florida preserved a meaningful cross-residence swap without expanding admission. The next attempt's three shortfall checks initially expected an ordinary spending insufficiency result. The existing Basic funding solver instead reports a typed tax-cover refusal. The final test verifies that failure and that no new graph is attached.

The Michigan Advanced and Basic B0 fixture SHA-256 values were `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` and `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5`. The bundled government-rules payload was `CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2`.

The unchanged approved bounded selector matched SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. It ran 6,645 cases with 6,546 passes, 13 failures, 51 errors, and 35 skips. Maven exit 1. The 64 unsuccessful cases were outside Gates A and B.

| Class | Failed assertions | Errors | Observed boundary |
|---|---:|---:|---|
| FederalOnlyDesktopHistoryTest | 0 | 1 | Test switched from OFF to fresh Basic/ON and used the old detailed controller to construct the comparison snapshot. The OFF annual graph assertions had already passed |
| RolloverIraHistoricalBoundaryTest | 8 | 0 | Fresh Basic refusal preceded the predecessor's detailed rollover refusal type |
| ApplicationControllerTest | 2 | 0 | Incomplete plan accession threw before the existing readiness return; the positive fixture also expects fresh Basic to project a couple and brokerage |
| BreakEvenControllerTest | 0 | 3 | Fresh unsupported Basic was used to manufacture legacy detailed current/baseline comparison fixtures |
| MonteCarloComparisonViewTest | 0 | 1 | Analyzer availability expected on a new Basic profile |
| StartupProjectionRestorationTest | 1 | 0 | Recovery startup received a Basic admission exception for the deferred plan |
| StartupSplashViewTest | 2 | 0 | Opening a new window with a deferred plan received the Basic admission exception |
| AssumptionsMainWindowTest | 0 | 2 | Existing accepted detailed cache setup used fresh Basic |
| RothConversionMainWindowTest | 0 | 3 | Detailed conversion setup or synchronous publication expected on unsupported fresh Basic |
| SinglePersonHouseholdUiTest | 0 | 3 | Old Basic setup and analyzer eligibility expected without accepted new inputs |
| CompleteWizardEndToEndTest | 0 | 2 | First new-plan projection expected immediately after creation |
| NewPlanFundingFailureTest | 0 | 5 | Fresh Basic wizard expects detailed or federal-only funding outcomes and prior feedback lifecycle |
| NewPlanWizardLifecycleTest | 0 | 4 | New/cancel and funded creation fixtures expected the old accepted projection cache |
| SpousalProjectionDesktopProvenanceTest | 0 | 5 | Fresh Basic wizard expected specialized spouse publication |
| StateTaxWizardIntegrationTest | 0 | 22 | Test dereferenced synchronous projections for new plans without an accepted estimate |

The readiness ordering and the integration of deferred wizard/startup behavior are genuine controller issues. The other failing expectations require explicit policy disposition and test-fixture selection; a broad detailed fallback would violate the approved profile. No numerical difference in the designated B0 or federal-only financial oracle was observed.

The candidate touched the following Java paths. Reversal removed these phase edits from active Java source while preserving prior work. `docs/b5b2g-publication-candidate.patch` retains the tested delta, and a context-aware reapplication check passed against the restored worktree. The only new retained contents are that patch and this report. Tracked and untracked whitespace checks passed, and the index is empty.

+- `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionFailureUiTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/ArkansasWorkflowUiTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/BasicCandidateLifecycleTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java`
- `src/main/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotComponents.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedLiveProjectionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedGovernmentRulesTest.java`
- `PHASE-STATE-EST-B5B2G-CANONICAL-BASIC-PUBLICATION-AND-COMPLETE-REPLAY.md`

## Next approval

After withdrawal, the restored-path selector ran 214 cases with 213 passes, zero failures, zero errors and one skip, Maven exit 0. It covered the first thirteen affected classes listed above plus persistence, PDF and detached Basic live-oracle tests. The broader bounded result above is for the candidate, and a second restored bounded run was outside this stop gate.

Before another activation attempt, keep incomplete or recovering plans at the existing readiness return, and handle newly created admitted Basic plans and pending workers explicitly instead of relying on synchronous availability of a detailed result. Move legacy rollover and history comparison setup to genuine detailed-policy fixtures. Give fresh Basic wizard and analyzer cases explicit supported, deferred, or refusal assertions. Re-run the unchanged bounded selector in addition to both designated gates before requesting native acceptance.

Live user acceptance requires an explicit native Windows result after automated certification. Verify accepted Florida zero, Michigan and California rates, federal-only and supported Advanced including Arkansas, ordinary IRA and cash funding, two-year fractional balances, admission diagnostics, snapshot/summary/chart/PDF identity, Results Summary and Year Details labels, Save/Open and Save As, both history pairs, cancellation and owner closure, and light/dark styling. This phase records no native acceptance. Unsupported expanded account, inheritance, brokerage basis, NIIT and bracket-fill work remains **DEFERRED** to authorized later phases. No commit, tag or push is authorized.
