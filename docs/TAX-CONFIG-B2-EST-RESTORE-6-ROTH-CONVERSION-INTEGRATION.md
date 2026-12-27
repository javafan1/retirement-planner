# TAX-CONFIG-B2-EST-RESTORE-6 · Roth conversion integration

**27 December 2026 · Certified for deterministic T03 (ESTIMATOR with NIIT OFF).** Certification covers 6A fixed amounts, 6B standard and custom bracket fill, and the nine permanent admissions below. Only eligible original accounts without exposed retirement succession are in scope. The owner confirmed all three [native Windows checks](TAX-CONFIG-B2-EST-RESTORE-6-NATIVE-WINDOWS-ACCEPTANCE.md) passed. Estimator-wide certification remains open. Tag `aledrix-tax-config-b2-est-restore-6-certified`.

[Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [Restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) · [Project roadmap](Roadmap.md)

## Entry and reuse audit

HEAD on main, origin/main, live remote main and both peeled `aledrix-tax-config-b2-est-restore-5-certified` tags matched `86b7fb108e592b899395c89542ab7bf7ec3125c6`. Both annotated tag objects matched `da3ee4d0890c5c58599f235cf325cf726ad5bc02`. Tracked files were clean. The three saved entry streams matched [EST-RESTORE-5](TAX-CONFIG-B2-EST-RESTORE-5-CONDITIONAL-INCOME-AND-ANNUITIES.md). Pre-existing untracked files were left alone.

| Finding | Decision |
|---|---|
| Reusable | [Federal scheduling evidence](TAX-CONFIG-B2-G1H-2-FEDERAL-COMBINATIONS-AND-SCHEDULING.md), ScheduledRothConversionPolicy, the eligibility and destination services and ProjectedPortfolioRothConverter already define schedules, account order, available amounts and same-owner receipts. BasicStateTaxIncome checks taxable transfers against federal income. BasicEstimatedTaxFundingCover already allocates and independently reprices the covering debit and its lower cent. |
| Needed extension | The [restriction inventory](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) recorded C24 and married requests behind C23. Both editors, controller admission and frozen estimator execution now accept eligible original-source requests for explicit ESTIMATOR with NIIT OFF. The setup check permits repairing a saved election. Live and frozen execution refuse enabled successor sourcing. Legacy V3 keeps the conversion gate. |
| Missing connection | The ordinary bracket worker called TaxFundingCalculator with the estimator engine's state-disabled funding context. That would omit estimated state payments from target pricing. RothConversionBracketFillCalculator now takes a funded taxable-income callback for original-source trials and shares its existing bounded iteration. AnnualStateTaxPolicy.Inputs.afterConversion supplies the executed portfolio, amount and receipts to the same settlement used for final funding. Ordinary pricing still calls TaxFundingCalculator, including its jurisdiction-specific capacity treatment. Controlled Arkansas execution retains its separate route. |
| Reporting and history | Frozen independent V4 and annual schema 21 already preserve the request, accounts, transfers, annual settlement and deterministic replay. Results and the ledger reuse frozen schedule and receipt disclosures. PDF reporting includes the original payer and destination. The estimator editor explains the conversion percentage. No schema, authority, dependency, licensing rule or new solver was needed. |

## 6A · Fixed amounts

The first seven domain checks reproduced the blocked schedule and execution paths. After admission, the 177-check selection passed. Both T03 editor consent cases and the seven domain cases then passed together before bracket work began.

- The July 2026 joint case has six $237,000 pretax accounts. Of $60,000 mandatory, $20,000 was already paid and $40,000 supplies cash. A $1,500,000 one-time request transfers $924,000 for Primary and $458,000 for Spouse. A $118,000 shortfall remains. Removing Primary's destination leaves $458,000 for Spouse on a $500,000 request. Neither a spouse's IRA nor a designated Roth plan substitutes for the missing destination.
- Primary precedes Spouse, with saved order within each owner. The projection leaves original balances intact. Each of the 18 executable products separately pays tax on a conversion. Only Traditional, Rollover, SEP and SIMPLE IRAs and eligible pretax 401(k), 403(b) and governmental 457(b) plans supply conversions. The four qualified Roth products, six cash products and Brokerage keep their existing funding treatment. Joint Brokerage gains remain unknown.
- Both editors cancel without changing accounts or revision. Confirmation adds two zero-opening modeled Roth IRAs in one edit. Results waits for explicit Recalculate. Shortening the schedule yields $25,000 in 2035 and 2036 only. A fully prepaid $10,000 RMD still triggers the cutoff. Following a $1,000 minimum and depletion, Skip resumes at $20,000 while Permanent stays stopped.
- Both deaths allow the survivor's original IRA to convert $30,000 in each of 2029 and 2030. The checks combine survivor Social Security, taxable and excluded conditional receipts, contractual premiums and annuity recovery. With just $1 left after $16,000 spending withdrawals, the fixed and targeted cases both report insufficient tax funds. The existing allocation and RMD shortage tests remain separate.

## 6B · Bracket fill

The same funded estimator prices zero, each executed trial and final execution. For a given premium pass the engine fixes the selected gross benefits, pension recipients, conditional payments, annuity recovery, ordinary debits and opening minima. The worker recalculates taxable Social Security, federal liability and reviewed state inclusions for the actual tax payers. [Medicare settlement](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) uses funded MAGI. A tier change repeats the entire year from opening balances, including spending, conversion capacity and the target calculation.

Two initially failing targets ($13,400 and $18,000) exposed an overshoot. Benefit taxability plus pretax funding could more than double the initial increase. The first correction could go negative and return zero. T03 now retains its priced zero point as the previous observation for the existing interpolation step. The 100-iteration limit, one-cent absolute taxable-income tolerance, capacity limit and failure safeguards remain. Existing callers retain their original initialization.

| Check | Automated evidence |
|---|---|
| Standard and custom | Single 12%, 22%, 24% and custom targets reach $50,400, $105,700, $201,775 and $75,000 within one cent. The higher two standard targets increase Medicare. A cash-funded custom target of $92,899.99, $92,900 or $92,900.01 gives premiums of $2,434.80, $2,434.80 or $3,583.20. |
| Independent execution checks | Replaying each tested single target as fixed at the actual amount matches taxable income, sources, tax draw, state tax, premium and closing assets. Transfers one cent lower and higher straddle the target. The partial opening case repeats this with joint Brokerage under Taxable First and pretax tax funding under Tax Deferred First. |
| Social Security and capacity | $18,000 gross benefits, both thresholds and the cap are checked against independent arithmetic at targets of $5,000, $13,400, $18,000 and $50,400. Funded income already exceeds $900 before conversion. With $26,000 opening assets and $16,000 of draws, capacity limits the fill to $10,000 and the Roth IRA pays taxes. Removing the destination gives zero. All three closed employer products still fund taxes before opening for conversion in 2027. |
| Married and survivor | Either spouse can be the survivor. A 12% target changes from $100,800 to $50,400 after the death year. The unversioned annual 22% case changes from $211,400 to $105,700 and includes a $36,000 pension becoming $18,000, annuity recovery, zero state benefit inclusion and 25% conversion inclusion. |
| Conservation and history | Opening investable assets plus growth and gross income less ordinary expenses, premium and income taxes reconcile to ending assets. The conversion supplies no cash. Fixed, custom and both death directions exercise Save, Save As, plan replacement and Open, frozen replay and both Swaps with changed inclusion. Tests compare retained years, settlement, ledger detail, Results and both PDF actions with injected preview and file paths. Changing fixed conversion inclusion from 100% to zero reduces state tax from $61,285 to $2,550. Cancellation and stale review preserve accepted history. |

## Certified permanent comparison

**3,095 attempts, 3,063 distinct scenarios.** Of 3,051 primary requests, 1,636 calculated and 1,415 were expected refusals, previously 1,627 and 1,424. The 32 aliases and 12 supplements stayed unchanged. Exact-family count including supplements is 1,646. All nine admissions use `INDEPENDENT_ESTIMATOR_NIIT_OFF_V1`, V4 and schema 21. No other financial, policy or capability row changed. No legacy, T01, T02, T04, T05 or T06 row moved.

The five independent C24 IDs and four previously blocked C23 IDs are fixed requests. The targeted strategies have separate numerical and saved-workflow tests. Values below are conversion-year dollars.

| ID | Year | Actual | RMD | Tax draw | State | Medicare |
|---|---:|---:|---:|---:|---:|---:|
| I03-MI-singleConvert | 2026 | 25,000 | 0 | 8,541.08 | 2,803.97 | 2,434.80 |
| I03-MI-singleRmdConvert | 2027 | 25,000 | 17,504.71 | 8,541.08 | 2,803.97 | 2,434.80 |
| I03-MI-singleRmdPensionConvert | 2027 | 25,000 | 18,863.20 | 0 | 3,394.19 | 2,434.80 |
| I03-MI-singleRmdConvertBroker | 2027 | 25,000 | 18,867.92 | 4,948.55 | 1,864.39 | 2,434.80 |
| I03-MI-singleRmdEmployerConvert | 2027 | 25,000 | 30,712.26 | 8,541.08 | 2,803.97 | 2,434.80 |
| I03-MI-coupleBothConvert | 2026 | 550,000 | 0 | 267,627.94 | 36,820.71 | 18,741.60 |
| I03-FL-positive | 2030 | 294,240 | 0 | 49,468 | 0 | 10,639.20 |
| I03-FL-positivePension | 2030 | 294,240 | 0 | 38,347.20 | 0 | 10,639.20 |
| I03-MI-positiveClean | 2030 | 294,240 | 0 | 95,841.61 | 17,808.42 | 17,580 |

The $550,000 conversion splits $451,258.40 and $98,741.60. In the Michigan annuity case $5,760 taxable annuity, $294,240 transfer and $119,021.61 withdrawals give $419,021.61 AGI. Federal tax of $78,033.1864 plus state tax requires the $95,841.61 debit, leaving $0.0036 retained. The Florida pension reduces the required draw even with higher AGI.

Each full line comparison identified exactly these nine IDs. ApprovedAdmissions restores their previous refusals while retaining actual input fingerprints. The older C23 reconstruction then restores the married gate. The first comparison reached the old live hash after passing all reconstructions. The final comparison verifies both the reviewed live hashes and all prior protected hashes, including history and ledger evidence.

| SHA-256 | EST-RESTORE-5 entry and reconstructed | EST-RESTORE-6 live |
|---|---|---|
| Financial | `ddc9c5c7615b66c4e7e8df589f2d5e64d32a2b4464caf7a65d1cf008cf1632ff` | `2a3835986320d3677b506bd94750e3cb41c67af1ec138add6d0c67fde222fb7b` |
| Policy | `18447dbc639ff7287ffb2eff7debe3f05e8c791f95e8e937a255868e54b5a501` | `78ac9d695eab9a047797eb7c855135244ed642cf03aa13af878b657a878887af` |
| Capability | `e3dcbeb81b8f4c15679fd18837b95d7e6f057550abf16cca14096fde161fa489` | `904cccba08799ff5b79e67d68254aeb0f836cc2dfc94ce08c5a793100b309c59` |

## Verification

Certification reuses the implementation runs below and the owner's Windows results. No tests were repeated for this checkpoint.

Windows, Temurin 25.0.4.1, IntelliJ Maven, project-local repository. **821 distinct focused invocations in 38 classes passed, plus TaxCompatibilityTest.** No skips or unresolved failures in these selections. Counts exclude repeated invocations.

- 6A passed 177 and then nine including both T03 editors. The targeted iteration run passed 24 after the zero-point correction. The expanded product and history run passed 45.
- The final domain, history and lifecycle selection passed 91. The related suites passed 572 including the permanent comparison. Of the original 177, 157 are additional to those selections.
- Six strengthened PDF and consent checks passed, including the guide amounts and sample generation. Two new accessible-help checks initially saw only the required-field marker. Installing descriptive help before attaching that marker fixed both themes. Both passed in isolation. Only the editor help changed after the financial comparison.

These selectors reproduce the coverage. The last command alone generates the five [acceptance inputs](TAX-CONFIG-B2-EST-RESTORE-6-NATIVE-WINDOWS-ACCEPTANCE.md) in `target\est-restore-6`.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$fixed = 'EstimatorRothTest,MarriedEstimatorTest,RothConversionDestinationServiceTest,RothConversionViewTest,RothConversionMainWindowTest,RothEligibilityExecutionTest,EmployerRothAvailabilityTest,ScheduledRothConversionPolicyTest,RothSchedulingConfigurationTest,FederalRothAuthoringTest'
$focused = 'EstimatorRothTest,EstimatorRestorationTest,ProjectionPdfExportTest#estimatorConversionHistoryAndResultsPdf'
$related = 'MarriedEstimatorTest,EstimatorAccountsTest,EstimatorConditionalTest,BasicEstimatedTaxFundingCoverTest,BasicStateTaxEstimatorTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,EstimatorDesktopTest,FederalRothDesktopTest,ProjectionPdfExportTest#estimatorAccountHistoryAndResultsPdf+estimatorBenefitHistoryAndResultsPdf+estimatorConditionalHistoryAndResultsPdf+marriedEstimatorHistoryAndResultsPdf+ordinaryFederalSchedulingUsesBothResultsPdfActions,TaxFundingCalculatorTest,RothConversionBracketFillCalculatorTest,BracketFillCapacityEvidenceTest,RothConversionTargetBracketResolverTest,RothSchedulingExecutionTest,RothConversionProjectionTest,MultiOwnerRothConversionProjectionTest,FederalCombinationSchedulingTest,FederalCombinationHistoryTest,ProjectedPortfolioRothConverterTest,MedicareSettlementTest,MedicareSettlementHistoryTest,StateTaxFundingFeedbackTest,ArkansasAccountFundingTest,OklahomaMississippiFundingBoundaryTest,TaxCompatibilityTest'
$samples = 'BasicStateTaxEstimatorPaneTest,FederalRothDesktopTest#estimatorRequiresConsentBeforePublishingBothOwners,ProjectionPdfExportTest#estimatorConversionHistoryAndResultsPdf'
& $maven $repo "-Dtest=$fixed" test
& $maven $repo "-Dtest=$focused" test
& $maven $repo "-Dtest=$related" test
& $maven $repo "-Dtest=$samples" test
```

**Reused evidence.** Git comparison with the entry tag confirms unchanged rules (2026 SHA-256 `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`), build, dependencies, register, eligibility, allocation, RMD, tax formulas, covering worker, Medicare retry, codecs and replay authority. The [G2D federal evidence](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) and EST-RESTORE-1 through -5 support these unchanged components and prior workflows. Their native results do not cover the new T03 workflows.

**Regression decision.** The shared changes extract the same iteration and assemble the same ordered annual inputs. Only T03 supplies the funded zero observation and estimator callback. Focused ordinary, federal, detailed-state, Arkansas and replay checks plus the permanent comparison showed no change outside the nine admissions. No material shared formula or historical change invalidated prior evidence. Defer the 7,000+ bounded suite to consolidated estimator certification. G2D's 35 historical skips and two excluded StateTaxPerformanceAuditTest failures remain uncleared. Coverage samples the applicable dimensions without testing every combination, rate, year or threshold. The existing convergence limits remain in force.

## Remaining restrictions and recommended EST-RESTORE-7

No admitted case was removed. The entry checkpoint refused the following independent combinations or did not establish support for them. Earlier independent history beyond the documented evidence is unknown.

1. **Exposed retirement succession requires separate approval.** The existing federal paths establish prior capability. T03 still lacks the proven ownership and funding chronology. Begin EST-RESTORE-7 with both deaths and Traditional Spouse as Owner versus Spouse as Beneficiary, opening payments, death-year minima, next-January transfer or retained beneficiary status and later minima. Then integrate pretax employer rollover, original and designated Roth succession, consent, mixed portfolios and both funding orders. Price effective successor debits consistently for spending, taxes, Medicare and conversion trials. Verify cutoff attribution, separate opt-in for eligible Owner IRA sources, Beneficiary exclusion, shortages, replay, ledger and PDF. No succession implementation began here.
2. **Standalone inherited assets** still lack an approved payout schedule. Separate inherited-IRA work is required. **T04** needs explicit NIIT attribution and settlement evidence in all trials and history. Independent setup and analyzer restoration have separate roadmap decisions. Existing detailed-state and analyzer routes gain no new admission from this phase.
3. **Investment taxation** remains deferred to the dedicated basis and investment-income initiative. Brokerage gain is unknown. Actual legal access, early penalties, mixed basis and Roth qualification clocks are outside the current model. Ordinary withdrawal access grants no conversion or rollover permission. None of these limitations is resolved by this checkpoint.

## Changed files

Under `src/main/java/com/daviddunn/retirementplanner/` (9)

- `app/export/ProjectionPdfExporter.java`, `app/projection/CompleteProjectionSnapshot.java`
- `domain/projection/AnnualStateTaxPolicy.java`, `domain/projection/ProjectionEngine.java`, `domain/roth/RothConversionBracketFillCalculator.java`, `domain/roth/RothConversionConfiguration.java`
- `ui/controller/ApplicationController.java`, `ui/views/AccountProjectionLedgerView.java`, `ui/views/BasicStateTaxEstimatorPane.java`

Under `src/test/java/com/daviddunn/retirementplanner/` (9)

- `domain/projection/EstimatorRothTest.java`, `domain/projection/MarriedEstimatorTest.java`, `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/ApprovedAdmissions.java`, `ui/controller/CapabilityComparison.java`, `ui/controller/EstimatorRestorationTest.java`, `ui/controller/FederalRothDesktopTest.java`, `ui/controller/TaxCompatibilityTest.java`, `ui/views/BasicStateTaxEstimatorPaneTest.java`

Under `docs/` (6)

- `TAX-CONFIG-B2-EST-RESTORE-6-ROTH-CONVERSION-INTEGRATION.md`, `TAX-CONFIG-B2-EST-RESTORE-6-NATIVE-WINDOWS-ACCEPTANCE.md`
- `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md`, `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv` (54 StateApplicability cells only).
