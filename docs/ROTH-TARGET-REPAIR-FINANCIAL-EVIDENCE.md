# ROTH-TARGET-REPAIR financial evidence

December 31, 2026 • Implementation evidence. The owner approved the comparison and limited replay incompatibility on January 1, 2027. See the [final certification](ROTH-TARGET-REPAIR-CERTIFICATION.md). See the [implementation and test record](ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md) and [native checks](ROTH-TARGET-REPAIR-NATIVE-WINDOWS-ACCEPTANCE.md). All amounts are modeled dollars. Values shown to six decimals are rounded for presentation. Assertions use BigDecimal.

## Reproduction and independent check

Reproduced the [3A witnesses](STATE-RESTORE-3A-NUMERICAL-AND-SOURCE-EVIDENCE.md#target-miss) from EstimatorRothTest.benefitTarget and EstimatorAccountsTest.benefits. Michigan Single, born 1961-01-01, one calendar year starting 2028-01-01. Primary Traditional IRA 500,000 and empty same-owner Roth IRA. Taxable first, zero growth and indexing, no pension, RMD, outside tax cash or investment income. Gross Social Security 18,000, expenses 31,565.20 and annual Medicare 2,434.80 require 16,000 Traditional spending. Estimator review accepts 4.25%, all inclusions 100%, zero deduction.

Bundled rules [government-rules-2026.json](../src/main/resources/rules/government-rules-2026.json), SHA-256 `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`, supply Single 16,100 deduction, 10% to 12,400 then 12% to 50,400, benefit thresholds 25,000 and 34,000, and base Part B 202.90/month. No premium tier change below MAGI 109,000. The fixture holds these values through 2028.

For these inputs let X = 16,000 + conversion + taxable tax draw. Provisional income is X + 9,000. Taxable benefits are zero through X = 16,000, then 50% of the excess to X = 25,000, then 4,500 + 85% of the next excess, capped at 15,300. Taxable income is max(0, X + taxable benefits − 16,100). Solving for X first gives an oracle independent of iteration.

| Target | X | Federal tax | Estimator base × rate | Ordinary C | Estimator C |
|---:|---:|---:|---:|---:|---:|
| 13,400 | 25,000 | 1,240 + 120 = 1,360 | 29,500 × 4.25% = 1,253.75 | 7,640 | 6,386.25 |
| 18,000 | 25,000 + 4,600 / 1.85 | 1,240 + 672 = 1,912 | 34,100 × 4.25% = 1,449.25 | 9,574.486486… | 8,125.236486… |

The ordinary reference here has no state liability. Actual funded targets allow 0.01 absolute error in taxable income. A subcent transfer is a domain probe. There is no ordinary highest-feasible-cent guarantee.

| Independent T06 fixed C | Final taxable | Observation |
|---:|---:|---|
| 7,640 | 13,399.997943 | Federal 1,359.999753, draw 1,359.998629, state 0, end 482,640 per 3A |
| 9,574.48 | 17,999.979943 | Below target and outside tolerance |
| 9,574.488 | 17,999.998966 | Within tolerance |
| 9,574.49 | 18,000.003722 | Just above target |
| 13,400 | 27,096.656482 | First ordinary step proposes −296.656482 |
| 18,000 | 37,445.454122 | First ordinary step proposes −1,445.454122 |

All six fixed taxable prices were checked before and after the change. The first positive trial in the final premium pass equals the target because funded taxable income at zero is zero. The previous return discarded the entire feasible interval. Both old T06 histories captured annual 1 with taxable benefits, conversion, taxable income, taxes and funding all zero, MAGI 16,000 and 484,000 Traditional, zero Roth. Cash still balanced.

## Annual outcomes

Each row covers both NIIT selections. T01/T02 are federal only, T03/T04 Estimator and T05/T06 Michigan Detailed. Off has no NIIT receipt. On has one calculated zero. Detailed state tax is calculated zero, federal-only state tax is Off. Version 1 and unversioned cases passed for T01–T04. T05/T06 use one-time NEVER without scheduling metadata. The version 1 Detailed fixture remains SchedulingUnavailable. No route retry occurred.

| Target | Pair | V4 annual | Old C / taxable | Actual C | Taxable | Federal | State | Draw | Ending assets |
|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 13,400 | T01/T02 | 16 | 0 / 0 | 7,639.997942 | 13,399.994179 | 1,359.999301 | Off | 1,359.998177 | 482,640 |
| 13,400 | T03/T04 | 21 | same | 6,386.244608 | 13,399.991912 | 1,359.999029 | 1,253.75 | 2,613.75 | 481,386.250971 |
| 13,400 | T05/T06 | 1 | 0 / 0 | 7,639.997942 | 13,399.994179 | 1,359.999301 | 0 | 1,359.998177 | 482,640 |
| 18,000 | T01/T02 | 16 | 0 / 0 | 9,574.486952 | 17,999.996474 | 1,911.999577 | Off | 1,911.997629 | 482,088 |
| 18,000 | T03/T04 | 21 | same | 8,125.233639 | 17,999.994732 | 1,911.999368 | 1,449.25 | 3,361.25 | 480,638.750632 |
| 18,000 | T05/T06 | 1 | 0 / 0 | 9,574.486952 | 17,999.996474 | 1,911.999577 | 0 | 1,911.997629 | 482,088 |

| Target / route | Taxable SS | AGI and MAGI | Ending Traditional | Ending Roth | Retained |
|---|---:|---:|---:|---:|---:|
| 13,400 ordinary | 4,499.998060 | 29,499.994179 | 475,000.003881 | 7,639.997942 | 0 |
| 13,400 Estimator | 4,499.997304 | 29,499.991912 | 475,000.005392 | 6,386.244608 | 0.000971 |
| 18,000 ordinary | 6,613.511893 | 34,099.996474 | 472,513.515419 | 9,574.486952 | 0 |
| 18,000 Estimator | 6,613.511093 | 34,099.994732 | 472,513.516361 | 8,125.233639 | 0.000632 |

Traditional closes at 500,000 − 16,000 − C − draw. The primary Roth receives exactly C. The transfer produces no spending cash. At both targets 500,000 + 18,000 − 31,565.20 − 2,434.80 − total liability equals ending assets within 0.01. Ordinary liability exceeds the modeled draw by 0.001125 and 0.001948 respectively. Reported endings round to cents. Estimator retains its excess once. Re-executing each selected transfer as fixed matched funding, taxes, taxable income, premium, source values and ending assets. The 2028 change is federal tax and funding on the conversion and additional taxable benefits. Ending assets fall by 1,360 and 1,912. State, NIIT and Medicare deltas are zero. These are one-year cases without later balance effects.

## Bounded controls

* **Capacity and access.** In T02 spending consumes all of 16,000. Starting at 21,000 limits conversion to 5,000 and the Roth pays taxes. Removing its destination gives zero. A supplemental T01 run starting at 24,000 converted a fixed 7,600, exhausted the last 400 Traditional on taxes and drew 790 Roth, leaving 6,810. Other tests cover multiple sources, missing destinations, closed employer sources still available for spending or taxes, both withdrawal orders, pre-satisfied and current minima and shortfall.
* **Benefits and targets.** A T01 control with 14,000 spending withdrawals and 1,000 fixed conversion gives X = 15,000 and zero taxable benefits. The Estimator 5,000, 13,400, 18,000 and 50,400 targets exercise both slopes and the cap. No-benefit, partial opening, 12%, 22%, 24% and custom tests cover pretax, checking and joint Brokerage funding. A funded 92,900 target gives 2,434.80 Medicare and 92,900.01 gives 3,583.20. Same-year funded MAGI remains the modeled approximation.
* **Legitimate zero.** C adds 6,000 spending. Funded taxable 10,470.587833 exceeds 1,000. Reusing the exact funded value as target also converts zero. No movement to Roth. Ending assets 476,952.94.
* **Households.** D is the certified Michigan coupleRmdBothPensionSSConvert input. Joint benefits and pensions, 37,735.84 RMD before 550,000 fixed conversion in 2027, MAGI 739,707.891687 and 17,580 Medicare all persisted unchanged. Starting 1,161,714.716 + 106,992 income − 30,000 spending − 17,580 Medicare − 185,166.262091 federal − 23,925.149397 state = 1,012,035.304512 before ordinary funding residuals. Actual ending accounts total 1,012,035.308313, reported 1,012,035.31. Both death directions, survivor pensions, conditional benefits, post-death Single targets, mixed original and successor sources, Owner conversions, Beneficiary refusals and Roth succession have separate controls.
* **NIIT.** Bounded Brokerage control with 300,000 AGI, 5,760 recognized annuity income and 250,000 threshold retains 218.88 NIIT and 49,686.88 federal funded by Brokerage. No Michigan positive NIIT inference. Pension qualification, basis and excluded investment income limits remain.
* **Arkansas.** The minimum-funding counterexample, genuine retained surplus spent after growth, disconnected joint regions, terminal fraction, actual targeted balances under both orders, low-income and pension qualification refusals passed. Authority 2 / annual 3 U02-AR-singleBroker, U02-AR-singleRegular, U02-AR-singleHigh, L04-AR-singleHigh and L04-AR-singleRmdHigh are byte-identical. I05-AR-single and I06-AR-single retain the existing refusal and wording.

## Permanent comparison and history

One TaxCompatibilityTest execution in `target/rtr`. Compare each file in `target/rtr/target/` with its namesake in `target/`. Each pair was byte-identical with 3,095 rows and zero differences.

| File | SHA-256 of both copies |
|---|---|
| tax-compatibility.jsonl | `7dee7d84d97bfbab24e19716350d785ab29bd1c0487b4657217d549e9490148f` |
| tax-policy.jsonl | `1c8d29d19dba341c02126568dab83616f52d5754c7a6adcc58bade4eec8da2d9` |
| tax-capability.jsonl | `68d7ce9cf4954c0a2abc6f146c655cb1412da71503dd91dd343b7ae1d6f4969a` |

3,051 register rows + 32 aliases + 12 supplements = 3,095 attempts, 1,925 calculated and 1,170 expected refusals. Joining capability IDs to primary register IDs yields T01 93/103, T02 79/103, T03 94/107, T04 79/103, T05 110/123, T06 96/123 and Michigan T06 74/100, identical at entry and exit. No lost calculation, admission change, financial, downstream, replay, policy, capability, diagnostic or unexplained difference. No affected permanent IDs for a CSV. The register conversion column contains only disabled or fixed requests. The regression witnesses therefore matter independently.

The archived components tested all restored. The two synthetic pre-repair Current results created for A and B failed exact V4 replay with a visible rejection. New results preserve their own identities through Swap. See the [history assessment](ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md#historical-impact) before handling any old target result. Retain the certified streams and preserve the unique bracket-fill regression assertions through LEGACY-CLEANUP.
