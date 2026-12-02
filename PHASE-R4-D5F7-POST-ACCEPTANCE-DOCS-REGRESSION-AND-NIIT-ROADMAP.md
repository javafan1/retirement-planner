# R4-D5F7 post-acceptance reconciliation, regression and NIIT roadmap

## Repository baseline

`main` and local `origin/main` point to `ae652e63a186a8a0091417c0c22d9166388ceda7`, with zero local commits ahead or behind. R4-D4 `856be76` is an ancestor. The baseline index was empty. The tree contained 22 tracked modifications and 37 untracked paths. The earlier R4-D5, L1 and F1–F6 implementation and reports were preserved. F7 edits the two living documents and adds this report.

## Native acceptance and execution scope

The user explicitly confirmed F6 native Windows acceptance passed. This covers the Florida Basic original Traditional IRA deterministic normal desktop profile, both modeled death directions and both traditional elections within supported pre- and post-RBD chronology. Existing separately governed Florida original rollover IRA, employer and mixed Roth routes keep their original policy identities. The reported ledger acceptance through L1C and F6 acceptance provide distinct evidence. Independent standalone F3 and C5 native acceptance remains open.

Federal account ownership, successor authority, statutory distribution rules, conversion-source eligibility and modeled Roth qualification follow federal household and account facts. `FederalRetirementDecision` selects the bounded federal composition independently of state and tax mode. `FederalRetirementIntegration` checks whether the complete tax/funding profile is certified. State taxes can alter current cash funding, actual conversion amounts and future balances. A future statutory RMD amount may therefore differ through its prior December 31 balance even when federal rules match.

Normal live desktop execution refuses an exposed inheritance request when required federal treatment cannot be applied. Typed boundaries include unsupported composition or classification, missing evidence, unavailable state or mode integration and insufficient authorized funding. A refusal preserves the accepted UUID and graph. No-death and no-exposure cases keep ordinary handling. Controlled Arkansas execution, contextual paths, baseline/comparison computations, longevity, Monte Carlo and analyzers retain their separate contracts. Guard expansion requires a surface-specific audit and approval.

## Schema 15 and historical lifecycle

Schema 15 binds `FEDERAL-SPOUSAL-RETIREMENT-V1`, `FL-BASIC-TRADITIONAL-IRA-DETERMINISTIC-V1` and `FEDERAL-AUTHORIZED-SURVIVOR-FUNDING-V1` to frozen state/mode, actual election and chronology, and account occurrences. F6 separates mandatory distributions from authorized spending and tax funding. Trial and final tax funding use consistent source and recipient attribution. Independent replay recomputes and compares the financial graph and rejects absent, unknown, conflicting or altered policy evidence and mismatching receipts or balances.

Schemas 1–14 retain their respective dispatch and evidence limits. Old Florida spousal, funding, combined traditional and Roth identities retain the same meaning, including F3 marked and marker-absent histories and separate R3/R4 evidence. Schema 1 can legitimately lack survivor authority evidence. Save/Open, Save As, Current/Baseline, History, both Swap directions and PDF remain part of the protected lifecycle. [Implementation, numerical parity and historical evidence](PHASE-R4-D5F6-FEDERAL-RETIREMENT-EXECUTION-FOUNDATION.md)

## Approved roadmap

| Phase | Scope and approval boundary |
| --- | --- |
| R4-D5F7 | Reconcile accepted F6, rerun the bounded suite and prepare the checkpoint inventory. |
| R4-D5F8 | Obtain separate approval for Michigan Basic original Traditional IRA integration. Certify both deaths and elections, death-year and successor authority, participant and deduction eligibility, original occurrence and effective payee, trial/final funding, and federal/state tax feedback. Refuse unsupported deduction or participant facts. Require its own replay and native evidence. |
| R4-D5F9 | Audit the existing Advanced NIIT engine, source classifications and refusals. The audit can be separately authorized after F7 without waiting for Michigan Basic. Produce design choices for approval before financial implementation. |
| R4-D5F10 | Subject to F9 design approval, certify a versioned Florida Advanced original Traditional IRA profile with supportable investment-income evidence. Require independent NIIT numerical controls, replay and native Windows acceptance. Michigan Advanced follows only after separate Michigan and Advanced NIIT certification. |
| Later | Certify original rollover IRA, traditional 401(k), Roth IRA and Roth 401(k) under the shared framework, then additional states and modes and separately audited contextual, analyzer, Monte Carlo and longevity surfaces. Coordinate distinct SEP IRA, SIMPLE IRA and traditional 403(b) work with the future account-family audit. |

### Advanced NIIT audit requirements

Existing code already provides bounded Advanced NIIT. `FederalTaxCalculator` and `NetInvestmentIncomeTaxCalculator` require sufficient income and source evidence. Basic discloses the omission of NIIT. An unsupported Advanced request must fail explicitly rather than downgrade. NIIT belongs to the federal income-tax layer. State adapters may consume the computed federal result where supported. Its availability does not select federal retirement ownership, inheritance, RMD or conversion-source rules.

- Trace NIIT MAGI and NII separately. Audit interest, dividends, capital gains, taxable sales, brokerage receipts and supported nonqualified cash and investment earnings. Require actual classification evidence and explicit refusal where it is unavailable.
- Establish when modeled retirement distributions are excluded from NII and how Roth conversions affect MAGI without automatically becoming NII. Audit filing status, survivor-year transitions and supported threshold assumptions.
- Compare classifications in spending withdrawals, tax funding trials and final settlement, Medicare and NIIT feedback, and conversion bracket pricing. Require bounded convergence where supported and independent numerical oracles.
- Preserve historical Advanced semantics. Require a distinct applied profile and independent replay for changed execution. Compare state-neutral NIIT rules across Florida, Michigan and later states while allowing economic effects from state tax. A comprehensive investment tax-lot engine requires a separate decision.

## Verification

Maven ran serially using Temurin Java 25.0.4.1, IntelliJ's bundled Maven and the project-local offline repository. The command below uses portable path variables. `$maven` points to the bundled `mvn.cmd` and `$project` points to the repository root.

```powershell
$selector = (Get-Content target/r2a4-suite-selector.txt -Raw).Trim()
& $maven "-Dmaven.repo.local=$project\.codex-m2\repository" -o "-Dtest=$selector" test
```

Selector SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9` matches F6. The bounded selector uses an inclusion wildcard with its existing exclusions. `FederalRetirementFoundationTest` ran all five cases, including the expanded frozen PDF and receipt, recipient, occurrence and balance tamper assertions. Both Stage5D classes passed all 30 cases. There was no separate focused Maven invocation in F7 because the bounded run includes the final historical tests.

Historical checks within the bounded run include `ProjectionSnapshotPersistenceTest`, `RolloverIraHistoricalBoundaryTest`, `CombinedSpousalExecutionTest`, `RothSuccessionHistoryTest`, `FederalRetirementFoundationTest`, `SpousalAdmissionFreshnessTest` and `SpousalProjectionDesktopProvenanceTest`. Together they exercise legacy Schema 1, old Traditional and combined/Roth execution through Schema 14, new Schema 15, marked and marker-absent funding, replay, tamper rejection, frozen ledger and PDF, save/reopen, Save As, two-way Swap and retained UUID on refusal. The bounded run provides evidence for the exercised fixtures, with excluded and skipped cases outside its verified coverage.

The final bounded run reported **5,962 passed, 0 failed, 0 errors and 35 skipped** across 5,997 cases. Maven exited **0** after 9:01. The 5,962 passes match F6's bounded count because the expanded historical coverage added assertions to existing cases. The original F6 supplementary run was separate, while F7 exercised those same five cases in the bounded run. No intermittent Stage5D failure recurred. The F7 log is retained at `target/r4-d5f7-bounded.log`.

## Modeling Policy Documentation Impact

The [living modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) now distinguish approved nationwide federal-policy independence, the implemented foundation and accepted Florida Basic original Traditional IRA execution. They record the live refusal boundary, Schema 15, replay and the Advanced NIIT roadmap. The [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) records production components, automated evidence, native scope, historical meaning and deferred integration.

The existing fully pretax traditional model, excluded nondeductible basis and Form 8606 pro-rata calculations, excluded non-Roth after-tax employer funds and absence of general basis detection remain documented. Distinct SEP and SIMPLE implementation stays deferred. The future SIMPLE model assumes the initial two-year participation restriction is complete and adds no participation-date input. Supported Roth distributions remain modeled as qualified and federally tax-free, with taxable traditional conversions and the established Roth qualification limitations. Existing own-account Roth succession, source-specific employer rollover attestation, excluded beneficiary-retained Roth schedules and bounded state-tax assumptions retain their current scope.

## Checkpoint privacy and readiness

The cumulative inventory consists of Java sources, Java tests and Markdown. Tracked and index `git diff --check` passed, and each untracked candidate passed a non-mutating no-index whitespace check with CRLF accepted. Relative Markdown targets resolve. The roadmap anchor points to this report. The privacy review found no saved-plan payloads, private paths or personal financial inputs among the candidates. Test amounts and identifiers are synthetic. No new IDE settings, build configuration, fixture payloads, test exclusions or financial goldens are in the pending changes. Build products, the selector and test logs stay under ignored `target/`. The general roadmap is a dated working note, so the approved F8–F10 sequence is recorded here.

The final candidate set contains 22 tracked modifications and 38 untracked paths. The index is empty. Branch, HEAD and local upstream are unchanged. F6 is ready for checkpoint review within its accepted scope. A checkpoint represented as fully native-accepted across the cumulative R4-D5 work still requires the separate F3 and C5 evidence.

The paths below reconcile to 60 candidates including this report. Ignored build and verification outputs are outside the candidate set.

### Financial implementation

- `src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountPortfolio.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/financial/Roth401K.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/financial/RothIRA.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverAuthorization.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkage.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionExecutionResult.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccession.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionExecutionEvidence.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalRothOpeningTransfer.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipDisposition.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdMembership.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdUnavailable.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java`

### Historical persistence and replay

- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/SpousalInheritancePlanningEvidence.java`
- `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java`

### Ledger and desktop UI

- `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountsView.java`

### Tests and fixtures

- `src/test/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkageTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementFoundationTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccessionExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionGrowthTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionHistoryTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/MainWindowViewNavigationTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/LedgerTraditionalAuthorityTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/SinglePersonAccountProjectionLedgerTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/views/SpousalAdmissionFreshnessTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java`

### Modeling documentation

- `docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `docs/DOC-1-POLICY-RECONCILIATION-REPORT.md`

### Phase reports

- `PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md`
- `PHASE-R4-D5A-AUTOMATIC-ROTH-ACCOUNT-AUDIT.md`
- `PHASE-R4-D5B-SPOUSAL-ROTH-INHERITANCE-IMPLEMENTATION.md`
- `PHASE-R4-D5C-SPOUSAL-ROTH-LINKAGE-AND-EXECUTION.md`
- `PHASE-R4-D5C2-ROTH-SUCCESSION-INTEGRATION.md`
- `PHASE-R4-D5C3-ROTH-SUCCESSION-EXECUTION-AND-REPLAY.md`
- `PHASE-R4-D5C4-LIVE-ROTH-SUCCESSION-INTEGRATION.md`
- `PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md`
- `PHASE-R4-D5F1-POST-ACCEPTANCE-DOCUMENTATION-AND-REGRESSION.md`
- `PHASE-R4-D5F2-SPOUSAL-ADMISSION-AND-ROUTING-INVESTIGATION.md`
- `PHASE-R4-D5F3-SURVIVOR-FUNDING-AND-SCHEMA8-LEDGER.md`
- `PHASE-R4-D5F4-NATIVE-ROUTING-AND-PROVENANCE-INVESTIGATION.md`
- `PHASE-R4-D5F5-FEDERAL-RETIREMENT-POLICY-INDEPENDENCE-ARCHITECTURE.md`
- `PHASE-R4-D5F6-FEDERAL-RETIREMENT-EXECUTION-FOUNDATION.md`
- `PHASE-R4-D5F7-POST-ACCEPTANCE-DOCS-REGRESSION-AND-NIIT-ROADMAP.md`
- `PHASE-R4-D5L1-ACCOUNT-PROJECTION-LEDGER.md`
- `PHASE-R4-D5L1A-SINGLE-PERSON-LEDGER-CERTIFICATION.md`
- `PHASE-R4-D5L1B-TRADITIONAL-OWNER-ATTRIBUTION.md`
- `PHASE-R4-D5L1C-LEDGER-OWNERSHIP-STATUS-AND-NET-CHANGE.md`

Separate authorization is required before staging or committing. The next execution phase is outside F7.
