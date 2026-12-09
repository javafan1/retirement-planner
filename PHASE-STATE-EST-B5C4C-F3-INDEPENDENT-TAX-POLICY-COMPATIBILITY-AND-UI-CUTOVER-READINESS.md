# B5-C4C-F3 independent tax-policy compatibility and C4D readiness

## Verified baseline and scope

Local main, origin/main, GitHub main and the peeled state-est-b5-c4c-f2-certified tag resolve to c16c102d311d7f257ab1adf2b868caa22890ad89. The F2 annotated tag object is 5c05277e3a17f54eb43bbe06bb90a4fb5091e064. Its parent is the F1 certified commit 1ab5a861370a6cb67969613ee9c0818faeebb7ce. The F2 checkpoint contains the 11 approved files. F2 logs show 559 focused passes and 6,648 bounded passes, with 35 approved skips and no final failures or errors.

The index was empty and the preflight whitespace check passed. There was no active merge or rebase. The existing worktree consisted of modified AGENTS.md, the untracked State-Est A architecture report, seven earlier B5 implementation or activation reports, C1 and C3 audits, the C4C blocker report, and three experimental patches under docs/. Those paths are excluded.

```text
 M AGENTS.md
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
?? PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
?? PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? docs/b5b2g-publication-candidate.patch
```

## Reuse and policy matrix

The immutable C4A option enums and F1 version 1 plan record already represent all six selections. The JSON repository, controller Save and Save As, canonical input copies, role manifest, and production reopen already carry the policy and residence. F3 adds production persistence coverage for every pair, a separate test for absent legacy mode, and controlled refusals for invalid wire data. The state wire ID remains 50_STATES. The saved estimator inputs are retained even for a policy that cannot execute.

| State | NIIT | Saved | Execution and remaining gate |
| --- | --- | --- | --- |
| Off | Off | Yes | Certified legacy federal-only execution. Explicit independent routing and accepted provenance must be bridged before C4D enables this pair. |
| Off | On | Yes | Certified independent F1 execution within its existing admission domain. |
| Estimator | Off | Yes | Certified legacy Basic estimator. Its existing execution and accepted replay must be reachable under explicit policy in the same atomic C4D change. |
| Estimator | On | Yes | Explicit execution refusal. Separate financial certification would be required. |
| Detailed State Calculations | Off | Yes | Certified independent F2 execution for its existing Michigan domain. Other states refuse. |
| Detailed State Calculations | On | Yes | Certified legacy Advanced detailed execution. Independent routing and accepted provenance are C4D prerequisites. |

New plan initialization applies the legacy default only when both the independent binding and the legacy mode are absent. F1/F2 can still use the separately retained certified Advanced retirement capability. The independent execution entry returns a policy-specific refusal for deferred pairs. The existing Assumptions screen rejects edits to legacy mode on independently configured plans before applying any assumptions. The visible controls stay in place.

## Compatibility, history and provenance

Versions 1–3 retain their original readers and policy meaning. Version 4 retains the F1 federal-only NIIT-calculated and F2 detailed Michigan NIIT-not-modeled identities and canonical evidence. Neither frozen rule payload, financial engine, accepted projection codec, annual model, nor report exporter changes in F3. F1 binds frozen federal and NIIT rules. F2 binds frozen ordinary and Michigan rules and refuses NIIT receipt presence. Results and PDF continue to use the accepted source. The Basic estimator retains its live UI, accepted rules, and historical identity. Original detailed Basic histories continue to use the actual retained detailed policy.

The pure C4A LegacyTaxPolicyCompatibility mapping applies to fresh known configurations only. Basic with state off maps to Off/Off, Basic with state on maps to Estimator/Off, Advanced with state off maps to Off/On, and Advanced with state on maps to Detailed/On. A missing legacy mode remains ambiguous. Historical execution defers to the original evidence. F3 does not perform migration or change historical documents. At cutover, explicit plan migration should use the existing pure interpreter, require resolution of ambiguous input, and retain prior accepted snapshots unchanged.

Production tests exercise the six saved pairs through the real controller prepared Save As, repository, plan departure and reopen. They assert policy values, residence, estimator inputs and expected source and copy identities. Unsupported selections stay editable and readable, and produce no accepted snapshot. Role swap tests cover independent versus independent, F1 versus legacy, F2 versus legacy, and legacy detailed versus estimated histories. Swap restores the selected source as a whole, including its original policy, rather than mutating the previous plan or replaying it with a new choice. Existing tests protect cancellation, stale results, tampered rules, changed policy, annual evidence, and source identity.

The existing application gate ApplicationController.blocksFreshBasicAnalysis blocks new analysis while an independent plan or accepted current/baseline source is selected. Existing fingerprints stay unchanged. A future analyzer release must bind scenario identity to the explicit pair, residence, applied source identity, and frozen rules, and certify financial admission under that policy. No analyzer enters a new route in F3.

## Financial invariants

The retained F1 fixture covers AGI $300,000, ordinary tax $49,468, NIIT $218.88, total federal $49,686.88, Medicare $10,639.20, checking funding $45,926.08, ending investable assets $1,454,073.92 and zero state tax and RMD. F2 covers $12,000 pension, $6,100 Michigan taxable base, $259.25 state tax, $9,740.75 closing checking, zero federal ordinary tax and NIIT not modeled. The F2 retained cash fixture covers $11,740.75 entering year two, $1,174.08 rounded growth, and $24,655.58 retained cash at year end.

Existing Basic estimator tests retain funding of $5,023.81 in both years. Federal tax remains $3,222.8572 and $3,222.856864, state tax $1,800.95 each year, IRA balances $54,976.19 and $9,952.3828, and retained cash $0.0028 and $0.003136. The adjacent lower cent remains insufficient. Existing detailed-state and Arkansas tests continue to use their original solvers and admissions.

## C4D atomic cutover audit

| Responsibility | Current source seam | C4D action |
| --- | --- | --- |
| Legacy choices | ApplicationSettingsDialog mode and state tax controls at lines 27–32, ApplicationSettingsService.savePreferences, AssumptionsView mode editor around lines 279–296 | Install two persisted plan controls, with existing preferences used only as captured migration input where genuinely known. Remove calculation dependence on global toggles in the same release. |
| Residence and estimator editing | AssumptionsView residence selector around lines 498–511, tax layout around 736, refreshResidenceChoices, BasicStateTaxEstimatorPane | Drive visibility and allowed inputs from the plan selection while keeping residence and estimator assumption acceptance separate. Preserve existing detailed options and admissions. |
| Legacy NIIT and dispatch | FinancialCalculationPolicy, ApplicationController.getCurrentProjection, beginBasicProjection, beginIndependentTaxProjection, AnnualStateTaxPolicy | Route from the explicit pair with unchanged admission and funding. Bridge legacy federal-only Off/Off, Basic estimator Off, and Advanced detailed On before removing their current routes. Each needs actual accepted source validation and policy-specific replay. Keep retirement capability admission separate from the two selectors, so removing the editable legacy mode cannot implicitly broaden or narrow a certified retirement path. |
| New plans and edit transactions | MainWindow wizard around line 1617, NewRetirementPlanWizard, ApplicationController.newUserPlan, AssumptionsView.applyChanges and updateDirty, MainWindow change callbacks around lines 186–216 | Establish the complete immutable pair in creation or an explicit migration. Commit validated edits together and advance revision/epoch and stale-result checks. |
| Save, Open and restore | ApplicationController.preparePlanSave, finishPlanSave, open, prepareProjectionSwap, commitProjectionSwap, JsonRetirementPlanRepository | Continue copying the exact binding and restoring the selected role's complete historical inputs. Keep protected editing behavior for sources that cannot safely enter a new route. |
| Accepted display and export | CompleteProjectionSnapshot, ResultsSummaryView.prepareProjectionPdfReport and exportProjectionPdf, ProjectionPdfExporter | Keep accepted source labels distinct for original detailed, estimator, federal-only, and NIIT status. Do not use today's editable choices to label prior results. |
| Analyzers | MainWindow admissions around lines 423–498, ApplicationController.blocksFreshBasicAnalysis, AnalysisFingerprintService, MonteCarloFingerprintService | Keep independent sources inadmissible until policy-aware scenario admission and fingerprints have separate certification. |

C4D can immediately route only F1 and bounded F2 under the currently certified independent accepted contracts. The three legacy routes above need a bridge with original parity and production replay tests before the old controls are removed. Estimator plus NIIT on remains refused. No additional detailed states are enabled by the 50_STATES wire value.

## Changed paths and verification

- src/main/java/com/daviddunn/retirementplanner/domain/tax/IndependentPlanTaxPolicy.java
- src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
- src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
- src/test/java/com/daviddunn/retirementplanner/ui/controller/IndependentTaxPolicyPersistenceTest.java
- src/test/java/com/daviddunn/retirementplanner/ui/views/CalculationModeUiTest.java
- This report

IntelliJ bundled Maven runs offline with the repository-local cache. The unchanged target/r2a4-suite-selector.txt hashes to 57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9. The bounded run uses this selector and -Dsurefire.timeout=1200, preserving all existing benchmark, performance, capacity, longevity and Monte Carlo exclusions.

| Run | Passed | Failures | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| Initial development compile | 0 | Compilation blocked by UTF-8 BOM | | |
| Initial persistence test run | 11 | 0 | 0 | 0 |
| Initial expanded focused | 673 | 0 | 1 | 0 |
| Second expanded focused | 673 | 0 | 1 | 0 |
| Targeted Assumptions guard | 1 | 0 | 0 | 0 |
| Final focused | 674 | 0 | 0 | 0 |
| Bounded | 6,662 | 0 | 0 | 35 |

The new test source was saved without a UTF-8 BOM after the initial compile. The initial expanded focused run hit a null JavaFX lookup in the new Assumptions test because the control was outside a realized scene. The second run showed that directly setting the value on the unrealized control had not invoked the edit action. The final test uses the existing control and its explicit Use Selected Mode action, then verifies the refusal and unchanged plan. The production guard and financial expectations stayed the same. Logs are under target/b5c4c-f3-*.log. The focused selector includes IndependentTaxPolicyPersistenceTest; CalculationModeUiTest; TaxCalculationOptionsTest; ProjectionPdfExportTest; ProjectionSnapshotPersistenceTest; ProjectionSwapTest; IndependentTaxProjectionTest; FrozenNiitRulesTest; NonqualifiedAnnuityFinancialTest; BasicEstimatedLiveProjectionTest; BasicEstimatedReplayContractTest; AdvancedStatePreservationBaselineTest; FederalOnlyExecutionTest; MichiganAttributedGoldenTest; ArkansasControlledWorkflowTest; LegacyDetailedStateHistoryFixtureTest; RetainedProjectionCodecTest; AnalysisFingerprintTest. Both final runs exited zero. The 35 approved skips match F2 by test class and count across 23 classes. All 15 excluded paths matched preflight byte hashes. F3 passed automated certification. The post-push ref log is target/b5c4c-f3-checkpoint.log. C4D is outside F3.
