# FED-D3B — Original Rollover IRA federal-only integration

## Baseline

Started on `main` at `60853d41d6b0d3ae7d6c0bf996b250eabafe48cf`, matching the local `origin/main`. The index and tracked working tree were clean. The sole untracked path was the [FED-D3A audit](PHASE-FED-D3A-EMPLOYER-AND-ROLLOVER-FEDERAL-CERTIFICATION-AUDIT.md), which was preserved. The checkpoint contains [native-accepted FED-D1 and FED-D2](PHASE-FED-D2-CLOSEOUT-AND-GIT-CHECKPOINT-REVIEW.md).

## Admission, ownership and settlement

| Profile | Basic/OFF survivor scope |
|---|---|
| Original Rollover IRA only | A deceased-owned original rollover occurrence can supply the required pretax IRA exposure. No Traditional IRA placeholder is required. |
| Original Traditional and Rollover IRAs | Each keeps its own serialized family and occurrence. Eligible positions of the same effective owner share the IRA minimum. |
| Original Traditional, Rollover and Roth IRAs | The traditional election covers both pretax IRA families. Original Roth remains spouse-as-owner under either election. |
| Rollover owned only by the survivor | Admitted when the deceased has the required qualifying pretax IRA exposure. A survivor-held rollover account does not create inheritance authority over another family. |
| Opening inherited and other out-of-scope accounts | Existing refusals remain for opening inherited obligations, Roth-only succession, employer plans, unsupported Advanced survivor execution, conditional benefits, incompatible opening evidence and unsupported chronology. Eligible conversion and funding evidence continue to be required. |

`FederalRetirementDecision` adds original Rollover IRA admission only on the OFF route. `SpousalIraRmdPolicy` uses the original IRA family flag already exercised by [R4-D3 and R4-D3A](PHASE-R4-D3A-VERSIONED-ROLLOVER-IRA-SPOUSAL-EXECUTION.md), with the existing federal prerequisite checks. `ProjectionEngine` selects that family treatment for execution and retained ownership. The Florida Schema 12 branch and its `FL-BASIC-SPOUSAL-ORIGINAL-ROLLOVER-IRA-V1` identity are preserved.

For either death direction, the existing death-year rules retain the decedent's statutory minimum and actual paying occurrences. The supported following January makes the Owner successor's existing occurrence part of the survivor's owner RMD group, with the survivor's applicable commencement and divisor. Under Beneficiary, the inherited obligation and original source remain separate. Opening balances and prior-year values are distinct. The existing opening-at-death certification excludes presatisfied deceased-owner payments requiring separate chronology. Ordinary opening RMD rules remain shared.

The scope reuses `OwnerRmdCalculator`, `RmdBalanceAggregator`, `OpeningRmdCalculator`, `SpousalIraRmdMembership` and `ProjectedWithdrawalAllocator`. IRA minima apply before discretionary spending and conversions. Each actual debit remains separately identified. Fully pretax distributions and taxable conversions use the same canonical federal receipts in trial and final settlement. No basis, Form 8606, state tax, or Medicare policy changes were made.

## Conversion authority and strategy

Original eligible rollover accounts may supply fixed and federal target conversions using the D2 version-1 schedule. The Owner successor may supply conversions after effective authority, subject to the existing age and source policy and verified same-effective-owner destination. Beneficiary-retained principal is ineligible. The survivor's eligible original IRA remains available. A succession changes account authority without creating a conversion or duplicating assets.

Before death, actual household RMDs remain the strategy trigger. From the death year, actual survivor owner IRA minima count, including eligible successor assets. Decedent death-year and beneficiary-retained obligations stay mandatory and taxable where applicable and are excluded from the survivor strategy trigger. Decedent-only Permanent Stop can resume within the configured window. Survivor-owned Permanent Stop history remains binding.

## Independent financial controls

| Control | Expected result |
|---|---|
| Death-year owner RMD | $808,000 / 20.2 = $40,000 for the decedent and $246,000 / 24.6 = $10,000 for the survivor. The combined $50,000 income produces $1,780 federal tax and $2,434.80 modeled Medicare under the pinned fixture. |
| Rollover-only, both directions and elections | Both rollover occurrences stay distinct. The $50,000 death-year minimum remains mandatory. The post-death Beneficiary fixture retains a $54,468.09 inherited minimum on its own obligation. |
| Grouped owner minimum | One survivor holds $246,000 in each IRA family. The $20,000 group minimum is debited from the first eligible Traditional IRA, leaving $226,000 there and $246,000 in Rollover IRA. With the decedent minimum, taxable mandatory receipts total $60,000. Employer composition refuses separately. |
| RMD-first fixed conversion | $246,000 − $10,000 − $20,000 = $216,000 remaining rollover principal. The $20,000 conversion has its own receipt in addition to $50,000 of household mandatory receipts. |
| Effective successor and federal target | The decedent's $40,000 death-year minimum is paid and the conversion from that occurrence waits until the following year. A $16,100 deduction and $20,000 target give $36,100 of room in the survivor year. The receipt identifies the original rollover and the survivor's Roth destination. |
| Federal funding feedback | For a $41,200 fixed conversion with $16,100 single deduction, solve federal tax and traditional funding withdrawal as \(T = 1240 + .12(41200 + T - 16100 - 12400)\). The rounded fixed point is $3,140.91, AGI $44,340.91, and final invested assets $196,859.09. |

Existing [D2](PHASE-FED-D2-SURVIVOR-ROTH-CONVERSION-INTEGRATION.md) and [F3](PHASE-R4-D5F3-SURVIVOR-FUNDING-AND-SCHEMA8-LEDGER.md) controls additionally preserve Medicare funding, taxable Social Security, insufficient-authorized-funding refusal and compatible conversion settlement. No historical numerical golden was adjusted.

## Historical identity and desktop workflow

Schema 16 already retains the account inventory, annual graph and receipt-level source and destination identities. Frozen inputs hold original family, ownership, RMD data, election, and schedules. Capture stamps either `FEDERAL-ONLY-STATE-LOCAL-OFF-ORIGINAL-ROLLOVER-IRAS-V1` or `FEDERAL-ONLY-ORIGINAL-ROLLOVER-IRAS-SURVIVOR-CONVERSION-V1`. The schedule stamp binds the cutoff and source policy. The reader independently reruns the frozen plan with state/local tax bypass, verifies the stamp, and compares the complete captured graph. Existing Traditional-only, mixed-IRA and conversion identities keep their prior behavior. Roth ownership evidence continues using the IRA-only contract with no employer transfer events.

`FederalOnlyExecutionTest` uses the production 50-state catalog and compares retained financial graphs for rollover-only and mixed profiles, including the conversion cases. It exercises FL, MI, AR, AL and CA within that matrix using the existing state-service non-invocation guard. The JavaFX wizard exercise uses actual Rollover IRA account selection, both death directions, fixed and federal target schedules, and both elections. It checks MI → FL → AR, Arkansas controlled-route non-invocation, accepted ledger snapshot, Save As/Open, two-way Swap and frozen PDF/CSV. Receipt mutations and invalid applied policy are checked through snapshot deserialization. Standalone native Windows acceptance remains pending.

## Modeling Policy Documentation Impact

The [living modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) were reviewed. After native acceptance, record fully pretax original Rollover IRA Basic/OFF support, admitted combinations, both elections, exact succession and owner cutoff boundaries, state invariance and both Schema 16 policy identities. Retain the employer, Roth-only, opening inherited and Advanced survivor limitations. The [canonical backlog](docs/backlog.md) records phase status.

## Automated verification

Used Java 25, IntelliJ's bundled Maven, offline mode, and the project-local `.codex-m2/repository`, serially. Focused selection was `FederalOnlyExecutionTest,FederalOnlyDesktopHistoryTest,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest,SpousalProjectionDesktopProvenanceTest,SpousalIraDeathYearExecutionTest`. The unchanged bounded suite used the literal trimmed content of `target/r2a4-suite-selector.txt` as `-Dtest`. SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9` before and after.

| Run | Executed | Passed | Skipped | Failures / errors | Exit |
|---|---:|---:|---:|---:|---:|
| Focused, `target/fed-d3b-focused.log` | 129 | 129 | 0 | 0 / 0 | 0 |
| Bounded, `target/fed-d3b-bounded.log` | 6,166 | 6,131 | 35 | 0 / 0 | 0 |
| Final changed test classes, `target/fed-d3b-final-controls.log` | 78 | 78 | 0 | 0 / 0 | 0 |

Fourteen additional test cases ran in the unchanged bounded selector, alongside 6,117 earlier passing cases and the same 35 skips. The bounded run covered final production code, all added test cases and existing enabled-state controls. Several added assertions in those same tests, covering the fixed conversion destination balance and additional history mutations, were compiled and verified separately after the bounded run.

## Native Windows acceptance checklist

1. Turn state/local income taxes OFF and select Basic. Create synthetic married plans with original Rollover IRAs and test both death directions under both elections. Repeat with Traditional and Roth IRA accounts and with rollover exposure held by the survivor only alongside an eligible deceased IRA.
2. Inspect death-year minimums, first-survivor-year authority, beneficiary distributions and source balances. Run fixed and federal target conversions under Continue, Skip and Permanent Stop. Confirm beneficiary assets cannot fund a conversion and prior decedent-only cutoff permits resumption when the survivor is eligible.
3. Change residence among MI, FL, AR, AL and CA. Compare federal tax, Medicare, conversion and balances, and confirm state/local tax stays zero.
4. Save, reopen, Save As and reopen the copy. Inspect History, Swap both ways and confirm frozen ledger, PDF and CSV amounts and policy. Turn taxes ON and reopen OFF history. Check an intentionally unsupported employer or opening inherited position produces centered refusal and preserves the prior result.

## Next phase and Git scope

FED-D3C remains deferred. It requires separate Traditional 401(k) plan, participant and RBD authority, rollover and beneficiary evidence, survivor cutoff approval and independent historical and funding certification. No private plans were opened. Synthetic fixtures and ignored build logs are used. No Git staging, commit or push is authorized during this phase.

| Changed files | Purpose |
|---|---|
| `FederalRetirementDecision.java`, `SpousalIraRmdPolicy.java`, `ProjectionEngine.java` | OFF admission and selection of the existing original-IRA-family policy, applied identity and ownership reconstruction |
| `CompleteProjectionSnapshot.java` | Frozen scheduling stamp and disclosure for the two new identities |
| `FederalOnlyExecutionTest.java`, `SpousalProjectionDesktopProvenanceTest.java` | Numerical, all-state, lifecycle and tamper coverage |
| `docs/backlog.md` and this report | Scope, evidence and acceptance status |

The D3A audit report remains separately untracked. The required report's relative links and whitespace were checked. Local build logs are ignored and excluded from any checkpoint.

Automated certification is complete for the stated scope. Checkpoint readiness remains pending native Windows acceptance and separate Git authorization. The replay tests compare the retained graph and validate the effects of the recomputed divisor. Schema 16 does not store a standalone original-owner divisor field for direct mutation.
