# STATE-EST-B5-B2A · Fractional funding and exact ledger

## Scope and preflight

The Basic covering helper now accepts exact nonnegative fractional balances, preserves exact allocations from the existing withdrawal allocator, and searches only cent-denominated aggregate debits. Federal accrual, state-tax rounding, legacy financial routes, and accepted schema-21 publication retain their predecessor behavior. Certification is through the direct harness.

Local `main`, HEAD, `origin/main` and the peeled B1–B4 tag resolved to `23a3c6eea1866b65139be558b1711817adc2b2dd`. The B0 tag peeled to `4a80b46ded1cb56042776ad164b809498421076d`. B5-A, B5-B1 and the B5-B2 stop report were present in the worktree. The index was empty.

Initial inventory:

```text
 M AGENTS.md
 M src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
 M src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java
 M src/main/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotComponents.java
 M src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java
?? src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java
```

## Covering proof

`BasicEstimatedTaxFundingCover.solve` still uses `WithdrawalStrategyFactory` and `ProjectedWithdrawalAllocator.allocateTaxFundingWithdrawal`. Let a fixed source have exact capacity (b_i) and let (p_i) be the sum of the exact capacities preceding it, including retained cash at the front. Its draw at aggregate debit (d) is `min(b_i, max(0, d - p_i))`. Each draw is continuous and nondecreasing even at a fractional source boundary. The sum of fully pretax draws is nondecreasing. Cash and caller-qualified Roth draws contribute zero taxable income. The existing admitted federal bracket products and B4 inclusion, deduction floor and rounding therefore give a nondecreasing liability. The coverage margin can decrease at a rounding jump, so the proof uses liability monotonicity alone.

For exact accrued liability `L(d)` and separately available exact household cash `H`, the candidate covers when `H + d >= ceilCent(L(d))`. For an uncovered candidate the next lower bound is `ceilCent(ceilCent(L(d)) - H)`. Every feasible cent between the current candidate and that bound fails against the current threshold, and liability can only stay level or increase there. Starting from zero proves minimality over the admitted cent grid. A bound above exact total capacity proves insufficient funds. The first covering debit and its predecessor are independently allocated and repriced, with the 100-trial limit intact.

The helper compares executed allocation and the portfolio balance delta to the requested aggregate debit. It builds typed funding receipts from the actual draws, adds only actual pretax funding to federal taxable distributions, and passes that same federal result and income to `BasicEstimatedStateTaxSettlement.price`. B4 source identity and AGI reconciliation remain authoritative. Precision bounds still apply. The request treats household cash and portfolio balances as disjoint inputs. Live integration must prove this partition upstream.

Household settlement uses the exact accrued liability. `HouseholdCashSettlement.settleMinimumSufficient` attributes exact excess to retained household cash. The next direct-harness step feeds that balance back to the existing allocator. These fractions are internal planning values.

## Direct harness results

| Evidence | Year one | Year two |
| --- | ---: | ---: |
| Spending | $40,000.00 | $40,000.00 |
| Retained cash applied to spending | $0 | $0.0028 |
| IRA spending debit | $40,000.00 | $39,999.9972 |
| Post-spending IRA balance | $60,000.00 | $14,976.1928 |
| Minimum covering debit | $5,023.81 | $5,023.81 |
| Federal AGI | $45,023.81 | $45,023.8072 |
| Exact federal tax | $3,222.8572 | $3,222.856864 |
| Rounded Basic state tax | $1,800.95 | $1,800.95 |
| Exact combined liability | $5,023.8072 | $5,023.806864 |
| Liability at the uncovered $5,023.80 debit | $5,023.8060 | $5,023.805664 |
| Closing IRA | $54,976.19 | $9,952.3828 |
| Retained exact excess | $0.0028 | $0.003136 |

The second test year pins the same deduction and brackets as the original oracle in a matching annual rule object. With debit `d`, year-two AGI is `39999.9972 + d`. The bracket gives federal tax `1240 + 0.12 × (AGI - 28500)`, and Basic state tax is `roundHalfUp(0.04 × AGI, 2)`. The exact two-year closing assets, tax liabilities and spending sum to $100,000. A separate no-spending, no-income step retains the $0.0028 untouched. In a tax-funding step with that same carry available, exactly $0.0028 is allocated as nontaxable cash and $5,023.8072 as taxable IRA funding.

The prior $1,666.67 state-only and $1,600 cash-funded oracles still run. Checking, Savings and Taxable Other fund $1,000.0028 ahead of $3,833.3272 in pretax withdrawals. Two fractional IRA balances provide $2,000.0038 before qualified Roth funding supplies $2,540.0062. The latter adds zero taxable income. Boundary tests cover retained balances below, at and above a cent, zero and one-cent aggregate debits, a state-tax rounding jump, and prior federal deduction/bracket and state deduction vectors. Insufficient exact capacity, unqualified Roth, unclassified brokerage, invalid decimal precision and the iteration limit all refuse.

## Preservation and verification

The initial direct run passed 33 cases, and the final focused run passed **1,017** cases with **0 failures, 0 errors, 0 skips**, Maven exit **0**. The final run includes 34 covering-debit cases, all 31 B0 cases, and the B5-A retained contract and history suites. The focused selector was:

```text
BasicStateTaxReferenceReaderTest,BasicStateTaxReferencePaneTest,BasicStateTaxEstimatorConfigurationTest,BasicStateTaxEstimatorPaneTest,InputTooltipTest,AssumptionsViewTest,AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,FederalOnlyExecutionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest,BasicStateTaxProductionCatalogTest,BasicStateTaxEstimatorTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,*RothConversionBracketFill*Test,ArkansasHistoryUiTest,BasicEstimatedTaxFundingCoverTest
```

The bounded run passed **6,570** cases with **0 failures, 0 errors, 35 skips**, Maven exit **0**. It ran 6,605 cases in 11 minutes 16 seconds.

Both runs used IntelliJ's bundled Maven in offline mode and the workspace-local dependency repository. The bounded selector checksum is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The same approved exclusions apply. Advanced, both OFF profiles, legacy detailed Basic history, B4 pricing, and B5-A annual evidence are exercised by the predecessor suites. Both B0 fixture hashes and the production catalog hash matched. The protected report hashes and the user-owned AGENTS.md hash matched the prior preflight evidence. Tracked and untracked whitespace checks passed.

## Changed paths and next gate

- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java`
- `PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md`

The existing admission boundaries still exclude positive gross Social Security, NIIT, unclassified positive brokerage balances and unqualified Roth funding. B5-B2 resumption must certify the live source and qualification boundaries and prove matching final cash and funding allocations, full independent economic replay, and canonical publication and history. Full live Basic/ON and schema-21 economic replay remain pending. Native financial acceptance belongs to that later live phase. Resume B5-B2 only with explicit authorization.
