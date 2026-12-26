# EST-RESTORE-4 · Native Windows acceptance

**26 December 2026 · Passed 3 of 3.** The owner confirmed all three native Windows workflows passed for EST-RESTORE-4. No discrepancies were reported. The certified checkpoint is `aledrix-tax-config-b2-est-restore-4-certified`.

## Accepted workflows

Use disposable copies of the synthetic plans in `target\est-restore-4` from [the automated history checks](TAX-CONFIG-B2-EST-RESTORE-4-SOCIAL-SECURITY-INTEGRATION.md#verification). Keep each copy with its projection folder. All use explicit ESTIMATOR, Michigan at 4.25%, NIIT OFF and no deduction. Use Results → Recalculate Projection, then Yearly Details. Figures below are dollars displayed to cents.

- [x] **Change state inclusion.** Open `single.json` and recalculate. For 2028 confirm $18,000 gross at 100% inclusion. Use Save As and File → Save Current as Baseline. In Planning Mode & State Taxes change only Social Security inclusion to 0%, Review and Apply, then recalculate. Gross stays $18,000 and federal tax remains positive.

| Inclusion | Taxable Social Security | Federal income tax | Estimated state tax | Tax funding withdrawal |
|---|---:|---:|---:|---:|
| 100% | 7,676.68 | 2,189.67 | 1,547.59 | 3,737.27 |
| 0% | 7,299.63 | 2,091.20 | 1,202.48 | 3,293.68 |

- [x] **Check both survivors.** Recalculate `Primary.json` and `Spouse.json` at 50%. The filename identifies who dies in 2029. Both show $27,000 household benefits in 2028 including the lower earner's spousal excess. From 2029 only the surviving spouse in the first plan or primary in the second receives $18,000. State tax runs $1,019.42, $1,343.65, $1,660.64 for 2028–2030. Joint filing ends after 2029. Taxable Social Security rises from $3,446.15 in 2029 to $11,552.85 in 2030.
- [x] **Check saved results.** Save, close and reopen the edited single plan. Confirm the 0% row. Swap twice, saving each time. Expect the 100% row then the 0% row. Check View PDF and Save PDF for the selected state estimate and NIIT not modeled.

Acceptance covers these T03 workflows. Earlier account-only acceptance remains in force under the incremental verification policy.