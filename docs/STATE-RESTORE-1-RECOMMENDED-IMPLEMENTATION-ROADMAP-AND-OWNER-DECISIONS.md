# STATE-RESTORE-1 — Recommended implementation roadmap and owner decisions

**29 December 2026 · [STATE-RESTORE-2A Group B](STATE-RESTORE-2A-GROUP-B-IMPLEMENTATION-REPORT.md) CERTIFIED. The owner confirmed all five [native Windows acceptance](STATE-RESTORE-2A-GROUP-B-NATIVE-WINDOWS-ACCEPTANCE.md) categories passed with no defects or additional observations.** The owner extended three Detailed / NIIT Off income profiles to all eight jurisdictions using the shared zero-tax policy. Florida supplies the three permanent transitions. The other seven supply 21 supplemental cases. T05 increased from 77/123 to 80/123. The 3,095 permanent attempts returned 1,826 calculations and 1,269 expected refusals. All three Group A fingerprints were reconstructed exactly. The decision leaves Groups C and D, T06 restoration, individual positive-tax expansion and Arkansas pending separate approval.

**State Taxation Decoupling and Federal Retirement Calculation Independence.** Select capabilities by financial facts and policy. Historical jurisdictions provide comparison evidence. Use each applicable state adapter for tax, qualification and provenance. Keep named jurisdictions out of new engine and shared federal retirement, RMD, succession, conversion, income and funding logic. Equivalent federal facts and reference balances must retain the same federal authority and statutory method. State liabilities can affect funding and future balances. Remove artificial coupling only within approved, verified scope. Preserve genuine safeguards, existing history and controlled Arkansas.

**29 December 2026 · [STATE-RESTORE-2A Group A](STATE-RESTORE-2A-GROUP-A-IMPLEMENTATION-REPORT.md) CERTIFIED · [Owner Windows acceptance](STATE-RESTORE-2A-GROUP-A-NATIVE-WINDOWS-ACCEPTANCE.md) passed in all seven categories.** The permanent comparison confirmed exactly the 19 owner-approved T05 transitions. Detailed / NIIT Off increased from 58/123 to 77/123. Detailed / NIIT On remains at 27/123. T01–T04 and controlled Arkansas are unchanged.

The shared calculation covers all 20 ordinary jurisdictions for one person filing Single with exactly one primary Traditional IRA, no opening RMD data, no income sources or conditional benefits and no enabled Roth conversion. Each state still checks qualification. Michigan retains its other supported profiles. The 3,095 permanent attempts yielded 1,823 calculations and 1,272 expected refusals, with zero unexplained differences and zero lost capabilities. V4 and annual schema 1 remain in use. Financial safeguards and historical qualifications remain in force. Full bounded regression remains deferred to STATE-RESTORE-4.

**28 December 2026 · Owner disposition of STATE-RESTORE-1.** The owner accepted the audit and its nine decisions. The owner certified [B3A](B3A-IMPLEMENTATION-REPORT.md) on 29 December 2026 after [native Windows acceptance](B3A-NATIVE-WINDOWS-ACCEPTANCE.md).

1. Reuse the shared architecture across 20 ordinary jurisdictions. Keep controlled Arkansas separate.
2. Deliver the permanent independent Tax Configuration workspace with zero financial admission changes.
3. Proceed in order through B3A → STATE-RESTORE-2A → 2B → 3 → 4 → B3B. Each later step needs its own implementation authorization.
4. Return the original 38 proposals (19 T05 and 19 T06) and every further admission change for separate owner approval. The [inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv) grants no transition.
5. During 2B, extend the temporary ordinary and survivor pension NIIT assumption to eligible, separately approved T06 cases. This is future policy. Current T06 pension refusals remain.
6. Keep Michigan qualification safeguards and defer deduction-election enhancements.
7. Reuse historical evidence first. Any new authority, schema or migration needs separate approval.
8. Retain controlled Arkansas execution, funding and conversion proof, qualification checks and annual reconciliation.
9. Use focused tests and permanent comparisons during implementation. Defer full bounded regression to STATE-RESTORE-4 unless a material risk warrants earlier owner review.

## Original recommendation

This recommendation preceded the owner disposition above. Read it with the [architecture and capability audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md), [jurisdiction matrix](STATE-RESTORE-1-STATE-EXECUTION-PATH-AND-DEPENDENCY-MATRIX.csv), [exact transition inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv) and [B3A design](STATE-RESTORE-1-B3A-IMPLEMENTATION-DESIGN-AND-READINESS.md).

## Sequence

Use five phases after the audit. Shared detailed restoration has two separately approved and verified checkpoints. This allows one integration of state dispatch, household retirement selection, annual settlement and retained evidence while isolating the additional NIIT, pension and disclosure risks. Keep Arkansas controlled. One later consolidated financial certification covers both shared checkpoints and Arkansas.

| Phase or checkpoint | Scope | Relative effort | Recommended reasoning |
|---|---|---|---|
| B3A | Permanent independent Tax Configuration workspace | Medium–large | High |
| STATE-RESTORE-2A | Shared detailed NIIT Off | Large | Extra high |
| STATE-RESTORE-2B | Shared detailed strict and bounded NIIT On with pensions | Large | Extra high |
| STATE-RESTORE-3 | Controlled Arkansas | Large | Extra high |
| STATE-RESTORE-4 | Consolidated detailed state certification | Medium–large | Extra high |
| B3B | Remaining UI integration and legacy dependency cleanup | Medium | High |

No step authorizes the next. Financial transitions require explicit owner approval. The CSV lists original proposals, conditional candidates, historical counterparts and refusal controls separately. The historical preservation population also requires comparison of cases outside the permanent inventory. No blanket jurisdiction, product or household admission follows from a successful single fixture.

## B3A — Permanent Tax Configuration

**Scope and gain.** Replace the partial workspace with one independent editor for residence, method, estimator assumptions and Federal NIIT. Make all six pairs selectable and saveable. Keep explicit Apply, Cancel, File Save and separate Results recalculation. Enable the actual desktop launch of currently supported detailed calculations. Provide clear known-unavailable and execution-required states. Keep legacy conversion explicit.

**Components and dependencies.** Use `PlanningModeView`, `AssumptionsView`, `BasicStateTaxEstimatorPane`, `MainWindow`, `ApplicationController`, `TaxPolicyResolution`, `FinancialCapabilityResolution`, existing wizard, dependent editor, Results and persistence components. Follow the companion design. B3A does not depend on detailed financial expansion.

**Admission.** Zero changes. Keep T05 at 58/123 and T06 at 27/123 for the current reference. Preserve T01–T04 execution, existing analyzer routes and original history. No new licensing or persistence requirements.

**Risks.** The present editor can split commits, and the partial NIIT control excludes detailed plans. Explicit detailed recalculation can fall through to a cached projection. Current invalidation does not uniformly preserve accepted displays. Legacy adoption can affect analyzer eligibility. Resolve those workflow problems without bypassing admission.

**Focused verification.** Run the existing tax choice, planning workspace, estimator, controller publication, independent persistence, recovery, historical Swap, PDF and analyzer association tests affected by the change. Cover all six choices with raw absent, Basic and Advanced, both preferences, changed residence, pending review, malformed settings, unsupported combinations and cancellation. Run the permanent comparison if changes materially affect calculation dispatch or admission.

**Native Windows.** Require owner confirmation of new-plan review, legacy adoption and preservation, draft cancellation, explicit Apply, ordinary and unsupported calculation, separate Save and Save As, Close/Open, stale retention, cancellation, selected role evidence, both saved Swaps, ledger, View PDF and Save PDF. Use the actual workspace and Results action.

## STATE-RESTORE-2A — Shared detailed NIIT Off

**Scope and gain.** Connect certified federal household, retirement, RMD, conversion, spending and Medicare workers to `AnnualStateTaxPolicy.Detailed` and the 20 registered jurisdictions. Preserve state formulas, recipient and source classifications, jurisdiction-specific rule versions and affirmative zero. Remove raw-mode and named-state prerequisites only for the approved independent route. Verify explicit behavior across absent, Basic and Advanced forms and both application preferences.

**Components.** Extend effective capability selection in `IndependentPlanTaxPolicy`, `IndependentTaxProjection`, `FinancialCapabilityResolution`, `FederalRetirementCapability`, `FederalRetirementIntegration` and the existing `ProjectionEngine` bindings. Reuse `ProductionStateTaxService`, `TaxFundingCalculator`, `RothConversionBracketFillCalculator`, `MedicareSettlement` and all existing adapters. Align scheduling and destination setup, frozen capture, annual evidence, reporting and replay. Use actual source attribution, transfer and funding facts. Keep state deductions out of Off.

**Approval groups.**

- A, certified for the 19 T05 non-Michigan ordinary singles, increased T05 to 77/123.
- B, certified for the three T05 Florida reference profiles across Alaska, Florida, Nevada, New Hampshire, South Dakota, Tennessee, Texas and Wyoming. Preserve actual annuity recovery, original and recipient ownership, settlement, Brokerage limits and each adapter's identity.
- C1–C9, the 25 common Michigan T05 candidates, and D, five T05 conditional candidates, only for individual subsets whose required state facts and historical evidence are proven. Do not infer Michigan election or scheduling authority.
- Compare the 106 non-Arkansas T05 legacy reference rows, including seven Michigan, 48 zero and 51 other ordinary successes. The three controlled T05 references remain for phase 3. Preserve all original legacy execution. A missing permanent counterpart does not authorize its addition.
- Preserve the ten analogous federal refusals, both Michigan annuity refusals and controlled Arkansas boundary. An accurate later diagnostic may differ only under an approved and explained transition.

**Future opportunities requiring approval.** For C, separate household and succession evidence from the reference residence and test equivalent ownership, RMD and conversion cases by capability. For D, prove receipt classification and state-specific deductions before sharing conditional income treatment. For 2B, distinguish strict and bounded NIIT, verify pension and Brokerage reconciliation and retain actual state settlement. Preserve the named-state bracket-fill safeguards until equivalent attribution is proven. None of these reviews grants new admission.

**Dependencies and risks.** Preserve live and retained eligibility separately. V4 and annual 1 are the first ordinary evidence candidates. Existing annual restrictions on SEP, SIMPLE, expanded employers, transfers and succession require proof before admission. Preserve established historical semantics. Review each use of state-disabled pricing in conversion cutoffs, Roth evidence and transfer behavior. No global switch or silent legacy substitution. Stop if an existing contract cannot express the required evidence.

**Focused verification.** Use Florida for zero and legacy decoupling, Michigan for existing behavior and qualification, Illinois for subtractions, Pennsylvania for guarded qualification, Kentucky for recipient pricing, Mississippi for source-sensitive trials and Alabama for deduction feedback. Parameterize ordinary settlement, jurisdiction, method, status, required evidence, refusals and historical controls across all 20 adapters. Cover both mortality directions, both elections, the 18 products individually and in applicable mixes, RMD timing, rollover evidence, same-owner capacity, cash ordering, conditional payments, pension and annuity qualification, partial first year, filing and Medicare retries. Preserve financial assertions. Compare all 3,095 attempts using only approved, enumerated differences and reconstruct prior financial, policy and capability evidence.

**Native Windows.** Require representative newly enabled zero and positive state calculations, qualifying and refused retirement cases, an approved succession case, ledger and history, saved Swaps and both PDF actions. Record actual accepted identities and frozen inputs. Combine unchanged walkthroughs with the next checkpoint when the same workflow remains covered.

## STATE-RESTORE-2B — Shared strict and bounded NIIT On

**Scope and gain.** Add independent explicit NIIT to the same registered state path. Reuse the certified classification before execution. Integrate the ordinary and survivor pension assumption at the same checkpoint to avoid two rounds of pricing, disclosure and evidence changes.

**Components.** Share `IndependentTaxProjection.niitScope` decisions and relevant federal source and specialist checks. Bind `BoundedNiitAuthority`, `FrozenNiitRules`, annual pension results and the selected detailed settlement together. Address `NonqualifiedAnnuityAdmission`, `PensionNiitPolicy`, `TaxFundingCalculator.forBoundedFederalNiit` and `withAnnualPensions`, `ProjectionEngine.RunPricing`, frozen input selection, `AnalysisSnapshotCodec`, retained NIIT evidence and reporting. Do not alter the original T02 or T04 replay decision by changing a live helper globally.

**Approval groups.**

- A, the 19 T06 ordinary strict-zero singles. Exactly those changes would give 46/123.
- B, three Florida bounded cases, two positive and one zero.
- C1–C9, 25 common Michigan T06 candidates, only as individually supported by retirement, pricing and state evidence.
- E1, 14 strict pension-related controls including the distinct ON preference case and the additional indMI verification. E2, eight bounded Brokerage and growth controls. Keep the 20 previously certified federal pension shape matches separate from the one additional candidate and five blocked overlaps. They are already contained in the named populations.
- Compare 292 non-Arkansas historical T06 references, comprising 104 Michigan, 82 shared zero and 106 other ordinary successes. Keep the other two for the controlled phase. Preserve the 24 federal and two Michigan annuity restrictions plus the controlled Arkansas boundary.

**Dependencies and risks.** Complete 2A settlement and evidence checks first. Current bounded binding disables state pricing. Current annual pension binding excludes state-enabled requests. Preserve strict failure without fallback, exactly one modeled receipt per year, source-specific exclusions, state-specific pension qualification and accurate disclosure. Keep NIIT inside federal tax once, including Alabama's separate eligible federal-liability deduction. Never create new taxable investment income from excluded growth.

**Focused verification.** Test strict and bounded zero and positive, both funding orders, ordinary and survivor payments, original ownership, taxable annuity portion, recovered investment, unknown Brokerage gains, cash and retained growth, tax-funding feedback, age boundaries, Medicare tiers and wrong or missing evidence. Use the certified Florida positive pension control, including $218.88 NIIT where equivalent inputs establish it. Verify Alabama deduction and source-sensitive conversion trials, unsupported pension origins, refusal of unclassified taxable conditional income, scope corruption and saved replay. Parameterize the shared states and compare the permanent streams with the approved transition list.

**Native Windows.** Require strict, bounded and ordinary pension cases, including a positive result and a refusal, accurate state and NIIT disclosure, changed configurations, saved selection, ledger, historical replay, View PDF and Save PDF.

## STATE-RESTORE-3 — Controlled Arkansas

**Scope and gain.** Integrate independent T05/T06 into the existing Arkansas production route. Preserve dedicated annual, funding and target proofs. Supply the same frozen federal pricing policy to every trial, reconciliation and final candidate. Keep deterministic controls, progress, interruption and stale-result protection.

**Components.** Use `ProjectionEngine.forArkansasProduction`, controlled execution, `ArkansasProjectionValidation`, `ArkansasAnnualFunding`, `ArkansasMinimumFundingSolver`, `ArkansasRothFunding`, `ArkansasTargetBounds`, `ArkansasProductionTaxCalculator`, `ArkansasIncomeReconciliation`, controller diagnostics and Arkansas retained evidence. Do not register Arkansas as an ordinary calculator.

**Proposed approval group F.** Compare the independent counterparts of `U02-AR-singleBroker`, `U02-AR-singleRegular`, `U02-AR-singleHigh`, `L04-AR-singleHigh` and `L04-AR-singleRmdHigh`. These five successful legacy controls are outside the permanent independent primary set. Assess `I05-AR-single` and `I06-AR-single` for truthful controlled diagnosis only. Their success is unproven. Preserve unresolved low-income refusal and the explicit regular-only selection boundary.

**Dependencies and risks.** Complete shared explicit NIIT, pension and historical binding first. Legacy federal reconstruction may omit explicit NIIT. Keep approved source, age, actual recipient, completed transfer, additional tax, low-income, regular-only and qualified life-principal boundaries. Preserve the distinction between proof exhaustion, unsupported treatment and demonstrated shortage. Do not infer support for bounded Arkansas from success elsewhere.

**Focused verification.** Reuse existing Arkansas funding, target certification, income, reconciliation and controlled projection assertions. Check high-income and RMD controls, Brokerage and regular-only cases, strict refusal, qualifying principal, fixed and targeted conversion, unreachable target, exact terminal capacity, debit reconciliation, Medicare retries, proof budget, cancellation inside proofs and annual disclosure. Test applicable strict and bounded cases only where separately established. Verify frozen NIIT consistency and historical rule versions. Compare permanent observations and five historical references.

**Native Windows.** Require actual controlled progress, cancellation, correct failure categories and low-income disclosure, successful acceptance, Save/Open, saved Swap in each direction and both PDF actions.

## STATE-RESTORE-4 — Consolidated detailed state certification

**Scope and gain.** Certify the combined approved implementation and document the exact limits of each supported state and household group. No new admission in certification. Resolve unexplained differences before declaring closure.

**Required evidence.**

1. Preserve the 3,095-attempt reference with primaries, supplements and aliases separate. Report exact new calculations, retained refusals, changed diagnostics, execution failures and authorized deltas. Reconstruct predecessor financial, policy and capability fingerprints. No silent expectation regeneration.
2. Compare all 403 B2-G historical reference rows, preserving the 402 distinct independent inputs and both Florida annuity references. Record state, actual execution family, raw-field independence, historical scope, ledger, ownership, evidence and replay. Keep historical and permanent counts separate.
3. Parameterize all 21 jurisdictions against existing state oracles. Cover affirmative zeros, individual adapters and gated Arkansas. Exercise applicable household, owner, mortality, election, account, RMD, conversion, conditional income, annuity, pension, NIIT, funding, filing, Medicare and partial-year boundaries from the audit.
4. Verify production Save, Save As, Close/Open, Current and Baseline identities, both saved Swaps, historical replay, tamper rejection, cancellation, stale refusal and recovery. Exercise actual Results Summary, Yearly Details, Account Projection Ledger, View PDF and Save PDF. Confirm analyzer associations and existing launch restrictions.
5. Run the unchanged approved bounded regression selector with the project-specified IntelliJ Maven and repository-local cache. Use [EST-RESTORE-10 reproduction and exceptions](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md) as the reference. Account explicitly for all skips, previous timing sensitivity, separately excluded performance exceptions, failures and targeted closure. Do not add exclusions or count overlapping rechecks as unique coverage.

**Regression justification.** The combined implementation crosses shared annual settlement, source attribution, explicit NIIT, conversion trials, Medicare, state adapters, persistence and presentation. Permanent register coverage alone cannot establish all interactions. Defer broad regression until this checkpoint unless a material shared-engine change invalidates prior evidence or focused verification reveals unexplained differences or broader cross-feature risks. Document the justification before any earlier full invocation. Reuse successful unchanged evidence and retain all substantive assertions.

**Native Windows.** Consolidate acceptance across shared and controlled paths. Reuse owner-confirmed unchanged walkthroughs, document exercised build and file identities and repeat materially affected workflows. Unverified or excluded cases require a clear status and separate owner decision where material.

## B3B — Remaining UI integration and legacy dependencies

**Scope and gain.** Complete dependent tax editors, validation, setup assistance, accurate state and NIIT reporting, historical comparisons and remaining legacy presentation dependencies after detailed certification. Retire duplicate controls only after equivalent authoring, recovery and analysis access are established.

**Admission.** No new financial, historical or analyzer admission. Preserve approved state behavior, legitimate legacy workflows and raw-mode history. Keep active analyzer dependencies through subsequent analyzer integration if necessary. Defer broader retirement of compatibility infrastructure to separately approved cleanup.

**Risks and verification.** Recheck both method changes and historical selection, orphaned setup paths, dormant settings, labels, reports, saved associations and supported launches. Focus controller, editor, comparison, persistence and PDF tests on changed behavior. Require native Windows review of materially changed navigation, authoring, comparison and reporting. No repeat full regression solely for documentation or publication.

## Original decision requests and approval boundaries

| Decision | Recommendation and approval boundary |
|---|---|
| 1 · Audit disposition | Accept the 20 shared jurisdictions and separate controlled Arkansas architecture. No additional states or solver replacement. |
| 2 · B3A | Authorize the permanent workspace first with zero admission changes, explicit adoption, retained legacy access and owner-operated native acceptance. |
| 3 · Original 38 | Decide the exact 19 T05 and 19 T06 Group A transitions separately. Do not treat the previous proposal as authorization. |
| 4 · Additional candidates | Decide B, C, D, E and F by phase and proven subset. Preserve all genuine limitations. Any transition beyond the listed cases needs explicit identification and approval. |
| 5 · T06 pensions | Extend the existing ordinary employer and unknown-origin assumption, including survivor payments, to separately approved T06 cases. Retain unverified qualification disclosure and state safeguards. |
| 6 · Michigan | Preserve existing estimates. Decide separately whether to commission deduction-election modeling. No silent expansion of retirement qualification, successor deductions or conversion schedules. |
| 7 · Historical evidence | Require reuse-first proof. If existing contracts cannot retain approved behavior truthfully, bring the smallest evidence proposal and corruption checks for separate review before changing serialized meaning. No V11, annual schema, authority removal or migration is approved here. |
| 8 · Arkansas | Authorize controlled integration separately with current solver budgets, qualification, diagnostics and explicit federal reconciliation. No presumed success for the ordinary low-income singles. |
| 9 · Verification | Accept focused tests and permanent comparisons during material incremental changes, with full bounded regression at consolidated certification unless earlier risk warrants escalation. |

The subsequent Group A decision covers only the T05 subset of item 3. The separate Group B decision covers only the shared zero-tax T05 subset of item 4. All other financial admission decisions remain open. Preserve the [AGENTS instructions](../AGENTS.md), existing modeling boundaries, financial oracles and approved roadmaps. No investment taxation expansion, pension qualification, standalone inherited IRA modeling, analyzer execution expansion, financial licensing tie, or broad refactor is included. The owner authorized separate certification checkpoints for Groups A and B.
