# R4-D5L1C — Ledger ownership, status and net change

## Repository baseline

Main tracked origin/main at ae652e63a186a8a0091417c0c22d9166388ceda7 with R4-D4 checkpoint 856be76 in history. The index was empty. Existing unstaged R4-D5C through C5 and L1 through L1B code, tests and untracked reports were preserved. Reviewed the L1 and L1B reporting and historical fixtures. Only synthetic financial inputs were used.

## Presentation changes

The previous Effective owner / status column mixed identity, recipient authority and lifecycle information. A valid traditional successor could show an owner and inheritance treatment in one cell, while a Roth employer occurrence simply said Transferred out and hid the recipient. The ledger now displays Effective owner / recipient and Account status separately.

| Frozen evidence | Effective owner / recipient | Account status |
|---|---|---|
| Ordinary occurrence with a known closing balance | Original owner | Active, or Depleted after a documented positive-to-zero balance change with continuing zero balances |
| Original Roth IRA awaiting own-account treatment | Unavailable | Restricted |
| Original Roth IRA after its effective date | Survivor | Spouse as Owner |
| Confirmed Roth 401(k) before death | Original owner | Ordinary status |
| Confirmed Roth 401(k) in the death year | Unavailable | Restricted |
| Original Roth 401(k) from the transfer year onward | Survivor with recipient qualifier | Transferred out |
| Traditional own-account succession | Survivor | Spouse as Owner |
| Traditional beneficiary succession | Survivor with beneficiary qualifier | Spouse as Beneficiary |
| Traditional death-year minimum recipient | Survivor with RMD recipient qualifier | Death-year RMD |
| Insufficient frozen authority or occurrence evidence | Unavailable as applicable | Unavailable where no stronger evidence applies |

The transferred-out status outranks depletion and persists in later years. A zero opening and closing balance alone establishes neither depletion nor account closure. The UI displays Unavailable where the frozen record cannot establish a value or existence. The current schemas provide no independent later-creation event for the displayed account families.

The employer source details use the actual schema 14 transfer for recipient, exact destination occurrence, date, amount and nontaxable classification. The transfer is an outgoing recorded movement only in its actual year. Later years retain the relationship and amount in details without repeating the movement. The original Roth IRA own-treatment event remains a distinct change of effective ownership with no invented transfer. Traditional authority uses the L1B validated traditional resolver and applicable traditional dates rather than Roth timing.

## Balance transparency and layout

Net change is exact BigDecimal subtraction of frozen closing minus opening, with currency formatting only at presentation. Positive values carry a plus sign, negative values use the currency formatter's negative sign, and zero is unsigned. Either missing endpoint makes the value unavailable. No transaction or account growth is inferred from a difference.

Growth / loss continues to be Unavailable because independently retained per-account growth figures are absent. Full reconciliation is likewise unavailable without the complete account journal. Future independently retained journals would require a separate scoped decision. This phase makes no change to the engine or schema.

The table has twelve individually sized columns with numeric alignment and horizontal scrolling. It retains every occurrence, including identical names, recorded zero balances, restricted accounts and depleted sources. The details panel gives separate original owner, recipient, status, opening, recorded activity totals, net change, closing, growth and reconciliation. The header uses the selected year, readable schema and inheritance labels. Technical information exposes the frozen policy identifiers in a collapsed read-only panel. No year change triggers calculation.

## Compatibility and focused cases

The adapter and view tests cover both Roth employer death directions, pre-death and restricted death-year status, following-January transfer, continuing transferred-out status, exact destination, Roth IRA ownership, traditional owner versus beneficiary, original rollover IRA and planning-only unavailable authority. Net-change controls cover transfer debit and credit, conversion credit, RMD withdrawal, sign, zero, missing either endpoint and exact large-balance precision.

Existing single-person checks keep PRIMARY ownership, zero and depleted rows, taxable account visibility and independent Roth/pretax occurrences. Year dropdown, slider, arrows, selection and selected-account history remain unchanged. Frozen Current and Baseline, Save/Open, Save As, both Swap directions, schema 12 through 14 and historical PDF remain covered by the selected regressions. Installed History components use the existing frozen selection mechanism. No new archive workflow or PDF format was added. Native light/dark appearance and spacing remain manual acceptance items.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither requires edits for this presentation refinement. Effective authority, lifecycle status, and net balance changes are now shown separately using frozen results. The absence of a certified per-account growth journal remains a reporting limitation. R4-D5C5 documentation reconciliation remains pending native acceptance.

Approved assumptions remain fully pretax balances for supported traditional, rollover, SEP and SIMPLE IRAs and traditional 401(k)s, exclusion of nondeductible IRA basis and non-Roth after-tax employer funds, and SIMPLE participation beyond the initial two-year restriction. This phase adds no enforcement or certification for unimplemented account types.

## Native Windows acceptance checklist

1. Open the ledger in Light and Dark. Confirm readable selected rows, normal text size, horizontal and vertical scroll, year navigation and Close.
2. For both death directions, inspect a confirmed Roth employer transfer before death, during death year, at next-January transfer and later. Confirm frozen recipient, exact destination, actual amount, date and nontaxable classification while the employer account retains its original owner.
3. Inspect original Roth IRA own-account succession and both traditional elections. Verify separate beneficiary and own-account labels, original occurrence identity, death-year authority and stable zero/depleted rows.
4. Confirm signed net changes for conversion, RMD and transfer. Confirm the growth and reconciliation fields remain unavailable and no inferred movement appears. Check a single-person plan as well.
5. Save, reopen, use Save As, inspect Current, Baseline and available History and swap both ways. Check schema 12/13/14 values stay frozen after input edits. Historical PDFs retain their existing format.

## Source and privacy

Modified AccountProjectionLedger and AccountProjectionLedgerView and extended AccountProjectionLedgerTest, LedgerTraditionalAuthorityTest and SinglePersonAccountProjectionLedgerTest. No engine, retained schema, history dispatch, financial golden or central policy document changed. No private plan was read. No staging, commit or R4-D6 work occurred.

## Automated verification

| Run | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Final focused ledger, native-view navigation and retained-history tests | 59 | 0 | 0 | 0 | 0 |
| Unchanged bounded selector | 5,935 | 1 | 0 | 35 | 1 |
| Isolated rerun of the bounded failure | 1 | 0 | 0 | 0 | 0 |

The serial Java 25 runs used IntelliJ bundled Maven, the project-local repository and the unchanged target/r2a4-suite-selector.txt. The full run hit the previously intermittent Stage5DComparisonTest.callbackFailureCleansUpOutstandingWorkers assertion at line 266. That method passed independently. The bounded result remains failed and its original evidence is in target/r4-d5l1c-bounded.log. Stage5DCoordinatorTest passed. No worker code, golden value or test exclusion changed.

Tracked and cached whitespace checks passed. All changed untracked sources, tests and the report were checked separately for trailing whitespace. Both report links resolved. Main and origin/main remain at ae652e6 and the index is empty. Native acceptance remains pending.
