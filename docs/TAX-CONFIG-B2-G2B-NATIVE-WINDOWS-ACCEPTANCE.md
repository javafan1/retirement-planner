# G2B · Native Windows acceptance

**21 December 2026 · G2B certified.** The owner confirmed that all three native Windows workflows passed. Certification tag `aledrix-tax-config-b2-g2b-certified`.

## Acceptance procedure

Use the synthetic files in `target\b2g2b\windows`. Work on Save As copies. Leave the mode and state preference unchanged. Recalculate each plan and check **State income tax: OFF** and **NIIT: CALCULATED**. All three calculate zero NIIT.

- [x] Open `I02null-MI-product-SEP_IRA-PRIMARY.json`. In 2026 check $1,945.65 federal tax, $2,434.80 Medicare and $465,619.55 ending investable assets. Check $431,239.09 at the end of 2027. Use **View PDF** and confirm the policy and figures.
- [x] Open `I02bas-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY.json`. Check $30,094.02 total RMD in 2037. In 2038 verify $34,870.85 before the $404,501.83 rollover and $44,856.59 total RMD. Confirm **Spouse as Owner** and the original 401(k) in the ledger. Use **Save PDF** and check the minimum and transfer.
- [x] Open `I02null-MI-successSpouseDiesRmdPostReserveBen-SIMPLE_IRA-SPOUSE.json`. Check **Spouse as Beneficiary**, Primary as recipient, $36,065.77 RMD and $563,243.31 ending investable assets in 2037. Save Current as Baseline, add $100 to joint Checking, recalculate and Save. Save As a second copy, close and reopen. Swap twice, saving each time. Confirm $563,243.31 returns first, then the edited result. Both roles should retain calculated NIIT and the beneficiary election.

The files contain frozen inputs only. With the local comparison evidence present, `node target/b2g2b/check.cjs` recreates them. [Phase report and limits](TAX-CONFIG-B2-G2B-STRICT-SPECIALIST-FEDERAL-NIIT-RESTORATION.md)
