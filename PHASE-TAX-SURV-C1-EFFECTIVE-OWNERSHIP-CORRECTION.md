# TAX-SURV-C1 — Effective ownership in restored Schema 19 results

## Finding

Schema 19 identifies the federal-only Roth employer financial contract. It predates TAX-SURV-C, and results generated before and after TAX-SURV-C can both display Schema 19. “Current (accepted)” identifies the active accepted result that matches the plan inputs. “Restored from saved results” identifies the source of the displayed graph. Neither label establishes the taxable/cash policy version.

A pre-policy Schema 19 snapshot with no annual `taxableSuccession` evidence displays the frozen original taxable/cash owners, even when the same result carries retirement successor evidence. This explains how the reported combination can occur without a fresh projection defect. The reported snapshot was not supplied for inspection and only synthetic plans were used, so its actual evidence and creation version remain unverified.

## Effective ownership in the synthetic spouse-first scenario

The modeled death boundary is January 1, 2033. The values below apply separately in 2033, 2034 and 2035.

| Account | Original owner | Fresh effective owner | Pre-policy displayed owner |
|---|---|---|---|
| Savings | SPOUSE | PRIMARY | SPOUSE |
| Treasury Bills | SPOUSE | PRIMARY | SPOUSE |
| Brokerage | JOINT | PRIMARY | JOINT |
| Checking | JOINT | PRIMARY | JOINT |
| Money Market | PRIMARY | PRIMARY | PRIMARY |

## Execution and history path

- `TaxableAccountSuccession.resolve` uses the shared `EffectiveHouseholdDeathView`. With Spouse deceased and Primary alive, it supplies `TAXABLE-CASH-SPOUSE-SUCCESSION-V1` for eligible SPOUSE and JOINT occurrences. An existing PRIMARY occurrence naturally keeps its owner and needs no transition marker.
- `ProjectionEngine.runProjection` attaches the authority at the annual boundary. Projected portfolio copies preserve it through growth and debits. `ProjectedPortfolio.withdrawalReceipt` adds effective payee evidence to the existing cash-flow or tax-funding receipt while keeping the original occurrence and taxable amount. Ending projected account snapshots attach the authority per eligible balance.
- `RetainedProjectionSnapshot.Annual.capture` writes optional authority on the balance. `BalanceReader` validates the strict shape. `CompleteProjectionSnapshot` replays federal-only financial graphs and checks retained authority against frozen household chronology. Its historical engine selection uses original attribution for evidence-free histories.
- `ApplicationController` opens the saved projection component and can publish it directly as the current restored result. `AccountProjectionLedgerView.refreshProjections` presents that selected snapshot. `AccountProjectionLedger` uses the selected frozen annual balance authority when present and the original owner fallback for taxable/cash rows when absent. Retirement authority is handled separately. No ownership is inferred from current editor inputs.
- `ResultsSummaryView.exportProjectionPdf` exports the selected validated result, and `ProjectionPdfExporter.writeTaxableSuccession` prints the original and effective owners when the selected result contains the authority.

## Native Windows acceptance retest

1. Start the application from the workspace build containing TAX-SURV-C. Open a synthetic plan or a separate test copy. Keep the original saved result available for comparison if needed.
2. With Basic mode and state/local taxes OFF, model **Spouse dies first in 2033**, with the horizon through at least 2035. Use the five accounts and owners in the matrix, positive synthetic balances and an otherwise admitted Roth 401(k) survivor rollover for the Schema 19 case. Ensure the surviving Primary has the required Roth IRA destination.
3. Go to **Results → Recalculate Projection** and let the calculation complete. Opening the file, selecting Current (accepted), clicking a ledger year or swapping history can all display already accepted results. They do not establish fresh execution. If results are refused, resolve the displayed prerequisite before testing ownership.
4. In **Account Projection Ledger**, select the newly accepted current result and inspect 2033, 2034 and 2035. Compare both owner columns to the matrix. Verify the Accounts input owners are unchanged.
5. Use **Results → Export → View PDF** and **Save PDF**. The new selected result includes a **TAXABLE AND CASH ACCOUNT OWNERSHIP** section showing the original owner, PRIMARY and January 1, 2033 for the affected accounts.
6. Save the newly accepted result to the synthetic test file. Close and reopen it and repeat the ledger and PDF checks. If the older result was retained as a baseline, swap to it, save, then swap back. The old result retains its original owner labels and lacks the taxable/cash policy section. The new result keeps its recorded authority after reopening even though it is also labeled restored.
7. If the freshly recalculated result still disagrees with the matrix, record the application build, projection role, modeled year and whether the PDF has the ownership section. That evidence would distinguish a fresh-execution issue from legacy restoration.

## Git and scope

Preflight found main at `926d922228e4fe95ad1e6b7138bd07c498720749`, tracking local origin/main, with the pending TAX-SURV-A/B/C work and documentation edits already present. They were preserved. No private plan, staging, commit, push or native acceptance was involved. TAX-SURV-D remains outside this phase.

## Automated verification and correction scope

No fresh projection defect was reproduced. The only Java change in C1 adds `spouseFirstSchema19LedgerDistinguishesFreshAndArchivedOwners` to `ProjectionPdfExportTest.java`. The test generates a fresh and a synthetic pre-policy result under the same Schema 19 contract. It checks the actual ledger columns for all five accounts in all three years, verifies the four marked balance occurrences per year, and compares balances, federal tax, aggregate withdrawals and ordered source, purpose, gross and taxable evidence against the archived result. It exercises Save As, overwrite, reopen, both Swap directions and both production Results PDF choices. Both retained graphs remain unchanged across their restored roles. No production or historical validation code changed.

The final Java 25 offline Maven selection was `ProjectionPdfExportTest,FederalOnlyExecutionTest,TaxableCashSurvivorshipTest,SurvivorIraRothExecutionTest`, using IntelliJ bundled Maven and the project-local repository. **198 passed, 0 failures, 0 errors, 0 skipped, exit 0.** Log `target/tax-surv-c1-verified.log`. Earlier iterations corrected fixture horizon, table-label parsing and the required save between swaps. No production change triggered the C1 bounded-suite requirement. The prior C result of 6,263 passed and 35 skipped remains predecessor evidence. `git diff --check` passed and the index is empty.
