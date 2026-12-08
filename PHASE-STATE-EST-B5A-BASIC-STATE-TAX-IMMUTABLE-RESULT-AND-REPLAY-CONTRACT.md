# STATE-EST-B5-A · Immutable Basic estimated settlement and replay contract

## Executive summary

Basic estimated state tax has a distinct annual settlement and retained schema 21. A profile-specific frozen input document binds the accepted B1 inputs to the original financial plan. Synthetic replay reproduces the B4 state amount from exact classified taxable income and checks the annual ledger against restored typed receipts. Complete accepted-history publication stays gated until B5-B can independently replay the live pricing and funding path. B5-A leaves all production pricing and analyzer entry points on their certified routes.

## Git preflight

Local `main`, `origin/main`, GitHub's `main`, and the local and remote peeled annotated tag `state-est-b1-b4-certified` all resolved to `23a3c6eea1866b65139be558b1711817adc2b2dd`. The remote tag object remained `7326ffae8f0f542357aaa3a1cd3d68754b56497d`. B0 remains `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty, and preflight whitespace passed. Initial worktree:

```text
## main...origin/main
 M AGENTS.md
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
```

## B5 audit resolution and contract ownership

- `ProjectionYear` now accepts the Basic settlement alongside the existing detailed, Arkansas and federal-only variants. The canonical constructor requires exactly one variant and validates the Basic evidence against annual federal income, executed distributions, conversion and household income taxes. The estimated amount and residence come from the Basic settlement even at zero. The detailed state result remains a separate type.
- `BasicEstimatedStateTaxSettlement` stores the B4 `Estimate` and `AnnualContext`. It replays the same B4 arithmetic through the extracted internal pricing method and compares the entire estimate, including policy identifiers, exact decimals, deduction, taxable base and rounding. The new wire reader rejects missing or unknown fields, invalid types and inconsistent amounts. Both policy identifiers remain visible: `BASIC_ESTIMATED_STATE_TAX_V1` and `FEDERAL_TYPED_TAX_INCOME_V1`.
- `BasicEstimatedProjectionInputs.freeze` pairs the existing canonical frozen plan with the accepted estimator configuration and executable policy. The original frozen plan already carries the projection base year and constant general inflation. Construction requires an explicit Basic mode, matching residence, accepted settings and the canonical plan document. The estimated identity uses SHA-256 over this separate input document. The catalog is absent. `CompleteProjectionSnapshot.freeze`, `RetirementPlanSnapshot`, analysis fingerprints and Monte Carlo input documents retain their existing identity contracts.
- `RetainedProjectionSnapshot.captureBasicEstimated` selects schema 21. It adds one optional `Annual.basicEstimate` property to existing annual rows, leaving legacy JSON output byte-compatible. Schema 21 requires a consistent estimate in every year and excludes detailed and Arkansas settlement evidence and analyzer metadata. Old schemas reject the new variant. The reader supplies the optional creator argument internally for legacy rows while keeping the historical wire shape. Restoring schema 21 reconstructs a typed `ProjectionYear` and compares a recapture to the serialized annual evidence.
- `BasicEstimatedProjectionInputs.replayRetained` binds schema 21 to matching accepted settings, start and consecutive year sequence, inflation and frozen account occurrences. It restores the retained evidence without reading a catalog or selecting the current live tax route. It validates arithmetic and typed annual evidence rather than re-executing the economic year.

## Validation and replay boundary

Runtime construction can use `BasicEstimatedStateTaxSettlement.price` with a matched `TaxIncome` and `FederalTaxCalculation` from one pricing pass. The final ledger's gross Social Security and taxable pension, annuity, pretax, conversion, interest and conditional receipt rows independently reconcile to B4's five typed categories and federal AGI. Opening and in-period RMDs, the executed conversion and the annual household tax obligation must agree with the corresponding execution fields. Explicit Advanced and NIIT evidence are refused in the Basic variant. B4 still rejects unknown brokerage taxability, duplicate receipts and unclassified income. The producer must ensure that its federal pair comes from the same pass. The existing tax evidence has no shared pass identifier.

Schema 21 supports valid residence identities independently of the detailed registry. No state tax law or residence-specific rate enters replay. The contract preserves the existing annual account balance, ownership, withdrawal, federal, Medicare and conversion fields. Specialized retirement succession variants that require independent contextual replay stay outside this schema's synthetic scope. B5-C must extend the retained policy deliberately for the applicable successor shapes.

`CompleteProjectionSnapshot` refuses schema 21 and the reserved estimated policy marker while independent live replay is unavailable. The existing Plan Save, Save As, Open and Swap paths continue to use the complete-snapshot gate. Valid legacy Basic/ON still identifies and restores detailed state evidence. Existing detailed, Arkansas, federal-only and analyzer restore paths remain intact. B5-A certifies the new annual wire format and profile binding. Publishing or saving a new accepted estimated history requires the B5-B live producer and its independent replay checks. A synthetic result cannot enter accepted history.

## Independent evidence and consumer safety

- All 50 residences round-trip through the retained codec. Florida's 0% case is a Basic estimate, distinct from an otherwise identical OFF year. Other test residences accept a 4% planning assumption regardless of detailed admission.
- The $70,500 modeled federal AGI oracle reproduces $43,000 included state income, a $3,000 deduction, $40,000 estimated taxable base and $1,600.00 tax. The final portfolio remains $70,000, reflecting $30,000 in withdrawals and a reconciled $10,000 internal Roth conversion.
- An indexed $20,000 deduction at 2.5% gives $20,000, $20,500 and $21,012.50 at elapsed years zero through two. Frozen settings affect the new input digest while the existing frozen document remains equal.
- Mutation tests exercise both policy IDs, incorrect annual and category totals, taxable income and tax, funding/receipt inconsistencies, malformed decimals, missing context, wrong schema, conflicting detailed evidence and settings mismatches. Same-arithmetic changes such as a first-year indexing toggle or residence are checked against the frozen run identity.
- The basic estimate branch in the Results Summary and year details identifies it as “Estimated State Income Tax (Basic)”. The PDF takes the estimate branch before any detailed-state disclosure and prints its own tax-table heading. A direct synthetic Michigan PDF test exercises export without detailed Michigan evidence. Full desktop history or PDF acceptance of a saved estimated result awaits live publication.

## Automated verification

The initial direct run passed 76 cases, with zero failures, errors or skips and Maven exit 0. The first focused run had 868 passed, 6 failures, 109 errors, zero skipped and exit 1. The strict legacy codec required the new annual constructor argument even though old JSON correctly omitted it. The retained reader now supplies the absent argument internally for old schemas. The Basic variant remains required under schema 21. The next focused run had 982 passed, one failure, zero errors or skips and exit 1. Its only failure was the reflection assertion enumerating every `ProjectionYear` field. The expected field inventory now names the new settlement slot, preserving the exact reflection check. No legacy numerical, digest or fixture expectations were edited.

The final focused run passed **983** tests, with zero failures, errors or skips and Maven exit **0**. It includes the 80 new contract cases, all 31 B0 Advanced preservation cases, the B1–B4 suites and the additional complete-snapshot, history swap, Arkansas desktop history, Roth bracket-fill and PDF checks.

The bounded run passed **6,536** tests, with **35** skipped and zero failures or errors across 6,571 cases. Maven exited **0** after 10 minutes 20 seconds. Both runs used IntelliJ Maven 3.9.9 and Eclipse Adoptium Java 25.0.4.1. Git whitespace and standalone untracked-file checks passed. The protected files matched their captured hashes, the index was empty, and the branch and tracking tips remained at the certified baseline.

The bounded selector is `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its established benchmark, performance, capacity, selected longevity, distribution and measurement exclusions apply. IntelliJ Maven runs offline against the workspace-local repository. Legacy B0–B4, retirement funding, Roth bracket fill, complete snapshots, Save/Open, Swap, Arkansas, analyzer admission and PDF regressions remain applicable.

B0 fixture SHA-256 values remain `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5` for legacy Basic and `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` for Advanced.

## Changed-file inventory

- `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java`
- `PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md`

## B5-B and B5-C dependencies and acceptance

B5-B needs to resolve accepted assumptions and immutable run context before executing Basic/ON. It needs to pass matched realized federal inputs and output from each funding trial and the final settlement, keep old detailed replay explicit, and validate the complete estimated identity and all accepted-result payloads before publication. Save, Open, Save As and both directions of History Swap for new accepted estimated results require tests through that live path. The annual format currently verifies the tax ledger and typed evidence. Only complete live replay can certify the full cash-flow and balance chronology.

B5-C needs equivalent bracket-fill trials and actual final repricing. It must bind applicable retirement ownership, RMD, employer and spousal evidence through the existing certified authority models. Variable annual inflation, ambiguous pension receipts, unclassified investments and unsupported survivor histories require explicit handling. Analyzer admission is unchanged.

The variant-aware results and PDF branches merit a targeted native Windows check. In B5-A, a native smoke check can exercise existing history and PDF labels. The estimated labels become reachable through the desktop after an authorized live producer. B5-B and B5-C require separate authorization and native financial acceptance.
