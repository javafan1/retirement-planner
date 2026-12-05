# TAX-SURV-D — Integrated taxable/cash survivorship certification

## Scope and predecessor evidence

TAX-SURV-D adds an applied-policy indicator to the Account Projection Ledger and to snapshot-backed Results PDF exports. It reuses the existing ownership resolver, funding paths and frozen account evidence. No tax, retirement, growth, withdrawal or estate formulas changed.

Preflight found main at `926d922228e4fe95ad1e6b7138bd07c498720749`, matching local origin/main, with an empty index. The A–C1 phase reports, their source and test changes, AGENTS.md and the canonical policy edits predated this phase and were preserved. No private plans were opened. TAX-SURV-B native Windows acceptance passed. The user also confirmed the targeted C1 ownership retest after recalculation. Neither confirmation establishes broader TAX-SURV-C or D native acceptance.

| Product | Financial class | Funding and receipt treatment |
|---|---|---|
| Brokerage | TAXABLE | Existing brokerage priority and unknown taxable gain. Applicable Advanced refusal retained. |
| Certificate of Deposit (CD) | CASH | Existing CASH priority and zero modeled taxable principal. Modeled liquid balance. |
| Money Market | CASH | Same CASH treatment. Deposit account model. |
| Savings | CASH | Existing CASH treatment. |
| Checking | CASH | Existing CASH treatment. |
| Treasury Bills | CASH | Same CASH treatment. Modeled liquid value. |
| Taxable Other | CASH | Checking-equivalent growth, spending and tax funding. |

| Modeled chronology | Original Primary | Original Spouse | Original Joint |
|---|---|---|---|
| Both alive | Primary | Spouse | Joint |
| Primary dies first | Spouse | Spouse | Spouse |
| Spouse dies first | Primary | Primary | Primary |
| Household terminal | Existing estate valuation | Existing estate valuation | Existing estate valuation |

Authority starts January 1 of the modeled first-death year. The ledger displays input owner and effective owner separately. Original occurrence identity, balances, rates, funding order and classification persist. Ownership alone creates no transfer, withdrawal, deposit, taxable receipt or contribution. The existing death context and terminal estate boundary still govern unsupported chronology and second-death handling.

## Frozen policy identity

The retained annual schema number describes the financial graph. It can be the same for both legacy and V1, including Schema 19. Before D, affected balance entries carried the policy string `TAXABLE-CASH-SPOUSE-SUCCESSION-V1`. An earlier result without any affected position could not identify the applied policy from that evidence.

New accepted complete projection envelopes use **version 2**, the explicit projection-level contract for V1. The annual schema IDs and wire shapes remain unchanged. The constructor validates expected authority against frozen inputs even when a version 2 result contains no affected position. Previously stored version 1 envelopes remain readable. Version 1 with positive validated authority is V1. Version 1 without that evidence remains evidence-free and displays Legacy, which makes no claim about the build that generated it. No migration or inferred authority is added to old results. Compatibility is backward-reading in the current build. A prior build that only recognizes envelope version 1 cannot restore a new version 2 result. Unknown and malformed versions, missing version on disk and contradictory version 2 ownership evidence are rejected.

The ledger label comes from the selected frozen result across years and roles. A snapshot-backed married-household Results PDF carries the same policy disclosure. The existing detailed ownership section still requires an actual successor occurrence. A V1 no-transition result has the policy disclosure and no survivor event. Existing federal-only replay still compares the full retained graph. Where there are no eligible transitions, the evidence-free replay calculation is equivalent, and the version 2 constructor independently verifies that there is no missing required transition.

## Financial and reporting certification

The bounded matrix reuses the B independent funding oracles, the C 21-occurrence and 50-state graphs in both admitted federal modes, and the C1 synthetic spouse-first case. Existing tests cover partial and multiple debits, exhaustion and structured shortfall, discretionary and recurring expenses, healthcare, Medicare, retirement-derived tax liabilities and zero taxable principal. The inherited Taxable Other controls compare state-enabled Arizona and Basic/OFF funding and conservation with original-owner monetary outcomes. Brokerage keeps the unknown-gain evidence and applicable Advanced rejection. Federal-only tests also verify the state adapter bypass. Mixed federal retirement histories exercise separate employer minima, IRA grouping, both elections, Roth conversions and Roth employer transfers independently of the taxable/cash owner.

The production Results controller tests exercise Save As, overwrite backup, reopen, both Swap directions and both PDF choices. They compare original owner and effective owner by year and bind the result UUID to the selected frozen graph. The PDF tests verify exports preserve existing history state. The added checks cover the actual ledger policy label for pre-policy and V1 selections, V1 without a transition, malformed envelope input and missing required authority. Older event-bearing results retain their original evidence.

| Execution surface | D certification boundary |
|---|---|
| Deterministic Results | Supported on existing admitted Basic and Advanced surfaces, with state OFF equivalence and bounded ON controls. |
| Social Security-only analysis | Separate benefit calculation without projected account ownership. |
| Integrated Social Security and strategy comparison | Supported through existing state-enabled admission and canonical projection routes. Detailed retained graphs use their frozen annual evidence. |
| Roth conversion analysis | Conversion scheduling and funding are covered by the existing projection regressions. No standalone Roth analysis surface was identified for certification. |
| Longevity and Monte Carlo | Existing admitted scenario contexts and terminal conventions. Fixed-seed comparison and override control covered. Results stored only as aggregates do not support reconstructing per-account authority. |
| Fresh federal-only analyzers | Existing explicit disablement retained. No fallback to state-enabled projection. |
| Historical analyzer replay | Existing frozen association and supported detail formats only. No new version 2 complete-envelope requirement for aggregate analyzer histories. |
| Excluded high-cost surfaces | Bounded selector exclusions remain in effect. No broad distribution, capacity or performance certification. |

## Modeling Policy Documentation Impact and DOC-1 reconciliation

The canonical governance section and DOC-1 item 4 defer canonical reconciliation until native acceptance. Both files were inspected and preserved for that gate. Replace the preexisting taxable-account section after acceptance with the following verified scope.

> Brokerage is TAXABLE. CD, Money Market deposits, Savings, Checking, Treasury Bills and Taxable Other are CASH. Taxable Other follows Checking. All use the modeled plan return and may pay supported household spending and taxes using the configured priority. Growth changes balances without independent interest, dividend or realized-gain taxation. CASH principal is treated as nontaxable in the projection. Brokerage carries an unknown taxable gain and remains subject to applicable Advanced admission limits.
>
> For eligible married households, original ownership and occurrence identity remain frozen. The surviving spouse becomes the effective projection owner of the deceased spouse’s eligible holdings and eligible joint holdings beginning January 1 of the modeled first-death year. An individually owned living spouse account keeps its owner. The transition creates no cash movement, taxable event or new balance. Terminal valuation follows the existing estate convention. These assumptions do not verify actual title, requested transfers, spouse entitlement, a beneficiary or probate terms.
>
> The model omits cost basis, tax lots, realization, separately classified investment earnings, inherited basis adjustments, CD term or penalty accounting, Treasury discount accrual and special tax exemptions, and specialized mutual fund treatment. Pre-policy snapshots preserve their original attribution. The ledger and snapshot-backed Results PDF identify V1 from the accepted envelope or earlier validated authority. Analyzer capability remains subject to execution admission.

DOC-1 should add the seven-account taxonomy, modeled succession and funding, version 1/2 envelope compatibility, immutable role and PDF controls, existing Advanced and analyzer refusals, and the exact distinction between automated certification and native acceptance. Retain deferred investment taxation, FED-D4 opening inherited retirement accounts and the broader FED-D5 roadmap outside this scope.

## Native acceptance checklist

1. Use a synthetic married household with all seven account types and mixed owners. Create a fresh no-death result. Confirm **Taxable/cash survivorship: V1** and original owners throughout.
2. Create and recalculate both first-death directions. Verify the original owner input, survivor effective owner, joint transition, ending balances, ordinary funding and tax-funding receipts in the death year and subsequent years.
3. Open a preserved synthetic pre-policy result. Confirm **Legacy (not modeled)**. Swap with a V1 result and save before swapping back. Change selected years and confirm the label follows the selected frozen result.
4. Compare state selections with state taxes OFF. Check admitted Basic and Advanced CASH cases, Brokerage’s applicable refusal, Taxable Other’s Checking parity, and an admitted state-enabled control.
5. Save As, close, reopen and check the accepted and baseline roles. View and Save PDF for both roles and for no-transition V1. Confirm the report agrees with the ledger and History gains no export-only record.
6. Use a mixed retirement household to verify RMDs, Roth and retirement elections. Run a supported state-enabled seeded analyzer control. Confirm fresh federal-only analyzer availability follows the existing restrictions.

Native Windows acceptance of D is pending. No subsequent phase was started.

## D change inventory and verification command

Production changes are in `app/projection/CompleteProjectionSnapshot.java`, `ui/controller/ApplicationController.java`, `ui/views/AccountProjectionLedgerView.java`, `ui/views/ResultsSummaryView.java`, `app/export/ProjectionPdfReport.java` and `app/export/ProjectionPdfExporter.java`. The JavaFX regression extensions are in `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`. Earlier pending source, tests and documentation were preserved. D adds this report and leaves the canonical and DOC-1 edits pending native acceptance.

Java is Eclipse Temurin 25.0.4.1+1. Both runs use IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven with `-o -Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`. The focused command uses `-Dtest=ProjectionPdfExportTest,ProjectionSnapshotPersistenceTest,FederalOnlyExecutionTest,TaxableCashSurvivorshipTest,SurvivorHouseholdPoolingCharacterizationTest,SurvivorIraRothExecutionTest,MonteCarloStrategyComparisonTest,LedgerTraditionalAuthorityTest test`. The bounded command uses the trimmed literal contents of `target/r2a4-suite-selector.txt` as `-Dtest`, then `test`. Its starting SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`.

Earlier focused iterations caught a checked exception inside the JavaFX test callback and accidental concatenation into the existing retirement disclosure. The new PDF row now uses a separate presentation field, with retirement disclosure assertions retained verbatim.

Focused verification passed **295 tests**, with zero failures, errors or skips and Maven exit **0** in 1 minute 4 seconds. Log `target/tax-surv-d-certified-focused.log`. The existing retirement disclosure checks passed with their original exact expected text.

The first bounded run detected one single-person PDF regression. The optional married-household survivorship disclosure appeared in that report, contrary to the existing single-person export contract. The PDF row now applies only to frozen married-household results. The ledger remains an immutable policy indicator for the selected projection. The single-person PDF assertions were preserved and added to the final focused command. Earlier bounded log `target/tax-surv-d-bounded.log`.

Final focused verification appended `SinglePersonHouseholdUiTest` to the listed selector. It passed **305 tests**, zero failures, errors or skips, exit **0**, in 1 minute 24 seconds. Log `target/tax-surv-d-final-certified-focused.log`. The first bounded run totaled 6,299 cases, 6,263 passed, 35 skipped, one error and exit 1. The final rerun uses the same selector and writes `target/tax-surv-d-final-bounded.log`.

Final unchanged bounded verification ran **6,299 tests**. **6,264 passed**, **35 skipped**, **0 failures**, **0 errors**, Maven exit **0**, duration **10 minutes 30 seconds**, no timeout. The ending selector hash matched the starting hash. The original worktree modifications were preserved. `git diff --check` and the separate report whitespace check passed. The index is empty. No Git history operations or native Windows D acceptance were performed.
