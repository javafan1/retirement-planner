# STATE-EST-B5-B1 · Basic covering debit and legacy history

## Summary and preflight

The Basic-only covering component prices actual allocated cent debits and proves funding sufficiency and minimality over its admitted account sequence. The direct test harness uses the existing allocator, federal tax calculation and B4 estimator. Production projection dispatch, ordinary tax funding, state and federal tax formulas and the schema-21 complete-snapshot publication gate retain their existing behavior.

Local branch `main`, HEAD, `origin/main` and the peeled annotated `state-est-b1-b4-certified` tag resolved to `23a3c6eea1866b65139be558b1711817adc2b2dd`. Annotated `state-est-b0-certified` peeled to `4a80b46ded1cb56042776ad164b809498421076d`. The initial index was empty. These were local Git checks. The B5-B stopped report was the source for the earlier failed execution. Its experimental changes were already withdrawn.

### Initial worktree

Tracked modifications reported by `git status` at entry:

- `AGENTS.md`
- `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java` (empty content diff)
- `src/main/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotComponents.java` (empty content diff)
- `src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java`

Untracked at entry:

- `PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md`
- `PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md`
- `PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md`
- `PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java`

Protected file SHA-256 values:

| File | SHA-256 |
| --- | --- |
| AGENTS.md | `D1CE5A0DC83981AC4A97ECEB77167C982543258F07F952AFC828E6905C84F8F7` |
| Architecture report | `3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63` |
| B5 audit | `4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73` |
| B5-A report | `4BF4AD46D3F8273A7C4E8F93D1556FF285F2C51CE9786A7E01C56C7DCD838C25` |
| B5-B stopped report | `E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54` |
| B0 Michigan Basic resource | `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5` |
| B0 Michigan Advanced resource | `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` |

## Allocation, pricing and coverage

`TaxFundingCalculator.calculate` builds the candidate withdrawal breakdown, attaches annual typed receipts, prices federal and detailed state tax, subtracts available household cash, and iterates with its existing 100-trial budget and $0.01 tolerance. It reconstructs the federal and state passes on final repricing. `ProjectionEngine` owns annual spending, execution, cash settlement and result construction. The B5-B experiment found that equality-style fixed-point convergence does not guarantee coverage with mixed-precision liabilities.

`BasicEstimatedTaxFundingCover.solve` is a dedicated funding seam with no live caller. The request contains the post-obligation eligible portfolio, existing household cash, fixed strategy, matching projected federal rules, typed pre-funding income, accepted Basic assumptions, residence and B4 annual context. The caller supplies authorized funding balances and qualifies Roth sources. The request uses the existing owner-accessible account model and introduces no age or plan-access gates.

Each candidate runs through `ProjectedWithdrawalAllocator.allocateTaxFundingWithdrawal` and an unchanged `WithdrawalStrategyFactory` strategy. The allocator uses retained household assets first and then the configured fixed account sequence. The aggregate portfolio debit must match the executed withdrawal breakdown and requested amount. The component appends the actual annual attributed funding receipts to the fixed receipts and adds only actual tax-deferred withdrawals to the federal pretax total. `FederalTaxCalculator.calculate` prices that immutable `TaxIncome`. `BasicEstimatedStateTaxSettlement.price` uses precisely those two objects and retains B4's source and AGI reconciliation.

Federal bracket products and B4 rounding keep their respective precision. The Basic-only cover threshold is the ceiling to cents of the combined exact accrued liability. Eligible balances and preavailable household cash are restricted to cent-denominated amounts. With that domain, a cent-denominated payment covers the ceiling exactly when it covers the unrounded combined liability. The exact liability remains in evidence. Any excess over it remains available to `HouseholdCashSettlement.settleMinimumSufficient` as retained household cash. The primary ledger test asserts exact sources and uses, including the $0.0028 residual. Calculated liability, required payment capacity, actual debits and surplus remain distinct.

### Minimum proof and refusals

Along the fixed-priority allocation prefix, increasing the candidate cannot decrease taxable pretax withdrawals. Every admitted dollar is either fully pretax or verified nontaxable cash or qualified Roth. The fixed source receipts therefore leave ordinary taxable income nondecreasing. The existing nonnegative federal bracket products, the B4 pretax inclusion and rate, the taxable-base floor and B4 cent rounding preserve nondecreasing *liability*. The proof allows a one-cent state-tax jump alongside a federal fractional-cent increase, which can decrease the *coverage margin* locally.

Start at zero. When a candidate fails, jump to its repriced cent settlement threshold minus existing cash. Every earlier cent from the current candidate up to the next one is insufficient against the current liability alone, and a later candidate in that interval can only retain or increase that liability. Inductively the first covering debit is globally minimal over the admitted prefix. Reallocate and reprice it and its immediately lower feasible cent independently. Refuse if either coverage or the lower-cent failure cannot be verified. Proving that the next lower bound exceeds total eligible funds permits early refusal. The helper stops at 100 trials and refuses if no proof has completed. Existing legacy tolerances and iteration behavior retain their original implementation.

Fractional or negative funding balances, duplicated account identities, unmatched rule years, positive gross Social Security, NIIT, existing tax-funding rows and unclassified positive brokerage balances are outside the proof. Positive Roth capacity requires caller-provided qualification. Applicable B4 typed-evidence refusals propagate. No estimate retags unidentified receipts or recomputes a federal eligibility rule. A deliberately unsatisfiable synthetic pricing shape exercises the iteration-limit refusal, while an exhausted ordinary IRA exercises the insufficient-funds refusal.

## Independent direct-harness oracles

| Case | Independent expected result |
| --- | --- |
| Coupled federal and state feedback, $40,000 spending from a $100,000 IRA | Final debit $5,023.81. AGI $45,023.81. Federal taxable income $28,923.81. Federal tax $3,222.8572. State tax $1,800.95. Combined accrued liability $5,023.8072. Closing IRA $54,976.19. |
| Adjacent cent in the same real fixture | $5,023.80 debit. Accrued liability $5,023.8060. Insufficient coverage. |
| State-only mathematical oracle | Synthetic federal deduction offsets federal income. The unrounded fixed point is $1,666.666… at 4%. $1,666.67 covers, $1,666.66 fails, and final taxable distributions are $41,666.67. |
| Cash-funded oracle | $40,000 taxable IRA spending plus $2,620 federal and $1,600 state tax. A $4,220 debit leaves cash $5,780 and IRA $0. Checking, Savings and Taxable Other variants preserve the same result. |
| Qualified Roth funding | A qualified Roth debit of $4,220 leaves $5,780 Roth and adds $0 to federal or Basic state taxable income. |
| Cash-first partial funding | $1,000 cash plus $3,833.33 IRA. Final pretax income $43,833.33, federal liability $3,079.9996, state $1,753.33, closing IRA $56,166.67 and cash $0. The lower cent fails. |
| Pretax-to-pretax-to-qualified Roth | Two IRA debits of $1,000 each, followed by $2,540 Roth. Federal tax $2,860, state tax $1,680, closing Roth $7,460. |
| Opening RMD and executed conversion | A $5,000 recognized opening RMD and $35,000 already executed conversion plus actual tax funding yield category D $10,023.81 and C $35,000. Closing IRA $54,976.19 and Roth $35,000. The retained annual source validator reconciles the same-pass evidence. |

The coupled oracle uses the repository's 2026 fixture values. With extra taxable debit `d`, federal tax is `1240 + 0.12 × (40000 + d − 16100 − 12400)` in the admitted bracket. B4 prices state tax independently at 4% with cent rounding. The tests separately exercise just below, at and just above the standard deduction and 10% bracket edge, plus the B4 half-cent and full-deduction boundaries. Repeated runs preserve the input portfolio and federal/state evidence.

## Legacy fixture isolation

`AdvancedStatePreservationBaselineTest` uses the existing immutable Michigan Basic resource for its Basic Save As and reopened result. Its Advanced branch retains its existing producer. Save As rebinds the owner while the input digest, annual rows, source identity, financial mode, Michigan eligibility and numerical assertions remain exact. The Basic snapshot restores with absent estimator settings.

`BasicStateTaxEstimatorConfigurationTest` sources its Save, Save As and fresh-open lifecycle from the same B0 snapshot. Creating a proposed estimated envelope from those missing settings refuses, while the legacy annual detailed calculation restores. The swap test needs a second residence, so the test-only `LegacyDetailedStateHistoryFixture` freezes a Florida result through the existing historical engine and uses canonical provenance, component storage and controller Open. It saves and swaps both directions, checking annual rows, digests, Basic mode, detailed settlement identity and the preserved plan-owned assumptions and residence mismatch. The test waits for the existing historical-copy completion before Swap. No B0 resource is regenerated and no production fixture entry point is introduced.

## Verification and gate

The final focused run passed **1,005** tests with **0 failures, 0 errors, 0 skips** and Maven exit **0**. This includes 22 covering-debit cases, all 31 B0 preservation cases, all 27 B1 configuration cases and the B4 and B5-A contracts. The focused selector was:

```text
BasicStateTaxReferenceReaderTest,BasicStateTaxReferencePaneTest,BasicStateTaxEstimatorConfigurationTest,BasicStateTaxEstimatorPaneTest,InputTooltipTest,AssumptionsViewTest,AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,FederalOnlyExecutionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest,BasicStateTaxProductionCatalogTest,BasicStateTaxEstimatorTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,*RothConversionBracketFill*Test,ArkansasHistoryUiTest,BasicEstimatedTaxFundingCoverTest
```

The bounded run passed **6,558** tests, with **0 failures, 0 errors, 35 skips** and Maven exit **0**. It ran 6,593 cases in 10 minutes 22 seconds.

Both suites use IntelliJ's bundled Maven in offline mode with the workspace-local Maven repository. The bounded selector is `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its established benchmark, performance, capacity, selected longevity and distribution, and measurement exclusions apply without changes.

Earlier verification attempts exposed an ambiguous test import, missing historical fixture provenance, an expected Save As owner rebind, inconsistent synthetic household cash inputs and the asynchronous snapshot-copy gate. These were corrected in the direct harness and fixture setup. The initial compilation and intermediate test runs exited 1. The certified focused result above is from the corrected implementation.

Production dispatch, federal and Advanced pricing, legacy detailed Basic/ON history, both OFF profiles, analyzer admission, result labels and B5-A persistence sources were outside the phase diff. The B0 resource and B3 catalog hashes matched their certified values. Git whitespace checks covered tracked and untracked files. The index remained empty.

### Exact phase files

- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java`
- `PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md`

B5-B2 must connect the frozen, detached Basic/ON run context to the allocator and return exact excess to the household ledger, with proof that household cash and eligible account capacity are disjoint. It must establish production source admission, final balance and receipt reconciliation, full independent economic replay, canonical publication, and durable Save/Open/Swap under the historical executable policy. The caller must prove qualification and funding-pool consistency before entering this helper. Fractional eligible balances need a separately justified allocation contract before admission. Bracket fill, specialized survivor evidence and unsupported taxable investments are outside this phase.

Headless numerical certification. Native Basic estimated projection acceptance is deferred to B5-B2. Live Basic/ON routing and publication require the next explicit authorization.
