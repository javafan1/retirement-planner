# STATE-EST-B0 — Advanced state-tax regression baseline

## Executive summary

B0 freezes pre-estimator state-tax behavior in test code and two synthetic predecessor snapshots. The added matrix explicitly selects Advanced for the 20 ordinary admitted state lanes. It checks fixed conversion tax paid from cash, a separate pretax-funded bracket-fill worksheet, state OFF bypass in both modes, legacy Basic and Advanced history restoration, and typed state and override refusals. The matrix complements existing exact state worksheets and survivor, RMD, federal-only and Arkansas tests. Individual tax and account outcomes remain scoped to the represented financial facts.

## Git and repository preflight

The baseline is `9380efa588b20ad54fac8f5b48aae00a3ce402f2` on `main`, with the local annotated `fed-ret-v1-certified` tag peeling to HEAD. The initial worktree inventory was exactly:

```text
 M AGENTS.md
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
```

The index was empty and the tracked whitespace check passed. Both preexisting files were preserved. The audit consulted AGENTS.md, the canonical modeling policies, DOC-1, backlog, FED-RET-D, STATE-EST-A, federal-only desktop and 50-state reports, and the state maturity and retention reports, with current Java and tests as the behavioral authority. No remote operation was required for this local baseline.

## Existing calculation routes and exact lanes

| Profile | Existing behavior and preservation test |
|---|---|
| Basic/OFF | `ApplicationController.getCurrentProjection` routes to `ProjectionEngine.projectFederalOnly` and `TaxFundingCalculator.withoutStateLocalTax`. New OFF cases exercise a throwing MI collaborator, non-admitted CA and special-route AR. Existing `FederalOnlyExecutionTest` covers 50-state equivalence, survivor shape and expanded-account eligibility across bounded Basic profiles. |
| Advanced/OFF | Uses the same OFF boundary while retaining Advanced tax evidence and source refusal. The new fixed conversion monetary vector is identical across the three tested residences. Existing Advanced cases test positive NIIT evidence and brokerage or inheritance refusal without widening admission. |
| Advanced/ON | `FinancialCalculationPolicy.resolved` uses the selected plan mode. `ProjectionEngine.validateProjectionInputs` checks admitted shapes. `TaxFundingCalculator.calculate` prices state tax during trial and final funding through `ProductionStateTaxService.calculate`. The new test explicitly runs this profile across every ordinary production lane. Arkansas has independent entry and funding proof. |
| Legacy Basic/ON | The same bounded detailed state calculators price current Basic/ON under existing admission rules. On-disk Save/Reopen and immutable predecessor evidence retain MI and the original Basic mode, annual Schema 1, complete envelope 2 and the existing provenance. No estimator identifier is involved. |

`StateTaxJurisdiction.productionChoices` includes MI, IL, PA, IA, AZ, NC, KY, GA, VA, OK, MS, AL, AK, FL, NV, NH, SD, TN, TX, WY and AR. The first 12 have individual adapters registered by `ProductionStateTaxService.defaultCalculators`. The next eight share `NoGeneralIndividualIncomeTaxCalculator`. The service deliberately rejects AR registration. `ApplicationController.beginArkansasProjection` and `ProjectionEngine.projectArkansasWithOutcome` use the distinct controlled AR lane. CO retains preparatory worksheets and an explicit unsupported fresh production path, including the new Advanced refusal test. All jurisdictions outside this 21-code set are outside legacy ON admission. State identity alone gives no permission for a retirement, conditional-income, survivor or analyzer shape.

## Source-level regression inventory

Names below identify existing test classes, with production classes organized beneath `domain/tax/state`, `domain/projection`, `app/projection` and the corresponding UI and persistence packages.

| Existing test | Mode evidence | Financial or refusal evidence |
|---|---|---|
| ProductionStateTaxServiceTest | Adapter request, no plan mode | Registry routing and result metadata/value checks. |
| MichiganTaxCalculatorTest | Standalone tax arithmetic | Retirement deduction, exemptions and state liability. |
| GeorgiaProductionTaxCalculatorTest | Adapter arithmetic | Exact income exclusion and tax, bounded source/filer validation. |
| PennsylvaniaProductionTaxCalculatorTest | Adapter arithmetic | Exact state treatment paired with qualification refusal. |
| GeorgiaProjectionAcceptanceTest | Mixed. Explicit Advanced in the brokerage/annuity NIIT refusal. The exact annuity fixture resolves Advanced via `FinancialCalculationPolicy.resolved` when mode is unset. | The separate 345,600 AGI / 12,255.44 GA annuity worksheet uses (345,600 − 70,000 recipient cap − 30,000 joint deduction) × 4.99%. Other source/projection scenarios include qualitative positive-tax checks as well as exact expectations. |
| StateTaxFundingFeedbackTest | Default projection and direct calculator requests | Exact MI/FL/IL bracket targets, funding and next-year RMD. |
| MichiganAttributedProjectionTest | Legacy projection and direct request | Typed pension and IRA qualification, exact interest effect and death-year 11,800 versus subsequent 5,900 exemption; recipient-sensitive. |
| PennsylvaniaFundingTest | Direct funding | Numeric state result and convergence, typed missing-qualification refusal and source account immutability. |
| PennsylvaniaProductionProjectionTest | Existing production shapes | Exact projection amounts, snapshot behavior and state refusal. |
| ArkansasProjectionIntegrationTest | Controlled legacy/validation lane | Exact discontinuity cash, RMD or Roth target, funding budget and insolvency; explicit unavailable cases and retained proofs. |
| ArkansasLifePrincipalProjectionTest | Controlled lane plus explicit Advanced refusal | Exact survivor and second-death life principal, noncash proof and restrictions. Advanced case retains typed NIIT refusal. |
| StateTaxAssumptionsTest | Mode-independent wire/constructor contract | 50 identity codes, 21 legacy choices, invalid override decoding, Arkansas strict/regular-only handling. |
| StateTaxUnavailableProjectionTest | Existing legacy ON route | Expected unavailable state outcome, maintained as distinct from successful zero tax. |
| FederalOnlyExecutionTest | Explicit Basic and Advanced in applicable cases | Exact financial oracles, throwing collaborator, two death directions, expanded accounts, survivor rates, full 50-state OFF equivalence and typed refusals. |
| RetainedProjectionCodecTest | Multiple established tax/history policies | Exact supported read/restore, strict corruption or contract mismatch rejection. Successful decode alone is not a financial certification. |
| ProjectionPdfExportTest | Existing legacy Basic/ON and federal-only fixtures | Controller acceptance and frozen selection, Save/Reopen and both historical Swap directions, Ledger, Results View and Save handlers. Export tests do not establish OS viewer behavior. |
| ArkansasHistoryUiTest | Arkansas historical UI | Reopens retained Arkansas evidence and checks selected state, controls and cash disclosures; a display test alongside numerical AR engine tests. |

Ordinary jurisdiction arithmetic controls are `MichiganTaxCalculatorTest` and the `*ProductionTaxCalculatorTest` classes for IL, PA, IA, AZ, NC, KY, GA, VA, OK, MS and AL. These provide separate tax worksheet and applicable restriction checks. Zero-state nuances are bounded by `ProductionStateTaxServiceTest` and the no-general-income-tax admission controls. Thus exact arithmetic is checked at both levels but a selected Advanced end-to-end fixture does not certify every input combination. The Arkansas projection and life principal classes establish existing exact arithmetic and gated refusal; B0 adds no assertion that Arkansas Advanced is generally supported.

## New deterministic financial expectations

### Explicit Advanced cash-funded conversion

`AdvancedStatePreservationBaselineTest.explicitAdvancedRoutesFixedConversionThroughEveryOrdinaryProductionLane` fixes married joint 2026, birth years 1966 and 1967, opening IRA 500,000, Roth IRA zero, checking 20,000, no spending or growth, and an executed pretax-to-Roth conversion of 40,000. The independent federal worksheet is 40,000 AGI less 32,200 deduction, leaving 7,800 at 10% for 780 federal tax. Social Security, RMD and retained cash are zero. The state amount below is a **literal capture of the certified production route** from the same fixed inputs. It is a preservation fixture alongside the independent existing state worksheets, rather than evidence that the legal tax was independently recomputed by this new test.

| Lane | Captured state tax |
|---|---:|
| MI, IL, PA, IA, MS | 0.00 each |
| AZ | 195.00 |
| NC | 578.55 |
| KY | 193.55 |
| GA | 499.00 |
| VA | 929.30 |
| OK | 259.00 |
| AL | 1,481.00 |
| AK, FL, NV, NH, SD, TN, TX, WY | 0.00 each |

Checking pays the combined liability of 780 plus state tax without a taxable funding receipt. Expected closing pretax and Roth are 460,000 and 40,000 by exact transfer conservation. Closing checking is 20,000 less tax, total investable assets 520,000 less tax, and after-tax estate 405,000 less tax at the saved 25% haircut on the remaining IRA. No external assets are in this fixture, so net worth equals investable assets. The test verifies ordered occurrence names and amounts using the pre-existing taxable-first strategy. It verifies a calculated state result even in the admitted zero-tax lanes, while OFF must omit state evidence altogether.

### Pretax feedback, Roth and RMD

`advancedBracketFillAndPretaxTaxFundingMatchThePredecessorWorksheet` uses the same dates and balance shape as the predecessor MI/FL/IL bracket-fill fixture, explicitly selects Advanced, and adds a zero-balance cash occurrence. The 2026 joint 22% bracket target is 211,400 taxable income. Federal tax is 35,932.00. Literal expected results are:

| State | Conversion | State tax | Pretax tax funding | AGI | Closing IRA |
|---|---:|---:|---:|---:|---:|
| MI | 203,563.35 | 4,104.65 | 40,036.65 | 243,600.01 | 756,399.99 |
| FL or IL | 207,668.00 | 0.00 | 35,932.00 | 243,600.00 | 756,400.00 |

The Michigan one-cent difference is a captured legacy solver result at the existing tolerance. Corporate code or production tax inputs were not changed to reach it. The separate predecessor 80,000 spending/funding example in `StateTaxFundingFeedbackTest.floridaFundingAndLaterRmdDifferOnlyThroughBalances` prices Michigan funding 12,265.52 and next RMD 39,639.06. Florida and Illinois are 11,243.59 and 39,683.69. It is a direct shared-solver case, not an explicit Advanced end-to-end RMD case. The test independently divides the closing principal by the 22.9 factor for a following-year age-77 RMD. Existing federal-only and Arkansas tests separately preserve mandatory-first settlement and funding from RMD proceeds, source exhaustion, retained surplus and refusal. The existing steady-state test also requires the tax-funding receipt gross amount to equal actual funded principal and retain its owner. No tolerance, trial or final pricing code changed in B0.

### Survivor and refusal boundaries

Retain certified both-death-direction federal-only tests, distinct Owner and Beneficiary authority, original and successor identity, following-January Roth transfer, survivor RMD cutoff, taxable/cash January succession and exact estate/funding checks. `MichiganAttributedProjectionTest` exercises admitted state attributed death-year and later recipient tax. Arkansas controls exercise qualified pension facts, death receipt chronology, RMDs, retained surplus, low-income proof, proper refusal when facts are absent and the existing regular-tax-only selection. This evidence does not establish a newly admitted Advanced successor schedule.

The new Iowa Advanced mismatch supplies a single person with joint assumptions and freezes `StateTaxUnavailableException`, 2026, `UNSUPPORTED_MODEL_RULE`, the stable filer diagnostic, absent tax estimate and unchanged persisted IRA. The CO Advanced path freezes the existing unsupported-production-jurisdiction message and no account mutation. The override case freezes rejection of both method and supplied override amount. Legacy stored percentages do not bind the production state request. No Basic estimator invocation can occur in this phase because no estimator exists. The future throwing-evaluator probe is a B5 gate.

Existing PA checks cover missing qualification and no mutation. `FederalOnlyExecutionTest` covers unsupported retirement/beneficiary evidence and Advanced source restrictions. Arkansas tests cover typed NIIT and structured funding refusal, and the codec tests reject malformed history. Controller and UI refusal results remain covered by existing production tests; the new headless Iowa and CO tests assert no successful result through the thrown failure and state immutability.

## Frozen history and comparison method

The two retained Michigan snapshots were captured once from real controller-accepted deterministic runs, one Basic and one Advanced, against FED-RET production SHA `9380efa588b20ad54fac8f5b48aae00a3ce402f2`. They contain only synthetic data. They are complete envelope 2 with annual Schema 1, saved with original input digest, embedded plan evidence and historical calculation provenance. The fixture test loads literal bytes through the production complete snapshot record and restores the accepted annual row. It verifies annual policy, original mode/state and the recorded financial amounts. It never generates expected fixtures during a test run.

A separate current controller test exercises Save As, reopen, equality of complete accepted results and exact reconstructed Michigan source and tax evidence. Identity-sensitive live `AccountReference` objects cannot be compared by object identity after reload. The test compares frozen snapshot equality for one round trip and stable financial evidence for restored rows. Existing `ProjectionPdfExportTest` and `ArkansasHistoryUiTest` supply View/Save PDF, Ledger and historical Swap evidence for their existing admitted shapes. B0's new immutable Michigan files are complete snapshot fixtures, not full native viewer or sidecar package fixtures. When fresh Basic/ON computation moves to the estimator, the immutable Basic file remains a legacy proof, and any fresh-run Basic fixture needs an explicitly preserved legacy route or a separately approved test migration. Advanced must retain both dynamic and frozen controls.

Numeric fields use individually labeled expectations with decimal amounts asserted at cent scale and HALF_UP monetary normalization. Ordered account fields mean original IRA, Roth IRA, then checking in the fixture. No broad financial-row hash hides field changes. The history fixture digests are existing snapshot integrity values; UUID/timestamp fields are preserved as historical data and do not form expected numeric assertions. SHA-256 file checks locate unintended fixture changes. The immutable Advanced file hash is `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E`. The Basic file hash is `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5`.

## Coverage limits and implementation risks

B0 covers one ordinary Advanced joint fixed-conversion shape in each legacy registry lane, three Advanced bracket-fill comparisons, existing state-specific worksheet cases, explicit Advanced OFF evidence and an existing Advanced Arkansas refusal. It does not certify all survivor/state/retirement product combinations, generalized Advanced Arkansas, unsupported federal compositions, or all income classes. The new matrix uses cash reserves and a one-year no-growth window. Multi-year RMD and survivor evidence comes from targeted predecessor tests rerun by the selector. Unsupported Colorado, opening inherited, uncovered state-specific source and analyzer shapes retain their prior boundaries.

B1–B6 must keep Detailed ON, OFF, Basic estimator and frozen legacy Basic/ON separate. Preserve Advanced dispatch before pricing, legacy mode and override refusal, captured hashes and admitted-state numeric points. State OFF must bypass estimator and production state calculators before their respective gates. Protect both trial and final current Advanced tax-funding results, and re-run the Roth bracket-fill/NIIT and Arkansas source-boundary controls. If Basic requires changing Advanced outputs, refusal or history, stop and seek a separate decision.

## Changed-file inventory, native acceptance and next gate

- `src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java`
- `src/test/resources/state-est-b0/michigan-advanced.json`
- `src/test/resources/state-est-b0/michigan-basic.json`
- `PHASE-STATE-EST-B0-ADVANCED-STATE-REGRESSION-BASELINE.md`

Only new test code, synthetic fixtures and this report are in phase scope. Existing production Java, resources, state formulas and config are untouched. Existing tests are unchanged. The architecture report and AGENTS.md remain preexisting work. Native Windows retesting is not required to accept a test-only baseline; existing automated JavaFX handler tests are not a native acceptance claim. Before B1, review the baseline coverage and separately approve estimator migration, rate bounds, taxable partitions and deduction conventions from STATE-EST-A. No Basic implementation or Git mutation is authorized here.

## Verification record

IntelliJ bundled Maven 3.9.9 and Temurin 25.0.4.1, Windows, offline project-local Maven repository. The final focused run passed 721 tests including all 31 new cases, with zero failures, errors or skips and Maven exit 0. It ran:

```text
AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,ProductionStateTaxServiceTest,MichiganTaxCalculatorTest,GeorgiaProjectionAcceptanceTest,StateTaxFundingFeedbackTest,MichiganAttributedProjectionTest,PennsylvaniaFundingTest,PennsylvaniaProductionProjectionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,StateTaxAssumptionsTest,StateTaxUnavailableProjectionTest,FederalOnlyExecutionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,ArkansasHistoryUiTest
```

Exploratory fixture capture initially used one person with the joint default. It recorded 1 pass, 15 failures and 9 errors, exposing the test's filing-context mismatch and invalid live-reference equality expectation after reopen. A joint synthetic fixture and comparison of financial evidence resolved those issues. The corrected capture run passed 25 cases. An intermediate 31-case run had one failure because the new assertion expected Michigan's settled AGI to equal the target exactly. The final literal baseline preserves its observed one-cent difference under the legacy solver tolerance, with no production or existing test changes.

The bounded run uses the established `target/r2a4-suite-selector.txt` unchanged, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Exclusions are benchmark, performance, performance-audit and capacity patterns and the approved individual suites below:

```text
LongevityWeightedProductionDistributionTest
LongevityIntegratedCharacterizationTest
LongevityEquivalenceValidationTest
LongevityEquivalencePrefixCharacterizationTest
LongevityWeightedPrefixEquivalenceTest
LongevityWeightedIntegratedStrategyComparisonTest
ArkansasLongevityValidationTest
MonteCarloMortalityDistributionTest
NoIncomeTaxIntegratedAnalysisTest
SinglePersonMortalityAnalysisTest
AnalysisSnapshotMeasurementTest
MonteCarloExpenseGeneratorTest
```

The bounded run passed 6,363 tests with 35 skipped, zero failures and zero errors across 6,398 tests. Maven exited 0 after 10 minutes 43 seconds. All 31 B0 cases passed in both final runs. The unbounded suite was not run.

The tracked whitespace check and standalone whitespace checks on all four new files passed. The tracked diff against HEAD is solely the preexisting AGENTS.md edit. Production source, resources and build configuration match HEAD. The index is empty, and final HEAD and the annotated checkpoint target still match the preflight SHA. B0 is ready for review as a preservation baseline. STATE-EST-B1 requires separate approval.
