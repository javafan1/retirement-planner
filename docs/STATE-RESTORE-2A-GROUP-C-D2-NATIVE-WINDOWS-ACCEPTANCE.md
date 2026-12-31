# STATE-RESTORE-2A Group C-D2 native Windows acceptance

**Owner confirmed completion of native Windows acceptance · 31 December 2026**

Use a build containing the local C-D2 changes. Copy the seven synthetic JSON files below to a separate writable folder. Open the copies, keep companion storage alongside them, and use new filenames for saves. Leave the originals alone. Record the build, file, year and observed values for each discrepancy. All figures are dollars. Whole-dollar views may round.

## 1. Open and recalculate

Use File → Open, then View → Tax Configuration. Verify Detailed State Calculations, NIIT Off and the indicated residence. Inspect the inheritance election and Roth schedule. Use Results Summary → Recalculate Projection. Compare View Yearly Details and the Account Projection Ledger against these pins. For F, first check the refusal in step 5. **F shows the recovered Michigan results only.**

| [Key](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md) | Working copy | Stored mode | Survivor | 2037 RMD | 2037 state tax | 2037 ending investable |
|---|---|---|---|---:|---:|---:|
| A | [C8 MI Owner](STATE-RESTORE-2A-GROUP-C-D2-samples/I05null-MI-couplePrimaryDiesRmdConvertSched.json) | Absent | Spouse | 36,686.19 | 1,424.08 | 950,705.87 |
| D | [C8 TX Beneficiary](STATE-RESTORE-2A-GROUP-C-D2-samples/I05bas-TX-coupleSpouseDiesRmdConvertSchedBen.json) | Basic | Primary | 50,755.40 | 0.00 | 948,589.25 |
| B | [C8 NC Beneficiary](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-NC-couplePrimaryDiesRmdConvertSchedBen.json) | Advanced | Spouse | 49,695.27 | 1,852.16 | 943,748.07 |
| C | [C8 MI Owner](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-MI-coupleSpouseDiesRmdConvertSched.json) | Advanced | Primary | 36,740.44 | 0.00 | 953,942.42 |
| E | [C9 MI without pensions](STATE-RESTORE-2A-GROUP-C-D2-samples/I05bas-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner.json) | Basic | Spouse | 38,838.13 | 1,399.87 | 1,232,609.37 |
| H | [C9 MI with pensions](STATE-RESTORE-2A-GROUP-C-D2-samples/I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen.json) | Absent | Primary | 52,853.09 | 3,528.68 | 1,406,991.18 |
| F | [C9 PA with pensions](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-PA-couplePrimaryDiesFullNoBenefitSchedOwner.json) | Advanced | Spouse | 38,838.13 | 3,694.87 | 1,416,903.84 |

Repeat one success with the opposite application tax preference. Verify unchanged financial results, then restore the preference. Texas should show calculated zero with the selected state visible. North Carolina should report 298.95, 1,077.50, 1,904.45 and 1,852.16 in 2034–37.

## 2. Check ownership in both directions

In A–D check the 2035 death and the change to Single filing in 2036. The deceased Roth stays restricted in 2035. On January 1, 2036 the same 50,000 position becomes survivor-owned. Check original owner, effective owner, date and account count. Expect four accounts throughout and no employer rollover, employer minimum, Roth minimum or cash transfer caused by this change. The Traditional election remains distinct. Owner pools the eligible balances. Beneficiary retains a separate obligation. In D the 2037 household minimum is 50,755.40 including the 34,927.75 separate obligation.

## 3. Check scheduling and cutoff

Continue Through End Year converts 25,000 annually from the survivor’s own Traditional IRA in 2035–37. Confirm zero in 2034, total 75,000, no shortfall and a 125,000 closing survivor Roth. Check that Beneficiary cannot supply successor conversions. In a disposable copy of A, change When RMDs Begin to Skip Years With RMDs and recalculate, then try Permanently Stop at First RMD. Both should suppress all three conversions because the survivor owes a minimum every year from 2035. Restore Continue and verify A again.

## 4. Check mixed income, funding and Medicare

- E begins with 100,000 each in joint Checking and Brokerage. In 2034 Social Security of 33,048 and a 1,821.60 Checking withdrawal cover 30,000 spending and 4,869.60 Medicare. Checking closes at 98,178.40. Brokerage stays at 100,000. Both become survivor-controlled in 2035, one year before Roth succession. Verify 18,360 survivor household Social Security and 3,379.85 retained at the end of 2035.
- H has 72,000 in ordinary pensions before death. From 2035, 36,000 plus 18,000 survivor pension and 18,360 Social Security give 72,360 annual income. Check 2036 Medicare of 5,319.60 for one participant, both joint balances at 100,000 and final retained assets of 234,815.05. The unknown Brokerage basis limitation should remain visible.

## 5. Check refusal and recovery

F in Pennsylvania must refuse in 2034 for missing pension qualification. No partial result should replace accepted history. Change only the residence to Michigan, apply and recalculate. Verify the recovered F row and 2034 state tax of 2,558.50. The unverified pensions should receive no Michigan retirement deduction. The recovered projection uses the original Owner election.

## 6. Save both roles and both History Swaps

Use H in Michigan. Save As a fresh file and save that accepted result as Baseline. Record its projection ID. Change only the residence to Florida and recalculate. Record the new Current ID. Expect Florida state tax of zero and ending investable assets of **1,418,423.20**. Save, then Save As a second file. Close and reopen that second file. Check Florida Current and Michigan Baseline. Swap, Save, close and reopen. Check Michigan Current and Florida Baseline. Swap back, Save, close and reopen. Confirm the original ID pair, annual amounts, inputs and roles at every step. Reopen the first file separately to confirm its saved roles did not change with the second file.

## 7. Check reporting in each reopened role

At all three points in step 6 inspect Results Summary, View Yearly Details and the ledger, then use Results → View PDF and Save PDF. Check that the opened and saved documents agree on the accepted ID, residence, tax table, election, 2036 ownership, conversion source, destination and totals. Check the original Roth account designation, the Brokerage limitation and absence of employer transfer language. Inspect long labels, page breaks and clipping. Repeat the two PDF actions on A as the four-account control.

| Owner record | Result | Notes |
|---|---|---|
| 1. Calculation and preference | Completed | |
| 2. Ownership | Completed | |
| 3. Schedule | Completed | |
| 4. Mixed income and funding | Completed | |
| 5. Refusal and recovery | Completed | |
| 6. Persistence and Swaps | Completed | |
| 7. Results and PDF | Completed | |

Automated checks are recorded in the [implementation report](STATE-RESTORE-2A-GROUP-C-D2-IMPLEMENTATION-REPORT.md). The owner confirmed completion overall. Figures above are checklist references. The [pension investigation](STATE-RESTORE-2A-GROUP-C-D2-PENSION-QUALIFICATION-INVESTIGATION.md) resolved the Pennsylvania question as an existing modeling limitation. See [certification](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md) for the subsequent wording checks.
