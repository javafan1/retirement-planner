# STATE-RESTORE-2A Group D · Native Windows acceptance

**Owner-reported acceptance · December 31, 2026 · 8/8 PASS · No discrepancies reported.** See the [Group D certification](STATE-RESTORE-2A-GROUP-D-CERTIFICATION.md).

Implementation reviewed for certification was the Group D selector change on C-D2 commit `6868aa1f43ec32b8b01bb1c4e26aab7c3619801d`. No executable build number was reported. The supplied plans contain no saved results.

Copy these five synthetic plans to a writable working folder and keep their companion storage together. Dollar figures below are rounded to cents.

## 1. Recalculate all five

Use File → Open and View → Tax Configuration. Confirm Michigan, Detailed State Calculations and NIIT Off. Inspect the conditional payment and any Roth schedule. Use Results Summary → Recalculate Projection, then View Yearly Details and Account Projection Ledger.

| Copy | Benefit recipient and payment years | Check year | AGI | MI tax | Ending investable |
|---|---|---:|---:|---:|---:|
| A · [Fixed date](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDate.json) | Primary 6,000 in 2026 only | 2029 | 35,825.73 | 1,271.84 | 866,721.43 |
| B · [Death monthly](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDeath.json) | Spouse 6,000 each in 2027–29 | 2029 | 35,825.73 | 1,271.84 | 878,721.43 |
| C · [Death lump](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesCondDeathLump.json) | Primary 10,000 once in 2027 | 2029 | 34,380.45 | 0.00 | 873,611.98 |
| D · [Scheduled Owner](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesFullSchedOwner.json) | Spouse 6,000 each in 2035–37 | 2037 | 139,444.13 | 3,949.87 | 1,427,066.04 |
| E · [Scheduled Beneficiary](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesFullSchedBen.json) | Primary 6,000 each in 2035–37 | 2037 | 153,459.09 | 3,783.68 | 1,420,626.18 |

- A–C use annual 8. Gross equals taxable. Other years pay zero. No RMD or conversion. B and C have the same 2027 AGI of 32,460.89. Total withdrawals are 26,460.89 and 22,460.89 respectively.
- D and E use annual 22. The 2034 income of 105,048 becomes 78,360 in 2035. Expect RMD 20,325.20, MI deduction 45,325.20, MI tax 2,048.50 and one Medicare participant at 2,434.80. Joint cash follows the survivor. Convert 25,000 annually in 2035–37 from the survivor’s original IRA to their own Roth.
- In 2036 filing becomes Single. The restricted 50,000 Roth changes owner in place. Medicare is 5,319.60. D has pooled RMD 40,281.64. E has 54,645.58 including separate Beneficiary minimum 35,460.99. Check the [annual figures](STATE-RESTORE-2A-GROUP-D-ANNUAL-EVIDENCE.md) for any difference.

## 2. Refuse and recover

In B change only residence to Pennsylvania and recalculate. Expect a conditional income classification refusal with previous Results retained. Return to Michigan and reproduce B.

## 3. Verify both histories and reports

Repeat for **B and E**. Save As a fresh file, save the Michigan result as Baseline and note its ID. Switch to Florida and recalculate. Record the new ID. State tax is calculated zero. Ending investable is **881,611.98 for B** and **1,432,823.20 for E**. Save, then Save As another file. Close and reopen the second file.

Check Florida Current and Michigan Baseline. Swap, Save, close and reopen. Check Michigan Current and Florida Baseline. Swap back, Save, close and reopen. Verify the two IDs and values follow their roles. At each reopening check Summary, Yearly Details, ledger, View PDF and Save PDF for the selected ID, residence, recipient, payment dates, gross and taxable cash. In E check schedule, ownership and the Brokerage limitation. Inspect page breaks and clipping.

## Owner record

| Native Windows check | Result |
|---|---|
| A · Fixed-date monthly recalculation | PASS |
| B · Death-triggered monthly recalculation | PASS |
| C · Death-triggered lump-sum recalculation | PASS |
| D · Scheduled Owner conversion recalculation | PASS |
| E · Scheduled Beneficiary conversion recalculation | PASS |
| B · Pennsylvania refusal and Michigan recovery | PASS |
| B · Michigan/Florida history swaps, reopening and PDF verification | PASS |
| E · Michigan/Florida history swaps, reopening and PDF verification | PASS |
