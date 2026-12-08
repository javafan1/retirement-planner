# B5-B2H startup, wizard and readiness reconciliation

The reproduced 64-invocation baseline identified a readiness ordering defect and stale workflow assumptions about synchronous Basic results. The controller now keeps passive startup and plan creation outside live Basic execution and leaves explicit Recalculate as the only fresh Basic worker entry. Detailed historical, rollover, comparison and wizard-finance assertions retain their original policy. All automated gates passed. The candidate awaits native Windows acceptance.

## Baseline and scope

Branch `main`. HEAD and `origin/main` `23a3c6eea1866b65139be558b1711817adc2b2dd`. The annotated B1–B4 tag peels to HEAD and B0 to `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty. The B5-B2G patch matched its expected 13 paths and normalized working-tree preimages. It applied with normal context after `git apply --check`. The approved bounded selector SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`.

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
?? PHASE-STATE-EST-B5B2G-CANONICAL-BASIC-PUBLICATION-AND-COMPLETE-REPLAY.md
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? docs/b5b2g-publication-candidate.patch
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

## Initial unchanged candidate bounded run

Initial candidate bounded run reproduced all 64 failures. 6,645 attempted, 6,546 passed, 13 failures, 51 errors, 35 skipped. Maven exit 1. See `target/b5b2h-initial-bounded.log` for full stacks.

## Individual dispositions

| Class | Invocation as recorded by JUnit | Observed outcome | Disposition | Focused | Bounded |
|---|---|---|---|---|---|
| FederalOnlyDesktopHistoryTest | `acceptsOnlyReplayableFederalOnlyGraph(StateTaxJurisdiction, Path)[2]` | ERROR. BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 1 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[1]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[2]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[3]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[4]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[5]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[6]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[7]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| RolloverIraHistoricalBoundaryTest | `existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(boolean, boolean, boolean)[8]` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception type thrown, expected: <SpousalIraRmdUnavailable> but was: <BasicProjectionUnavailable> | 2 | Passed | Passed |
| ApplicationControllerTest | `incompleteNewPlanDoesNotAttemptProjection` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception thrown: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 3 | Passed | Passed |
| ApplicationControllerTest | `completingBirthDatesAllowsProjectionAndNewPlanClearsIt` | FAILURE. org.opentest4j.AssertionFailedError: Unexpected exception thrown: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| BreakEvenControllerTest | `breakEvenComparisonKeepsCurrentAndSavedBaselineReductionPoliciesIndependent` | ERROR. BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 4 | Passed | Passed |
| BreakEvenControllerTest | `normalComparisonWorkflowCapturesIndependentElectionsAndDifferentHorizons` | ERROR. BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 4 | Passed | Passed |
| BreakEvenControllerTest | `twentyFiveYearSeventySixtyTwoVsSeventySeventyContextDoesNotChangeAnyMetric` | ERROR. BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 4 | Passed | Passed |
| MonteCarloComparisonViewTest | `actionAvailabilityFollowsBaselineAndSingleAnalysisRemains` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <false> but was: <true> | 5 | Passed | Passed |
| StartupProjectionRestorationTest | `damagedLastPlanIsRecoverableAndNeitherFileIsOverwritten` | FAILURE. org.opentest4j.AssertionFailedError: expected: <null> but was: <BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating.> | 3 | Passed | Passed |
| StartupSplashViewTest | `splashAndNewMainShareThemeSettingsTitleAndPreviewRollback(ApplicationTheme)[1]` | FAILURE. org.opentest4j.AssertionFailedError: expected: <null> but was: <BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating.> | 3 | Passed | Passed |
| StartupSplashViewTest | `splashAndNewMainShareThemeSettingsTitleAndPreviewRollback(ApplicationTheme)[2]` | FAILURE. org.opentest4j.AssertionFailedError: expected: <null> but was: <BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating.> | 3 | Passed | Passed |
| AssumptionsMainWindowTest | `invalidApplyAndSaveDoNotChangeModelCacheRevisionTitleOrDisk` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| AssumptionsMainWindowTest | `successfulApplyRefreshesCacheAndRevisesExactlyOnceAndCancelKeepsTitleDirty` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| RothConversionMainWindowTest | `applyThenCancelPreservesAppliedUnsavedValueAndOtherDrafts` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| RothConversionMainWindowTest | `invalidApplyAndSaveLeaveModelCacheRevisionAndDiskUntouched` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| RothConversionMainWindowTest | `summaryApplyUsesTheSameModeledDestinationTransaction` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <1> but was: <0> | 6 | Passed | Passed |
| SinglePersonHouseholdUiTest | `currentUiPlanPersistsEditsReprojectsAndUsesOnlyPrimaryIncomeAndRmds` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 7 | Passed | Passed |
| SinglePersonHouseholdUiTest | `normalWindowLoadsSingleResultsAndEnablesMonteCarlo` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 7 | Passed | Passed |
| SinglePersonHouseholdUiTest | `uiCreatedSavedReloadedPlanRunsFixedLongevityAndPairedMonteCarlo` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 7 | Passed | Passed |
| CompleteWizardEndToEndTest | `fileNewThroughDialogsCreatesNormalTabsPersistsProjectsAndAnalyzes(boolean)[1]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <30> but was: <0> | 8 | Passed | Passed |
| CompleteWizardEndToEndTest | `fileNewThroughDialogsCreatesNormalTabsPersistsProjectsAndAnalyzes(boolean)[2]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <30> but was: <0> | 8 | Passed | Passed |
| NewPlanFundingFailureTest | `fileNewPreservesCreatedPlanAndPresentsFundingFailureWithoutModal(Case)[1]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <true> but was: <false> | 8 | Passed | Passed |
| NewPlanFundingFailureTest | `fileNewPreservesCreatedPlanAndPresentsFundingFailureWithoutModal(Case)[2]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <true> but was: <false> | 8 | Passed | Passed |
| NewPlanFundingFailureTest | `fileNewPreservesCreatedPlanAndPresentsFundingFailureWithoutModal(Case)[3]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <true> but was: <false> | 8 | Passed | Passed |
| NewPlanFundingFailureTest | `fileNewPreservesCreatedPlanAndPresentsFundingFailureWithoutModal(Case)[4]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <true> but was: <false> | 8 | Passed | Passed |
| NewPlanFundingFailureTest | `fileNewPreservesCreatedPlanAndPresentsFundingFailureWithoutModal(Case)[5]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: <3> but was: <0> | 8 | Passed | Passed |
| NewPlanWizardLifecycleTest | `validCreateActivatesUnsavedPlanSelectsSummaryAndProjectsWhenFunded(boolean)[1]` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 9 | Passed | Passed |
| NewPlanWizardLifecycleTest | `validCreateActivatesUnsavedPlanSelectsSummaryAndProjectsWhenFunded(boolean)[2]` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 9 | Passed | Passed |
| NewPlanWizardLifecycleTest | `newMenuOpensWizardAndCancelPreservesPlanFileDirtyRevisionCacheAndViewDrafts(boolean)[1]` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| NewPlanWizardLifecycleTest | `newMenuOpensWizardAndCancelPreservesPlanFileDirtyRevisionCacheAndViewDrafts(boolean)[2]` | ERROR. java.util.concurrent.ExecutionException: BasicProjectionUnavailable: Review and Apply the Basic state-tax assumptions before recalculating. | 6 | Passed | Passed |
| SpousalProjectionDesktopProvenanceTest | `newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction, Treatment, boolean, Path)[1]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: not <null> | 8 | Passed | Passed |
| SpousalProjectionDesktopProvenanceTest | `newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction, Treatment, boolean, Path)[2]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: not <null> | 8 | Passed | Passed |
| SpousalProjectionDesktopProvenanceTest | `newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction, Treatment, boolean, Path)[3]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: not <null> | 8 | Passed | Passed |
| SpousalProjectionDesktopProvenanceTest | `newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction, Treatment, boolean, Path)[4]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: not <null> | 8 | Passed | Passed |
| SpousalProjectionDesktopProvenanceTest | `newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction, Treatment, boolean, Path)[5]` | ERROR. java.util.concurrent.ExecutionException: org.opentest4j.AssertionFailedError: expected: not <null> | 8 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[1]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[2]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[3]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[4]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[5]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[6]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[7]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[8]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[9]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[10]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[11]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[12]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[13]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[14]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[15]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[16]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[17]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[18]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[19]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[20]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[21]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |
| StateTaxWizardIntegrationTest | `fileNewActivatesSelectedStateThenSaveReloadPreservesTax(boolean, StateTaxJurisdiction, Path)[22]` | ERROR. java.util.concurrent.ExecutionException: java.lang.NullPointerException: Cannot invoke "com.daviddunn.retirementplanner.domain.projection.Projection.getYears()" because the return value of "getCurrentProjection()" is null | 9 | Passed | Passed |

| Disposition | Intended policy and root cause | Candidate behavior and correction | Protected assertion |
|---|---|---|---|
| 1 | Federal-only history followed by explicitly enabled detailed Florida history. | Fresh Basic admission intercepts the second source. Isolate the mixed-policy setup using certified detailed scope. | Frozen OFF and ON identities, save and both swaps. |
| 2 | Detailed spousal rollover refusal. | Basic requires accepted inputs first and has a narrower account scope. Keep the detailed refusal in explicit detailed scope. | Original rollover exception type and annual evidence. |
| 3 | Incomplete or recovered plan should return empty readiness. | Genuine production defect. Candidate ran Basic admission before readiness. Preserve passive readiness and startup restore. | No financial work or projection on an incomplete plan. |
| 4 | Detailed comparison sources and analyzer. | Basic admission interrupts a synchronous detailed comparison fixture. Construct the original comparison policy explicitly. | Original comparison metrics, assumptions, horizon and cache. |
| 5 | Supported Monte Carlo menu availability. | Conservative Basic refusal is expected. Exercise Basic disablement and establish a supported comparison context for enablement. | Original baseline dependency and single-analysis action. |
| 6 | Existing completed detailed result and editor/cache transactions. | Basic no longer produces that result synchronously. Scope the fixture to the original policy. | Original editor transaction, account amounts, or positive readiness assertions. |
| 7 | Single-person detailed Social Security, RMD and Monte Carlo evidence. | Fresh Basic admission interrupts setup. Use the original detailed fixture for the unsupported new Basic shapes. | Income, RMDs, persistence and comparisons. |
| 8 | Original detailed wizard funding, finance, or spousal provenance. | Creation and publication were conflated with fresh Basic. Scope the explicit predecessor finance tests and separately exercise ordinary Basic wizard creation. | Original funding amounts, years, or owner, annual, source and analyzer expectations. |
| 9 | Basic wizard creation and state persistence. | A created plan can be ready while publication is deferred. Assert empty accepted history and actionable admission. | Residence and household persistence. Independent detailed wizard projections retain state tax amounts. |

## Implementation and evidence

### Genuine defect corrected

The passive projection getter now returns the restored source or the existing readiness result before considering fresh execution. For fresh Basic/ON, it returns the currently accepted in-memory projection when available. It performs no admission, freezing, or worker submission. Startup preserves restoration and skips implicit Basic projection. MainWindow shows incomplete-plan, Review and Apply, unsupported-shape, or explicit Recalculate guidance in the existing feedback surface. The new-plan finish path keeps the created plan editable and leaves accepted history empty until canonical acceptance.

The lifecycle uses the existing controller and result store. Input readiness precedes Basic admission. Explicit Recalculate runs the same admission checker as passive guidance, then freezes the rules and queues work. The worker can be pending with no result. It prepares a validated complete snapshot before the existing acceptance callback. Cancellation, changed source revision, supersession, or owner departure prevent stale work from publishing. History restoration continues to prepare and use the frozen source.

### Historical fixture isolated

The named test-only detailed controller explicitly preserves the earlier policy for tests whose original scope was a detailed result, rollover refusal, or detailed-source analysis. It uses the genuine domain execution and canonical publisher. It does not appear in the production source tree. The original federal-only, complete history, detailed rollover, comparison, Roth, and spousal assertion values remain unchanged. The wizard residence tests now check the saved input selection and absence of accepted history; the adjacent wizard execution matrix still demonstrates detailed statutory state outputs. The new-plan lifecycle checks that a funded plan is structurally ready, remains unpublished without explicit Recalculate, and retains unsupported brokerage or spouse inputs after refusal.

### Production policy and preservation

Fresh Basic/ON enters the estimated route only after admission. Basic/OFF and Advanced/OFF use federal-only execution. Advanced/ON keeps detailed calculators and admitted controlled Arkansas. Legacy accepted detailed Basic uses its retained policy. The H changes add no financial solver, replay exception, or alternative publisher. Replay and the complete version-3 envelope come from the verified G candidate. The analyzer remains unavailable for new Basic estimated inputs and for estimated comparison sources. The menu regression also asserts the supported Advanced comparison context still observes its baseline requirement.

The admitted Basic financial scope is ordinary deterministic single-person Traditional IRA and eligible cash accounts, accepted state settings tied to residence, and the frozen rule context. Specialized survivor and employer rollover, brokerage, conditional benefits, Roth conversions or bracket fill, unsupported Roth funding, and positive unsupported Social Security remain outside the scope.

## Verification

The first affected-class attempt hit a compile error for the state-assumptions accessor. After correcting it, the initial focused retry ran 215 tests, with 207 passed, 0 failures, 7 errors, 1 skip, and Maven exit 1. Two legacy wizard cancellation cases exposed the existing Advanced NIIT refusal for brokerage. Their detailed fixture now uses the original policy. The five spousal cases also needed that fixture for the intentional detailed Recalculate after verifying restoration. The next retry ran 228 tests with 225 passed, 0 failures, 2 errors, 1 skip, and Maven exit 1. The failures were in new assertions. Input-only Basic open lacked readiness guidance while retaining its restored-mode notice, and the brokerage test treated a display label as an enum token. The UI now gives Basic guidance after empty restoration completes while retaining the original restoration status. The brokerage assertion checks the user-facing label. Final regression results are pending.

The final affected-class run passed all 64 original failing invocations and the additional pending-worker regression. It ran 228 tests, with 227 passed, 0 failures, 0 errors, 1 pre-existing skip, and Maven exit 0. Logs are in `target/b5b2h-affected-final.log`.

| Final candidate gate | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Unchanged bounded selector | 6,611 | 0 | 0 | 35 | 0 |
| Full Gate A | 154 | 0 | 0 | 0 | 0 |
| Full Gate B | 475 | 0 | 0 | 0 | 0 |
| Focused financial regression | 635 | 0 | 0 | 0 | 0 |
| Live financial, frozen rules and worker lifecycle | 39 | 0 | 0 | 0 | 0 |

The bounded selector ran 6,646 tests, one more than the initial run because of the admitted-pending regression. Gate B included 54 persistence tests, 34 PDF tests including all 33 original cases, 31 B0 preservation tests and 173 federal-only tests. Gate A included the complete Basic lifecycle class and its new pending test.

### Live financial candidate verified

| Two-year controlled oracle | First year | Second year |
|---|---:|---:|
| IRA spending | 40,000.00 | 39,999.9972 |
| Additional funding | 5,023.81 | 5,023.81 |
| Federal tax | 3,222.8572 | 3,222.856864 |
| Basic state estimate | 1,800.95 | 1,800.95 |
| Closing IRA | 54,976.19 | 9,952.3828 |
| Exact retained cash | 0.0028 | 0.003136 |

The adjacent 5,023.80 candidate fails coverage both years. The first-year cash residual contributes exactly 0.0028 to second-year spending. The published cash cases cover a 1,600 state estimate, zero rate, and a deduction. The mixed funding oracle verifies the 4,540 debit against a 1,680 estimate and detects overlapping or mismatched account evidence through the certified covering and replay tests.

The two-year controller test verifies Save, Save As, and reopen with frozen rule content, digest, annual settlement, chart and summary. The four swap cases exercise both directions between Basic estimated and frozen detailed history in both modes. Version 3 recomputes the entire economic graph from its frozen rules before accepting retained annual schema 21, including account balances, people evidence, non-investable assets and summary. The re-open oracle changes the new-run rules fixture and verifies the old payload and economic identity survive. Tampered inputs, payload, digests, annual taxes, withdrawal evidence, balances, residual cash, people, assets and summary remain rejected by full replay or the applicable structural validation. The accepted PDF tests exercise View and Save with the original source after refusal.

The B0 Advanced and Basic fixture SHA-256 values match G at `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` and `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5`. The bundled rule resource SHA-256 remains `CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2`.

## Worktree and next gate

### H edits after applying the 13-path G candidate

```text
PHASE-STATE-EST-B5B2H-STARTUP-WIZARD-AND-READINESS-RECONCILIATION.md
src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyDesktopHistoryTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraHistoricalBoundaryTest.java
src/test/java/com/daviddunn/retirementplanner/ui/BasicCandidateLifecycleTest.java
src/test/java/com/daviddunn/retirementplanner/ui/DetailedProjectionTestFixture.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/ApplicationControllerTest.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/BreakEvenControllerTest.java
src/test/java/com/daviddunn/retirementplanner/ui/montecarlo/MonteCarloComparisonViewTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/AssumptionsMainWindowTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/RothConversionMainWindowTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/SinglePersonHouseholdUiTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/CompleteWizardEndToEndTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/NewPlanFundingFailureTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/NewPlanWizardLifecycleTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/StateTaxWizardIntegrationTest.java
```

The inventory below includes predecessor work, the restored G candidate and the H edits. All 84 entries were verified against final Git status. The index remains empty. Git whitespace and untracked-file checks passed.

<details>
<summary>Worktree inventory after implementation</summary>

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
 M src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
 M src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
 M src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeAcceptanceFixturesTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeHistoryTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyDesktopHistoryTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementFoundationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraHistoricalBoundaryTest.java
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
 M src/test/java/com/daviddunn/retirementplanner/ui/controller/ApplicationControllerTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/controller/ArkansasControlledWorkflowTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/controller/BreakEvenControllerTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/montecarlo/MonteCarloComparisonViewTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasSocialSecurityLaunchTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/AssumptionsMainWindowTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/CalculationModeUiTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/RothConversionMainWindowTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/SinglePersonHouseholdUiTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/SpousalAdmissionFreshnessTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/CompleteWizardEndToEndTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/NewPlanFundingFailureTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/NewPlanWizardLifecycleTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/StateTaxWizardIntegrationTest.java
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
?? PHASE-STATE-EST-B5B2G-CANONICAL-BASIC-PUBLICATION-AND-COMPLETE-REPLAY.md
?? PHASE-STATE-EST-B5B2H-STARTUP-WIZARD-AND-READINESS-RECONCILIATION.md
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? docs/b5b2g-publication-candidate.patch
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
?? src/test/java/com/daviddunn/retirementplanner/ui/BasicCandidateLifecycleTest.java
?? src/test/java/com/daviddunn/retirementplanner/ui/DetailedProjectionTestFixture.java
```

</details>

### Native Windows acceptance

Please run and report native acceptance on the candidate before approving any checkpoint.

- Fresh Florida Basic/ON at accepted 0%, Michigan at an accepted planning rate, and California with a manual rate.
- Basic/OFF federal-only, Advanced/ON detailed, and controlled Advanced Arkansas.
- Traditional IRA spending and cash funding, with fractional cash carried across two years.
- Missing Basic acceptance and unsupported survivor or Roth requests, with the last accepted result retained.
- Startup with an incomplete plan, an input-only plan, and a previously accepted frozen result.
- New-plan wizard with no accepted result, pending after explicit Recalculate, and unsupported accounts with the plan still editable.
- Results Summary, chart and Results PDF source and disclosure.
- Basic Save/Open and Save As, and all four swap directions with detailed Basic and Advanced.
- Cancellation, request supersession, window closure, and Light and Dark themes.

Status is **Not yet native accepted**. The next approval gate is the user's native acceptance result.
