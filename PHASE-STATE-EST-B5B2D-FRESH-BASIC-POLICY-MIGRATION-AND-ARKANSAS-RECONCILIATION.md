# B5-B2D fresh Basic policy migration and Arkansas reconciliation

## Outcome and preflight

Test-only corrections separate specialized legacy snapshot creation from fresh policy. The detached annual engine exercises future Basic arithmetic and admission. Current production dispatch and the complete schema-21 publication gate retain their predecessor behavior. No financial formulas, resources, fingerprints, codecs, or analyzer admission changed.

Branch `main`, HEAD and tracking tip `23a3c6eea1866b65139be558b1711817adc2b2dd`. The B1–B4 tag peels to HEAD. The B0 tag peels to `4a80b46ded1cb56042776ad164b809498421076d`. No staged paths. B5-A through B5-B2C are working-tree predecessors.

<details>
<summary>Original worktree inventory</summary>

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
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraSpousalExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionHistoryTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2B-IMMUTABLE-GOVERNMENT-RULES-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2C-LEGACY-HISTORY-FIXTURE-ISOLATION-AND-REGRESSION.md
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

## Permanent profiles

| Mode | Tax toggle | Approved fresh execution |
|---|---|---|
| Basic | OFF | Federal-only |
| Advanced | OFF | Federal-only |
| Advanced | ON | Detailed state tax, including admitted controlled Arkansas |
| Basic | ON | Accepted Basic estimate or explicit refusal after B5-B2 certification |
| Legacy frozen Basic | ON | Restore original detailed policy |

## Observed failure disposition

The withdrawn history candidate returned 232 passes, 34 errors, no failures or skips, exit 1. All 54 persistence, 33 PDF and 31 B0 cases passed. The test-only changes address the fixture dependencies in 27 of the 34 erroring invocations. The remaining seven were genuine fresh checks (one combined refusal, five survivor refresh/refusal invocations and one common-mode comparison). The fresh candidate completed four classes with 26 passes, 9 failures, 13 errors and no skips, then exited 1 during the Arkansas UI class without an aggregate. Nine of those 22 unsuccessful invocations were Federal Foundation or Roth fixture dependencies now corrected. Source inspection of later classes indicates exposure only. Neither candidate run establishes live activation readiness.

| Test and observed cases | Former expectation and protection | Disposition and risk |
|---|---|---|
| CombinedSpousalExecutionTest.combinedMinimumsControlSchedulingAndEmployerOriginRemainsIneligible; deathYearMinimumsStayWithTheirOriginalGroups | Exact minimums, eligibility, conversion, account lineage and replay | Canonical detailed history capture and replay. Preserve all numerical assertions; no equivalent Advanced scope established |
| CombinedSpousalExecutionTest.combinedRefusalPreservesLastSuccessForPaidOpeningAndMissingPlanTerms | Fresh detailed controller refusal and exact last-success identity | Current predecessor check. Migrate the future fresh test to Basic refusal with an admitted prior snapshot; preserve narrow legacy refusal checks separately |
| RolloverIraSpousalExecutionTest.preRbdOwnerConversionHonorsOriginalPriorityAndBeneficiaryStaysExcluded; separateDeathYearMinimumsAndRolloverLineage | Exact ownership, priority, receipts, minimums and balances | Canonical historical capture and independent replay |
| SurvivorIraRothExecutionTest.emptyDeceasedRetirementInventoryPreservesSurvivorRmdAndFrozenConversion; effectiveYearMovesOnlyEligiblePrincipalAndCertifiesFrozenGraph; rebuiltStampCannotCertifyForgedAnnualConversion | Exact conversions, RMD, ownership, retained provenance and forged graph rejection | Canonical historical capture and replay. Original mutation assertions retained |
| SurvivorIraRothExecutionTest.controllerRefreshAfterSpouseDiesFirstUsesNormalScheduling; deathInFinalYearRefusesBeforeSourceAdmissionAndKeepsLastSuccess; unsupportedStateAndContextRefuseWithoutReplacingLastSuccess | Fresh specialized scheduling, refusal ordering and last success | Predecessor tests. Future Basic survivor refusal is independent of legacy refusal ordering |
| AccountProjectionLedgerTest.ledgerReadsTheSelectedFrozenRoleAfterReopenAndSwap | Two genuine frozen balance versions, reopened selection and both swaps | Produce revised historical role explicitly and open it through the repository |
| CalculationModeAcceptanceFixturesTest.isolatedProductionRepositoryNativePlansAndOriginalModeHistories / comparison | Historical fixture setup succeeded; a **fresh** Basic common-mode recomputation was blocked by the candidate's analyzer guard | Keep predecessor comparison and historical deltas. Proposed Basic admission is conservative. Replace fresh Basic recomputation in the resumed phase with an analyzer refusal assertion while preserving separately certified historical/Advanced comparisons |
| FederalRetirementFoundationTest.advancedDesktopRequestRefusesWithoutReplacingThePriorFederalGraph | Advanced refusal, prior graph and PDF | Open prior historical graph explicitly; retain the fresh Advanced refusal |
| FederalRetirementFoundationTest.frozenFederalReplayMatchesLegacyAndRejectsInvalidPolicyEvidence | Four ownership cases and frozen replay/tamper checks | Use canonical detailed snapshot capture for the replay control |
| SpousalLiveAdmissionSafetyTest.survivorOriginalAndZeroDeceasedPositionRemainUsableWithNoElection; liveControllerRefusesUnsupportedDeathRowsAndPreservesCertifiedOwnerRoute; failedFinalYearDeathRefreshKeepsFrozenLastSuccess; existingInheritedPositionRefusesEvenWithoutNewDeath | Fresh legacy admission, legacy typed refusal, exact accepted result preservation | Predecessor checks. Future route refuses unsupported spouse scope independently. Desktop last-success verification deferred |
| RothSchedulingExecutionTest.changedScheduleWithRebuiltIdentityStillRequiresIndependentReplay | Three frozen scheduling mutation cases | Canonical legacy capture, retain original tamper assertions |
| RothSchedulingConfigurationTest.versionedContinuePaysRolloverYearMinimumAndUsesOnlyLivingOriginalIra | Exact historical rollover/minimum/conversion and provenance | Canonical legacy capture and replay |
| RothSchedulingConfigurationTest.enabledVersionCannotExecuteOrReplaceLastAcceptedProjection | Genuine fresh refusal and last-success preservation | Predecessor check. Future Basic refusal for enabled conversion is covered in detached harness; controller binding deferred |
| ArkansasProjectionFailureUiTest (Recalculate in failureWaitsForAnOwnedModalAndAClosedOwnerCannotDisplayDeferredWarning was logged) | Controlled detailed warning, ownership, explicit retry, dismissal and history | Fresh Basic detailed workflow is obsolete after activation. Preserve current predecessor test while activation is disabled. Advanced substitution failed four cases; generic Basic refusal UI belongs to resumed B5-B2 |
| ArkansasWorkflowUiTest.loadedPlanProjectsThroughResultsSummaryAndReviewsTheLivePension | Input-only Open, queue/cancel, pension origin review, accepted detailed result | Advanced produced the initial result, then refused the added pension via the existing NIIT gate. Preserve original predecessor UI case pending explicit split. Detached Arkansas admission replaces future Basic pricing expectation; pension review remains detailed coverage |
| ArkansasSocialSecurityLaunchTest | Detailed accepted Arkansas survivor result and Quick analyzer association | Historical accepted-source setup uses explicit Arkansas production calculation and normal historical Open. Preserve analyzer survivor, pension/source and dependency assertions. Fresh Basic analyzer launch is retired by approved policy |
| ArkansasControlledWorkflowTest.scopedBenefitSnapshotsSurviveSaveAsOpenSwapAndAnUnsupportedAttempt; regularTaxPolicyAndDisclosureBelongToTheFrozenRoles | Arkansas benefit and regular-tax-only settlement, immutable disclosures, Save/Open and both roles | Historical generation for detailed accepted inputs. Keep fresh Advanced refusal. Basic estimated pricing does not model Arkansas regular-tax-only semantics |
| ArkansasControlledWorkflowTest other worker cases, SpousalAdmissionFreshnessTest, CalculationModeUiTest | Controller lifecycle, editor, mode, recovery and prior history | Source audit only for candidate cases without completed logs. Keep current predecessor/Advanced assertions. Resumed gate must exercise fresh-policy replacements explicitly |

The Advanced substitution experiment returned 78 passes, five failures, zero errors/skips and exit 1. These two test fixture substitutions were withdrawn. Arkansas detailed financial coverage remains in ArkansasProjectionIntegrationTest, ArkansasRegularTaxOnlyTest, ArkansasLifePrincipalProjectionTest and frozen Arkansas history. Pension editor controls have independent coverage in ArkansasWorkflowUiTest.reviewAndProgressUseExistingDialogsInLightAndDark and PensionLayoutAndRequiredNameTest. The retired future behavior is the detailed Basic-specific pension review initiated by Recalculate. Independent editor coverage cannot establish its fresh execution behavior.

The six original Arkansas warning cases exercise accepted history availability, explicit retry, stale-warning suppression, queued cancellation, modal ownership, and safe disclosure. Existing Advanced NIIT refusal cannot reproduce the conditional-benefit diagnostic used in those fixtures. The future Basic refusal UI still needs explicit checks for these lifecycle properties. Arkansas worker tests about mode/tax changes, stale work, cancellation, low-income diagnostics, shortage, and analyzer archives retain their assertions under the predecessor. Their worker-level policy must remain explicit when the controller dispatch changes.

## Fresh readiness matrix

All Basic ON rows below describe future policy. The ordinary controller remains on its predecessor behavior until activation. Every Basic row requires desktop integration and refusal/last-success verification where applicable.

| Scenario | Intended disposition | Evidence now |
|---|---|---|
| Ordinary single Traditional IRA | Admit with accepted settings | Detached two-year fractional ledger |
| Cash-funded, mixed cash and pretax | Admit with accepted settings | Detached funding and replay |
| Zero-rate | Admit as Basic settlement | Detached Florida case, schema 21 |
| Missing, draft-only, residence mismatch | Refuse with Review and Apply | Detached execution boundary |
| Positive unsupported Social Security | Refuse | Funding-helper domain, desktop deferred |
| Specialized survivor | Refuse | Detached Arkansas couple case |
| Roth bracket fill or scheduled conversion | Refuse | Detached bracket-fill case |
| Unsupported Roth qualification | Refuse | Detached Roth funding case |
| Unclassified brokerage | Refuse | Detached account-shape case |
| Unsupported conditional benefits | Refuse | Detached engine guard, desktop deferred |
| Arkansas pension origin | Basic estimator admission applies; no detailed Arkansas review as fallback | Detailed predecessor UI and calculator coverage |
| Arkansas regular-tax-only | Historic policy stays frozen; fresh Basic uses accepted estimates where admitted | Historical/calc detailed tests |
| Arkansas analyzer launch | No new Basic estimated analysis | Historical detailed analyzer association |
| Advanced Arkansas ON | Existing controlled admission and refusals | Existing detailed tests |
| Legacy Arkansas detailed | Historical restore | Existing retained Arkansas and newly isolated fixtures |

## Test results and worktree

The final focused selector ran 660 cases with 660 passed, zero failures, zero errors and zero skips. Maven exit 0. This includes all 31 B0 cases, 54 persistence cases and 33 PDF cases.

The approved bounded selector ran 6,626 cases with 6,591 passed, zero failures, zero errors and 35 skips. Maven exit 0. Its SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The historical Arkansas exhaustive analyzer association also passed.

Tracked and untracked whitespace checks reported no diagnostics. The index remained empty.

The B0 Michigan Advanced and Basic fixture SHA-256 values match their certified values, `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` and `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5`. The rules payload remains `CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2`. The controller contains no dispatch to the detached Basic API. The complete snapshot still throws its existing live-replay refusal for schema 21.

Only test files and this report changed in B5-B2D.

- `src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/ArkansasControlledWorkflowTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasSocialSecurityLaunchTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/roth/RothSchedulingExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/roth/RothSchedulingConfigurationTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementFoundationTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraSpousalExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedLiveProjectionTest.java`
- `PHASE-STATE-EST-B5B2D-FRESH-BASIC-POLICY-MIGRATION-AND-ARKANSAS-RECONCILIATION.md`

No separate native acceptance applies to test-only changes. Native Windows remains a later approval gate after B5-B2 live automated certification.

## Next gate

Resume only with explicit approval. The next candidate needs a controlled Basic desktop refusal that keeps accepted history, test coverage for fresh Arkansas recalculation and editor/history behavior under the newly approved profile, and explicit retirement or isolation of the predecessor-only fresh controller expectations listed above. Run the complete candidate fresh gate, corrected historical gate, rules-bound economic replay, Save/Open/Save As and swaps, then bounded regression. Keep publication gated until those checks pass.
