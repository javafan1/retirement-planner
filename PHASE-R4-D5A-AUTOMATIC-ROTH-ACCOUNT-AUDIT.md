# R4-D5A — Automatic Roth IRA account audit

## Executive finding

A conversion-generated Roth IRA is a regular saved-plan account. Confirming Apply adds a zero-opening-balance Roth IRA to the household portfolio before projection. It appears in Accounts immediately and has the same editing and removal behavior as a manually entered Roth IRA. Annual credits exist only in projected balances. The existing ordinary Roth IRA model and same-owner lookup are sufficient for receiving an eligible spousal rollover into an existing account. Rollover authorization, chronology and transfer evidence require separate handling.

**Recommendation for approval:** Require an existing survivor Roth IRA for the first bounded rollover implementation. Allow the household to add one manually beforehand. If native use establishes a need for automatic setup, reuse the confirmed zero-balance creation pattern during explicit plan editing. Keep accounts visible and defer protected account classification or projection-only destinations.

## Repository baseline and scope

Started on main tracking origin/main at ae652e63a186a8a0091417c0c22d9166388ceda7 (DOC-1). The R4-D4 checkpoint 856be76 is its parent. Both centralized documents exist. The index and tracked working tree were clean. The preexisting untracked [R4-D5 blocker report](PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md) was inspected and preserved. Only this report was added. The audit used source and synthetic tests.

## Creation and selection

| Path | Actual behavior |
|---|---|
| Roth Conversion editor and Results Summary Apply | Both register MainWindow.applyRothConversionRequest. It obtains the required owners and prompts through RothDestinationCreationDialog before applying. Declining preserves plan and draft. Opening the editors, ordinary Save and running a projection do not perform this creation |
| RothConversionDestinationService.ownersRequiringDestination | Checks the enabled request, usable source and schedule/horizon, owner coverage, and whether the portfolio already contains a supported Roth IRA for the owner. Explicit R4 adoption can include a prospective supported successor source. This is a setup check and does not guarantee execution in a later year |
| RothConversionDestinationService.apply | Prepares ordinary RothIRA objects at zero balance and appends them in PRIMARY then SPOUSE order. Names start as Primary Roth IRA (Modeled) and Spouse Roth IRA (Modeled), using collision-safe suffixes. If applying additions fails, it removes completed additions and restores the previous request |
| Manual Accounts entry and demo construction | AccountDialog uses AccountFactory for ordinary accounts. Demo factories seed their own accounts. Neither pathway constitutes automatic destination creation by a projection |
| ProjectionEngine and ProjectedPortfolioRothConverter | The engine builds a separate ProjectedPortfolio from opening accounts. The converter selects the first eligible ordinary Roth IRA in portfolio order for the authorized recipient. The portfolio contains no destination picker reference on the request. The converter moves actual principal between projected balances, and allocation evidence records the source and destination. The legacy distribution executors do not supply this UI creation workflow |

Sources include [destination service](src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionDestinationService.java), [MainWindow](src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java), [eligibility](src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionEligibilityPolicy.java), [allocator](src/main/java/com/daviddunn/retirementplanner/domain/roth/ProjectedPortfolioRothConverter.java) and [portfolio](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java).

Both spouses can receive one destination in a single Apply. An existing eligible account is reused, including across annual conversions and repeated projections. Inherited and wrong-owner Roth accounts do not satisfy the ordinary destination check. Reapplying while the destination remains eligible does not add a second destination for that owner. There is no portfolio-wide uniqueness constraint. If edits change which owner a previously generated account serves or which type it has, a subsequent Apply may add another row to fill the new gap. Ordinary conversion capacity can shrink or become zero when a destination is missing. Positive successor allocations have a separate R4 missing-destination check. Disabling or clearing the request leaves the ordinary account in the portfolio. The request has no generated-account ownership or deletion relationship.

## Accounts UI and financial identity

AccountsView loads the household portfolio into the table and displays the account name, type, owner and current balance. A generated row has no special badge or lock. The default name is the only visible clue and can be changed.

| Property | Existing behavior and consequence |
|---|---|
| Name | Editable in AccountDialog. Renaming does not affect destination eligibility. The name is unsuitable as proof of generation |
| Type | Editable. Replacing the row with a different type can remove the eligible Roth destination and change future tax or withdrawal behavior |
| Owner | Editable within household and individual-account constraints. Changing it may redirect which participant can use the account |
| Opening balance | Editable as a plan input subject to normal account validation. Adding a positive balance explicitly introduces opening assets. Projected Roth credits do not populate this field |
| Investment return | No separate account-level control on the ordinary Roth IRA. Household investment assumptions govern projected returns |
| Withdrawal priority | Uses the configured household withdrawal strategy and applicable account ordering. No generated-account priority field |
| Identifier | Account has no account UUID or generated-origin field. Edit creates a replacement object in the same list slot. Projected positions reference the source object within a run. Frozen attribution uses snapshot-local occurrence references against the frozen account list. Projection UUIDs are separate |
| Remove | Uses the normal AccountsView removal action, with no generated-account dependency protection |
| Conversion destination | Calculated again from owner, type and portfolio order on a later run. There is no saved per-request destination ID to repair |

General field validation protects account shape, rather than continued use by a conversion schedule. The demonstrated architecture permits opening-balance, owner and type changes without consulting the conversion workflow. That is a live-input integrity and clarity risk. There is no evidence of automatic balance duplication, duplicate conversion credit, disappearance on reload or edits rewriting frozen results. [AccountsView](src/main/java/com/daviddunn/retirementplanner/ui/views/AccountsView.java) · [AccountDialog](src/main/java/com/daviddunn/retirementplanner/ui/dialogs/AccountDialog.java) · [Account](src/main/java/com/daviddunn/retirementplanner/domain/financial/Account.java)

## Save, Open, History, Swap and growth

The repository writes the entire plan using ordinary roth subtype encoding and restores the stored account list on Open. Save As copies current inputs and associations through the controller workflow. The creation test round-trips the ordinary account and checks its presence in snapshots without a schema change. A saved zero opening balance remains zero even after positive simulated conversion years. A manually edited positive opening balance persists as user input. A row left behind after disablement is an unused ordinary Roth destination, which can still be reused or removed.

CompleteProjectionSnapshot freezes inputs and results. RetainedProjectionSnapshot resolves account occurrences against that frozen input list. The controller restores retained graphs for history and restores/swaps frozen input and result associations between Current and Baseline. Historical PDF export uses retained context when exporting a historical result. This isolates the prior allocation from later live editing. R3 scheduling and R4 successor eligibility are separate applied evidence from the account list. Schema 12 freezes original rollover IRA execution and schema 13 freezes combined traditional IRA/401(k) execution. A generated ordinary account needs no additional marker under those schemas. Existing refusal handling preserves retained results. A confirmed plan edit and subsequent successful projection are separate operations, so a later refusal does not undo an already applied account edit. The audit did not run a generated-account-specific native History, Swap or PDF exercise. [Controller](src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java) · [Retained snapshot](src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java) · [R4-D4 evidence](PHASE-R4-D4-COMBINED-IRA-401K-SPOUSAL-INHERITANCE.md)

ProjectionEngine obtains the annual return from the economic path and applies annual investment growth before conversion. A newly created zero-balance account earns no growth on its zero opening principal. Conversions increase its closing balance, which participates in growth in later years. Multiple conversions build on the same receiving position. An existing destination receives the same household return treatment. No source return is inherited and no fixed Roth-specific return is applied. For a future January opening rollover, apply its internal debit and credit before the annual growth pass if that is the certified transfer date. The rolled principal then earns destination growth exactly once in that year. If an approved chronology places the transfer after growth, the source receives that year's growth and only its remaining eligible balance moves. A destination receiving both a rollover and later conversions needs one balance and separately attributed transfer events. [ProjectionEngine](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java)

## Reuse for a spousal Roth 401(k) rollover

| | Ordinary conversion | Proposed eligible direct rollover |
|---|---|---|
| Source and trigger | Eligible pretax source under a configured conversion request | Original designated Roth 401(k) under a supported death and employer-plan disposition |
| Destination | Eligible ordinary Roth IRA of conversion recipient | Existing eligible ordinary Roth IRA of the survivor |
| Tax and cash | Actual conversion is generally taxable. Internal principal movement creates no spending cash | Eligible direct transfer creates neither taxable conversion income nor spending cash under the approved scope |
| Ownership and evidence | Existing conversion allocation, R3 schedule and applicable R4 source authority | Independently proved surviving-spouse entitlement, authorized plan distribution/rollover, effective date, mandatory exclusions, source and destination occurrences |

Reuse the ordinary Roth IRA and first eligible survivor-owned lookup, subject to approval of the selection rule. A single survivor account may receive both transactions without a second position. The existing apply service is tied to conversion enablement, sources and scheduling. Calling it to create or authorize a rollover would make a valid death transaction depend on an unrelated conversion request. Existing UI confirmation can serve as a pattern for a separate explicit setup action if later requested.

The R4-D5 blocker remains. Account type and participant facts do not prove spouse entitlement, plan rollover permission, earliest available date or excluded mandatory amounts. The traditional 401(k) confirmation covers a different transaction and Roth editing does not preserve it as a Roth attestation. Before financial implementation, approve narrowly scoped evidence for Roth IRA own-account entitlement and for each employer source. Establish plan permission, recipient, eligible amount and supported chronology, including prior mandatory distributions where relevant. Bind the evidence to the actual source and modeled death. Missing, stale or incompatible facts should trigger the established refusal. [R4-D5 legal and input findings](PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md)

For a supported rollover, record source occurrence, survivor, date, destination occurrence, mandatory exclusions and amount. Debit the source before crediting the same amount to the destination. A transfer receipt must stay distinct from conversion income and ordinary cash withdrawals. The depleted employer source remains distinguishable in the lineage. The transfer neither authorizes an employer-origin traditional conversion nor produces a Roth lifetime RMD. Test original Roth IRA succession independently as an effective ownership change without a transfer credit.

## Account-management alternatives

| Option | Benefits and risk | Work, compatibility and transaction effects | Complexity |
|---|---|---|---|
| A. Visible ordinary account | Established workflow and user control. Editing opening balance, owner or type can change future results and removing the last eligible account reduces capacity or causes refusal | Use current editor and normal persistence. No change to ordinary conversions or prior history. Require a suitable existing destination for initial rollover | Low |
| B. Visible protected generated account | Clear origin and protection of type, owner and zero opening principal. Requires a supported correction or promotion workflow for a real balance | Add explicit origin metadata, UI and domain validation and controlled removal. Old names cannot safely establish origin. Applies to new generated accounts only unless users explicitly adopt protection. Include both workflows and mixed legacy/new plans in tests | Medium |
| C. Projection-only destination | Eliminates editable opening-placeholder risk. Removes the receiving account from saved-input configuration and requires deterministic selection and reconstruction | Introduce occurrence allocation, projected destination reporting, policy dispatch and independently replayable identity. Migrating ordinary conversions would change their established contract | High |
| D. Persisted conversion destinations plus projected rollover destinations | Keeps existing conversions intact and avoids a live plan mutation when a rollover lacks a destination. Introduces two receiving-account lifecycles and routing ambiguity once both transactions occur | Requires new rollover occurrence rules and result/persistence evidence, plus explicit priority when ordinary and projected destinations coexist. Keeps old conversions on their existing route | High |

Initial recommendation is A with a required preexisting recipient-owned Roth IRA. If automatic rollover setup is later approved, make it an explicit confirmed plan-input action, enforce zero opening dollars, and reuse an existing eligible destination. Preserve visible rows and ordinary conversion behavior. Revisit B only if users need identity protection and approve a lifecycle that supports genuine opening-balance corrections. The current setup method already provides idempotent creation while an eligible destination remains present.

## History and proposed sequence

1. Approve entitlement evidence and timing boundaries separately for original Roth IRA and employer Roth. Choose the first eligible survivor Roth in plan order or approve a new selection input. Establish how relevant input changes invalidate prior evidence.
2. Implement separately applied Roth succession evidence for the bounded route. Existing schema 12 and 13 dispatch stays authoritative for their original results. Decide whether a new retained schema is required after verifying that the current readers can bind and validate the new events without ambiguity. A future marker needs independent replay from frozen inputs with complete annual financial evidence, including occurrence-level transfers and recipients. Preserve projection UUIDs and associations.
3. Certify both death directions, missing and existing destinations, repeated refresh and failed-run preservation. Add independent conservation oracles for rollover before growth, conversion after growth, shared destination credits, zero cash or tax from rollover and separate taxable conversion receipts. Cover missing permission and mandatory exclusions. Verify tamper rejection, Save/Open, Save As, both Swap directions, History and PDF for old and new identities.
4. Consider explicit automatic setup only if requiring an existing account creates a usability problem. Before adopting protected or projected accounts, certify repeated Apply, Cancel, disablement, deletion, reload and historical reconstruction. Existing targeted coverage establishes current ordinary conversion behavior. It does not certify these future rollover paths.

Approval is needed for evidence and dates, destination selection, whether rollover setup may create a persisted row, and whether generated accounts warrant durable protection. No Roth succession implementation was performed.

## Modeling Policy Documentation Impact

Reviewed both the [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither requires a status correction. The central document already treats Roth succession as approved future work, and the reconciliation report identifies unresolved proof, dates and history. This audit establishes a candidate user-guide clarification for the Roth conversion section. Confirmed Apply can add a visible ordinary zero-opening-balance plan account, and simulated proceeds remain in results. No new feature, restriction or certification was established. Any future phase must review both documents and reconcile accepted changes after native Windows acceptance and before its checkpoint.

## Verification

Ran IntelliJ bundled Maven offline with the workspace .codex-m2 repository and the four classes below. Exit code 0. No full suite or native manual workflow was run.

| Test class | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| ProjectedPortfolioRothConverterTest | 14 | 0 | 0 | 0 |
| RothConversionDestinationServiceTest | 9 | 0 | 0 | 0 |
| RothConversionPersistenceTest | 6 | 0 | 0 | 0 |
| RothConversionMainWindowTest | 17 | 0 | 0 | 0 |
| Total | 46 | 0 | 0 | 0 |

The targeted tests cover two-editor Apply and Cancel, Save without automatic creation, collision-safe names and owner order, rollback after a second addition fails, equivalent manual-account finances, conversion allocations and persistence. No generated-account delete/change-owner interaction was run. Those consequences follow from the ordinary edit and removal paths inspected above. No personal plan files were opened. The tracked and cached whitespace checks passed. The report was separately checked for trailing whitespace, relative links and private inputs.
