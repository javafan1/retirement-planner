# STATE-EST-B2 — Reference catalog infrastructure and defaults

## Executive summary

B2 adds an immutable, versioned local reference reader and Basic-editor residence lookup. A new Basic plan can receive a reference draft; an existing saved plan retains its exact values. Restore previews the saved residence's current reference, identifies values that would be replaced or left unresolved, and requires confirmation before changing the editable draft. The user still uses Save Draft or Review and Apply to persist an effective configuration.

The production resource is intentionally absent until B3. The shipping editor reports catalog unavailability and supports manual configuration. Synthetic records demonstrate the complete lookup and restore workflow in tests. The production reader enforces exactly 50 distinct state identities when a bundled catalog is supplied. Tax estimation, routing and funding retain their existing behavior.

## Git preflight and baseline

Started on `main` with HEAD, the `origin/main` tracking tip and the annotated `state-est-b0-certified` target at `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty. B1 had passed automated and user-reported native Windows acceptance, and its changes remained uncommitted. The initial worktree was:

```text
 M AGENTS.md
 M src/main/java/com/daviddunn/retirementplanner/app/montecarlo/MonteCarloPlanDocument.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/AnalysisFingerprintService.java
 M src/main/java/com/daviddunn/retirementplanner/domain/model/RetirementPlan.java
 M src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
 M src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B1-BASIC-STATE-TAX-CONFIGURATION-AND-PERSISTENCE.md
?? src/main/java/com/daviddunn/retirementplanner/domain/model/BasicStateTaxEstimatorAssumptions.java
?? src/main/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPane.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
?? src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPaneTest.java
```

B2 extends the existing B1 pane and adds separate reference classes and tests. The other B1 changes, predecessor reports and user-owned AGENTS.md edits were preserved. The canonical modeling policies, DOC-1 and backlog remain reference material. They should be reconciled after an approved release changes the observable financial model.

## Implemented functionality

### Schema and immutable model

`BasicStateTaxReferenceCatalog` is an immutable record with immutable nested entry, rate, category, deduction and source records. The wire keys are:

| Record | Required keys |
|---|---|
| Catalog | `schemaVersion`, `catalogVersion`, `referenceTaxYear`, `publishedOn`, `rateMethodology`, `maintenancePolicy`, `states` |
| State entry | `code`, `displayName`, `referenceTaxYear`, `incomeTaxApplies`, `rate`, `socialSecurity`, `pensionAnnuity`, `pretaxDistributions`, `rothConversions`, `deduction`, `conditionalRules`, `confidence`, `requiredReviewFields`, `officialReferences`, `sourcesVerifiedOn`, `limitations` |
| Rate | `type`, `suggestedPercent` |
| Income category | `treatment`, `suggestedInclusionPercent`, `requiresUserReview` |
| Deduction | `suggestedAmount`, `guidance` |
| Source | `url`, `covers` |

Use explicit JSON null for unavailable amounts and true/false for boolean fields. Money and percentage points are exact decimal numbers. Percentages use the same units as B1. For example, 4.1250 is a plan rate of 4.1250%. Version 1 is a catalog wire contract. It is independent of the release identifier, reference tax year, B1 assumptions configuration version and any future executable calculation policy.

Treatment identifiers are EXCLUDED, GENERALLY_INCLUDED, PARTIALLY_EXCLUDED, CONDITIONAL and NOT_VERIFIED. An explicit numeric suggestion for EXCLUDED or GENERALLY_INCLUDED is respectively 0 or 100, with source support. Partial, conditional and unverified treatment stays unresolved and requires review. A state-level conditional flag and written limitations are required where appropriate. Confidence identifiers are VERIFIED_GENERAL, OFFICIAL_CONDITIONAL and INSUFFICIENT_EVIDENCE. Insufficient evidence cannot authorize numbers. A documented general Social Security exclusion can coexist with unresolved pension treatment.

Rate identifiers are NO_INDIVIDUAL_INCOME_TAX, FLAT_STATUTORY_RATE, REPRESENTATIVE_PLANNING_RATE and USER_ENTRY_REQUIRED. The no-tax record requires verified explicit zero rate and zero category suggestions with field-level citations. A flat statutory rate passes only in the approved 0–20% planning range, with a limitation about applying it to the model's estimated base. B2 reserves the representative-rate label but requires a null suggestion and manual entry in V1. Progressive states use USER_ENTRY_REQUIRED. There is no marginal-bracket substitution or fallback planning rate. The optional deduction is nonnegative when supplied and requires field-level citation. Conditional records cannot supply a generic deduction value. The catalog does not choose statutory taxpayer deductions.

Review and source fields use stable keys RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS and DEDUCTION. References are nonempty and list coverage, with valid absolute HTTPS URLs and no embedded credentials. Numerical suggestions require source coverage for their field. This validates evidence metadata and consistency. B3 still owns human review of whether each source is authoritative and supports the suggested value.

### Reader, validation and production gate

`BasicStateTaxReferenceReader.loadBundled` looks only at the editor resource `/tax/basic-state-estimator-defaults.json`. It reports missing or invalid data without modifying draft or saved settings. The classpath read has a 512 KiB bound with strict nesting, string and number limits. The mapper rejects duplicate keys, unknown fields, missing creator properties, unsupported enum codes, unexpected scalar types, trailing tokens and invalid primitive nulls. Entries reject duplicates and mismatched state names, out-of-range values, unsupported schema versions, missing required review and invalid date/source metadata. Tax years are 1900–9999, states must match the release year, and official verification dates cannot follow the release publication date. The machine clock does not determine parsing validity.

`readProduction` requires all 50 exact `StateTaxJurisdiction` values. An incomplete or invalid catalog is unavailable as a whole. The package-scoped `readRepresentative` applies all shape, precision and semantic checks and permits a subset. The bundled loader has no path through which it can publish a partial catalog. Structural completeness and legal verification are separate release gates.

### Basic editor and transaction behavior

`BasicStateTaxEstimatorPane.showReference` loads the immutable reader result on the first expansion of the visible Basic card. Subsequent lookup is by the saved residence. The editor shows the reference year and release, rate classification and suggestion, Social Security and retirement treatment, deduction guidance, limitations and review flags. It never adds a residence selector. The Advanced card remains hidden and does not load references. State/local OFF keeps Basic configuration available while financial execution continues through the federal-only route.

For a newly opened, unconfigured plan with no manual edits, a reference can initialize editable fields once. Its exact decimals remain temporary. Unresolved fields stay blank and the existing B1 validation prevents acceptance until required planning values are explicitly entered. A valid draft or accepted configuration from B1 is left intact. Changing residence preserves saved and editable values, updates the guidance, and shows any mismatch. Returning to the previously bound residence restores the matching status. An editor-only residence change cannot take effect until it is applied in the main plan assumptions.

`restoreReference` previews all current and proposed fields, the state and tax year, and which inputs would become unresolved. The production confirmation dialog uses the window owner and existing stylesheet. Cancel preserves the entire draft and accepted object. Confirmation changes only the editable draft. The inflation indexing checkbox retains its existing value because the catalog does not make an indexing recommendation. Explicit Save Draft or Review and Apply uses the existing B1 persistence transaction. Revert returns to the last saved values. When the resource is absent, invalid, or lacks the selected entry in fixture testing, Restore is unavailable and the diagnostic explains that manual entry remains possible.

### Persistence and financial boundaries

B2 adds no fields to saved plans, no catalog-reference provenance and no frozen history schema. Effective B1 values, their exact decimals, residence binding, indexing and review state remain authoritative once the user explicitly saves them. Catalog updates affect future reference display and explicit restores. An accepted configuration survives a newer catalog without an automatic field change. The catalog has no dependency from projection, state or Arkansas tax engines, tax funding, federal classifications, snapshots or analyzer admission. The B1 fingerprint exclusions remain in force.

## Representative test data

`src/test/resources/state-est-b2/representative-catalog.json` has three labeled synthetic state-identity cases. It demonstrates explicit zero, a decimal flat-rate suggestion with conditional and unresolved retirement, and a no-numeric-suggestion rate. It uses reserved test source URLs and is available only to the test reader. The decimal 4.1250 is a test value, not a published rate. A separate generated 50-identity fixture with unresolved values exercises structural validation without populating any production tax reference.

The focused tests verify exact lookup and scale, immutable lists/maps, partial and production completeness, schema and applicability diagnostics, and rejection of unsafe or malformed input. JavaFX tests exercise both themes, suggestions, restore preview, cancellation and confirmation, mismatch and rebinding, optional indexing retention, subsequent Save/Reopen, and newer references preserving accepted custom values. The B1 model and pane tests continue to cover standalone editor validation and full plan persistence, including legacy B1 configurations.

## Financial verification and Advanced preservation

The new pane tests provide a throwing reader to an Advanced view and exercise Advanced projection and the existing Colorado refusal. They exercise federal-only execution with unavailable Basic reference data. They compare frozen annual results from the predecessor Basic and Advanced fixtures before and after different synthetic reference content and adopted planning inputs, and compare deterministic and analyzer fingerprint documents. B1's independent financial preservation tests run all four current profiles. B0's 31 Advanced baseline cases cross-check all ordinary admitted state lanes, the existing override validation, funding, and frozen Basic/ON and Advanced/ON histories. Controlled Arkansas, federal-only, funding, retention, PDF and analyzer admission regressions remain part of focused or bounded verification.

No production pricing, history, calculator or analyzer admission file is changed in B2. The only state data added to resources are the test fixtures. Calculation invariance is established within these tested profiles. It does not certify additional financial admission shapes.

## Future verified 50-state data

B3 must populate the production resource with all 50 verified state records, choose the reference year, review every source and its field-level support, record statutory-base and conditional limitations, and confirm that the production completeness gate passes on the actual bundle. A rate above the existing 20% Basic planning bound must be reported for a policy decision. Unverified or conditional values remain unresolved if a defensible number is unavailable. No data installation should rewrite or rebind a saved B1 configuration.

## Automated execution

IntelliJ bundled Maven 3.9.9 and Temurin 25.0.4.1 ran offline on Windows using the workspace-local Maven repository. Both focused runs passed 786 tests, with zero skipped, failures or errors and Maven exit 0. The final focus covers 31 new reader cases, 4 new reference UI cases, 31 B0 cases and 29 B1 cases. The strengthened run compared exact Advanced results with the two different reference suggestions. Focused selector:

```text
BasicStateTaxReferenceReaderTest,BasicStateTaxReferencePaneTest,BasicStateTaxEstimatorConfigurationTest,BasicStateTaxEstimatorPaneTest,InputTooltipTest,AssumptionsViewTest,AdvancedStatePreservationBaselineTest,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,FederalOnlyExecutionTest,ArkansasProjectionIntegrationTest,ArkansasLifePrincipalProjectionTest,RetainedProjectionCodecTest,ProjectionPdfExportTest,CalculationModeAnalyzerContractTest
```

The established bounded selector `target/r2a4-suite-selector.txt` retains SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`, including the existing benchmark, performance, performance-audit, capacity, selected longevity, distribution, expense, and measurement exclusions. The unbounded suite was not run.

The bounded rerun passed 6,427 tests, with 35 skipped, zero failures and zero errors across 6,462 cases. Maven exited 0 after 10 minutes 41 seconds. All 35 B2 cases passed in both focused and bounded execution. Final `git diff --check` and standalone whitespace checks passed. The index is empty, and branch, HEAD, tracking tip and B0 tag target retain their preflight values. The protected user instructions and architecture report match their recorded hashes. Existing pricing and history paths match HEAD, and the production catalog resource remains absent.

## Deferred financial calculations

Basic state estimating, trial/final tax funding, state-tax admission changes, income classification changes and analyzer reuse remain deferred. B2 does not introduce an estimator calculation-policy identifier or change existing Advanced methods. There is no online reference refresh. Review and restore remain editing operations.

## Native Windows acceptance checklist and B3 gate

In both themes, open and collapse the card at standard and narrow workspace widths. In the B2 distribution, verify the unavailable diagnostic, disabled Restore and manual editing. With the representative fixture in a test build, verify exact percentages and the year and guidance labels, resize the confirmation dialog, cancel a preview, accept a preview, then supply unresolved fields before accepting the settings. Change the saved residence, repeat the mismatch check, switch modes and state/local setting, and Save As and reopen. Verify the selected historical and live financial results retain their original tax evidence. Automated tests exercise JavaFX logic and stylesheets. Native visual review remains pending. B3 requires separate authorization.

## Exact B2 changed-file inventory

- `src/main/java/com/daviddunn/retirementplanner/domain/model/BasicStateTaxReferenceCatalog.java`
- `src/main/java/com/daviddunn/retirementplanner/persistence/BasicStateTaxReferenceReader.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPane.java`
- `src/test/java/com/daviddunn/retirementplanner/persistence/BasicStateTaxReferenceReaderTest.java`
- `src/test/java/com/daviddunn/retirementplanner/persistence/TestStateReferenceCatalogs.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxReferencePaneTest.java`
- `src/test/resources/state-est-b2/representative-catalog.json`
- `PHASE-STATE-EST-B2-REFERENCE-CATALOG-INFRASTRUCTURE-AND-DEFAULTS.md`
