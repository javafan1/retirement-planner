# Group C-A native Windows acceptance

**30 December 2026 · CERTIFIED.** The owner confirmed all seven categories passed (7/7). These six synthetic plans start without saved projections. The amounts below come from loading the supplied files and replaying successful V4 results on the implementation based on Group B `b04f752d4157`. These values are automated references. See the [certification report](STATE-RESTORE-2A-GROUP-C-A-IMPLEMENTATION-REPORT.md) for regression evidence.

## 1. Open disposable copies

Copy the samples to a writable folder. Keep the saved companion files with each working copy. Use **File → Open**. In **View → Tax Configuration** check the full-year residence, **Detailed State Calculations** and **Federal Net Investment Income Tax → Off**. Use **Apply Configuration** after any edit. Calculation is separate. In **Results Summary** choose **Recalculate Projection** and wait for the accepted result.

| Input file | Stored mode | What to check |
|---|---|---|
| [Michigan reported Owner](STATE-RESTORE-2A-samples/I05null-MI-reportedOwner.json) | Absent | Spouse dies in 2033. The primary succeeds as Owner. |
| [Michigan reported Beneficiary](STATE-RESTORE-2A-samples/I05bas-MI-reportedBen.json) | Basic | Same household, different IRA election and later beneficiary minimum. |
| [Texas expanded Owner](STATE-RESTORE-2A-samples/I05-TX-all18Owner.json) | Advanced | Primary dies in 2040. Check the surviving spouse, calculated state zero and four pretax rollovers. |
| [Michigan expanded Beneficiary](STATE-RESTORE-2A-samples/I05null-MI-all18Ben.json) | Absent | Same death direction. Check four employer minimums, three Roth transfers and the original IRA deduction. |
| [North Carolina primary SEP](STATE-RESTORE-2A-samples/I05bas-NC-product-SEP_IRA-PRIMARY.json) | Basic | Confirm spending, Medicare and the tax-funding withdrawal from the same SEP. |
| [Pennsylvania primary SEP](STATE-RESTORE-2A-samples/I05-PA-product-SEP_IRA-PRIMARY.json) | Advanced | Expect an unavailable SEP IRA receipt classification. No new projection should appear. |

Record the application-wide legacy state-tax preference. Recalculate a successful working copy with the opposite preference. The detailed selection and results must stay the same. Restore the original preference.

## 2. Compare Results Summary, View Yearly Details and Account Projection Ledger

Use the displayed precision. The table shows dollars rounded to cents. Medicare should be $2,434.80 for one covered participant in every listed year. The death-year filing status remains joint, then switches to single. NIIT should remain **Not Modeled**. A zero state result should still identify the selected residence and detailed method.

| Sample | Year | AGI | RMD | Federal tax | State tax | Tax-funding draw | Ending investable |
|---|---:|---:|---:|---:|---:|---:|---:|
| MI reported Owner | 2035 | 15,000.00 | 15,000.00 | 0.00 | 386.75 | 0.00 | 471,308.85 |
| MI reported Owner | 2037 | 14,806.26 | 14,806.26 | 0.00 | 378.52 | 0.00 | 465,676.67 |
| MI reported Beneficiary | 2035 | 10,000.00 | 10,000.00 | 0.00 | 0.00 | 0.00 | 471,695.60 |
| MI reported Beneficiary | 2037 | 19,118.96 | 19,118.96 | 301.90 | 142.30 | 0.00 | 466,381.81 |
| TX expanded Owner | 2040 | 72,000.00 | 72,000.00 | 4,280.00 | 0.00 | 0.00 | 2,338,685.20 |
| TX expanded Owner | 2041 | 92,035.59 | 92,035.59 | 11,417.83 | 0.00 | 0.00 | 2,324,832.57 |
| MI expanded Beneficiary | 2040 | 72,000.00 | 72,000.00 | 4,280.00 | 2,558.50 | 0.00 | 2,336,126.70 |
| MI expanded Beneficiary | 2041 | 103,405.39 | 103,405.39 | 13,919.19 | 3,718.98 | 0.00 | 2,316,053.74 |
| NC SEP | 2026 | 35,407.78 | 0.00 | 2,068.93 | 904.05 | 2,972.98 | 464,592.22 |
| NC SEP | 2027 | 35,273.73 | 0.00 | 2,052.85 | 786.08 | 2,838.93 | 429,318.49 |

- **Reported plans.** Compare both elections. In 2033 and 2034 neither has an RMD. Check original and effective owners in the ledger. Michigan discloses no deduction on unverified successor payments. In the Beneficiary plan, the original eligible portions are $10,000 in 2035 and $9,870.84 in 2037.
- **Expanded plans.** In 2040 the five mandatory debits are $22,000 from the IRA, $20,000 from the 401(k), $10,000 from each of two separate 403(b) contracts and $10,000 from the governmental 457(b). In 2041 check $25,945.95 and three separate $12,972.97 employer minimums. Only Owner has the corresponding pretax rollovers of $358,054.05 and three times $179,027.03.
- **Designated Roth.** In both expanded plans look for 1 January 2041 transfers of $350,000, $50,000 and $75,000. All three sources close at zero. The surviving spouse's Roth IRA rises from $100,000 to $575,000. There is no Roth conversion. Check the employer permission assumption and unknown Brokerage basis disclosure. The Michigan Beneficiary case retains a $10,000 original IRA deduction in 2041.
- **SEP.** Spending is $30,000 each year. Adding Medicare and the tax-funding draw accounts for the gross withdrawal. The ledger should show the primary SEP as the source.

## 3. Save two roles, relaunch and check both PDF actions

Repeat on the five successful copies to exercise each election and evidence path.

1. Save the file, record the accepted projection ID in the ledger's **Technical information**, choose **File → Save Current as Baseline**, name it for its original state and save again.
2. Change only residence to Florida, retain Detailed and NIIT Off and apply. Confirm the earlier result stays available as outdated. Recalculate, record the second ID and check calculated Florida tax of $0.00. The Texas and Florida calculations can have identical financial values. The IDs and state evidence must differ.
3. Save, then **Save As** a new filename. Exit Aledrix, relaunch and open the new file. Wait for Current and Baseline restoration. Check both role IDs and each residence before recalculating anything.
4. With Florida Current, check Summary, Yearly Details and the ledger. From Results use **Export → View PDF** and **Save PDF**. Open the saved file. Both reports must match the selected result, its state, NIIT treatment, applicable election, funding, disclosures and transfers. The state table may also display the adapter method “Simplified estimate”.
5. **Swap Current and Baseline**, save, close and reopen. Check the original sample as Current against the table and repeat both PDF actions. Swap back, save, close and reopen. Confirm the same Florida ID returns to Current and the same original ID to Baseline. Repeat the reports.

## 4. Refusal and recovery

On a copy of the two-role SEP file, change only residence to Pennsylvania. Apply and recalculate. Expect refusal for missing SEP IRA receipt classification. Confirm the accepted result remains identifiable with its original state, both IDs survive Save and Open and no substitute calculation appears. Restore North Carolina and recalculate. Compare with the table. Also open the fresh Pennsylvania control to check the same refusal without history.

## Owner record

The owner supplied category results only. No projection IDs, additional observations or separate Alabama native result were supplied.

| Check | Result |
|---|---|
| Tax Configuration, recalculation and opposite preference | Passed |
| Both reported elections and Michigan deductions | Passed |
| Both expanded cases, employer minimums, rollover and Roth principal | Passed |
| Positive SEP settlement and Medicare | Passed |
| Save, Save As, exit, relaunch and restoration | Passed |
| Both saved Swaps, Summary, Yearly Details, ledger and both PDF actions | Passed |
| Refusal with and without history, then recovery | Passed |
