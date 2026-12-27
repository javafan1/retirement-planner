# TAX-CONFIG-B2-EST-RESTORE-5 · Conditional income and annuities

**27 December 2026 · Certified for the bounded deterministic T03 scope.** Independent T03 (ESTIMATOR with NIIT OFF) now calculates the 12 previously refused scenarios below. No new financial policy, tax formula, worker, authority or schema was necessary. The owner confirmed all three [native Windows checks](TAX-CONFIG-B2-EST-RESTORE-5-NATIVE-WINDOWS-ACCEPTANCE.md) passed. Estimator-wide certification remains open. Tag `aledrix-tax-config-b2-est-restore-5-certified`.

[Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#independent-state-routing-and-estimator-coverage-b2-d-and-est-restore-1) · [Approved roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) · [Project roadmap](Roadmap.md)

## Certification decision

This checkpoint certifies conditional and survivor payments, taxable lump sums, qualifying life insurance principal, V1/V2 single-life annuity payments and investment recovery, and contractual premiums. It includes all 12 permanent admission transitions listed below. The owner verified partial-year recovery, both death directions and the inclusion change with Close/Open, both Swaps and both Results PDF actions. Under the incremental testing policy, certification reuses the 26 December automated evidence below without rerunning tests.

## Checkpoint and reuse audit

Entry on main, origin/main, live remote main and both peeled `aledrix-tax-config-b2-est-restore-4-certified` tags matched `8542ff9a526918754fe22d942a058aa362fa75a5`. Both annotated objects were `6b01d4153870b8a123c1fb162a88dd97f4bfd362`. The tracked tree was clean. Existing untracked files were left alone. The three entry streams matched the [EST-RESTORE-4 checkpoint](TAX-CONFIG-B2-EST-RESTORE-4-SOCIAL-SECURITY-INTEGRATION.md). The [restriction inventory](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) identifies three independent C25 requests and the C23 married population.

| Finding | Production path and action |
|---|---|
| Already implemented | ConditionalBenefitEvaluator selects dated receipts once per year from household and death inputs. ProjectionEngine adds gross cash once. ContractualPremiums.annual charges each configured premium as an expense. AnnualStateTaxPolicy.Estimated supplies the same attributed payments, pensions, selected benefits, RMDs and spending draws to TaxIncomeAttribution. |
| Already implemented | BasicEstimatedTaxFundingCover retains the federal conditional total and appends actual tax debits for each trial. FederalTaxCalculator recomputes taxable Social Security. BasicStateTaxIncome checks unique IDs, tax years, taxable partitions and AGI. BasicStateTaxEstimator applies the reviewed pension percentage to taxable annuity plus pensions, and includes ordinary taxable conditional income in full. |
| Extended | Results readiness and frozen execution previously rejected all conditional definitions. IndependentPlanTaxPolicy now exposes one T03 predicate. The annuity qualification check accepts explicit OFF for T03 without consulting legacy mode. The funding validator distinguishes explicit OFF from legacy annuity inference, rejects conflicting mode or NIIT evidence and retains the pre-funding safeguards. |
| Extended | Conditional editors no longer apply detailed-state warnings or the Arkansas life-only form to T03. Renaming preserves existing V1 terms. A verified contract-only edit can supply V2. Detailed-state and legacy warnings remain on their own routes. |
| Evidence gap closed | Current V4 and schema 21 already store complete frozen definitions, expense inputs, selected receipts, basis, settlement and tax evidence. CompleteProjectionSnapshot re-executes frozen T03 and compares retained results. No separate conditional replay or premium ledger was added. |

**Funding invariant.** For a given annual premium, gross benefits, taxable conditional cash, annuity split and ordinary expenses are fixed. Ordered incremental withdrawals leave cumulative pretax funding unchanged or increase it. Existing nonnegative inclusions, benefit thresholds and rounding preserve the prior lower-bound argument. The cover worker reallocates and reprices the covering and lower cents. Medicare then checks the funded federal result and retries settlement from the opening portfolio with the same selected receipts. Only final premiums and genuinely unspent cash enter the accepted settlement. The capacity, allocation, convergence and duplicate guards remain in force.

## Financial evidence

| Scenario | Measured or asserted outcome |
|---|---|
| Single and married taxable payments | Fixed and age triggers pay $6,000 annually. A taxable $10,000 lump pays once. Spouse-only receipts stay with the spouse. A deceased recipient stops receiving cash. In either direction of death the living recipient can receive $6,000 each year and a single $10,000 event payment. Replacing an equal pretax spending draw leaves funded taxable benefits and tax funding unchanged. |
| Qualified principal | Both deaths tested with the same gross $34,000 including Social Security. Replacing the taxable lump with $10,000 qualified principal reduces taxable benefits and tax draws. Only $6,000 recurring income remains in other income. In both permanent life examples death-year state tax is $995.80 versus $1,447.96 for the corresponding taxable payment. |
| V2 partial year | July 2026 opening ignores the January lump. Six payments yield $7,200 annuity cash, $4,320 recovery and $2,880 taxable. Another $3,000 recurring makes $10,200 cash and $5,880 AGI. At 50% annuity inclusion state tax is $188.70, at zero $127.50. Recovery continues with $5,680 then zero. Missing, Basic and Advanced legacy fields agree. A stale basis date refuses. |
| V1 and premiums | In either death direction a July 15 premium start costs $600 for six inclusive months. The insured's death stops premiums that January. A surviving insured continues at $1,200. A surviving annuitant recovers $8,640 then $1,360 then zero. A deceased annuitant leaves $1,360 unrecovered with no further payments or deduction. Ordinary pension income of $36,000 becomes $18,000 survivor income to the other person. |
| Combined cash | The two saved survivor examples include both lumps and the monthly survivor stream. In 2029, $58,400 cash funds $44,000 ordinary spending, Medicare and taxes with zero portfolio withdrawal. Unspent cash carries into 2030. Taxable Social Security is $3,020. Changing pension/annuity inclusion from 100% to zero reduces state tax from $1,298.38 to $744.18 while taxable annuity stays $13,040. Opening assets plus growth and income less expenses, Medicare and taxes reconcile to closing assets. |
| Minimum and shortages | With $18,000 selected benefits, $10,000 pretax and $6,000 taxable annuity, $777.78 covers and $777.77 fails. Taxable benefits are $388.89 and $388.885 even with zero state benefit inclusion. Duplicate receipts refuse. The $94,000 spending example crosses a Medicare tier, reaches $15,300 taxable benefits and displaces $6,000 of IRA draws. Exact capacity works, one cent less refuses tax funding and zero capacity fails spending allocation. |
| Accounts | All 18 executable products individually fund spending and taxes with annuity, monthly income, a premium and Social Security. Mixed primary and spouse pretax holdings with joint Brokerage exercise both strategies, $20,000 opening and $40,000 in-period RMDs, then ordinary minima. Brokerage tax draws remain unclassified for gains. Qualified original Roth and cash principal retain existing treatment. Real balances stay intact. |
| Lifecycle | Single V2 and both V1 survivor directions exercise Results Recalculate, baseline, Save, Save As, plan replacement, Open, deterministic replay and both Swaps. Yearly Details and Results View PDF and Save PDF use restored data. The tests compare extracted PDF text, amounts and receipts. Stale reviews and cancellation retain accepted results. Automated plan replacement and injected PDF destination/preview hooks were supplemented by owner confirmation of the native workflows. |

## Permanent comparison

TaxCompatibilityTest passed **3,095 attempts across 3,063 distinct scenarios**. The 3,051 primary rows moved from 1,615 calculated and 1,436 expected refusals to **1,627 calculated and 1,424 expected refusals**. The 32 aliases and 12 supplements did not change. Exact-family count including supplements is 1,637. All new rows retained input fingerprints, V4, schema 21 and `INDEPENDENT_ESTIMATOR_NIIT_OFF_V1`.

- Three independent C25 IDs use `I03-MI-` with `singleCondAge`, `singleCondDate` and `singleCondLump`.
- Seven married IDs use `I03-MI-couple` with `CondToSpouse`, `PrimaryDiesNoExposureCondLife`, `PrimaryDiesNoExposureCondDeath`, `PrimaryDiesNoExposureCondDate`, `PrimaryDiesNoExposureCondDeathLump`, `SpouseDiesNoExposureCondDeath` and `SpouseDiesNoExposureCondLife`.
- The remaining two married annuity IDs are `I03-FL-positiveBelow` with Brokerage and `I03-MI-positiveCleanBelow` without positive Brokerage. Both have disabled conversions. Florida records $14,400 cash, $5,760 AGI and zero state tax. Michigan includes actual pretax funding for $16,949.97 AGI and $720.37 state tax.

All three line comparisons identified exactly these 12 IDs. Reversal restores their conditional refusals before the older C23 reconstruction restores the original single-household gate for the nine married requests. Every earlier protected comparison passed. The register, government rules (`ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`), dependencies and build are unchanged. No legacy, T01, T02, T04, T05 or T06 row moved.

| SHA-256 | EST-RESTORE-4 entry and reconstructed | EST-RESTORE-5 live |
|---|---|---|
| Financial | `534008ec0d82aca2e6aa7e287486f386b591f456f52a1f4917e93231d0972633` | `ddc9c5c7615b66c4e7e8df589f2d5e64d32a2b4464caf7a65d1cf008cf1632ff` |
| Policy | `ed32feef83190ccc410fa7d8ec8f70853256870161f8ca872f9c66854937a2b6` | `18447dbc639ff7287ffb2eff7debe3f05e8c791f95e8e937a255868e54b5a501` |
| Capability | `43de236b8c71d7588f6f84a9a7e19c45f8e9b384a847a5bd4624c431b9a27129` | `e3dcbeb81b8f4c15679fd18837b95d7e6f057550abf16cca14096fde161fa489` |

## Verification

Windows, Temurin 25.0.4.1, IntelliJ Maven and the project-local cache. **501 distinct focused invocations in 23 classes passed**, plus the permanent comparison. No skips or unresolved failures in these runs.

1. Three new taxable tests reproduced the old refusal. After opening T03, EstimatorConditionalTest and MarriedEstimatorTest passed 15 checks. The previous spouse refusal now checks actual payment and the legacy single-plan refusal. Filing and conversion restrictions remain.
2. The two principal checks passed. Three V2 cases exposed the mode and inferred NIIT blocks. After the fixes, the three basis and six annuity dialog checks passed. Four premium, two editor and two married PDF cases then passed.
3. The first permanent run passed all historical reconstructions and reached the previous live hash assertion. Compared the streams with saved entry files and reviewed the changed financial rows before recording new live hashes. No historical hash was dropped.
4. The focused selection passed 500 checks, including both classes named ContractualPremiumHistoryTest. After extracting the single example and strengthening the PDF checks, the final selection passed seven invocations including the permanent comparison. Five focused invocations overlap, one single-plan PDF workflow is additional. Early runs are included once only.

The following selectors reproduce coverage on the final tree. The PDF method `estimatorConditionalHistoryAndResultsPdf` alone produces all three synthetic acceptance inputs.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'EstimatorConditionalTest,MarriedEstimatorTest,EstimatorAccountsTest,BasicEstimatedTaxFundingCoverTest,BasicStateTaxEstimatorTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,NonqualifiedAnnuityEvaluatorTest,NonqualifiedAnnuityFinancialTest,NonqualifiedAnnuityHistoryTest,ConditionalBenefitEvaluatorTest,ConditionalBenefitFinancialIntegrationTest,ContractualPremiumFinancialTest,ContractualPremiumHistoryTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,EstimatorRestorationTest,EstimatorDesktopTest,ConditionalBenefitDialogTest,NonqualifiedAnnuityDialogTest,ConditionalBenefitsWorkflowTest,ProjectionPdfExportTest#estimatorConditionalHistoryAndResultsPdf+estimatorBenefitHistoryAndResultsPdf+estimatorAccountHistoryAndResultsPdf+marriedEstimatorHistoryAndResultsPdf'
& $maven $repo "-Dtest=$focused" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

**Reused evidence and limits.** The [federal gate](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) and EST-RESTORE-1 through -4 retain evidence for unchanged benefit math, allocation, ownership, RMD workers, government tables, previous native workflows and other tax routes. This increment changes admission and UI interpretation with the same annual settlement, receipt classification, Medicare, history and reporting workers. The 7,000+ bounded suite remains deferred to consolidated estimator certification. G2D's 35 historical skips and two excluded StateTaxPerformanceAuditTest failures remain uncleared. No exhaustive cross-product of every residence, product, household and trigger was attempted.

## Remaining restrictions and next decision

No previously admitted scenario was removed. Prior independent T03 success for the following blocked combinations was not established by the inventory or checkpoint. Earlier history outside that evidence is unknown.

1. **Recommend one separately authorized Roth increment with a fixed-conversion checkpoint.** First prove RMD priority, same-owner execution, destination capacity, exhaustion, shortfalls and actual taxable transfers with both strategies and frozen replay. Bracket fill currently calls TaxFundingCalculator while T03 settles through AnnualStateTaxPolicy.Estimated. Combine only if pre-conversion, every trial and final execution can use the same estimator settlement, selected benefits, conditional splits, conversion inclusion, actual payers and Medicare retry. Verify adjacent targets and minimum cents. If this requires a new policy or solver, split the work and seek approval.
2. Exposed retirement succession remains a separate restoration. Traditional Owner and Beneficiary need distinct later minima and successor debit evidence in both death directions. Employer rollover and Roth succession require their own chronology. Standalone inherited payouts lack an approved schedule. These restrictions leave survivors' own ordinary accounts available.
3. T04 requires separate NIIT attribution, trial pricing and retained evidence. Detailed state rules, independent setup and analyzer execution need separate certification. No analyzer capability was added. Integrated and stochastic paths cannot infer support from deterministic T03.
4. Comprehensive insurance, settlement interest, external payees and unmodeled investment income remain outside the existing contracts. Brokerage gains are unknown. Ordinary access assumes owner availability and does not establish legal withdrawal rights or model early penalties. These are model limits, with no restoration date assigned here.

## Changed files

Under `src/main/java/com/daviddunn/retirementplanner/` (9 files)

- `app/projection/TaxPolicyResolution.java`, `domain/benefit/NonqualifiedAnnuityAdmission.java`, `domain/projection/ProjectionEngine.java`, `domain/tax/BasicEstimatedTaxFundingCover.java`, `domain/tax/IndependentPlanTaxPolicy.java`
- `ui/controller/ApplicationController.java`, `ui/dialogs/ConditionalBenefitDialog.java`, `ui/dialogs/NonqualifiedAnnuityDialog.java`, `ui/views/ConditionalBenefitsPane.java`

Under `src/test/java/com/daviddunn/retirementplanner/` (10 files)

- `domain/projection/EstimatorConditionalTest.java`, `domain/projection/MarriedEstimatorTest.java`, `domain/tax/BasicEstimatedTaxFundingCoverTest.java`, `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/ApprovedAdmissions.java`, `ui/controller/CapabilityComparison.java`, `ui/controller/EstimatorRestorationTest.java`, `ui/controller/TaxCompatibilityTest.java`, `ui/dialogs/ConditionalBenefitDialogTest.java`, `ui/dialogs/NonqualifiedAnnuityDialogTest.java`

Under `docs/` (6 files)

- `TAX-CONFIG-B2-EST-RESTORE-5-CONDITIONAL-INCOME-AND-ANNUITIES.md`, `TAX-CONFIG-B2-EST-RESTORE-5-NATIVE-WINDOWS-ACCEPTANCE.md`, `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md`, `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv` (23 StateApplicability cells only).
