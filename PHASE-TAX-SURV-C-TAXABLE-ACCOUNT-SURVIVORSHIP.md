# TAX-SURV-C — Taxable and cash account survivorship

## Scope and baseline

TAX-SURV-C derives a year-specific effective owner for the same seven original account occurrences used by TAX-SURV-B. The confirmed TAX-SURV-B native acceptance and its 6,253 passed tests are predecessor evidence. This phase began on main at `926d922228e4fe95ad1e6b7138bd07c498720749`, tracking local origin/main with an empty index. The accepted TAX-SURV-B changes, its report, the TAX-SURV-A-R1 report and preexisting AGENTS and canonical modeling-policy edits were already present. No private plan was opened.

| Household state | Original Primary | Original Spouse | Original Joint |
|---|---|---|---|
| Both alive | Primary | Spouse | Joint |
| Primary died first, Spouse alive | Spouse | Spouse | Spouse |
| Spouse died first, Primary alive | Primary | Primary | Primary |
| Household terminal | Existing estate valuation | Existing estate valuation | Existing estate valuation |

Brokerage remains TAXABLE. Certificate of Deposit, Money Market, Savings, Checking, Treasury Bills and Taxable Other remain CASH. Taxable Other retains Checking-equivalent behavior. These are planning assumptions about whole-account spouse succession and eligible joint assets. Probate, account agreements, beneficiary disputes and other legal exceptions remain outside the model.

## Execution architecture

`TaxableAccountSuccession` resolves `TAXABLE-CASH-SPOUSE-SUCCESSION-V1` from the existing `EffectiveHouseholdDeathView`. It records the modeled death year, decedent and surviving spouse. `ProjectedPortfolio` carries that annual context while sharing the existing balance occurrences. No source account, identity, input owner, balance or rate is changed as part of the transition. Only occurrences originally held by the deceased or jointly receive the authority. Single-person households, living individual owners and simultaneous or terminal death states receive no successor. Explicit reliable pre-opening timing can establish a survivor at opening. Missing configured death years and an absent spouse's death are refused by existing chronology validation.

The transition is applied from January 1 of the modeled death year. Runtime ownership flows through the same allocator for ordinary cash flow and iterative tax funding. `IncomeSourceAttribution` permits the changed payee only for a positive original CASH or TAXABLE withdrawal eligible under that authority. It retains the original account reference, tax treatment, funding purpose and annual context. CASH still has explicit zero taxable principal. Brokerage still has an unknown gain component and retains Advanced refusal. No new source, transfer, income, contribution, estate haircut or funding order was introduced.

No state adapter, retirement election, RMD, Roth conversion, Social Security or Medicare policy was rewritten. Ownership depends on the canonical effective timeline, independent of the federal mode and state settings. On the state-disabled route, the established federal-only adapter bypass remains in use. State-enabled calculations still pass through their existing jurisdiction and source admissions.

## Frozen history and visible authority

The optional `taxableSuccession` field on a retained annual account balance carries the version and date for the original occurrence. Its absence leaves older histories on their original owner attribution. The existing numbered schemas keep their retirement meanings. The balance reader accepts the prior two-field form and strictly validates the new field. A marked complete snapshot independently derives expected authority from the frozen household chronology and checks each affected occurrence and annual inventory. Federal-only results also replay and compare the entire annual graph. Evidence-free histories select the legacy-owner calculation for exact replay and do not infer authority from current editor inputs. Source rows restore the retained effective payee from the associated balance authority, with amount, tax and source validation.

The existing account ledger displays original owner and effective owner separately. Spending and tax-funding activity uses the survivor label when applicable. Results View PDF and Save PDF use the selected frozen result, which shows the ownership transition and year without inventing a receipt. Legacy results without the optional authority retain their original labeling.

## Analyzer and Monte Carlo boundaries

State-enabled integrated Social Security and seeded Monte Carlo execution that reaches `ProjectionEngine.projectWithOutcome` uses the shared resolver and its scenario override. Mortality terminal valuation uses the existing terminal cutoff with no new successor after the household ends. Social Security-only analysis does not project the portfolio. Existing UI gates continue to disallow fresh federal-only Social Security and Monte Carlo analysis. This phase does not add federal-only analyzer dispatch, new analyzer admissions, or a new independent reconstruction for formats that store aggregate outcomes rather than annual accounts. Detailed retained analyzer graphs store optional authority in the same annual balance format. Their existing input and payload bindings remain in place.

## Modeling Policy Documentation Impact

After native acceptance, reconcile the preexisting **Taxable Account Growth, Taxation, and Survivorship** text and DOC-1 with the actual implemented scope. List the seven products and separate CASH principal from Brokerage unknown-gain treatment. Describe original versus effective owner, the first-death boundary, non-owner death, terminal behavior and readable pre-policy history. Make clear that the modeled spouse entitlement is a planning assumption and that a change of owner is economically neutral. Retain the limitations on deposit interest, dividends, realized gains, investment basis, inherited basis, special product rules and Advanced Brokerage. Distinguish deterministic federal-only support from separately admitted analyzers. The living documents were left at their preflight contents.

## Native Windows acceptance checklist

1. Create a synthetic married household with all seven account types. Include two identical display names, positive and zero balances, and Primary, Spouse and Joint input owners. Set a small positive plan return. Verify a no-death projection uses the input owners.
2. Model Primary first, then Spouse first, each followed by several survivor years. Confirm the original account inventory and owners remain unchanged in Accounts. Check the ledger before and after January 1 of the death year. Verify the living individual owner's treatment and the joint account becoming survivor-owned. Check identical occurrence count and no transfer debit, credit or income.
3. Configure recurring, discretionary and healthcare spending. Exercise both strategy choices, Medicare, partial debits, multiple accounts, depletion and an insufficient-funds case. Fund a conversion or taxable retirement distribution from inherited CASH and check spending and tax debit amounts separately. Verify positive Brokerage debits retain unknown taxable gain in Basic and refuse under the applicable Advanced boundary. Verify an admitted CASH-only Advanced result.
4. With state/local tax OFF, select several jurisdictions and compare balances, RMDs, conversions, taxes, Medicare and funding. Repeat a supported state-enabled control. Use a mixed retirement fixture and check both inheritance elections leave taxable/cash effective ownership independent of retirement authority.
5. Save As, reopen, overwrite with backup, and switch History in both directions. Exercise Results View PDF and Save PDF on both roles. Verify original versus effective owner and exact selected-result values. Verify no extra history appears after export. Open an older history and confirm it retains its original attribution.
6. Exercise an otherwise admitted state-enabled fixed-seed analyzer scenario with a supported death override. Compare the selected scenario with its deterministic evidence. Confirm a fresh federal-only analyzer remains unavailable.

## Change inventory

Production files for this phase: `TaxableAccountSuccession.java`, `ProjectionEngine.java`, `ProjectedPortfolio.java`, `ProjectedAccountSnapshot.java`, `ProjectedWithdrawalAllocator.java`, `IncomeSourceAttribution.java`, `RetainedProjectionSnapshot.java`, `CompleteProjectionSnapshot.java`, `AccountProjectionLedger.java`, and `ProjectionPdfExporter.java`. Test files: `TaxableCashSurvivorshipTest.java`, `FederalOnlyExecutionTest.java`, `ProjectionPdfExportTest.java`, `MonteCarloStrategyComparisonTest.java` and `SurvivorHouseholdPoolingCharacterizationTest.java`. No Git staging or history operations were performed.

Native Windows acceptance is pending. TAX-SURV-D remains separate for integrated certification and documentation reconciliation.

## Automated evidence

- The seven-product matrix exercises 21 distinct occurrences with identical names, both death directions, Basic and Advanced, and all 50 selected states with taxes OFF. The Advanced matrix keeps Brokerage balance at zero under existing admission rules and uses a separate positive-Brokerage refusal control. Tests compare account balances, ending household assets, federal tax and Medicare against the legacy-owner execution, and check exact affected owner, date, occurrence and CASH receipt treatment.
- The opening-year fixtures exercise inherited Taxable Other funding for recurring spending and federal tax on a Roth conversion, with both death directions. The Arizona controls compare positive state tax, federal tax, conversion and balances to the corresponding legacy-owner run. The same account supplies separate spending and tax-funding receipts without changing its tax class.
- The production Results workflow covers a mixed retirement household with all seven taxable/cash types, stable original occurrence identities, both retirement elections across Swap, disk reopen and overwrite backup. Mutations of the retained authority's year, survivor, policy and occurrence duplication refuse. An evidence-free federal snapshot round-trips and replays with original attribution. Both View and Save use the selected frozen result.
- The canonical lifetime resolver tests opening-year authority from a proved earlier death, simultaneous death, terminal second death, a single-person household and invalid absent-spouse timing. The fixed-seed comparison control checks a configured-death run against direct scenario-override execution.
- Earlier focused attempts exposed the need to preserve legacy snapshot encoding, plus fixture assumptions about Brokerage admission, spend order, PDF owner label casing and the lifetime path's two-person Social Security prerequisites. The final run uses admitted synthetic fixtures. No financial formulas or prior monetary oracles were weakened.

The first complete bounded run finished with 6,298 cases, 6,260 passed, 35 skipped, three failures and zero errors. Two legacy characterization assertions expected withdrawals to keep the original or Joint payee after death. They now verify both the preserved original owner and the approved survivor payee. The third failure was validation ordering for a tampered retirement history. Retirement replay again supplies its established typed refusal before the separate taxable chronology check. The correction did not change monetary calculations or expected values. Initial bounded log `target/tax-surv-c-bounded.log`.

## Verification commands

Java was Eclipse Temurin 25.0.4.1+1. Maven was IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven, invoked with `-o -Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`.

- Focused used `-Dtest=TaxableCashSurvivorshipTest,MonteCarloStrategyComparisonTest,SurvivorHouseholdPoolingCharacterizationTest,SurvivorIraRothExecutionTest,FederalOnlyExecutionTest,ProjectionPdfExportTest,ProjectionSnapshotPersistenceTest test`. All 287 cases passed, zero skipped, failures or errors, exit 0. Log `target/tax-surv-c-release-focused.log`.
- The bounded invocation uses the unchanged trimmed `target/r2a4-suite-selector.txt` as the `-Dtest` argument, followed by `test`. Its starting SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its existing exclusions include benchmark, performance, capacity and selected longevity, distribution and measurement tests. The log is `target/tax-surv-c-release-bounded.log`.

The final bounded suite ran **6,298 tests**, with **6,263 passed**, **35 skipped**, **zero failures**, **zero errors**, and Maven exit **0**. It finished in 10 minutes 26 seconds without a timeout. The ending selector hash matched the starting hash. `git diff --check` and the direct whitespace check of the added files passed. Test logs remain in ignored build output. The Git index is empty and the preexisting implementation and documentation changes remain present.
