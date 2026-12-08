# B5-B2F Basic UI admission and asynchronous lifecycle certification

## Scope and checkpoint

B5-B2F tests immediate Basic refusal separately from admitted financial work. The staged Basic work uses frozen inputs and an existing controlled worker ticket. Complete schema-21 publication stays gated. Predecessor production routing is restored for delivery.

Branch `main`. HEAD, `origin/main` and peeled `state-est-b1-b4-certified` were `23a3c6eea1866b65139be558b1711817adc2b2dd`. Peeled B0 was `4a80b46ded1cb56042776ad164b809498421076d`. Index empty. Prior phase files, detached Basic execution and the B5-B2E experimental patch were present. The B5-B2E patch was inspected as historical evidence. It was neither applied nor used as the staging mechanism.

<details>
<summary>Initial Git inventory</summary>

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
?? docs/b5b2e-staged-controller-tests.patch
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

## Six-case coverage map

The previous Gate A ran 137 cases. The five ArkansasProjectionFailureUiTest failures and one ArkansasWorkflowUiTest failure waited for events from the detailed worker after immediate Basic admission had already refused. These checks were not meaningful indicators of whether a worker should exist. The final staged suites retain the detailed-controller tests in a scoped predecessor-policy test harness. Their pricing, pension, warning and ownership assertions remain intact. The scoped switches live only in the test hunks. Ordinary candidate execution has no detailed fallback.

| Prior detailed case | Invariant retained | Candidate Basic replacement |
|---|---|---|
| ArkansasProjectionFailureUiTest.explicitRetryCanWarnAgainButViewChangesAndSupersessionDoNotRepeatWarnings | Detailed retry and owner/current gating | Input-only Arkansas retries show Review and Apply without submitting work. Explicit Recalculate owns Basic submission. Superseded Basic ticket completion cannot publish |
| ArkansasProjectionFailureUiTest.failureWaitsForAnOwnedModalAndAClosedOwnerCannotDisplayDeferredWarning | Existing detailed owner-modal deferral | Real admitted Basic worker completion uses the same warning class. An owned modal blocks display. Releasing the blocker with the owner visible displays the warning; owner closure suppresses it |
| ArkansasProjectionFailureUiTest.queuedCancellationAndPlanDepartureSuppressWarningsAndClearFeedback | Detailed worker cancel UI and owner departure | Cancel a queued Basic ticket before worker entry; cancel in-flight work through supersession and owner closure; assert obsolete completion plus accepted-source preservation |
| ArkansasProjectionFailureUiTest.realProjectionWarningAcknowledgesAndKeepsRecoveryAndHistoryAvailable, both original invocations | Detailed acknowledgment, recovery controls, prior history | Immediate refusal remains inline. An admitted Basic worker failure can display an owner-bound warning; the accepted graph remains identical |
| ArkansasWorkflowUiTest.loadedPlanProjectsThroughResultsSummaryAndReviewsTheLivePension | Detailed worker cancellation and pension-origin review; independent pension editor coverage also runs | Open a real input-only Arkansas plan, show Review and Apply, retry without creating a ticket. Supported ordinary Arkansas IRA and cash requests use Basic worker execution. Basic does not enter pension-specific detailed pricing |

## Candidate routing and worker ownership

The candidate resolves explicit Basic/ON before the detailed Arkansas route; Advanced/ON retains existing detailed admission, both OFF modes retain federal-only calculation, and loaded legacy history retains original restoration. The Results Recalculate command is the Basic submission boundary. General plan refresh invalidates outstanding work and refreshes actions while preserving accepted presentation. Missing or draft settings, residence mismatch, spouse, enabled conversions, conditional benefits and unsupported account/ownership are checked before submitting to the worker. This candidate does not broaden supported Basic shapes. The detached estimator still enforces its rule-year and typed-income domain.

Admission freezes accepted Basic settings, plan and embedded government-rule bytes. Admitted work enters the existing AnalysisResultStore worker queue and carries the existing owner thread, plan identity, epoch, revision and tax preference binding. Completion also compares current accepted Basic assumptions to the frozen assumptions. Cancellation is cooperative at the before/after-engine boundaries; closed, canceled, stale and superseded requests can never be accepted. There is no claim that cancellation interrupts the financial engine in the middle of an annual calculation.

The candidate uses a distinct publication-gated completion status. The existing CompleteProjectionSnapshot gate remains unchanged. Neither a shortfall nor a completed annual result is sent to a publisher. MainWindow uses existing progress and owner-scoped warning classes and blocks fresh candidate analyzer launch. Historical analyzer behavior remains available on its original restored policy.

## Deterministic lifecycle and accepted presentation

The staged tests use the real ResultStore worker, a queue blocker, and latches at entry to the real Basic engine. They check canceled work before start, pending request supersession with a different frozen rate, stale completion ordering, and cancellation at owner acceptance after the calculation returned. An admitted latest result reaches the gated status and preserves the prior UUID, projection, chart and summary. The tests assert current edited inputs are financially inapplicable. The owner closure test hides the real Recalculate window while its worker is pending. The modal test forces a controlled exception after real engine execution and exercises existing warning deferral in both open and closed owner scenarios.

The staged PDF case uses the Results screen's existing View and Save handler. It records the detailed accepted report and chart, edits the balance before an immediate refusal, then admits a candidate that is canceled while queued. The original PDF text, financial source, chart and detailed tax disclosure survive. Existing live and detached funding arithmetic, pension editor assertions and historical evidence are outside the change.

## Test results

**CANDIDATE GATE A CERTIFIED. CANDIDATE GATE B CERTIFIED.** The final Gate A ran 147 cases with zero failures, errors or skips, Maven exit 0. Final Gate B ran 475 cases with zero failures, errors or skips, Maven exit 0. This included all 54 persistence, 33 original PDF (plus one staged PDF), 31 B0 and 173 federal-only cases. The detached Basic two-year oracle and schema-21 refusal checks passed.

**IMMEDIATE REFUSAL CERTIFIED** for the exercised unset, draft, residence, conversion/bracket-fill and unsupported account cases. **ASYNC LIFECYCLE CERTIFIED** for the exercised staged worker and owner lifecycles. **PRESENTATION PRESERVATION CERTIFIED** for the accepted summary/chart/Results PDF scenarios above.

Intermediate work found six Gate B errors in controller cases that intentionally exercise predecessor combined/survivor behavior. The test setup now selects the existing detailed route explicitly for those cases. The full final Gate B was rerun. An initial additional Gate A negative fixture mistakenly set custom taxable income on a fixed strategy. That test setup was corrected before rerunning the complete final Gate A.

## Reproduction and final files

The durable staged change is `docs/b5b2f-async-candidate.patch`. It contains only temporary production and test hunks, with ordinary context. Apply with `git apply --check docs/b5b2f-async-candidate.patch` then `git apply docs/b5b2f-async-candidate.patch`. Run Maven using IntelliJ's bundled executable and repository-local Codex dependency path from AGENTS.md.

The restored preimages below use `git hash-object --path=<path> <path>` so the comparison respects the repository's line-ending filters.

```text
1e5456812d6071179ccf0e6ac0dab59f75ac8dbd src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
006e440107c30966bee87efbd632c8c6d408f0de src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
b470f3f6e2d50acaded0c6ba4cad992f8546ee58 src/test/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionFailureUiTest.java
44f960e0b3ba92772f58ca3ff400026e0dab530a src/test/java/com/daviddunn/retirementplanner/ui/ArkansasWorkflowUiTest.java
97307ecbae527e212290321cc0c87c97c6c0c27f src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
700ae836072e821ebcbd981b5e24e74f3534ddc3 src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java
f761b3d870a254ac2792ae53185a46ca735f2e69 src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
absent src/test/java/com/daviddunn/retirementplanner/ui/BasicCandidateLifecycleTest.java
2d4e402c708bbc846a09e29591695d23415ea94a src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java
```

Gate A selector:

```text
SpousalLiveAdmissionSafetyTest,SpousalAdmissionFreshnessTest,RothSchedulingConfigurationTest,RothSchedulingExecutionTest,ArkansasWorkflowUiTest,ArkansasProjectionFailureUiTest,ArkansasControlledWorkflowTest,ArkansasSocialSecurityLaunchTest,CalculationModeUiTest,FederalRetirementFoundationTest,BasicEstimatedLiveProjectionTest,ProjectionPdfExportTest,BasicCandidateLifecycleTest
```

Gate B selector:

```text
ProjectionSnapshotPersistenceTest,ProjectionPdfExportTest,LegacyDetailedStateHistoryFixtureTest,AdvancedStatePreservationBaselineTest,CalculationModeHistoryTest,RothSuccessionHistoryTest,FederalOnlyExecutionTest,SpousalAdmissionFreshnessTest,SpousalLiveAdmissionSafetyTest,CombinedSpousalExecutionTest,RolloverIraSpousalExecutionTest,SurvivorIraRothExecutionTest,ArkansasHistoryUiTest,BasicEstimatedReplayContractTest
```

Reverse with `git apply -R --check docs/b5b2f-async-candidate.patch` then `git apply -R docs/b5b2f-async-candidate.patch`. Do not run restored tests with the staged route present. Test-only predecessor policy choices in the patch permit exact original checks of the detailed Arkansas and legacy survivor controller without adding an ordinary production selection path. The separately admitted Basic tests use the normal candidate route.

Final phase artifacts are this report and the context patch. Candidate source hunks are withdrawn. No unstaged prior financial source or artifact was replaced.

**PRODUCTION RESTORED. NOT YET LIVE.** Context-aware reverse and reapplication checks passed. No staged production or test callers remain in active Java source. The complete snapshot gate is intact. The normalized ArkansasProjectionFailureUiTest worktree blob equals HEAD despite a Git status stat entry after reversal. The B0 Michigan fixture hashes and bundled government rules hash still match their predecessor values. The index remains empty.

The restored focused suite passed 591 cases with zero failures, errors or skips, Maven exit 0. Its first run reached 590 passes with one error and Maven exit 1 when JUnit could not delete a Windows settings temporary file still held open. The unchanged selector and source passed on retry. The test's financial and snapshot assertions had completed before the cleanup error.

The restored bounded suite ran 6,626 cases with 6,591 passes, zero failures, zero errors, 35 skips and Maven exit 0. Its selector matched SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The approved exclusions were preserved.

## Next gate

After separately approved resumption, integrate cancellation checkpoints if mid-calculation termination is required, complete immutable economic replay and canonical result construction, and rerun both gates plus full Save/Open/Save As, History Swap, rules and tampering tests through the live acceptance path. Native Windows acceptance remains deferred. No work on B5-C or B6 is included.
