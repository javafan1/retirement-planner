# STATE-EST-B4 · Basic state tax pure calculation certification

## Scope and checkpoint

B4 provides a standalone estimator that prices one explicit annual federal evidence pair against accepted Basic assumptions. It has no production callers. Projection, tax funding, Roth bracket fill, Arkansas, state admission, analyzers, UI and frozen-history contracts remain on their current execution paths. The catalog remains in the Basic editor.

Preflight on `main` found HEAD, local `origin/main`, and the peeled `state-est-b0-certified` tag at `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty and `git diff --check` returned 0. B1 through B3 remain local. B1/B2/B3 native acceptance was user-reported. The exact initial working-tree inventory follows.

```text
 M AGENTS.md
 M src/main/java/com/daviddunn/retirementplanner/app/montecarlo/MonteCarloPlanDocument.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/AnalysisFingerprintService.java
 M src/main/java/com/daviddunn/retirementplanner/domain/model/RetirementPlan.java
 M src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
 M src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B1-BASIC-STATE-TAX-CONFIGURATION-AND-PERSISTENCE.md
?? PHASE-STATE-EST-B2-REFERENCE-CATALOG-INFRASTRUCTURE-AND-DEFAULTS.md
?? PHASE-STATE-EST-B3-VERIFIED-50-STATE-REFERENCE-CATALOG-CERTIFICATION.md
?? src/main/java/com/daviddunn/retirementplanner/domain/model/BasicStateTaxEstimatorAssumptions.java
?? src/main/java/com/daviddunn/retirementplanner/domain/model/BasicStateTaxReferenceCatalog.java
?? src/main/java/com/daviddunn/retirementplanner/persistence/BasicStateTaxReferenceReader.java
?? src/main/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPane.java
?? src/main/resources/tax/basic-state-estimator-defaults.json
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
?? src/test/java/com/daviddunn/retirementplanner/persistence/BasicStateTaxProductionCatalogTest.java
?? src/test/java/com/daviddunn/retirementplanner/persistence/BasicStateTaxReferenceReaderTest.java
?? src/test/java/com/daviddunn/retirementplanner/persistence/TestStateReferenceCatalogs.java
?? src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPaneTest.java
?? src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxReferencePaneTest.java
?? src/test/resources/state-est-b2/representative-catalog.json
```

## Source architecture and accepted assumptions

`BasicStateTaxEstimator.evaluate` takes B1's immutable `BasicStateTaxEstimatorAssumptions`, an explicit residence, the immutable annual `TaxIncome` and `FederalTaxCalculation` from the same pricing pass, and `AnnualContext`. The B1 constructor validates the version, immutable configuration, percentage ranges and optional nonnegative deduction. Evaluation requires accepted configuration and a matching residence, verifies version, years, the general inflation factor and decimal limits, then classifies federal receipts even at a zero planning rate. The evaluator has no dependency on the plan, clock, catalog, file access, settings, UI, global scenario state or projection engine. Residence binds accepted inputs; one formula applies in every jurisdiction.

`TaxFundingCalculator` constructs annual `TaxIncome` with `TaxIncomeCalculator.calculate`, attaches trial or final withdrawal and supplemental evidence with `TaxIncomeAttribution.attach`, and calls `FederalTaxCalculator.calculate` before pricing state liabilities. The federal calculator forms AGI from `TaxIncome.getOrdinaryIncomeBeforeSocialSecurity` plus its calculated taxable Social Security. The estimator consumes this evidence through its direct test interface. It neither reprices federal income nor infers income from cash or balances. `RothConversionBracketFillCalculator` continues to consume existing tax-funding federal results.

## Implemented pure classification

`BasicStateTaxIncome.classify` validates each attached source's year and compares typed amounts to the authoritative totals. The five categories are mutually exclusive.

| Category | Admitted evidence | Reconciliation |
| --- | --- | --- |
| S · Social Security | Federally taxable Social Security from `FederalTaxCalculation.getTaxableSocialSecurity` | Gross source amounts must match `TaxIncome.getSocialSecurityIncome`. Taxable Social Security must be within gross benefits. |
| P · Pension and annuity | Modeled taxable pension sources and the taxable component of typed `NONQUALIFIED_ANNUITY` receipts | Pension sources must match `getPensionIncome`. The annuity partition uses `ConditionalBenefitReceipt` and its finite basis recovery evidence. The federal conditional total must equal taxable annuity plus other typed conditional income. |
| D · Pretax distributions | Fully taxable ordinary, spending and tax-funding distributions, executed RMDs and taxable opening RMD receipts | The sum must match `getTaxDeferredWithdrawals`. This includes recognized cash before projection even where it cannot fund in-period expenses. An in-period RMD requires the paying account. Qualified Roth withdrawals contribute zero. |
| C · Roth conversions | Executed fully taxable conversion evidence, with pretax source and Roth IRA destination when attributed | The sum must match `getRothConversion`. Aggregate execution evidence without endpoints can reconcile to the canonical federal total. Requested and unexecuted amounts remain outside the input contract. |
| O · Other supported income | Explicit federally modeled taxable interest and typed recurring or lump-sum taxable conditional receipts | Interest must match `getTaxableInterestIncome`. Other conditional income reconciles with annuity income against `getConditionalOrdinaryIncome`. |

Identical or indistinguishable source rows and repeated conditional benefit IDs refuse. Independent category checks prevent overlapping subcategories from passing just because AGI happens to match. The final nonnegative S + P + D + C + O must equal modeled federal AGI using exact decimal comparison. An AGI residual is diagnostic only. Signed adjustments, unknown income, misattributed receipts and unreconciled amounts refuse. Equal-looking legitimate pension records can be ambiguous without distinct receipt identity. B5 must supply a distinguishable or canonical aggregate representation for such shapes. Both annual evidence objects must come from the same pricing pass. The existing contracts do not offer a shared immutable pass identifier that could prove pairing when two passes happen to share matching totals.

Qualified Roth cash and verified nontaxable cash principal contribute zero. Nontaxable direct rollovers and internal transfers stay outside federal taxable-income evidence. Gross brokerage proceeds with unknown taxability refuse even if no corresponding change appears in AGI. Dividend, capital-gain and generic Other source kinds remain outside B4. No account appreciation, gain, wage, basis or state-specific retirement-exclusion rule is inferred. Existing federal NIIT metadata is zero-income evidence and federal NIIT pricing remains with the current federal engine.

## Calculation, result and refusals

```text
Included = S × (SS% / 100) + P × (Pension% / 100) + D × (Pretax% / 100)
         + C × (Conversion% / 100) + O
Elapsed = TaxYear − ProjectionStartYear
Deduction = StartingDeduction × (1 + GeneralInflation)^Elapsed when indexed
Taxable = max(0, Included − Deduction)
Tax = roundToCents(Taxable × (PlanningRate% / 100))
```

`ProjectionEngine` and `PlanningAssumptions.getProjectionStartDate` establish the existing calendar-year anchor. Pass its calendar year with the constant general inflation fraction from `EconomicAssumptions.getGeneralInflationRate`. The starting amount is full in the first, potentially partial, year and constant with indexing off or inflation zero. A missing deduction represents zero. Permitted deflation must keep the annual multiplier positive. The indexed power uses 42 significant digits at HALF_EVEN, with the deduction product at DECIMAL128 (34 significant digits, HALF_EVEN). Tax alone rounds to cents at HALF_UP. Other products, sums and the taxable-base floor use exact decimal arithmetic. A 4,096-digit/scale guard bounds input and result magnitude. Calendar years run from 1000 to 9999 and the annual tax year cannot precede the configured start. The same accepted household deduction continues after first death.

`ProjectionInflationPath` is a distinct run-only general **spending** inflation contract. It supplies one transition rate per calendar year and validates coverage. B4's `AnnualContext` expressly represents the approved constant-rate deduction, so a variable scenario path has no implicit fallback into this interface. B5 should keep such contextual runs outside the indexed estimator profile until a deduction-path policy is approved. A later policy could compound the successive transitions from the start year through the priced year using the existing explicit run path.

The immutable `Estimate` carries `BASIC_ESTIMATED_STATE_TAX_V1`, the `FEDERAL_TYPED_TAX_INCOME_V1` evidence identifier, year, accepted assumptions with version and jurisdiction, the five federal inputs and AGI, all five included values, included total, deduction, taxable base, tax and rounding mode. `BasicStateTaxEvaluationException.reason` identifies missing or unaccepted inputs, residence mismatch, unsupported evidence, duplicate receipts, misreconciliation, invalid dates or inflation and unsupported precision. B1 rejects unsupported configuration versions at construction and load. Invalid annuity basis evidence is also rejected at its existing receipt boundary. No failure returns a valid-looking zero-dollar estimate.

## Direct test-only evaluation and independent oracles

- The five-category household reconciles federal AGI $70,500 to included income $43,000. The $3,000 deduction gives a $40,000 base and $1,600.00 tax.
- The canonical federal adapter test uses `TaxIncomeCalculator.calculate`, `TaxIncomeAttribution.attach` and `FederalTaxCalculator.calculate` with all seven named pretax families. A $7,000 withdrawal, $2,000 opening RMD, $1,000 conversion and $100 interest produce $10,100 AGI and $404.00 state estimate at 4%. The account fixture gives separate accounts the same display name.
- Both synthetic first-death directions price the supplied RMD, pension, reduced Social Security, qualified Roth funding and conversion evidence. The death-year and following-year estimates are $1,080.00 and $620.00. The following-year household deduction is $20,500. The harness supplies the federal outcomes instead of determining successor authority or conversion eligibility.
- The annuity oracle separates $60,000 gross payments into taxable amounts of $30,000 or zero under two verified basis partitions. A separate $500 taxable conditional receipt remains Other. Estimates are $620.00 and $20.00 with 50% annuity inclusion at 4%.
- Indexed deductions are $20,000, $20,500 and $21,012.50 at elapsed years zero, one and two. Independent integer expansion of (20000 × 1025^{20} / 1000^{20}) yields $32,772.328805807943263613168904121448… before DECIMAL128 rounding. Deflation, fixed and zero-inflation cases are covered.
- Initial, hypothetical trial and actual-final taxable distributions of $40,000, $50,000 and $52,000 price at $1,600.00, $2,000.00 and $2,080.00. Tax-free cash funding leaves the original result equal. Independent executor calls use distinct distributions, taxable Social Security and accepted assumptions. Results do not depend on execution order.
- Independent vectors cover 0% and 20% rates, 0%, 100% and repeating-like decimal inclusions, zero income and Social Security, full deduction offset, large balances, half-cent rounding, monotonicity and refusals at a zero rate.

## B5 integration dependencies and future scope

B5 needs an explicit live profile and approved routing before invoking the evaluator. Supply a matched annual `TaxIncome` and `FederalTaxCalculation` at **each** trial and final repricing pass, with canonical executed opening RMD, withdrawals and conversion evidence. The final solver state must reconcile actual funding receipts and conversion amounts. Validate routing and payment feedback at bracket fill as well as the ordinary annual path. Inert configuration and catalog suggestions are separate from execution authority. B5 needs explicit refusal or a separately reviewed source contract for unclassified withdrawals and ambiguous receipts. No state-tax fallback should mask refused evidence.

Retain the evaluator policy, evidence policy, exact accepted assumptions and year/inflation context plus assessed amounts if B5/B6 authorizes persistence. Keep legacy Basic/ON and Advanced histories on their existing evidence types. B4 adds no financial fingerprint, schema version or codec field. Future state estimation can feed deterministic or analyzer scenario pricing through the same pure evaluator. Analyzer admission, source-policy fingerprints and Monte Carlo inflation scenario semantics need separate certification.

Existing explicit taxable interest remains within O. The ordinary `ProjectionEngine` funding call currently passes zero for that federal interest input. The positive interest oracle exercises the existing federal input directly, without modeling investment returns. Later verified ordinary investment receipts might extend O where they share treatment, but qualified dividends and capital gains likely require separate typed categories and a versioned treatment. Brokerage cost basis, realization, rates, investment return classification, NIIT expansion, local income taxes, part-year or multistate residence, state tax brackets, retirement thresholds, credits and filing-status-specific deductions remain outside this calculation.

## Automated verification and preservation

The focused selector is the final B3 selector plus `BasicStateTaxEstimatorTest`. It covers Michigan, Arkansas and federal-only funding, state calculators, historical and analyzer boundaries, and the B0 Advanced preservation cases. The first run had 811 passed, one failure, one error and no skips (Maven exit 1). The 20-year oracle exposed double rounding in the indexed deduction. An annuity fixture placed gross Social Security in the pension argument, which the AGI check caught. The second run confirmed the guard-digit correction and had 813 passed, two annuity fixture errors, and no failures or skips (exit 1). Fixing the same argument in both annuity vectors made the direct tests reconcile with their independent gross-minus-basis expectations. Existing tax and regression expectations were preserved.

The final focused run passed **815**, with **0 skipped, 0 failures and 0 errors**, and Maven exit **0**. This includes **26 B4** vectors and cases, **31 B0**, **29 B1**, **35 B2** and **3 B3** cases. All four predecessor profiles matched their exact financial and refusal expectations. Maven 3.9.9 and Java 25.0.4.1 ran offline on Windows through IntelliJ's Maven with the workspace-local artifact cache.

The bounded run passed **6,456**, with **35 skipped, 0 failures and 0 errors** across 6,491 cases. Maven exited **0** after 10 minutes 6 seconds. All 26 B4 cases passed in both final runs. `git diff --check` and standalone whitespace checks passed. Final Git status retains the preflight inventory plus the five B4 additions, with an empty index and the same main and upstream tips. The packaged catalog matches its B3 certification checksum.

The established bounded selector is `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The selector and its existing exclusions were used verbatim. No unbounded run was launched.

```text
*,!*BenchmarkTest,!*PerformanceTest,!*PerformanceAuditTest,!*Capacity*Test,!LongevityWeightedProductionDistributionTest,!LongevityIntegratedCharacterizationTest,!LongevityEquivalenceValidationTest,!LongevityEquivalencePrefixCharacterizationTest,!LongevityWeightedPrefixEquivalenceTest,!LongevityWeightedIntegratedStrategyComparisonTest,!ArkansasLongevityValidationTest,!MonteCarloMortalityDistributionTest,!NoIncomeTaxIntegratedAnalysisTest,!SinglePersonMortalityAnalysisTest,!AnalysisSnapshotMeasurementTest,!MonteCarloExpenseGeneratorTest
```

## Changed-file inventory

- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEvaluationException.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxIncome.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimatorTest.java`
- `PHASE-STATE-EST-B4-BASIC-STATE-TAX-PURE-CALCULATION-CERTIFICATION.md`

## Acceptance gate

B4 is a headless financial certification phase. Standalone evaluation introduces no visual acceptance requirement. B5/B6 native acceptance will cover any approved activation and observable results. Live projection integration requires explicit approval.
