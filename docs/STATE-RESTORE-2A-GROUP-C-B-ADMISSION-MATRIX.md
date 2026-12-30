# Group C-B admission matrix

**30 December 2026 · CERTIFIED · Owner native Windows acceptance passed 7/7.** Each cell is one full-year residence and one four-year household under Detailed State Calculations with NIIT Off. The [implementation report](STATE-RESTORE-2A-GROUP-C-B-IMPLEMENTATION-REPORT.md) distinguishes permanent transitions from supplemental evidence. These results apply to the two-original-IRA fixtures only.

## Five permanent profiles and 95 equivalent cases

The column names identify the person who dies. Owner and Ben refer to the surviving spouse's election. Amounts are **total state income tax in dollars across all four projection years**, rounded after addition. A calculated zero retains the applicable state's evidence.

| Column | Permanent ID | Projection | January 1 death | Election | V4 annual |
|---|---|---|---|---|---|
| Young | `I05-MI-couplePrimaryDiesYoung` | 2026–29 | 2027 | Owner | 8 |
| Primary Owner | `I05-MI-couplePrimaryDiesRmd` | 2034–37 | 2035 | Owner | 9 |
| Primary Ben | `I05-MI-couplePrimaryDiesRmdBen` | 2034–37 | 2035 | Beneficiary | 9 |
| Spouse Ben | `I05-MI-coupleSpouseDiesRmdBen` | 2034–37 | 2035 | Beneficiary | 9 |
| Spouse Post | `I05-MI-coupleSpouseDiesRmdPost` | 2034–37 | 2036 | Owner | 9 |

**P** means the general or calculated-zero adapter calculated as proposed. **Q** means the qualification-dependent adapter calculated with the available facts and its existing limits. A Q receipt can receive no deduction. **R** means the adapter retained its refusal. There is no fallback liability.

| State | Young | Primary Owner | Primary Ben | Spouse Ben | Spouse Post |
|---|---:|---:|---:|---:|---:|
| AK | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| FL | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| NV | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| NH | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| SD | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| TN | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| TX | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| WY | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 |
| AZ | P 798.36 | P 1,048.45 | P 1,708.02 | P 1,757.91 | P 594.51 |
| NC | P 1,720.80 | P 2,092.64 | P 2,880.93 | P 2,941.17 | P 1,611.70 |
| VA | P 2,878.97 | P 2,065.46 | P 3,853.92 | P 4,083.46 | P 1,032.38 |
| MI | Q 3,912.24 | Q 2,827.85 | Q 2,279.62 | Q 2,490.02 | Q 0.00 |
| IL | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 |
| PA | R | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 |
| IA | R | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 |
| KY | Q 0.00 | Q 241.22 | Q 1,164.62 | Q 1,234.48 | Q 120.40 |
| GA | Q 1,757.72 | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 |
| OK | Q 900.26 | Q 1,624.62 | Q 2,811.61 | Q 2,901.66 | Q 850.73 |
| MS | Q 1,208.71 | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 |
| AL | Q 4,602.64 | Q 4,255.36 | Q 5,427.38 | Q 5,517.78 | Q 3,486.43 |

## Additional chronology, direction and election controls

The same fixtures use each suffix below in all 20 states. Every row has 11 P cells in AK, FL, NV, NH, SD, TN, TX, WY, AZ, NC and VA. MI, IL, KY, GA, OK, MS and AL are Q throughout. The last two columns complete the classification for all 140 cells.

| Fixture suffix | Death | Survivor election | PA | IA |
|---|---|---|---|---|
| `couplePrimaryDiesYoungBen` | Primary 2027 | Beneficiary | R | R |
| `coupleSpouseDiesYoung` | Spouse 2027 | Owner | R | R |
| `coupleSpouseDiesYoungBen` | Spouse 2027 | Beneficiary | R | R |
| `coupleSpouseDiesRmd` | Spouse 2035 | Owner | Q | Q |
| `couplePrimaryDiesRmdPost` | Primary 2036 | Owner | Q | Q |
| `couplePrimaryDiesRmdPostBen` | Primary 2036 | Beneficiary | Q | Q |
| `coupleSpouseDiesRmdPostBen` | Spouse 2036 | Beneficiary | Q | Q |

| Unique T05 cases | P | Q | R | Calculated | Total |
|---|---:|---:|---:|---:|---:|
| Five permanent Michigan cases | 0 | 5 | 0 | 5 | 5 |
| Other 19 states × 5 | 55 | 38 | 2 | 93 | 95 |
| Base matrix | 55 | 43 | 2 | 98 | 100 |
| Additional controls | 77 | 57 | 6 | 134 | 140 |
| Combined | 132 | 100 | 8 | 232 | 240 |

## What the cells prove

- The two younger spouses start at age 48. Pennsylvania requires distribution basis for the early receipt (`MISSING_DISTRIBUTION_BASIS`). Iowa lacks retirement qualification under age 55 (`MISSING_RETIREMENT_QUALIFICATION`). Both refuse **in 2026 before death**, even when the other spouse will die or a different election is stored. These are state evidence limits on the first ordinary withdrawal. All eight R cells calculated under both T01 and T03.
- Michigan leaves successor receipts unknown with zero eligible deduction. Original receipts are independently assessed. Illinois uses assessed amounts. Kentucky and Oklahoma apply the existing recipient pools, Georgia applies age qualification, Mississippi distinguishes early taxable receipts by year, and Alabama uses recipient eligibility and the eligible federal tax deduction. The test worksheets check each year including zero results. No new state rule is assumed.
- The RMD cohorts reach their first distribution year in 2035. The fixture suffix `Post` means the prior year's payment has occurred. January 1, 2036 still precedes April 1, 2036. None of these five permanent profiles is a death after the required beginning date. See the [annual evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md).
- `DetailedRetirementHistoryTest.directIraMatrix` used the production controller and existing compatibility fixtures. Each of the 240 cases ran once under T01 and once under T03, all 480 calculated. Each also ran with absent, Basic and Advanced stored modes under both application preferences. The 1,440 T05 attempts produced 1,392 calculations and 48 expected state refusals. Annual evidence matched within each successful set of six. Stored modes survived and input plans remained unchanged. Supplemental runs do not add permanent attempts.
- `DirectIraOracles` checked federal authority, prior projected balances, attribution, cash settlement, Medicare, the ledger and state worksheets. For the eight zero-tax jurisdictions, T05 also matched T01 annual comparison rows after accounting for the state-enabled flag and matched its ledger digest. Different tax funding can change the next balance and minimum. Each route was checked against its own prior balance.

Year-level observations from this run are under `target/2acb-matrix/<state>-<suffix>.json` for the 232 calculated cases. Refusal types and reasons are asserted directly. The matrix establishes no admission for different products, additional income, opening inherited balances, a new conversion right or changed residence during a year.
