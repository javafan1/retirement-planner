# FED-D1 — Mixed Traditional and Roth IRA spousal inheritance

## Repository and prior certification

Started with a clean main and empty index at `7e82aaf1e662a4996ac0137958356e946b1e9eb9`, matching local origin/main. This checkpoint includes FED-A through FED-B3A. FED-B2 native Windows acceptance was recorded. FED-B3 and FED-B3A retained their documented automated results and pending native acceptance at that checkpoint. The prior bounded baseline was 6,092 passed, 35 skipped and zero failures or errors. All investigation and validation used synthetic inputs.

Reviewed the prior [survivor-funding correction](PHASE-R4-D5F3-SURVIVOR-FUNDING-AND-SCHEMA8-LEDGER.md), [Roth Schema 14 persistence](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md) and [B3A admission investigation](PHASE-FED-B3A-NATIVE-SPOUSAL-IRA-ADMISSION-INVESTIGATION.md). The C5 report records automated certification within its Florida scope and pending standalone native acceptance. That coverage served as a regression control.

## Admission and financial rules

| Profile | FED-D1 result |
| --- | --- |
| Basic OFF with original Traditional and original Roth IRAs and supported spousal death | Admitted when the existing Traditional IRA survivor prerequisites are met, including a deceased-owned original Traditional IRA occurrence, compatible chronology and opening evidence, and adequate eligible funding |
| Traditional Owner or Beneficiary | The selected traditional policy and federal RMD calculation remain in effect |
| Original Roth IRA after modeled death | Existing C5 spouse-as-owner authority applies under either traditional election |
| Roth 401(k) or other employer family | Continues to refuse under the new OFF profile. Florida's existing enabled route retains its separate confirmation, destination and provenance requirements |
| Active conversion, unsupported conditional benefit, Advanced survivor mode, existing inherited opening positions | Continue to refuse under their existing federal checks |
| Unsupported funding | Continues to refuse without replacing the accepted result |

`FederalRetirementDecision` admits the mixed composition only for the OFF route. The enabled Florida route retains its former admission and financial policies. `ProjectionEngine.projectFederalOnly` composes `SpousalIraRmdPolicy` with the existing Roth succession allocator, chronology, opening evidence and source attribution from `RothEmployerSuccession`. In the mixed route this component accepts original Roth IRAs only and generates no rollover transfer. A survivor's original Roth account retains its existing authority. When only the survivor has Roth exposure, the mixed profile records its identity without inventing a successor event.

During the death year the deceased Roth occurrence stays attributed to its original owner and cannot supply ordinary withdrawals. Authority begins the following January 1 and remains attached to the original occurrence. No cash or asset transfer is modeled for a Roth IRA ownership transition. Qualified Roth withdrawals are federally tax-free and carry the survivor payee and original occurrence. Roth principal has no owner lifetime RMD. Traditional mandatory distributions remain separate and run first. C5 exact-growth settlement is reused when the Roth succession component is active. Federal tax and Medicare use the existing canonical funding settlement with the state layer disabled, including during tax trials. Filing status, Social Security, brackets, and Basic's omission of NIIT follow existing policy. A portfolio mix can change financial amounts through balances, qualified versus taxable withdrawal choices, and growth allocation while the applicable federal RMD method and authority stay fixed.

A Roth-only succession request, including households whose Traditional IRAs all belong to the survivor, remains outside this integration of the existing Traditional IRA survivor profile. Employer Roth reuse was evaluated and deferred. Its rollover requires separate evidence of authorization, full-balance transfer timing and destination, plus OFF funding and replay verification. No employer rollover evidence is admitted in this version of the new route.

## Historical decision

Schema 16 is reused with required distinct applied identity `FEDERAL-ONLY-STATE-LOCAL-OFF-MIXED-IRAS-V1`. When a Roth succession event applies, the retained extension records `FEDERAL-SPOUSAL-ROTH-IRA-SUCCESSION-EXACT-GROWTH-V1`, indexed source and original owner, survivor, effective date, and opening principal. The frozen inputs and applied stamp retain the traditional election, chronology, household and mode. Annual rows retain RMDs, source and payee, withdrawals, taxes, Medicare, growth and balances. Existing Schema 16 payloads retain their original stamp and financial graph. An older reader fails closed on new OFF Roth evidence or the new applied identity. The old enabled Schema 14 replay remains separately dispatched.

The focused withdrawal oracle also identified a shared retained receipt check that required full taxation for all successor debits. The check now accepts zero taxable amount for the existing qualified Roth successor category and still requires full taxation of supported Traditional successor distributions. No prior accepted graph or enabled-state calculation was changed. Complete snapshot acceptance and restoration independently reconstruct the full OFF annual graph and compare the retained evidence and applied identity. The schema refuses employer transfers under this new profile. The new mixed history control modifies captured opening principal and verifies rejection. Existing Schema 16 tamper tests also cover financial rows, tax, Medicare, effective payee, RMD divisor and policy fields.

## Synthetic certification

The full 50-state matrix runs four post-RBD mixed configurations and uses the complete retained graph and policy decision from each execution. That includes FL, MI, AR, AL and CA, with throwing adapters for enabled state registry entries and assertions that annual state/local tax is zero and Arkansas controlled evidence absent. Both death directions and both traditional elections are tested. JavaFX pre-RBD controls build the mixed plan through the actual wizard. They Apply the death, change the traditional election, Recalculate, change MI to FL, and inspect the death-year and following-year ledger. They exercise Save As/Open, both Swap directions and PDF/CSV exports with frozen effective ownership and OFF policy.

Independent examples use explicit inputs and expected results:

- In the post-RBD fixture, 808,000 / 20.2 and 246,000 / 24.6 yield two traditional obligations totaling 50,000. The zero-return Roth stays at 100,000 through the death year, enters following-year ownership with the same principal and contributes zero to AGI. The beneficiary uses 768,000 / 14.1 = 54,468.09 in the next year. The Owner case uses the established owner schedule.
- In the withdrawal control, 1,000 of available survivor Traditional IRA funding alone cannot meet 2,000 of expenses during the death year. The original Roth becomes accessible the next January. At zero return it supplies the remaining 1,000, leaving 99,000. Total spending withdrawals are 2,000, federal AGI is 1,000 and federal tax is zero under the fixture's existing deduction.
- The positive-return control grows 100,000 at 5% to 105,000 and 110,250 across the succession date, with zero RMD and income from the transition.
- Existing state-neutral federal controls exercise the 1,000 tax-funding fixed point, cash/IRA funding and Medicare reconciliation. Existing C5 tests independently cover exact growth and rollover conservation and remain distinct from the new employer-excluded profile. Bounded regression preserves enabled Arkansas, Michigan, Florida, and other state calculations and the former Traditional-only OFF profiles.

## Verification

Final focused: 141 passed, zero failures, errors or skips, Maven exit 0 (`target/fed-d1-focused-certification.log`). Earlier focused logs record the inherited fixture cash reserve, the retained tax-free receipt validator defect, and an assertion that compared detached object identities. The fixture now isolates available funding, the shared receipt invariant was corrected, and the test compares serialized occurrence indices and the replayed owner/payee. Final bounded: 6,103 passed, 35 skipped, zero failures or errors, Maven exit 0 (6,138 total, `target/fed-d1-bounded.log`).

Java 25, IntelliJ bundled Maven and the offline project-local repository were used serially. The selector is unchanged at SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The focused selection covers FederalOnlyExecutionTest, FederalOnlyDesktopHistoryTest, SpousalProjectionDesktopProvenanceTest, RothSuccessionHistoryTest, RothEmployerSuccessionExecutionTest, RothSuccessionGrowthTest, ArkansasControlledWorkflowTest and ProjectionSnapshotPersistenceTest. Commands use `mvn.cmd -o -Dmaven.repo.local=<workspace>/.codex-m2/repository -Dtest=<selection> test`, with the bounded selection read directly from `target/r2a4-suite-selector.txt`. Logs are under target.

Changed production classes are `FederalRetirementDecision`, `ProjectionEngine`, `SpousalIraRmdPolicy`, `RothEmployerSuccession`, `RothSuccessionExecutionEvidence`, `RetainedProjectionSnapshot` and `CompleteProjectionSnapshot`. Changed tests are `FederalOnlyExecutionTest` and `SpousalProjectionDesktopProvenanceTest`. The policy backlog and this report document the phase.

## Modeling Policy Documentation Impact

Reviewed the [living modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md), and [canonical backlog](docs/backlog.md). After native acceptance, update the two living documents to identify the Basic/OFF mixed original-IRA composition and mixed Schema 16 stamp, both traditional elections, and independent Roth spouse-as-owner treatment beginning the following January. Record retained owner and payee evidence and existing exact-growth semantics. Preserve qualified Roth and pretax Traditional assumptions, opening inherited IRA exclusions, disabled active survivor conversions, separately governed employer rollover, and existing ON scope. FED-D2 survivor conversions, FED-B4 analysis surfaces, generic Basic state tax, Advanced NIIT expansion and detailed state integration remain separate.

## Native Windows checklist

1. In Basic with state/local taxes OFF, create one original Traditional IRA and one original Roth IRA for each spouse. Run with each death direction.
2. Toggle the Traditional election and verify that only the traditional succession treatment changes. Inspect the death-year and following-January ledger for authorization, RMDs and tax-free Roth receipts.
3. Change MI to FL and AR. Check balances, federal tax and Medicare, zero state/local tax and the absence of Arkansas controlled admission.
4. Save, reopen, Save As, check History and swap both directions. Verify frozen ledger, PDF and CSV.
5. Try an enabled conversion or unsupported employer or opening inherited position. Confirm the federal refusal and retention of the last accepted UUID and result.

The working tree has ten tracked modifications and one untracked report. Tracked and new-report whitespace and relative documentation links were checked. The source and report privacy review found no private plan payloads. Native Windows acceptance was subsequently confirmed by the user. Checkpoint approval remains pending. See the [closeout report](PHASE-FED-D2-CLOSEOUT-AND-GIT-CHECKPOINT-REVIEW.md). Git history and index were preserved. No private saved plans were inspected.
