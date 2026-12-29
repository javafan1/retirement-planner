# STATE-RESTORE-2A Group B — Native Windows acceptance

**29 December 2026 · PASS.** The owner confirmed all five categories passed on the Group B Windows implementation based on Group A `80e011d`. The owner reported no defects or additional observations. The [implementation report](STATE-RESTORE-2A-GROUP-B-IMPLEMENTATION-REPORT.md) records automated evidence. This checklist covers representative desktop workflows.

## 1. Open disposable copies and calculate

Copy the three synthetic plans below to a fresh writable folder. Keep each saved file with its companion files. Use separate Save As names for work with history. Each sample starts without a saved projection. Record your current legacy state-tax preference so you can restore it.

In **View → Tax Configuration**, confirm the residence, **Detailed State Calculations** and **Federal Net Investment Income Tax → Off**. In **Results Summary**, choose **Recalculate Projection**. Compare 2030 in Results Summary, View Yearly Details and Account Projection Ledger. Use cents where displayed. The charts round to whole dollars.

| Plan and stored field | Income | Primary conversion | MAGI | Medicare | Federal tax | Brokerage for spending and Medicare | Brokerage for taxes | Ending investable |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| [Florida pension · absent](STATE-RESTORE-2A-samples/I05null-FL-positivePension.json) | $50,400 | $294,240 | $336,000 | $10,639.20 | $58,108 | $0 | $38,347.20 | $1,116,652.80 |
| [Texas conversion · Basic](STATE-RESTORE-2A-samples/I05bas-TX-positive.json) | $14,400 | $294,240 | $300,000 | $10,639.20 | $49,468 | $16,239.20 | $49,468 | $1,089,292.80 |
| [New Hampshire annuity · Advanced](STATE-RESTORE-2A-samples/I05-NH-positiveBelow.json) | $14,400 | $0 | $5,760 | $4,869.60 | $0 | $10,469.60 | $0 | $1,144,530.40 |

- All three must show the selected state with a **calculated $0.00** and **NIIT: Not Modeled**. Check the disclosure about unknown Brokerage basis and omitted income and gains.
- Look for the primary recipient's 12 annuity payments in the PDF conditional benefits section. Gross is $14,400, taxable is $5,760, investment recovery is $8,640 and closing investment is $1,360. Only the Florida file adds $36,000 in pension income. Its $19,760.80 remaining after spending and Medicare helps pay taxes.
- Confirm each conversion moves from the primary Traditional IRA to the primary Roth IRA. Both remain with the primary owner. With conversion, their ending balances are $755,760 and $294,240. Without conversion they are $1,050,000 and $0.
- Recalculate one copy with the opposite legacy state-tax preference. Expect the same figures and state. Restore the preference.

## 2. Check history, both Swaps and both reports

1. Start with the successful Florida pension copy. Save, record the Current projection ID from the ledger's Technical information, choose **File → Save Current as Baseline** and save again.
2. Change residence to Texas in Tax Configuration, keep Detailed and NIIT Off, and **Apply Configuration**. The previous result should remain available as outdated. Recalculate and record the new ID. For this edit use the **Florida pension row** above for both states. Texas is now Current and Florida is Baseline.
3. Save, then **Save As** a new working file. Exit the application, relaunch and open the new file. Wait for both results. Verify both IDs, state names, tax funding and conversion entries in the ledger. Check the selected result in View Yearly Details.
4. From Results use **Export → View PDF** and **Save PDF**. Open the saved PDF. Compare the selected projection ID, residence, detailed method, state zero, NIIT omission, Brokerage disclosure, conversion and actual annuity recovery. The state table may label the adapter's method “Simplified estimate”. The accepted policy must still identify Detailed State Calculations.
5. **Swap Current and Baseline**, save, close and reopen. Repeat the role, ledger and PDF checks with Florida Current. Swap back, save, close and reopen. Texas should again be Current. Both IDs must follow the original results throughout.

## 3. Check refusals without losing history

On a copy of the saved two-role file, change only NIIT to On, apply and recalculate. Expect a refusal. Confirm the stored Texas result still reports NIIT omitted and both IDs survive Save and Open. Restore NIIT Off and try Illinois with the same income profile. Expect refusal and no replacement result. On a separate copy try Michigan. Its existing Brokerage or annuity restriction must still prevent publication. A refusal must never silently select another tax method.

## Owner record

| Category | Result | Observations or IDs |
|---|---|---|
| Three calculations, attribution, basis and funding | PASS | None |
| Calculated state zero, NIIT omission and preference independence | PASS | None |
| Save, Save As, exit and Open with both roles | PASS | None |
| Both Swaps, ledger, Yearly Details and both PDF actions | PASS | None |
| Refusals and retained history | PASS | None |

Certification tag `aledrix-state-restore-2a-group-b-certified`.
