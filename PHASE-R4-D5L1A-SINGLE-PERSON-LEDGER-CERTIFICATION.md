# R4-D5L1A — Single-person ledger certification

## Repository baseline

Main tracked origin/main at ae652e63a186a8a0091417c0c22d9166388ceda7. The accepted R4-D4 checkpoint 856be76 is an ancestor. The index was empty. Existing unstaged R4-D5C through C5 and L1 code and tests, and the untracked phase reports and components, were preserved. Reviewed the prior ledger report and existing single-person projection, household and persistence tests.

## Existing architecture and findings

A single-person household contains only PRIMARY. The test uses a single filing status with no spouse, spouse dates, survivor election or spousal calculation marker. The application does not store an additional never-married category for this projection behavior. The ledger reads the accepted CompleteProjectionSnapshot and its annual array and account occurrence indexes. It never needs a spouse object or account from the editable plan to resolve the frozen rows. An ordinary single-person result has no Roth succession events. The existing plan validator refuses couple-style PRIMARY_DIES scenarios for single-person plans. The test checks that refusal and separately reaches the last supported year using the ordinary projection horizon, without assuming a beneficiary.

No ledger defect required a production change. Per-account growth, unavailable receipt categories and complete reconciliation retain the L1 disclosure. Unavailable occurrence balances in a partial retained result are not assigned zero or a creation date. The UI tests exercise unavailable movement and growth cells and compare recorded zero balances against the frozen data. There is no new malformed or sparse snapshot fixture in this phase.

## Synthetic financial and occurrence controls

- The fixture contains seven occurrences with two identically named traditional IRAs, a rollover IRA, two identically named Roth IRAs, a traditional 401(k) and checking. Original and effective owner remain PRIMARY. Every row appears in every year in frozen occurrence order, including the depleted 100 traditional IRA and the uncredited zero-balance Roth IRA.
- At age 75 the IRA-group prior value of 246,000 divided by 24.6 produces a 10,000 minimum. The distinct employer-plan calculation supplies 1,000 from 24,600 divided by 24.6. The ledger records the actual account debits, including the initial depleted IRA and the separate employer occurrence, with no ledger-side allocation or grouping.
- A 5,000 conversion records a pretax debit and credits the first eligible Roth occurrence. The other Roth occurrence stays zero. No inheritance event or beneficiary is fabricated. Checking remains visible without an inferred excess-RMD deposit or other inferred activity.
- The tests compare each occurrence's closing balance with its frozen annual record, and each later opening with the prior frozen closing.

## Navigation and historical inspection

The single-person workflow opens View → Account Projection Ledger, then closes to Results Summary without changing the accepted snapshot, frozen plan document or source revision. Within the ledger the arrows, dropdown and slider synchronize at both endpoints, and selected-account history stays on the same occurrence.

The single-person lifecycle test retains a baseline with a 200,000 checking opening balance, changes current inputs to 210,000, then saves, uses Save As, reopens, selects Current and Baseline and swaps both directions. Each selection shows the proper frozen opening value and preserves the identifiers. Installed archived components continue using the common L1 History selector. No additional single-person archived-component fixture was added. Schema 12 through 14 display and replay coverage remains in the inherited L1 tests. Single-person results need no spousal marker.

The workspace inherits the established theme and table scrolling. Final manual inspection of light/dark appearance, long account names and scrollbar behavior remains part of native acceptance.

## Modeling Policy Documentation Impact

Reviewed [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither requires an update for this tests-and-report continuation. Single-person ledger behavior changes no assumptions or applied calculation policies. The preserved approved scope treats supported traditional, rollover, SEP and SIMPLE IRAs and traditional 401(k)s as fully pretax, excludes nondeductible IRA basis and non-Roth after-tax employer funds, and assumes SIMPLE participation is beyond the initial two-year restriction. SEP and SIMPLE remain outside the certified distinct account coverage and no new input enforcement was implemented. Pending R4-D5C5 reconciliation remains separate.

## Native Windows acceptance checklist

1. Create a synthetic single-person plan with no spouse fields and at least one traditional IRA, Roth IRA, employer plan and checking account. Run and open View → Account Projection Ledger.
2. Confirm original and effective PRIMARY ownership, no succession event, separate same-label rows and visibility of zero/depleted accounts.
3. Verify RMD and conversion source attribution, unknown activity and growth labels, all-year controls and preserved selection.
4. In Light and Dark themes, inspect a long account name, horizontal and vertical scrolling and Close to Results Summary. Check viewing does not mark the plan modified.
5. Record a baseline, change current inputs, save, reopen and use Save As. Compare accepted Current, Baseline and available History values. Swap both ways and verify frozen amounts and identifiers.

## Changes and privacy

Added SinglePersonAccountProjectionLedgerTest and this report. No production, financial fixture golden, schema or centralized policy document was modified. Only synthetic plans were used. Nothing was staged or committed. R4-D6 was not started.

## Automated verification

| Run | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Single-person ledger, workspace, persistence and financial nonregression | 41 | 0 | 0 | 0 | 0 |
| Unchanged bounded selector | 5,926 | 0 | 0 | 35 | 0 |

Runs used Java 25, IntelliJ bundled Maven and the project-local repository. The bounded suite used target/r2a4-suite-selector.txt unchanged and ran after focused verification. Both previous intermittent Stage5D groups passed. Tracked and cached whitespace checks passed, and the untracked test and report were checked separately for trailing whitespace and private inputs. Both report links resolved. Main and origin/main remain at ae652e6 with an empty index.
