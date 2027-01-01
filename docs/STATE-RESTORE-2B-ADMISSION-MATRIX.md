# STATE-RESTORE-2B admission matrix

[Final certification](STATE-RESTORE-2B-CERTIFICATION.md) · Owner native acceptance 7/7 PASS. These results use the [approved transitions](STATE-RESTORE-2B-PROPOSED-ADMISSION-TRANSITIONS.csv) and [123-row inventory](STATE-RESTORE-2B-T06-ADMISSION-INVENTORY.csv). Match on the full scenario ID. The [test controls](../src/test/resources/detailed-niit.csv) pin the input, annual evidence, ledger and replay digests. IDs appear only in verification. The worker uses household and account facts, tax choices, source authority and jurisdiction qualification.

| Primary configuration | Entry calculations | Final calculations | Final refusals |
|---|---:|---:|---:|
| T01 | 93 | 93 | 10 |
| T02 | 79 | 79 | 24 |
| T03 | 94 | 94 | 13 |
| T04 | 79 | 79 | 24 |
| T05 | 110 | 110 | 13 |
| T06 | 27 | 96 | 27 |

There were 3,051 primary attempts and 44 aliases across all register routes, including historical routes. Calculations rose from 1,856 to 1,925 and expected refusals fell from 1,239 to 1,170. Michigan reached **74/100** with **36/58 married** and **38/42 single**. All 27 previous T06 successes are strict Michigan controls. Of 96 calculations, 78 strict and 16 bounded had calculated zero NIIT. Two bounded Florida cases had positive NIIT. Every accepted T06 state result was calculated.

## All 69 transitions

A covers 19 jurisdiction gates. B covers 15 strict retirement cases. C covers 17 strict pension cases. D covers 18 bounded cases. Each entry was an expected refusal and is now a calculation. The independent authority is V4. Forms 1, 8, 9 and 22 added respectively 34, 7, 6 and 4 strict cases and 11, 1, 0 and 6 bounded cases. NIIT amounts below are the highest annual amounts.

| ID | State | Cause | Financial profile | Scope | Form | NIIT | Result |
|---|---|---|---|---|---:|---:|---|
| I06-AK-single | AK | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-AL-single | AL | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-AZ-single | AZ | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-FL-single | FL | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-GA-single | GA | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-IA-single | IA | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-IL-single | IL | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-KY-single | KY | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-MS-single | MS | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-NC-single | NC | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-NH-single | NH | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-NV-single | NV | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-OK-single | OK | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-PA-single | PA | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-SD-single | SD | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-TN-single | TN | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-TX-single | TX | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-VA-single | VA | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-WY-single | WY | A | ordinary single primary IRA | strict | 1 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesCondLife | MI | B | direct IRA succession with qualified life principal | strict | 8 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesRmd | MI | B | direct distribution-year or later IRA succession | strict | 9 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesRmdBen | MI | B | direct distribution-year or later IRA succession | strict | 9 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesRmdConvertSched | MI | B | first distribution year scheduled original Roth succession | strict | 22 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesRmdConvertSchedBen | MI | B | first distribution year scheduled original Roth succession | strict | 22 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesYoung | MI | B | young direct IRA succession | strict | 8 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesRmdBen | MI | B | direct distribution-year or later IRA succession | strict | 9 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesRmdConvertSched | MI | B | first distribution year scheduled original Roth succession | strict | 22 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesRmdConvertSchedBen | MI | B | first distribution year scheduled original Roth succession | strict | 22 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesRmdPost | MI | B | direct distribution-year or later IRA succession | strict | 9 | 0.00 | CALCULATED |
| I06-MI-product-SEP_IRA-PRIMARY | MI | B | ordinary primary SEP IRA | strict | 1 | 0.00 | CALCULATED |
| I06-MI-reportedBen | MI | B | IRA succession with survivor Roth and joint Checking | strict | 8 | 0.00 | CALCULATED |
| I06-MI-reportedOwner | MI | B | IRA succession with survivor Roth and joint Checking | strict | 8 | 0.00 | CALCULATED |
| I06-MI-scheduledBen | MI | B | opening post-RBD scheduled survivor conversion | strict | 9 | 0.00 | CALCULATED |
| I06-MI-scheduledOwner | MI | B | opening post-RBD scheduled survivor conversion | strict | 9 | 0.00 | CALCULATED |
| I06-MI-coupleBothPension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-couplePension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesNoExposurePension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesNoExposurePensionSurv | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesPension | MI | C | direct IRA succession with pension calendar | strict | 8 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesPensionSurv | MI | C | direct IRA succession with pension calendar | strict | 8 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesBothPensionSurv | MI | C | direct IRA succession with pension calendar | strict | 8 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseOnlyPension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-indMI | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singleMultiPension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singlePension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singlePensionClass | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singlePensionSS | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singleRmdPension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singleRmdPensionConvert | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-MI-singleRmdPensionSS | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06ON-MI-singlePension | MI | C | ordinary pension receipts without exposed succession | strict | 1 | 0.00 | CALCULATED |
| I06-FL-positive | FL | D | shared zero state with domestic fixed-exclusion annuity | bounded | 1 | 218.88 | CALCULATED |
| I06-FL-positiveBelow | FL | D | shared zero state with domestic fixed-exclusion annuity | bounded | 1 | 0.00 | CALCULATED |
| I06-FL-positivePension | FL | D | shared zero state with domestic fixed-exclusion annuity | bounded | 1 | 218.88 | CALCULATED |
| I06-MI-all18Ben | MI | D | expanded post-RBD Traditional and Roth employer succession | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-all18Owner | MI | D | expanded post-RBD Traditional and Roth employer succession | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesBroker | MI | D | direct IRA succession with joint Brokerage | bounded | 8 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner | MI | D | mixed scheduled original Roth succession with joint liquidity and dual SS | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-couplePrimaryDiesFullNoBenefitSchedOwner | MI | D | mixed scheduled original Roth succession with joint liquidity and dual SS | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen | MI | D | mixed scheduled original Roth succession with joint liquidity and dual SS | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-coupleSpouseDiesFullNoBenefitSchedBen | MI | D | mixed scheduled original Roth succession with joint liquidity and dual SS | bounded | 22 | 0.00 | CALCULATED |
| I06-MI-product-BROKERAGE-PRIMARY | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleBroker | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleBrokerGrow | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleCashGrow | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleRetainGrow | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleRmdBroker | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleRmdConvertBroker | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |
| I06-MI-singleSurplusGrowBroker | MI | D | ordinary bounded cash or Brokerage | bounded | 1 | 0.00 | CALCULATED |

## Retained controls

All 27 calculated entry controls matched the prior financial, policy and capability lines. They were

- I06-MI-single (form 1)
- I06-MI-singleRoth (form 1)
- I06-MI-singleRmd (form 1)
- I06-MI-singleConvert (form 1)
- I06-MI-singleRmdConvert (form 1)
- I06-MI-couple (form 1)
- I06-MI-coupleRmd (form 1)
- I06-MI-coupleBothConvert (form 1)
- I06-MI-couplePrimaryDiesNoExposure (form 1)
- I06-MI-coupleSpouseDiesNoExposure (form 1)
- I06-MI-singleCash (form 1)
- I06-MI-singleSS (form 1)
- I06-MI-singleRmdSS (form 1)
- I06-MI-couplePrimaryDiesNoExposureCondLife (form 1)
- I06-MI-singleRmdSecondIRA (form 1)
- I06-MI-singleRmdEmployer (form 1)
- I06-MI-singleRmdEmployerConvert (form 1)
- I06-MI-singleSurplus (form 1)
- I06-MI-singleHigh (form 1)
- I06-MI-singleRmdHigh (form 1)
- I06-MI-coupleSpouseDiesNoExposureCondLife (form 1)
- I06ON-MI-single (form 1)
- I06null-MI-single (form 1)
- I06bas-MI-single (form 1)
- I06-MI-product-ROTH_IRA-PRIMARY (form 1)
- I06-MI-product-TRADITIONAL_401K-PRIMARY (form 1)
- I06-MI-product-ROTH_401K-PRIMARY (form 1)

### All 27 remaining refusals

The primary causes are 13 taxable conditional income classifications, eight unversioned schedules, two Michigan annuities and one each for Arkansas, cohort, election and retained-only growth. The two unversioned Full profiles with taxable payments also lack NIIT classification. Qualified life principal is separate. The five changed execution diagnostics correspond to the five Group D T05 successes. All five remain T05 calculations. Three previously stopped at succession integration and two at Brokerage admission. Each now identifies the missing taxable conditional NIIT classification.

| ID | Financial limit | Refusal in final run | Difference |
|---|---|---|---|
| I06-MI-singleCondAge | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-singleCondDate | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-singleCondLump | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-coupleCondToSpouse | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-couplePrimaryDiesCondDeath | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Source diagnostic |
| I06-MI-coupleSpouseDiesCondDeathLump | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Source diagnostic |
| I06-MI-couplePrimaryDiesCondDate | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Source diagnostic |
| I06-MI-couplePrimaryDiesFullOwner | Succession conversion lacks required version-1 execution schedule | UnsupportedOperationException | Unchanged |
| I06-MI-coupleSpouseDiesFullBen | Succession conversion lacks required version-1 execution schedule | UnsupportedOperationException | Unchanged |
| I06-MI-couplePrimaryDiesOldRmd | Unsupported survivor birth cohort | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-couplePrimaryDiesRmdConvert | Succession conversion lacks required version-1 execution schedule | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-couplePrimaryDiesRmdConvertBen | Succession conversion lacks required version-1 execution schedule | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-coupleSpouseDiesRmdConvertBen | Succession conversion lacks required version-1 execution schedule | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-coupleSpouseDiesRmdConvert | Succession conversion lacks required version-1 execution schedule | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-couplePrimaryDiesNoExposureCondDeath | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-couplePrimaryDiesNoExposureCondDate | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-missingElection | Missing spousal inheritance election | SpousalIraRmdUnavailable | Unchanged |
| I06-MI-positiveClean | Michigan commercial annuity treatment unavailable | NiitUnsupportedInputException | Unchanged |
| I06-MI-positiveCleanBelow | Michigan commercial annuity treatment unavailable | NiitUnsupportedInputException | Unchanged |
| I06-MI-singleSurplusGrow | Retained-only growth cannot select bounded pricing | NiitUnsupportedInputException | Unchanged |
| I06-MI-couplePrimaryDiesFullNoBenefitOwner | Succession conversion lacks required version-1 execution schedule | UnsupportedOperationException | Preview only |
| I06-MI-couplePrimaryDiesFullNoBenefitNoPenBen | Succession conversion lacks required version-1 execution schedule | UnsupportedOperationException | Unchanged |
| I06-MI-couplePrimaryDiesFullSchedOwner | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Source diagnostic |
| I06-MI-coupleSpouseDiesFullSchedBen | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Source diagnostic |
| I06-MI-couplePrimaryDiesNoExposureCondDeathLump | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-MI-coupleSpouseDiesNoExposureCondDeath | Taxable conditional receipt lacks NIIT source classification | NiitUnsupportedInputException | Unchanged |
| I06-AR-single | Controlled Arkansas review reserved | UnsupportedOperationException | Unchanged |

For the 69 admissions, preview moved 22 configuration blocks and 31 source blocks to execution required. Sixteen were already execution required. The one preview-only change is the unversioned FullNoBenefitOwner case. Its first source restriction moves from pension to Brokerage. The execution refusal and lack of a supported schedule remain. Removing a preliminary restriction does not establish state qualification.

## Equivalent profiles outside the admission count

The following 240 checks cross 12 profiles with MI, AZ, NC, VA, IL, FL, AK, NV, NH, SD, TN, TX, WY, PA, IA, KY, GA, OK, MS and AL. For each fact set both T02 and T04 calculated. T06 matched T05 disposition, financial rows after removing NIIT evidence and account ledger, or the same qualification refusal. There were 206 successes and 34 refusals. These probes include overlaps with the permanent set and do not add to the 69.

| Profile | Calculated of 20 | Refusing jurisdictions |
|---|---:|---|
| product-SEP_IRA-PRIMARY | 13 | PA, IA, KY, GA, OK, MS, AL |
| all18Owner | 13 | PA, IA, KY, GA, OK, MS, AL |
| all18SpouseDiesBen | 13 | PA, IA, KY, GA, OK, MS, AL |
| reportedOwner | 20 | None |
| couplePrimaryDiesYoung | 18 | PA, IA |
| coupleSpouseDiesRmdPost | 20 | None |
| couplePrimaryDiesPensionSurv | 17 | PA, IA, AL |
| coupleSpouseDiesBrokerBen | 18 | PA, IA |
| scheduledBen | 20 | None |
| couplePrimaryDiesRmdConvertSched | 20 | None |
| couplePrimaryDiesFullNoBenefitSchedOwner | 17 | PA, IA, AL |
| coupleSpouseDiesFullNoBenefitSchedBen | 17 | PA, IA, AL |

- Two Michigan households with both spouses surviving, RMDs, two pensions and Social Security passed all six choices with and without conversion. The opposite C9 Owner and Beneficiary death directions and two mirrored expanded employer elections also passed all six. Every T06 case in this six-profile group passed the saved history cycle.
- The three Florida annuity variants also ran across the eight shared-zero residences with actual jurisdiction and calculated state liability of zero. AL-positiveClean retains its positive L04 result. The independent T05 prerequisite failed, so no new independent joint-positive profile was introduced.
- All 104 Michigan historical alternatives calculated in each stored-mode variant. Before restoration, all 104 Advanced, five Basic and five absent-mode alternatives calculated. This restores 99 Basic and 99 absent-mode variants in the supplemental comparison. Each now matches the corresponding Advanced financial rows, annual evidence, ledger, replay and policy stamp. The comparison also covered the independent preference-on single.
- The other 188 ordinary legacy references map to 187 distinct independent IDs because U02-FL-annuity and L04-FL-annuity share one alternative. The independent alternatives calculated for single, singleRmd, singleHigh and singleRmdHigh across 19 states each. The other 112 references (111 distinct alternatives) remain outside these independent profiles. Counts are 19 each for singleConvert, couple, singleSS and singleRmdSS, 17 no-exposure life principal, 16 positiveClean, two annuity and one arizona. Their historical calculations remain available. They need separate evidence of state-specific financial support before broader admission. The two controlled Arkansas histories remain distinct.
- [Observed annual amounts](STATE-RESTORE-2B-ANNUAL-EVIDENCE.md) include additional conversions, funded Medicare tier changes and interest or gain limitations. See the [implementation report](STATE-RESTORE-2B-IMPLEMENTATION-REPORT.md) for verification boundaries.
