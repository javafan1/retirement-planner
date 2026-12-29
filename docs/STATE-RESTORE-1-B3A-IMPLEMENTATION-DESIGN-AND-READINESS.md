# STATE-RESTORE-1 — B3A implementation design and readiness assessment

**28 December 2026 · Owner-approved design · [Implementation report](B3A-IMPLEMENTATION-REPORT.md) · Windows acceptance passed on 29 December 2026**

The [architecture audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md) found no detailed financial execution prerequisite for B3A. The current model can express and store all six independent choices. The desktop needs a complete editor, an explicit calculation command for every independent method, accurate refusal handling and preservation of accepted results. Financial admission remains unchanged.

The [project roadmap](Roadmap.md) and [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) place this work before shared state implementation. Reuse the [earlier B3 specification](../TAX-CONFIG-B2-F-B3-IMPLEMENTATION-SPECIFICATION.md) where still applicable. Its blanket T04 and married-estimator restrictions have been superseded by [EST-RESTORE-10](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md). The current sequence calls for explicit Apply, separate file saving and separate recalculation.

## 1. Workspace and interaction

Replace **Planning Mode & State Taxes** in its current View position between Assumptions and Roth Conversions with **Tax Configuration**. Preserve the internal navigation alias where needed. Reuse the existing scrollable workspace, theme, focus and help conventions. Leave filing status and unrelated economic assumptions in their existing workspace.

```text
Tax Configuration

Designated State
[ Michigan                              ▼ ]

State Tax Method
( ) Off
( ) State Tax Estimator
(●) Detailed State Calculations

Federal Net Investment Income Tax
(●) Off
( ) On

Calculation availability
[Current plan-specific status and explanation]

[ Apply Configuration ]    [ Cancel ]
```

The example illustrates a saved selection. It does not prescribe a default jurisdiction.

| Control | Design and financial boundary |
|---|---|
| Designated State | Searchable full state names from all existing residence identities, with the saved code preserved. Full-year designation stays available while Off. Display detailed availability separately. Do not substitute Michigan or project a state change silently. |
| State Tax Method | One keyboard-selectable group for Off, State Tax Estimator and Detailed State Calculations. Off bypasses state settlement. A shared zero is a calculated detailed result. Show jurisdiction-specific choices only where relevant, including Arkansas's existing low-income policy. |
| State Tax Estimator Settings | Show only for the estimator. Preserve dormant values. Reuse the rate, Social Security, pension/annuity, pretax and Roth conversion inclusion percentages, starting deduction, indexing, catalogs, reference preview and residential review. |
| Federal Net Investment Income Tax | One independent Off/On group for every method. Incorporate the existing partial R1 selector as this control, removing the duplicate editable path. On preserves source and evidence requirements. Do not expose strict and bounded as user-selectable alternate solvers. |
| Calculation availability | Explain known configuration, review, source and jurisdiction restrictions. When execution is required, say eligibility will be checked at calculation. Distinguish unsupported from malformed and from already accepted history. |
| Footer | Apply Configuration updates the in-memory plan. Cancel discards every pending tax edit. Standard Save or Save As persists applied choices. Results Summary provides the separate Recalculate Projection action. |

Support logical Tab order, arrows and Space for choices, accessible labels, first-error focus, wrapping status and keyboard access at 125–200% scaling. Preserve Light and Dark focus visibility and use text for every warning. Navigation, Open, Close and file saving must resolve pending drafts consistently. Avoid split commits with general Assumptions.

## 2. Existing model and persistence

| State method | Java and persisted value | Federal NIIT Off | Federal NIIT On |
|---|---|---|---|
| Off | `OFF` | T01 | T02 |
| State Tax Estimator | `ESTIMATOR` | T03 | T04 |
| Detailed State Calculations | `FIFTY_STATES` in Java, `50_STATES` on wire | T05 | T06 |

Retain the existing version-1 representation, for example

```json
{"independentTaxPolicy":{"version":1,"options":{"stateMode":"50_STATES","niitMode":"ON"}}}
```

The wire value identifies the detailed method. It grants no additional jurisdiction. Preserve `planningAssumptions.stateTaxAssumptions.jurisdiction`, `SIMPLIFIED_STATE_ESTIMATE`, no effective-rate override, Arkansas STRICT default or saved explicit regular-only policy, `basicStateTaxEstimatorAssumptions`, and the exact optional raw `financialCalculationMode`. The lower-level state calculation method does not select the three-way workspace method. Preserve application defaults and state preference independently.

Reuse `RetirementPlan`, `RetirementPlanSnapshot`, `ProjectionInputs`, `JsonRetirementPlanRepository`, `ProjectionSnapshotComponents` and existing snapshot codecs. Plan storage and calculation eligibility are separate. Valid unsupported choices must survive Save, Save As and Close/Open. Reject malformed enums, missing explicit selections, unknown policy versions and invalid nulls. Preserve the existing legacy missing-state interpretation without defaulting an invalid explicit state. No new schema, global setting or migration is required to represent the six choices.

## 3. Minimum source changes

Names below are relative to [the production package](../src/main/java/com/daviddunn/retirementplanner/). These are proposed changes only.

| Component | Source finding and minimum work |
|---|---|
| [PlanningModeView](../src/main/java/com/daviddunn/retirementplanner/ui/views/PlanningModeView.java) around 109–169, 217–235 and 280–343 | The opt-in checkbox establishes estimator Off and the R1 NIIT editor omits detailed policies. Incorporate both into one independent method and NIIT draft. Keep a clearly separated legacy path while needed. Do not present two controls for one editable value. |
| [AssumptionsView](../src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java) around 722–731 and 1488–1612 | Replace separate opt-in and NIIT updates with one validated draft containing residence, method, Arkansas policy, NIIT and estimator review. Remove the detailed exclusion from editing. Use all existing residence values for independent plans. Coordinate pending unrelated assumptions without partial mutation. |
| [BasicStateTaxEstimatorPane](../src/main/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPane.java) around 148–211 and 243–327 | Retain validation, draft, review, reference and revert behavior. Stage changes in the parent draft. Its current callback can commit independently and must not escape parent Cancel. Suggestions need visible review before acceptance. |
| [MainWindow](../src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java) around 1275–1329, 1543–1590 and 1775–1790 | Update navigation and status. Route every independent explicit recalculation through the controlled controller command, including detailed Michigan. Preserve true legacy dispatch. Avoid calc-on-Apply and new-plan automatic calculation before review. |
| [ApplicationController](../src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java) around 183–195, 1321–1355, 1395–1440, 1512–1558, 1819–1820 and 2573–2608 | Use a common independent command, readiness checks, precise notices and controlled publication. Preserve accepted display, details, chart and role identity when applicability changes. Current retention contains estimator and Arkansas special cases. |
| `app/projection/TaxPolicyResolution` and `FinancialCapabilityResolution` | Reuse existing intent, review, jurisdiction and source decisions. Resolve the proposed policy independently of the global preference and keep execution-required cases distinct. Do not reproduce financial guards in JavaFX. |
| `ui/views/ResultsSummaryView`, Yearly Details, account ledger and `app/export/ProjectionPdfExporter` | Use the selected frozen role for labels and evidence. Correct any applicable method-specific notices. Preserve disabled versus calculated zero and omitted versus calculated zero NIIT. Future bounded detailed results cannot use the existing non-estimator Off label. |
| `RothConversionView`, `PendingRothSchedulingView`, destination setup, `NonqualifiedAnnuityDialog`, `ConditionalBenefitDialog`, pension notices and `ProjectionFailureMessages` | Use effective policy where necessary for truthful editing and diagnostics. Retain unavailable detailed schedules and financial limits. Preserve original payment, basis, qualification and consent. Use Alabama preflight only for applicable detailed requests. |
| `NewRetirementPlanWizard`, `ReviewWizardStep` and plan creation | Prefill valid existing defaults, require explicit review before first independent calculation and retain the existing deferred behavior of empty plans. Preserve legitimate legacy creation where analyzer access depends on it. |
| Controller, JavaFX and persistence tests | Extend assertions for all six pairs, draft cancellation, dormant review, refusal, stale work, saved roles, Open and historical reporting. Preserve prior financial assertions and all applicable analyzer protections. |

### Desktop routing gap

The current window recognizes independent federal-only and independent estimator work in its controlled launch branch. Detailed independent intent is neither a fresh legacy Arkansas entry nor a fresh estimator. The ordinary fallback to `getCurrentProjection()` returns the current projection for Entry.INDEPENDENT. Direct controller compatibility runs can therefore establish Michigan calculations that the ordinary desktop action does not freshly launch.

Reuse `beginIndependentTaxProjection` and the existing controlled completion boundary for all explicit policies. Select labels and error presentation from effective intent. A detailed refusal must not appear as an estimator or Arkansas failure simply because those names occur in shared infrastructure. Do not call financial calculators directly from the view. Retain legacy startup and recalculation paths and prevent duplicate starts.

## 4. Draft, validation and publication contract

1. Load an isolated draft from the applied plan. Retain raw mode absence and any dormant estimator review. No option change mutates the plan or a historical snapshot.
2. Validate ranges using the existing version-1 estimator model. Planning rate is 0–20%, inclusions 0–100% and the optional starting deduction is nonnegative with existing decimal bounds. Keep reference selections and review changes local until Apply. Never silently accept suggestions. A missing, draft or residence-mismatched review prevents estimator execution but does not prohibit storage of valid settings.
3. On Apply, validate the complete proposed change, perform any explicit legacy adoption and commit the draft once. Mark the plan modified, update source revision, cancel obsolete work and invalidate financial applicability. Keep accepted evidence accessible with an accurate outdated notice. A no-op must not introduce an independent policy.
4. Cancel restores the previous draft baseline, including review, reference, residence, NIIT and Arkansas choices. It cannot change application preferences or accepted roles. File Save and Save As persist applied inputs and valid historical roles without calculating.
5. Recalculate only on an explicit user request. Resolve pending changes, check busy, restoration and Swap conditions, resolve current policy and use existing required setup or rollover consent before final freezing. Cancellation of setup aborts the request. Recapture revisions after approved setup.
6. Freeze plan identity, session, revision, epoch, exact document, method, residence, applicable review and rules. Use current controller background work and existing preparation and verification. Reject obsolete completions even when the edited values later resemble their original values.
7. Publish successful verified work atomically. A refusal, invalid input, insufficient funds, cancelled work, stale revision or load conflict cannot replace the previous accepted result. Preserve the actual failure category.
8. Close/Open independently validates both accepted roles. Both saved Swap directions must restore the matching inputs and original selected evidence. Keep existing recovery consent and rejected-role behavior. Do not manufacture a numerical comparison between incompatible policies.

| Situation | What the user can do |
|---|---|
| Malformed configuration | Correct the invalid field before Apply. Explain the error adjacent to the field. |
| Valid choice, known unsupported calculation | Apply and save the choice. Explain why Calculate is unavailable and preserve the controller refusal. Detailed Illinois currently falls here. |
| Valid choice, incomplete review | Retain the draft or dormant values. Explain the review required for the selected residence. |
| Plan-dependent eligibility | Allow explicit evaluation and show the actual refusal if encountered. No promise of successful calculation from preflight. |
| Existing accepted history | View its original method, state, NIIT coverage, timestamp and evidence even when the editable plan differs. State that previous results remain available only when they exist. |

At this checkpoint, independent detailed admission remains Michigan-only with additional raw-mode, account, pension, source and succession limitations. T06 pensions still encounter detailed restrictions. Do not infer nationwide support from the registry or `50_STATES`. Do not silently switch to Off, Estimator or a legacy worker.

## 5. Legacy interpretation and analyzers

| Existing plan | Fresh interpretation before explicit adoption |
|---|---|
| Explicit policy with absent, Basic or Advanced raw value | Explicit options govern intent. Preserve the original raw field and explain any surviving execution dependency. |
| Legacy Basic | Committed state preference disabled gives T01. Enabled gives legacy estimator intent subject to review and existing household limits. |
| Legacy Advanced | Disabled gives T02 intent. Enabled gives T06 intent. Preserve the actual supported worker and scope. |
| Neither field | Preserve absence. Resolve the committed preference and annuity-implied NIIT where applicable. Absence does not select explicit Basic estimator behavior. |
| Unresolved preference | Leave unresolved until the actual setting is available or the user adopts explicit choices. |
| Historical selection | Read the accepted role's validated original authority, inputs, policy and evidence. Fresh intent cannot reconstruct it. |

Show the existing legacy interpretation, any loss of fresh analyzer availability and the effect of conversion before explicit adoption. No silent migration on Open, Cancel, no-op Save, Save As, report viewing or unrelated edits. The current independent policy setter requires a non-null policy. Do not simulate reversal through a null assignment, fabricated raw mode or global preference edit. Provide a verified return or recovery workflow for legacy users and preserve genuine legacy authoring. A saved copy alone does not prove equivalent route access. If reversible provenance requires new storage, stop for a separate owner decision.

Maintain `ApplicationController.blocksFreshBasicAnalysis`, applicable menu gates, supported legacy state-enabled Social Security and Monte Carlo launches, saved associations, original pins and read-only access. Distinguish independent Current, Baseline and editable inputs. Keep legacy controls and dependencies that remain necessary through B3B or later analyzer integration. Do not change analyzer candidate identity, mortality, policy copying, optimization or pricing. The advanced Social Security benefit calculation is separate from financial licensing mode.

## 6. Acceptance and release boundary

Use focused `TaxCalculationOptionsTest`, `PlanningModeViewTest`, applicable `CalculationModeUiTest`, independent policy and snapshot persistence tests, estimator desktop tests, controller refusal and stale-publication checks, history recovery, Results PDF actions, `MonteCarloProjectionAssociationTest` and `Phase12EAssociationTest`. Exercise absent, Basic and Advanced forms and both preferences. Preserve all existing financial admission outcomes. No consolidated regression by default for this isolated workflow phase.

Require owner-operated native Windows acceptance using disposable copies. Exercise a new reviewed plan, a legacy plan with explicit adoption and Cancel, a reopened explicit plan and a genuine supported legacy analyzer route. For all six pairs, verify Apply without calculation, Save and Save As, Close/Open and separate Results recalculation. Include supported Michigan and unsupported non-Michigan detailed choices, estimator review and wrong residence, and NIIT source refusal. Confirm fresh accepted time and identity, cancellation, outdated display, failure retention, Current and Baseline, both saved Swaps, Summary, Details, ledger and both PDF actions. Verify keyboard and scaling access and lack of duplicate tax editors.

B3A changes no financial formulas, state admissions, rule files, pricing policies, account access, historical contracts, licensing or analyzer execution. Delivery of the permanent workspace supplies the owner testing surface for later restoration. No acceptance or implementation has been performed by this audit.
