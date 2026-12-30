# Group C-B native Windows acceptance

**CERTIFIED · 30 December 2026 · 7/7 passed.** The values below are automated references. The owner confirmed the results in the final table. See the [implementation report](STATE-RESTORE-2A-GROUP-C-B-IMPLEMENTATION-REPORT.md) and [annual evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md).

## 1. Prepare working copies

Copy these eight synthetic JSON files to a separate writable directory. They start without saved projections. Keep the generated companion directory and files together with each working copy. Leave the original samples and the owner's Michigan plan untouched.

| Plan | Stored mode | Check |
|---|---|---|
| [MI young Owner](STATE-RESTORE-2A-samples/I05null-MI-couplePrimaryDiesYoung.json) | Absent | Primary dies in 2027. Spouse takes both successor debits in 2028. |
| [MI first-year Owner](STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesRmd.json) | Basic | Primary dies in 2035. Check the pooled minimum in 2036. |
| [MI first-year Beneficiary](STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesRmdBen.json) | Advanced | Same death. Check separate minimums and the original IRA deduction. |
| [TX reverse Beneficiary](STATE-RESTORE-2A-samples/I05null-TX-coupleSpouseDiesRmdBen.json) | Absent | Spouse dies in 2035. Check calculated Texas zero. Repeat with Michigan on a separate copy to cover the fifth permanent Michigan result. |
| [MI prior payment Owner](STATE-RESTORE-2A-samples/I05bas-MI-coupleSpouseDiesRmdPost.json) | Basic | Spouse dies January 1, 2036. Check no duplicate decedent payment. |
| [MS young Beneficiary](STATE-RESTORE-2A-samples/I05-MS-coupleSpouseDiesYoungBen.json) | Advanced | Spouse dies in 2027. Primary has taxable early withdrawals and no RMD in the horizon. |
| [PA young Owner](STATE-RESTORE-2A-samples/I05-PA-couplePrimaryDiesYoung.json) | Advanced | Expect a 2026 distribution basis refusal. |
| [IA reverse young Owner](STATE-RESTORE-2A-samples/I05bas-IA-coupleSpouseDiesYoung.json) | Basic | Expect a 2026 retirement qualification refusal. |

Use **File → Open**. In **View → Tax Configuration**, confirm the full-year residence, **Detailed State Calculations** and **Federal Net Investment Income Tax → Off**. Use **Apply Configuration** for changes. Then select **Results Summary → Recalculate Projection**. Record the application-wide state-tax preference and repeat one successful calculation under the opposite preference. Check unchanged results and restore the preference.

## 2. Check annual amounts and ownership

Compare **Results Summary**, **View Yearly Details** and **Account Projection Ledger**. The last column is ending investable assets including retained cash. Values are dollars displayed to cents.

| Case | Last year | RMD | Federal tax | State tax | Ending assets |
|---|---:|---:|---:|---:|---:|
| MI young Owner | 2029 | 0.00 | 1,770.22 | 1,148.29 | 872,547.32 |
| MI first-year Owner | 2037 | 38,997.04 | 2,499.64 | 1,406.62 | 859,634.92 |
| MI first-year Beneficiary | 2037 | 52,026.29 | 4,063.15 | 1,129.28 | 857,017.20 |
| TX reverse Beneficiary | 2037 | 53,012.00 | 4,181.44 | 0.00 | 859,057.30 |
| Reverse Beneficiary after changing TX to MI | 2037 | 53,012.00 | 4,181.44 | 1,233.68 | 856,567.28 |
| MI prior payment Owner | 2037 | 39,162.76 | 2,519.53 | 0.00 | 861,872.96 |
| MS young Beneficiary | 2029 | 0.00 | 1,674.90 | 449.29 | 875,436.58 |

- Joint filing continues through death. Single filing starts the next year. Younger cases have no Medicare. Older cases change from $4,869.60 to $2,434.80 **in** the death year. No conversion should appear.
- In MI young Owner, the deceased IRA is restricted in 2027. Check the spouse's original IRA that year. In 2028 the primary's original account supplies $30,000 spending plus $2,918.51 tax funding for the spouse. Check the Owner-Accessible V1 disclosure and no successor deduction. MS young Beneficiary uses $2,124.19 tax funding in 2029.
- In both primary-death 2035 samples, the surviving spouse owes $20,325.20 in 2035. The Owner result in 2036 is $39,340.63 with $1,421.23 Michigan tax. The Beneficiary result is $52,694.32 comprising $32,966.93 successor and $19,727.39 original. Only the latter qualifies for the Michigan deduction. For reverse death, check $53,704.57 in 2036 and $18,243.58 qualifying on the Michigan copy.
- The prior payment case has $39,220.88 RMD in 2035, $18,815.95 for the living primary in 2036 and no repeat for the deceased spouse. Check $3,649.19 retained from 2035 used ahead of a further $9,969.66 IRA withdrawal. January 1, 2036 precedes the April 1 required beginning date.

## 3. Save, reopen, exchange roles and check reports

Repeat for the five Michigan profiles, including the changed Texas copy. Keep Texas and Mississippi results available for comparison.

1. Save. Record the projection ID from the ledger's **Technical information**. Choose **File → Save Current as Baseline**, name it for the case and save again.
2. Change only residence to Florida. Apply the configuration. Check that the old result remains identifiable as outdated. Recalculate, record the new ID and confirm calculated Florida state tax of zero. The original and new IDs must differ even when the tax is identical.
3. **Save**, then **Save As** a new file. Wait for copying to finish. Exit Aledrix, relaunch and open the new file. Before any recalculation check both saved IDs, states and elections.
4. With Florida Current, check Summary, Yearly Details and ledger. Use both Results actions **Export → View PDF** and **Save PDF**. Open the saved document. Compare both reports with the selected role, state, NIIT Off, survivor, access year, RMD, tax funding and disclosures.
5. **Swap Current and Baseline**, save, close and reopen. Check the original ID as Current against the table. Repeat both PDF actions. Swap back, save, close and reopen again. Verify the original Florida ID as Current and Michigan ID as Baseline. Repeat the ledger and reports without recalculating.

## 4. Check refusal and recovery

Open each fresh PA and IA file and recalculate. Expect **Pennsylvania 2026** with `MISSING_DISTRIBUTION_BASIS` and **Iowa 2026** with `MISSING_RETIREMENT_QUALIFICATION`. Neither should produce a new result. Both refer to the first ordinary distribution before death.

On a copy with accepted Michigan young Owner history, change residence to Pennsylvania, apply and recalculate. Repeat with Iowa. Confirm each refusal preserves the previous accepted result and its actual state, with no substitute tax estimate. Save, close and reopen to check the role IDs. Restore Michigan, apply and recalculate. Check recovery against the table.

## Owner record

The owner confirmed all seven native Windows acceptance categories passed on 30 December 2026.

| Category | Result |
|---|---|
| Open, independent configuration and opposite preference | Passed |
| Younger Owner and Beneficiary, early withdrawals and funding | Passed |
| Both death directions, both elections and Michigan deductions | Passed |
| First distribution year, later January death, Medicare and retained cash | Passed |
| Save, Save As, exit, relaunch and restoration | Passed |
| Both saved Swaps, Summary, Yearly Details, ledger and both PDF actions | Passed |
| Both refusal reasons with and without history, then recovery | Passed |
