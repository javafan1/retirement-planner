# STATE-EST-B5-C4B Independent NIIT execution and state-tax decoupling

## Scope and baseline

C4B adds two package-private deterministic execution profiles using the existing projection engine. State OFF with NIIT ON uses the existing federal-only bypass. Michigan detailed with NIIT OFF uses the existing ordinary detailed tax and funding path. The existing desktop workflow continues to select its original policy, including the certified Basic estimator.

The C4A annotated tag `state-est-b5-c4a-certified` has object SHA `2d4758588ac9a11332e2e5daaec0764f224bdeab` and peels to `bdbb52cf7135b82059f3780b2aae0fb8131f57d3`. Local HEAD, `origin/main`, remote main and the remote peeled tag resolved to that commit during preflight. The branch was `main`, the index was empty, and there was no active merge or rebase. Initial local changes comprised modified `AGENTS.md`, the State-Est A architecture report, seven earlier B5 activation or integration reports, the C1 and C3 audits, and the three B5 experimental patches under `docs/`.

## Execution and validation

- `IndependentTaxProjection.execute` takes immutable C4A `TaxCalculationOptions`, checks residence and the existing explicit Advanced retirement capability profile, and binds one NIIT choice to an immutable funding collaborator. The result carries the original options and residence and stays inside the domain package for this phase. The projection does not mutate the supplied plan.
- `ProjectionEngine.projectFederalOnly` uses `TaxFundingCalculator.withoutStateLocalTax`. The resulting annual policy is `Disabled`. The detailed entry uses the existing registered Michigan calculator and `AnnualStateTaxPolicy.Detailed`. Existing account and household checks remain authoritative. The independent Michigan path conservatively refuses positive unclassified brokerage balances.
- The annual loop shares the same NIIT choice for preflight, retained growth validation, trial tax pricing, bracket-fill and final pricing. Annual pricing uses the same `TaxFundingCalculator` collaborator, and its canonical-trial and federal-only copies preserve the explicit choice. Existing Medicare, Roth, RMD and distribution mechanics consume the resulting annual facts. Federal and state numerical formulas and the funding solvers retain their original arithmetic.
- `NonqualifiedAnnuityAdmission.requireSupported` keeps its opening eligibility, basis and state restrictions ahead of the NIIT gate. Strict generic pension qualification and unclassified nonqualified growth checks apply when NIIT runs. `ConditionalBenefitAdmission` keeps the state source and Arkansas conditions. The implementation preserves refusals by purpose, including state and ordinary federal checks that use `NiitUnsupportedInputException`.
- Michigan treats the generic pension as taxable ordinary income and records `PENSION_SOURCE_QUALIFICATION_UNAVAILABLE` for its retirement deduction. Commercial-annuity state treatment remains unsupported. The original Advanced pension refusal still applies with NIIT ON. State OFF bypasses state qualification and pricing for the same federal fixture in Michigan, Arkansas and California.
- Detailed Arkansas with explicit NIIT OFF, unsupported detailed jurisdictions, estimator with NIIT ON, and other combinations outside this internal seam refuse. Existing Arkansas controlled, Medicare second-pass and Roth-proof paths remain under their original dispatch. Detailed with NIIT ON and federal-only legacy behavior retain the existing mode inference.

## Numerical evidence

| Case | Independent expected outcome |
| --- | --- |
| Federal-only with NIIT ON, one-year 2030 MFJ | A $294,240 conversion plus $5,760 taxable annuity receipts gives $300,000 AGI. The $32,200 deduction gives $267,800 taxable income. Ordinary tax is $49,468.00. NIIT is $218.88, calculated as 3.8% of the lesser of $5,760 and the $50,000 threshold excess. Combined federal tax is $49,686.88 and Medicare is $10,639.20. Cash funding is $45,926.08 from checking. Ending investable assets are $1,454,073.92. RMD is zero and state and local income taxes are bypassed. |
| Federal-only with NIIT ON, below threshold | Annual NIIT evidence contains a genuine calculated zero. |
| Detailed Michigan with NIIT OFF | Annual pension of $12,000 yields $0 federal tax and $0 Medicare. The $5,900 personal exemption and $0 retirement deduction give a $6,100 state base. A 4.25% rate yields $259.25, funded from checking. The checking account closes at $9,740.75. NIIT calculation evidence is absent. |
| Detailed Michigan retained cash with NIIT OFF | $11,740.75 retained in year one. Ordinary detailed growth rounds 10% to $1,174.08. Year two closes with $24,655.58 retained and $12,000 federal AGI. No interest, gains or NIIT are introduced. |
| Existing Basic estimator, years one and two | Additional funding $5,023.81 each year. Federal tax $3,222.8572 and $3,222.856864. State tax $1,800.95 each year. IRA closes at $54,976.19 and $9,952.3828. Exact cash retained is $0.0028 and $0.003136. The adjacent lower cent is insufficient in each year. |

The first focused run used an unrounded expected balance for the new Michigan retained-cash test. The existing detailed engine rounds annual growth half up to cents. The corrected independent oracle checks the growth and the final cash against the original detailed Michigan path. The production arithmetic stayed intact.

Negative tests cover strict NIIT pension and retained-growth admission, Michigan annuity classification, invalid opening annuity basis even with NIIT OFF at the admission boundary, funding shortage, unsupported retirement profile, unsupported detail and Arkansas, missing options, and estimator with NIIT ON. The checking debit and year-end balances verify funded settlement, alongside the shared trial and final pricing implementation.

## History, UI and C4C

| State policy | NIIT OFF | NIIT ON |
| --- | --- | --- |
| OFF | Existing Basic federal-only | Existing Advanced federal-only and C4B internal execution |
| ESTIMATOR | Existing Basic estimator | Explicitly unsupported |
| FIFTY_STATES | C4B internal Michigan only | Existing Advanced detailed execution |

Existing canonical history and PDF packages retain their prior interpretation of detailed Basic, Advanced and Basic estimated V3, including frozen rules and accepted assumptions. The new internal result deliberately omits legacy annual mode attribution and has no controller, history, export or analyzer entry point. The existing NIIT rules resource `rules/niit-2013-v1.json` is unchanged. Its SHA-256 is `3FAB782A08921243FEA5A55E1DA94F8AB94CB666E26F24EB5DEC405DCDB6956C`. This describes the tested resource, rather than a durable NIIT rules binding. C4C needs an approved plan and snapshot representation that binds independent choices, NIIT rules provenance and replay without applying new defaults to old histories.

The Basic estimator remains selectable through the existing Settings and Assumptions controls, including residence-bound acceptance and exact cent funding. C4B has no native Windows UI acceptance step for the internal profiles. The existing workflow can be spot-checked by selecting Basic with state taxes ON, reviewing and applying a rate, recalculating, and reopening the saved result.

## Changed files

- `src/main/java/com/daviddunn/retirementplanner/domain/benefit/ConditionalBenefitAdmission.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/benefit/NonqualifiedAnnuityAdmission.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/FederalTaxCalculator.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjectionTest.java`
- `PHASE-STATE-EST-B5C4B-INDEPENDENT-NIIT-EXECUTION-AND-STATE-DECOUPLING.md`

## Verification

Every run uses IntelliJ's bundled Maven with the repository-local cache and offline mode.

```powershell
$selector = (Get-Content -LiteralPath target/r2a4-suite-selector.txt -Raw).Trim()
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o '-Dtest=NonqualifiedAnnuityFinancialTest,FederalOnlyExecutionTest,MichiganAttributedGoldenTest,AdvancedStatePreservationBaselineTest,BasicEstimatedLiveProjectionTest,ArkansasControlledWorkflowTest' test
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o '-Dtest=IndependentTaxProjectionTest,NonqualifiedAnnuityFinancialTest,FederalOnlyExecutionTest,MichiganAttributedGoldenTest,AdvancedStatePreservationBaselineTest,BasicEstimatedLiveProjectionTest,ArkansasControlledWorkflowTest,StateTaxArchitectureTest,CalculationModeUiTest,BasicCandidateLifecycleTest,StateTaxFundingFeedbackTest' test
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o '-Dtest=BasicEstimatedReplayContractTest,BasicEstimatedGovernmentRulesTest,LegacyDetailedStateHistoryFixtureTest,ProjectionSnapshotPersistenceTest,ProjectionPdfExportTest,CalculationModeHistoryTest,RetainedProjectionCodecTest,ArkansasHistoryUiTest' test
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selector" '-Dsurefire.timeout=1200' test
```

The bounded selector's SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. C4A reported 6,635 passes and 35 approved skips. Its initial focused run had a Windows temporary-file teardown error and the unchanged rerun passed.

The exact bounded selector and exclusions are preserved below.

```text
*,!*BenchmarkTest,!*PerformanceTest,!*PerformanceAuditTest,!*Capacity*Test,!LongevityWeightedProductionDistributionTest,!LongevityIntegratedCharacterizationTest,!LongevityEquivalenceValidationTest,!LongevityEquivalencePrefixCharacterizationTest,!LongevityWeightedPrefixEquivalenceTest,!LongevityWeightedIntegratedStrategyComparisonTest,!ArkansasLongevityValidationTest,!MonteCarloMortalityDistributionTest,!NoIncomeTaxIntegratedAnalysisTest,!SinglePersonMortalityAnalysisTest,!AnalysisSnapshotMeasurementTest,!MonteCarloExpenseGeneratorTest
```

| Run | Passed | Skipped | Failures | Errors | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Before C4B | 293 | 0 | 0 | 0 | 0 |
| Initial focused | 322 | 0 | 1 | 0 | 1 |
| Final focused | 323 | 0 | 0 | 0 | 0 |
| History and replay | 248 | 0 | 0 | 0 | 0 |
| Bounded | 6,643 | 35 | 0 | 0 | 0 |

The bounded suite ran 6,678 tests and added eight passes to C4A. The 35 approved skips matched the predecessor log across all 23 affected test classes. Run logs are in `target/b5c4b-*.log`. Git whitespace and new-file whitespace checks passed. All 14 pre-existing worktree paths retained their byte hashes. The index is empty and HEAD is still the C4A checkpoint.

## Approval gate

C4C requires separate approval. The two C4B profiles are limited to the internal execution seam. Desktop configuration, plan and history schemas, and analyzers stay under their existing authority.
