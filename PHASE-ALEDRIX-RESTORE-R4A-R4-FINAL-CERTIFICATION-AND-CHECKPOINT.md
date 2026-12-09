# R4A-R4 certification and checkpoint

## Git and candidate baseline

Local `main`, `origin/main`, and GitHub `main` resolved to `9c40841353facd9bdb336db1740fd2b8e0972403`. Local and remote C4D-A annotated tag objects were `a88fa6509817800a5acc6c93f8143c6f4c9ccf8e`, peeling to the same commit. The R4A tag was absent. The index was empty, Git had no operation in progress, and `git diff --check` passed.

The 13 source and test paths matched the R4A-R3 candidate hashes. R4A-R4 changes only this report. All 22 previously excluded files and the R4A-R3 report are protected by the preflight hashes listed below.

## Prior timeout diagnosis

R4A-R3 Maven returned exit 1 after the explicitly supplied `-Dsurefire.timeout=1200`. The fork dump taken at the deadline showed JUnit in a timed `FutureTask.get` through `NewPlanWizardTestSupport.fx`, inside `StateTaxWizardIntegrationTest.fileNewAndReopenPreserveResidenceWithoutAcceptingAnEstimate`. The JavaFX Application Thread was runnable in CSS processing. The log then recorded all 66 state wizard cases and the remaining test classes. The evidence points to a slow, progressing test run crossing the configured fork deadline. It does not establish a deadlock, a stuck shutdown thread, or an external process kill.

## Bounded command

```powershell
$selector = (Get-Content -Raw -LiteralPath target/r2a4-suite-selector.txt).Trim()
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' "-Dtest=$selector" test *> target/aledrix-restore-r4a-r4-bounded.log
```

The selector SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The command uses the normal Maven test lifecycle and contains no fork-timeout override.

**BUILD SUCCESS, Maven exit 0.** Maven finished naturally in 21 minutes and 3 seconds. The completed run recorded 6,722 total, 6,687 passed, 35 approved skips, zero failures and zero errors. The approved C4D-A/R1 skip inventory matched by class and count. The only class-count changes from that checkpoint were the 22 added R4A cases.

## Named new test coverage

Surefire reports confirm all 22 new cases ran and passed: two envelope methods in FrozenAdvancedIraEnvelopeTest, four `advancedFederalIraConversionUsesOnlyTheSurvivorsOriginalAuthority` and eight `frozenAdvancedIraRefusesAdditionalUnsupportedProducts` cases in FederalOnlyExecutionTest, and eight `advancedIraSuccessionSurvivesProductionHistory` cases in ProjectionPdfExportTest. The latter cover Owner and Beneficiary, opposite deaths, pre- and post-RBD fixtures, production persistence and PDF behavior, and run the resource-drift and tamper checks for the matching post-RBD Traditional Beneficiary case. The existing `positiveAdvancedNiitUsesFederalEvidenceAcrossAllStates` also ran and passed. Method-level evidence is in `target/aledrix-restore-r4a-r4-test-coverage.log`.

## Regression evidence

| Area | Passing cases in the bounded run |
|---|---|
| Legacy and independent history, swaps and PDFs | ProjectionSnapshotPersistenceTest (54), ProjectionSwapTest (19), ProjectionPdfExportTest (49) |
| Federal Basic and Advanced execution | FederalOnlyExecutionTest (185) |
| Generic estimator | BasicEstimatedLiveProjectionTest (18), BasicEstimatedReplayContractTest (80) |
| Twenty ordinary detailed state jurisdictions | AdvancedStatePreservationBaselineTest (31) |
| Controlled Arkansas | ArkansasControlledWorkflowTest (12) |
| Analyzer admission and fingerprints | AnalyzerIntroductionMenuTest (3), AnalysisFingerprintTest (73) |

The unchanged implementation preserves existing V1–V3 history and V4 F1/F2/A1/A2/A3, existing detailed-state and Basic estimator behavior, and existing Advanced NIIT and analyzer admission. A separate production controller probe in R4 confirmed positive unclassified brokerage is refused while the previously accepted V5 UUID remains available. Advanced state-ON succession refused without publishing a source. The new account-boundary tests reject SEP, SIMPLE, traditional employer and governmental 457(b), Roth employer and deceased-spouse Roth IRA exposure. Broader admission remains governed by the existing test suite and production checks.

## Financial and history controls

| Fixture | Fixed expectations |
|---|---|
| Post-RBD Advanced succession | 50,000 gross death-year RMD, 40,000 decedent minimum paid to survivor, 1,780 ordinary federal tax, 2,434.80 Medicare. Second-year RMD is 42,362.87 for Owner or 64,425.90 for Beneficiary. |
| Survivor Roth conversion | 40,000 mandatory distribution, 20,000 authorized conversion, 60,000 MAGI, 2,840 ordinary federal tax, 2,434.80 Medicare, 768,000 and 80,000 closing pretax balances. |
| Ordinary Advanced positive NIIT | 300,000 AGI, 49,468 ordinary federal tax, 218.88 NIIT, 49,686.88 combined federal tax, 10,639.20 Medicare, 45,926.08 checking funding and 1,454,073.92 closing investable assets. |

V5 `LEGACY_ADVANCED_FEDERAL_IRA_SUCCESSION_FROZEN_RULES_V1` binds verified government, NIIT, and Single Life RMD payloads before reading annual NIIT receipts. Its source retains the actual Advanced state-OFF inputs, original IRA and election, original owner and effective payee, and annual evidence. The bounded succession fixture retains a genuine zero-NII, calculated-zero NIIT receipt despite taxable retirement distributions and conversions affecting MAGI. Prior isolated production-codec probes on this byte-identical candidate verified resource drift, save/reopen in a fresh JVM, and rejection of altered payloads, source details, RMD evidence and NIIT receipts.

## Interactive Windows acceptance checklist

Manual acceptance remains open. Eight prior Windows JavaFX adapter profiles reached the production MainWindow and Results paths, with automated file and PDF adapters. The production component and history tests cover genuine projection acceptance, Save/Open, Save As, both swaps and both Results PDF actions.

R4 re-opened all eight existing saved copies in separate JVMs using the production repository and snapshot component reader. Each preserved its saved V5 projection UUID, schema 16, state-OFF evidence and calculated-zero NIIT. The six matching post-RBD fixtures replayed 1,780 ordinary federal tax and the two pre-RBD Rollover Beneficiary fixtures replayed zero first-year ordinary federal tax. See `target/aledrix-restore-r4a-r4-desktop-fixtures.log`.

R4 also reran the unchanged positive NIIT, spending and tax-funding, RMD conversion cutoff, state-OFF and tamper probes. The survivor spending and successor tax-funding controls were 12,071.93 and approximately 4,945.65. Both death directions preserved the 50,000 RMD and zero conversion when the survivor's own RMD cutoff applied. Beneficiary-retained conversions refused. State-OFF economics and retained receipts matched across all 50 listed jurisdictions. The production codec rejected changes to the original account type, owner, payee, RMD ledger, election, absent or duplicate NIIT receipt and an unknown complete snapshot version.

1. Use the native Open chooser to select `target/r4a-r3-desktop/traditional-owner-primary-death-1960/synthetic.json`. Confirm Advanced and state/local tax OFF. Recalculate and inspect Results and the annual account ledger against the post-RBD Owner controls above. Confirm the survivor payee, state-tax bypass, and the actual calculated federal NIIT line of zero.
2. Save As to a new synthetic filename through the native chooser. Close, reopen, and confirm the accepted projection UUID. Save the accepted result as baseline, recalculate to create a distinct accepted current UUID, and save. Perform History Swap twice, saving between swaps. Confirm the expected current and baseline UUIDs, the election, the ledger, and unchanged dollar amounts.
3. Use View PDF to open the installed viewer. Use Save PDF with the native chooser and check the saved PDF's Advanced label, election, source UUID, account attribution, state-OFF disclosure and calculated-zero NIIT.
4. Repeat for `traditional-beneficiary-spouse-death-1960` and a Rollover profile such as `rollover-beneficiary-primary-death-1975`. Use the fixed post-RBD oracle only for the matching 1960 fixture.
5. In a disposable copy with an accepted V5 source, add a positive unclassified brokerage balance. Recalculate, confirm a source-admission refusal, and verify the previous accepted history remains available.

## Remaining parity

SEP/SIMPLE, employer plans including governmental 457(b), designated Roth employer succession, and broader mixed succession remain separate phases. Detailed-state and estimator expansion and analyzer activation are outside this checkpoint.

## Final release verdict

Automated certification passed. User-operated Windows acceptance remains open for the native chooser, installed PDF viewer, and the representative history and refusal walkthrough above. The environment supported JavaFX adapter and repository checks. It provided no user-operated acceptance evidence.

Publication stopped at that gate. The index is empty and no commit, tag or push occurred. GitHub `main`, local HEAD and `origin/main` remain at `9c40841353facd9bdb336db1740fd2b8e0972403`. GitHub still returns C4D-A annotated object `a88fa6509817800a5acc6c93f8143c6f4c9ccf8e` peeled to that commit. The R4A tag object and peeled ref are absent. Both Git whitespace checks passed. All 13 candidate and 23 protected hashes matched. The only new versionable file for R4A-R4 is this report.

## Exact candidate scope

- src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
- src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java
- src/main/java/com/daviddunn/retirementplanner/domain/rmd/FrozenSingleLifeRmdTable.java
- src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdMembership.java
- src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java
- src/main/java/com/daviddunn/retirementplanner/persistence/AnalysisSnapshotCodec.java
- src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
- src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java
- src/test/java/com/daviddunn/retirementplanner/domain/tax/FrozenAdvancedIraEnvelopeTest.java
- src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java

## Protected SHA-256 byte hashes

```text
B4889E9D5BA79A38A66D3DEFA92E342DAA4F140EDE785E017876B4D9B3335A90 PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md
FD328BE6DA131758EB7E9484B0EE7CC3A39DBBD53DAC5B4B974AD319CBE9FFAC PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md
C2B18203A59F7CEF14B620E235311B0F31F7CC5A4E9EB03D62530263D9408F2E PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md
48A33BF2306EC523C8ACC97C2700F4B123AC4A1E959A44A03344E23AD84BE1AF PHASE-ALEDRIX-RESTORE-R4A-ADVANCED-IRA-SPOUSAL-SUCCESSION.md
BED685179CE2B5ED5430FF0950FB466FB4A883A5416126558FC4198A98551F15 PHASE-ALEDRIX-RESTORE-R4A-R1-ADVANCED-IRA-ZERO-NIIT.md
FED063F400D0F663FF4D2DBE93224D9CE6648D752A964736A39BD9B4B4092C14 PHASE-ALEDRIX-RESTORE-R4A-R2-FROZEN-RULE-ADVANCED-SUCCESSION.md
3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63 PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73 PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54 PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
1B610EC62BD28C9C6A8E736E008212B642D64669EB71D024611C933DB2BB5CD0 PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
31BE55396EC615524F5DA5D70D1ABCD531CA26DD80296D17A560820A1B0DA754 PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
E725A36575C781849A9CFB08F9532CA41FD5DD78152965E683DB3D2B98E59A24 PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
FB75512DC1A38D42812776A3712E0CDED32851BBA0281169E000E6CF7741886B PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
D04F8BA4F7ACCBE316B526B078F78F2E61A111827BBD7D6E86746950D7CB4B58 PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
15782E3DCB407EC205CCACBE89F3D5F83BAC5EE75248B4F3E30193E904DFEF94 PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
3A5D8CB0BB78C30FD4FE790879E0B07AC015023629464851E20BC9BF0502C0E7 PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
B26CFA87BEBC659889D3D7FE0F24CEF435D888DC55C4A5CB0F878348B2B11873 PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md
4055222142C02B7847BA08E9DC05B0D46D66FD72451F47FCE2E9029C7F3FA051 PHASE-STATE-EST-B5C4D-B1-LEGACY-ADVANCED-CAPABILITY-AND-ROUTING-AUDIT.md
F95AFEEEDC9698DA0B48FDC43680B80EA697BA874DD83678D3161B3876F84A6F docs/b5b2e-staged-controller-tests.patch
554655C3B643AB38E7130F2DCC8B0097442B67CB9F58A76D81E7F4321BBF54CE docs/b5b2f-async-candidate.patch
2AB3C6B67301CBA1EC1AC7A1852CAA7E4AF17EEA5979C936D5F6DEF872BA2105 docs/b5b2g-publication-candidate.patch
4FB50BC024456A696CA174B65D7A13D7D9C5FC82D168D6B79D657F3FAF4469C5 AGENTS.md
3410F2CAA1B0BEDFBE72D87E1DDF580FE5565E370B58A1A85803C60E82F2332D PHASE-ALEDRIX-RESTORE-R4A-R3-ADVANCED-IRA-FROZEN-RULES.md
```
