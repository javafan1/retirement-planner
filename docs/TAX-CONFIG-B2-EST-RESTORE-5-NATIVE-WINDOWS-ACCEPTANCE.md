# EST-RESTORE-5 · Native Windows acceptance

**Passed 3 of 3.** The owner confirmed all three native Windows workflows passed. Recorded 27 December 2026 for the [EST-RESTORE-5 certification](TAX-CONFIG-B2-EST-RESTORE-5-CONDITIONAL-INCOME-AND-ANNUITIES.md). Use disposable copies of the three synthetic plans in `target\est-restore-5`. The [history test](TAX-CONFIG-B2-EST-RESTORE-5-CONDITIONAL-INCOME-AND-ANNUITIES.md#verification) creates them. Each uses independent ESTIMATOR, Michigan at 4.25%, NIIT OFF and no deduction. Use **Results → Recalculate Projection** and **Yearly Details**. Dollar amounts below exclude Medicare from the Expenses column.

- [x] **Partial opening.** Open `single.json`. In Income Sources, verify that the annuity editor shows the contract without a detailed-state refusal. Cancel the edit. Recalculate. July–December 2026 income is $10,200, with no January lump sum. State tax is $188.70 at 50% pension/annuity inclusion. In View PDF, check $4,320 investment recovery and $5,680 remaining. Recovery ends in 2027. All $14,400 of 2028 annuity payments are taxable.
- [x] **Both death directions.** Run `Primary.json` and `Spouse.json`. The filename names the person who dies in 2029. Both plans should match the table. In the PDF, the other person receives $6,000 recurring income, a $10,000 taxable lump and $10,000 excluded principal in 2029. Only the recurring payment continues alongside Social Security and the annuity.

| Year | Income | Expenses | Annuity recovery | Taxable annuity |
|---|---:|---:|---:|---:|
| 2028 | 41,400 | 44,600 | 8,640 | 5,760 |
| 2029 | 58,400 | 44,000 | 1,360 | 13,040 |
| 2030 | 38,400 | 44,000 | 0 | 14,400 |

- [x] **Change inclusion and restore.** On either married example use Save As, then **File → Save Current as Baseline**. Change only **Pension/annuity inclusion** from 100% to 0% in Planning Mode & State Taxes. Review and Apply, recalculate and save. The 2029 state tax falls from $1,298.38 to $744.18. Income and recovery stay fixed. Close and reopen the saved plan, keeping its projection folder alongside it. Expect $744.18. Swap Current and Baseline twice, saving each time. Expect $1,298.38 then $744.18. Confirm View PDF and Save PDF agree on the current state tax, recipient, excluded principal, investment recovery and premium.

These results cover the three workflows above. The inclusion change and restore check required one of the two married examples.
