# TAX-CONFIG-B2-G1H-3 · Federal income, funding and reporting

**21 December 2026 · G1H-3 certified**

[Native Windows acceptance](TAX-CONFIG-B2-G1H-3-NATIVE-WINDOWS-ACCEPTANCE.md) · [Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Roadmap](Roadmap.md)

Explicit OFF/OFF now accepts documented contract-only annuities without a legacy mode and supported conditional benefits when a younger survivor needs ordinary access. Applied schedules, actual conversion sources and successor disclosures follow the selected projection. The remaining financial questions are X05 and X06. **The ordinary Medicare calculation can retain a lower tier than a lookup using final funded income.** No premium, tax, rule data, supported filing status or protected expectation was changed. G1I has not started.

## Starting evidence and reuse

Local HEAD, main, origin/main, remote main and both peeled `aledrix-tax-config-b2-g1h-2-certified` tags matched `921b21fe991782268e2898259fc34652ad562be5`. Both annotated tag objects were `712a68ee24d6982e164362f309e6dd0bf40d8fcf`. The index and tracked worktree were initially clean. All 22 unrelated untracked owner files remained outside this work. The five initial retained hashes matched [G1H-2](TAX-CONFIG-B2-G1H-2-FEDERAL-COMBINATIONS-AND-SCHEDULING.md#closure-verification).

The [G1G audit](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-AUDIT.md), [approved sequence](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [G1H-1](TAX-CONFIG-B2-G1H-1-FEDERAL-AUTHORING-AND-ELIGIBILITY-INTEGRATION.md) and G1H-2 supply the historical boundaries. The controls reuse B2-E FullSched, the Phase 22B pension and benefit tests, Phase 23B–E principal, premium, annuity and qualification controls, G1C younger-owner evidence, the existing compatibility fixtures and G1H-2's financial comparison helper. No competing financial service was needed.

| Finding | Production path and action |
|---|---|
| Already reusable | The controller freezes a detached independent request. V4 runs IndependentTaxProjection.executeFrozen and ProjectionEngine.projectFederalOnly. HouseholdPensionIncomeCalculator, the projection Social Security provider, ConditionalBenefitEvaluator and ContractualPremiums already select cash and tax receipts. ProjectedPortfolio, mandatory allocation, both strategies, bracket trials, annual settlement, TaxFundingCalculator and MedicarePremiumCalculator remain the only calculation paths. |
| Extension needed | NonqualifiedAnnuityDialog resolves the explicit pair first. State OFF avoids a residence-only warning. A new or changed OFF/OFF quote uses V2 contract facts. A name-only edit preserves existing proof. Date controls initialize before edit listeners clear confirmation. Duplicates and changed facts require confirmation. ON still requires explicit V1 evidence. NonqualifiedAnnuityAdmission removes the absent-mode veto only for actual federal OFF/OFF pricing. Opening, dates, investment, age, recipient, exclusion limits and exhaustion remain checked. |
| Extension needed | FederalRetirementIntegration had an extra independent veto when owner-accessible funding was necessary. The legacy federal worker with its existing access flag executed qualified principal, death lump, recurring and scheduled controls. T01 already binds that flag at execution and replay. The same source predicate now admits this intersection under OFF/OFF. No product, survivor conversion age, recipient, opening evidence, beneficiary or NIIT rule changed. |
| Missing presentation | The V4 provenance identifies the executed federal decision without legacy suffixes. CompleteProjectionSnapshot reads the validated worker, frozen election and enabled schedule. Owner-Accessible V1 is derived from the same frozen predicate as execution. The recorded-suffix accessor remains literal. An absent taxable transfer is described as such. No legacy marker is synthesized. RothConversionReporting formats actual account and destination references, original and effective owners and amounts. A scheduled option alone contributes zero to executed totals. |
| Missing data or combined authority | X05 lacks three IRMAA tables. I11 lacks an established combined annuity and exposed retirement succession path. Neither was inferred. The historical source restrictions and future gates below remain applicable. |

Results Summary totals distinguish original and successor conversions. Yearly Details uses the frozen federal policy and the annual drill-down shows actual transfers. The Account Projection Ledger retains its occurrence-indexed rows, individual transfer detail and technical policy. Results View PDF and Save PDF capture the selected inputs and replayed projection. Reporting uses annual evidence without running a second financial model. No new retained receipt, plan property, annual schema, authority or migration was introduced.

## Matrix changes

The 108 IDs remain ordered, including four separate analyzer dependencies. The 104 non-analyzer rows move from **85 to 90 restored and verified**. One restricted, seven partial, three unsupported and three new-function rows remain. Counts overlap by scenario. The 25 assigned rows now have 22 verified controls, two partial and one unsupported. L02 also records the editor improvement and stays partial for wider setup work. T02 classifications and findings are unchanged.

| IDs | G1H-2 → G1H-3 | Boundary |
|---|---|---|
| I07, I09 | Previously supported but currently restricted → Restored and verified | Historical conditional combinations and contract-only execution described above |
| I10, F05 | Implemented but insufficiently verified → Restored and verified | Both insured people and funding orders |
| L08 | Partially implemented → Restored and verified | Automated controls and native Windows acceptance passed on all four reporting surfaces |
| X06 | Implemented but insufficiently verified → Partially implemented | Demonstrated tier crossing, owner decision outstanding |
| I01–I06, I08, F01–F04, F06–F07, X01–X04 | Restored and verified → unchanged | Annual coverage and application of the priced premium remain verified separately from X06 |
| I11, X05 | Genuinely unsupported and partially implemented respectively → unchanged | No new combined authority or filing status |

## Financial controls

FederalIncomeFundingTest compares the historical Basic federal worker on the same account occurrences with explicit OFF/OFF under absent, Basic and Advanced raw fields. It compares financial facts separately from the legacy mode receipt, checks independent frozen replay and equality of retained annual graphs, and verifies unchanged input documents. Negative and rule-coverage tests are separate. Dollar amounts below are synthetic model results.

| Cases | Observations |
|---|---|
| Both deaths × Owner and Beneficiary | FullSched starts with $105,048. At death in 2035 the survivor receives $36,000 own pension, $18,000 survivor pension, $18,360 Social Security and $6,000 recurring income. Of $78,360 gross, the Social Security taxable portion is $15,606. RMD is $20,325.20, conversion $25,000, federal tax $10,151.744, Medicare $2,434.80. The joint return becomes single in 2036. Next minima are $40,281.64 and $54,645.58. Ending 2037 investable assets are $1,439,634.14 and $1,432,823.20 respectively. |
| Principal, taxable lump and insured premiums | The fixture replaces the recurring payment with a single $10,000 receipt. Gross is $82,360 either way. Excluded principal versus taxable lump gives AGI $114,931.20 versus $124,931.20 and ending retained cash $121,846.16 versus $120,646.16. Annual expenses are $31,200, $30,300 and $30,000. Both policies start in July, only the living insured continues through March. Neither payment repeats. |
| Single, partial first year | A July opening on $500,000 gives ±$10,000 growth at ±4%. Ordinary, healthcare and contractual expenses total $16,200 then $31,500. An August pension and age-triggered income stop in March. With 10% escalation the two annual income amounts are $8,000 and $4,950. Medicare remains annual. |
| Annuities | V1 and V2 each pay $14,400 gross annually. Taxable amounts are $5,760, $13,040 and $14,400 as $10,000 remaining investment runs out. Final assets are $1,528,591.20. A spouse's July start yields $7,200 gross and $2,880 taxable, then zero from death. Adding exposed retirement succession is refused. |
| Income and account funding | With $6,000 age-triggered income, Brokerage first yields $6,000 AGI and zero tax funding. Deferred first yields $34,380.45 AGI including $1,945.65 of tax funding. A $20,000 cash balance against a $24,000 first allocation produces a $4,000 shortage in all three forms. This is the first unmet request, not an estimate of all annual unmet need. |
| Retained surplus | $31,425.20 carried forward earns $1,257.01 once. After later expenses, Medicare and tax, $14,107.41 remains. The persisted cash account reaches $540,800 without a discretionary debit. AGI remains $36,000. No retired interest recognition, gain, basis or second growth credit was added. |
| Successor liquidity | In the young primary-death case, the spouse receives $10,000 excluded in 2027. The original primary IRA pays $30,000 spending and $1,613.64 tax funding in 2028. Younger ordinary access confers no elective conversion permission. Death-year access, incorrect destinations, missing elections, age-triggered succession, NIIT classification and genuine shortages remain protected. |
| Account and conversion coverage | Reused G1H-2 mixed holdings, RMD-first sequencing and both orders. Traditional, Rollover, SEP and SIMPLE IRAs, pretax 401(k), 403(b), governmental 457(b), Roth IRA and three designated counterparts, Brokerage, checking, savings, CD, money market, Treasury bills and taxable other cover 18 executable types. Primary, spouse and valid joint occurrences are included. The $72,000 minimum and $5,000 conversion mix, all six cash substitutions, Brokerage, 12/22/24 and custom bracket fills with taxable feedback remain controls. |
| Reporting and lifecycle | Contract, Premium, Access and Sources cover the three raw forms with the opposite preference. Production Save, Save As, close via new plan, open, recalculation, baseline retention, both History Swaps and role checks use the existing controller. Both PDF actions run against reopened and swapped results using the existing test destination and preview seams. Sources changes a 2035–2060 schedule with $175,000 original plus $200,000 successor to 2035–2037 with $75,000 original only. The 2042 $25,000 receipt follows the spouse's original Rollover IRA to the primary Roth and disappears in the edited role. Effective ownership remains PRIMARY. |

## Owner decisions before G1I

### X06 · Medicare settlement

[D01 and B18](../TAX-CONFIG-B2-E-FEDERAL-CAPABILITY-RESTORATION-AND-MODE-DECOUPLING.md) recorded estimator Medicare MAGI $33,217.91 and final funded AGI $36,125.14. Both are below the first single threshold. The timing difference is explained. That observation alone shows no tier error.

The installed model uses the current year's federal AGI at the point Medicare is priced. MedicarePremiumCalculator does not use a prior-year lookback or a separate MAGI adjustment in this calculation. ProjectionEngine.calculateProjectionYear first settles without a premium, then retries from the same opening balances with the priced annual premium. Ordinary retries retain that premium and its MAGI even if the additional account draw and federal tax gross-up raise final AGI. A separate existing condition reprices selected survivor periods with an opening payment, a successor ordinary withdrawal or a modeled death-year minimum. Repricing recurs when the premium changes. It does not imply universal convergence to the final AGI tier.

The new 2026 single T01 control starts with $500,000 in a Traditional IRA and $93,000 spending. The same result occurs under legacy Basic and all three explicit raw forms.

| Bundled single schedule | Current accepted calculation | Diagnostic lookup using funded AGI |
|---|---:|---:|
| Income compared with $109,000 inclusive upper bound | $107,910.26 | $111,031.79 |
| Monthly Part B / D | $202.90 / $0 | $284.10 / $14.50 |
| Annual amount for one person | $2,434.80 | $3,583.20 |

The **$1,148.40** difference is a second lookup on the accepted AGI. It is not a recalculated projection. It demonstrates a real tier inconsistency **if final funded same-year income is the objective**. The accepted premium is funded exactly once. A second deduction or a change confined to the displayed MAGI would misstate the result.

**Recommendation for owner review.** Adopt final funded same-year tier consistency, or explicitly retain and disclose pre-premium pricing. If approved, reuse the existing annual retry with the same opening portfolio, bracket fill, tax funding and authoritative receipts on each pass. Bound attempts, detect cycles, and define failure and shortfall behavior. Compare both directions around each tier, living counts and filing changes, including survivor, state and NIIT interactions. Evaluate changed historical results and require a distinct contract if the serialized meaning changes. No such correction or historical expectation change is included here.

### X05 · Eight inherited execution errors

The permanent Michigan cases reach a federal calculation but cannot price Medicare. The bundled government rules have federal income-tax entries for five statuses and six IRMAA brackets each for SINGLE and MARRIED_FILING_JOINTLY only. IrmaaRules.getBracket filters by exact status. MedicarePremiumCalculator performs the lookup before multiplying by the covered count. A missing status has no matching tier at any MAGI. The new controls also test a zero-dollar lookup.

| Missing IRMAA status | Register ID suffix after route and MI | Routes reaching the lookup | Count |
|---|---|---|---:|
| Married filing separately | couplefileMARRIED_FILING_SEPARATELY | L01, L03 | 2 |
| Head of household | fileHEAD_OF_HOUSEHOLD | L01, L02, L03 | 3 |
| Qualifying surviving spouse | fileQUALIFYING_SURVIVING_SPOUSE | L01, L02, L03 | 3 |

These are unsupported pricing inputs that surface as execution errors. They are neither eight wrong tax amounts nor eight new independent admission requests. Other paths with earlier protected refusals do not belong in the eight. No evidence of previously complete IRMAA coverage was found for these three statuses.

**Recommendation for owner review.** Approve an explicit preflight refusal for missing coverage across the affected routes and its exact protected transitions, or fund separate reviewed rules and qualification inputs before supporting these statuses. Determine zero-covered-year treatment explicitly. Preserve single and joint coverage and the existing joint-through-death convention. No implied mapping, bypass, new admission or reclassification of the eight errors was implemented.

## Limits and dependencies

* **T01.** Evidence is bounded to existing financial combinations. The conditional succession predicate requires an exposed original Traditional IRA with the existing Traditional IRA, Roth IRA, checking and Brokerage inventory, supported chronology and election, and a disabled or V1 schedule. Generic age-triggered succession and broader products with conditional receipts have no equivalent established legacy route in this audit. Ordinary age triggers remain supported. I11 stays outside restoration until combined annuity, recipient and succession evidence is authorized. No earlier combined support was established. These combinations are excluded from the verified claims.
* **Access.** Ordinary spending, healthcare, Medicare and tax funding assume access by the authorized modeled owner independent of age or employment. Actual plan-access restrictions and early-distribution penalties are outside the model. No assurance of legal access or penalty-free distribution follows. Roth conversion eligibility, same-owner destinations, beneficiary nonconversion, required distributions and direct-rollover authority remain separate.
* **Independent configurations.** T02 OFF/ON keeps strict and bounded source qualification, including genuine V1 proof and existing unclassified-income refusals. G2 retains the 13 proposed transitions and four coverage conflicts. T03/T04 estimator and T05/T06 individual-state processing retain existing pricing, admissions and gaps, including separate review of 38 state proposals. Historical coverage differs by configuration as recorded in G1G. This phase grants no new T02–T06 capability.
* **Deferred.** Opening Inherited Traditional and Inherited Roth metadata and genuine refusals remain. No historical standalone payout authority was established. INHERITED-IRA owns that policy. Retired retained interest stays retired. BASIS and INVEST-INCOME must establish gains and recognized earnings before expanded NIIT. Existing analysis associations and history regressions remain controls. Analyzer restoration and full bounded regression are outside this phase. The two inherited StateTaxPerformanceAuditTest fingerprint failures recorded by G1H-2 remain outside the selection. These limits prevent broader certification.

## Closure verification

Used Temurin 25 and IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven offline with the project-local repository. No full bounded run or G1I activity. The changes affect T01 source eligibility and reporting. Shared financial formulas, annual evidence and replay semantics are unchanged. The focused selector includes all 80 G1H-2 selectors with four additional Results PDF cases and 35 additional selectors. The populations below overlap.

| Run | Result |
|---|---|
| Focused closure, once | **1,877 passed**, no errors, failures or skips, 2m56s. All 115 selected classes ran. Includes 28 FederalIncomeFundingTest, four FederalIncomeHistoryTest, 43 selected ProjectionPdfExportTest, six NonqualifiedAnnuityDialogTest, 25 FederalRothAuthoringTest, 12 FederalRothDesktopTest, 37 FederalCombinationSchedulingTest and five FederalCombinationHistoryTest. All four native fixtures were saved and reopened. |
| Permanent register, once | **Passed**, 42s. Of 3,095 attempts, 1,616 calculated, 1,471 expected refusals and eight inherited execution errors. Among 3,063 distinct fingerprints, 1,588 calculated, 1,467 expected refusals including 40 shortages, and the same eight errors. ApprovedAdmissions and all three protected streams unchanged. |
| Supplemental, once | **468 ordered groups, 1,872 calculated observations.** Reused the G1H-2 Probe, classpath, IDs, targets and policies, changing only the output directory and classpath prefix. All legacy observations matched exactly. Across the complete stream, every byte outside the disclosure array matched, including inputs, evidence, ledger digests, owner-access stamps, summary and replay. Tax disclosure remained identical. No reference stream was regenerated. |
| L08 disclosure comparison | 1,320 T01 observations changed at least one label. Overlapping counts are 1,026 no-transfer labels, 345 access and election descriptions including 15 explicit Owner-Accessible V1 cases, 42 schedule banners and 57 whitespace-only inheritance changes. The comparison initially flagged a removed leading space before the 457(b) disclosure. Inspection confirmed identical wording. The local comparison counted this case separately against the same two saved streams. |

Development checks preceded closure. The initial domain tests missed $6,000 taxable conditional income, used a recurring-only expense setting for a one-time need and initially expected unrounded retained growth. The existing worker rounds that allocation to cents. Correcting the new fixtures and assertions resolved those failures. The name-only annuity test then exposed JavaFX's first-show date formatting clearing consent. Initializing editor text before listeners fixed it. All three raw forms and the legacy editor test passed before closure. The first scratch Probe compilation overlapped Maven recompilation of test classes. Compilation after Maven succeeded. No protected tests, expectations or financial algorithms were changed to clear a failure.

### Reproduction and evidence

The logs, exact selector, fixture files, copied Probe, label comparison helper and output are under `target/b2g1h3`. The closure commands were equivalent to the following from the repository root. Omit the fixture flag when the generated files already exist.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$dir = 'target/b2g1h3'
$tests = (Get-Content -Raw "$dir/focused.selector").Trim()
& $maven -o $repo "-Dtest=$tests" '-Daledrix.g1h3.fixtures=true' test
& $maven -o $repo '-Dtest=TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory' test
$cp = (Get-Content -Raw "$dir/cp").Trim()
javac -cp $cp -d $dir "$dir/Compare.java" "$dir/Probe.java"
java -cp $cp com.daviddunn.retirementplanner.ui.controller.Probe cases
java -cp $cp Compare
```

To reconstruct the selector, use the [G1H-2 list](TAX-CONFIG-B2-G1H-2-FEDERAL-COMBINATIONS-AND-SCHEDULING.md#closure-verification), add `federalIncomeReportsFollowSavedRoles` to ProjectionPdfExportTest and append these selectors.

```text
FederalIncomeFundingTest,FederalIncomeHistoryTest,CalculationModeFinancialTest,CalculationModeUiTest,NonqualifiedAnnuityDialogTest,NonqualifiedAnnuityEvaluatorTest,NonqualifiedAnnuityFinancialTest,NonqualifiedAnnuityHistoryTest,NonqualifiedAnnuityPersistenceTest,ContractualPremiumDomainTest,ContractualPremiumFinancialTest,com.daviddunn.retirementplanner.domain.projection.ContractualPremiumHistoryTest,ContractualPremiumDialogTest,ConditionalBenefitEvaluatorTest,ConditionalBenefitFinancialIntegrationTest,ConditionalBenefitReportingTest,ConditionalBenefitPersistenceTest,ConditionalBenefitsWorkflowTest,LifeInsuranceFinancialTest,PensionCashTaxConsistencyTest,MedicareCashFlowProjectionTest,MedicareDeathCoverageProjectionTest,MedicarePremiumCalculatorTest,IrmaaRulesTest,IrmaaRuleProjectionServiceTest,FederalTaxCalculatorTest,FederalTaxRuleProjectionServiceTest,FederalIncomeTaxCalculatorTest,SocialSecurityTaxCalculatorTest,SurplusGuaranteedIncomeProjectionTest,HouseholdCashSettlementProjectionTest,SuccessorRmdRetainedIncomeTest,WithdrawalStrategyFactoryTest,TaxableFirstWithdrawalStrategyTest,ProjectionEngineTest
```

| File under target | SHA-256 |
|---|---|
| b2g1h3/focused.selector | `431A9F0B9E903E55B0AD8299DB79DF8D6E157D50CF091A55BFA067C05C51A951` |
| b2g1h3/cases.ids, unchanged | `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393` |
| b2g1h2/cases.jsonl, reference | `9B6D7B18D9CAC65C94C9B5DFA359196BDC9CDBE6322C60F770A9E6F54EE20671` |
| b2g1h3/cases.jsonl, updated labels | `F4A33648434FEBF510043214E54A2A83658FDB4341EA5704C6AE2435A7FBB988` |
| tax-compatibility.jsonl | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| tax-policy.jsonl | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| tax-capability.jsonl | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

## Changed files

- `docs/Roadmap.md`
- `docs/TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`
- `docs/TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md`
- `docs/TAX-CONFIG-B2-G1H-3-NATIVE-WINDOWS-ACCEPTANCE.md`
- `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java`
- `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfReport.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/ConditionalBenefitDisclosures.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/RothConversionReporting.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/benefit/NonqualifiedAnnuityAdmission.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/IndependentPlanTaxPolicy.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/benefits/ConditionalBenefitPresentation.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/dialogs/NonqualifiedAnnuityDialog.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsView.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalIncomeFundingTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/FederalCombinationHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/FederalIncomeHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/StateAdmissionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/dialogs/NonqualifiedAnnuityDialogTest.java`

The owner confirmed that all native Windows acceptance tests passed. Tag `aledrix-tax-config-b2-g1h-3-certified` covers the G1H-3 scenarios above. X05 and X06 remain unresolved owner decisions. G1H-4 and G1I have not started.
