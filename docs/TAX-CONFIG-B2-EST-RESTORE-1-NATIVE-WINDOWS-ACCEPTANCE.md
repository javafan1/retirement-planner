# EST-RESTORE-1 · Native Windows acceptance

**26 December 2026 · PASS (3/3).** The owner confirmed all three checks below passed on native Windows. Certification covers the implemented single-person T03 scope only. Tag `aledrix-tax-config-b2-est-restore-1-certified`.

## Procedure used

Use disposable copies of the three synthetic California files in `target\est-restore-1`, created by `EstimatorDesktopTest`. Keep saved plans with their projection folders. These files already select ESTIMATOR and NIIT OFF.

- [x] **Recalculate.** Open `I03null-CA.json`, `I03bas-CA.json` and `I03adv-CA.json` in turn. Select **Results → Recalculate Projection**. Each should show California, ESTIMATOR and NIIT Not Modeled. In 2026 check $1,800.95 state tax, $3,222.86 federal tax and $5,023.81 tax funding. Check the IRA debit in the Account Projection Ledger. No mode selection should be necessary.
- [x] **Review and preserve history.** On the Advanced copy use **Save As** and **File → Save Current as Baseline**. In **Planning Mode & State Taxes**, save a draft at 3%. Recalculate should request review and keep the prior result. Choose **Review and Apply**, then recalculate. State tax should decrease. Save, close and reopen. Use **Swap Current and Baseline** twice, saving between swaps. Verify the 4% and 3% estimates follow the selected result in Details, View PDF and Save PDF.
- [x] **Residence.** On another copy choose New York. Review should wait for the residence change to be applied. After applying it, check the residence mismatch. Recalculate must require review before publishing a new estimate. Confirm the saved policy and legacy preference remain unchanged.

[Scope and automated evidence](TAX-CONFIG-B2-EST-RESTORE-1-STATE-TAX-ESTIMATOR-RESTORATION.md)
