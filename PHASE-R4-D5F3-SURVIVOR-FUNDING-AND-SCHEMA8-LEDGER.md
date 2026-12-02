# R4-D5F3 — Survivor funding and Schema 8 ledger

## Baseline and reproduction

`main` and the local `origin/main` reference began at `ae652e63a186a8a0091417c0c22d9166388ceda7`. Accepted R4-D4 checkpoint `856be76` is an ancestor. The index was empty. The worktree began with the previous 18 tracked modifications and 29 untracked paths, including the F2 report and both living documents. [F1 inventory](PHASE-R4-D5F1-POST-ACCEPTANCE-DOCUMENTATION-AND-REGRESSION.md) · [F2 reproduction and preservation baseline](PHASE-R4-D5F2-SPOUSAL-ADMISSION-AND-ROUTING-INVESTIGATION.md)

The F2 fixture places a deceased spouse's 100,000 original Traditional IRA ahead of the survivor's 100,000 independently owned IRA, with zero return and modeled January 1, 2033 death. In the pre-RBD death year, traditional successor membership is intentionally unavailable for discretionary attribution. The original allocator nevertheless tries the deceased occurrence to fund Medicare. The existing attribution guard rejects it after selection. The original engine still reproduces that refusal for both death directions and both traditional elections with the deceased occurrence first. No debit is published.

## Historical-versioning gate and decision

The defect affects the ordinary traditional route and can also occur in a mixed Roth and traditional route. The applicable strategy flows through the same annual valuation into ordinary withdrawals, bracket pricing, trial and final tax funding and Medicare recalculation. Changing this shared strategy without a marker could change historical source balances, income, taxes and later RMDs. Even a successful old result does not establish that an unversioned change is safe across the entire bounded route.

F3 selected **Option A**, a separate applied policy marker, `FL-BASIC-AUTHORIZED-SURVIVOR-FUNDING-V1`. Existing financial wire formats already retain occurrence-level closing balances, receipts and the calculation graph. Option B would introduce a format revision without needing new financial fields. Option C would leave historical allocation unversioned. The funding marker is independent of the underlying traditional and Roth identities and is included in the frozen spousal evidence binding. The complete snapshot validates exact marker value and scope, selects the correct engine, reruns frozen inputs and compares the retained financial graph. Unknown, duplicate, misplaced-by-scope or stripped markers fail validation.

| Applied route | Funding dispatch |
| --- | --- |
| Schema 8 ordinary, 9 mandatory IRA death year, 10/11 traditional employer, 12 original rollover IRA, 13 combined traditional | Corrected live runs carry the new funding marker. Marker-absent results continue under the original strategy |
| Schema 14 mixed traditional and Roth | Same new funding marker with separate traditional identity and existing Roth policy and growth. Marker-absent replay uses the original mixed execution |
| Roth-only runs, old policy routes, analyzers, generic planning-only snapshots and unrelated states or modes | Existing execution and replay remain in effect |

No schema migration, frozen-document rewrite or inherited-policy identifier replacement is required. Schema 14's original growth policy, Roth ownership and transfer checks are unchanged. The corrected policy requires native Windows acceptance.

## Pre-allocation authorization

`ProjectionEngine` builds an annual strategy with the existing configured ordering, then filters it against effective authority before an allocator sees sources. The traditional filter starts at modeled death. Living original owners retain the existing access rules. For deceased-owned occurrences, the applied membership establishes survivor recipient, source membership and effective disposition. Death-year RMD recipient authority alone supplies no ordinary debit right. Own-account successor withdrawals retain the existing as-of-date age 59½ boundary. Supported beneficiary positions retain their existing ordinary payout bounds and receive no new conversion authority. The separately applied Roth policy continues to govern deceased Roth access and to validate the authorized employer transfer.

The same filtered order reaches spending and tax trial/final debits and is threaded through any IRMAA recalculation. Existing post-debit attribution guards remain in place. Mandatory distributions use their separate allocation path, including IRA grouping and each employer plan's minimum. Subsequent taxable income, federal tax, Medicare and closing principal are consequences of the actual authorized debit. If eligible balances are insufficient, the existing typed funding failure returns with the prior accepted UUID intact.

## Numerical and historical controls

- The zero-return Medicare control funds 2,434.80 from the living IRA, leaves it at 97,565.20, and preserves the inaccessible IRA at 100,000. Its taxable AGI is 2,434.80, with zero RMD and federal tax funding. The tests cover both directions and both elections.
- The separate death-year ordinary spending oracle uses one dated 41,200 expense, zero Medicare and a 32,200 joint deduction. The balance equation in the 10% bracket is `tax = 0.10 × (41,200 + tax − 32,200)`, yielding 1,000 tax and 42,200 taxable gross distribution. The authorized IRA closes at 57,800 within the existing cent tolerance. Mixed and traditional-only runs exercise the same funding calculation. The mixed case independently verifies the following-January 50,000 Roth employer transfer.
- An inaccessible IRA with insufficient survivor funding produces a structured 2033 shortfall with zero authorized availability and keeps the last accepted result.
- The mixed post-RBD regression retains the 10,000 deceased IRA, 20,000 deceased employer and 10,000 survivor RMDs. Separate Roth conversion controls cover the 40,000 + 50,000 + 20,000 = 110,000 shared destination with only the traditional conversion taxable. Existing R3/R4 and historical tests remain in scope. [C5 lifecycle and financial oracles](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md)
- New-policy tests cover policy removal and mutation, independent replay, Save/Open and Save As, frozen annual graph comparison and both Swap directions. Existing history and PDF tests cover source and result provenance.
- Marker-absent Schema 8, 12, 13 and 14 controls independently execute the original engine, restore each retained graph and check the frozen results. The marked Schema 14 tamper test rebuilds the evidence binding around altered transfer data and still fails independent replay.

## Schema 8 ledger

The read-only ledger extends the established occurrence-binding check to validated Schema 8. It chooses the original ordinary traditional policy from the frozen inputs and resolves authority without evaluating an annual projection. This preserves the traditional restricted death year, effective spouse-as-owner or beneficiary distinction, original legal owner, and zero-principal occurrences with established authority. A deceased Roth transition does not determine traditional dates. Accounts remain ordered by occurrence, including duplicate names. Planning-only Schema 1 and missing evidence retain their existing unavailable behavior.

The F2 stale Current label remains in place. The technical ledger details disclose the new funding identity where applied. Results and frozen PDFs can disclose eligible-source funding through the existing result-specific inheritance text.

## Verification

Tests use Java 25, bundled IntelliJ Maven and the project-local offline repository. The selector is `target/r2a4-suite-selector.txt`.

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Final focused | 137 | 0 | 0 | 0 | 0 |
| Unchanged bounded | 5,950 | 0 | 0 | 35 | 0 |

The original reproduction and the final controls are retained separately. An initial focused run completed 115 passes and one failure because its expense fixture omitted the closing date, causing an annual 41,200 withdrawal through 2037. The corrected fixture uses equal start and end dates for a single 2033 expense. The 13-case control run and final focused run passed. Final logs are `target/r4-d5f3-focused-final.log` and `target/r4-d5f3-bounded.log`.

All 23 Stage5D comparison and seven Stage5D coordinator tests passed in the bounded run. The previous intermittent cleanup failure did not recur. The bounded selector SHA-256 stayed `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`.

## Implementation files

- Financial selection and authority changed in `ProjectionEngine.java`, `SpousalIraRmdPolicy.java` and `SpousalIraRmdMembership.java`.
- Live execution and immutable evidence changed in `ApplicationController.java`, `CompleteProjectionSnapshot.java`, `SpousalInheritancePlanningEvidence.java` and `RetainedProjectionSnapshot.java`.
- Technical display changed in `AccountProjectionLedgerView.java`. The ledger's existing read-only ownership path consumes the new Schema 8 evidence.
- Test coverage changed in `SpousalAdmissionFreshnessTest.java`, `AccountProjectionLedgerTest.java` and `RothSuccessionHistoryTest.java`.

## Modeling Policy Documentation Impact

Both living documents were reviewed. F3 adds an explicit version for survivor funding authority before account selection. Statutory RMDs remain separate. The Schema 8 attribution change clarifies existing frozen authority without adding a financial calculation. After native acceptance, record the exact funding marker and historical dispatch in the modeling policies and update the DOC-1 reconciliation evidence. The fully pretax limitation, exclusion of nondeductible basis and non-Roth after-tax employer funding, and future SIMPLE IRA two-year assumption stay in scope as previously documented. Distinct SIMPLE and SEP account implementations remain deferred. Neither living document changed in F3 pending acceptance. [Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md)

## Native Windows retest and checkpoint

1. Reproduce the two-IRA case with the deceased occurrence first for both death directions and elections. Verify the death-year debit comes from the independent survivor's IRA and the deceased IRA remains at 100,000.
2. Check ordinary spending, Medicare, federal tax and an insufficient-authorized-funds case. Confirm the funding failure preserves the prior UUID and never debits the inaccessible account.
3. Check pre-death, death-year and successor-year Schema 8 ledger rows, including a zero-balance account and duplicate names. Verify original owner and beneficiary status remain distinct. Check the F2 retained label after editing inputs.
4. Run mixed traditional/Roth inheritance. Verify traditional death-year minimums, separate employer obligations, exact Roth growth, actual nontaxable transfer and independent taxable conversions. Check invalid 403(b) and stale rollover confirmation messages.
5. Save/Open, Save As, refresh History, swap both ways and inspect the frozen PDF. Compare prior Schemas 8, 12, 13 and 14 without the new funding marker. Verify the revised marker only on results using the corrected route.

The phase excludes new account families, new qualification rules and changes to existing RMD or conversion timing. Verification used synthetic inputs. Tracked and untracked whitespace checks, relative links and privacy checks passed. Final `main` and its local tracking reference remain aligned at the baseline, with 20 tracked modifications, 30 untracked paths and an empty index. C5 and F3 native Windows verification and separate checkpoint authorization remain open.
