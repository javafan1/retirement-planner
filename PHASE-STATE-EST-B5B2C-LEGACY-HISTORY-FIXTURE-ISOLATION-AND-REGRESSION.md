# STATE-EST-B5-B2C · Legacy fixture isolation

## Scope and Git preflight

Detailed historical fixture setup now explicitly selects the established legacy financial producer and opens its complete snapshot through the existing repository and controller. Production sources, routing, calculators, the detached Basic annual path and the schema-21 publication gate received no phase edits.

Local `main`, HEAD, `origin/main` and the peeled B1–B4 tag resolved to `23a3c6eea1866b65139be558b1711817adc2b2dd`. The B0 tag resolves to `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty. B5-A through B5-B2B and detached B5-B2 working-tree sources were present.

Initial worktree and protected file hashes:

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
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2B-IMMUTABLE-GOVERNMENT-RULES-REPLAY-CERTIFICATION.md
?? src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java
?? src/main/java/com/daviddunn/retirementplanner/domain/rules/BasicEstimatedGovernmentRules.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedGovernmentRulesTest.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedLiveProjectionTest.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java
?? src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java
D1CE5A0DC83981AC4A97ECEB77167C982543258F07F952AFC828E6905C84F8F7 AGENTS.md
D04F8BA4F7ACCBE316B526B078F78F2E61A111827BBD7D6E86746950D7CB4B58 PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
FB75512DC1A38D42812776A3712E0CDED32851BBA0281169E000E6CF7741886B PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
1B610EC62BD28C9C6A8E736E008212B642D64669EB71D024611C933DB2BB5CD0 PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
AD70B582812DFD75A1F906F9DF708B748FCF8F230D1C161F741E4108322AE2F3 PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54 PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
4BF4AD46D3F8273A7C4E8F93D1556FF285F2C51CE9786A7E01C56C7DCD838C25 PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73 PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63 PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
659CBB03475472E08C2370304F3945ADA1762204D8F7B5A0C33BFEB23A84A9ED PHASE-STATE-EST-B5B2B-IMMUTABLE-GOVERNMENT-RULES-REPLAY-CERTIFICATION.md
6127876292EE1C7E8CBB324FFE6EF7682094A3864C8FB68B789F4D9037340443 PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md
```

## Confirmed activation failures

The retained Maven log `target/b5b2-live-focused.log` records 999 passes, one failure and 32 errors. The table lists each recorded invocation. The listed types describe the underlying test contract. The throwing source in the 32 errors was the attempt to freeze Basic estimated inputs without accepted settings, directly or through the JavaFX wrapper. The one assertion failure was the same interception before the legacy spousal-specific refusal could run. The historical fixture now invokes the legacy policy explicitly, including for the specialized refusal assertions.

| Suite | Failed invocation | Contract |
| --- | --- | --- |
| Persistence | `refusedAndCanceledSpousalIraRunsKeepAcceptedHistory` | B · Spousal/survivor history |
| Persistence | `rolloverCertificationRejectsForgedEconomicsAndKeepsLastAcceptedOnRefusal` | C · Employer plan or rollover |
| Persistence | `employerPostRbdOwnerHistoryCertifiesExclusionAndTransfer` | C · Employer plan or rollover |
| Persistence | `employerPostRbdHistoryCertifiesPerPlanPaymentAndSwaps` | C · Employer plan or rollover |
| Persistence | `employerBeneficiaryHistoryCertifiesOriginalDebitAcrossSavedRoles` | C · Employer plan or rollover |
| Persistence | `iraDeathYearHistoryReplaysAndSwapsAcrossBothElections` | B · Spousal/survivor history |
| Persistence | `employerBeneficiaryReplayRejectsForgedObligationsAndKeepsLastSuccess` | C · Employer plan or rollover |
| Persistence | `retainedDeferralKeepsNoDivisorAndNoBeneficiaryReceipt(boolean)[1]` | B · Spousal/survivor history |
| Persistence | `retainedDeferralKeepsNoDivisorAndNoBeneficiaryReceipt(boolean)[2]` | B · Spousal/survivor history |
| Persistence | `beneficiaryHistoryAndOwnerBaselineRestoreTheSameHouseholdUnderSeparatePolicies` | B · Spousal/survivor history |
| Persistence | `acceptedEmployerRolloverRestoresAcrossRolesWithIraOnlyBaseline` | C · Employer plan or rollover |
| Persistence | `beneficiaryHistoryRequiresAnExactFrozenObligationAndPreservesLastSuccess` | B · Spousal/survivor history |
| Persistence | `versionedRothAndLegacyHistoryKeepSeparateIdentitiesAcrossSaveOpenAndSwap` | D · Versioned retirement/Roth evidence |
| Persistence | `appliedSpousalIraEvidenceRestoresExactDebitAndBothHistoricalRoles` | H · Expected specialized legacy refusal, followed by pair creation |
| Persistence | `appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int)[1]` | G · Specialized forged codec input |
| Persistence | `appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int)[2]` | G · Specialized forged codec input |
| Persistence | `appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int)[3]` | G · Specialized forged codec input |
| Persistence | `appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int)[4]` | G · Specialized forged codec input |
| Persistence | `appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int)[5]` | G · Specialized forged codec input |
| PDF | `resultsHandlerExportsReopenedAndSwappedFederalHistory(String, Path)[6]` | F · Accepted PDF source; detailed state-on variant |
| PDF | `appliedIraPdfUsesAcceptedDisclosureAfterLiveChoiceChanges(String, Path)[1]` | A · Detailed Basic source |
| PDF | `appliedIraPdfUsesAcceptedDisclosureAfterLiveChoiceChanges(String, Path)[2]` | A · Detailed Basic source |
| PDF | `appliedIraPdfUsesAcceptedDisclosureAfterLiveChoiceChanges(String, Path)[3]` | A · Detailed Basic source |
| PDF | `versionedPdfShowsFrozenWindowAfterEditingTheLiveRequest(Path)` | A · Detailed Basic source |
| PDF | `employerPostRbdPdfRetainsAcceptedDisclosure(Path)` | C · Employer plan or rollover |
| PDF | `legacyNullStopIsSafeInBothEditorsAndFrozenPdf(Path)` | D · Versioned retirement/Roth evidence |
| PDF | `deathYearPdfRetainsAcceptedDisclosure(Path)` | A · Detailed Basic source |
| PDF | `deathScenarioApplyRefreshesNormalVersionedProjection(int)[1]` | H · Explicit legacy UI refresh and refusal after a death edit |
| PDF | `deathScenarioApplyRefreshesNormalVersionedProjection(int)[2]` | H · Explicit legacy UI refresh and refusal after a death edit |
| PDF | `employerPostRbdOwnerPdfFreezesRolloverSequence(Path)` | C · Employer plan or rollover |
| PDF | `survivorSourceScopeIsShownInBothEditorsAndFrozenPdf(Path)` | A · Detailed Basic source |
| PDF | `employerRolloverPdfRetainsFrozenScopeAfterLiveAssumptionEdits(Path)` | C · Employer plan or rollover |
| PDF | `resultsHandlerExportsSelectedAcceptedProjection(String, Path)[8]` | F · Accepted PDF source; detailed state-on variant |

## Test-only producer and audit

The B5-B1 Michigan fixture remains the immutable control. Its bytes are untouched. The Florida test producer remains available to the original B1 Swap tests. Specialized plans use existing `ProjectionEngine` policy-specific entry points for owner/beneficiary, death-year IRA, applied ordinary succession, original rollover IRA, combined families, employer plans and versioned Roth. The test helper captures the matching retained variant and existing policy stamps. It validates the resulting `CompleteProjectionSnapshot` and chart before saving the source to scratch storage, then opens the result with normal controller restoration. Tests continue to exercise the original public Save, Save As, Open, Swap and Results PDF actions and assert their original annual rows, digests, receipts, reasons and disclosures. Edits after fixture restoration target the reopened graph. The request identity assertion in the death-edit test applies to that edited graph, before it is replaced with a freshly reopened historical result.

The new `LegacyDetailedStateHistoryFixtureTest` overrides fresh projection dispatch to throw, produces and opens a genuine Michigan historical completion, and checks the original golden input digest, detailed settlement, Basic mode, absence of accepted estimator settings and same state tax. It does not overwrite the golden. B5-B2 detached estimated annual tests remain separate.

| Audited call sites | Decision |
| --- | --- |
| `ProjectionSnapshotPersistenceTest` specialized history pairs, malformed evidence producers and refusal tests | Explicit producer, then canonical Open. Existing OFF tests, restored-result reads and unrelated mode-null tests retain their original path. |
| `ProjectionPdfExportTest` accepted-source state-on variants and specialized PDF sources | Explicit producer. Federal-only source variants retain their existing OFF path. The death-edit callback explicitly prices the historical policy so the success and legacy refusal assertions still exercise the intended behavior. |
| `CalculationModeHistoryTest`, `CalculationModeAcceptanceFixturesTest` | Original Basic portions use the fixture and retain original mode and NIIT assertions. The Advanced calculation remains fresh. |
| `RothSuccessionHistoryTest`, `CombinedSpousalExecutionTest`, `RolloverIraSpousalExecutionTest`, `SurvivorIraRothExecutionTest.saveAsOpenAndSwapKeepSeparateAppliedSourcePolicies` | Isolated the original and replacement snapshots used for history, PDF and tampering assertions. Standalone financial calculation and actual admission tests keep their original entry points. |
| `AccountProjectionLedgerTest`, `LedgerTraditionalAuthorityTest` | Explicit historical production for schema, signed activity, owner/recipient and frozen-role evidence. Ledger and Swap assertions are preserved. |
| `AdvancedStatePreservationBaselineTest`, `BasicStateTaxEstimatorConfigurationTest` | Already isolated through the Michigan/Florida B5-B1 fixtures. |
| `ProjectionSwapTest`, `ProjectionSwapViewTest`, `NonqualifiedAnnuityHistoryTest` | Mode-null compatibility or Advanced setup is outside the previously intercepted explicit Basic profile. Their restoration, comparison and Save actions remain exercised. |
| `ArkansasHistoryUiTest`, `ProjectionSnapshotPersistenceTest.genuineArkansasHistoryKeepsItsResultsAndAnalyzerThroughSaveAsAndRepeatedSwaps` | Existing controlled Arkansas engine and explicit retained history already bypass fresh ordinary Basic dispatch. Preserve policy and analyzer evidence. |
| `ArkansasWorkflowUiTest`, `ArkansasProjectionFailureUiTest`, `ArkansasControlledWorkflowTest`, `ArkansasSocialSecurityLaunchTest` | Deliberate controlled-route behavior and admission tests. They are not ordinary history manufacturing. Keep their policy assertions and audit them explicitly when fresh Basic activation changes route selection. |
| `FederalOnlyDesktopHistoryTest`, `FederalOnlyExecutionTest` | Explicit OFF setup remains untouched. |
| `SpousalLiveAdmissionSafetyTest`, `SpousalAdmissionFreshnessTest`, `RothSchedulingExecutionTest`, `RothSchedulingConfigurationTest`, `FederalRetirementFoundationTest`, `CalculationModeUiTest` | Direct pricing, live decisions, UI edits or projection-error assertions remain predecessor behavior tests. B5-B2 must classify those intended fresh-policy assertions explicitly rather than redirect them to a historical fixture. |

The producer lives only under `src/test/java`. It uses no reflection, global flag, production fallback or financial stubs. The bounded suite retained its SHA-256 selector `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`.

## Verification

The first converted two-class run attempted 87 cases. Three setup errors came from two beneficiary edits still targeting the original graph and one request-identity assertion observing a newly deserialized request. The repairs target the bound historical graph and check request identity on the graph under edit. Both full classes then passed all 87 original cases.

Final focused run: **1,119 passed, 0 failed, 0 errors, 0 skipped**, Maven exit **0**. It includes all 54 persistence and 33 PDF cases, all 31 B0 cases, the new dispatcher-isolation guard and the account and policy tests found in the audit. The exact focused selector was:

```text
BasicStateTaxReferenceReaderTest,BasicStateTaxReferencePaneTest,BasicStateTaxEstimatorConfigurationTest,BasicStateTaxEstimatorPaneTest,InputTooltipTest,AssumptionsViewTest,AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,FederalOnlyExecutionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest,BasicStateTaxProductionCatalogTest,BasicStateTaxEstimatorTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,*RothConversionBracketFill*Test,ArkansasHistoryUiTest,BasicEstimatedTaxFundingCoverTest,BasicEstimatedGovernmentRulesTest,BasicEstimatedLiveProjectionTest,CalculationModeHistoryTest,RothSuccessionHistoryTest,CalculationModeAcceptanceFixturesTest,AccountProjectionLedgerTest,LedgerTraditionalAuthorityTest,LegacyDetailedStateHistoryFixtureTest,CombinedSpousalExecutionTest,RolloverIraSpousalExecutionTest,SurvivorIraRothExecutionTest
```

Bounded run: **6,583 passed, 0 failed, 0 errors, 35 skipped**, Maven exit **0**, across 6,618 cases in 11 minutes 20 seconds. Both runs used IntelliJ Maven offline and the workspace-local dependency repository. Tracked and untracked whitespace checks passed. The index was empty. The original B0 Michigan Basic and Advanced resource hashes, government rules and production state catalog hashes matched their recorded values.

## Exact phase paths

- `src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixtureTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeAcceptanceFixturesTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CalculationModeHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraSpousalExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/roth/SurvivorIraRothExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java`
- `PHASE-STATE-EST-B5B2C-LEGACY-HISTORY-FIXTURE-ISOLATION-AND-REGRESSION.md`

## Next approval gate

Resume B5-B2 only with explicit authorization. Rerun these fixtures against the actual candidate dispatcher, check deliberate controlled Arkansas and fresh admission cases, and then certify live exact funding, complete rules-bound schema-21 replay, canonical publication, Save/Open/Swap and native financial acceptance. This test-only phase requires no separate native acceptance.
