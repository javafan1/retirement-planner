# Group C-D1 admission matrix

**C7 · Detailed state tax with NIIT Off · Owner confirmed native acceptance 7/7 passed**

The [approved proposal](STATE-RESTORE-2A-GROUP-C-D-READINESS-AND-ADMISSION-PROPOSAL.md) identifies two permanent transitions. Only `I05-MI-scheduledOwner` and `I05-MI-scheduledBen` move from expected refusal to calculation. Both had reported unavailable spousal IRA treatment for 2040. All other cells below are supplemental coverage. No register rows were added.

## Cases and controls

For each residence, the four columns represent Primary dies/Owner, Primary dies/Beneficiary, Spouse dies/Owner and Spouse dies/Beneficiary. Each **✓** indicates successful T01, reviewed T03 and all six T05 observations. The last three columns show calculated Detailed state income tax in dollars, rounded for display. Both directions had the same tax at these input values. Both elections had the same death-year tax.

| State | P/O | P/B | S/O | S/B | 2040 | 2041 Owner | 2041 Beneficiary |
|---|:---:|:---:|:---:|:---:|---:|---:|---:|
| AK | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| AL | ✓ | ✓ | ✓ | ✓ | 2,098.00 | 426.00 | 2,338.93 |
| AZ | ✓ | ✓ | ✓ | ✓ | 590.00 | 45.00 | 1,111.67 |
| FL | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| GA | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| IA | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| IL | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| KY | ✓ | ✓ | ✓ | ✓ | 809.70 | 0 | 943.03 |
| MI | ✓ | ✓ | ✓ | ✓ | 1,198.50 | 0 | 1,562.58 |
| MS | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| NC | ✓ | ✓ | ✓ | ✓ | 1,031.55 | 216.78 | 1,492.51 |
| NH | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| NV | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| OK | ✓ | ✓ | ✓ | ✓ | 1,159.00 | 0 | 1,824.50 |
| PA | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| SD | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| TN | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| TX | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |
| VA | ✓ | ✓ | ✓ | ✓ | 1,268.55 | 0 | 3,073.86 |
| WY | ✓ | ✓ | ✓ | ✓ | 0 | 0 | 0 |

**80 distinct cases, 80 T01 controls, 80 T03 controls and 480 T05 calculations.** These are 640 controller observations. Rechecks and the two permanent rows are not additional distinct C7 cases. The test writes one retained annual record per case to `target/cd1-matrix`.

## How the comparisons work

- `CompatibilityFixtures` uses the same opening plan for all three routes, with the matching residence and election. The suffixes are `scheduledOwner`, `scheduledBen`, `scheduledSpouseDiesOwner` and `scheduledSpouseDiesBen`. The reverse fixture exchanges the survivor and deceased roles, including birth dates, balances and the only Roth destination.
- `DetailedRetirementHistoryTest.scheduledMatrix` checks T01 V4/16 and T03 V4/21 before T05 V4/9. T05 crosses a genuinely absent mode, Basic and Advanced with both application preferences. It checks setup, the original mode on restore, identical annual evidence across all six combinations and matching account inventories. Each route uses its own tax settlement.
- `DirectIraOracles.verifyScheduled` checks the [annual facts](STATE-RESTORE-2A-GROUP-C-D1-ANNUAL-EVIDENCE.md), original account positions and effective recipients. Detailed results require an affirmative state calculation. For the eight no-general-income-tax adapters, financial rows match Off after changing only the Off indicator, and ledger digests agree.
- The zero results in GA, IA, IL, MS and PA depend on these inputs. The ordinary state worksheets cover qualifying receipts, recipient limits, age and filing status, Virginia's fully phased-out age deduction and Alabama's federal-liability deduction. Michigan excludes unverified successor receipts. No broader qualification, pension, Brokerage, gain or deduction-election permission follows.

The funded successor, shortfall, cutoff, chronology and missing-evidence tests are supplementary boundaries. They do not imply that every dollar amount, schedule variant and state were combined in the 80 cells. C8 and C9 remain separate. See the [implementation report](STATE-RESTORE-2A-GROUP-C-D1-IMPLEMENTATION-REPORT.md).
