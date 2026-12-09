# Aledrix restoration R4A-R3

## Baseline and scope

Preflight verified local main, origin/main, GitHub main and the peeled C4D-A tag at `9c40841353facd9bdb336db1740fd2b8e0972403`. The annotated `state-est-b5-c4d-a-certified` object was `a88fa6509817800a5acc6c93f8143c6f4c9ccf8e`. The index was empty and Git had no operation in progress. The prior bounded certification recorded 6,665 passes and 35 approved skips.

The approved sequence tested frozen-rule mechanics with an ordinary Advanced fixture before enabling successor admission. Production certification then exercised real projections. The implementation is limited to legacy Advanced with state/local taxes disabled, original Traditional and Rollover IRAs, modeled spouse Owner and Beneficiary elections, and existing successor authority. A survivor Roth IRA can receive an authorized conversion. The profile refuses deceased-spouse Roth exposure, expanded retirement families, unclassified taxable sources and conditional benefits.

## Stage A — frozen-rule envelope

Complete snapshot V5 uses `LEGACY_ADVANCED_FEDERAL_IRA_SUCCESSION_FROZEN_RULES_V1` and federal annual schema 16. Its canonical input document contains the original plan inputs and the reviewed government, NIIT and Single Life RMD table payloads. The government source contains ordinary federal, Social Security tax, uniform RMD and Medicare inputs. The separate beneficiary table supplies Single Life factors. Existing component identities, annual schemas and complete V1–V4 retain their original dispatch and serialization.

The reader verifies the V5 envelope, the canonical input digest and the frozen rule identities before decoding annual NIIT receipts. NIIT binding is reader-local. Replay reconstructs the existing projection engine with those frozen government and NIIT rules and supplies the frozen beneficiary factors to the existing successor RMD membership. Acceptance compares execution provenance, the complete retained annual graph, non-investable assets, financial summary and people summary.

The ordinary Advanced Stage A control established rule binding and the genuine Advanced marker before production succession was available. The Stage A selector ran FrozenAdvancedIraEnvelopeTest, FrozenNiitRulesTest and ProjectionPdfExportTest with 44 passes, no failures, errors or skips.

## Stages B and C — Advanced succession and history

The existing controller selects the frozen federal route for valid legacy Advanced succession decisions and publishes through its original freshness checks. Federal source, spouse-election, RMD, conversion and yearly input admission still apply. Eligibility requires financial exposure on an original deceased-spouse Traditional or Rollover IRA. The original Basic guards remain in the other routes. Trial and final tax funding share the bound NIIT calculator while retaining genuine legacy Advanced identity.

Eight production history profiles exercise both death directions, both elections, both IRA products and pre/post-RBD. Matched Basic controls validate equal economics under the same zero-NII inputs. The independent post-RBD oracle asserts a 50,000 death-year RMD, a 40,000 decedent minimum attributed to the original IRA and paid to the survivor, 1,780 of ordinary federal tax (10% of 17,800 taxable income) and 2,434.80 of Medicare. The second-year RMD is 42,362.87 for Owner and 64,425.90 for Beneficiary. Genuine NIIT receipts show zero recognized investment income and tax, actual MAGI, and thresholds of 250,000 in the joint year and 200,000 in the survivor year.

Four conversion controls assert a 40,000 mandatory distribution, a 20,000 same-owner conversion, 60,000 MAGI, 2,840 ordinary federal tax from the 10% and 12% brackets, 2,434.80 Medicare, and 768,000 and 80,000 closing pretax balances. The survivor owns both the conversion source and receiving account. The separate ordinary Advanced positive-NIIT fixture retains its 218.88 oracle.

The history tests exercise production Save, reopen, Save As, current and baseline roles, both swap directions, accepted and source identities, and both Results PDF actions. Isolated loaders remove or replace the installed NIIT, government and beneficiary resources. Saved rule, policy, digest, mode, state evidence and NIIT receipt tampering is refused. Results PDFs identify the accepted UUID, spouse election, Advanced mode and calculated-zero NIIT. The PDF ledger uses its existing receipt renderer to show original IRA and payee attribution.

## Test records

| Log under target/ | Result |
|---|---|
| aledrix-restore-r4a-r3-stage-a.log | 44 passed |
| aledrix-restore-r4a-r3-stage-b.log | 175 passed and 12 class-loading errors from an overlapping test recompilation. The affected class later passed all 12 tests. |
| aledrix-restore-r4a-r3-stage-c-first.log | Four errors at the new PDF UUID assertion. V5 disclosure was corrected. |
| aledrix-restore-r4a-r3-integration.log | 195 passed after the PDF correction |
| aledrix-restore-r4a-r3-history.log | Eight passed with persisted swaps, copied source identity, resource drift and tamper checks |
| aledrix-restore-r4a-r3-focused.log | 637 tests, 635 passed, zero assertion failures, two errors, zero skips. An existing persistence test hit Windows temporary-directory cleanup and an analyzer menu test timed out on JavaFX. |
| aledrix-restore-r4a-r3-focused-rerun.log | Both affected classes reran serially after the Windows harness finished. All 57 tests passed with zero failures, errors or skips. No source or test changes were needed for the rerun. |
| aledrix-restore-r4a-r3-process-replay.log | A fresh JVM reopened a copied V5 plan and verified the projection UUID, annual schema 16, 1,780 ordinary federal tax and calculated-zero NIIT. |
| aledrix-restore-r4a-r3-integrity.log | An isolated production-codec probe refused altered original product, original owner, payee, election, RMD ledger, missing or duplicate NIIT evidence and unknown complete version. |
| aledrix-restore-r4a-r3-funding-rerun.log | The existing spending and funding control passed in Advanced. Survivor spending was 12,071.93 and successor IRA tax funding was 4,945.6543 against 4,945.6545 ordinary tax. The original owner was Primary and the effective payee was Spouse. The initial diagnostic invocation needed the attribution import. |
| aledrix-restore-r4a-r3-controller-refusal.log | Production controller refused a positive unclassified brokerage input while preserving the prior V5 UUID. Advanced state-ON succession refused and produced no accepted result. |
| aledrix-restore-r4a-r3-cutoff.log | Both death directions and both RMD cutoff policies preserved the fixed 50,000 RMD and zero conversion when the survivor's own RMD applied. Attempted conversion of a beneficiary-retained IRA refused. |
| aledrix-restore-r4a-r3-positive-niit.log | The original ordinary Advanced control retained 300,000 AGI, 49,468 ordinary tax, 218.88 NIIT, 49,686.88 combined federal tax, 10,639.20 Medicare, 45,926.08 tax funding and 1,454,073.92 closing assets. |
| aledrix-restore-r4a-r3-state-off-rerun.log | An isolated probe confirmed identical federal economics and retained receipts across all listed jurisdictions, with state calculation bypassed. The first probe compared live attribution object identities. The rerun compared retained values. |

Focused selector: FederalOnlyExecutionTest, FederalOnlyDesktopHistoryTest, FederalRetirementFoundationTest, SpousalIraRmdExecutionTest, SpousalBeneficiaryIraRmdExecutionTest, RolloverIraSpousalExecutionTest, SpousalIraDeathYearExecutionTest, SpousalProjectionDesktopProvenanceTest, SpousalLiveAdmissionSafetyTest, FrozenNiitRulesTest, ProjectionSnapshotPersistenceTest, ProjectionSwapTest, ProjectionPdfExportTest, BasicEstimatedLiveProjectionTest, BasicEstimatedReplayContractTest, AdvancedStatePreservationBaselineTest, ArkansasControlledWorkflowTest, AnalyzerIntroductionMenuTest, AnalysisFingerprintTest and FrozenAdvancedIraEnvelopeTest. The initial focused run and class rerun give passing coverage for all 637 distinct tests.

The bounded run uses IntelliJ Maven offline with the repository-local cache and the untouched `target/r2a4-suite-selector.txt`. The verified SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The selector includes the new class and new methods in existing classes.

The bounded test summary recorded 6,722 tests, 6,687 passes, 35 approved skips, zero failures and zero errors. The skip inventory matched C4D-A/R1 by class and count. All 22 added cases ran. The only class-count increases were FederalOnlyExecutionTest (12), FrozenAdvancedIraEnvelopeTest (2), and ProjectionPdfExportTest (8).

Maven returned exit 1 after 22 minutes because the Surefire fork reached the 1,200-second timeout set for this invocation. The timeout dump was emitted before the last classes finished. The final test-count summary was complete, but Maven marked the run a build failure. This fails the bounded release gate. The next authorized certification run should keep the same selector and cache and omit the extra fork timeout.

## Remaining parity

SEP/SIMPLE IRA, traditional employer plans, governmental 457(b), designated Roth employer plans and broader mixed succession remain separate phases. Existing Basic, detailed state, estimator, Arkansas and analyzer routes retain their original admission.

## Native Windows evidence

The Windows JavaFX adapter opened eight isolated synthetic plans in the real MainWindow, fired the Results recalculate action, accepted V5/schema 16, and verified original projection identity through Save, reopen, Save As, and both PDF report actions. The test used an automated PDF destination and viewer. Its completed profiles are listed in `target/aledrix-restore-r4a-r3-desktop-rerun.log`. The initial harness invocation failed to compile because the temporary Java source had a UTF-8 BOM. Rewriting the temporary source without a BOM resolved it.

Interactive Windows acceptance remains pending. In Windows, open the synthetic fixtures under `target/r4a-r3-desktop` using the application's Open dialog. Confirm Advanced and state/local taxes OFF, then recalculate each Owner and Beneficiary profile and inspect Results and the detailed original IRA and survivor ledger. Confirm the expected RMDs above, zero modeled state tax and the genuine federal NIIT line. Save to a fresh synthetic copy using the native chooser, reopen, swap each accepted current/baseline role, and compare UUIDs and annual details. Exercise View PDF through the installed viewer and Save PDF through the native file chooser. For negative acceptance, add an unclassified positive brokerage balance to a disposable copy and confirm calculation refuses while the last accepted history remains available.

## Exact changed source and test paths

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

## Release decision

The implementation and evidence remain local. The bounded Maven exit and pending manual Windows acceptance prevent final certification. The index is empty. Both Git whitespace checks passed. All 22 excluded byte hashes and all 13 source and test candidate hashes were verified. Local main, origin/main and GitHub main remained at `9c40841353facd9bdb336db1740fd2b8e0972403`. GitHub still returned the original C4D-A annotated object and peeled commit. The R4A tag was absent locally and remotely. No commit or push occurred.

## Protected worktree inventory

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
```
