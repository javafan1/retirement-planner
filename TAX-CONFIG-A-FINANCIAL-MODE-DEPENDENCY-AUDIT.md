# TAX-CONFIG-A financial mode dependency audit

14 December 2026 · Source audit and measured controls · No implementation authorization

## Decision summary

**Basic and Advanced can leave new financial execution.** The smallest candidate is the existing versioned `IndependentPlanTaxPolicy` with `TaxCalculationOptions`, plus a single resolution step for the particular run. Keep state method, NIIT and residence independent. Preserve historical authorities behind their original readers. Use the existing calculators. See the [migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md) for alternatives, scope, decisions and acceptance gates.

The highest-risk change would be to translate every legacy plan to the equivalent-looking pair and send it to the independent worker. For example, L03-MI-all18Owner runs via bounded V9. I02-MI-all18Owner requests the same state OFF and NIIT ON and refuses. Similarly, a plan that displays Basic can run detailed state taxation. A stored choice, executable capability, desktop entry point and replay contract are four different facts.

The source shows no general financial entitlement to pensions, conditional income or analyzers based on an edition. It does show hard-coded mode preconditions, incomplete source qualification, conservative historical profiles, technical menu gates and genuine eligibility rules. Removing a precondition cannot prove the corresponding cash flows, taxes or replay correct.

## Baseline and authority

| Local observation at entry | Value |
| --- | --- |
| Branch | `main` tracking `origin/main` |
| HEAD, refs/heads/main, refs/remotes/origin/main | `a7a9c8013e68b191ed2650701b9b8148357f4421` |
| Latest applicable annotated tag | `aledrix-restore-r4e-certified`, object `2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47` |
| Peeled tag | `a7a9c8013e68b191ed2650701b9b8148357f4421` |
| R4D comparison | `125032f53fb610534dd4589a20d548fc5a7ed3d4` |
| Index and working tree | Empty index, one unstaged modification (`AGENTS.md`), 22 untracked paths. No tracked Java or test differences. |

[R4E-D](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md) recorded its **starting** R4D parent and proposed R4E tag. The local references now show the resulting checkpoint. The owner reports synchronization. These are local observations, with no new remote verification. The working copy includes the newer owner separation instruction beyond the checkpoint. The 22 untracked paths comprise the 18 PHASE reports, the three `docs/b5b2*.patch` files and the office lock on the compatibility CSV. An entry SHA-256 record was taken for all 23 paths for byte comparison. Inventory entries TC0538–TC0550 cite untracked historical reports outside the checkpoint. Document line numbers refer to the audit working copy, before policy publication.

**Governing order.** [AGENTS.md](AGENTS.md) under Financial Calculation and Licensing Separation, Mandatory financial scope management and Mandatory Reuse-First Financial Architecture Policy governs this recommendation. No applicable override was found. [Modeling policies and limitations](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) records actual financial assumptions and historical limitations. [Roadmap](docs/Roadmap.md) gives the dependency order. Earlier mode-based descriptions, including Phase 23E, describe earlier choices. They cannot authorize edition-dependent calculation or a permanent exclusion today.

The [Phase 23E implementation record](PHASE-23E-CONFIGURABLE-FINANCIAL-CALCULATION-MODES.md) at lines 7–9 explicitly separates the original NIIT choice from licensing and feature gating. Its [architecture report](PHASE-23E-A-CALCULATION-MODE-ARCHITECTURE.md) at lines 23–31 identifies taxable conditional and pension guards as source completeness checks. R4E later widened specific admitted sources. The [separation policy](AGENTS.md#financial-calculation-and-licensing-separation) (`AGENTS.md:531–558` in the audit working copy) reserves those old names for future presentation. The [modeling reference](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) sections 2 and 6–12 and the first roadmap table provide supporting financial and sequencing context.

The [UI-MODE-A report](UI-MODE-A-PLANNING-MODE-AND-STATE-TAXES-WORKSPACE.md) describes the accepted interface. [R4E-B](PHASE-R4E-B-BOUNDED-NIIT-AUTHORITY-AND-TAXABLE-ACCOUNT-RESTORATION.md) and [R4E-C](R4E-C-MIXED-ACCOUNT-COEXISTENCE-AND-SPOUSAL-RMD-RESTORATION.md) define the bounded federal evidence. The STATE-EST B5C1–C3 investigations, [C4A](PHASE-STATE-EST-B5C4A-INDEPENDENT-TAX-POLICY-FOUNDATION.md), [C4B](PHASE-STATE-EST-B5C4B-INDEPENDENT-NIIT-EXECUTION-AND-STATE-DECOUPLING.md), C4C persistence, [F1](PHASE-STATE-EST-B5C4C-F1-FROZEN-NIIT-FEDERAL-ONLY-PRODUCTION-REPLAY.md), [F2](PHASE-STATE-EST-B5C4C-F2-MICHIGAN-INDEPENDENT-PERSISTENCE-AND-REPLAY.md), [F3](PHASE-STATE-EST-B5C4C-F3-INDEPENDENT-TAX-POLICY-COMPATIBILITY-AND-UI-CUTOVER-READINESS.md), [D-A](PHASE-STATE-EST-B5C4D-A-INDEPENDENT-TAX-EXECUTION-BRIDGES.md) and D-B1 explain the incremental bridges. Current source determines where those bridges actually lead.

### How to use the evidence

The [inventory](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv) has 555 rows with 20 fields. A parse-only Java declaration and method index across 850 production and 757 test files supported symbol searches, caller and callee tracing, constructor and copy review, and inspection of saved envelopes, tests and reports. There are 277 production rows across 199 files, 129 test entries, 144 document entries and five data references. Each production row covers a method group or one participant in a named collaboration. A shared role describes the path as a whole. See reviewed ranges for context, reference lines for anchors and `@` for declaration lines. Test and document entries are a cross-reference index. Snippets are selective, with long lines abbreviated. No private plan contents were used. A purely lexical hit can be unrelated, for example wizard requiredness or “advanced” search wording. Conversely, ordinary annual funding code can consume mode-selected pricing without mentioning the selector.

| Code | Interpretation, combinable within one path |
| --- | --- |
| A | Direct legacy mode, selection or presentation contract |
| B | Through state method, jurisdiction or global state switch |
| C | Through NIIT choice, classification or pricing |
| D | Frozen version, serialization or evidence compatibility |
| E | Financial eligibility, fact or invariant to preserve |
| F | Current integration or proof boundary, subject to restoration |
| G | Approved modeling exclusion within the existing scope |
| H | Unresolved intent or owner choice |

Direct legacy reference in the CSV denotes textual contact with a legacy selector, including shared predicates. The codes distinguish financial use from compatibility or UI contact. Complexity and risk are relative judgments. A source path or an admitted probe cannot establish original commercial intent, cover every reflective binding or prove full financial correctness.

## Current decision flow

```text
newUserPlan + settings default  -> optional raw mode on plan
saved plan / newPlan(plan)      -> raw mode may be absent
                                  + optional independent record
                                  + residence and reviewed estimator inputs
                                            |
                    +-----------------------+-------------------------+
                    |                                                 |
          independent present                                    legacy plan
          getCurrentProjection -> cache                     global state flag
          controlled worker available                  OFF              enabled
          no ordinary Results start                     |                  |
                    |                           raw Advanced?       explicit Basic?
                    |                       yes -> V9/V8/V5-7       yes -> estimator
                    |                        or federal fallback    else -> detailed
                    |                       other -> federal        AR -> controlled
                    v                                   |                  |
           V4 frozen dispatcher                         +------------------+
                    |                                              |
                    +--------> selected engine and funding <-------+
                                      |
                   annual facts -> retained evidence -> accepted roles
```

This is routing precedence in outline. Eligibility can stop any branch. Restored history displays its own results. General `ProjectionEngine.project`, console, analyzer and fresh baseline entry points do not reproduce the desktop decision tree.

### Raw, resolved, inferred and completed modes

* `RetirementPlan:15–56` and `CalculationModePersistenceTest:93` distinguish an absent property (nullable internal field, omitted on write) from explicit JSON null or invalid values (rejected). A valid explicit mode can coexist with an independent record. Setters constrain changes once populated. Reject malformed or unsupported policy data. `IndependentTaxPolicyPersistenceTest:41–141` checks Save, Save As, absence, bad policy and independent history.
* `FinancialCalculationPolicy:13–33` prefers explicit mode. Absence plus a nonqualified annuity resolves Advanced, otherwise Basic. Plan NIIT follows this resolution unless an execution-specific policy overrides it. Explicit presence or contractual input capability affects result versioning. Paired comparison can choose the Current side's resolved mode even if only Baseline has explicit mode or an annuity. Neither explicit and neither annuity yields the old null pair.
* `FinancialCalculationPolicy:35–65` rejects duplicate annual policy markers. Source pricing uses the marker, falling back to annuity attribution when absent. Completed mode instead uses the first year's marker or presence of NIIT evidence. Omitted NIIT, a calculated zero and a bounded zero carry different meaning. A completed label loses state method, pricing scope and authority. Reconstructing execution from it is unsafe.
* `ApplicationSettings`, `ApplicationSettingsService`, `ApplicationSettingsDialog` and `ApplicationController:2124–2145` supply defaults (Basic and state enabled). Creation can seed a mode when both policy fields are absent. Activating a supplied plan does not do that. The global preference remains live on ordinary legacy calculation, startup, estimator readiness, Roth setup, warnings, baseline eligibility and analyzer menus. The service tracks preference revision. The accepted independent worker binds no global tax preference. Some surrounding UI checks still read it.
* `PlanningModeView:177–278` resolves a display value. `AssumptionsView` applies draft and preference changes, with separate protection for independent plans. `LegacyTaxPolicyCompatibility.interpret` leaves incomplete or historical inputs unresolved. `ApplicationController:1185–1189` selects fresh estimate only for explicit Basic plus enabled and no independent policy. Thus U02 with no annuity can display Basic, omit NIIT and use ordinary detailed taxation. A missing-mode annuity can activate guarded NIIT without satisfying raw Advanced gates. A missing-mode Arkansas plan also encounters raw comparisons. The current preference gives no proof of an earlier run's selection.

### Independent policy and desktop gap

`TaxCalculationOptions` requires two explicit choices. `IndependentPlanTaxPolicy:6–31` validates version 1 and includes release-specific checks. `StateIncomeTaxMode.FIFTY_STATES` serializes as `50_STATES`. The strict reader, enum name and displayed text are distinct. All six pairs persist. The following table describes the controlled frozen path, including current compatibility gates. The historical version column describes accepted outcomes only.

| Pair | Effective request | Existing bridge and proof |
| --- | --- | --- |
| T01 | OFF / OFF | `IndependentTaxProjection.executeFrozen:26–32` requires explicit Basic, no NIIT rules. Federal-only successor policy selected as needed. V4, annual 16 or 20 observed. |
| T02 | OFF / ON | Explicit Advanced, frozen NIIT and federal-only. V4/16 observed. Strict source and retirement checks. No independent V9 selection. |
| T03 | ESTIMATOR / OFF | Separate `FrozenIndependentTaxInputs.execute` and `ProjectionEngine:432–474`, explicit OFF pricing. Raw Basic unnecessary. Reviewed, narrow single profile. V4/21. |
| T04 | ESTIMATOR / ON | Refused by `requireSupported`. Funding and retained estimator contracts also assume NIIT omitted. No V4 provenance for this pair. |
| T05 | INDIVIDUAL_STATE / OFF | Michigan, explicit Advanced even with NIIT omitted. Frozen detailed normal path without spousal treatment. V4/1 observed. |
| T06 | INDIVIDUAL_STATE / ON | Same jurisdiction and legacy gate, frozen NIIT required. V4/1 observed. |

`IndependentTaxProjection:33–45,65–73` passes a **detailed** flag into `requireCapability`. It tests positive TAXABLE balances for both Michigan pairs, so turning off NIIT cannot admit Brokerage there. The federal strict path separately rejects positive Brokerage under NIIT. `execute:48–63` is a smaller internal non-frozen bridge for T02 and Michigan T05. It does not itself establish accepted history. These entry adapters reuse the annual engine. They duplicate capability selection and can disagree with legacy admission.

Michigan restriction has three layers. The plan policy names it, the bridge chooses a detailed engine for it, and `CompleteProjectionSnapshot:60–121,320–367` verifies reviewed rule identities, Michigan annual jurisdiction, absence of mode markers and zero or one NIIT receipt per year. Ordinary state calculators elsewhere do not supply independent frozen state proof automatically. Replacing the jurisdiction guard alone would leave replay invalid.

`ApplicationController:1255–1292` already prepares cancellable independent work, reuses matching accepted inputs or captures rules, and returns a structured shortfall or snapshot. Finish checks thread, plan identity, session, revision, epoch, input and applicable estimator/preference bindings (1343–1426). `getCurrentProjection:1665–1678` returns cached independent or restored results. `MainWindow:1169–1270,1410–1526` starts controlled Basic estimate or Arkansas work. There is no corresponding normal Results start for independent work. A saved independent policy or an already visible result does not prove fresh dispatch. Wiring only this action would preserve the table's remaining refusals.

## Where the money actually moves

```text
annual rules, opening ownership and previous projected December balances
  -> returns and survivor events, income and conditional receipts
  -> opening RMD credit and projected RMD allocation -> spending debits
  -> conversion schedule, eligible same-owner transfers, bracket-fill trials
  -> federal tax with applicable NIIT -> state method -> tax-funding feedback
  -> executed debits or structured shortfall -> retained cash and closing estate
  -> annual receipts, owner balances and next December snapshot
```

This diagram groups dependencies. Medicare and other expenses participate in cash needs, and trial pricing can repeat. See `ProjectionEngine:1420–1648,1707–2375`. No evidence was found of a complete Basic and a complete Advanced annual simulator. The major split is in admission, selected collaborators, source attribution, settlement proofs and evidence capture.

| Scope and coupling | Source-level consequence |
| --- | --- |
| Household A/B/E/F | `ProjectionEngine:106–126,2752–2767` rejects incompatible spouse, joint or survivor inputs on single plans. Married both alive and either death use household facts. Alive status changes in the death year. Configured filing lasts through that year, then SINGLE for the survivor. The mode can prevent entry. It does not choose the survivor's filing rule. IRMAA lookup still depends on year-specific MAGI and available brackets. |
| Ownership and retirement A/B/D/E/F | `FederalRetirementDecision:21–85` and `SpousalInheritanceAdmission` inspect death within horizon, actual exposed original balances or duties, election and missing evidence. No exposure can permit an ordinary run. `FederalRetirementIntegration:19–170` and `ProjectionEngine:511–540,802–869,952–1407` constrain federal, Florida Basic, original rollover, IRA, pretax employer and Roth families differently. Florida is a profile gate even though other jurisdictions also have no general individual income tax. Preserve effective ownership, valid transfers, destination authorization and beneficiary restrictions. |
| Products A/B/C/D/E/F | `validateProjectionInputs:73–104` gates SEP, SIMPLE and expanded employer profiles on resolved Basic plus state OFF unless the certified frozen exceptions apply. Expanded designated Roth needs 2024+ and no unresolved opening RMD evidence. Frozen Advanced selection in `ApplicationController:1713–1759` starts with bounded V9, then designated Roth V8, then applicable V5–7, then ordinary fallback. Selected annual capture follows execution. The product table in the plan separates all 18 originals and both inherited-opening IRAs. Neither inherited opening is a substitute for an in-run successor. |
| RMDs and rollover A/D/E/F | `SpousalIraRmdPolicy:65–114,270–345,414–474` tests Basic on some applied paths. Both birth cohorts, Required Beginning Date, death year, opening distributions, table applicability and Beneficiary timing matter. Current branches restrict older cohorts (including a 1960-or-later test) and some pre-2025 beneficiary deaths. Reuse `OpeningRmdCalculator`, `OwnerRmdCalculator`, `HouseholdRmdCalculator`, `RmdBalanceSnapshot`, ownership resolution and frozen Single Life factors. Preserve Owner versus Beneficiary commencement, death-year attribution, employer rollover linkage and the distinction between statutory, already paid and projected minimums. |
| Roth A/B/C/E/F | `ProjectionEngine:506–527,584–653,821–835,1928–2069` and `FederalRetirementIntegration:131–169` distinguish legacy enabled requests and versioned schedules. Federal exposed succession can require v1 while a federal no-succession path rejects it. Historical Florida scheduling has separate predicates. Standalone deceased Roth exposure may lack certified treatment even where mixed succession succeeds. Keep `ScheduledRothConversionPolicy`, `RothConversionEligibilityPolicy`, `ProjectedPortfolioRothConverter`, survivor cutoff, original-source restrictions for Beneficiary, primary then spouse, same-owner capacity, actual amount and bracket-fill tax feedback. Ordinary access does not imply conversion or rollover rights. |
| Spending and cash E/G | `ProjectedPortfolio`, `TaxableAccountSuccession`, withdrawal strategies and `ProjectionEngine:1800–1926` use projected amounts, household retained funds, RMDs and remaining need. Preserve authorized primary, spouse and applicable joint treatment, recipient after death, occurrence order and separate spending versus tax debits. Owner-accessible ordinary withdrawals remain a modeling assumption. Age, employer access and early penalties are outside that assumption's proof. |
| Growth and NIIT A/C/D/F/G | `requiresBoundedFederalNiit:742–775` requires raw Advanced without an independent record. It detects positive Brokerage, opening cash with nonzero return and selected composition cases (including SEP/SIMPLE plus pretax employer, certain mixed employer, Brokerage and deceased Roth exposures). Retained growth alone does not select it. `NonqualifiedAnnuityAdmission:78–85` can then reject nonzero return with opening cash or retained assets. V9 permits specified unattributed sources with disclosure. Economic growth, basis, realized gain and recognized annual income are distinct. |
| Settlement B/C/E/F | `TaxFundingCalculator:61–123` carries state bypass, explicit NIIT or frozen pricing and bounded authority through copies. `FederalTaxCalculator` also supports older annual source inference. `ProjectionEngine:384–386,542–554` selects pricing for conversion feedback and NIIT validation. `AnnualStateTaxPolicy:33–105` shares supplied funding for disabled and detailed. Estimates and controlled Arkansas have separate solvers. Keep repeated gross-up, actual withdrawals, tax receipts, insufficient-funds years and no publication of incomplete results. |
| Medicare, estate and reports B/C/D/E | `SocialSecurityProjectionIncomeProvider`, `MedicarePremiumCalculator`, `IrmaaRules:109`, `HouseholdCashSettlement` and `AfterTaxEstateCalculator` consume the year's facts. Keep authoritative Social Security once, covered living people, Medicare once, genuinely unspent surplus deposited once, retained investment return, estate character and separate non-investables. Earlier admissions and changed taxes can alter later years without a mode-specific formula. Ledger, summary, details, CSV and PDF inherit these outputs and disclosures. |

**State calculation is a real financial choice.** OFF bypasses state pricing even for a taxable residence. A detailed no-general-tax result has jurisdiction and evidence. Estimation uses reviewed assumptions and classified buckets. `BasicStateTaxIncome` can represent more than the live route. Controller 1208–1253 and engine 432–474 limit admission to reviewed single primary Traditional IRA, Checking, Savings or Taxable Other profiles with additional income and conversion constraints. `BasicEstimatedTaxFundingCover:129–161` constructs default federal pricing and has assumptions about prior funding, Social Security and NIIT. `BasicEstimatedStateTaxSettlement` independently validates the old estimate and excludes NIIT. T04 needs consistent trial, final and historical treatment.

`ProductionStateTaxService` and `StateTaxJurisdiction` distinguish existing MI, IL, PA, IA, AZ, NC, KY, GA, VA, OK, MS and AL routes, eight no-general-tax jurisdictions and controlled Arkansas. Preserve actual registry coverage and every calculator, including narrower source admission. Presence of a state worksheet in source does not establish a live route. Alabama's federal liability reconciliation explicitly accounts for NIIT (`AlabamaFederalLiabilityDeduction:23–38`). State source switches must continue distinguishing metadata from taxable amounts. Arkansas has controlled diagnostics, solver bounds, Roth trial pricing, life-principal reconciliation and execution limits. `ArkansasTargetBounds` constructs federal pricing and `ArkansasIncomeReconciliation` can infer NIIT from receipts. Audit these against final settlement before accepting independent policies. No new numerical discrepancy is asserted.

## Conditional income and pensions

1. **Authoring and storage.** `IncomeSourcesView` includes `ConditionalBenefitsPane`. Its editor and commit paths (158–193) preserve definition identity and mark the plan changed. `RetirementPlan`, `ConditionalBenefitDefinitionDeserializer` and `ConditionalBenefits` carry and validate the collection. There is no general Advanced-only authoring requirement. `ConditionalBenefitDialog` has Arkansas-specific messaging. `NonqualifiedAnnuityDialog:33–97` treats non-Basic, including absence, as qualification-sensitive. These are real UI dependencies.
2. **Evaluation.** `ConditionalBenefitEvaluator:12–82` checks identity, modeled recipient and triggering person, alive recipient, date, age or death, coverage and eligibility. A lump sum uses its event year within the projection. Recurring income observes opening, inclusive eligible months, end date and escalation. Attribution follows the designated living recipient, including a surviving spouse. Annuity terms use their own opening date, qualification, basis recovery and taxable split. Personal death principal exclusion requires its specific facts. A generic label alone cannot establish exclusion.
3. **Cash and tax.** `ProjectionEngine:1498–1585,1707–1784,2070–2240` includes gross receipts once in household cash flow. `TaxIncomeAttribution` and source receipts preserve taxable and excluded portions for pricing, state reconciliation and reporting. Remaining cash can reduce spending and tax withdrawals or become retained surplus. `ConditionalBenefitPresentation`, `FrozenConditionalBenefitDetails` and receipt readers protect historical details. Never drop a stored definition to pass admission.
4. **Why the same ordinary income changes outcome.** L01-MI-singleCondDate, singleCondAge and singleCondLump pass with NIIT omitted. L03 counterparts encounter `NonqualifiedAnnuityAdmission:49–62`. NIIT guards run even without an annuity or positive liability. Ordinary taxable conditional amounts lack supported NIIT source qualification. The qualified life-principal control with no retirement exposure can pass both. Annuities still have basis and state checks with NIIT OFF. Missing mode carries a separate qualification restriction. The NIIT path requires a validated 2026+ opening.
5. **Why both modes can refuse.** `FederalRetirementIntegration.requireFederalSuccessionSources:131–150` rejects a nonempty conditional collection on the exposed path. Other profiles also require ordinary sources. This guard can block even qualified principal. Compare `couplePrimaryDiesCondLife` with `couplePrimaryDiesNoExposureCondLife`, and both directions of taxable death-triggered income with and without exposure. The first diagnostic may mask a later one. This is a separate integration gap.
6. **State and analysis.** `ConditionalBenefitAdmission:31–119` permits specified ordinary state classifications and no-general-tax cases. Annuity state admission is narrower (`NonqualifiedAnnuityAdmission:64–73`). Arkansas Regular Tax Only and Arkansas conditional life principal explicitly check raw Advanced. The principal exception requires the qualified lump sum to the other member and household retained cash. Both controlled exceptions have analyzer restrictions. Estimator admission is narrower still. Prefix reuse for unproved benefits is unsafe.
7. **Pensions.** `HouseholdPensionIncomeCalculator` and `ProjectionEngine:2445–2539` handle ordinary, single-life and surviving rights through income facts. The NIIT guard looks for any `Pension` across members, even when a different pension classification is supplied. It cannot establish qualified-plan exclusion. Compare singlePension and singlePensionClass, spouse-only and both-pension cases, and both survivor directions. L01 admits examples with succession. L03 refuses pensions independently of conditional income. Single-person spouse rights remain invalid.

The observed split is explained by specific financial proof gaps and route guards. The audit found no evidence establishing a commercial exclusion. Historical intent beyond the recorded technical decisions remains unverified. Comprehensive insurance-product modeling stays outside scope.

## Analyzers, comparison and stale results

```text
MainWindow menu + controller association/admission
   |-- SS benefit-only -> monthly strategy calculations and mortality ranking
   |-- integrated SS -> isolated plan + election / lifetime overrides --+
   |-- MC -> isolated plan(s) + economic path / mortality world --------+-> contextual engine
   |-- plan Break-Even -> comparable annual series or explicit paired rerun
   +-- historical analysis -> versioned payload, fingerprint and original inputs
```

* **Availability.** `MainWindow:456–474` disables fresh SS and Monte Carlo with the global state switch OFF or `blocksFreshBasicAnalysis`. Comparison also requires an available baseline with matching single/couple composition. `ApplicationController:1191–1202` includes current independent, either retained independent/estimated side and fresh Basic estimate outside restored mode. Its name understates its reach. Association (236–353) checks session, accepted inputs and financial applicability. These technical release gates affect even benefit-only entry. They are no evidence of licensing. State enabled alone does not make an analysis eligible.
* **SS.** `SocialSecurityStrategyCalculator` supplies monthly benefit calculations to SS-only and the projection provider. SS-only ranks mortality-weighted Social Security present values without invoking full tax settlement. `SocialSecurityBreakEvenCalculator` is likewise separate from plan Break-Even. Integrated quick comparison, grid, deterministic exhaustive and longevity-weighted work invoke contextual projections on isolated inputs. Preserve persisted baseline, per-candidate retirement and survivor dates, exact second-death horizon, opening estate shortcut and original probability weights. Weighted continuation and strategy-equivalence can avoid work. `ConditionalBenefitAdmission.requireOptimizationSupported:98–103` and `LongevityWeightedIntegratedStrategyComparisonService:88–92` constrain reuse or parallel work under Advanced or contractual capability. Keep full independent scenario fallback where supported. Preserve structured candidate failure, progress, cancellation boundaries and no partial accepted ranking.
* **Monte Carlo.** `MonteCarloRunService` and `MonteCarloAnalyzer` distinguish deterministic control, economic trials and mortality worlds. Opening death can bypass annual simulation. Otherwise `projectWithOutcome` receives timing and economic paths, with completed years and funding failure separate. `MonteCarloStrategyComparisonAnalyzer:81–99,126–146,206–209` captures original documents then can impose Current's common mode on private copies. Keep identical worlds, seed and generation versions, scenario order, role-specific outcomes and cancellation checks. Controlled Arkansas and benefit checks remain necessary. A contextual engine call alone provides no proof of desktop-equivalent frozen V9 routing. `MonteCarloAnalyzer:413–423` uses `requiresResultCapability` and can refuse internal expense overrides or supplied worlds when their provenance is unsupported. Use reproducible generated worlds for those controls.
* **Inputs.** `RetirementPlanScenarioCopyService` supplies JSON isolation. `AnalysisFingerprintService:80–98` rejects unclassified full-plan fields including independent policy and removes estimator assumptions. Benefit-only fingerprints have a different scope. `MonteCarloPlanDocument:27–39` removes estimator settings. `MonteCarloFingerprintService` has its own field classification. `MonteCarloStrategyComparisonRunService:31–34` and `BaselineProjectionService:32–43` reconstruct snapshots without a complete independent plus estimator binding. Result risk is refusal or an incomplete copy if gates are bypassed. No accepted incorrect analyzer output was demonstrated.
* **Comparability.** `ApplicationController:77–164,1008–1019,1830–1874,1932–2042`, `ProjectionComparisonService` and `BreakEvenAnalyzer` rely on retained projections or controlled reruns. First-year disabled-state and inferred mode checks cannot prove identical estimator, detailed or bounded source coverage. Common-mode rerun excludes independent, estimated, federal-only and some spousal cases. The plan Break-Even arithmetic consumes annual outcomes. Do not introduce an alternative projection formula there. Distinguish historical viewing, compatible comparison and an explicit new common-policy scenario.
* **History.** `ConditionalBenefitAnalysisExecution` versions 1–5 describe ordinary benefits, life principal, premiums, guarded annuities and Basic/Advanced execution. `AnalysisSnapshot`, `AnalysisSnapshotCodec`, `MonteCarloSnapshot` (mode versions 12/13), `MonteCarloFingerprintService` (mode fingerprints 13/14), original plan documents and receipt validators form distinct contracts. Version any changed meaning. Never rekey a past result to a current license, draft, resolver or new fingerprint. Re-enable each analysis only after configuration propagation and full-run equivalence tests.

## Historical integrity

The saved plan, accepted projection, annual payload and analyzer record have separate lifetimes. `CompleteProjectionSnapshot:34–58,60–283,286–520` declares and validates these complete envelopes. Version numbers in the next two tables are independent.

| Complete | Authority and evidence that must remain readable |
| --- | --- |
| V1 | Original canonical plan, provenance, annual records and earlier ownership interpretation. Preserve absence and legacy replay dispatch. |
| V2 | Taxable survivorship-aware ordinary and specialized capture, including prior federal-only, spousal and controlled state contracts as applicable. Preserve original jurisdiction and annual source evidence. |
| V3 | Legacy Basic estimate with reviewed assumptions, frozen government rules, estimate authority and annual 21. |
| V4 | Independent canonical plan with frozen government data, NIIT rules exactly when ON, approved Michigan digest or separately accepted estimator when applicable. Five tokens at lines 50–55, including federal execution policy and retirement decision suffixes. OFF/ON, OFF/OFF, estimator/OFF, Michigan/OFF and Michigan/ON have distinct validators. |
| V5 | Legacy Advanced federal IRA succession, annual 16. |
| V6 | Legacy Advanced SEP/SIMPLE, annual 16. |
| V7 | Legacy Advanced pretax employer, annual 17, 18 or 20. |
| V8 | Legacy Advanced designated Roth employer, annual 19 or 20. |
| V9 | Legacy Advanced bounded NIIT including eligible mixed portfolios, annual 16–20 per federal schema check. Scope, recognized sources, exclusions and debit evidence matter even at zero liability. |

V5–9 require genuine legacy Advanced inputs without an independent policy, accepted government digests, frozen NIIT and beneficiary Single Life rules (`FrozenAdvancedIraInputs:123–157`). Replacing a mode field inside this document directly violates the contract. V4 Michigan verifies specific government rule content and jurisdiction. Do not infer that every older state version bundles independent frozen rules for every jurisdiction. Preserve each reader's original rule source, version, provenance and state receipts. New jurisdiction support needs an explicit reproducibility proof.

| Retained annual schemas (`RetainedProjectionSnapshot:40–60`) | Economic evidence |
| --- | --- |
| 1, 2, 3 | Ordinary, availability, Arkansas |
| 4, 5, 6, 7 | Spousal IRA RMD, 401(k) rollover, Beneficiary IRA, Beneficiary 401(k) |
| 8, 9, 10, 11 | Successor ordinary, death-year IRA, post-RBD 401(k), post-RBD 401(k) Owner |
| 12, 13, 14, 15 | Original rollover IRA, combined IRA/401(k), Roth succession, federal Traditional IRA |
| 16, 17, 18, 19, 20, 21 | Federal only, employer, 403(b), Roth employer, expanded employer, estimate |

`AnalysisSnapshotCodec:221–265` and retained readers constrain receipt shape and context. Canonical equality, input SHA-256, version, source markers, original and effective ownership, opening balances, transfers, RMDs, funding receipts, annual state and NIIT reconciliation, aggregates and reconstructed execution all matter. A matching ending balance alone is insufficient.

`JsonRetirementPlanRepository`, `ProjectionSnapshotComponents` and `ProjectionRoleManifest` preserve role links and owner identity. `ApplicationController:543–659,699–777,888–959` handles preparation, Save, Save As and Swap including separate estimator settings. A linked Baseline may restore without recalculation. Legacy fresh baseline creation has additional state-disabled, restored and Arkansas restrictions. `RetirementPlanSnapshot` is not a general immutable full-run copy. Preserve dormant settings and the original two role documents independently. `ProjectionYearDetailsPane`, `AccountProjectionLedgerView`, `ResultsSummaryView` and `ProjectionPdfExporter` must render accepted evidence after reopening or either swap, even if the workspace shows different choices.

## Measured evidence and limits

### Reconciled prior execution

Compared the certified [matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md), [48-column CSV](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) and [admission audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) with existing ignored `target/compat-a/current.jsonl` and `prior.jsonl`. The CSV matched HEAD after text normalization. Matched attempts by ID, checked paired input fingerprints, grouped aliases by fingerprint, reconciled outcomes and compared captured annual vectors excluding the new bounded descriptor. This is analysis of retained execution records. The full grid was not rerun.

| Route | Distinct | Success | Refusal | Error |
| --- | ---: | ---: | ---: | ---: |
| L01 explicit Basic OFF | 564 | 451 | 110 | 3 |
| L02 explicit Basic enabled | 278 | 74 | 202 | 2 |
| L03 explicit Advanced OFF | 564 | 356 | 205 | 3 |
| L04 explicit Advanced enabled | 851 | 292 | 559 | 0 |
| U01 absent OFF | 4 | 4 | 0 | 0 |
| U02 absent enabled | 128 | 107 | 21 | 0 |
| I01 | 103 | 85 | 18 | 0 |
| I02 | 103 | 28 | 75 | 0 |
| I03 | 107 | 17 | 90 | 0 |
| I04 | 103 | 0 | 103 | 0 |
| I05 | 123 | 50 | 73 | 0 |
| I06 | 123 | 25 | 98 | 0 |
| **Total** | **3,051** | **1,489** | **1,554** | **8** |

All 3,083 paired attempts matched fingerprints, including 32 aliases. All 1,354 prior distinct successes retained the observed version, schema, ledger observation and captured numbers. All 1,562 current non-successes reproduced earlier outcome/diagnostic evidence. L03 gained 135 V9 admissions. **Zero confirmed or suspected admission regressions within the paired scope.** Only 13 successes carried fixture consistency evidence, leaving 1,476 execution-only successes. No blanket financial correctness claim follows. Counts include first blockers and structured funding failures. The eight inherited errors concern missing IRMAA brackets for married filing separately (L01/L03), head of household and qualifying surviving spouse (each L01/L02/L03). Keep them visible for separate triage.

### Fresh verification

IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven, offline, project `.codex-m2/repository`, JUnit focused selector below. **446 tests across 30 classes, 446 passed, zero skips, failures or errors.** The inventory marks those classes. This audit did not rerun the bounded release suite, unfiltered suite, native UI or PDF acceptance. R4E-D recorded 6,814 bounded tests, 6,779 passed and 35 approved skips, and owner acceptance 22/22 including both Michigan expected refusals. The two inherited unfiltered `StateTaxPerformanceAuditTest` failures remain distinct.

```powershell
$selector = 'TaxCalculationOptionsTest,IndependentTaxProjectionTest,IndependentTaxPolicyPersistenceTest,CalculationMode*Test,ConditionalBenefitDefinitionTest,ConditionalBenefitEvaluatorTest,ConditionalBenefitFinancialIntegrationTest,ConditionalBenefitMonteCarloExecutionTest,ConditionalBenefitIntegratedExecutionTest,ConditionalBenefitAnalyzerContractTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,BoundedNiitProjectionTest,BoundedNiitHistoryTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,BreakEvenAnalyzerTest,BreakEvenControllerTest,PlanningModeViewTest,RetirementPlanSnapshotTest,ArkansasRegularTaxOnlyTest,SpousalLiveAdmissionSafetyTest'
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selector" test
```

**Numerical anchors from the accepted reports and regression fixtures.** Both death directions and Traditional elections preserve $72,000 RMD and AGI and $4,280 federal tax in the mixed control. Designated transfers total $475,000 and the growth control credits $3,264.26 once. Pre-RBD Owner and Beneficiary start $15,000 in 2037 and 2035 respectively. The cutoff example has $50,000 RMD and zero conversion. The funded survivor example has $40,000 RMD, $20,000 conversion, $12,434.80 Brokerage spending, $2,840 tax debit and $84,725.20 remaining. A separate joint annuity case recognizes $5,760 with $300,000 MAGI, yielding $218.88 NIIT at 3.8% and $49,686.88 federal tax funded from Brokerage. Preserve the California reviewed 4% estimate of $1,800.95 and Arizona detailed $5,020 federal and $1,097.50 state. These named examples measure different things. They do not prove positive NIIT in every survivor pairing.

### File integrity and checks

The only new non-ignored paths are the three TAX-CONFIG-A documents. All 23 pre-existing paths matched their original hashes. The index is empty. `git diff --check` reports a pre-existing blank line at EOF in `AGENTS.md:559`. It was left untouched. Separate whitespace checks of the new deliverables found no errors. The inventory was parsed for field counts, source paths and reference bounds. Temporary diagnostics remain under ignored build output.

### Residual risk and decisions

The largest hazards are changing admission under an equivalent-looking pair, losing an omitted property, reusing a solver with different trial pricing, silently falling back to a generic engine, mislabeling Current or Baseline and invalidating historical digests. Owner decisions remain on legacy preference recovery, migration consent, proof for new historical execution, comparison behavior, restoration boundaries and release order within TAX-CONFIG-B. See the [design and migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md). No governing policy, financial rule or release scope is changed by this audit.
