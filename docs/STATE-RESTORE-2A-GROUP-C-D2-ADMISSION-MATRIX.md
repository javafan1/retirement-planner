# STATE-RESTORE-2A Group C-D2 admission matrix

**240 cases passed.** The shared Detailed route with NIIT Off calculated 228 cases and refused 12 for pension qualification. Every case had a calculated T01 and reviewed T03 prerequisite. The owner Windows checks are [pending](STATE-RESTORE-2A-GROUP-C-D2-NATIVE-WINDOWS-ACCEPTANCE.md).

## Population

| Population | Cases | Calculations | Qualification refusals |
|---|---:|---:|---:|
| C8, both deaths and both elections | 80 | 80 | 0 |
| C9, reference with and without pensions | 80 | 74 | 6 |
| C9, mirrored deaths and elections | 80 | 74 | 6 |
| Total | 240 | 228 | 12 |

A–H are the exact eight new Michigan T05 admissions. Only those eight affect the permanent comparison. Substitute the jurisdiction in each ID to reproduce a row. Use I01 and I03 with the same suffix for the controls. I–L add the remaining C9 combinations.

| Key | Group | Dies | Traditional election | Michigan fixture | Register |
|---|---|---|---|---|---|
| A | C8 | Primary | Owner | `I05-MI-couplePrimaryDiesRmdConvertSched` | Permanent |
| B | C8 | Primary | Beneficiary | `I05-MI-couplePrimaryDiesRmdConvertSchedBen` | Permanent |
| C | C8 | Spouse | Owner | `I05-MI-coupleSpouseDiesRmdConvertSched` | Permanent |
| D | C8 | Spouse | Beneficiary | `I05-MI-coupleSpouseDiesRmdConvertSchedBen` | Permanent |
| E | C9, no pension | Primary | Owner | `I05-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner` | Permanent |
| F | C9, pensions | Primary | Owner | `I05-MI-couplePrimaryDiesFullNoBenefitSchedOwner` | Permanent |
| G | C9, no pension | Spouse | Beneficiary | `I05-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen` | Permanent |
| H | C9, pensions | Spouse | Beneficiary | `I05-MI-coupleSpouseDiesFullNoBenefitSchedBen` | Permanent |
| I | C9, no pension | Primary | Beneficiary | `I05-MI-couplePrimaryDiesFullNoBenefitNoPenSchedBen` | Mirror |
| J | C9, pensions | Primary | Beneficiary | `I05-MI-couplePrimaryDiesFullNoBenefitSchedBen` | Mirror |
| K | C9, no pension | Spouse | Owner | `I05-MI-coupleSpouseDiesFullNoBenefitNoPenSchedOwner` | Mirror |
| L | C9, pensions | Spouse | Owner | `I05-MI-coupleSpouseDiesFullNoBenefitSchedOwner` | Mirror |

## Detailed observations

Each numeric cell shows **2037 state income tax in dollars**, rounded for display. A zero is an affirmative calculated result. R is a refusal in **2034**, with no accepted annual result. All four modeled years were checked for every calculation.

| State | A | B | C | D | E | F |
|---|---:|---:|---:|---:|---:|---:|
| AK | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| AL | 2,467.73 | 2,833.68 | 2,467.73 | 2,873.25 | 2,242.62 | R |
| AZ | 1,147.33 | 1,413.51 | 1,147.33 | 1,438.15 | 1,140.95 | 2,490.95 |
| FL | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| GA | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 1,638.62 |
| IA | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | R |
| IL | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 2,478.71 |
| KY | 986.57 | 1,365.22 | 986.57 | 1,399.72 | 984.03 | 2,874.03 |
| MI | 1,424.08 | 1,129.28 | 0.00 | 1,233.68 | 1,399.87 | 3,694.87 |
| MS | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| NC | 1,548.81 | 1,852.16 | 1,548.81 | 1,881.91 | 1,527.54 | 3,142.14 |
| NH | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| NV | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| OK | 1,928.65 | 2,366.20 | 1,928.65 | 2,410.67 | 1,877.22 | 4,307.22 |
| PA | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | R |
| SD | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| TN | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| TX | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| VA | 3,296.59 | 3,766.02 | 3,296.59 | 3,822.70 | 3,141.22 | 6,246.22 |
| WY | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |

| State | G | H | I | J | K | L |
|---|---:|---:|---:|---:|---:|---:|
| AK | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| AL | 2,789.20 | R | 2,789.20 | R | 2,242.62 | R |
| AZ | 1,491.33 | 2,841.33 | 1,491.33 | 2,841.33 | 1,140.95 | 2,490.95 |
| FL | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| GA | 0.00 | 2,337.97 | 0.00 | 2,337.97 | 0.00 | 1,638.62 |
| IA | 0.00 | R | 0.00 | R | 0.00 | R |
| IL | 0.00 | 2,478.71 | 0.00 | 2,478.71 | 0.00 | 2,478.71 |
| KY | 1,474.56 | 3,364.56 | 1,474.56 | 3,364.56 | 984.03 | 2,874.03 |
| MI | 1,233.68 | 3,528.68 | 1,233.68 | 3,528.68 | 0.00 | 2,044.25 |
| MS | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| NC | 1,946.58 | 3,561.18 | 1,946.58 | 3,561.18 | 1,527.54 | 3,142.14 |
| NH | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| NV | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| OK | 2,507.89 | 4,937.89 | 2,507.89 | 4,937.89 | 1,877.22 | 4,307.22 |
| PA | 0.00 | R | 0.00 | R | 0.00 | R |
| SD | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| TN | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| TX | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |
| VA | 3,947.08 | 7,052.08 | 3,947.08 | 7,052.08 | 3,141.22 | 6,246.22 |
| WY | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00 |

## Controls and safeguards

- `DetailedRetirementHistoryTest.originalRothMatrix` used 12 profiles × 20 jurisdictions. The same fixture, account order, owners, income, dates, schedule and election fed the T01/16 and T03/21 runs and six T05 observations. The 480 prerequisite runs calculated. The T05 cross used absent, Basic and Advanced stored modes, each with the disabled and enabled application preference. All 1,440 observations matched their expected disposition, with 1,368 successful calculations and 72 refusals. An independent plan carries no applicable preference. Each success preserved the stored mode and matched the entire first Detailed annual graph for that cell.
- The controller checked frozen inputs, computed authority and replay. The worksheet checked original accounts, survivor ownership, prior-balance minima, actual transfers, settlement, benefits, premiums, tax, asset conservation and retained cash. The eight no-general-tax states also matched the federal ledger and annual financial rows after accounting for the state-enabled indicator. See [annual evidence](STATE-RESTORE-2A-GROUP-C-D2-ANNUAL-EVIDENCE.md) for the differing funded balances.
- In PA and IA, F, H, J and L failed with `MISSING_RETIREMENT_QUALIFICATION`. Alabama refused the same four for material unknown DB-versus-DC classification. Only Alabama had successful classified pension controls. Explicit defined-benefit and defined-contribution controls for F and H calculated through T01, T03 and T05 and retained their classification. No gate was bypassed. Separate PA and IA cases that actually needed unknown-basis Brokerage withdrawals refused with `MISSING_DISTRIBUTION_BASIS`.
- Michigan applied the existing original-IRA assessment and gave unverified successor and pension receipts no deduction. Illinois taxed the unverified pensions conservatively. The shared worksheets also check taxable Social Security removal, recipient limits, Virginia age phaseout and Alabama's eligible federal liability where applicable. No change to state rules, controlled Arkansas execution, T06 or the NIIT configurations was included.

The local evidence directory `target/cd2-matrix` contains one annual graph or structured refusal per cell. The [implementation report](STATE-RESTORE-2A-GROUP-C-D2-IMPLEMENTATION-REPORT.md) records the selectors and the separate permanent comparison. The population covers the specified scheduled profiles. It does not exhaust all state, schedule and household combinations.
