# B5-B2E fresh spousal and Roth admission and accepted-result preservation

## Baseline and outcome

**HISTORICAL FINANCIAL COVERAGE PRESERVED. FAILED / NOT CERTIFIED for full Gate A.** This phase separates the 24 prior detailed spousal and Roth controller expectations from fresh Basic routing. The temporary route has a strict publication barrier. Production dispatch is restored after the candidate checks. Schema-21 complete publication and native Windows acceptance are deferred.

Branch `main`. HEAD, `origin/main` and peeled B1–B4 tag `23a3c6eea1866b65139be558b1711817adc2b2dd`. Peeled B0 tag `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty. B5-A through B5-B2D and the detached annual engine were present in the worktree.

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

## The 24 prior failures and their disposition

The retained `target/b5b2-controlled-gate-a-retry.log` recorded 58 passes, nine failures, 15 errors, no skips, exit 1. Unless specified below the actual error was `BasicProjectionUnavailable` with “Review and Apply the Basic state-tax assumptions before recalculating.” The candidate checked acceptance first, so these failures are evidence about the old test setup and expected contract. They do not prove survivor pricing changed. Future Basic still refuses specialized households and enabled conversions with accepted assumptions.

| Class and exact prior method / JUnit invocation | Count | Prior check and new financial test boundary |
|---|---:|---|
| SpousalLiveAdmissionSafetyTest.failedFinalYearDeathRefreshKeepsFrozenLastSuccess | 1 | Prior accepted detailed year failed during setup. Open it explicitly and invoke the original detailed fallback admission for the final-year refusal. Retain the exact year, conversion, accepted identity and edited assumptions assertions |
| SpousalLiveAdmissionSafetyTest.existingInheritedPositionRefusesEvenWithoutNewDeath [1], [2] | 2 | Expected SpousalIraRmdUnavailable, got BasicProjectionUnavailable. Compare original detailed live fallback and versioned refusal directly. Keep account name and historical replay conversion assertions |
| SpousalLiveAdmissionSafetyTest.survivorOriginalAndZeroDeceasedPositionRemainUsableWithNoElection | 1 | Prior detailed positive calculation was blocked at acceptance. Capture valid detailed history and compare actual conversion and receipt count |
| SpousalLiveAdmissionSafetyTest.liveControllerRefusesUnsupportedDeathRowsAndPreservesCertifiedOwnerRoute [1] | 1 | Prior owner-route completion blocked at acceptance. Capture genuine detailed owner-route history and preserve zero-conversion assertion |
| Same method [2], [3], [4], [5], [6], [7], [8] | 7 | Expected legacy SpousalIraRmdUnavailable, got BasicProjectionUnavailable. Preserve original detailed fallback reason and account-specific messages through direct engine. New Basic does not require the same refusal order |
| SpousalAdmissionFreshnessTest.retainedSchemaOneSurvivesRefusalsAndConfirmedRolloverUsesFrozenOccurrences [1], [2] | 2 | Detailed acceptance failed during initial no-death setup. Open original and successor roles using canonical history, use direct detailed refusals for both missing and invalidated rollover linkage and unsupported employer family. Keep exact owner, date, balance, occurrence and identity assertions |
| SpousalAdmissionFreshnessTest.deathYearFundingUsesSurvivorAfterHistoricalAllocatorRefuses [1], [2], [3], [4] | 4 | Detailed setup before edit failed. Open prior and revised detailed graphs explicitly. Preserve old allocator refusal and exact survivor balance, AGI, receipt and no-double-funding assertions |
| SpousalAdmissionFreshnessTest.insufficientAuthorizedFundingRetainsThePriorSnapshot | 1 | Initial detailed success was blocked. Open prior history, invoke the existing authorized federal detailed route and assert its typed shortfall, year, capacity and prior identity |
| SpousalAdmissionFreshnessTest.freshTwoIraRunUsesCertifiedTraditionalAuthority [1], [2], [3], [4] | 4 | Detailed positive setup failed. Use canonical historical generation, preserve federal policy identity, ledger occurrence, role, balance and historical replay assertions |
| RothSchedulingConfigurationTest.enabledVersionCannotExecuteOrReplaceLastAcceptedProjection | 1 | Detailed setup was blocked. Open the genuine earlier result, then call original detailed scheduling and policy refusal directly; keep requested conversion identity and prior accepted snapshot |

Invocation order comes from the unchanged CSV declarations. The eight death-route inputs are listed below. The four-case spousal methods use primary dies / owner, primary dies / beneficiary, spouse dies / owner and spouse dies / beneficiary, in that order. The two inherited-position rows cover Traditional and Roth. The two schema-one rows cover primary then spouse death with opposite survivors. No tax, retirement, Medicare, RMD or rounding code changed.

| Death-route invocation | Death | Account | Year | Election |
|---:|---|---|---:|---|
| 1 | Spouse | Traditional IRA | 2036 | Owner |
| 2 | Primary | Traditional IRA | 2036 | None |
| 3 | Primary | Traditional IRA | 2034 | None |
| 4 | Primary | Traditional IRA | 2037 | Beneficiary |
| 5 | Spouse | Rollover IRA | 2036 | None |
| 6 | Primary | Traditional 403(b) | 2036 | Owner |
| 7 | Spouse | Inherited Traditional IRA | 2036 | Owner |
| 8 | Primary | Inherited Roth IRA | 2036 | Beneficiary |

## Candidate policy and presentation

Both OFF profiles and Advanced/ON retain existing routing. Explicit fresh Basic/ON is selected before ordinary and controlled Arkansas detail, checks accepted residence-bound assumptions, then refuses unsupported household and Roth shapes or evaluates the detached rules-bound engine. Successful detached completion still hits the publication barrier. Historical detailed Basic continues replaying its frozen policy. The staged invalidation path retains the accepted projection, summary and chart context while the live applicability check still compares the edited input graph against accepted inputs.

The full candidate Gate A ran 137 cases. It recorded 131 passes, six failures, zero errors, zero skips and Maven exit 1. The three migrated spousal/Roth classes passed every invocation. The failures were five in ArkansasProjectionFailureUiTest and one in ArkansasWorkflowUiTest. They awaited the prior Basic detailed worker, warning dialog, queue cancellation, or pension review after the new route had already refused inline. The new Arkansas input-only Recalculate and retry case passed, as did the protected Arkansas controller and historical analyzer tests. A supplemental candidate run passed 105 cases with zero failures, errors or skips, exit 0. It does not replace the failed full gate.

The candidate Gate B smoke ran 350 cases with 349 passes, one failure, no errors or skips, exit 1. All 54 persistence, 33 original PDF, 31 B0 and 173 federal-only cases passed. The sole failure was the newly migrated final-year test invoking the wrong detailed method for its existing diagnostic. The follow-up ran the original detailed fallback admission and passed this case in both the full Gate A and its supplement.

The staged controller fixture kept the accepted snapshot, summary and chart objects, reported edited inputs as inapplicable to the accepted output, and reopened the last accepted annual graph. The Results PDF test exported first through View PDF, made a large rejected balance edit and retried with accepted Basic assumptions on a couple plan, then exported through Save PDF. It compared normalized rendered text and the accepted report, projection and chart associations. The expected old detailed disclosure survived, and no Basic estimated label appeared. This is accepted-source preservation under a staged synchronous refusal. The full UI cancellation and deferred modal gate remains open.

To reproduce the staged checks, verify and apply `docs/b5b2e-staged-controller-tests.patch` with `git apply --unidiff-zero --check` and then `git apply --unidiff-zero`. Use IntelliJ's bundled Maven and the repository-local Codex dependency path from AGENTS.md. The full Gate A selector is `SpousalLiveAdmissionSafetyTest,SpousalAdmissionFreshnessTest,RothSchedulingConfigurationTest,RothSchedulingExecutionTest,ArkansasWorkflowUiTest,ArkansasProjectionFailureUiTest,ArkansasControlledWorkflowTest,ArkansasSocialSecurityLaunchTest,CalculationModeUiTest,FederalRetirementFoundationTest,BasicEstimatedLiveProjectionTest,ProjectionPdfExportTest`. Reverse the staged patch with `git apply -R --unidiff-zero` before running restored regression. Complete schema-21 validation is untouched by the patch.

The remaining certification boundary is the fresh Arkansas UI lifecycle, particularly deterministic queued cancellation, stale results, and modal ownership after closing or replacing the owner. The staged Arkansas path uses a synchronous inline refusal. It does not provide the worker events that the old Basic detailed UI tests await.

| Candidate failure | Missing observed event |
|---|---|
| ArkansasProjectionFailureUiTest.explicitRetryCanWarnAgainButViewChangesAndSupersessionDoNotRepeatWarnings | Controlled detailed warning after retry |
| ArkansasProjectionFailureUiTest.failureWaitsForAnOwnedModalAndAClosedOwnerCannotDisplayDeferredWarning | Detailed warning deferred behind an owned modal |
| ArkansasProjectionFailureUiTest.queuedCancellationAndPlanDepartureSuppressWarningsAndClearFeedback | Candidate queued work and cancellation feedback |
| ArkansasProjectionFailureUiTest.realProjectionWarningAcknowledgesAndKeepsRecoveryAndHistoryAvailable [two invocations] | Detailed modal acknowledgment and recovery affordances |
| ArkansasWorkflowUiTest.loadedPlanProjectsThroughResultsSummaryAndReviewsTheLivePension | Controlled worker cancel action before detailed pension review |

These failures mix retired detailed Basic UI expectations and a real gap in candidate worker certification. The old warning and detailed financial assertions remain under restored routing. The candidate does not establish native Windows acceptance.

## Final files and next gate

The final Java edits are test-only in `src/test/java/com/daviddunn/retirementplanner/domain/projection/SpousalLiveAdmissionSafetyTest.java`, `src/test/java/com/daviddunn/retirementplanner/ui/views/SpousalAdmissionFreshnessTest.java`, and `src/test/java/com/daviddunn/retirementplanner/domain/roth/RothSchedulingConfigurationTest.java`. The remaining files in this phase are this report and its reproducible staged test patch. Production formulas, rules, dispatch and accepted publication remain unchanged.

The restored focused suite passed 522 cases with zero failures, errors or skips, Maven exit 0. The candidate patch was reversed and checked for reproducible reapplication. There is no candidate dispatch in the restored controller or MainWindow. The index is empty, and tracked and untracked whitespace checks reported no diagnostics. Both Michigan B0 fixture hashes and the government-rules payload hash still match their predecessor values.

The restored bounded regression ran 6,626 cases with 6,591 passes, zero failures, zero errors, 35 skips and Maven exit 0. The selector SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its exclusions were preserved.

Resume only after an explicitly authorized candidate can certify the real asynchronous and warning lifecycle alongside these preserved financial assertions. Full economic replay, publication, Basic history, and native acceptance belong to resumed B5-B2.
