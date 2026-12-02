# R4-D5L1 — Account Projection Ledger

## Repository baseline and scope

Started on main tracking origin/main at ae652e6, with R4-D4 checkpoint 856be76 in history and an empty index. Existing R4-D5C through C5 source edits, untracked components, tests and reports were preserved. The ledger adds an inspection screen and does not change projection execution or retained schema.

## Frozen financial evidence

| Display | Source and limit |
|---|---|
| Inventory and occurrence order | RetainedProjectionSnapshot.accounts. The retained index identifies an occurrence even when names, owners or types match. Every row stays visible every year |
| Closing balance | Matching Annual.balances occurrence. Zero is displayed when explicitly recorded. Missing values remain unavailable |
| Opening balance | Prior retained year closing value, before any current-year opening transfer. For the first year, an aligned frozen input supplies the amount when the occurrence appears in the annual balance graph |
| Investment growth and contributions | Annual growth is household-level. No independent per-account growth or complete contributions journal is retained. Both are unavailable |
| Recorded money in and out | Recorded Roth conversion credits/debits, ordinary and tax-funding withdrawals, RMD receipts and schema 14 Roth employer transfers. Summary values include only recorded movements. Missing movement evidence is not zero |
| Prior RMD payment | Separately displayed as before-projection evidence. It is not an in-projection debit |
| Traditional employer rollover | Existing traditional evidence identifies an in-place ownership/tax treatment transition. No separate receiving account is invented |
| Receipts | A recorded taxable amount is shown, including a true zero. Missing taxable evidence is unavailable |
| Reconciliation | Unavailable in the absence of a complete account-level growth and movement journal. No amounts are inferred from balance differences |

A missing occurrence balance or historical opening input does not establish the account's creation date. The ledger marks existence or value unavailable in that case. Accounts created before projection through the existing conversion setup appear with their authoritative saved opening values.

## Ownership

Schema 14 provides an own-account event in the original Roth IRA occurrence. The ledger shows restrictions during the death year, then effective survivor ownership from the recorded following January. It shows the Roth 401(k) as restricted until the actual opening transfer and keeps the employer source visible after depletion. The transfer entries identify both frozen occurrences and date and are explicitly tax-free. Roth conversion receipts remain separate.

Traditional owner and beneficiary evidence comes from retained traditional successor receipts and traditional employer events. The ledger identifies beneficiary treatment separately from own-account treatment. In a year where frozen data does not establish the deceased position's effective status, the ledger displays unavailable. The Roth policy supplies no traditional ownership inference.

## Screen and navigation

View → Account Projection Ledger uses the established workspace frame, themed controls and Close navigation. The header shows the selected year, frozen schema and applied inheritance identity when retained. The projection selector offers accepted Current, retained Baseline and additional installed frozen History components where available. A baseline without a retained result does not produce manufactured ledger data. Archived components outside the installed set remain subject to the existing History loading workflow.

The year dropdown, one-year arrows and whole-step slider operate on the fixed set of frozen years. The account index stays selected during year changes and when switching to all years for the selected account. The read-only details show recorded movements with distinct purposes and taxable amounts. The table scrolls horizontally and vertically. No interaction calls the financial engine or replay to populate rows.

## Compatibility and focused coverage

Schema 12 and 13 tests read traditional RMD withdrawals and balances directly. Schema 14 tests read an actual transfer, original Roth ownership, distinct identical-looking accounts and depleted source. The view test exercises year controls, boundaries, stable account selection and the all-years view. The lifecycle test selects accepted Current and frozen Baseline after Save As and Open, then verifies both Swap directions. An input edit leaves frozen ledger values intact. Existing navigation tests were updated solely for the approved new workspace entry and still check that navigation leaves the projection and plan revision untouched.

## Modeling Policy Documentation Impact

Reviewed both the [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). This reporting change alters no modeling assumption. Neither central document needs an implementation-status edit. Ledger limitations are disclosed in the screen and this report. R4-D5C5 acceptance and policy reconciliation remain separate.

Preserved approved policy decisions for later documentation reconciliation. Modeled traditional, rollover, SEP and SIMPLE IRAs and traditional 401(k)s are assumed fully pretax. Nondeductible IRA basis and non-Roth after-tax employer funds are unsupported. SIMPLE IRAs are assumed past the first two years of participation. The enumerated account types and central coverage table do not establish SEP or SIMPLE as distinct implemented account families, and this ledger does not enforce a SIMPLE participation clock.

## Native Windows acceptance checklist

1. Open View → Account Projection Ledger. Check Light and Dark themes, long names, horizontal and vertical scrolling, and Close back to Results Summary.
2. Step through all years with the dropdown, arrows and slider. Check boundaries, preservation of the selected occurrence and the selected-account history toggle.
3. Inspect a schema 14 Roth-only and mixed projection. Confirm both original and effective ownership, death-year restrictions, the actual tax-free transfer and the continuing depleted source row. Verify conversion and RMD entries remain distinct.
4. Save, reopen and Save As. Select retained Current, Baseline and installed History entries. Swap both ways and verify the ledger follows the chosen frozen result. Check schema 12 and 13 balance and RMD displays. Make an input edit and check that old ledger values stay frozen.
5. Verify unretained balances, growth and complete reconciliation are presented as unavailable rather than zero.

## Change control and privacy

Added AccountProjectionLedger, AccountProjectionLedgerView and AccountProjectionLedgerTest. Modified MainWindow and MainWindowViewNavigationTest for the new workspace entry. Only synthetic plans were used. No checkpoint, staging, commit or R4-D6 work occurred.

## Automated verification

The first ledger-focused run passed 29 tests. Expanding the focused run to the workspace navigation tests exposed three assertions that still expected the original eight screens. The updated assertions explicitly verify the new nine-screen order and retain the existing projection-purity checks.

| Final run | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Ledger, navigation and legacy/schema 14 replay focused suite | 45 | 0 | 0 | 0 | 0 |
| Established bounded selector | 5,922 | 0 | 0 | 35 | 0 |

Maven ran serially with Java 25, the project-local repository and the unchanged target/r2a4-suite-selector.txt. The earlier intermittent Stage5D worker checks passed. Git tracked and cached whitespace checks passed. The new files were separately checked for trailing whitespace, and the report's relative links resolved. Main and origin/main remained at ae652e6 and the index remained empty. Native acceptance is pending.
