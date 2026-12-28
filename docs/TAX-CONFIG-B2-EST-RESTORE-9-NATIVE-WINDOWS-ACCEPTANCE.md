# EST-RESTORE-9 · Native Windows acceptance

**28 December 2026 · EST-RESTORE-9 and R1 certified together.** The owner confirmed that all eight native Windows checks passed, four for each phase.

## EST-RESTORE-9 · Bounded estimator NIIT
 Use disposable copies of the five synthetic JSON files in `target\est-restore-9`. They already select ESTIMATOR and NIIT ON. Leave the application preference for legacy plans unchanged. Run **Results → Recalculate Projection** after opening each plan or applying edits. See the [implementation report](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md#verification) for regeneration.

- [x] **Positive limited-scope NIIT.** Open `Positive.json`. Results should say ESTIMATOR and limited scope. Check the exclusion tooltip and 2030 Yearly Details. Expect MAGI $300,000, federal $49,686.88 including NIIT $218.88, state $12,750 and Medicare $10,639.20. The Brokerage ledger should show $16,239.20 for spending and $62,436.88 for tax. Check **View PDF** and **Save PDF** for the selected ID, NIIT and excluded Brokerage income and gains.
- [x] **All 18 products and survivor access.** In `Owner.json` the primary dies. In `Beneficiary.json` the spouse dies. Each has $72,000 RMD, $3,600 estimated state tax and calculated zero NIIT in 2040. In 2041 check four employer minimums and three tax-free Roth transfers. Owner has four pretax rollovers and $92,035.59 RMD. Beneficiary has no pretax rollover and $103,405.39 RMD. In `Successor.json` check the 2041 ledger for the spouse's SEP IRA, primary as effective owner, primary Roth destination and federal taxable income within one cent of $120,000.
- [x] **Saved results.** Use **Save As** on `Owner.json` and **File → Save Current as Baseline**. Set the estimator deduction to $10,000, Apply, recalculate and Save. Close and reopen. Expect $3,100 state tax in 2040. Swap Current and Baseline twice, saving and reopening after each swap. Expect $3,600 then $3,100. Check the election, scope, ledger and PDF follow the selected result.
- [x] **Scope and refusal.** In a fresh `Positive.json` copy, zero the $100,000 Brokerage balance. Expect strict calculated NIIT $218.88 without the limited-scope label. In `Retained.json` first confirm a bounded result with retained growth in 2027. Zero its $100,000 Brokerage balance. Recalculation must refuse unclassified retained growth and preserve the previous result without switching NIIT off. Restore the balance and recalculate to recover.

## R1 · Switch Federal NIIT without editing JSON

Use fresh copies. In **Planning Mode & State Taxes**, check the saved plan policy separately from the application preference for legacy plans.

- [x] **Cancel and File Save.** Open `Positive.json`, recalculate and save Current as Baseline. Select OFF and Cancel. Expect ON. Select OFF again and use File → Save without applying. Close and reopen. Expect ON and the original $218.88 result.
- [x] **OFF and ON.** Select OFF and Apply Configuration. Check that residence, State Tax Estimator and reviewed inputs remain unchanged. Current needs recalculation. Run Results → Recalculate Projection and expect NIIT Not Modeled. Save As, close and reopen. Swap twice and check the ON limited-scope and OFF results in turn. Select ON, apply and recalculate. Expect limited scope and $218.88 again.
- [x] **Zero and refusal.** In `Owner.json`, switch OFF and back ON, applying and recalculating each time. Distinguish Not Modeled from calculated $0. In `Retained.json`, repeat the refusal check above with ON selected. Confirm ON remains selected after refusal.
- [x] **State Taxes OFF.** On an existing explicit independent State Taxes OFF plan with supported income, switch NIIT, apply and recalculate. Save and reopen, then switch back. The state method stays OFF. Legacy plans and Detailed State Calculations must have no editable Federal NIIT selector.

Record any mismatch using only synthetic data. EST-RESTORE-10 has not started.
