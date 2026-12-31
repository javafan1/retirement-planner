# STATE-RESTORE-2A — C-D2 pension qualification investigation

**Reproduced on sample H. The owner approved the diagnostic correction recorded in the [certification](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md).** Pennsylvania's Detailed calculator refuses every positive pension receipt and independently refuses a positive pension total. Both edited records reached that calculator intact before and after Save and Open. No current combination of Pension editor choices or dates can satisfy this path.

The refusal preserves a documented financial safeguard. The application lacks evidence of the original plan's eligibility under Pennsylvania's rules. It makes no finding that either pension is taxable or legally ineligible. The message suggests that a survivor payment might be at fault and gives no indication that the editor cannot resolve the limitation.

## Reproduction and evidence

I copied [H, I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen.json) into an isolated test directory. The original SHA-256 remained `59BB69A1DCBFE1FE33A769D4E5E42D495B545F973A95EBA7DC0B9F77C9C76E44`. The plan used Detailed State Calculations, NIIT off, no stored mode, spouse death in 2035 and the Beneficiary election.

A disposable JavaFX harness drove the production `MainWindow` controls on the FX thread, including Tax Configuration, Apply Configuration, Income Sources → Edit, both modal Pension dialogs and Results → Recalculate. It used controller Open and Save with the production JSON repository, closed the test session and reopened the same file in a new controller and window. This exercised the actual editors and worker with automated control events. It did not exercise native file choosers or constitute manual Windows acceptance.

| Step | Observed result |
| --- | --- |
| Open H and calculate Michigan | Accepted 2034–37. Ending investable assets were $1,406,991.18, matching the [native H reference](STATE-RESTORE-2A-GROUP-C-D2-NATIVE-WINDOWS-ACCEPTANCE.md#L18). |
| Change only residence to Pennsylvania, apply and recalculate | 2034 `MISSING_RETIREMENT_QUALIFICATION`. Both pensions still had unknown facts. |
| Edit each owner's pension, accept both dialogs and recalculate | Same Pennsylvania refusal. The controller revision advanced from 3 to 4 to 5. Both edited records appeared in the frozen request and at the Pennsylvania pension branch. |
| Save, close the session, reopen and recalculate | Identical frozen plan inputs before close and after reopen. Saved JSON and Tax Configuration showed PA. Same two edited receipts and 2034 refusal. |
| Change only residence on the reopened copy to Iowa, apply and recalculate | Same 2034 reason code on both edited ordinary receipts. |
| Change only residence to Alabama, apply and recalculate | Calculated all four years. 2034 state tax was $0.00. The C-D2 annual assertions passed, including survivor amounts and recipients. |

Each failed calculation left the prior Michigan snapshot in place. The Results disclosure still identified Michigan and marked the projection outdated. The same accepted snapshot ID survived reopening. No failed projection became current.

### What reached the state calculators

Both rows are named `Pension 0`. I selected each by owner and checked the two separate records, the saved JSON, the reopened model and the frozen controller input. Read-only debugger breakpoints inspected the actual source and annual total inside the state calculators. Neither pension's start date (January 1, 2026), open end date, $3,000 monthly benefit, $1,500 survivor benefit or zero COLA changed.

| Fact on each original pension | H as supplied | H after editing and reopening | C-D2 Alabama DB control for H |
| --- | --- | --- | --- |
| Separation | UNKNOWN | SEPARATED | UNKNOWN |
| Retirement conditions | UNKNOWN | MET | UNKNOWN |
| Both event dates | null | null | null |
| Legal plan classification | UNKNOWN | DEFINED_BENEFIT_414J | DEFINED_BENEFIT_414J |
| Original source | UNKNOWN | EMPLOYER_RETIREMENT_PLAN | UNKNOWN |

**Why 2034 failed.** The projection starts January 1, 2034. Both owners are alive and each receives $36,000 for the year. Pennsylvania saw PRIMARY → PRIMARY and SPOUSE → SPOUSE, with a $72,000 pension total. The first ordinary receipt already triggers the refusal. The survivor wording is a fixed string used for every pension. No 2035 Pennsylvania calculation was reached.

The Alabama run exposed the later receipts through the same income path. In each of 2035–37 the primary received $36,000 from the primary plan and $18,000 from the spouse's plan. The second receipt still identified SPOUSE as original owner and PRIMARY as recipient. Both carried the four edited facts and null dates. This verifies survivor propagation without assuming Pennsylvania would accept the survivor benefit.

## Which controls succeeded

**There is no successful classified Pennsylvania Detailed control in C-D2.** The [admission matrix, line 85](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md#L85) places three states and the classification checks in one paragraph. The test code resolves the ambiguity.

- [DetailedRetirementHistoryTest, method alabamaClassifiedPensions](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java#L227) constructs only `-AL-` IDs in `alabamaClassifiedPensions`. It sets only the DB or DC classification. For H, I directly ran that existing test method for both classifications across I01, I03 and I05. All six observations passed. Only I05 exercises Detailed state tax.
- [The matrix test, method originalRothMatrix](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java#L470) checks federal and estimator prerequisites separately. It expects 2034 Detailed refusals for pension profiles F, H, J and L in PA and IA and material DB/DC ambiguity in the unclassified AL fixtures. The paired no-pension cases E, G, I and K calculated in the existing matrix. Together these profiles cover both death directions and both Traditional IRA succession elections. No matrix rerun was needed.
- [The supplied PA sample F, method originalRothSamples](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java#L261) is an expected refusal. Its successful result is the recovery after switching to Michigan.
- [The separate Pennsylvania research worksheet, lines 112–114 and 273–274](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/simplified/PennsylvaniaProductionAdmissionAuditTest.java#L112) explicitly supplies `ELIGIBLE_PLAN_AND_RETIRED = ELIGIBLE` and marks production admission unsupported. The [PA-PENSION golden fixture](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/simplified/StateTaxGoldenFixturesTest.java#L79) also supplies that premise. Neither derives it from an edited pension.

## Production trace

Java paths below are relative to [the application package](../src/main/java/com/daviddunn/retirementplanner).

| Boundary | Source and finding |
| --- | --- |
| Editor and owner update | `ui/dialogs/PensionDialog.java:376–488` validates the core fields and copies participant facts, classification and origin onto the replacement pension. `ui/controls/RetirementParticipantFactsEditor.java:110–117` accepts blank event dates. `ui/views/IncomeSourcesView.java:159–169,199–233,587–595` replaces the selected object in its owner's list and invokes the change callback. `ui/MainWindow.java:200–201,1851–1857` marks the plan modified. |
| Save and Open | `domain/income/Pension.java:24–56` exposes all three properties. `ui/controller/ApplicationController.java:2366–2382,2464–2482` and `persistence/JsonRetirementPlanRepository.java:120–124,236–286` write and reload the current plan. The JSON contained both affirmative status pairs, both classifications and both origins. |
| Residence and input capture | `ui/views/PlanningModeView.java:185–190`, `ui/views/AssumptionsView.java:1514–1570` and `ui/MainWindow.java:208–215` commit residence and invalidate tax configuration. `ui/controller/ApplicationController.java:1433–1471` reuses accepted inputs only on a match. The PA binding equaled the current plan freeze. `app/projection/CompleteProjectionSnapshot.java:163–175` restores the worker plan from that document. |
| Ordinary and survivor income | `domain/projection/ProjectionEngine.java:2090–2093,2258–2274` passes annual pension income and sources into pricing. `domain/income/HouseholdPensionIncomeCalculator.java:27–61` selects the actual recipient and amount. `domain/income/IncomeSourceAttribution.java:469–493` retains original owner, participant facts, classification and origin separately from recipient. |
| Failure and retention | `ui/controller/ApplicationController.java:1554–1576` joins the worker before attaching a successful snapshot. `ui/MainWindow.java:1332–1343,1367–1377` reports failure and retained results. `ui/ProjectionFailureMessages.java:27–46` passes through this reason. |

### State decisions and optional dates

- **Pennsylvania.** [PennsylvaniaProductionTaxCalculator](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/PennsylvaniaProductionTaxCalculator.java#L82) skips zero gross, then adds the reason unconditionally for `PENSION` at lines 107–110. Lines 141–147 independently add it for positive aggregate pension income, even if attribution is absent. Sets collapse the repeated message. Neither branch reads participant status, dates, classification, origin or survivor identity. Changing just one branch would still leave the other refusal.
- **Iowa.** [IowaTaxBaseBridge](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/iowa/IowaTaxBaseBridge.java#L77) independently refuses the positive total at lines 77–80 and each positive pension at 106–107. The same limitation applies even to edited H. The states share receipt data and a reason code, with separate decisions in their adapters.
- **Alabama.** [AlabamaProductionTaxCalculator](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/AlabamaProductionTaxCalculator.java#L100) checks recipient, taxable amount and explicitly unmet conditions, then uses original DB/DC classification at lines 100–121. Lines 157–172 compare outcomes when classification is unknown. H's confirmed DB classification resolves that ambiguity. Alabama has no equivalent blanket refusal.
- **Dates.** [RetirementParticipantFacts, lines 97–110](../src/main/java/com/daviddunn/retirementplanner/domain/model/RetirementParticipantFacts.java#L97) preserves undated affirmative selections but returns `UNKNOWN` when asked if the events had occurred by a particular date. Alabama checks for `NOT_MET`. Pennsylvania and Iowa never ask those date questions in their pension branches. Adding dates cannot fix these refusals. No substitute dates were invented.

## Missing evidence and smallest correction

The [PA rule](../src/main/resources/tax/state/state-tax-2026.json#L453) requires `ELIGIBLE_PLAN_AND_RETIRED`. The adapter validates that rule when loading the dataset at lines 49–54. It has no production assessment establishing **whether the original arrangement meets Pennsylvania's eligible retirement plan requirements**. Employer Plan identifies origin. Defined Benefit identifies benefit design. Separated and Met describe the participant. None establishes the plan's legal terms.

Pennsylvania's guidance distinguishes written terms communicated to participants, retirement and service criteria, continuing periodic benefit provisions and limits on distributions during employment. Ordinary retirement payments also require retirement from service under the applicable criteria. The event dates could help establish timing if a future assessment needed it. They cannot establish plan terms. Payments due to death have separate beneficiary rules. A modeled survivor amount alone does not establish the legal basis of that payment. See the [Pennsylvania Department of Revenue's Gross Compensation guide, Pennsylvania Eligible Retirement Plans](https://www.pa.gov/agencies/revenue/forms-and-publications/pa-personal-income-tax-guide/gross-compensation) and the project's [production admission decision](../PHASE-6D3B-PENNSYLVANIA-PRODUCTION-INTEGRATION.md#L70). The [participant-facts policy](../PHASE-6D3A1-GENERIC-RETIREMENT-TAX-QUALIFICATION.md#L117) explicitly preserves this distinction.

**Recommendation accepted for messages and documentation only.** Keep the refusal, reason code and retained Results behavior. Clarify that the successful C-D2 classification controls were Alabama-only. Use one consistent explanation for both Pennsylvania checks and remove the suggestion of a survivor issue when only ordinary receipts exist.

> Pennsylvania cannot calculate tax for 2034 because this model cannot verify the pension plan's eligibility. The Pension editor's classification, employer source and retirement dates cannot establish that eligibility. Previous results retained.

Apply the same clarity to Iowa's own limitation. Preserve the existing conditional retention sentence only when accepted results exist. If the owner wants positive Pennsylvania pensions to calculate, that requires a separately approved state qualification assessment for ordinary and survivor receipts, with complete attribution reconciled to the annual total and refusal when evidence remains insufficient. No current field supplies that assessment. No change to shared financial workers, historical compatibility or saved-plan handling is indicated.

## Verification boundary

IntelliJ's bundled Maven ran offline `test-compile` with the repository-local `.codex-m2/repository`. The isolated JavaFX reproduction and the H invocation of `DetailedRetirementHistoryTest.alabamaClassifiedPensions` ran directly under Java 25 using the compiled test classes. [DirectIraOracles.verifyOriginalRoth](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DirectIraOracles.java#L214) passed for the Michigan and edited Alabama projections. I reviewed the existing matrix and Pennsylvania worksheets without regenerating either. Temporary probes, settings and copies were confined to ignored build output under `target/cd2-pension-probe`.

This is an investigation only. No production or permanent test edits, owner-file changes, baseline regeneration, broad regression, certification or Git checkpoint. The correction followed in the certification phase.
