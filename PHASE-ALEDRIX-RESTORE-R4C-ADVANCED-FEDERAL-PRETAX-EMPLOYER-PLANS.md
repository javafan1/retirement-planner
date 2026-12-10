# R4C Advanced federal pretax employer plans

## Baseline

Local main, origin/main, GitHub main and the peeled `aledrix-restore-r4b-certified` tag resolved to `05dad7e6c39e82883de682bb0d6ba70f72e0244f`. The local and remote annotated object was `f6061477fc35fe11abe5b04f71607c1f592d04b1`. The index was empty and no Git operation was active. R4B-R1 recorded 6,699 bounded passes, 35 approved skips, 384 focused passes, 12 V6 semantic refusals and confirmed native acceptance. The 22 pre-existing worktree changes were inventoried in `target/r4c-protected.txt`.

## Existing capability audit

| Capability | Traditional 401(k) | Traditional 403(b) | Traditional governmental 457(b) |
|---|---|---|---|
| Federal certification foundation | FED-D3C and R4-D4, including both Owner and Beneficiary after the supported RBD | FED-D3D, including separate contract minima, Owner and Beneficiary | FED-RET-B2/B3 and FED-RET-D, including separately settled plan minima, Owner and Beneficiary |
| Creation, editing, original ownership, growth, ordinary pretax distributions | Existing AccountFactory, AccountDialog, projected portfolio and federal receipt graph | Same, with separate account subtype | Same, with governmental-only subtype and existing owner-access assumption |
| Lifetime and death-year RMD | EmployerPlanRmdService and ProjectedWithdrawalAllocator use original occurrences | Same, with each contract paying its obligation | Same, with a distinct 457(b) block |
| Spouse Owner | Existing mandatory-first virtual IRA transition in original occurrence | Existing contract-specific treatment through the same settlement | Existing governmental plan treatment through the same settlement |
| Spouse Beneficiary | Existing retained employer obligation and Single Life factors | Same, retaining contract identity | Same, retaining governmental plan identity |
| Roth and survivor commencement | Existing eligible original source and spouse Roth rules. The virtual rollover balance has no new elective conversion authority. | Same | Same, including the previously admitted ordinary governmental plan source assumption |
| Spending, taxes, NIIT, Medicare and IRMAA | Shared withdrawal and federal funding calculators. Advanced applies genuine NIIT. | Same | Same |
| Results, PDFs, Save/Open, replay | Prior Basic and existing ordinary Advanced routes. Annual schema 17 for the restored frozen employer route. | Annual schema 18 | Annual schema 20 |
| Admission boundary | Preserve existing ordinary Advanced and state-enabled admission. Restore only supported Advanced federal succession. | Same | Restore supported Advanced federal-only ordinary and succession profiles. State-enabled and analyzer admissions do not widen. |

The restored profile admits one pretax employer product family at a time, with original Traditional/Rollover IRA and eligible surviving Roth IRA support where the existing federal decision admits it. Broader employer mixtures, SEP/SIMPLE mixed with the new employer profile, all designated Roth employer profiles, conditional benefits, unclassified brokerage, inherited opening positions and unsupported chronology remain outside this profile. The existing model assumes fully pretax balances, supported sole-spouse terms, and compatible payout and rollover eligibility. It has no basis, vesting or loan inputs. Nongovernmental 457(b) remains outside scope.

## Frozen history and reuse

Complete V7 identifies `LEGACY_ADVANCED_FEDERAL_PRETAX_EMPLOYER_FROZEN_RULES_V1`. It reuses the existing frozen envelope, codec dispatch, government rules, NIIT rules and verified Single Life table. The rollover-year mandatory payment now receives that table through the existing membership constructor. The engine reuses the same federal retirement decision, per-plan RMD settlement, virtual rollover and Beneficiary models, annual account graph, tax-funding and conversion calculations. V7 reuses annual schemas 17, 18 and 20. Earlier profiles retain their annual schemas and existing version gates. The codec binds verified frozen NIIT before receipt decoding, and complete replay verifies provenance and full annual graph equality.

The controller keeps the state-OFF boundary, plan and settings revisions, and accepted history lifecycle. Existing 401(k) and 403(b) ordinary Advanced plans keep their established production route. State-enabled, independent and analyzer routes retain their prior admission. The separate ordinary positive-NIIT control remains within its prior certified domain.

## Financial and integrity controls

| Fixture | Independent oracles and retained evidence |
|---|---|
| Ordinary spending/federal tax funding, each product | $500,000 opening, zero configured growth, $40,000 spending plus tax funding. With $32,200 deduction and 10% marginal rate, tax is $866.67, gross taxable withdrawals $40,866.67 and ending pretax balance $459,133.33, rounded to cents. Original product pays the debit. |
| Matching post-RBD household for each product | $808,000 original employer balance divided by 20.2 gives $40,000, with a separate $10,000 survivor IRA minimum. Death-year federal tax is $1,780 and Medicare $2,434.80. |
| Matching post-RBD Beneficiary | $768,000 remaining employer principal divided by 14.1 gives $54,468.09 from the original employer occurrence. |
| Matching post-RBD Owner | Pay the $54,468.09 plan minimum before the January transfer. The rollover retains the original product and $713,531.91 eligible principal. |
| Matching Owner conversion worksheet, each product | $45,293.11 mandatory cash, $16,100 deduction and $50,000 taxable-income target give $20,806.89 of conversion and $66,100 AGI. The authorized conversion uses the survivor's original IRA and Roth IRA and keeps the employer rollover distinct. |

The fixtures use genuine NIIT zero with zero recognized investment income. The production conversion case refuses Beneficiary successor authority. Two pretax employer families together refuse in this phase. Existing retirement policies still govern RBD and unsupported source evidence.

An isolated ordinary-growth probe used the same spending and funding control with a 5% pretax return. Across all three products, $500,000 opening and $25,000 growth less $40,866.67 gross withdrawals yielded $484,133.33 closing and unchanged $866.67 ordinary federal tax. See `target/r4c-growth.log`.

Positive complete production snapshots precede the mutation checks. Beneficiary snapshots cover rule payloads, input digest, mode, unknown or mismatched policy/version, RMD, state and NIIT evidence, original product, owner, payee and election. Owner cases independently alter the retained direct rollover date and transfer amount. Date refusal comes from the retained rollover's January 1 requirement. The changed amount reaches the complete canonical replay comparison. Each product's accepted conversion snapshot rejects unauthorized occurrence references and conversion year changes through the same production decoder and annual comparison. Installed-resource probes are isolated from production data.

## Development test iterations

- `target/r4c-initial.log` passed 252 tests.
- `target/r4c-focused.log` ran 560 tests with two failed assertions. The altered rollover date correctly failed the earlier retained direct-rollover validator. The test now asserts that specific production refusal.
- `target/r4c-focused-rerun.log` ran 563 tests with one error at a new PDF assertion. The pre-RBD 401(k) case had no employer debit row to infer the product label from. V7 disclosure now reports the frozen original employer product and original owner even when no employer debit occurs.
- `target/r4c-focused-final.log` passed all 563 tests, zero skips, failures or errors, Maven exit 0. It includes federal execution and RMD, spousal admission, snapshot persistence and swap, Results/PDF, frozen NIIT, estimator, detailed states, Arkansas and analyzer fingerprints.
- `target/r4c-bounded.log` recorded 6,749 total, 6,713 passed, 35 skips, one assertion failure, zero errors and exit 1. `ApplicationSettingsUiTest.directoryDerivationExportOverrideSaveAndCancelUseDetachedDraft` found the original settings directory on disk after its six-second polling window for the async save. The test and settings path are outside the R4C diff. An unchanged bounded rerun records whether it reproduces.
- `target/r4c-bounded-rerun.log` completed with 6,749 total, 6,714 passed, 35 skips, zero failures or errors and exit 0. The settings-dialog test passed in the rerun. That JVM compiled before the supplemental PDF disclosure changes, which receive their own final run.

The bounded runs use the original `target/r2a4-suite-selector.txt` with SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`, IntelliJ Maven offline, the repository-local cache and normal Maven lifecycle with no fork-timeout override.

## Desktop and fresh-JVM evidence

Six Windows production JavaFX adapter runs used the real MainWindow Recalculate action, then verified Save, reopen, Save As, both Results PDF actions and original UUID. Production history tests additionally exercised the two swap directions, V7 annual equality and frozen-rule drift. The Windows adapter used an automated chooser and viewer. The six saved copies reopened in separate JVMs with their original UUIDs, original employer products, V7 policy and state-bypass evidence. Five matching post-RBD adapter fixtures retained $1,780 first-year federal tax. The pre-RBD 403(b) Owner fixture retained zero first-year federal tax. Logs are `target/r4c-desktop.log` and `target/r4c-process-replay.log`. The first ignored fresh-JVM diagnostic invocation had a local variable name conflict and was corrected before the successful six-profile run.

The independent controller probe produced `target/r4c-native-fixtures/401k-owner-conversion.json` and refused positive unclassified brokerage while retaining the preceding accepted V7 UUID. See `target/r4c-additional-fixtures.log`.

The production ledger already exposes the transfer. A final PDF review found that the existing exporter omitted the direct rollover amount and receiving virtual Traditional IRA, and skipped ordinary survivor conversion destination detail. The R4C Advanced/state-OFF employer succession renderer now displays these from the accepted rollover and conversion evidence. Owner PDF tests assert the $713,531.91 transfer and virtual IRA label. Existing report profiles keep their prior rendering route.

The candidate with this disclosure passed its focused rerun with 563 passes, zero failures, errors or skips. See `target/r4c-focused-certified.log`. Seven Windows production adapter profiles then passed, including the additional 401(k) Owner conversion fixture. Its Results PDF actions showed the $20,806.89 conversion and receiving Roth IRA. See `target/r4c-desktop-final.log`.

Each of those seven saved copies reopened in a fresh JVM. Production component validation checked the exact annual graph as well as the UUID. The probe confirmed the explicit V7 policy, annual schemas 17, 18 and 20, the retained original employer type and calculated-zero NIIT with state OFF. See `target/r4c-process-replay-final.log`.

## Manual Windows acceptance

Use the actual Open chooser to open these synthetic files. Confirm Advanced and state/local taxes OFF, then recalculate and inspect original product, original owner, payee, RMD, state bypass and genuine calculated-zero NIIT.

| Fixture | Expected check |
|---|---|
| `target/r4c-desktop-final/401k-owner-conversion/synthetic.json` | Owner, following-year $45,293.11 mandatory cash, $20,806.89 authorized survivor IRA conversion, $50,000 taxable income. The direct rollover remains separate from the conversion receipt. |
| `target/r4c-desktop-final/traditional_403b-beneficiary-primary-death-1960/synthetic.json` | $40,000 death-year employer RMD, $50,000 household RMD, $1,780 federal tax, $54,468.09 following-year original contract minimum, Beneficiary payee. |
| `target/r4c-desktop-final/traditional_governmental_457b-owner-spouse-death-1960/synthetic.json` | $40,000 death-year employer RMD, $50,000 household RMD, $1,780 federal tax, $713,531.91 eligible Owner rollover. |
| `target/r4c-desktop-final/traditional_403b-owner-spouse-death-1975/synthetic.json` | Matching pre-RBD Owner profile, no decedent employer minimum in the death year and zero ordinary federal tax that year. |

Save As to a new synthetic filename, close and reopen. Record the saved UUID. Save as baseline, recalculate to create a distinct current UUID, and save. Swap both ways, saving between swaps. Confirm the source UUID and frozen ledger at each step. Open View PDF in the installed viewer and Save PDF through the native chooser. Confirm the employer product, mode, state OFF, election, attributable receipts, accepted UUID and NIIT. In a disposable copy, add positive unclassified brokerage and confirm refusal preserves prior accepted history.

Manual Windows acceptance is pending user confirmation.

## Final bounded certification and readiness

The final candidate, including the rollover and conversion PDF disclosures, finished with Maven exit 0 and BUILD SUCCESS in 11 minutes and 6 seconds. The run recorded 6,749 total, 6,714 passed, 35 approved skips, zero failures and zero errors. Across 691 classes, only FederalOnlyExecutionTest increased from 189 to 195 and ProjectionPdfExportTest from 57 to 66. Those 15 added cases account for the entire increase from R4B. Approved skips matched by class and count. See `target/r4c-bounded-final.log` and `target/r4c-bounded-final-exit.txt`.

All 22 protected and eight tested candidate hashes matched at closure. Git diff --check passed, and the index remained empty. Local main, origin/main and actual GitHub main remained at the verified R4B commit, with its annotated object and peeled tag unchanged. Automated verification is complete. Interactive native Windows acceptance remains the release gate. No staging, commit, tag or push occurred.

## Exact versionable scope

- `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java`

- src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
- src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java
- src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
- src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java
- src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
- This report.

## Protected SHA-256 inventory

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
