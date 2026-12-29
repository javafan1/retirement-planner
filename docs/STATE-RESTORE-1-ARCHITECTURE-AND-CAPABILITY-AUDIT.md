# STATE-RESTORE-1 — Detailed state architecture and capability audit

**28 December 2026 · Owner disposition of STATE-RESTORE-1.** The owner accepted the audit and its nine decisions. The owner certified [B3A](B3A-IMPLEMENTATION-REPORT.md) on 29 December 2026 after [native Windows acceptance](B3A-NATIVE-WINDOWS-ACCEPTANCE.md). STATE-RESTORE-2A awaits separate implementation and admission authorization.

1. Reuse the shared architecture across 20 ordinary jurisdictions. Keep controlled Arkansas separate.
2. Deliver the permanent independent Tax Configuration workspace with zero financial admission changes.
3. Proceed in order through B3A → STATE-RESTORE-2A → 2B → 3 → 4 → B3B. Each later step needs its own implementation authorization.
4. Return the original 38 proposals (19 T05 and 19 T06) and every further admission change for separate owner approval. The [inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv) grants no transition.
5. During 2B, extend the temporary ordinary and survivor pension NIIT assumption to eligible, separately approved T06 cases. This is future policy. Current T06 pension refusals remain.
6. Keep Michigan qualification safeguards and defer deduction-election enhancements.
7. Reuse historical evidence first. Any new authority, schema or migration needs separate approval.
8. Retain controlled Arkansas execution, funding and conversion proof, qualification checks and annual reconciliation.
9. Use focused tests and permanent comparisons during implementation. Defer full bounded regression to STATE-RESTORE-4 unless a material risk warrants earlier owner review.

## Original audit record

This assessment covers deterministic independent Detailed State Calculations with Federal NIIT Off (T05) and On (T06). It records findings at the owner-certified EST-RESTORE-10 checkpoint. It grants no admission, implementation, financial-policy, schema, migration or analyzer authority.

**Recommendation.** Deliver B3A first. Twenty jurisdictions share ordinary annual settlement. Arkansas requires its controlled execution path. Most household and federal financial behavior is reusable from T01–T04. The major gaps are retirement and pricing selection before settlement, state qualification of actual receipts, and proof of what was executed after settlement. No evidence justifies wholesale solver consolidation or another projection engine.

## Deliverables and evidence boundaries

- The [state execution-path and dependency matrix](STATE-RESTORE-1-STATE-EXECUTION-PATH-AND-DEPENDENCY-MATRIX.csv) identifies each jurisdiction, worker, source restrictions, trial pricing, legacy reference counts and verification needs.
- The [proposed admission transition inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv) names every refused T05/T06 primary, including the original 38 proposals, controls that should remain refused and five additional historical Arkansas counterparts. The inventory guide below explains the populations.
- The [B3A design and readiness assessment](STATE-RESTORE-1-B3A-IMPLEMENTATION-DESIGN-AND-READINESS.md) covers desktop editing, validation, persistence, separate recalculation and analyzer coexistence.
- The [recommended implementation roadmap and owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) specifies dependencies, approval groups, verification and native acceptance. It is an audit recommendation. The [project roadmap](Roadmap.md) and [approved restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) remain governing documents.

Verified source findings describe the implementation at the recorded commit. Counts and financial observations come from existing certified evidence unless marked as arithmetic or proposed. Matching federal fixtures identify reusable capability. They cannot prove state eligibility, pricing or historical representation. The audit does not establish current legal qualification or certify a new combination.

## 1. Entry gate

| Git observation | Verified value |
|---|---|
| Branch | `main` |
| HEAD, local main, tracking origin/main and live remote main | `b94b9350d361b4351e09c79014308fbd61b6ce45` |
| Annotated certification tag | `aledrix-tax-config-b2-est-restore-10-certified` |
| Local and remote tag object | `cdff29f9e80a3cfa002180be6c4ad763e5841994` |
| Peeled local and remote tag | Same commit as HEAD |
| Ahead / behind | 0 / 0 |
| Tracked and staged changes at audit entry | None |
| Existing untracked files | 22, left untouched |

The [EST-RESTORE-10 certification](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md) records owner acceptance and closure of deterministic T03/T04 restoration. During the audit, all three retained comparison files matched their certified SHA-256 digests.

| Retained evidence | SHA-256 |
|---|---|
| `target/tax-compatibility.jsonl` | `607c44943d848ef652a3e246501c56fdc42fb88e3c9a2419ef64428b13d2ef34` |
| `target/tax-policy.jsonl` | `c810d6958e9533ce0a83f2df77b22ef0629ff7192d7bb5791ea3b2378ac76813` |
| `target/tax-capability.jsonl` | `82ec338c99184d6c1f871f151cef15f154711685c770913c57c3eb088ddaeb37` |

The [permanent register](../ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) and [comparison harness](../src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java) distinguish 3,051 primaries, 12 supplements and 32 aliases. The certified totals are 3,063 distinct inputs and **3,095 attempts, 1,804 calculations, 1,291 expected refusals, zero execution errors and zero unexplained differences**. All remain preserved.

| Independent primary route | Calculated | Refused |
|---|---:|---:|
| T01 Off / Off | 93/103 | 10 |
| T02 Off / On | 79/103 | 24 |
| T03 Estimator / Off | 94/107 | 13 |
| T04 Estimator / On | 79/103 | 24 |
| T05 Detailed / Off | 58/123 | 65 |
| T06 Detailed / On | 27/123 | 96 |

The accepted bounded invocation exited 1. Of 7,971 cases, 7,927 passed, 35 were skipped, five failed and four errored. Targeted closure supplied passes for all nine outstanding cases, covering all 7,936 non-skipped cases across executions. The three JavaFX layout sizes passed separately and remain timing-sensitive. The 35 inherited skips across 23 classes and both separately excluded `StateTaxPerformanceAuditTest` exceptions remain disclosed. The open methods are `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. The owner accepted this qualification. No clean full-suite rerun is implied.

## 2. Source-level execution trace

Java references below are relative to [the main package](../src/main/java/com/daviddunn/retirementplanner/). Line numbers refer to the entry commit.

| Boundary | Verified implementation | Reuse or extension |
|---|---|---|
| Intent | `domain/tax/IndependentPlanTaxPolicy`, `TaxCalculationOptions`, `StateIncomeTaxMode` and `app/projection/TaxPolicyResolution.fresh` | Reuse all six version-1 choices. Explicit intent overrides the global legacy preference. Raw mode still has downstream effects. |
| Dispatch and preflight | `app/projection/FinancialCapabilityResolution` around 161–238 separates OFF, ESTIMATOR, INDIVIDUAL, SHARED_ZERO and ARKANSAS. Every explicit policy selects Entry.INDEPENDENT. | Keep the distinction between a route and proven eligibility. Detailed preflight calls Michigan-only admission before ordinary state and conditional checks. It has no complete detailed retirement assessment. |
| Controlled start | `ui/controller/ApplicationController.beginIndependentTaxProjection` around 1401–1440 checks readiness, busy, Swap and restoration, resolves policy, checks support, freezes inputs or reuses matching accepted inputs, captures session, epoch, revision and document, then launches background work. | Reuse the controlled lifecycle. Generalize method-specific checks, launch and messages. Failure before freezing is currently sufficient to block every non-Michigan detailed attempt. |
| Frozen authority | `app/projection/CompleteProjectionSnapshot.FrozenIndependentTaxInputs` around 78–173 validates the plan, government digest, estimator review where applicable and NIIT rules. Explicit scope and Single Life binding are currently federal-specific. | Retain correct rule identity and historical dispatch. Establish scope and state evidence before admitting a new family. |
| Worker selection | `domain/projection/IndependentTaxProjection.executeFrozen` around 98–117 binds explicit pricing and calls `requireCapability`. Federal-only branches use dedicated workers. Detailed reaches `projectLiveNormalWithoutSpousalTreatment`. | Integrate certified retirement selection with detailed settlement. The separate options-only `execute` helper has narrower restrictions and does not establish desktop capability. |
| Retirement | `ProjectionEngine` around 422–455, 611–670 and 981–1113, `FederalRetirementDecision`, `FederalRetirementIntegration`, `FederalRetirementCapability`, `SpousalInheritanceAdmission` | Reuse composition, eligibility, successor access, election, schedule, source and frozen-rule decisions. Detailed currently falls through legacy Florida Basic checks and safe fallback. The independent estimator demonstrates retirement binding before annual settlement. |
| Annual orchestration | `domain/projection/ProjectionEngine` around 1682–1915 and 1975–2618 projects rules, balances, growth, household income and expenses, RMDs, additional withdrawals, conversions, taxes, premiums and ending assets. | Preserve projected account isolation, partial first year, authoritative household results, death timing and actual transfers. Continue using the same engine. |
| Federal pricing | `TaxIncomeCalculator`, `TaxIncomeAttribution`, `FederalTaxCalculator`, `ProjectionEngine.RunPricing` around 677–702 | Reuse explicit Off, strict and bounded pricing and selected annual pension receipts. Explicit pricing suppresses legacy mode receipts. Do not infer explicit intent from the absence of a receipt. |
| Settlement | [AnnualStateTaxPolicy](../src/main/java/com/daviddunn/retirementplanner/domain/projection/AnnualStateTaxPolicy.java) provides Disabled, Detailed and Estimated implementations. Disabled and Detailed delegate to ordinary settlement. Estimated uses `BasicEstimatedTaxFundingCover`. | Reuse Detailed. Carry filing, projected rules, date, spending and opening distributions, conversion sources, authoritative Social Security and pension, household cash, recipient context and withdrawal attribution together. Keep estimator arithmetic separate. |
| Ordinary state and funding | [TaxFundingCalculator](../src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java) around 598–737 attaches trial receipts, computes federal tax, passes the same income and federal result to `ProductionStateTaxService`, requires a calculated state result and iterates the combined cash requirement. | Retain actual payer ordering, final repricing, convergence checks, final receipts and insufficiency. Federal tax already includes applicable NIIT. A state refusal cannot become a zero. |
| Bracket-fill | [RothConversionBracketFillCalculator](../src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionBracketFillCalculator.java) around 470–540 and `ProjectionEngine` around 2303–2332 | Keep iterative funded taxable-income pricing, actual same-owner capacity and state-specific recipient attribution. Distinguish a cap on trial attribution from use of the post-transfer portfolio for funding. |
| Medicare | `ProjectionEngine` around 1689–1694 and 2407–2449, `MedicareSettlement`, `MedicarePremiumCalculator` | Use the funded federal result and eligible living participants. Retry the same year from the original balances when the premium changes. Keep cycle and applicable tier limits. The early filing guard explicitly names Disabled and Estimated, so verify equivalent detailed rejection before publication. |
| Arkansas | `ProjectionEngine.forArkansasProduction`, `projectArkansasWithOutcome`, `ArkansasProjectionValidation` and the Arkansas funding and conversion workers | Retain the isolated controlled path and proof limits. Independent pricing must be consistent across all proof stages. |
| Publication | `ApplicationController.finishControlledArkansasProjection` around 1512–1558, `RestoredProjection.prepare`, `CompleteProjectionSnapshot.captureIndependentTaxPolicy` | Reuse controlled completion for explicit work. Check cancellation, owner, revision, epoch, frozen document, selected policy and current applicability. Keep previous evidence on refusal or supersession. |
| Replay | `CompleteProjectionSnapshot` around 389–495, `app/socialsecurity/results/RetainedProjectionSnapshot`, `persistence/AnalysisSnapshotCodec` around 247–269 | Bind the selected jurisdiction, executed family, NIIT scope, annual evidence and disclosures. Re-execute frozen inputs and compare economic and reporting evidence. |

### Remaining artificial coupling

- `IndependentPlanTaxPolicy.requireSupported` rejects every detailed residence except Michigan. `detailedMichiganRequested` identifies detailed Off by method and NIIT alone and relies on that upstream check. Removing one check would misidentify other states.
- `IndependentTaxProjection.requireCapability` permits a narrow Single, primary-only original Traditional IRA case without raw Advanced. It requires no opening RMD data, conditional income, other income or conversion. Outside that exception it requires raw Advanced. It then rejects positive taxable holdings except a narrow Michigan Off, taxable-first, primary-only IRA/Roth IRA/Brokerage subset with Social Security only and no conversion or a one-time fixed unscheduled conversion. The diagnostic mentions Brokerage even when the triggering balance is another taxable product.
- `IndependentTaxProjection.forwardScope` currently selects only OFF / ON. The estimator reuses `niitScope` separately. Detailed needs the same underlying financial classification without changing earlier frozen choices.
- `ProjectionEngine.validateProjectionInputs` around 77–106 connects SEP, SIMPLE and expanded employer products with Basic and state-disabled execution. Preserve the separate expanded designated Roth date and unresolved opening-RMD safeguards.
- `FederalRetirementIntegration.requireFloridaBasic`, `ProjectionEngine.isFloridaBasic` and historical scheduling and succession entry points couple financial eligibility to Florida and raw mode. `RothConversionConfiguration.independentOrFederalScheduling` and `FederalRetirementCapability` also reject detailed scheduling and setup. Detailed authoring, admission and actual execution must agree.
- `stateLocalTaxesDisabled()` affects Roth opening transfers, succession evidence, attributable RMD cutoffs and trial funding. Each use needs its own treatment. A global replacement could alter eligibility or historical meaning.
- `TaxFundingCalculator.forBoundedFederalNiit` forces state settlement off. `withAnnualPensions` requires disabled state pricing. `PensionNiitPolicy.applies` names T02/T04, and `NonqualifiedAnnuityAdmission` passes no independent pension policy for state-enabled calls. Source admission, scope selection, pricing and reconciliation all need coordinated extension.
- `CompleteProjectionSnapshot` validates Michigan-specific rules, evidence and provenance, and labels detailed results Michigan. `ResultsSummaryView` around 2675–2707 can label a bounded non-estimator as state Off. The PDF and succession disclosure branches also distinguish federal and estimator cases. Audit these before publishing new state evidence.

### Safeguards to retain

Keep supported cohorts, opening obligations, actual owners and payees, a valid inheritance election, supported dates and schedules, transferable capacity, same-owner destinations, qualified state sources, unambiguous tax character, basis evidence, annual reconciliation, sufficient funds, convergence and proof limits. Preserve unsupported inherited IRA, annuity, pension and conditional cases. Missing or contradictory evidence still prevents acceptance. Replacing route coupling never establishes a missing financial fact.

## 3. State execution groups

[StateTaxJurisdiction.productionChoices](../src/main/java/com/daviddunn/retirementplanner/domain/model/StateTaxJurisdiction.java) identifies 21 production jurisdictions. [ProductionStateTaxService](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ProductionStateTaxService.java) registers 12 individual calculators and one eight-state adapter. Its constructor rejects Arkansas. It validates the existing simplified calculation method and requires returned jurisdiction and method to match the request. The lower-level method does not select the three-way user policy. The matrix contains individual counts and constraints.

### Florida and seven other affirmative zeros

Florida, Alaska, Nevada, New Hampshire, South Dakota, Tennessee, Texas and Wyoming share `NoGeneralIndividualIncomeTaxCalculator`. Florida retains its historical compatibility and specific disclosure. The other seven require 2026 or later and retain the rule version and modeled year. `FloridaProductionTaxCalculator` delegates to the shared strategy and is absent from the active registry. Preserve a calculated zero with residence and method, separate from Off, where state tax and deductions are bypassed. Keep legacy Florida succession behavior intact while reusing federal decisions for separately approved independent combinations. See [6D1](../PHASE-6D1-MULTISTATE-PRODUCTION-MI-FL.md) and [6D4](../PHASE-6D4-ADDITIONAL-NO-INCOME-TAX-STATES.md).

### Michigan

`MichiganProductionTaxAdapter` supplies distribution date, birth dates, household and active owners, and pension selection to `MichiganTaxCalculator`. The calculator starts from ordinary modeled income before taxable Social Security. It reconciles selected pensions, evaluates attributed retirement receipts, rejects excess attribution and treats missing attribution conservatively. `MichiganRetirementEligibility` distinguishes qualifying, nonqualifying and unknown. Zero taxable receipts confer no subtraction. The original Traditional IRA test uses the active owner and age 59½ at modeled receipt, using January 1 for opening RMDs. RMD status alone does not establish eligibility. Unverified pension, employer contribution, rollover origin, successor and other account facts remain unknown. Only qualifying amounts enter the shared limit. Return-level personal exemptions are separate.

The current model records `AGE_67_AND_OTHER_SPECIAL_DEDUCTION_ELECTIONS_NOT_MODELED`. [6C3](../PHASE-6C3-MICHIGAN-PRODUCTION-TAX-CORRECTION.md), [R3-E1](../PHASE-6E-P3D3C4D-R3-E1-MICHIGAN-ROTH-SCHEDULING-CERTIFICATION.md) and [R3-E1A](../PHASE-6E-P3D3C4D-R3-E1A-MICHIGAN-SHARED-FACTS-DEDUCTION-ELECTIONS.md) distinguish existing estimates from the unresolved age-67 choice, standard-deduction interaction, government employment exceptions, taxable Social Security base and calculation-version consequences. The living-owner RMD and conversion issue remains material. Preserve existing estimates and disclosures. The blocked election investigation does not authorize a formula change. Require separate proof for new Michigan schedules, succession, deduction qualification and applicable history.

### Six ordinary individual adapters

- [Illinois](../PHASE-6D2-ILLINOIS-PRODUCTION-INTEGRATION.md) retains its assessed retirement and taxable Social Security subtractions and conservative tax on unassessed receipts and pensions.
- [Pennsylvania](../PHASE-6D3B-PENNSYLVANIA-PRODUCTION-INTEGRATION.md) requires age, basis, completed IRA conversion and legal-plan facts. Participant information alone may not establish pension, survivor or employer qualification.
- [Iowa](../PHASE-6D5B-IOWA-PRODUCTION-INTEGRATION.md) reconciles a signed federal base, Social Security adjustment, actual recipient eligibility, retirement amounts and relief. Pension qualification, inherited facts and unidentified investment proceeds can prevent calculation.
- [Arizona](../PHASE-6E-B3-ARIZONA-BROKERAGE-ADMISSION.md) and [North Carolina](../PHASE-6E-D-NORTH-CAROLINA-IMPLEMENTATION.md) preserve existing federal income adjustments, private pension scope, taxable retirement and basis requirements and special-exclusion limits.
- [Virginia](../PHASE-6E-J-GEORGIA-VIRGINIA-IMPLEMENTATION.md) retains its age deduction, income phaseout and completed transfer checks.

Use one ordinary integration. State-specific refusal, conservative treatment and warning semantics stay with each adapter.

### Five named bracket-fill dependencies

[Kentucky](../PHASE-6E-F-KENTUCKY-COLORADO-IMPLEMENTATION.md), [Georgia](../PHASE-6E-J-GEORGIA-VIRGINIA-IMPLEMENTATION.md), [Oklahoma and Mississippi](../PHASE-6E-L-OKLAHOMA-MISSISSIPPI-IMPLEMENTATION.md) and [Alabama](../PHASE-6E-N1-ALABAMA-IMPLEMENTATION.md) appear by name in `RothConversionBracketFillCalculator`. KY, GA, OK and AL need executable recipient attribution. MS needs specific source qualification. Existing comments record unowned residuals reproduced for OK and MS. Preserve the attributable conversion capacity, recipient limits, ownership, separate qualification rules and existing iteration. Where successor pricing requires it, price actual transfers on the resulting portfolio. Prove unchanged ordinary results before broadening that condition. A one-pass bracket-room calculation would omit tax-funding feedback.

### Alabama feedback

`AlabamaFederalLiabilityDeduction` reconciles federal cash liability and computes the distinct eligible deduction using existing age and enhanced-senior treatment and evidenced NIIT once. Each withdrawal or conversion trial changes federal pricing, potentially the Alabama deduction, state liability, combined funding and the next trial. The ordinary funding calculator already invokes the state during iteration and final repricing. Preserve both amounts in annual evidence, applicable recipient pools and material DB/DC and birthday ambiguity refusals. The federal pension exclusion supplies no Alabama qualification. See also [6E-N3](../PHASE-6E-N3-ALABAMA-PENSION-UI-CORRECTIONS.md).

### Controlled Arkansas

`ProjectionEngine.forArkansasProduction` and `projectArkansasWithOutcome` enforce a gated, isolated calculation. `ArkansasProjectionValidation` binds active owners, death dates, selected pensions, dated sources, life-principal evidence, annual tax facts and policy. `ArkansasAnnualFunding` prices candidates and reconciles actual debits to the resulting portfolio. `ArkansasMinimumFundingSolver` proves minimum funding on the cent grid and evaluates fractional terminal capacity. `ArkansasRothFunding` and `ArkansasTargetBounds` handle fixed and targeted execution, source prefixes, capacity and proof constraints. A proof failure differs from proved insufficiency, which requires terminal deficit reconciliation.

`ArkansasProductionTaxCalculator` retains actual filing and recipient evidence, statutory worksheets, applicable low-income proof and special policy limitations. `ArkansasIncomeReconciliation` checks annual identity and uniqueness, actual retirement and pension qualification, additional-tax facts, completed same-owner Traditional or Rollover IRA to Roth IRA transfers, category totals, federal AGI, taxable Social Security and NIIT. Do not admit employer conversions by analogy.

**Independent pricing hazard.** Around line 146, `ArkansasIncomeReconciliation` constructs an unbound `FederalTaxCalculator`. Its default path can infer NIIT from legacy mode or annuity receipts. Explicit independent execution omits mode receipts. The resulting calculation cannot be assumed to reproduce independent strict, bounded or pension pricing. Carry the same explicit frozen pricing authority into reconciliation, trial and target pricing and final settlement, retaining the independent consistency check.

Preserve cancellation inside proof work, budgets, trial attribution, controlled diagnostics, exact shortage and target handling, annual reconciliation and repeat pricing on Medicare retries. Keep strict low-income and expressly selected regular-tax-only treatment distinct. Current `ConditionalBenefitAdmission` still uses raw mode for Arkansas regular-only and personal life principal. Separate that coupling from the genuine deterministic, recipient, death, lump-sum and retained-cash requirements. No ordinary registry integration, automatic policy fallback or analyzer expansion. See [Arkansas target certification](../PHASE-6E-P3A-ARKANSAS-ROTH-OPTIMALITY-CERTIFICATION.md), [integration admission](../PHASE-6E-P3B-ARKANSAS-INTEGRATION-ADMISSION-REPORT.md) and [funding budget audit](../PHASE-6E-P3D2D-ARKANSAS-FUNDING-BUDGET-AUDIT.md).

## 4. Capability and admission reconciliation

### Permanent primary inventory

All 58 calculated T05 primaries and all 27 calculated T06 primaries use V4, annual schema 1 and Michigan. T05 omits NIIT and T06 records strict zero. No primary proves positive or bounded independent detailed NIIT. The following partition counts each remaining primary once.

| Refusal group | T05 | T06 | Assessment |
|---|---:|---:|---|
| A · Non-Michigan ordinary singles | 19 | 19 | Artificial jurisdiction and evidence coupling |
| B · Florida positive-income fixtures | 3 | 3 | Missing detailed integration including bounded T06 |
| F · Arkansas ordinary single | 1 | 1 | Controlled admission and actual eligibility unverified |
| Michigan commercial annuity controls | 2 | 2 | State treatment unavailable |
| Corresponding federal refusals | 10 | 24 | Existing federal eligibility or modeling boundary |
| C plus D or E · Michigan candidates | 30 | 47 | Mixed integration, state qualification, authoring and evidence |
| **Total** | **65** | **96** | **161 permanent refusals** |

### Historical preservation population

The [B2-G crosswalk](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) and [dispatch investigation](../TAX-CONFIG-B2-G-LEGACY-CAPABILITY-PRESERVATION-AND-DISPATCH-BRIDGE.md) preserve a different population. All 403 successful detailed legacy reference identities and fingerprints matched the retained current evidence in this audit. There are 402 distinct independent input fingerprints. `U02-FL-annuity` and `L04-FL-annuity` converge on `I06-FL-annuity`. Preserve both references.

| Legacy group | T05 | T06 | Total |
|---|---:|---:|---:|
| Michigan | 7 | 104 | 111 |
| Other individual calculators | 51 | 106 | 157 |
| Shared affirmative zero | 48 | 82 | 130 |
| Controlled Arkansas | 3 | 2 | 5 |
| **Total** | **109** | **294** | **403** |

All legacy authorities in this subset are V2. T05 has 106 annual schema 1 and three schema 3 rows. T06 has 288 schema 1, four schema 2 employer availability cases and two schema 3 rows. T05 omits NIIT. T06 includes 278 strict zero and 16 strict positive references. These do not prove independent bounded support.

| B2-G comparison view | T05 | T06 | Total |
|---|---:|---:|---:|
| Earlier independent successes | 7 | 104 | 111 |
| Earlier independent refusals | 102 | 190 | 292 |
| **Earlier comparison total** | **109** | **294** | **403** |
| Registered independent successes | 7 | 24 | 31 |
| Registered independent refusals | 0 | 19 | 19 |
| Independent counterparts absent from permanent primary inventory | 102 | 251 | 353 |
| **Register representation total** | **109** | **294** | **403** |

These are two views of the same 403 rows. Of the 111 earlier independent successes, six T05 and 99 T06 required raw Advanced in B2-G. Current source still contains the general prerequisite. The 353 missing counterparts include earlier successful probes and refusals. Missing register representation does not establish a new scenario or an execution failure. Never add 403 to 246 independent primaries as a unique count. A jurisdiction with zero successes in this inventory has no such historical observation. Its wider financial support remains a separate question.

### Inventory guide and approval boundaries

The companion CSV contains 161 permanent expected refusals and five historical Arkansas counterparts outside those primaries. Each row records its population, diagnostic or historical boundary, federal comparison where available, required evidence, proposed phase and authorization status. A recorded first refusal can mask another restriction. Federal coverage is a comparator or a clearly marked candidate, never observed T06 success for a refused row. Blank fields indicate no recorded comparison in that column. Original B2-G proposal hashes are copied only for Group A.

| Group | Exact scope and disposition |
|---|---|
| A | The [original transition file](../TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv) contains 19 T05 and 19 T06 ordinary singles in FL, IL, PA, AK, NV, NH, SD, TN, TX, WY, IA, AZ, NC, KY, GA, VA, OK, MS and AL. Every independent fingerprint still matches an expected refusal. Each uses one primary Traditional IRA, no opening RMD data, no conversion and no supplemental income. T05 uses prior inverse references U02-state-single outside the 403. T06 uses L04-state-single within the 403. Explicit proposals used Advanced raw mode and preference Off. Verify absent, Basic and Advanced plus both preferences independently. The earlier conditional V11 proposal has not been demonstrated necessary. |
| B | Both routes in Florida for positive, positiveBelow and positivePension. Corresponding T06 controls require bounded pricing, two positive and one zero. Verify affirmative zero, annuity basis, Brokerage, conversions, pensions and funding. These six require separate approval beyond A. |
| C | 25 common Michigan suffixes per route. C1 covers four mixed retirement cases, C2 SEP, C3 younger survivor, C4 four survivor RMD cases, C5 three pension cases, C6 life principal and Brokerage, C7 two schedules, C8 four scheduled RMD conversions and C9 four mixed schedules. Each has a successful federal counterpart. State retirement, election, scheduling and retained evidence remain gates. |
| D | Five additional T05 Michigan conditional cases involving death, date, lump sum and scheduled mixed succession. T01 supports their federal shapes. Taxable conditional classification remains unavailable on T06. |
| E | 22 additional T06 Michigan candidates. E1 has 13 ordinary strict candidates plus the distinct preference control I06ON-MI-singlePension. The indMI Checking and unknown-origin pension fixture lacks a directly matching permanent T02 primary. E2 has eight bounded Brokerage, cash or retained-growth candidates. Check the original payer, balances and disclosure flags. |
| F | Three T05 and two T06 historical Arkansas counterparts. Preserve their original controls and policies. The two permanent AR-single attempts are diagnostic reassessments only. L04-AR-single encounters unresolved low-income qualification. Neither permanent Arkansas row has presumptive success approval. |
| Hold-Federal | Preserve 10 T05 and 24 T06 corresponding federal limitations. The common ten cover one unsupported cohort, one missing election and eight missing V1 schedules. Two of the eight also lack taxable conditional classification on T06. T06 additionally has 13 other unclassified taxable conditional cases and one retained-growth-only bounded selection refusal. |
| Hold-MI | Both routes retain positiveClean and positiveCleanBelow Michigan commercial annuity refusals. Federal qualification cannot supply missing state treatment. |

**Arithmetic only.** Group A alone would move T05 to 77/123 and T06 to 46/123 with everything else unchanged. If all shared candidates A–E were eventually proven, the upper arithmetic counts would be 110/123 and 96/123. These are neither targets nor forecasts. State safeguards, evidence or owner decisions may leave individual cases refused. No inventory row changes admission.

## 5. Household, products, income and funding

Use the [federal capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv), [G2D-R3](TAX-CONFIG-B2-G2D-R3-ORDINARY-FEDERAL-ROTH-SCHEDULING.md), [estimator succession](TAX-CONFIG-B2-EST-RESTORE-7-SPOUSAL-RETIREMENT-SUCCESSION.md), [strict NIIT](TAX-CONFIG-B2-EST-RESTORE-8-STRICT-NIIT.md), [bounded NIIT](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md) and EST-RESTORE-10 as reusable federal and estimator evidence. None establishes the complete product by state cross-product.

| Executable family | Products | Reuse and remaining detailed evidence |
|---|---|---|
| Original IRA, four | Traditional IRA, Rollover IRA, SEP IRA, SIMPLE IRA | Reuse individual ownership, pooling, prior-year and opening minima, both succession elections and eligible conversions. Distinguish original rollover from employer successor. Prove state classification and retained expanded-product evidence. |
| Pretax employer, three | Traditional 401(k), Traditional 403(b), Traditional governmental 457(b) | Reuse separate plan minima, death-year obligations, approved rollovers and applicable conversion rules. Require plan-specific state qualification and actual successor receipts. |
| Roth, four | Roth IRA, Roth 401(k), Roth 403(b), Roth governmental 457(b) | Preserve qualified-withdrawal assumptions, designated transfers and ownership succession. Verify state recognition, transfer evidence, applicable opening restrictions and expanded-product support. |
| Brokerage, one | Brokerage | Retain actual spending and funding debits, unknown gains, state-specific basis requirements and bounded exclusions. Proceeds do not establish taxable gains. |
| Cash and other taxable, six | Checking, Savings, Certificate of Deposit, Money Market, Treasury Bills, Taxable Other | Preserve principal, economic growth and both funding orders. Require state attribution and correct bounded cash-growth exclusions. |

All 18 have reusable federal behavior. Individual adapters can require narrower source facts. Inert inherited Traditional and Roth IRA placeholders confer no standalone inherited-account authority. New inherited IRA modeling, investment taxation, basis recognition and pension qualification remain outside this restoration. Prior support outside documented evidence is unknown.

- **Households.** Verify Single and married both living, primary death and spouse death, the two Traditional elections and Roth succession. Preserve January 1 death effects on ownership, payee and Medicare. Preserve configured filing through the death year and Single thereafter. Reverse payment and ownership direction in the opposite-death checks. Joint ownership applies to supported taxable holdings. Preserve actual survivorship and state-specific allocation.
- **RMDs and conversion.** Use prior December projected balances and prepaid opening evidence. Distinguish annual statutory RMD, amounts already distributed and amounts paid during projection. RMD cash funds need before additional withdrawals. Retain death-year obligations, IRA pooling and separate employer minimums. Preserve actual owner-specific execution, original priority, same-owner Roth destination, capacity, consent and shortfall. Check fixed, 12%, 22%, 24% and custom targets plus continue, skip and stop schedules. Preserve eligible opted-in Owner IRA conversion timing from the following year at 59½ on January 1. Beneficiary and employer-successor assets remain excluded from conversion.
- **Social Security and pensions.** The authoritative annual household Social Security result feeds cash, bracket-fill and final tax once. Each state preserves its existing treatment of the federally taxable portion. Keep pension payment dates, original plan, owner and survivor recipient distinct. Selected annual receipts must match every applicable tax trial.
- **Conditional income.** Retain existing age, date and death triggers, recurring payments, lump sums and separate qualified life principal. Ordinary deterministic conditional admission covers 18 jurisdictions. PA and IA lack that classification. AR has its separate deterministic qualified personal life death principal subset. Unclassified taxable conditional receipts still fail NIIT. Do not infer general support from a lower-level calculator branch.
- **Annuities.** The shared eight, IL, AZ, NC, KY, GA, VA, OK and AL have ordinary state admission subject to source, date and basis checks. MI, PA, IA, MS and AR do not. Preserve investment recovery, remaining basis at opening, separate premium expense, existing Off qualification boundaries and verified V1 for NIIT. The broader federal Off V1/V2 evidence does not prove detailed V2 support. Do not extend exposed succession with annuities.
- **Funding and Medicare.** Income and projection RMD cash, then retained assets, then configured taxable-first or tax-deferred-first actual payers cover expenses and taxes. Preserve retained growth, post-tax surplus once, actual tax debits and shortfall. Charge the funded annual Medicare premium once. Reprice from the funded federal result, preserve premium evidence even on a stable pass and reject cycles. See [Medicare settlement and filing validation](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md).
- **Owner access.** Preserve authorized owner access for ordinary spending, healthcare, Medicare and tax funding without new age or employer-access gates. Actual distribution restrictions and early penalties are unmodeled. Ordinary access establishes neither legal availability nor penalty-free treatment, rollover eligibility or conversion qualification.

### T06 strict, bounded and pension policy

Reuse `IndependentTaxProjection.niitScope` classification before execution. Preserve ordinary strict, strict specialist and bounded paths, positive and zero receipts, original Brokerage identity and unknown-gain evidence, economic cash and retained growth and separate exclusion flags. Retained growth alone cannot select bounded pricing. No fallback after a strict failure. Keep one NIIT receipt per modeled year, including zero. Off must carry neither NIIT rules nor an NIIT receipt.

The [approved temporary pension assumption](PENSION-NIIT-RESTORE.md) currently applies to T02/T04. The owner approved its future extension to eligible T06 cases during 2B, subject to separate admission decisions. Ordinary employer and unknown-origin pensions, including survivor payments, enter MAGI and stay excluded from modeled investment income under an expressly unverified qualification assumption. Private individual contracts and special arrangements stay unsupported under this assumption. Reconcile original source, active payee, modeled gross and taxable amount, selected payment calendar, year and uniqueness on every trial. A state may still require legal classification.

The 26 T06 pension-bearing refusals overlap the inventory. Twenty correspond to certified pension transitions, 16 strict and four bounded. One additional indMI case requires targeted proof. Five retain other restrictions. Do not count them again. The certified Florida positive pension control has $36,000 pension, $336,000 MAGI, $5,760 modeled NII and $218.88 NIIT. Reuse those figures only when equivalent inputs support them. No detailed T06 result was measured.

## 6. Historical representation and reporting

| Contract | Verified use and limit |
|---|---|
| V2 | Legacy detailed reference authority. Preserve historical replay and original markers. |
| V4 | Ordinary independent, estimator and current Michigan execution. First candidate for ordinary detailed capture, subject to truthful jurisdiction, scope, rule and receipt evidence. |
| V10 | Independent specialist and bounded federal authority with frozen scope and Single Life rules. Current dispatch is federal-specific. Do not silently broaden original replay selection. |
| Annual 1 and 2 | Ordinary detailed state results and availability-qualified cases. Keep actual employer availability evidence where applicable. |
| Annual 3 | Dedicated controlled Arkansas evidence, algorithm, year coverage and rule versions. Ordinary state records explicitly exclude AR. |
| Annual 4–15 | Historical succession families with policy-specific evidence. Evaluate reuse without manufacturing a legacy identity. |
| Annual 16–20 | Federal-only families. Validation rejects ordinary state results and nonzero state tax. |
| Annual 21 | Estimator with reviewed assumptions and annual context. Retain estimator meaning. |

`RetainedProjectionSnapshot` around 144–217, 342–361, 443–482, 1258–1340 and 1400 onward enforces profile, product, transfer, receipt and state invariants. SEP/SIMPLE require federal-only or estimator history. Expanded employer and Roth succession checks depend on specific policy and schema combinations. The ordinary State record can hold non-AR production jurisdictions and Michigan details. That does not by itself supply succession proof. `AnalysisSnapshotCodec` binds NIIT rules and bounded scope from frozen inputs. Detailed scope cannot be inferred from a nonzero amount.

Start by proving existing V4 and ordinary annual capture with the actual selected residence and verified state result. Preserve old Michigan stamps, historical availability and predecessor replay. Demonstrate that specialist, bounded, successor and Arkansas evidence can be encoded and decoded without changing meaning. Compare plan and applicable review, frozen rules, source scope, annual receipts, ownership, debit ledger, summaries, IDs and economic replay. Reject tampering, cross-state or wrong-method evidence, scope drift and fabricated zeros. If the contract cannot truthfully express approved behavior, stop for a separate owner evidence decision. The earlier V11 proposal is conditional. No new authority, schema or migration is authorized.

Keep Current and Baseline independent. Selected history supplies Results Summary, Yearly Details, Account Projection Ledger, View PDF and Save PDF. Review `CompleteProjectionSnapshot.independentTaxDisclosure`, `ResultsSummaryView` and `app/export/ProjectionPdfExporter` for federal/estimator-only formatting, bounded coverage and succession receipts. Preserve existing comparison eligibility, original pins, recovery consent and unsupported analyzer restrictions. Use the two companion design documents for acceptance and dependencies.

## 7. Audit closure

The completed audit verified Git and certification references, retained hashes, current production paths, the 21 jurisdictions, permanent refusal partition, original 38 proposal identities and fingerprints, all 403 historical legacy fingerprints and independent overlap, desktop dispatch and historical restrictions. It reused B2-G, federal, estimator, pension, state and native Windows evidence. No new financial probes, inventory generation, Maven tests, Windows acceptance or consolidated regression were run. No unexecuted combination is certified.

The original audit was read-only. The subsequently requested five documents persist those findings. No production or test code, approved roadmap, financial policy, admission, formula, rule, schema, authority, migration, analyzer execution or Git history changed. The owner subsequently accepted the audit and authorized B3A only, as recorded above.
