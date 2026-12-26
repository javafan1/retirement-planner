# TAX-CONFIG-B2-EST-RESTORE-4 · Social Security integration

**26 December 2026 · Certified checkpoint `aledrix-tax-config-b2-est-restore-4-certified`.** Independent ESTIMATOR with NIIT OFF (T03) supports positive retirement, spousal and survivor benefits within the [certified account scope](TAX-CONFIG-B2-EST-RESTORE-3-REMAINING-ACCOUNTS-AND-FUNDING.md). Certification includes the seven permanent refusal-to-calculation transitions listed below. The owner confirmed all three [native Windows checks](TAX-CONFIG-B2-EST-RESTORE-4-NATIVE-WINDOWS-ACCEPTANCE.md) passed. Estimator-wide certification is open.

[Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#independent-state-routing-and-estimator-coverage-b2-d-and-est-restore-1) · [Restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) · [Project roadmap](Roadmap.md)

## Entry and reuse audit

At entry, HEAD on main, origin/main, live remote main and both peeled EST-RESTORE-3 tags matched `0589f46a6e97efac17aabd29c936e159e44de761`. Local and remote annotated tag objects matched `054e2a92e16602b5c4a0d5b908c8fc427b6cbbbf`. The three entry streams matched the prior report. The [restriction inventory](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) identifies C29 and the [previous implementation](TAX-CONFIG-B2-EST-RESTORE-3-REMAINING-ACCOUNTS-AND-FUNDING.md#permanent-comparison) identified one further case behind C28.

- **Reused.** Results Recalculate uses frozen independent V4 inputs. ProjectionEngine obtains annual household selections from SocialSecurityProjectionIncomeProvider. Its existing single, monthly couple and compatibility paths remain intact. TaxIncomeCalculator attaches each selected payment to the actual recipient. Guaranteed income uses that same gross benefit. The existing federal calculator calls SocialSecurityTaxCalculator with the year's filing status and rules. BasicStateTaxIncome reconciles gross receipts and classifies the federal taxable amount. BasicStateTaxEstimator applies the reviewed percentage to that amount.
- **Extended.** The explicit independent route now reaches AnnualStateTaxPolicy.Estimated with its route identity. BasicEstimatedTaxFundingCover accepts the selected result for T03 and checks gross agreement. Legacy and unbound calls retain the zero-benefit boundary. The editor help explains the percentage. No raw Basic or Advanced field selects financial behavior for independent T03.
- **Already sufficient.** Each trial starts from the same pre-funding portfolio, allocates the requested debit, appends actual receipts and recalculates federal and state liabilities. No taxable benefit is cached. A Medicare premium change reruns annual settlement from opening balances. The final premium is charged once. Existing V4/schema 21 represents all receipts, tax evidence, saved roles and replay. No new benefit formula, solver, projection authority, schema, tax rule or historical migration was needed.
- **Missing before this phase.** The legacy refusal prevented independent funding despite available pricing. The missing evidence concerned minimum cents, cash and recipient reconciliation, Medicare retries and saved roles. The checks below address those gaps.

## Funding and household evidence

For a fixed premium and gross benefit, each additional ordered draw leaves cumulative pretax withdrawals unchanged or increases them. The federal taxable benefit is nondecreasing through both thresholds and its cap. Nonnegative inclusions, the deduction floor and state rounding preserve that ordering. Every debit below the next required payment less available cash still fails at the current liability. The existing solver therefore retains its lower bound, independently reprices the covering and adjacent lower cent, and keeps its capacity, allocation and 100-trial guards. This argument does not require a constant marginal rate. Medicare uses the existing outer retry and convergence guards.

| Scenario | Evidence |
|---|---|
| Federal tiers | $18,000 gross with $10,000, $16,000, $24,999 and $37,000 pretax before funding covers zero, entry into the 50% tier, crossing into the 85% tier and the $15,300 cap. Both neighboring debits use their own taxable amounts. State inclusion tested at 0%, 50% and 100%. |
| Minimum and source change | At $16,000 and 4% state tax with zero benefit inclusion, $777.78 covers and $777.77 fails. With $777.775 IRA capacity left, the final $0.005 comes from Brokerage. Federal taxable benefits are $388.8875 versus $388.885 one cent lower. Unknown gains remain unclassified. A mismatched selected total refuses. |
| Medicare and shortage | $94,000 spending and $18,000 benefits reach the cap. The tax draw takes MAGI across $109,000 and raises annual premiums. Exactly the final withdrawal capacity succeeds. One cent less refuses tax funding. Zero capacity fails ordinary allocation. |
| Single saved plan | Changing 100% inclusion to zero leaves gross at $18,000. Taxable benefits move from $7,676.6795 to $7,299.628 and tax debits from $3,737.27 to $3,293.68. The change in federal tax follows actual pretax funding. |
| Both deaths | $27,000 includes $4,200 spousal excess. Either survivor receives $18,000 from 2029. Medicare participants fall from two to one. Joint filing through 2029 gives $3,446.15 taxable benefits and $113.845 federal tax. Single in 2030 gives $11,552.85375 and $3,202.03945. Separate cases combine a survivor pension and benefits in each direction. |
| All 18 executable types | Each individually supplies spending and tax alongside pension and benefits. Mixed single and married portfolios exercise both orders, both individual owners, joint liquid assets and ordinary RMDs from prior projected balances. Both-owner minima and zero state benefit inclusion reconcile. Original Roth remains qualified. Brokerage cash retains unknown gain treatment. |
| Conservation | Annual checks reconcile beginning assets, growth, guaranteed receipts, spending, Medicare and tax to ending wealth. $15,565.20 retained from benefits funds later spending, leaving $1,130.40 retained and the $500,000 IRA untouched. |
| Lifecycle | Single and both survivor examples change only inclusion, then exercise Recalculate, Save, Save As, baseline, plan replacement, Open, restored annual evidence, both Swaps, Yearly Details and Results View PDF and Save PDF. Additional stale and cancelled work preserves accepted history. The owner verified native Close/Open, both Swaps and both PDF actions on the edited single plan. |

## Permanent comparison

TaxCompatibilityTest passed 3,095 attempts covering 3,063 distinct scenarios. The 3,051 primary rows moved from 1,608 calculations and 1,443 expected refusals to **1,615 calculations and 1,436 expected refusals**. The 32 aliases and 12 supplements remain unchanged. Exact-family count is 1,625 including supplements. All seven changed IDs have prefix `I03-MI-` and retain V4, schema 21 and `INDEPENDENT_ESTIMATOR_NIIT_OFF_V1`.

- C29 independent rows are `singlePensionSS`, `singleSS`, `singleRmdSS`, `singleSurplusGrow`, `singleSurplus` and `singleRmdPensionSS`.
- `singleSurplusGrowBroker` reached the same funding refusal after C28. Reversal restores that refusal first and then the historical Brokerage restriction.

Line comparison showed exactly those seven changes in each stream. The permanent register is untouched. All earlier reconstructions passed. No legacy, T01, T02, T04, T05 or T06 row changed. Government rules remain `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`.

| SHA-256 | EST-RESTORE-3 entry and reconstructed | EST-RESTORE-4 live |
|---|---|---|
| Financial | `24ac8227994ab78171353d45656c6bd89bfba55f3bb0f10834e360c846863f6c` | `534008ec0d82aca2e6aa7e287486f386b591f456f52a1f4917e93231d0972633` |
| Policy | `12a67eaa6e226ef5c51ab169bf398db6892fc16624761f0af0b76e590e8bb488` | `ed32feef83190ccc410fa7d8ec8f70853256870161f8ca872f9c66854937a2b6` |
| Capability | `dfcab5d88efb9e3013f0255d912cbeabd59aadb79bd31cbe4e51b0a68f16f4b7` | `43de236b8c71d7588f6f84a9a7e19c45f8e9b384a847a5bd4624c431b9a27129` |

## Verification

Windows, Temurin 25.0.4.1, IntelliJ Maven and project-local cache. **401 distinct focused JUnit invocations across 16 classes passed across the runs below**, plus the permanent comparison. No skips in these runs.

- Before production edits the single and both death cases reproduced the funding refusal. The 36-case account run and subsequent 79-case run exposed new fixture expectations. January 1 births require the existing claiming-date convention. Funded death-year income exceeds the joint deduction. Corrected the fixture and asserted the funded value. The latter run supplied 40 passing cover tests.
- Five targeted household and PDF checks passed. The broader 360-case selection passed 359. The old married RMD plus Social Security refusal directly conflicted with this approved transition. The other filing, conversion and conditional refusals remain. Added a separate positive check with both actual RMD owners and a legacy control.
- The first comparison reached the old live fingerprint after all historical assertions. Reviewed the seven changes in each file before pinning the new live values. The final comparison passed, as did the original restriction check and both filing rechecks. A new test attempted to change the legacy field on an independent plan. The model correctly blocked it. Using a separate L02 fixture resolved the test and its focused rerun passed. No financial rules were changed for assertions. Counts replace overlaps and include the new married case once.

The following selectors reproduce final coverage. The PDF benefit method alone creates the three synthetic Windows examples.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'EstimatorAccountsTest,MarriedEstimatorTest,BasicStateTaxEstimatorTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,SocialSecurityTaxCalculatorTest,SocialSecurityProjectionIncomeProviderTest,MedicareSettlementTest,MedicareSettlementHistoryTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,BasicStateTaxEstimatorPaneTest,EstimatorRestorationTest,EstimatorDesktopTest,ProjectionPdfExportTest#estimatorBenefitHistoryAndResultsPdf+estimatorAccountHistoryAndResultsPdf+marriedEstimatorHistoryAndResultsPdf,BasicEstimatedTaxFundingCoverTest'
& $maven $repo "-Dtest=$focused" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

**Reuse and residual risk.** [G2D](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) and EST-RESTORE-1 through -3 retain evidence for unchanged rules, allocation, benefit computation, opening RMDs, qualified products, NIIT controls, residence review and earlier native workflows. The change is limited to estimator admission and propagation. The permanent comparison found no cross-route changes. Full 7,000+ bounded regression remains deferred to consolidated estimator certification. G2D's 35 inherited skips and two excluded StateTaxPerformanceAuditTest failures remain historical and uncleared. This checkpoint reuses the 401 passing focused invocations and 3,095 passing permanent attempts without rerunning tests. Native sign-off covers only the three recorded workflows. Exhaustive product, jurisdiction and mortality combinations and analyzer certification remain outside this scope.

## Remaining restrictions and next decision

No prior success was removed. The reviewed evidence establishes no prior independent T03 success for the remaining blocked shapes. Earlier history beyond these inventories is unknown. The following require separate decisions before broader certification.

1. **Recommend EST-RESTORE-5 for ordinary taxable conditional income.** Combine recurring and lump-sum receipts when common trigger, date, actual recipient, identity, taxable amount, funding and replay checks work for both. Include Social Security feedback and both deaths. Keep life principal, annuity basis and contractual premiums separate until their excluded and taxable amounts and payments reconcile.
2. Test fixed conversions before combining coverage with bracket targets. Actual same-owner execution, RMD order, shortfalls and funded Social Security must hold for every trial. Active conversions remain excluded.
3. Exposed retirement succession requires death-year and later successor ownership, minimums and debit authority. Traditional Owner and Beneficiary can share death-year evidence. Keep their later minima distinct. Employer rollovers, Roth succession and standalone inherited IRA payouts require their own chronology.
4. T04 needs NIIT-aware repricing and retained evidence. Detailed state calculators, independent choice UI, analyzer and saved-result associations remain separate. No earnings-test enhancement, investment income, basis, step-up or gain model was added. Ordinary owner access assumes availability. Actual restrictions and early penalties remain outside the model. No next phase was started.

## Changed files

- Under `src/main/java/com/daviddunn/retirementplanner/` — `domain/projection/AnnualStateTaxPolicy.java`, `domain/projection/ProjectionEngine.java`, `domain/tax/BasicEstimatedTaxFundingCover.java`, `ui/views/BasicStateTaxEstimatorPane.java`.
- Under `src/test/java/com/daviddunn/retirementplanner/` — `domain/projection/EstimatorAccountsTest.java`, `domain/projection/MarriedEstimatorTest.java`, `domain/tax/BasicEstimatedTaxFundingCoverTest.java`, `ui/charts/ProjectionPdfExportTest.java`, `ui/controller/ApprovedAdmissions.java`, `ui/controller/CapabilityComparison.java`, `ui/controller/EstimatorRestorationTest.java`, `ui/controller/TaxCompatibilityTest.java`.
- Under `docs/` — `TAX-CONFIG-B2-EST-RESTORE-4-SOCIAL-SECURITY-INTEGRATION.md`, `TAX-CONFIG-B2-EST-RESTORE-4-NATIVE-WINDOWS-ACCEPTANCE.md`, `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md`, `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv` (22 StateApplicability cells only).
