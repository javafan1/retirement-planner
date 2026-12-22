# G2C · Native Windows acceptance

**G2C certified on 21 December 2026. The owner confirmed all four native Windows tests passed.** G2C reconciled 366/366 historical T02 groups. The 84 restored scenarios include all 12 approved admission transitions. Four authority conflicts were resolved while preserving distinct strict V4 and legacy V9 evidence. All 269 focused tests passed. Zero previously supported scenarios were lost.

## Reproduction steps

Use the synthetic inputs in `target\b2g2c\windows`. Open each file, use Save As for a working copy, and recalculate without changing the legacy mode or application preference. Each result should show **State income tax: OFF** and **NIIT: CALCULATED**.

- [x] **Brokerage and positive NIIT** — Open `I02-FL-positive.json`. In 2030 verify the $294,240 conversion, $300,000 MAGI, $218.88 NIIT, $49,686.88 federal tax and $10,639.20 Medicare. Check both Brokerage debits in the ledger. Use **View PDF** and confirm the limited scope and excluded Brokerage income and gains.
- [x] **Cash growth and history** — Open `I02null-MI-singleCashGrow.json`. Check zero NIIT, excluded taxable cash growth and $474,633.01 ending assets in 2027. Save Current as Baseline, add $100 to Checking, recalculate and Save. Save As another copy, close and reopen. Swap twice and save each time. Verify the original value returns first, then the edited result, with the same scope in both roles.
- [x] **Original Roth succession** — Open `I02null-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY.json`. Verify that the deceased owner's Roth is unavailable in 2027 and becomes the spouse's on January 1, 2028. Use **Save PDF** and check the date, $580,000 ending assets in 2029 and no activity in the excluded categories.
- [x] **Strict mixed schedule** — Open `I02bas-MI-coupleSpouseDiesRmdConvertSchedBen.json`. Confirm Spouse as Beneficiary, $25,000 conversions in 2035–2037, $52,529.41 RMD in 2036 and $948,589.25 ending assets in 2037. Check calculated zero NIIT without the limited-scope disclosure.

These are input-only files verified through the production repository. With the local comparison evidence present, `node target/b2g2c/check.cjs` recreates them. [Phase report and limits](TAX-CONFIG-B2-G2C-BOUNDED-NIIT-RESTORATION-AND-AUTHORITY-RECONCILIATION.md)
