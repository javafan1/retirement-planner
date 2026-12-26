# TAX-CONFIG-B2-EST-RESTORE-3 · Remaining accounts and funding

**26 December 2026 · Certified T03 accounts and funding.** Independent ESTIMATOR / NIIT OFF (T03) now supports all 18 ordinary account types for single and married households without exposed retirement succession. Eight C28 refusals became permanent admissions. The owner confirmed all three [native Windows checks](TAX-CONFIG-B2-EST-RESTORE-3-NATIVE-WINDOWS-ACCEPTANCE.md) passed. Tag `aledrix-tax-config-b2-est-restore-3-certified`. Estimator-wide certification remains open.

[Capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#independent-state-routing-and-estimator-coverage-b2-d-and-est-restore-1) · [Restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) · [Project roadmap](Roadmap.md)

## Entry and reuse audit

HEAD, main, origin/main, live remote main and both peeled `aledrix-tax-config-b2-est-restore-2-certified` tags matched `64eb9e76a06c4ff3316386c42205e118d1531870`. Both annotated tag objects were `3472bd2abca285ac5eaef4735d5ee31dafe00876`. The entry streams matched all three [EST-RESTORE-2](TAX-CONFIG-B2-EST-RESTORE-2-MARRIED-HOUSEHOLD-ESTIMATOR.md) hashes. AGENTS.md already contained a local incremental testing section. The new edits preserve it and reconcile earlier full-suite directions. Unrelated reports, patches and the spreadsheet lock were left alone.

The [C28 inventory](../TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv), [B2-D controls](../TAX-CONFIG-B2-D-INDEPENDENT-STATE-TAX-ROUTING-AND-CAPABILITY-EXPANSION.md), [federal gate](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) and the first two estimator reports establish the boundary. Both new mixed-order tests reproduced the account refusal before implementation.

| Finding | Implementation |
|---|---|
| Reusable | Results Recalculate uses controller readiness, frozen independent V4 inputs and `projectIndependentEstimated`. The ordinary federal product flag admits specialists independent of the legacy field. Household references, filing, authorized owner, no exposed retirement succession, designated Roth chronology and opening checks still apply. |
| Reusable | Opening and projected RMD services, IRA allocation, separate employer debits, taxable survivorship, pensions, retained cash, portfolio ordering, federal pricing, state arithmetic, Medicare retries and minimum-cent settlement already support the required calculations. No formula or additional engine was needed. |
| Extended | The account gate distinguishes explicit T03 from V3. Only V3 retains the earlier B2-D ordering, mix and opening-data restrictions. For V4 the annual policy binds original Roth IRA and designated Roth identities to the existing qualified set and captures original Brokerage identities. Raw absent, Basic and Advanced fields do not select the independent worker. |
| Extended | The cover checks original Brokerage identities for spending even if depleted and for positive funding capacity. The shared bounded receipt check requires a positive ordinary spending or tax debit with an owner, no destination and unknown taxable gain. The classifier retains the debit outside taxable categories and still reconciles AGI. The unbound cover refuses Brokerage. Cash and qualified Roth continue to have explicit zero taxable amounts. |
| Extended | The accepted snapshot adds the Brokerage exclusion to existing reporting, including single-person Yearly Details. The V4 inputs, schema 21, deterministic replay, ledger, PDF actions and persistence formats are reused. No new financial event, annual schema, saved-plan field, independent policy selector or pricing authority. |
| Still missing | Positive Social Security in the estimator cover, other excluded receipts and conversions, exposed succession and T04 need separate integration. Brokerage cost basis and investment-income classification are separate roadmap work. |

**Brokerage decision.** No new policy is needed. The existing bounded model omits unmodeled investment income and gains. Brokerage proceeds supply cash without increasing modeled AGI, the state base or MAGI. Economic growth still changes balances. A larger ordered debit can exhaust Brokerage and reach pretax sources. The same trial allocation and repricing therefore remain necessary. No gain percentage, zero basis, tax-free gain conclusion, step-up, or NIIT calculation is inferred. Actual taxes and Medicare can differ. Owner accessibility is a planning assumption. Actual plan restrictions, early penalties, nonqualified Roth treatment and qualification clocks are outside the model.

## Financial evidence

| Scenario | Observed or asserted result |
|---|---|
| Products and owners | All 18 single products, both inherited refusals and 43 valid married forms (11 individual products × two owners and seven liquid products × three owners). All 18 coexist in each household under both orders and all three raw fields. Original balances stay unchanged. Each added product pays tax on $72,000 pension income. Pretax payers draw $684.48 and raise AGI to $72,684.48. Roth and Brokerage pay $504.80 with AGI still $72,000. |
| Both funding orders | $30,000 spending plus $2,434.80 Medicare. Tax Deferred First exhausts SEP on spending. Taxable First uses $1,000 Money Market and $1,500 Brokerage first and finishes SEP during tax funding. Both yield $32,434.80 AGI, $1,712.176 federal, $1,378.48 state, $3,090.66 funding, a $590.66 qualified Roth 403(b) debit and $0.004 retained. One cent less total capacity refuses. |
| Minimum debit | In the independent cover fixture $40,000 pretax gives $2,620 federal and $1,600 state. Brokerage supplies $2,000.001 and qualified Roth $2,219.999. $4,219.99 fails after repricing and $4,220 covers. An identical-looking different Brokerage account cannot supply authority. The established all-pretax $5,023.81 anchor also passes. |
| Opening and later RMDs | July 2026, two age-76 owners. $60,000 annual, $20,000 already paid, $40,000 in-period and $2,550 estimated tax. SEP pays $16,000 for the primary IRA pool including Rollover. Spouse SIMPLE pays $8,000. Traditional 403(b) and governmental 457(b) each pay $8,000. The 401(k) was fully satisfied. A $1 employer shortage remains ACCOUNT_RMD despite other liquidity. Missing history refuses. Later minima use projected balances. Original Roth accounts have no owner minimum. |
| Ownership and death | Both directions preserve survivor pensions, filing transition and coverage. Joint Brokerage pays after death with the surviving recipient and original joint identity. A deceased-owned Brokerage also passes to the survivor. A deceased-owned Roth 401(k) with $1 or a Traditional IRA with opening exposure alone still refuses. No inherited withdrawal is inferred. |
| Cash, tax and Medicare | Each tested year reconciles beginning wealth plus growth and guaranteed income less ordinary expenses, Medicare and taxes to ending wealth. A $10,000 retained surplus earns $400 and supplies $10,400 before account spending. A later pretax debit excludes $0.0032 of retained principal. A $90,000 spending case crosses $109,000 MAGI through funded 457(b) withdrawals and reprices Medicare. Ordinary allocation, employer minimum and tax-cover shortages remain separate. |
| History and presentation | Recalculate, drafts, cancellation and stale work retain the previous controls. Production Save, Save As, plan replacement and Open, deterministic replay, both Swaps and ledger comparison cover added spouse and joint products and both Brokerage survivor directions. The mixed single and opening married fixtures reopen each role and exercise Yearly Details, View PDF and Save PDF. With a $10,000 deduction their estimates change to $953.48 and $2,125. Automated plan replacement clears the active plan before reopening. The owner confirmed native close and reopen, both Swaps and both PDF actions for the mixed plan. |

## Permanent comparison

All 3,095 attempts passed (3,051 primary rows, 32 aliases and 12 supplements, 3,063 distinct). Primary results move from 1,600 to 1,608 calculations and 1,451 to 1,443 expected refusals. The eight C28 admissions use V4, schema 21 and the existing independent estimator stamp. The following IDs share the prefix `I03-MI-`.

- `singleRoth`, `singleBroker`, `singleRmdBroker`, `singleBrokerGrow`.
- `product-ROTH_IRA-PRIMARY`, `product-ROTH_401K-PRIMARY`, `product-BROKERAGE-PRIMARY`, `product-SEP_IRA-PRIMARY`.

`I03-MI-singleSurplusGrowBroker` now reaches the positive Social Security refusal. Its admission still fails. Exact line comparison found nine financial and nine capability differences and eight policy differences, all accounted for above. The register is unchanged. Reversing those named differences reproduces the three EST-RESTORE-2 streams before all earlier historical checks. The new stream hashes were added after this review and checked against the generated files with Get-FileHash. No second characterization run was needed.

| SHA-256 | EST-RESTORE-2 reconstructed | EST-RESTORE-3 live |
|---|---|---|
| Financial | `be4239062ea3d80c76bcba01904901c784e874dd77c3768428d235a732f6b3b5` | `24ac8227994ab78171353d45656c6bd89bfba55f3bb0f10834e360c846863f6c` |
| Policy | `2712ddad3f03156d27ee41bbf7437870052503494ac068113aa59a5b7342da01` | `12a67eaa6e226ef5c51ab169bf398db6892fc16624761f0af0b76e590e8bb488` |
| Capability | `dee87836a46caf9f3e640e77bfa2bab5d10e35939f160365c5921e493efd2532` | `dfcab5d88efb9e3013f0255d912cbeabd59aadb79bd31cbe4e51b0a68f16f4b7` |

Government rules remain `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. The former C28 legacy-only probes remain legacy refusals. No T01, T02, T04, T05, T06 or legacy outcome changed.

## Verification

**Certification review.** No new tests ran at checkpoint. The results below come from implementation runs. The owner confirmed the payer comparison, July opening RMD and saved evidence workflows on Windows. Certification changed documentation only. Under the incremental testing policy, the unchanged implementation and matching financial, policy and capability fingerprints support reuse through this checkpoint.

Windows, Temurin 25.0.4.1, IntelliJ Maven and project-local cache. **441 distinct focused JUnit invocations across 25 classes passed across the runs below.** The permanent comparison above is separate. There were no skips.

- Before the change, the two mixed-order cases refused. The initial 37-case domain run exposed seven new assertions counting retained cash as pretax. The test now reconciles actual account debits and retained principal separately.
- The 436-case focused run passed 428. Seven new cases wrongly expected an account on a retained-household receipt. One exposed the missing single-person Details disclosure. The first recheck stopped at compile because the new disclosure helper took a plan instead of a frozen plan snapshot. Corrected all three issues. No financial arithmetic changed.
- The 37-case recheck passed, replacing 36 overlapping cases and adding the growth and survivor case. All eight errors were covered. Four further payer and saved-role checks passed after adding the new live pins. The pins compiled and were verified directly against the measured streams. None of the replaced runs are counted a second time.

The selectors below reproduce the work. For just the three native examples select `ProjectionPdfExportTest#estimatorAccountHistoryAndResultsPdf,EstimatorRestorationTest#brokeragePayersAndUnknownGainsSurviveSavedRoles`. On the final source the focused selector includes the added cases.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'EstimatorAccountsTest,MarriedEstimatorTest,EstimatorRestorationTest,EstimatorDesktopTest,BasicCandidateLifecycleTest,BasicStateTaxEstimatorTest,BasicEstimatedTaxFundingCoverTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,StateAdmissionTest,MedicareSettlementHistoryTest,OpeningRmdProjectionTest,OpeningRmdCalculatorTest,HouseholdRmdCalculatorTest,OwnerRmdServiceTest,EmployerPlanRmdServiceTest,ProjectedWithdrawalAllocatorTest,TaxableCashSurvivorshipTest,HouseholdCashSettlementProjectionTest,BoundedNiitSourceTest,BoundedNiitProjectionTest,BoundedNiitHistoryTest,ProjectionPdfExportTest#estimatorAccountHistoryAndResultsPdf+marriedEstimatorHistoryAndResultsPdf+independentEstimatorKeepsCertifiedFundingAcrossProductionHistoryAndPdf'
$entry = 'EstimatorAccountsTest#mixedSpendingAndFundingCrossClassBoundariesAtTheMinimumCent'
$domain = 'EstimatorAccountsTest,MarriedEstimatorTest'
$recheck = 'EstimatorAccountsTest,ProjectionPdfExportTest#estimatorAccountHistoryAndResultsPdf+marriedEstimatorHistoryAndResultsPdf'
$payers = 'EstimatorAccountsTest#eachAdditionalProductActuallyFundsTaxesOnPensions,EstimatorRestorationTest#brokeragePayersAndUnknownGainsSurviveSavedRoles'
& $maven $repo "-Dtest=$focused" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

**Reused evidence.** Entry identity and the change inventory preserve the [G2D federal evidence](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) for unchanged allocation, RMD, pension, Medicare, federal pricing and rule inputs. EST-RESTORE-1 and -2 native passes apply only to their original workflows. This increment rechecked estimator admission, source handling, bounded NIIT controls and history. No shared arithmetic, allocation, RMD, schema, authority or rules changed. The bounded receipt predicate retains the same NIIT conditions. The 7,000+ suite is deferred to consolidated estimator certification. G2D's 35 inherited skips and two excluded StateTaxPerformanceAuditTest failures remain historical, neither rerun nor cleared. The three native passes cover only the recorded workflows. Exhaustive combinations and new jurisdiction certification remain outside this evidence.

## Restrictions and sequence for separate approvals

No formerly successful case was removed. The reviewed inventories establish no prior independent T03 success for the excluded shapes. Earlier history outside those inventories is unknown. These gaps prevent broader certification.

1. **Recommend EST-RESTORE-4 for positive Social Security.** Reuse authoritative household results and recompute taxable benefits on every funding trial even at zero state inclusion. Prove the minimum debit across taxability and Medicare thresholds, both death directions, original products, shortages and saved roles before admitting these households.
2. **Combine recurring and lump-sum conditional receipts** if the same recipient, trigger, taxable partition and cash evidence works across both. Keep life principal, annuity basis and contractual premiums separately gated until their excluded and taxable portions reconcile.
3. **Share conversion integration tests** for fixed and bracket-target strategies after actual owner transfers, RMD ordering, schedules and shortfalls are verified. Target trials must include funded Social Security and tax effects. No active conversions are enabled here.
4. **Group succession scenarios by evidence.** Traditional Owner and Beneficiary can share death-year tests. They need distinct later minima and successor debit authority. Employer rollovers and Roth transfers require separate successor checks. Both death directions remain required. Standalone inherited IRAs need their own beneficiary chronology and payout work.
5. T04 requires recognized NIIT inputs, trial recomputation and retained receipts. Detailed states, independent choice UI, integrated Social Security and Monte Carlo analyzer admission and saved associations retain separate milestones. BASIS and INVEST-INCOME remain separate from the current limited Brokerage treatment. No later phase was started.

## Changed files

- Root — `AGENTS.md`.
- Under `src/main/java/com/daviddunn/retirementplanner/` — `app/projection/CompleteProjectionSnapshot.java`, `domain/projection/AnnualStateTaxPolicy.java`, `domain/projection/ProjectionEngine.java`, `domain/tax/BasicEstimatedTaxFundingCover.java`, `domain/tax/BasicStateTaxIncome.java`, `domain/tax/BoundedNiitAuthority.java`.
- Under `src/test/java/com/daviddunn/retirementplanner/` — `domain/projection/EstimatorAccountsTest.java`, `domain/projection/MarriedEstimatorTest.java`, `domain/tax/BasicEstimatedTaxFundingCoverTest.java`, `ui/charts/ProjectionPdfExportTest.java`, `ui/controller/ApprovedAdmissions.java`, `ui/controller/CapabilityComparison.java`, `ui/controller/EstimatorDesktopTest.java`, `ui/controller/EstimatorRestorationTest.java`, `ui/controller/TaxCompatibilityTest.java`.
- Under `docs/` — `TAX-CONFIG-B2-EST-RESTORE-3-REMAINING-ACCOUNTS-AND-FUNDING.md`, `TAX-CONFIG-B2-EST-RESTORE-3-NATIVE-WINDOWS-ACCEPTANCE.md`, `TAX-CONFIG-B2-EST-RESTORE-2-MARRIED-HOUSEHOLD-ESTIMATOR.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv` (42 StateApplicability cells only), `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md` and `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`.
