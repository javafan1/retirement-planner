# EST-RESTORE-3 · Native Windows acceptance

**26 December 2026 · Passed 3 of 3.** The owner confirmed all three native Windows workflows passed for EST-RESTORE-3. No discrepancies were reported. The certified checkpoint is `aledrix-tax-config-b2-est-restore-3-certified`.

## Accepted workflows

To reproduce these checks, use disposable copies of the three synthetic plans in `target\est-restore-3`. Run the current build and keep each plan with its projection folder. All three have an accepted Michigan estimate of 4.25%, NIIT OFF and no opening deduction. The [implementation report](TAX-CONFIG-B2-EST-RESTORE-3-REMAINING-ACCOUNTS-AND-FUNDING.md#verification) lists the sample generators.

- [x] **Compare the actual payers.** Open each single plan and select Results → Recalculate Projection. Both should show $1,378.48 state tax and $1,712.18 federal tax for 2026. Check the Account Projection Ledger against the table. In Yearly Details, confirm the Brokerage basis warning.

| Plan | Spending including Medicare | Tax funding |
|---|---|---|
| `mixed.json` · Tax Deferred First | SEP IRA $32,434.80 | Money Market $1,000, Brokerage $1,500, Roth 403(b) $590.66 |
| `taxable.json` · Taxable First | Money Market $1,000, Brokerage $1,500, SEP IRA $29,934.80 | SEP IRA $2,500, Roth 403(b) $590.66 |

- [x] **Check the July opening.** Recalculate `opening.json`. The married household has a $60,000 annual RMD and $2,550 state estimate. The ledger should distinguish $20,000 paid earlier from $40,000 withdrawn now. SEP pays $16,000. SIMPLE, Traditional 403(b) and governmental 457(b) each pay $8,000. The 401(k) was already satisfied.
- [x] **Check saved evidence.** On the recalculated `mixed.json`, use Save As and File → Save Current as Baseline. Apply a $10,000 starting deduction in Planning Mode & State Taxes and recalculate. Save, close and reopen. State tax should be $953.48 and the Roth tax debit $165.66. Swap twice, saving each time. Expect the original figures, then the edited figures. Check View PDF and Save PDF for the selected state tax, Brokerage warning and NIIT status.

Acceptance covers these three workflows. Earlier residence and pension checks retain their original evidence.
