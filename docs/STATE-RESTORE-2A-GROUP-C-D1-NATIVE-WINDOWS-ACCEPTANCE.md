# Group C-D1 native Windows acceptance

**Owner confirmed 7/7 passed · C7 only · 30 December 2026**

Use copies of the seven synthetic plans in a writable folder outside the repository. Keep companions with the working copies. Leave existing plans, backups and locks untouched. Record the build, results, any unexpected messages and the failing plan and year if applicable. The automated Results checks do not establish native acceptance.

## 1. Open and calculate

Use File → Open and View → Tax Configuration. Check residence, Detailed State Calculations and NIIT Off. Review Roth Conversions and the inheritance election before using Results Summary → Recalculate Projection. Repeat one successful plan with the opposite application state-tax preference, then restore that preference. Confirm the same results. The stored modes identify the files.

| Working copy | Stored mode | Survivor | 2040 state tax | 2041 RMD | 2041 state tax | 2041 ending investable |
|---|---|---|---:|---:|---:|---:|
| [MI Owner](STATE-RESTORE-2A-samples/I05null-MI-scheduledOwner.json) | Absent | Spouse | 1,198.50 | 0 | 0 | 1,008,701.90 |
| [MI Beneficiary](STATE-RESTORE-2A-samples/I05bas-MI-scheduledBen.json) | Basic | Spouse | 1,198.50 | 42,666.67 | 1,562.58 | 1,002,189.32 |
| [TX Owner](STATE-RESTORE-2A-samples/I05-TX-scheduledSpouseDiesOwner.json) | Advanced | Primary | 0 | 0 | 0 | 1,009,900.40 |
| [NC Beneficiary](STATE-RESTORE-2A-samples/I05null-NC-scheduledSpouseDiesBen.json) | Absent | Primary | 1,031.55 | 42,666.67 | 1,492.51 | 1,002,426.34 |

Texas should report a calculated zero with the residence and policy visible. Values in these checks are dollars. Allow for rounding in whole-dollar displays.

## 2. Verify conversion timing and ownership

In View Yearly Details and the Account Projection Ledger, check both years in the four plans above. Permanent stop remains enabled. The 2040 death-year RMD withdraws 40,000 from the original decedent IRA. Its closing balance is 768,000. Only the survivor converts 20,000 in each year, including the Beneficiary year with its separate minimum. Their original Traditional IRA closes at 80,000 then 60,000 and their Roth IRA at 30,000 then 50,000. Check the living taxpayer, filing status change, one Medicare participant and annual premiums of 2,434.80. There should be no employer transfer.

## 3. Edit the schedule

Open [MI survivor minimum](STATE-RESTORE-2A-samples/I05-MI-scheduledCutoff.json). Permanent stop produces zero conversions in both years. The 50,000 opening minimum includes the survivor's own 10,000. The 2041 minimum is 64,425.90. Change When RMDs Begin to Skip Years With RMDs, apply and recalculate. Both years remain blocked. Switch to Continue Through End Year and recalculate. Both years now convert 20,000 after mandatory distributions. Confirm the Beneficiary election cannot authorize successor conversions.

## 4. Verify funded bracket fill

Open [MI Owner with successor funding](STATE-RESTORE-2A-samples/I05bas-MI-scheduledSuccessor.json). Check the survivor-owned IRA option and the 22% target. The survivor has no original conversion balance. No conversion can occur in 2040. In 2041 verify the eligible successor transfer of 70,911.75 to the spouse's Roth, 60,000 spending, 3,583.20 Medicare, 22,891.75 tax funding, 4,925.75 state tax and ending investable assets of 727,111.75. Federal taxable income is within one cent of 105,700. Michigan gives the unverified successor receipts zero retirement deduction.

## 5. Verify refusal and recovery

Open [MI missing opening evidence](STATE-RESTORE-2A-samples/I05-MI-scheduledMissingEvidence.json). Calculation should explain the missing preceding December 31 balance for the original primary IRA. No partial result should publish. Use Assumptions → Review Opening RMD Information or the opening-data prompt. Restore the 2040 opening evidence using the 2039 year-end balance of 808,000, zero already paid and preceding years satisfied. Recalculate and compare with MI Owner. If the editor cannot save the required evidence, record the failed step and reopen the intact MI Owner copy to verify the rest of the workflow.

## 6. Save and restore both roles

Save As a new file after calculating MI Owner. Save Current as Baseline. Change residence to Texas, apply, recalculate and Save. Save As another file, wait for the copy, close and reopen. Verify Texas Current and Michigan Baseline. Swap, Save, close and reopen. Verify Michigan Current and Texas Baseline. Swap back, Save, close and reopen. Check both projection IDs, applied inputs, conversion schedule, election and state amounts follow the correct roles. The Texas tax is zero in both years.

## 7. View and save the report

For each current role and the funded successor case, use Results Summary → View PDF and Save PDF. Open the exported files. Compare the projection ID, state policy, inheritance, survivor cutoff wording, applied schedule, actual transfers, tax and ending balances with the summary, yearly details and ledger. Confirm the original-source cases total 40,000 and the successor case identifies original PRIMARY and effective SPOUSE. Check for clipping and any stale labels after each saved Swap.

**Owner record** — Open/calculation ✓ · Timing/ledger ✓ · Editing ✓ · Funding ✓ · Recovery ✓ · Saved roles ✓ · PDFs ✓
