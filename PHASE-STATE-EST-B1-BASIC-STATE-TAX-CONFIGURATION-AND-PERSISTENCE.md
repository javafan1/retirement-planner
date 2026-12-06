# STATE-EST-B1 — Basic state-tax configuration and persistence

## Executive summary

B1 adds a plan-level editor and storage for a future Basic state income-tax estimator. A Basic user can enter planning percentages, save a valid draft, review and accept settings for the existing plan residence, and revert unapplied edits. The UI reports a residence mismatch while retaining the prior state's settings. Advanced mode hides the editor. The state/local switch leaves the stored assumptions intact.

The stored inputs are dormant. Basic/ON still uses its existing detailed state route, Advanced/ON keeps its current detailed route including Arkansas, and both OFF profiles keep federal-only execution. The current calculation, annual evidence and analyzer admission paths are unchanged.

## Git preflight

Initial branch `main` tracked `origin/main`. HEAD and local annotated tag `state-est-b0-certified` peeled to `4a80b46ded1cb56042776ad164b809498421076d`. The checkpoint contains the four B0 baseline files and the earlier architecture report was separate. The index was empty. The exact initial worktree inventory was:

```text
 M AGENTS.md
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
```

The audit consulted the repository instructions, canonical modeling policies, DOC-1, backlog, STATE-EST-A and the B0 baseline. The two preexisting files are protected and remain outside B1.

## Model and validation

`BasicStateTaxEstimatorAssumptions` is an immutable record stored as the optional top-level plan property `basicStateTaxEstimatorAssumptions`. It uses decimal percentage points and an optional exact decimal deduction in dollars, bound to an existing jurisdiction code. The planning rate range is 0–20 inclusive. The four inclusion ranges are 0–100 inclusive. A deduction can be absent, zero or positive. The model stores the indexing boolean, DRAFT or ACCEPTED and `configurationVersion: 1`. The version identifies editable configuration only. There is no catalog identity, lookup, executable financial policy or reference-data default.

`BasicStateTaxEstimatorAssumptions.Reader` validates JSON token types without scalar coercion. Unknown and duplicate nested fields, missing required decimals, null required fields, unrecognized jurisdictions/review states, incorrect version, non-boolean indexing, invalid/nonfinite decimal input and out-of-range monetary settings are rejected. The reader takes decimals directly from JSON tokens, preserving value and scale. Old plans omit the entire optional property. A present null object is rejected. Missing or null deduction remains optional. A mismatched but well-formed configuration is valid to store and can remain visible for review.

## Desktop interaction

The estimator is a collapsed, Basic-only card within Income Tax Assumptions. It displays the saved residence with no second selector, planning rate, Social Security inclusion, a derived retirement summary, and expanded pension/annuity, traditional distribution, Roth conversion, deduction and indexing controls. Existing JavaFX styles, required indicators, accessible labels and tooltips apply. The editable fields use decimal text with percent or dollar labels to preserve exact precision and scale. Grouping separators and currency symbols are outside the accepted input format. Settings start blank with the proposed indexing checkbox on. Incomplete or invalid inputs cannot replace the saved configuration. Rates are manually entered and the panel explains that current projections are unchanged.

The editor transaction is independent of the main financial Assumptions Apply action:

- **Save Draft** persists a complete, valid set as DRAFT. Incomplete text stays in the editor.
- **Review and Apply** explicitly stores the validated set as ACCEPTED for the saved residence. An unchanged accepted configuration requires no routine reacceptance.
- **Revert** and the surrounding Assumptions Cancel return to the last stored values. Editing a field shows Needs review without replacing saved values until an explicit save.
- Changing the saved residence immediately displays a mismatch while preserving the original binding and values. Review and Apply is required to bind a set to a different residence. The editor uses the saved residence, so apply any pending residence change in the main Assumptions editor first.
- Advanced hides the card and preserves the saved record. State/local OFF leaves the Basic card available for configuration. Wizard screens retain their existing workflow.

The controller marks an accepted editing transaction as a file edit without advancing the source-plan analysis revision or invalidating financial results. The main file-operation overlay and analyzer modality remain in place. The controller also refuses writes during active plan file, swap preparation or controlled Arkansas operations. There is no Restore Reference Defaults action in B1.

## Save, reopen, history and fingerprints

`RetirementPlan` exposes the optional field to the existing plan codec. Older JSON has the same shape because the property is omitted when unset. `ApplicationController.preparePlanSave` and `prepareProjectionSwapSave` copy the value separately from frozen financial terms. Receipt checks compare the saved configuration when determining whether the live plan changed. Direct save and duplicate/copy paths use the existing plan codec. A history swap carries the active plan settings forward alongside the selected frozen financial plan. A residence mismatch after swapping is disclosed by the same binding rule.

No annual or complete projection history format changed. `CompleteProjectionSnapshot.freeze` still uses the existing financial snapshot and excludes this plan-only field. Earlier Basic/ON history still carries its original detailed state evidence. `AnalysisFingerprintService.fingerprint` explicitly classifies and removes the field from financial input identity. `MonteCarloPlanDocument.capture` uses the existing token-preserving root metadata removal for this dormant field. There is no admission or execution change to either analyzer. B4/B5 must separately add financially meaningful active inputs to future profile-specific evidence.

## Preservation and regression coverage

`BasicStateTaxEstimatorConfigurationTest` proves the strict nested format, absence compatibility, exact draft and accepted decimal round trips, production-controller Save, Save As and fresh Open, duplicate-plan preservation, matching frozen annual result and digest, configuration-only revision stability, and mismatch after a move. Swapping Michigan and Florida histories in both directions preserves accepted annual evidence and the plan-owned Michigan setting. The selected Florida residence reports a mismatch. Financial tests compare exact retained annual evidence before, after accepting, and after changing to a different draft configuration. They exercise the same 20 ordinary registry lanes under all four current execution profiles, the separate controlled Arkansas funding case, and Advanced detailed and federal retirement refusal equivalence. The same comparison checks deterministic document identity and the Social Security and Monte Carlo fingerprint inputs. The B0 tests and broader existing funding, history, analyzer admission and federal-only regressions run independently.

`BasicStateTaxEstimatorPaneTest` exercises both stylesheets, Basic-only visibility/managed layout, missing and invalid values, the rate ceiling, optional deduction validation, draft and accept, Revert and Cancel, derived summary, mismatch and explicit rebind, Advanced/Basic and state/local OFF presentation. The tests use synthetic values. Automated UI coverage checks editor behavior with JavaFX and does not constitute a native visual acceptance.

## Exact changed files and methods

| Repository-relative path | Change |
|---|---|
| `src/main/java/com/daviddunn/retirementplanner/domain/model/BasicStateTaxEstimatorAssumptions.java` | Immutable configuration, readiness, strict reader and range validation. |
| `src/main/java/com/daviddunn/retirementplanner/domain/model/RetirementPlan.java` | Optional saved configuration property. |
| `src/main/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPane.java` | Desktop card, editing transaction and validation feedback. |
| `src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java` | `configureSections`, `load`, `cancelChanges` and `setOnBasicStateEstimatorApply` place and connect the card. |
| `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java` | Bind card to the controller's metadata-only edit and update the title. |
| `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java` | `applyBasicStateTaxEstimatorAssumptions` guards edits. Save and swap preparation capture the field separately, and `finishPlanSave` and `finishProjectionSwapSave` check the receipt. |
| `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/AnalysisFingerprintService.java` | Exclude dormant field from existing financial fingerprint. |
| `src/main/java/com/daviddunn/retirementplanner/app/montecarlo/MonteCarloPlanDocument.java` | Exclude dormant field from existing Monte Carlo configured financial documents. |
| `src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java` | Validation, persistence, historical evidence, fingerprints and financial preservation. |
| `src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPaneTest.java` | JavaFX configuration transactions and presentation. |
| `PHASE-STATE-EST-B1-BASIC-STATE-TAX-CONFIGURATION-AND-PERSISTENCE.md` | B1 implementation and verification report. |

## Modeling Policy Documentation Impact

This phase implements configuration and strict editing/persistence only. Canonical documentation, DOC-1 and backlog require reconciliation when the estimator execution policy is approved and delivered. Their pre-existing descriptions were left intact. Later phases need to identify the executable policy, migrate fresh Basic/ON runs, and reuse classified taxable income and the trial/final solver.

## Automated verification

IntelliJ bundled Maven 3.9.9 with Temurin 25.0.4.1 ran offline on Windows using the workspace-local Maven repository. The initial domain and B0 probe passed 56 tests. The initial focused run passed 739 tests. The final focused run passed 751 tests including all 31 B0 cases and all 29 B1 cases, with zero failures, errors or skips. Maven exited 0. The final focused selector was:

```text
BasicStateTaxEstimatorConfigurationTest,BasicStateTaxEstimatorPaneTest,AssumptionsViewTest,AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,FederalOnlyExecutionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest,InputTooltipTest
```

The first bounded run executed 6,426 cases with 6,390 passed, 35 skipped, zero failures and one error, Maven exit 1. The existing `InputTooltipTest` detected missing help on a new expanded field. The four missing field tooltips were added without changing the audit. The next focused run executed 751 cases with 750 passed, zero skipped or failures and one error, Maven exit 1. The additional history swap test passed its assertions but Windows temporary-directory cleanup raced the asynchronous settings write. The tests now await completion of the controller's existing preference-write receipt.

The bounded regression uses the established selector `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its benchmark, performance, performance-audit, capacity, longevity, distribution, no-income-tax integrated analysis, Monte Carlo expense generation and measurement exclusions were preserved.

The final bounded run passed 6,392 tests with 35 skipped, zero failures and zero errors across 6,427 cases. Maven exited 0 after 11 minutes 7 seconds. All 29 B1 cases, all 31 B0 cases and all 11 tooltip-audit cases passed.

Final `git diff --check` and standalone untracked whitespace checks passed. The 11 paths above match the exact phase inventory. The index is empty. The two preexisting paths match their preflight SHA-256 values. HEAD, `origin/main` and the local B0 tag target retain the preflight commit. Production pricing, federal income classification, state and Arkansas dispatch, tax funding, history codecs, test resources, build configuration and analyzer admission remain unchanged.

## Native Windows check and B2 dependency

For native review, open a synthetic Basic plan in both themes. Widen and narrow the Assumptions workspace, expand the estimator and verify readability, focus and both button actions. Enter a draft, accept it, Revert an edit, change residence and verify the mismatch, then explicitly rebind. Switch modes and the state/local toggle, Save As, close, reopen, and compare accepted projection history displaying its original detailed taxes. This should leave all current financial totals unchanged.

B2 can use the validated configuration and editor transaction as the target of its separately authorized catalog reader and review preview. Reference/default precedence, version, effective dates and restore behavior remain B2/B3 decisions. Calculation policies, investment income, NIIT, and analyzer activation remain deferred. Stop after B1 and obtain explicit approval for B2.
