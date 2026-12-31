# Group C-D1 annual evidence

**C7 uses existing V4 annual 9.** The [matrix](STATE-RESTORE-2A-GROUP-C-D1-ADMISSION-MATRIX.md) compares V4 annual 16 Off and annual 21 Estimator controls. The outer authority, provenance rules, annual record definitions, codecs and migration behavior are unchanged. Annual 22 is untouched.

## Evidence path

1. The accepted independent inputs freeze the plan, including the election, schedule version, dates, frequency, target, RMD policy, optional source policy, ownership, opening facts and applicable rules. Disabled NIIT supplies no NIIT receipt. The immutable plan document is compared before and after execution.
2. The existing direct death-year selection calls `captureSpousalIraDeathYear`. Annual 9 records original account occurrences, opening balances and RMD data, annual amounts, source and destination references, effective recipient, separate Beneficiary obligation, closing balances, tax decisions, premiums and settlement. The source index plus effective owner and destination distinguish original and successor transfers. Shortfall follows from requested and actual amounts.
3. `CompleteProjectionSnapshot.replayIndependentTaxPolicy` executes the frozen inputs, compares provenance and the entire recaptured annual graph, and checks assets, summaries and people. Restored live receipts recover successor authority from the frozen election and chronology. The schedule and totals shown in reports come from the accepted snapshot. No election or authority is inferred from a label.
4. The ledger checks opening plus recorded inflows less recorded outflows against each closing balance. The death-year debit does not permit ordinary spending or conversion of the deceased account. Subsequent rows preserve the original identity and show the survivor's effective role.

## Michigan permanent worksheet

These zero-growth fixtures use 808,000 in the deceased IRA, 100,000 in the survivor IRA, 100,000 in joint Checking and 10,000 in the survivor Roth. The projection starts January 1, 2040. The original owner's birth year is 1960 and the survivor's is 1970. Values below are dollars, rounded for presentation. Tests compare retained precision.

| Annual fact | 2040 both | 2041 Owner | 2041 Beneficiary |
|---|---:|---:|---:|
| Filing status | Joint | Single | Single |
| Required / distributed during projection | 40,000 | 0 | 42,666.67 |
| Distributed before projection | 0 | 0 | 0 |
| Requested / actual survivor conversion | 20,000 | 20,000 | 20,000 |
| Primary conversion / shortfall | 0 | 0 | 0 |
| AGI and Medicare MAGI | 60,000 | 20,000 | 62,666.67 |
| Federal tax | 2,840 | 390 | 5,340.00 |
| Michigan deduction | 20,000 | 20,000 | 20,000 |
| Michigan tax | 1,198.50 | 0 | 1,562.58 |
| Medicare, one covered person | 2,434.80 | 2,434.80 | 2,434.80 |
| Tax funding withdrawal | 0 | 390 | 0 |
| Former decedent IRA closing | 768,000 | 768,000 | 725,333.33 |
| Survivor original IRA closing | 80,000 | 60,000 | 60,000 |
| Joint Checking closing | 100,000 | 100,000 | 100,000 |
| Survivor Roth closing | 30,000 | 50,000 | 50,000 |
| Retained non-qualified closing | 33,526.70 | 30,701.90 | 66,855.99 |
| Ending investable | 1,011,526.70 | 1,008,701.90 | 1,002,189.32 |

The 2040 mandatory withdrawal is 808,000 / 20.2. The 2041 Beneficiary obligation uses the previous projected 768,000 / 18.0. Neither is attributable to the survivor's own cutoff. In 2040, 40,000 less premiums and both taxes leaves 33,526.70 retained once. Owner 2041 uses that balance for Medicare and tax. Beneficiary 2041 retains the unspent remainder of the separate minimum. No extra cash pool or double deduction is applied.

## Boundary evidence

- The survivor born in 1965 owes 10,000 on a prior 246,000. Combined minimum is 50,000. Prepaying 10,000 reduces the projected debit to 40,000 and leaves the cutoff intact. All three policies are exercised with paid and unpaid survivor amounts and both elections. Existing positive-to-zero and prior-event tests distinguish Skip from Permanent.
- A 120,000 fixed request can move only 100,000 in the death year. Shortfall is 20,000 and AGI is 140,000. In the 60,000 annual Owner example the second transfer uses the remaining 40,000 original principal before 20,000 eligible successor principal. Michigan allows only the 40,000 original amount. The corresponding original-only Beneficiary request leaves 20,000 unfilled.
- In both death directions, the funded tests exhaust original capacity and use the eligible Owner IRA for spending, conversion and tax funding. For each strategy a second fixed run at the executed amount reproduces the complete annual graph. Medicare reprices above the first tier. The funded 22% case also passes production persistence and the PDF workflow.

| 2041 strategy | Taxable target | Actual conversion | Tax funding | Medicare |
|---|---:|---:|---:|---:|
| 12% | 50,400 | 31,276.40 | 8,375.50 | 2,434.80 |
| 22% | 105,700 | 70,911.75 | 22,891.75 | 3,583.20 |
| 24% | 201,775 | 134,638.77 | 50,032.94 | 8,790.00 |
| Custom | 120,000 | 81,172.00 | 26,931.50 | 3,583.20 |

Taxable targets are met within one cent. These amounts are outputs of the existing funded solver. Michigan marks successor conversion, ordinary spending and funding receipts unverified and allows no deduction on them.

## Integrity and desktop evidence

- `DetailedRetirementEvidenceTest` round-trips both permanent snapshots through the production codec and rejects altered state tax, omitted state or Medicare, balances, injected NIIT, schema changes, opening prior balance, requested/actual and owner amounts, RMD splits, funding, retained cash, successor treatment, recipient, account, destination, missing transfer and altered qualification. The Beneficiary case also rejects an omitted obligation and a changed divisor.
- `StateAdmissionTest.verifyHistory` runs Save As, save baseline, edit, recalculate, Save, Save As, close by starting a new plan, reopen and save both Swap directions. Both permanent profiles and a funded successor case check identity, frozen inputs, roles, policy, annual equality, disclosures, ledger and replay.
- `ProjectionPdfExportTest.scheduledReportsFollowBothSavedSwaps` covers the four direction/election cases and funded successor case. Each compares Michigan and Florida roles through three reopened states including both saved Swaps. The actual Results Summary View PDF and Save PDF actions produce matching extracted text for each role, with the expected projection ID, applied election, schedule, effective transfer, totals and state tax. The ledger displays the accepted ID and conversion disclosure. The JavaFX configuration test checks recalculation, retained roles on refusal and the yearly policy header.
- [Owner-operated Windows checks](STATE-RESTORE-2A-GROUP-C-D1-NATIVE-WINDOWS-ACCEPTANCE.md) passed 7/7 per owner confirmation, including visual layout and interactive editing.
