# R4-D5F2 — Spousal admission, routing and freshness

## Repository baseline

`main` and its local `origin/main` tracking reference both pointed to `ae652e63a186a8a0091417c0c22d9166388ceda7`. Accepted R4-D4 checkpoint `856be76` remains an ancestor. The index was empty. The 18 tracked modifications and 27 untracked paths in the F1 inventory were present and preserved. [F1 baseline and exact inventory](PHASE-R4-D5F1-POST-ACCEPTANCE-DOCUMENTATION-AND-REGRESSION.md)

## Native reports and findings

| Question | Evidence and conclusion |
| --- | --- |
| A. Why did a new two-IRA plan show Schema 1? | A qualifying Florida Basic two-IRA run with the modeled death in 2033 and a following year selects the certified ordinary traditional route in the pre-RBD control. A newly created plan can already have a successful no-death Schema 1 calculation. Input edits invalidate the live cache and leave the accepted snapshot available for inspection. A failed run leaves that snapshot in Current. |
| B. Which run produced the reported result? | The synthetic retained case proves the earlier accepted UUID survives an edit and a refusal. The original native run's UUID, frozen death choice, exact current-input match and Run Projection result are unavailable. Its exact origin therefore remains unverified. The reported Unavailable labels can also occur on a **fresh Schema 8** result, for a separate evidence reason. |
| C. Which policy governed the survivor IRA? | In fresh successful traditional controls, Schema 8 retained `FL-BASIC-SPOUSAL-SUCCESSOR-ORDINARY-WITHDRAWALS-V1` with the frozen Owner or Beneficiary election. The reproduced pre-death Schema 1 control applied ordinary living-owner calculations and carries no certified successor policy. The refused request published no successor result. |
| D and E. What produces the PRIMARY-death family message? | With this build's account types, the default branch of `RothEmployerSuccession.requireSupported` for a financially exposed deceased occurrence can only be reached by a Traditional 403(b). Synthetic controls reproduce it in both death directions. The supported original Roth 401(k) uses the explicit authorization branch. The reported generic message did not identify which occurrence was inspected. |
| F. Are they related? | Family admission and accepted-result freshness are separate. A refusal from either family admission or financial funding can leave an older result available. |
| G. What can be corrected safely? | F2 clarifies the retained Current label and adds occurrence context to the existing family refusal. The reproduced funding defect requires approval for a separate financial change. |

## Current selection and execution path

The desktop run in `MainWindow` calls `ApplicationController.getCurrentProjection` after invalidating the live projection cache. Editing increments the source revision. The controller freezes inputs, constructs detached financial inputs, and records the revision and projection epoch. It dispatches in this order:

1. Applied Roth succession.
2. Combined traditional families and original rollover IRA.
3. Versioned Roth scheduling.
4. Post-RBD traditional employer Owner or Beneficiary, death-year traditional IRA, then ordinary spousal succession.
5. Normal generic execution with Florida Basic safe-fallback validation.

The Florida Basic generic fallback refuses financially exposed deceased-owned retirement sources inside the horizon when no supported route covers them. Outside that specific gate, an ordinary successful legacy result can legitimately use Schema 1. No-death and truly empty deceased retirement inventory also have no applied spousal policy. The separate post-RBD paths and later revisions retain their own predicates.

Completed results construct and validate the retained snapshot and chart before publication. Protected history replays frozen inputs under its applied route and compares the retained graph. The acceptance transaction rechecks plan identity, revision, epoch and serialized input equality. A typed exception skips publication. Existing Current and History references remain intact. Save/Open and Swap can install a valid older snapshot in Current. The ledger tracks the selected UUID and renders that snapshot's schema and frozen evidence. Reopening the ledger performs no new calculation.

An exact input digest match establishes consistency with the editable projection inputs. It does not prove that the user just reran the projection. A changed digest can mean an unrun edit, a refused run, or an installed earlier result. The current label now discloses the mismatch without guessing which happened. Baseline and History retain their own roles. Results Summary already uses controller freshness and retained-result disclosures on applicable paths, while the ledger previously used a single label.

| State | What to inspect |
| --- | --- |
| Inputs edited, run not requested | Requested digest differs from the accepted digest. The old UUID remains selected |
| Latest request refused | The controller reports the typed reason, with no snapshot publication. The old UUID remains if one exists |
| Prior successful result retained | The ledger's selected UUID points to the frozen prior inputs and applied schema |
| Fresh successful legacy run | The new UUID and matching digest can legitimately carry Schema 1, such as for no modeled death |
| Fresh successful certified spousal run | The new UUID and matching digest carry the relevant applied policy and retained schema |
| Previously saved frozen result selected | Current, Baseline or History role describes the installed selection. Check the frozen inputs and UUID for provenance |

## Traditional-only reproduction and financial blocker

The fixture uses two original Traditional IRAs with 100,000 each, Florida Basic, January 1 2033 modeled death, zero returns and a five-year horizon. Both elections and both directions select `requestsAppliedSpousalIraRmd` and `projectSpousalSuccessorOrdinary` before any generic fallback. With no funding shortfall, each succeeds as Schema 8. No opening death-year RMD is due in this pre-RBD control, and the deceased occurrence retains 100,000 in the following year. Admission to the certified route is independent of whether a year has a positive RMD or a recorded withdrawal.

The existing ledger resolver only reconstructs traditional authority for Schemas 12, 13 and mixed 14. Schema 8 Ledger authority without a supporting receipt is Unavailable, even with a verified applied traditional policy. This is a separate presentation evidence boundary. F2 leaves that mapping intact.

**Material blocker.** Keep the same positive balances, restore the fixture's Medicare-age births (1960 PRIMARY and 1962 SPOUSE), use the fixture's ordinary withdrawal priority, and model PRIMARY death in 2033. The surviving SPOUSE has eligible principal. The ordinary allocator initially selects the first traditional IRA, owned by the deceased PRIMARY, to cover the annual funding need. `SpousalIraRmdPolicy.membership` returns null in the covered pre-RBD death-year branch. `ProjectionEngine.calculateProjectionYear` allocates the debit before `SpousalIraRmdPolicy.attributeDiscretionarySource` checks authority. That check refuses with “The selected retirement position lacks effective ordinary successor withdrawal authorization.” It fires for Owner and Beneficiary. The initial mixed Roth run hit the same funding refusal after the supported account-family admission succeeded. The Roth withdrawal filter protects deceased Roth sources and leaves traditional account ordering to existing allocation.

This is an availability defect at the allocator/authority boundary. The guard prevents publication of an unauthorized debit. The accepted snapshot's UUID and financial graph survive. In the initial high-age SPOUSE-death controls the first IRA belonged to the survivor, and both elections reached a fresh Schema 8 result. Direction is correlated with account order and available funding in this fixture. The report makes no claim that a user's private fixture had that funding need.

## Roth family admission and authorization

`requestsRothSuccession` checks financially exposed original Roth IRA or Roth 401(k) occurrences with a modeled owner death inside the horizon. A survivor's own Roth account by itself does not trigger it. `RothEmployerSuccession.requireSupported` then checks one modeled death and a following year, excludes positive opening beneficiary accounts, and examines only the decedent's accounts. Financial exposure is a positive current balance or positive opening prior-year balance or prior distribution evidence. An ordinary zero-balance receiving Roth IRA is a valid destination. A depleted or zero source with no exposure does not trigger Roth succession.

The inventory switch admits original Traditional and Rollover IRA, traditional 401(k), original Roth IRA and original Roth 401(k); later policy checks still apply. A financially exposed deceased Traditional 403(b) falls through to the family refusal. The Roth 401(k) branch uses `SpousalRothRolloverLinkage.requireAuthorizedDestination`. Missing destination, unconfirmed or stale authorization, changed receiving identity, duplicate linkage and unresolved opening evidence have separate checks. Findings are ordered by stored portfolio traversal, so if several issues exist, the first encountered refusal can change. Supported families are not reclassified based on the death direction or display name.

In the controlled no-shortfall sequence, the two IRAs plus deceased Roth IRA, survivor Roth IRA and deceased Roth 401(k) refuse without the explicit confirmation. After confirmation, adding the exposed deceased Traditional 403(b) reproduces the reported message. Removing it permits Schema 14 for both directions. The confirmed 50,000 employer balance moves on January 1 2034 to the bound zero-balance Roth IRA and leaves the employer occurrence at zero. Deleting and recreating a same-named destination causes the current confirmation to refuse. The original accepted result and UUID remain visible.

Traditional 403(b) is the only current enum that can take the default branch. The two inherited IRA types are rejected by the earlier opening-beneficiary check and taxable account types are skipped. If the exact message persisted after deletion, the remaining question is why the executed inventory still contained a financially exposed deceased 403(b), or whether the message came from an earlier run or a different build. The improved message identifies the occurrence in a fresh requested run. The original generic text cannot distinguish a second 403(b) occurrence from an unapplied edit or older displayed status. No private plan was accessed to choose among these possibilities.

## Financial and historical controls

The existing focused mixed tests supply the independent post-RBD RMD oracle of 10,000 deceased IRA, 20,000 deceased employer and 10,000 survivor IRA. Schema 14 tests verify the same 40,000 mandatory total, actual own-treatment and transfer events, zero taxable rollover, and a distinct 20,000 taxable traditional conversion under versioned scheduling and explicit R4 authority. Existing Schema 12 and 13 history tests cover their original policies; Schema 14 tests independently replay frozen inputs and reject altered transfer evidence. Existing ledger tests exercise both Swap directions, Save/Open, Save As, roles and frozen account occurrence evidence. Neither diagnostics change modifies taxes, Medicare, conversion eligibility, accepted amounts, schema dispatch or frozen graphs. The primary-death funding reproducer stops before a new annual or funding result can be accepted. [R4-D4](PHASE-R4-D4-COMBINED-IRA-401K-SPOUSAL-INHERITANCE.md) · [C5 tests](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md)

## Narrow corrections and follow-up decision

- On ledger refresh, a mismatched Current snapshot is labeled **Current (retained — inputs changed)** using the existing snapshot digest comparison. An open ledger refreshes after a typed spousal refusal. No ownership label or account amount was changed.
- The existing unsupported family refusal now names the source, account type and original owner. The wrapper retains the modeled year, typed reason and cause. The diagnostic omits balances.
- Production changes are limited to `AccountProjectionLedgerView.java`, the typed refusal display branch in `MainWindow.java`, and the default message in `RothEmployerSuccession.java`. The new `SpousalAdmissionFreshnessTest.java` covers the controlled cases. `SinglePersonAccountProjectionLedgerTest.java` adds a JavaFX assertion for the retained label. Neither living document was edited.
- Approval is requested to evaluate authority before **ordinary and tax-funding** allocation on affected live routes. The narrow candidate preserves configured order among authorized sources and keeps statutory RMD allocation separate. Characterize the eligible survivor debit and its tax/Medicare consequences for both death directions and elections. Assert that a household with no authorized source refuses or reports a shortfall. Determine the replay/version boundary before implementation, and retain prior frozen policy dispatch and arithmetic. A smaller alternative is to document the funding refusal as a support limit and retain the current guard. A Schema 8 reporting expansion can be evaluated independently with validated frozen occurrence bindings and no financial recalculation.

## Automated verification

Serial Java 25 and IntelliJ bundled Maven with the project-local offline repository. The first focused run exited 1 with 69 passes, three failures and three errors (75 total). It recorded the financial blocker, a Schema 8 authority availability assumption, and a stale-destination message expectation. The original log is retained as `target/r4-d5f2-focused.log`. The final verification separates successful no-shortfall/frozen-identity controls from explicit refusal characterizations. No financial expectation was rewritten.

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Final focused | 78 | 0 | 0 | 0 | 0 |
| Unchanged bounded `target/r2a4-suite-selector.txt` | 5,945 | 0 | 0 | 35 | 0 |

The bounded log is `target/r4-d5f2-bounded.log`. The selector SHA-256 remained `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`. All 23 Stage5D comparison and seven Stage5D coordinator tests passed. The prior intermittent cleanup failure did not recur.

The final focused log `target/r4-d5f2-focused-complete.log` records full synthetic input SHA-256 digests, accepted UUIDs and refusal messages. The initial test iterations remain in the ignored target directory. An intermediate setup placed zero Social Security claims before age 62 and attempted Swap after deliberately making the snapshot stale. The final controls retime the claims and test stale labeling on a separate fixture. A detached test copy also needed explicit construction from frozen inputs. These were test setup corrections.

Selected final-run synthetic evidence is shown below. UUIDs and digests are shortened here. All death requests in the table use 2033.

| Request | Revision | Input digest prefix | Prior accepted → selected | Outcome and selected schema |
| --- | ---: | --- | --- | --- |
| PRIMARY, Owner, no shortfall | 2 | `ec2a2fdc58a2` | None → `27713e9f` | Completed, fresh 8 |
| PRIMARY, Beneficiary, no shortfall | 2 | `7916c1cad01c` | None → `43fc9372` | Completed, fresh 8 |
| SPOUSE, Owner, no shortfall | 2 | `7b8872095f47` | None → `3546302c` | Completed, fresh 8 |
| SPOUSE, Beneficiary, no shortfall | 2 | `74db2d9ea348` | None → `8b52e0c7` | Completed, fresh 8 |
| PRIMARY, Owner, death-year funding | 3 | `f86e1e8ae2b4` | `9b4548c1` → same | Ordinary successor authority refusal, retained 1 |
| PRIMARY, Beneficiary, death-year funding | 3 | `a2f2467de787` | `e6b13fb4` → same | Ordinary successor authority refusal, retained 1 |
| PRIMARY, Owner, unconfirmed employer Roth | 4 | `cd36b7945c8f` | `baf406d1` → same | Confirmation refusal, retained 1 |
| PRIMARY, Owner, confirmed Roth plus exposed 403(b) | 5 | `51d71970993e` | `baf406d1` → same | Family refusal, retained 1 |
| PRIMARY, Owner, confirmed Roth after 403(b) removal | 6 | `96a008d3e4be` | `baf406d1` → `eea3316e` | Completed, fresh 14 |
| PRIMARY, Owner, destination recreated | 7 | `6b95096c3c21` | `eea3316e` → same | Confirmation refusal, retained 14 |
| SPOUSE, Owner, confirmed Roth after 403(b) removal | 6 | `19430aeeba62` | `30a088c6` → `91800595` | Completed, fresh 14 |

Schema 14 successes carry `FL-BASIC-SPOUSAL-ROTH-SUCCESSION-EXACT-GROWTH-V1` and separate applied traditional Owner evidence. Adding a survivor Roth IRA alone kept the Schema 8 route. Adding the deceased original Roth IRA selected Schema 14. The reported original native inputs and UUIDs remain unknown.

## Modeling Policy Documentation Impact

Both living documents were reviewed. No policy labels changed. F2 adds a stale-result indicator and more specific refusal messaging, and identifies a funding availability defect and a Schema 8 reporting evidence limit. These findings warrant updates after any approved funding fix and independent native acceptance. The fully pretax traditional policy, unsupported IRA basis and traditional employer after-tax money, and the approved future SIMPLE two-year assumption remain as documented. Distinct SEP and SIMPLE support remains deferred. [Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md)

## Native acceptance retest and checkpoint readiness

1. With a synthetic married Florida Basic plan, explicitly run a two-IRA projection for each death direction and election. Record the result message, accepted identifier, schema and frozen death configuration. Include a no-shortfall control and a PRIMARY-death funding shortfall with enough eligible survivor IRA principal.
2. Run the no-death plan first, then edit the death configuration and reopen the ledger before rerunning. Confirm the retained label and unchanged UUID. After a refusal, confirm the same identifier. After a success, verify the new certified schema and identifier.
3. Run supported mixed Roth/traditional cases without a 403(b). Confirm the Roth 401(k) with the correct date and destination, and verify amount, date and nontaxable transfer evidence. Remove or replace the destination and require a fresh confirmation.
4. Add a synthetic deceased 403(b) and rerun. Verify the refusal identifies the original source. Remove it and explicitly rerun. If the native family message recurs, capture only the source type, death direction, year, schema, and whether Current is retained. No balances or private plan files are required.
5. Verify frozen Save/Open, Save As, both Swap directions, History and PDF with Schemas 12, 13 and 14. Review the independent C5 native checklist before checkpoint authorization.

C5 native acceptance and checkpoint readiness remain blocked by the funding-path issue and remaining native evidence. No private plan was opened. F2 uses synthetic fixtures. Diagnostic tests record synthetic UUIDs and fingerprints, and execution logs remain under ignored `target/`. Whitespace, relative links and the privacy scan passed. Final `main` and the local `origin/main` reference remain aligned at the baseline with an empty index, 18 modified tracked files and 29 untracked paths. No staging, commits, pushes or R4-D6 work occurred.
