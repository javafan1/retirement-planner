# ROTH-TARGET-REPAIR native Windows acceptance

**Accepted January 1, 2027. Owner-reported native Windows results, 7/7 PASS.** See the [final certification](ROTH-TARGET-REPAIR-CERTIFICATION.md).

| Group | Owner result |
|---|---|
| A — $13,400 target | PASS |
| B — $18,000 target | PASS |
| C — Legitimate zero conversion | PASS |
| D — Married Michigan control | PASS |
| E — Independent tax configuration switches | PASS |
| F — Persistence and History Swap | PASS |
| G — Reports and ledger | PASS |

## Original procedure and expected values

Use a build containing the repair. Copy the [four JSON files](ROTH-TARGET-REPAIR-samples/) into a new writable directory. Leave the originals untouched. Keep any projection component directories beside their plan files. No earlier history is needed.

## Expected results

All four open with Michigan residence, Detailed State Calculations and Federal NIIT On (T06). Expect Michigan and **NIIT: CALCULATED (strict)**, tax 0.00. D also discloses that ordinary and survivor pensions enter MAGI, are excluded from investment income and have unverified qualification. A–C are Single one-time custom federal taxable-income targets. D is the existing 2B joint fixed conversion control. Keep the supplied one-time requests unchanged. Editing them into version 1 schedules can legitimately refuse the single Detailed fixture.

| File | Year and strategy | Actual conversion | Federal taxable | Tax draw | Federal tax | MI tax | NIIT | Medicare | Ending investable |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| [A-13400.json](ROTH-TARGET-REPAIR-samples/A-13400.json) | 2028 target 13,400 | 7,639.997942 | 13,399.994179 | 1,359.998177 | 1,359.999301 | 0 | 0 | 2,434.80 | 482,640.00 |
| [B-18000.json](ROTH-TARGET-REPAIR-samples/B-18000.json) | 2028 target 18,000 | 9,574.486952 | 17,999.996474 | 1,911.997629 | 1,911.999577 | 0 | 0 | 2,434.80 | 482,088.00 |
| [C-1000.json](ROTH-TARGET-REPAIR-samples/C-1000.json) | 2028 target 1,000 | 0 | 10,470.587833 | 1,047.058555 | 1,047.058783 | 0 | 0 | 2,434.80 | 476,952.94 |
| [D-married.json](ROTH-TARGET-REPAIR-samples/D-married.json) | 2027 fixed 550,000 | 550,000 | 707,507.891687 | 111,943.567687 | 185,166.262091 | 23,925.149397 | 0 | 17,580 | 1,012,035.31 |

Amounts can display as whole dollars or cents. A's taxable income rounds to **13,399.99**, B's to **18,000.00**. Both are within 0.01 at full precision. Neither A nor B should display a zero conversion.

## Short walkthrough

1. Use File → Open on each copy. Check View → Tax Configuration, then Results Summary → Recalculate Projection. Check the selected year in View Yearly Details and Account Projection Ledger. Match the table and disclosures.
2. A and B each spend 16,000 from Traditional before taxes. A closes with 475,000.00 Traditional and 7,640.00 Roth. B closes with 472,513.52 and 9,574.49. The transfer leaves and enters accounts of the same owner. Separately rounded balances can differ from the displayed household total by one cent. Both have base Medicare and no retained surplus. C spends 22,000 before taxes and leaves 476,952.94 Traditional and zero Roth. Taxable income already exceeds its target.
3. D starts in 2026 with no conversion, two pensions totaling 72,000, gross benefits 34,992 and ending assets 1,161,714.72. Check the 2027 RMD of 37,735.84 before conversion. Traditional balances finish at 0 and 362,035.31, Roth at 531,132.08 and 118,867.92. Check the higher Medicare tier and pension disclosure.
4. On a separate copy of A, switch NIIT Off and recalculate. Expect unchanged amounts with NIIT unmodeled. With state Off, try both NIIT settings and verify the same conversion and federal amounts with state tax Off. For Estimator confirm 4.25%, all inclusions 100%, deduction zero. Try NIIT Off and On. Expect conversion 6,386.24, taxable 13,399.99, federal 1,360.00, state 1,253.75, draw 2,613.75 and ending 481,386.25. Restore Michigan Detailed and NIIT On.
5. For one complete history check, save the Detailed A result as Baseline and note its ID. Change only the first Traditional opening balance from 500,000 to 500,100, recalculate and note Current's new ID. Expect the same conversion and taxes and 482,740 ending. Save and Save As to a fresh name. Close and reopen. Swap Current and Baseline, Save, close and reopen. Repeat the Swap back, Save and reopen. Each ID should retain its inputs, amounts, disclosure and ledger entries. Recalculate again and verify the edited result.
6. With each role active compare Results Summary, Yearly Details, ledger, View PDF and Save PDF. Confirm correct identity, Michigan and NIIT disclosures, legible figures and page breaks. The automated checks exercise PDF actions with injected destinations. Native preview, file selection and layout are part of native owner review.

Record build, date, A–D results, configuration switches, history and report outcomes. For a discrepancy record the file, role, year, field and observed value. Preserve any old false-zero history separately. Exact replay can report an unavailable component. Do not replace the original to work around that warning.

[Financial evidence](ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md) • [Implementation record](ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md)
