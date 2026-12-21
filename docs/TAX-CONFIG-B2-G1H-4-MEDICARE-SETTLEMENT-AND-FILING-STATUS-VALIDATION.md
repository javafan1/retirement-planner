# TAX-CONFIG-B2-G1H-4 · Medicare settlement and filing-status validation

**21 December 2026 · G1H-4 certified.** The owner confirmed that all native Windows acceptance checks passed. The certification tag is `aledrix-tax-config-b2-g1h-4-certified`. The $93,000 spending control now funds a $3,583.20 premium at $112,504.10 final AGI. All eight missing-status cases give actionable validation. The owner authorized verified X05/X06 expectation updates, further ordinary tax-funding iterations when household cents disagree and the verified survivor and cent-only comparison updates. All three certified streams remain recoverable byte for byte. No financial admission, projection authority, saved format or rule data changed. G1I has not started.

[Native Windows checks](TAX-CONFIG-B2-G1H-4-NATIVE-WINDOWS-ACCEPTANCE.md) · [Matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) · [Modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [Roadmap](Roadmap.md)

## Starting point and scope

Local HEAD, main, origin/main, remote main and both peeled G1H-3 tags matched 30fa898043ae1a58e2fec5a81cb6fe5338e2ffd7. The local and remote annotated tag object was 956941eb06cacac42d2fdbb73667352ed7df090c. Tracked files and index started clean. All 22 unrelated untracked files were left alone. The retained selector, case IDs, supplemental results and three permanent streams matched the [certified G1H-3 hashes](TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md#reproduction-and-evidence). The existing X05/X06 investigation and [restoration sequence](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) supplied the diagnosis.

* **Reused.** ProjectionEngine.runProjection applies opening ownership, any required pre-rollover payment, rollover membership, conditional benefits and the annual return before invoking calculateProjectionYear. The same projected opening balances, opening transactions, prior December 31 snapshot, Social Security result, benefits and strategy are passed to each retry. Only the accepted pass advances the portfolio, mandatory-event history and snapshot.
* **Extended.** The former selective successor retry now reprices every pass from the funded federal result. The existing withdrawal allocator, conversion request and execution, feedback-aware bracket fill, AnnualStateTaxPolicy, ordinary tax funding, estimator covering debit and controlled Arkansas funding continue to compute each trial. Only the final pass produces annual receipts, retained cash and account balances. A changed MAGI within one tier still requires fresh evidence. The same premium total at the final tier needs no extra draw.
* **Missing guard.** MedicareSettlement tracks numerically distinct premium amounts per year. The initial zero trial can be followed by at most one trial per applicable tier, six for the installed schedules. Re-entering a previously attempted amount before agreement is a cycle. Both stop paths identify the year and reason. Survivor IRA failures retain MEDICARE_FUNDING_NONCONVERGENCE. Tests force a cycle and exhaustion directly at the guard. No real cycle was found in the comparisons. Actual shortfalls keep the structured first failed allocation. A $112,000 IRA in the crossing control now fails in 2026 with no published year.
* **Coverage.** Living age-eligible participants are counted annually. Death is effective January 1. The configured joint return continues through the death year and the surviving filer becomes Single the next year. Zero participants produce zero Part B and D without pricing or retry. Optional range metadata preserves the existing receipt when available. A synthetic calculator test removes the Single table entirely. All supported frozen releases require both tables, so the optional absent range in this isolated test never enters saved evidence. Yearly display shows no applicable tier for zero coverage.
* **Approximation.** The Medicare MAGI field is the same-year federal AGI used to price the accepted tier. No historical income lookup, actual two-year IRMAA lag, additional MAGI adjustments or separate Social Security deduction were introduced.

## Independent numerical checks

The G1H-3 control is a 2026 single filer with a $500,000 Traditional IRA, no growth and no other income. The bundled deduction and first two bracket widths give $5,800 of federal tax at $66,500 AGI. For annual premium P and tax draw T, this interval gives T = 5,800 + 0.22 × (93,000 + P + T − 66,500). Independent fixed-point arithmetic starting at zero matches the existing $0.01 successive-draw stopping rule after eleven updates for each trial. The final tax is evaluated once more at the funded draw. Its subcent residual is preserved.

| Premium funded | Tax draw | Funded AGI | Premium indicated by that income |
|---:|---:|---:|---:|
| $0 | $14,910.26 | $107,910.26 | $2,434.80 |
| $2,434.80 | $15,596.99 | $111,031.79 | $3,583.20 |
| $3,583.20 | $15,920.90 | $112,504.10 | $3,583.20 |

Monthly Part B $284.10 plus Part D $14.50 gives the last annual amount. The debit for spending and premiums is $96,583.20. The tax draw is $15,920.901633815089783397416960 and the recomputed tax is $15,920.90235943931975234743173120. The total portfolio draw is $112,504.10 and ending assets are $387,495.90. Against the prior accepted $388,968.21, the $1,472.31 reduction includes $1,148.40 of extra premium and $323.91 of additional tax funding.

The boundary tests use independent 2026 amounts at one cent below, exactly at and one cent above each boundary. Single thresholds are $109,000, $137,000, $171,000, $205,000 and $500,000. Joint thresholds are $218,000, $274,000, $342,000, $410,000 and $750,000. The first four limits belong to the lower tier. The last belongs to the upper tier. Per-person annual amounts in order are $2,434.80, $3,583.20, $5,319.60, $7,054.80, $8,790 and $9,370.80.

### Independent tax combinations

First-year production controller checks use a Michigan single IRA with no investment income. Each admitted case pays $3,583.20. The NIIT-on receipts here are zero. OFF omits the NIIT receipt. The estimator retains the excess of its minimum covering debit.

| Pair | Annual expenses | AGI | Federal | State | Tax draw | Ending |
|---|---:|---:|---:|---:|---:|---:|
| T01 OFF/OFF and T02 OFF/ON | $93,000 | $112,504.10 | $15,920.90 | $0 | $15,920.90 | $387,495.90 |
| T03 ESTIMATOR/OFF | $87,000 | $110,851.80 | $15,557.40 | $4,711.20 | $20,268.60 | $389,148.20 |
| T04 ESTIMATOR/ON | $87,000 | Existing unsupported configuration | — | — | — | — |
| T05 and T06 detailed Michigan OFF and ON | $90,000 | $110,683.42 | $15,520.35 | $1,579.87 | $17,100.22 | $389,316.58 |

**NIIT-induced tier change.** A second paired history test uses the positiveClean joint annuity fixture without the empty Brokerage account, $34,300 spending, $294,240 converted and $5,760 taxable out of $14,400 annuity cash. For T01, $14,109.60 premiums and $75,829.35 federal funding give $409,838.95 AGI and $940,161.05 ending. For T02 the $218.88 NIIT requires approximately $288 extra taxable funding at a 24% marginal rate, enough to cross $410,000. The next tier adds $3,470.40 of premiums. The combined increase in AGI is approximately ($218.88 + $3,470.40) ÷ 0.76 = $4,854.32 before solver tolerance. T02 settles at $414,693.26 AGI, $17,580 premiums, $77,213.26 federal funding including NIIT and $935,306.74 ending. Both trials use the same admitted inputs apart from NIIT. The original history edit would deposit $100 into the last account. Removing the empty Brokerage account makes the edit a Roth deposit and preserves the existing NIIT refusal for unsupported Brokerage exposure.

The same joint control still encounters the single-person estimator restriction in T03 and the existing configuration restriction in T04. The Michigan annuity restriction remains in T05 and T06. Independent detailed state execution remains limited to Michigan. The legacy detailed positive controls below exercise state and NIIT together. This is bounded verification, with no new state or NIIT eligibility.

## X05 · Exact validation transitions

Each ID below changes from EXECUTION_ERROR with IllegalArgumentException at the missing IRMAA lookup to EXPECTED_REFUSAL with invalid input. No snapshot is published. The user sees “Medicare IRMAA rules are unavailable for [status]. Projections support Single and Married Filing Jointly only.”

| Exact register ID | Previous stage | Current validation |
|---|---|---|
| L01-MI-couplefileMARRIED_FILING_SEPARATELY | Controller projection | Federal preflight |
| L03-MI-couplefileMARRIED_FILING_SEPARATELY | Controller projection | Federal preflight |
| L01-MI-fileHEAD_OF_HOUSEHOLD | Controller projection | Federal preflight |
| L02-MI-fileHEAD_OF_HOUSEHOLD | Controlled execution/publication | Estimator admission |
| L03-MI-fileHEAD_OF_HOUSEHOLD | Controller projection | Federal preflight |
| L01-MI-fileQUALIFYING_SURVIVING_SPOUSE | Controller projection | Federal preflight |
| L02-MI-fileQUALIFYING_SURVIVING_SPOUSE | Controlled execution/publication | Estimator admission |
| L03-MI-fileQUALIFYING_SURVIVING_SPOUSE | Controller projection | Federal preflight |

The controller retains BasicProjectionUnavailable after earlier estimator guards. Federal preflight uses UnsupportedOperationException before the yearly loop. The detailed Michigan worker keeps its own earlier status refusal. The L02 married-separate couple still fails the single-person gate. No zero-coverage exemption, surrogate status or inferred schedule is available. No prior complete support was established for the three deferred statuses. Adding them requires separate qualification rules, schedules and owner approval.

## Permanent and supplemental comparisons

The permanent JUnit harness is fail-fast on certified expectations. An additional collector ran the same fixture grammar, controller sessions, capability observer and policy descriptions to completion in a separate directory. It kept the register order, aliases, supplements and fingerprint checks. It marked only the eight named transitions as invalid input. After independent verification and owner approval the permanent test reproduced the complete results and verified the old and new fingerprints.

| Difference from G1H-3 | Attempts | Distinct fingerprints |
|---|---:|---:|
| Byte-identical observations | 2,271 | 2,255 |
| Only Medicare income and derived hashes | 786 | 770 |
| Changed financial amounts | 30 | 30 |
| Unsupported status validation | 8 | 8 |
| Total | 3,095 | 3,063 |

There are 1,616 calculated attempts and 1,479 refusals, with 1,588 calculated and 1,475 refused distinct inputs, including the existing 40 distinct shortages. Zero execution errors in the complete observation. All unrelated refusals are unchanged. The policy stream differs at eight admissions. The capability stream differs at the eight outcomes and 265 annual evidence bindings. The comparison checked every other field. Binding hashes depend on the annual graph and frozen input digest. All 30 changed financial observations also change ledger digests.

For the 786, reversing only the changed Medicare incomes in the raw graph and annual rows recovers the old evidence and replay digests. There are 1,662 affected annual rows. Inputs, withdrawal ordering, debits, annual taxes, premiums, retained assets, summary and ledger stay unchanged. D01 exemplifies the distinction. Its estimator income moves from $33,217.91 to $36,125.14 with the same $2,434.80 premium and $3,690.34 funding.

### All 21 premium changes by attempt

The following groups are exhaustive. The two single profiles are singleHigh and singleRmdHigh. Amounts are AGI for the first affected year. The single cases use $90,000 spending and the annual premium increases from $2,434.80 to $3,583.20. Both 2026 and 2027 change unless noted. There are 36 premium changes across 38 observed years.

| Routes and residence | Profiles | Attempts | G1H-3 AGI → settled AGI |
|---|---|---:|---|
| L04, I05, I06 MI | Both single | 6 | $109,126.27 → $110,683.42 |
| L04 AZ | Both single | 2 | $110,003.05 → $111,527.14 |
| L04 NC | Both single | 2 | $112,276.82 → $113,828.50 |
| L04 KY | Both single | 2 | $110,548.11 → $112,089.60 |
| L04 GA | Both single | 2 | $109,043.69 → $110,616.63. In 2027 AGI remains $108,701.96 and the first tier still applies. The prior debit carries into balances. |
| L04 AR and U02 AR | L04 both single, U02 singleHigh | 3 | $111,915.90 → $113,461.53 |
| L04 GA | positiveClean | 1 | $411,782.12 → $416,669.32 |
| L04 VA | positiveClean | 1 | $422,199.33 → $427,139.41 |
| L04 OK | positiveClean | 1 | $413,783.88 → $418,637.59 |
| L04 AL | positiveClean | 1 | $412,427.89 → $417,234.54 |

The 2030 positiveClean couples have $294,240 converted, $14,400 annuity cash and $5,760 taxable annuity income. Taxable IRA draws raise AGI above $410,000. Two premiums increase from $14,109.60 to $17,580. The $218.88 NIIT remains $5,760 × 3.8% because the excess over the NIIT threshold already exceeds this base. No gains, new investment income or cost basis were assumed.

For the 21, a separate scratch build used the G1H-3 annual worker with an externally fixed bracket at the indicated higher tier, retaining the base tier in Georgia's second single year. The comparison supplied the tier independently of the new retry, verified the resulting funded income against that tier and compared the complete graph, rows, replay and ledger after accounting for the old worker's initial MAGI and dependent binding. All 21 matched before the additional cent check, including later balances. Nineteen still match directly. The two additional differences in Georgia and Virginia are reconciled below. This countercheck isolates retry behavior while retaining the certified state and tax workers.

The unchanged G1H-3 supplemental Probe ran all 468 groups in order, with only the directory prefix changed. Among 1,872 calculated observations, 1,136 are identical and 736 change Medicare income and dependent hashes across 1,532 annual rows. These are 184 groups with the same effect on the legacy and all three explicit forms. No financial amount or disclosure changed. Populations overlap the permanent register.

### Approved ordinary tax-funding cent reconciliation

The initial Medicare-only comparison found 795 income-only differences across 1,679 years, 21 with changed amounts and the eight validations. A second comparison isolated the approved cent check with the Medicare correction held fixed. Eleven attempts change, including two of the 21. Nine move from income-only to changed amounts. This yields 786 and 30 in the final table. The supplemental stream is identical before and after the cent check.

**Reason for the additional iteration.** In the mixed Virginia Brokerage regression, $198,700.91 originally priced $7,337.04 in 2027. Funding produced $209,145.09, over the projected $209,100 boundary. With $9,141.60 funded, a trial within the ordinary tax tolerance produced sources of $112,069.344882 and uses of $112,069.345652. The existing conservation tests correctly detected different cents. The next trial gives $112,069.345652 and $112,069.345836. Both round to $112,069.35. AGI is $211,713.86. The $24,528.30 opening RMD is unchanged. Under the default path the next minimum changes from $17,532.13 to $17,431.40 because the prior December balance is lower.

The annual caller supplies cash before tax funding, including guaranteed income, in-period RMD cash and additional spending withdrawals. When successive draws agree within $0.01 the ordinary calculator still reprices the proposed draw. It compares the two HALF_UP cent totals obtained by adding that draw or the recomputed uncovered tax to the same cash. Uncovered tax is federal plus applicable state less available cash, floored at zero. This accounts for any surplus retained. If cents differ, iterate again from the trial draw. Existing attribution checks and the 100-iteration tax bound remain. No receipt or debit is rounded to force a match. Bracket-fill trials and final ordinary settlement use the same check. Standalone estimates without household totals, the estimator's covering debit and controlled Arkansas settlement keep their own rules.

| Changed attempts relative to Medicare-only | Year | Tax draw before → after | Unchanged state | First ending change |
|---|---:|---:|---:|---:|
| NC, four single cases | 2026 | $2,972.97 → $2,972.98 | $904.05 | −$0.01 |
| AL, four single cases | 2026 | $3,278.43 → $3,278.44 | $1,172.85 | −$0.01 |
| L04-KY-positiveClean | 2030 | $88,712.71 → $88,712.72 | $13,004.48 | −$0.01 |
| L04-GA-positiveClean | 2030 | $93,489.31 → $93,489.32 | $15,801.80 | −$0.01 |
| L04-VA-positiveClean | 2030 | $103,959.39 → $103,959.41 | $23,759.07 | −$0.02 |

For each of NC and AL the four IDs are L04 with single, singleRmd or singleSS and U02 with singleCondDate. All eleven originally had a one-cent shortfall between rounded totals. Independent decimal checks used the Medicare-only draw D, final tax F and the applicable federal marginal rate r (12% for singles and 24% for couples). The next draw is F in KY and GA. In the other nine F − D exceeds a cent and the following draw is F + r × (F − D). Each matches the actual unrounded result. Federal tax changes by r times the change in draw. Taxable withdrawal, AGI and MAGI each rise by the draw difference. The IRA falls by that amount. State, NIIT, RMD, conversion, premium, growth and retained amounts agree exactly. Second-year single cash flows are unchanged, with the lower balance carried forward. Rounding makes the second AL singleSS ending $430,198.52 instead of $430,198.54. Other second-year endings fall by one cent.

### Regression protection

The first bounded run exposed 24 failing assertions and a separate Windows temporary settings cleanup error. Each assertion was traced before updating expectations.

| Test | Reviewed difference |
|---|---|
| FederalIncomeFundingTest | The old crossing diagnostic expected the underpriced premium. The independent gross-up above now checks the complete result in legacy and explicit forms. |
| LiveFederalCapabilityTest | L03 married separate now rejects during preflight with the supported choices. |
| ArkansasProjectionIntegrationTest | In the $105,000 interest control, Medicare income was $129,021.73. The existing $3,583.20 premium and $25,394.55 tax draw bring it to the unchanged $133,977.75 AGI. |
| ArkansasRegularTaxOnlyTest | $19,440 plus $2,434.80 and $20.10 equals the already funded $21,894.90. Only Medicare income changes. |
| StateAdmissionTest.priceAndReplay, 17 C27 cases | Fourteen pretax controls move from $33,217.91 to $36,125.14 ($30,000 + $2,434.80 + $3,690.34). Three pension controls move from $72,000 to $72,684.48. Second-year taxable funding uses retained cash of $0.0032 or $0.0044 respectively. Existing tax, balance, source and history checks remain. |
| VirginiaBrokerageProjectionRegressionTest and VirginiaBrokerageMonteCarloRegressionTest | Both conservation assertions remain unchanged. The approved additional iteration resolves the discrepancy described above. |
| TaxCompatibilityTest | Exact validation, annual, ledger, replay and binding changes are counted above. Prior transition files overlap at B01 (2), B02 (6), C27 (17), B03 (9) and C01 (9). All 43 have only Medicare income and dependent hashes changed. No admission CSV or certified hash was replaced. |

The [prior Medicare evidence](../src/test/resources/g1h3-medicare.jsonl) indexes each of the 816 affected calculated attempts by exact ID. It stores old evidence digests, applicable binding hashes and either prior Medicare incomes or the 30 prior annual row sets with ledger digests. MedicareComparison checks current AGI equality, reconstructs the prior replay digests and restores the exact eight old errors from the frozen register in test output only. The live result is checked independently by three complete stream hashes. The B1, D, E and E2/G1H-3 comparisons still check the old streams. The separate raw-graph comparison verified that reversing just the MAGI changes accounts for all 786 income-only results. The test resource contains no plan files or production runtime dependency.

### Long survivor projection outside the permanent register

The next bounded run found 12 failures at one shared unrounded assertion in FederalRothAuthoringTest.assertOwnerReport. Consumers are FederalCombinationHistoryTest (1), FederalIncomeHistoryTest (1), FederalRothAuthoringTest (6) and FederalRothDesktopTest (4). These test counts are separate from the 11 permanent attempts.

An isolated build disabled only the new cent condition. Its 27-year trace matched the original 2042 expectation. The first difference occurs in 2038 with a $35,406.47 minimum, $32,434.80 spending including Medicare and $2,971.67 available for taxes. The old draw was $2,383.0746006464331776. Tax of $5,354.745352077571981312 requires $2,383.075352077571981312. Sources of $37,789.54 and uses of $37,789.55 now both round to $37,789.55. With a 12% marginal rate the additional $0.000751431138803712 increases tax by $0.00009017173665644544.

With zero growth and unchanged subsequent minimums, the difference carries through to the successor IRA. The 2041 total rounds to $802,784.23 instead of $802,784.24. The exact 2042 balance moves from $464,994.690147692988809216 to $464,994.689396261850005504. Both display $464,994.69. When the IRA exhausts in 2050, taxable income falls by the same unrounded difference. Tax and its Roth-funded debit fall by $0.0000751431138803712 at 10%. All 27 premium amounts, minimums, conversion amounts, effective owners and the $142,748.29 ending result remain unchanged.

### Seeded Monte Carlo precision

One additional assertion failed in MonteCarloMortalityViewTest.seededPreviewTailMatchesCachedAnnualAggregates. With only the cent condition disabled, the 5,000-world seed-417 age-67 run reproduced all 35 earlier values. Comparing annual balance maps for the same worlds isolated 653 changed year-end values across 194 worlds. The maximum absolute change was $0.04. Thirteen of those values were in 2067–2071. No world gained or lost a reported year.

Replaying all 194 changed worlds from the same indexed economic and mortality paths confirmed a household cent discrepancy at the first changed cash receipt of each. The corrected receipts reconcile in all years of these worlds. There are 425 resolved discrepancies, no premium changes and one consequential RMD change (world 2552, 2052, $20,657.38 to $20,657.37). The diagnostic uses the actual funding amounts in HouseholdCashSettlement. The existing aggregate portfolio withdrawal independently rounds spending before adding the tax draw. Recombining that display amount with unrounded income can differ from the authoritative cash total by a cent in fractional-income cases. That separate presentation convention remains unchanged.

Independent sorting and interpolation at (living count − 1) × percentile recovered all 35 quantiles for each build. The counts remain 63, 39, 18, 9 and 2. Only four expectations change.

| Year and statistic | Old → new | Underlying observations with zero-based world IDs |
|---|---|---|
| 2067 P25 | 10,125,940.9400 → 10,125,940.9350 | Midpoint of 4363 ($10,107,283.28 → $10,107,283.27) and 3163 ($10,144,598.60) |
| 2068 P10 | 4,725,759.3800 → 4,725,759.3720 | 20% of 2126 ($4,301,431.82) and 80% of 2109 ($4,831,841.27 → $4,831,841.26) |
| 2070 minimum | 3,160,579.96 → 3,160,579.95 | World 2126 |
| 2070 P10 | 5,790,223.7040 → 5,790,223.7020 | 20% of the revised minimum and 80% of 2534 ($6,447,634.64) |

The first affected draws for 4363 and 2126 are in 2054, for 2109 in 2048. Their original sources and uses rounded respectively to $143,279.18/$143,279.19, $157,543.40/$157,543.41 and $142,531.02/$142,531.03. The owner approved the verified survivor and cent-only expectations. The survivor test also checks the 2038 debit and recomputed tax and the 2041 ending value. All percentile precision, ownership, funding, population and earlier financial assertions outside those changes remain in force. No analyzer production code changed.

## Current persistence, historical evidence and reporting

* MedicareSettlementHistoryTest submits each of I01 through I06 through the production controller. The five admitted controls and the two positive NIIT comparison controls capture a baseline, edit, recalculate, Save, Save As, close the active plan, reopen the fork and Swap both ways, saving after each Swap. Both roles compare snapshot IDs, tax policy, frozen inputs, annual graphs, disclosures, account ledgers and replay lengths. T04 and the eight X05 inputs publish no new result.
* The T01 CSV carries $3,583.20 and $387,495.90. The Results-screen test compares the $93,000 plan with a $30,000 edit, saves, reopens and tracks the selected projection through both Swaps. It checks the selected annual income and premium, ledger and Summary, and the actual View PDF and Save PDF paths with 387K versus 466K endings. The controller independently reopened all five generated I files and matched recalculated annual graphs. All eight L files returned the exact validation on the final build. The owner confirmed all five native Windows checks passed across the 13 fixtures.
* **Previous development releases.** Five additional synthetic plans were saved using the G1H-3 worker and opened against G1H-4 without resaving. Unchanged I01-MI-singleCash restored. L04-MI-singleHigh also restored its original retained result, which can legitimately show the earlier premium. Three exact-replay samples (I01-MI-single, I01-MI-cross and I03-MI-single) rejected stale evidence at component validation. The application preserved saved references. Fresh calculation succeeded with premiums of $2,434.80, $3,583.20 and $2,434.80 respectively. An affected old result can require recalculation even when only its Medicare income changed. Use a separate copy to keep original evidence. No compatibility check was weakened, historical data rewritten or reader removed.
* The pre-production compatibility policy applies. The income field still represents the AGI used to price Medicare for that year, with corrected timing within settlement. Authority, schema, stored units, meaning of the premium and tax receipts, and input binding are unchanged. Current-version Save and replay agree. The historical test reconstruction operates only on comparison output and cannot load or alter a user's plan.

## Scope and remaining limits

| Area | Evidence and boundary |
|---|---|
| People and coverage | Single with zero or one covered and joint with zero, one or two. A single-person plan cannot have two covered people. Direct pricing and full cash-funded fixed conversions cover 45 boundary observations each. Partial starts and annual living coverage retain existing tests. Both death directions with Owner and Beneficiary show two covered in 2034, one on the joint 2035 return and one Single in 2036. |
| Ownership, mandatory and retained cash | Ordinary and survivor minimums, prior December balances, retained surplus, opening payments, primary and spouse conversion sources, same-owner destinations, Roth succession and valid joint taxable holdings reuse established workers. The four survivor schedule cases check $20,325.20 minimum, $25,000 conversion and positive retained cash in the death year. Prior payments cannot fund the year a second time. |
| Funding and products | Both orders on the same Brokerage/IRA control produce $24,000 growth once. Taxable-first uses Brokerage with $2,434.80 premiums and $528,565.20 ending. Deferred-first gives $3,583.20 and $511,495.90. Tests cover fixed and 22% fill with feedback, with existing 12%, 24% and custom controls in the wider suite. The reused inventory spans Traditional, Rollover, SEP and SIMPLE IRAs, pretax and designated Roth 401(k), 403(b) and governmental 457(b), Roth IRA, Brokerage, checking, savings, CD, money market, Treasury bills and taxable other. Coverage is by named combinations, without a claim for every cross-product. Owner access remains a modeling assumption. Actual employer restrictions and early withdrawal penalties are outside it. |
| Income and routing | Existing ordinary and survivor pensions, conditional receipts, annuity, Social Security, retained cash, RMD and succession controls run through their existing legacy Basic, Advanced or explicit workers. Independent forms preserve absent, Basic and Advanced raw fields. No licensed feature, rule release, account or state admission changed. |
| Remaining verification | X06 moves T01 to 91 verified rows of 104 non-analyzer rows. T02 verification here covers admitted cases including positive NIIT. X05 remains partial. The three statuses lack complete filing and premium rules. No two-year IRMAA lookback was introduced. Full T01 certification stays with G1I. |
| Deferred work | G1H-3's [scope limits](TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md) remain. G2 owns broader NIIT qualification, strict families and bounded evidence. Later state work owns estimator households, T04 and wider individual-state integration. Existing earlier state and Advanced execution does not imply independent support. Historical support for the missing combinations is unproven. Prior integrated and Monte Carlo features remain limited by policy and result identity. Their restoration is separate. Regression coverage here protects existing execution and associations only. |
| Other exclusions | Standalone opening Inherited Traditional and Roth payout authority remains unestablished and deferred to INHERITED-IRA. The combined conditional annuity and succession gap remains outside the approved inventory. BASIS and INVEST-INCOME must address unmodeled gains and earnings separately. No change to retired interest, retained asset taxation or broader analyzer behavior. |

## Verification and reproduction

The full bounded run moved forward because this correction affects the shared annual worker, ordinary tax convergence and bracket-fill trials. That can reach projections, historical validation, reporting and existing analysis consumers outside the two comparison populations. Deferral to G1I would leave those effects unchecked. This is the existing bounded selection, with the inherited performance, capacity and long-running exclusions. The unfiltered Maven suite was not run. In particular the two previously recorded StateTaxPerformanceAuditTest fingerprint issues remain outside this selection. G1I remains unstarted.

### Measured results

These populations overlap. Counts from repeated runs are not additional scenarios.

* Focused tests exposed the original defects before the calculation change. The first full bounded run on Medicare-only code ran 7,440 tests with 24 failures, one temporary settings cleanup error and 35 skips. This run revealed the Virginia issue. It could not verify the subsequent ordinary solver change.
* The unchanged full bounded selector on the final production code ran 7,442 tests in 13m33s. There were 7,394 passes, 13 failures of previous precision expectations in five classes, zero errors and 35 skips. The first run's Windows settings lock did not recur here. All 71 ProjectionSnapshotPersistenceTest cases passed. The permanent harness also passed. The five failing classes are identified in the two precision investigations above.
* Subsequent edits were test and documentation only. **Focused closure passed 373 tests in 2m04s with zero failures, errors or skips.** This includes every case in all five previously failing classes (83 passes), the two additional NIIT tier cases, all 71 persistence tests and the permanent comparison. All 13 previously failing tests passed. This reuses the unchanged production coverage from the bounded run instead of repeating thousands of unaffected tests. The bounded command itself returned failure with the old assertions. G1I remains the next consolidated checkpoint.
* Earlier focused attempts encountered a compilation mismatch at a standalone tax overload, a transient class-loading problem during overlapping Maven builds and a Windows temporary settings file lock during JUnit cleanup. The original overload was retained and closure jobs were serialized. No shutdown, timeout or test exclusion was added. A development comparison also exposed repeated copies of a single binding in some stamps. Reverse comparison restores each occurrence, with all three original fingerprints checked.
* The standalone permanent comparison passed and the supplemental run completed all 468 groups. The supplemental and historical diagnostics used the same production implementation as the closure tests. Local logs, the exact 824-row difference inventory (excluding its header), old streams, fixed-tier comparisons, cent traces, historical examples and synthetic native fixtures are under `target/b2g1h4`. These are diagnostic artifacts, separate from versioned tests.

**Existing bounded skips (35).** 1 MonteCarloHistoricalPdfFidelityTest, 2 MonteCarloSnapshotCodecTest, 1 DavidClaimingAuditTest, 1 DavidMedicareDeathAuditTest, 1 SocialSecurityProductionMortalityIntegrationTest, 4 IowaMississippiAdmissionWorksheetTest, 1 RetirementParticipantVisualPreviewTest, 1 InputTooltipPreviewTest, 1 MonteCarloComparisonPreviewTest, 1 MonteCarloPdfPreviewTest, 3 MonteCarloPreviewTest, 1 AnalyzerDirectNavigationTest, 1 CoupleSocialSecurityPersistencePreviewTest, 1 IowaIntegratedVisualTest, 4 WeightedRestorationPreviewTest, 3 CompleteWizardPreviewTest, 1 GuidedWizardLayoutPreviewTest, 2 IowaProductionVisualTest, 1 NewPlanFundingFailureTest, 1 NewPlanWizardPreviewTest, 1 NoIncomeTaxProductionVisualTest, 1 PennsylvaniaProductionVisualTest, 1 StateTaxVisualPreviewTest. These were the same in both bounded runs. The seeded mortality regression ran through the normal test even though the optional visual preview remained skipped.

### Reproduction

Use Java 25 from the repository root. The bounded selector below is the unchanged contents of `target/r2a4-suite-selector.txt` with SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Run Maven jobs sequentially because they share test classes and output. The focused closure includes the permanent test. The native guide has the opt-in fixture writer.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$tests = 'MedicareSettlementTest,MedicareSettlementHistoryTest,MedicarePremiumCalculatorTest,MedicareDeathCoverageProjectionTest,MedicareCashFlowProjectionTest,IrmaaRulesTest,IrmaaRuleProjectionServiceTest,ProjectionFailureMessagesTest,ProjectionPdfExportTest#federalIncomeReportsFollowSavedRoles,VirginiaBrokerageProjectionRegressionTest,VirginiaBrokerageMonteCarloRegressionTest,ArkansasProjectionIntegrationTest,ArkansasRegularTaxOnlyTest,FederalIncomeFundingTest,LiveFederalCapabilityTest,StateAdmissionTest,ProjectionSnapshotPersistenceTest,TaxFundingCalculatorTest,RothConversionBracketFillCalculatorTest,FederalCombinationHistoryTest,FederalIncomeHistoryTest,FederalRothAuthoringTest,FederalRothDesktopTest,MonteCarloMortalityViewTest,TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory'
& $maven -o $repo "-Dtest=$tests" test
$bounded = '*,!*BenchmarkTest,!*PerformanceTest,!*PerformanceAuditTest,!*Capacity*Test,!LongevityWeightedProductionDistributionTest,!LongevityIntegratedCharacterizationTest,!LongevityEquivalenceValidationTest,!LongevityEquivalencePrefixCharacterizationTest,!LongevityWeightedPrefixEquivalenceTest,!LongevityWeightedIntegratedStrategyComparisonTest,!ArkansasLongevityValidationTest,!MonteCarloMortalityDistributionTest,!NoIncomeTaxIntegratedAnalysisTest,!SinglePersonMortalityAnalysisTest,!AnalysisSnapshotMeasurementTest,!MonteCarloExpenseGeneratorTest'
& $maven -o $repo "-Dtest=$bounded" test
```

The phase workspace retains the copied synthetic G1H-3 Probe, case IDs, expected targets, classpath and diagnostic helpers under `target/b2g1h4`. They are local build artifacts. The supplemental run uses the existing [G1H-3 protocol](TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md#reproduction-and-evidence) with its output directory changed to b2g1h4. The case IDs hash is `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393`. The prior streams were retained separately before execution.

```powershell
$dir = 'target/b2g1h4'
$cp = (Get-Content "$dir/cp" -Raw).Trim()
java -cp $cp com.daviddunn.retirementplanner.ui.controller.Probe cases
java -cp $cp Diff cases
Get-FileHash target/tax-*.jsonl, target/g1h3-tax-*.jsonl, "$dir/cases.jsonl"
```

| Output | SHA-256 |
|---|---|
| G1H-4 compatibility | `02e3b9abd30f711a80e2cfd16373809d8350450f470bce2df52b0ce082c94a25` |
| G1H-4 policy | `6e917b711e87b4d3288cdccd3c16d2734271cda260b3fe8c759e0af5700614d0` |
| G1H-4 capability | `467803ca01c1fba59de10659af6398fa828b4e14352de5995c7bd25ad95435de` |
| G1H-4 supplemental | `b3db85b2ef16c4cc2747467c2f143e7d3af9b2927d6463ba2fa6f970ebe078d6` |
| G1H-3 reconstructed compatibility | `62e07ab71e07e4742227e7c3f14de28b5639c9cc9e7950d5f10e065d5f0fe5fa` |
| G1H-3 reconstructed policy | `70ca55a57d0e2555b49fd9f94240d33f26e5862f777f99ebf8cf30751f590af8` |
| G1H-3 reconstructed capability | `3af2b706903112fecb440f1b6700f1eb88fb26beeda20a3dfa54689e59070fab` |

## Changed files

- `docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `docs/Roadmap.md`
- `docs/TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`
- `docs/TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md`
- `docs/TAX-CONFIG-B2-G1H-4-NATIVE-WINDOWS-ACCEPTANCE.md`
- `src/main/java/com/daviddunn/retirementplanner/domain/medicare/MedicarePremiumCalculation.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/medicare/MedicarePremiumCalculator.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/AnnualStateTaxPolicy.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/MedicareSettlement.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionBracketFillCalculator.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/rules/IrmaaRules.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/ProjectionFailureMessages.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasProjectionIntegrationTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasRegularTaxOnlyTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalIncomeFundingTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/MedicareSettlementTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/FederalRothAuthoringTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/LiveFederalCapabilityTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/MedicareComparison.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/MedicareSettlementHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/StateAdmissionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/montecarlo/MonteCarloMortalityUiFixtures.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/ProjectionFailureMessagesTest.java`
- `src/test/resources/g1h3-medicare.jsonl`
