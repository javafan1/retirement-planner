# B5-C4A independent tax-policy foundation

## Executive summary

C4A adds independent state-income-tax and federal NIIT selections and a pure interpreter for explicit fresh Basic/Advanced configuration. All six pairs are representable as values. Financial admission, projection, UI controls, preferences, plan and history serialization, reporting and analyzers retain their existing authority. The new types have no caller in production execution.

## Verified B5-C2 checkpoint

Local branch `main`, HEAD, tracking `origin/main` and remote main were `0f4c70d0c2898e90431e423ac12f19787a4f6b50`. The local and remote annotated `state-est-b5-c2-certified` tag object was `eb5af18a643fd11bab9e1e85272cc833b5c2c260`, peeled to that commit. Its parent is `3e919a5e21716545f15856965b5151877876a226`, the B5-B2H checkpoint. The C2 commit contained its five approved files. The index was empty and the C3 audit remained outside the checkpoint. Prior C2 bounded evidence recorded 6,613 passed, 35 approved skips and zero failures/errors. The C2 tag records NIIT-coupled native scenarios as deferred.

<details>
<summary>Original worktree status</summary>

```text
 M AGENTS.md
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
?? PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? docs/b5b2g-publication-candidate.patch
```

</details>

## Exact implementation scope

| Path | Change |
|---|---|
| `src/main/java/com/daviddunn/retirementplanner/domain/tax/StateIncomeTaxMode.java` | Immutable state selection with explicit identifiers and display metadata |
| `src/main/java/com/daviddunn/retirementplanner/domain/tax/NiitCalculationMode.java` | Independent federal NIIT selection with explicit identifiers |
| `src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxCalculationOptions.java` | Non-null, immutable pair with record equality |
| `src/main/java/com/daviddunn/retirementplanner/domain/tax/LegacyTaxPolicyCompatibility.java` | Pure mapping of captured legacy fresh configuration and explicit unresolved outcomes |
| `src/test/java/com/daviddunn/retirementplanner/domain/tax/TaxCalculationOptionsTest.java` | Focused wire, value, compatibility and non-mutation tests |
| `PHASE-STATE-EST-B5C4A-INDEPENDENT-TAX-POLICY-FOUNDATION.md` | Implementation and verification record |

## Representation and wire contracts

| State enum | Stable wire value | Display metadata |
|---|---|---|
| OFF | `OFF` | Off |
| ESTIMATOR | `ESTIMATOR` | Estimator |
| FIFTY_STATES | `50_STATES` | Detailed State Calculations |

`NiitCalculationMode.OFF` and `ON` wire as `OFF` and `ON`. OFF means NIIT not modeled, with no determination that a taxpayer is exempt. The enums use explicit standalone Jackson wire values and strict string parsing. They reject legacy names, Java's `FIFTY_STATES` identifier, ordinals, case changes and whitespace aliases. Neither enum selects an engine or checks financial admission. The record requires both components and has no default. Standalone codec tests introduce no references into `RetirementPlan`, application settings or snapshot schemas.

| State mode | NIIT OFF | NIIT ON |
|---|---|---|
| OFF | Representable | Representable |
| ESTIMATOR | Representable | Representable only |
| FIFTY_STATES | Representable only | Representable |

“Representable only” flags the two selections lacking a current equivalent fresh desktop route. C4A activates none of the pairs as a new execution authority. Financial eligibility is separate and may refuse supported legacy pairs for previously unsupported inputs.

## Compatibility bridge and null semantics

The helper receives a source discriminator, explicit legacy mode and captured state preference as values. It cannot read current settings, inspect a plan, infer historical evidence, or change stored inputs.

| Captured fresh configuration | Described intent |
|---|---|
| BASIC plus state OFF | OFF / NIIT OFF |
| BASIC plus state ON | ESTIMATOR / NIIT OFF |
| ADVANCED plus state OFF | OFF / NIIT ON |
| ADVANCED plus state ON | FIFTY_STATES / NIIT ON |

Every historical request returns `HISTORICAL_EVIDENCE_REQUIRED`, even if editable inputs look fully specified. The original history readers remain the only interpreters of older detailed Basic, Basic estimated, Arkansas and federal-only provenance. Fresh null mode returns `AMBIGUOUS_LEGACY_MODE` whether the old plan has an annuity or not. The existing engine still infers NIIT differently for those two cases. Missing state preference returns `MISSING_STATE_TAX_PREFERENCE`; invalid source or wire values fail explicitly. Contradictory historical evidence belongs to original snapshot validation. The new helper neither validates nor rewrites that evidence.

## Source-level preservation and estimator continuity

The C1 and C3 audits and the C2 implementation report describe the boundary C4A builds on. Inspection of `ApplicationController.selectsFreshBasicEstimate` and `beginBasicProjection` confirms the existing Basic/ON route still requires accepted residence-bound inputs and uses the frozen estimator worker. `AnnualStateTaxPolicy`, `ProjectionEngine.projectFederalOnly`, `TaxFundingCalculator` and the existing settings controls still implement the state bypass. `FinancialCalculationPolicy.modelsNiit` and `FederalTaxCalculator` retain their existing legacy mode/receipt behavior. Detailed state and controlled Arkansas code did not change.

Existing automated UI/controller coverage includes CalculationModeUiTest, BasicCandidateLifecycleTest and ArkansasWorkflowUiTest. The exact live two-year oracle is in BasicEstimatedLiveProjectionTest. The expected existing values are:

| Evidence | Year 1 | Year 2 |
|---|---:|---:|
| Additional funding | 5,023.81 | 5,023.81 |
| Federal tax | 3,222.8572 | 3,222.856864 |
| Estimated state tax | 1,800.95 | 1,800.95 |
| Closing IRA | 54,976.19 | 9,952.3828 |
| Exact retained cash | 0.0028 | 0.003136 |

The lower cent fails in each year. No expected amounts or golden files were regenerated. B5-C2's zero-rate versus OFF characterization protects original state and federal funding identities. Detailed Michigan, Arkansas, positive and refused NIIT cases, V3 economic replay, original detailed history, Save/Open, Save As, History Swap, PDF and Results/source policy labels use existing tests. New standalone enum serialization has no effect on canonical historical JSON, snapshot digests, or accepted result identity.

The new value pair can later be part of immutable run and scenario inputs. It deliberately lacks rule bindings, admission decisions and executable identity. Existing integrated Social Security and Monte Carlo fingerprints and stored comparison modes still infer legacy semantics. Future integration needs a versioned provenance contract and explicit per-source rule binding rather than reinterpretation of old stamps.

## Verification

Used IntelliJ's bundled Maven with the workspace-local `.codex-m2/repository` and offline resolution. The established selector SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Commands use the designated Maven executable and local repository:

```powershell
& $mvn "-Dmaven.repo.local=$repo" -o '-Dtest=TaxCalculationOptionsTest' test
& $mvn "-Dmaven.repo.local=$repo" -o '-Dtest=BasicEstimatedLiveProjectionTest,BasicCandidateLifecycleTest,CalculationModeUiTest,FederalOnlyExecutionTest,AdvancedStatePreservationBaselineTest,ArkansasControlledWorkflowTest,ArkansasWorkflowUiTest,NonqualifiedAnnuityFinancialTest,LegacyDetailedStateHistoryFixtureTest,CalculationModeHistoryTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest' test
$selector = (Get-Content -Raw target/r2a4-suite-selector.txt).Trim()
& $mvn "-Dmaven.repo.local=$repo" -o "-Dtest=$selector" '-Dsurefire.timeout=1200' test
```

| Verification | Passed | Skipped | Failures | Errors | Maven exit |
|---|---:|---:|---:|---:|---:|
| Policy unit tests | 22 | 0 | 0 | 0 | 0 |
| Initial focused regression | 471 | 0 | 0 | 1 | 1 |
| Focused rerun | 472 | 0 | 0 | 0 | 0 |
| Bounded regression | 6,635 | 35 | 0 | 0 | 0 |

The initial focused run hit an existing persistence test's Windows teardown error. JUnit could not delete a temporary settings file that was still in use after `ProjectionSnapshotPersistenceTest.federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps` invocation 1. It reported no assertion failures. The original output is in `target/b5c4a-focused-teardown.log`. The same selector passed on an unchanged rerun, including all 54 persistence cases. The rerun also passed 18 Basic live oracle cases, 173 federal-only cases, 31 detailed-state B0 cases, 18 annuity/NIIT cases, 13 Basic lifecycle cases and six mode UI cases. The final focused output is in `target/b5c4a-focused.log`.

The bounded run added 22 passes to C2. All 35 skips match the C2 log by class and count. The complete log is in `target/b5c4a-bounded.log`. Git and new-file whitespace checks passed. All 14 pre-existing worktree paths retained their byte hashes. The index remained empty and all tracked source and test files still match the checkpoint.

## C4B recommendation and stop gate

C4A provides independent vocabulary, not a resolved financial run policy. For a separately approved C4B, bind NIIT once per run and pass it consistently to original admission, candidate pricing and final evidence. Split genuinely NIIT-only completeness checks from annuity basis, state classification and general retirement eligibility. Characterize OFF/NIIT ON and Detailed/NIIT OFF without replacing the existing estimator UI, relaxing old guards, or opening additional retirement shapes. Frozen NIIT-rule provenance, new persistence versions and atomic public UI cutover remain later approval decisions.

No new native Windows acceptance is required for inert values. Optional confirmation uses the existing controls to run an already accepted Basic/ON plan, reopen its saved result, and compare OFF and admitted Advanced labels. This phase records automated evidence only. Stop here and await explicit authorization for C4B.
