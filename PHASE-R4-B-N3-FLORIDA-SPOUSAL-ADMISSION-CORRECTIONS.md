# R4-B-N3 Florida spousal admission corrections

## Executive summary

Failure A is an incorrect admission requirement. A modeled spousal death with no deceased retirement account now runs ordinary Florida Basic projection and versioned Roth scheduling with no inherited retirement position. Failure B is a different, later refusal. Its trigger is proven, but the actual additional account type in the native plan is unknown. The refusal now names the first unsupported account type without disclosing its name or balance.

## Audit before changes

The workspace started on `main` at `1980cf8105c49762aee5556c134d580c1c7e5593`, matching local `origin/main`. The worktree contained 25 modified or untracked paths from prior work, including R4 reports, production code and tests. The completed N2 bounded run recorded 5,833 passes, zero failures and errors, and 35 skips.

The Results Summary updates the death assumptions and refreshes the controller's normal deterministic projection. An enabled versioned request dispatches to `ProjectionEngine.projectNormalWithRothScheduling`. In Florida Basic, the old outer gate required either no death through the final projection year or an R2 request. `SpousalIraRmdPolicy.requestFailure` checks the election, represented spouse, death followed by at least one projected year, and the exact deceased-owned source family. The accepted Failure A inventory has no deceased source, so both applicable source routes return `NO_MATCHING_DECEASED_SOURCE`. This happens before checking R4 source scope.

Failure B reaches the `SpousalIraRmdPolicy` constructor, proving that outer admission has already passed. Its death-year completeness clause rejects a positive-balance, individually owned deceased retirement occurrence outside the selected family. The IRA death-year route accepts every ordinary traditional IRA occurrence. The post-RBD employer routes select the employer family. In addition, later membership validation rejects unresolved inherited or unrecognized retirement positions. Relaxing the constructor alone would neither resolve later membership nor model the missing distributions and succession.

| Account in the deceased owner's inventory | Classification and boundary |
| --- | --- |
| Ordinary traditional IRA | JSON `traditional` restores an ordinary IRA with its persisted owner. Multiple occurrences are supported in the IRA route. |
| Brokerage, checking or savings | Taxable or cash accounts do not satisfy the constructor's individual-retirement condition. Their presence cannot produce the reported mixed-retirement refusal. |
| Roth IRA or Roth 401(k) | Distinct source families. A balance can carry post-death beneficiary treatment and distribution obligations. The traditional IRA election does not supply that separate treatment. |
| Rollover IRA | JSON `rollover` preserves distinct subtype and owner. Ordinary RMD categorization as an IRA does not establish R2 ownership, withdrawal, attribution and replay support. |
| Traditional 401(k) | Has separately certified R2 paths with employer facts and source-specific minimums. The pre-RBD combined owner path has existing scope. The post-RBD death-year checks do not certify an arbitrary combined IRA and employer route. |
| Traditional 403(b) or pre-existing inherited traditional/Roth IRA | Distinct account families with no new modeled disposition here. The constructor also retains its earlier separate check for pre-existing positive inherited accounts. |
| Pension | Modeled as an income source with survivor terms, outside this account inventory. It cannot trigger the reported constructor clause. |

The current account JSON discriminators and persisted ownership determine the runtime inventory. No label-based alias or personal plan inspection was used. The native message proves the selected route found an additional positive individually owned retirement occurrence outside its family. It does not establish the subtype or prove that both displayed IRAs are ordinary traditional occurrences. IRS guidance confirms that Roth IRA ownership and beneficiary treatment can produce different distribution obligations after death. [IRS Publication 590-B, Distributions After Owner's Death](https://www.irs.gov/publications/p590b)

## Bounded production changes

- `ProjectionEngine.java` admits one additional branch for Florida Basic normal versioned scheduling. It requires a represented spouse, a death inside the modeled years, and no deceased-owned retirement occurrence. Pre-existing inherited retirement positions also exclude this new branch. The check uses occurrence identity rather than opening balance, so an unresolved or potentially fundable zero-balance retirement occurrence does not disappear from admission. Missing election is immaterial only on this empty-source branch. A source-bearing death still requires its existing R2 route.
- The empty branch leaves the R2 request predicate false and supplies no inheritance membership. Explicit R4 source policy is accepted as an inert preference on this branch, including with the Beneficiary election. R3 scheduling continues to see actual mandatory obligations and debit eligible living original sources. The same option remains subject to the existing R4 gate on source-bearing plans.
- `RothConversionDestinationService.java` considers a prospective inherited-source Roth destination only when an owner-IRA route is requested. The existing checks for independently owned sources still apply.
- `SpousalIraRmdPolicy.java` names the unsupported account family in the existing typed death-year refusal. The check itself, financial sequencing, RMD formulas, source authorization, attribution and modal handling retain their established behavior.

## Financial verification and history

The synthetic empty-source matrix exercises both death orders, both elections, all three RMD schedules and absent or explicit R4 source scope. A survivor age 75 with $246,000 prior December 31 IRA value and divisor 24.6 owes $10,000. Continue executes the $20,000 request, leaving $216,000 traditional and $50,000 in the survivor Roth from a $30,000 opening position. Skip and Permanent each block that positive-RMD year, leaving $236,000 traditional and $30,000 Roth. The conversion receipt identifies the surviving original owner and same-owner destination once, with no successor authorization. The controller freezes and independently restores the result in every case.

The final-year empty-source control converts $20,000 out of $100,000 with zero RMD and retains $80,000. Adding a deceased rollover IRA to the same case preserves the typed refusal. The multiple-IRA death-year control verifies that two $404,000 IRA positions at divisor 20.2 generate a $40,000 aggregate minimum, leaving $768,000 combined traditional principal after payment. Existing IRA aggregation allows the withdrawal to come from the first account. It keeps the two original occurrences and the separate taxable holding. Synthetic additional Roth, rollover, employer and 403(b) balances exercise the mixed-family refusal.

Frozen inputs retain the configured election and source policy. Empty-source results use existing ordinary annual schemas with their applied scheduling and, where selected, source identity. No R2 execution evidence is manufactured. Existing source-bearing snapshots retain their original dispatch and independent replay. No file-format or calculation-identity changes were required.

## Verification

`SurvivorIraRothExecutionTest.java` is the only test file changed. The focused Maven selector included `SurvivorIraRothExecutionTest`, `*Spousal*Test`, and `*Roth*Test` and passed 429 tests with zero failures, errors or skips (exit 0). During fixture development the suite caught missing opening RMD evidence, an incorrect assumption about individual IRA debits, and employer-route precedence. The fixtures now supply explicit opening evidence and assert the household IRA debit and selected route.

The new empty-source control uses cash reserves. Existing regression coverage supplies the independent legacy-scheduler, Medicare, tax-funding and positive-to-zero RMD controls. Native acceptance covers the specific 2033 and 2040 UI transitions and persisted account inventory.

The bounded run uses `target/r2a4-suite-selector.txt` as supplied. Its exclusions are `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest`, and `MonteCarloExpenseGeneratorTest`. The final logs are `target/n3-focused-verified.log` and `target/n3-bounded.log`.

| Run | Passed | Failures | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Focused inheritance and Roth | 429 | 0 | 0 | 0 | 0 |
| Established bounded selector, first run | 5,842 | 1 | 0 | 35 | 1 |
| Established bounded selector, unchanged retry | 5,843 | 0 | 0 | 35 | 0 |

The first bounded run failed `Stage5DComparisonTest.callbackFailureCleansUpOutstandingWorkers` at the immediately checked worker-thread liveness assertion. Its analysis fixture does not set a Roth request or dispatch the normal versioned entry point. The test passed on the unchanged retry in `target/n3-bounded-retry.log`. Both tests in `Stage5DCancellationTest` passed on both runs. The final bounded count is ten passes above N2. Both Git whitespace checks exited zero. The index is empty and HEAD remains at the starting checkpoint.

## Native Windows acceptance

1. Open the existing plan through normal application controls and use the Florida Basic Results Summary. Apply `SPOUSE_DIES` in 2033 under each inheritance election. Confirm that the reported empty deceased retirement inventory runs, that the Primary's original positions retain their lineage, and that Results Summary shows only actual survivor RMD and conversion activity. If the inventory now contains a spouse-owned retirement occurrence from a later edit, record that as a distinct test case.
2. Apply `PRIMARY_DIES` in 2040 under each election. If refused, record the type named in the modal, the election and the mode without sharing account identifiers, balances or private files. A positive Roth or unsupported mixed-family retirement position requires separately scoped succession certification before admission.
3. Compare against the accepted no-death baseline. Verify that Save/Open and frozen history retain the election, original positions and applied scheduling policy. If a refusal occurs, verify the last successful projection remains available.
4. Complete native acceptance before authorizing any further R4 phase.
