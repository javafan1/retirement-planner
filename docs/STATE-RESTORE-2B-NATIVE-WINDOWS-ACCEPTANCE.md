# STATE-RESTORE-2B native Windows acceptance

**Final owner acceptance status — COMPLETE. Overall result — 7/7 PASS.** On December 31, 2026, the owner explicitly confirmed all seven groups passed and reported no additional discrepancies. This record reflects the owner’s native Windows run. [Final certification](STATE-RESTORE-2B-CERTIFICATION.md).

| Group | Owner result |
|---|---|
| A. Michigan pension | PASS |
| B. Mixed scheduled succession | PASS |
| C. Expanded employer succession | PASS |
| D. Brokerage and retained growth | PASS |
| E. Refusal, prior Results and recovery | PASS |
| F. Florida annuity and NIIT | PASS |
| G. History and reports | PASS |

### Original walkthrough

Use a build of this working tree. Copy the [20 synthetic JSON plans](STATE-RESTORE-2B-samples/) into a new writable folder. No existing history is required. Keep any files created by Save As together. The names below omit `I06-MI-` and `.json` unless another state is specified.

Use File → Open, then View → Tax Configuration. Confirm the residence, **Detailed State Calculations** and **Federal NIIT On**. In Results Summary choose **Recalculate Projection**. Inspect View Yearly Details and Account Projection Ledger. The figures below come from application calculations on the supplied files, in dollars to cents. Where the summary or PDF rounds to whole dollars, use the detailed view and [annual tables](STATE-RESTORE-2B-ANNUAL-EVIDENCE.md) for reconciliation. A modeled zero must remain distinguishable from Off.

## A. Michigan pension

Open **indMI**. In 2026 check 12,000 pension and MAGI, zero federal taxable income, zero federal tax, Michigan tax 259.25 and calculated NIIT 0.00. Checking named Cash pays 259.25 and ends at 9,740.75. Look for “Pension qualification has not been verified.” Apply NIIT Off and recalculate. The ending amount stays the same and NIIT becomes unmodeled. Turn it back On and reproduce the first result.

## B. Mixed scheduled succession

Run **couplePrimaryDiesFullNoBenefitSchedOwner** and **coupleSpouseDiesFullNoBenefitSchedBen**. In 2034 check Social Security of 18,360 and 14,688 and two pensions of 36,000. In 2035 the survivor receives 36,000 plus 18,000 pension, 18,360 Social Security and 20,325.20 RMD. Check the survivor's own 25,000 conversion each year from 2035–37. In 2035 expect Michigan tax 1,793.50, Medicare 2,434.80, retained deposit 49,025.16 and NIIT 0.00 with a Brokerage limitation. Check joint filing with one covered person, then Single in 2036.

| Case | 2036 RMD | 2036 Medicare | 2036 MI tax | 2037 end |
|---|---:|---:|---:|---:|
| Owner | 40,281.64 | 3,583.20 | 3,756.22 | 1,416,903.84 |
| Beneficiary | 54,645.58 | 5,319.60 | 3,551.34 | 1,406,991.18 |

Check the Roth ownership change and the joint accounts. Confirm that the Beneficiary distribution and the conversion have distinct sources. For a both-survive check, **coupleRmdBothPensionSSConvert** ends 2027 at 1,012,035.31 after a 550,000 conversion, 23,925.15 Michigan tax and 17,580 Medicare.

## C. Expanded employer succession

Open **all18Owner** and **all18Ben**. Repeat the survivor check with **all18SpouseDiesOwner** and **all18SpouseDiesBen**. These plans have a separate portfolio from B. Check the 2040 RMD of 72,000, tax of 2,558.50 for Michigan, one Medicare premium of 2,434.80 and zero limited-scope NIIT. Verify the survivor controls joint cash and Brokerage. Look for the employer transfers to the survivor's Roth and the Owner rollover versus separate Beneficiary obligations. In 2041 check the following amounts in either direction.

| Election | RMD | MI deduction | MI tax | End |
|---|---:|---:|---:|---:|
| Owner | 92,035.59 | 0.00 | 3,660.76 | 2,318,613.31 |
| Beneficiary | 103,405.39 | 10,000.00 | 3,718.98 | 2,316,053.74 |

## D. Brokerage and retained growth

- **singleRmdConvertBroker** in 2027 has 18,867.92 RMD and 25,000 conversion. Match separate Brokerage withdrawals of 13,566.88 for spending and 3,084.15 for tax. Confirm the unknown-gain warning. Gross proceeds give no measure of taxable gain.
- **singleRetainGrow** closes 2026 with 30,145.95 retained. In 2027 check 1,205.84 growth, 30,145.95 new deposit and 61,497.74 retained at year end. Check the cash-growth limitation and the added retained-growth limitation in year two. Both years have 1,279.25 Michigan tax and zero NIIT.

## E. Refusal, prior Results and recovery

1. In **couplePrimaryDiesFullSchedOwner**, apply NIIT Off and recalculate. Record the 2037 end of 1,427,066.04. Try On. Expect a taxable conditional income classification refusal. The previous result must survive with its original settings. Restore Off and reproduce it.
2. In **positiveClean**, expect unsupported Michigan commercial annuity treatment. In **unsupportedPension**, expect an individually purchased contract refusal. Reopen **indMI** and reproduce A. Do not misclassify a contract to obtain acceptance.
3. In **couplePrimaryDiesPensionSurv** calculate Michigan, then try Pennsylvania with the same facts. The supplied **I06-PA-couplePrimaryDiesPensionSurv.json** is also a direct check. Look for missing pension or survivor qualification in 2026. Restore Michigan and reproduce the 2029 ending 949,285.87.

## F. Florida annuity and NIIT

Use the files starting with `I06-FL-`. State must be Detailed Florida, calculated 0.00. In 2030 match 14,400 gross, 5,760 taxable and 8,640 recovered basis. Confirm the pension warning on positivePension. The Brokerage columns are gross debits.

| File suffix | MAGI | NIIT | Federal including NIIT | Medicare | Spending debit | Tax debit |
|---|---:|---:|---:|---:|---:|---:|
| positive | 300,000 | 218.88 | 49,686.88 | 10,639.20 | 16,239.20 | 49,686.88 |
| positivePension | 336,000 | 218.88 | 58,326.88 | 10,639.20 | 0.00 | 38,566.08 |
| positiveBelow | 5,760 | 0.00 | 0.00 | 4,869.60 | 10,469.60 | 0.00 |

## G. History and reports

Run the full swap check on **couplePrimaryDiesPensionSurv** and **coupleSpouseDiesFullNoBenefitSchedBen**. Spot-check reports on **indMI** and **scheduledOwner** for the other annual forms.

1. Save As a fresh file after a Michigan calculation. Save the result as Baseline and note its ID. For the two swap cases change only residence to Florida and recalculate. Note the new ID and check calculated zero state tax. The Florida ending values are 953,554.69 and 1,418,423.20 respectively.
2. Save, then Save As another file. Close and reopen it. Verify Florida Current and Michigan Baseline. Swap, Save, close and reopen. Verify Michigan Current and Florida Baseline. Swap back, Save and reopen again. Confirm that each ID keeps its amounts, person, residence, method, scope and disclosure.
3. Compare Summary, Yearly Details, ledger, **View PDF** and **Save PDF** for each role. Check page breaks, readable amounts and disclosure text. For **scheduledOwner** check 2040 RMD 40,000, conversion 20,000 and Michigan tax 1,198.50. For **indMI** use A. Confirm that the limited-scope warning mentions unmodeled income and that zero NIIT is still calculated.

Record the build, date, A–G passes or discrepancies, and the file, year, field and observed value for any discrepancy. This is one owner acceptance cycle. The separate certification is linked above.
