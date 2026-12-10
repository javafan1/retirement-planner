# R4B Advanced federal SEP and SIMPLE IRA integration

## Baseline

Local main, origin/main, GitHub main and the peeled `aledrix-restore-r4a-certified` tag matched `bdfb5817d00924a39299c13eb6cfa192eecbf665`. The local and remote annotated tag object was `72be419ff8c6ce67ab0e63587ad75bf3948fd044`. The index was empty with no Git operation active. The predecessor reports record 6,687 passing tests, 35 approved skips, and five user-confirmed native checks. The R4B preflight byte-hash inventory is at `target/r4b-protected.txt`.

## Reused production paths

| Existing seam | R4B use |
|---|---|
| AccountType, SepIRA, SimpleIRA | Preserve the original pretax IRA product and account occurrence. SIMPLE still assumes the initial two-year period is complete. |
| FederalRetirementDecision and SpousalInheritanceAdmission | Reuse the state-neutral composition decision, inheritance election, death timing and opening-evidence checks. |
| SpousalIraRmdPolicy and SpousalIraRmdMembership | Reuse the federal IRA membership, owner aggregation, beneficiary schedule and original-payee attribution. |
| ProjectionEngine and ProjectedWithdrawalAllocator | Reuse annual settlement, RMD debits, account access and spending and tax-funding allocation. |
| RothConversionBracketFillCalculator and survivor source rules | Reuse original product and receiving Roth authority, RMD cutoff, and the federal fixed-point calculation. |
| TaxFundingCalculator and FederalTaxCalculator | Keep genuine Advanced NIIT source classification, threshold calculations, and shared trial/final pricing. |
| ApplicationController and existing Results/PDF receipt rendering | Keep the federal-only entry point, accepted source lifecycle, original Advanced identity and product/payee reporting. |

The new Advanced/state-OFF profile covers SEP and SIMPLE with the supported pretax IRA and cash inventory, including the Basic-certified household with one SEP and one SIMPLE across the two spouses. The profile can also cover ordinary SEP/SIMPLE ownership without a succession event. Employer and designated Roth employer products, deceased-spouse Roth IRA exposure, conditional benefits and unsupported NIIT sources remain excluded. The state-ON, independent-policy and analyzer entry points retain their separate admission. The existing scheduling editor recognizes an admitted Advanced SEP/SIMPLE succession without adding any setting.

## V6 frozen history

Complete snapshot V6 has explicit policy `LEGACY_ADVANCED_FEDERAL_SEP_SIMPLE_IRA_FROZEN_RULES_V1`. V5 retains its R4A policy and excludes SEP/SIMPLE acceptance. The version and discriminator must agree. V6 reuses the canonical plan document, three frozen rule payloads, codec context, full annual replay comparison and federal annual schema 16. The codec validates the digest and envelope and binds the NIIT rules before decoding receipts. Replay also uses the frozen government and Single Life RMD sources. No existing annual graph was migrated.

## Financial controls

The post-RBD oracle comes from the FED-RET-B1 worksheet. The $808,000 decedent original and $246,000 survivor original produce $40,000 and $10,000 first-year minimums. Federal tax is $1,780 and Medicare is $2,434.80. The second-year household minimum is $42,362.87 under Owner and $64,425.90 under Beneficiary. The eligible Owner successor conversion fixture converts $36,100 from the original SEP or SIMPLE product, targets $20,000 of taxable income and records the receiving spouse Roth. The ordinary spending fixture spends $40,000 and independently determines $866.67 ordinary federal tax at the funding fixed point. Advanced NIIT is genuinely calculated from recognized source evidence. The original ordinary positive-NIIT case remains separate.

## Publication

R4B is local. R4C employer plans, R4D designated Roth employer profiles and R4E broader mixed retirement compositions are separate phases.

## Verification and verdict

| Evidence | Result |
|---|---|
| Initial focused iteration | Two existing V5 refusal cases errored after validation was moved too early. V5 refusal returned to its original economic admission boundary. |
| Broader focused iteration | Eight new PDF assertions expected enum tokens. The actual PDF showed the established human-readable product labels. The assertions were corrected to check those labels. |
| Final focused run | Maven BUILD SUCCESS, 543 passed, zero failures, errors or skips. Log `target/r4b-focused-rerun.log`. |
| Bounded run | Maven BUILD SUCCESS and exit 0, 6,732 total, 6,697 passed, 35 approved skips, zero failures or errors. Log `target/r4b-bounded.log`. |
| Selector | Original `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. IntelliJ Maven offline used the repository-local cache and no fork deadline override. |
| Skip reconciliation | R4A skip inventory matched by class and count. The bounded run included two additional FederalOnlyExecutionTest cases and eight additional ProjectionPdfExportTest cases. |
| Windows JavaFX production adapters | Eight real MainWindow cases ran through Recalculate, genuine calculated-zero NIIT, Save/Open, Save As and both Results PDF actions. Log `target/r4b-desktop.log`. The focused controller tests exercised both history swaps, accepted/source UUIDs and exact annual graph equality. |
| Fresh JVM replay | All eight saved copies reopened with the same accepted UUID, annual schema 16, state OFF, calculated-zero NIIT and the fixture's original first-year federal tax. Log `target/r4b-process-replay.log`. |
| Drift and tamper | An accepted V6 mixed SEP/SIMPLE successor case replayed when installed NIIT, government and beneficiary resources were missing or replaced. The codec refused corrupt rule payloads, missing rules, digest, policy, version, account product, owner, payee, election, RMD ledger, state evidence and NIIT receipt changes. A distinct V6 conversion-authority receipt mutation was not exercised. |
| Source refusal | The isolated V6 controller probe refused positive unclassified brokerage with the prior V6 UUID still available. Advanced state-ON succession refused without publishing. A diagnostic compile error was corrected in the ignored probe only. Log `target/r4b-controller-refusal-rerun.log`. |

The bounded run retained existing R4A V5, Basic, legacy and independent snapshot, estimator, detailed state, Arkansas and analyzer regression coverage. R4B is ready for interactive review. Full manual Windows acceptance and separate publication authorization remain pending. The index is empty. No staging, commit, tag or push occurred. GitHub main and the R4A tag still match preflight. All 22 protected byte hashes matched and `git diff --check` passed.

## Manual Windows acceptance

1. Open `synthetic.json` from each representative fixture directory under `target/r4b-desktop` through the actual chooser. Start with `sep-owner-primary-death-1960`, `simple-beneficiary-spouse-death-1960`, `sep-beneficiary-spouse-death-1975`, and `simple-owner-primary-death-1975`.
2. Confirm Advanced and state/local tax OFF. Recalculate and inspect the annual RMD, original product, original owner and survivor payee. Check genuine calculated-zero federal NIIT and state bypass. Use the fixed post-RBD oracle above only for the matching 1960 fixture.
3. Save As to a new synthetic filename. Close and reopen. Record the accepted UUID, save as baseline, recalculate to create a distinct current UUID, and save. Swap twice, saving between swaps, and verify both UUIDs and the frozen amounts.
4. Open View PDF in the installed viewer and Save PDF through the native chooser. Confirm the product, election, Advanced mode, original/payee attribution, source UUID and NIIT disclosure.
5. In a disposable copy add positive unclassified brokerage and recalculate. Confirm refusal and preservation of the previous accepted history. For Owner conversion, use an eligible survivor Roth destination and check the source and receiving account against the conversion fixture.

## Exact versionable changes

- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/persistence/AnalysisSnapshotCodec.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controls/PendingRothSchedulingView.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- This report.

## Protected worktree SHA-256 hashes

```text
4FB50BC024456A696CA174B65D7A13D7D9C5FC82D168D6B79D657F3FAF4469C5 AGENTS.md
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
```
