# TAX-SURV-E — Final documentation and checkpoint readiness

## Closeout and Modeling Policy Documentation Impact

The seven-account survivorship initiative is implemented, documented and accepted within its bounded scope. The user confirmed TAX-SURV-D native Windows acceptance on December 5, 2026. Earlier evidence includes B native acceptance and the targeted C1 retest after recalculation. The latter establishes the reported ownership correction, with no separate claim that every C manual checklist item ran. E is documentation and verification only. The checkpoint awaits separate Git authorization.

The canonical modeling guide replaces its preexisting taxable-account draft in place. The existing DOC-1 reconciliation now distinguishes implemented behavior, automated evidence, reported native acceptance and execution boundaries. Other sections and the historical A–D reports retain their original text and dates.

Brokerage is TAXABLE. Certificate of Deposit (CD), Money Market, Savings, Checking, Treasury Bills and Taxable Other are CASH. Taxable Other is Checking-equivalent. The existing plan return, withdrawal classes and settlement calculations still govern spending, Medicare, healthcare and taxes. CASH principal has explicit zero taxable evidence. Brokerage keeps its unknown gain treatment and applicable Advanced refusal. Both death directions preserve original identity and balances. Eligible joint or decedent-owned positions use the survivor effective owner beginning January 1 of the modeled first-death year. Existing terminal estate handling applies at second death. The ownership change creates no financial transaction and does not establish legal title, beneficiary entitlement, probate outcomes or an inherited basis adjustment.

## Historical and execution audit

The cumulative source diff was reviewed from account registration and Jackson types through the shared annual resolver, portfolio balance propagation, both withdrawal receipt paths, complete and retained history, ledger and PDF. Formula implementations for federal and state tax, RMDs, Roth conversions, Medicare and funding strategies have no changed files. The touched projection and withdrawal hunks carry authority without changing numeric rules or retirement elections. Pre-policy results keep their original attribution. Complete envelope version 2 explicitly identifies V1 even when no transition occurs. Version 1 remains readable, including earlier results with validated succession evidence. Schema 19 and other annual schemas retain their existing meanings. Builds limited to envelope version 1 may be unable to restore new version 2 results. Snapshot-backed married-household PDFs disclose the selected policy. Only actual frozen successor evidence produces detailed ownership rows.

Deterministic federal-only results were certified across 50 residence selections under the predecessor matrix. State-enabled cases remain limited by existing admission, including the positive Arizona funding control. Basic and Advanced retain separate tax-source gates. Admitted state-enabled integrated and Monte Carlo paths retain their existing scenario context. Aggregate analyzer histories do not reconstruct account authority. Fresh federal-only analyzers remain unavailable. Excluded suites and unauthorized account or state expansions are outside this certification.

## Deferred investment taxation

The existing model does not classify the return into interest, dividends and realized gains, or track investment lots, aggregate investment basis or inherited basis adjustments. CD contract and maturity rules, Treasury discount and maturity accounting, Treasury state exemptions and specialized money market mutual fund treatment remain outside scope. Actual investment income may affect federal and state taxes, Social Security taxation, Medicare IRMAA, Roth conversion planning and estate estimates.

**Taxable Investment Income and Aggregate Cost Basis Modeling** remains deferred. Keep economic growth separate from taxable investment-income classification. Level 1 would address cash and applicable Treasury interest, prevent double counting return, and consider admitted state treatment. Level 2 would retain percentage-based growth while adding aggregate basis, dividend yield, turnover, qualified dividends, estimated long-term realization, preferential federal brackets and basis changes on sale or reinvestment. It would evaluate eligible spouse-death basis treatment and funding and conversion interactions. Optional Level 3 would distinguish short- versus long-term gains and dividend classes, certify NIIT and state treatment, and preserve replay provenance. FED-D4 and broader FED-D5 taxation remain separate roadmap items. The roadmap file itself was left intact.

## Predecessor test evidence and E verification

| Phase or selection | Passed | Skipped | Failures and errors |
|---|---:|---:|---:|
| B bounded | 6,253 | 35 | 0 |
| C bounded | 6,263 | 35 | 0 |
| C1 focused | 198 | 0 | 0 |
| D final focused | 305 | 0 | 0 |
| D final bounded | 6,264 | 35 | 0 |

Compared phase totals to the ignored final Maven logs. The unchanged bounded selector SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Existing benchmark, capacity, performance and selected longevity, distribution and measurement exclusions remain outside the claim. Java reports Eclipse Temurin 25.0.4.1+1 and IntelliJ bundled Maven reports 3.9.9. E made documentation-only changes, so no tests were rerun.

All five predecessor reports were present. Checked relative cross-references, implementation labels and history identifiers, coverage totals, tracked and untracked whitespace, and the complete candidate inventory. The cumulative change set contains text sources, synthetic tests and Markdown. Credential, private-key, personal-data and path scans of the candidate set, with review of report references and the new fixtures, found no private plan material or secrets. Repository and Maven paths in predecessor reports document development tooling and point to no private plan. No generated output, binaries, plan payloads, or settings files appear in the checkpoint set. Ignored `target/` and `.codex-m2/` content is excluded.

## Checkpoint inventory

All paths below are repository-relative. Each Include entry is part of the proposed single checkpoint. The preexisting `AGENTS.md` reuse-first edit is tracked, modified and excluded as independently owned work. The preexisting canonical taxable/cash draft is in scope and was reconciled at its own section boundary. The existing DOC-1 file was extended in place. No other unrelated modifications or unexpected untracked paths were found.

| Path | Current status | Decision | Rationale |
|---|---|---|---|
| `docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md` | Tracked, modified | Include | Reconcile the preexisting taxable-account draft after acceptance. |
| `docs/DOC-1-POLICY-RECONCILIATION-REPORT.md` | Tracked, modified | Include | Reconcile implementation, verification, acceptance and boundaries. |
| `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java` | Tracked, modified | Include | Frozen ownership and policy disclosure in Results PDF. |
| `src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfReport.java` | Tracked, modified | Include | Separate optional PDF policy presentation field. |
| `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java` | Tracked, modified | Include | Versioned envelope, frozen chronology checks and legacy replay selection. |
| `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java` | Tracked, modified | Include | Account registry and strict annual authority encoding and restoration. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/Account.java` | Tracked, modified | Include | Four stable Jackson subtype registrations. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountFactory.java` | Tracked, modified | Include | Four account choices and constructors. |
| `src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java` | Tracked, modified | Include | Validated effective payee with original occurrence and tax evidence. |
| `src/main/java/com/daviddunn/retirementplanner/domain/model/AccountType.java` | Tracked, modified | Include | CASH taxonomy and reporting group. |
| `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedAccountSnapshot.java` | Tracked, modified | Include | Annual balance authority. |
| `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java` | Tracked, modified | Include | Carry annual authority through existing monetary operations. |
| `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedWithdrawalAllocator.java` | Tracked, modified | Include | Use canonical authority for spending and tax-funding receipts. |
| `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java` | Tracked, modified | Include | Resolve once per modeled year and preserve legacy replay. |
| `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java` | Tracked, modified | Include | Stamp newly accepted projection envelopes. |
| `src/main/java/com/daviddunn/retirementplanner/ui/dialogs/AccountDialog.java` | Tracked, modified | Include | Existing editor integration and product help. |
| `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java` | Tracked, modified | Include | Original and effective owner, plus withdrawal attribution. |
| `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java` | Tracked, modified | Include | Selected frozen policy label. |
| `src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java` | Tracked, modified | Include | Pass selected snapshot policy to Results PDF. |
| `src/test/java/com/daviddunn/retirementplanner/app/montecarlo/MonteCarloStrategyComparisonTest.java` | Tracked, modified | Include | Seeded comparisons and scenario override. |
| `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java` | Tracked, modified | Include | Funding, state equivalence and seven-type ownership matrix. |
| `src/test/java/com/daviddunn/retirementplanner/domain/projection/SurvivorHouseholdPoolingCharacterizationTest.java` | Tracked, modified | Include | Effective payee plus original owner and preserved monetary assertions. |
| `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java` | Tracked, modified | Include | C1 and D ledger, history, Save/Swap and PDF regressions. |
| `src/test/java/com/daviddunn/retirementplanner/ui/wizard/AccountsWizardStepTest.java` | Tracked, modified | Include | Cash-product editor and ownership coverage. |
| `PHASE-TAX-SURV-A-UNIFIED-TAXABLE-ACCOUNT-SURVIVORSHIP-ARCHITECTURE.md` | Untracked | Include | Approved architecture and R1 taxonomy. |
| `PHASE-TAX-SURV-B-ACCOUNT-TYPES-AND-FUNDING.md` | Untracked | Include | Account types and funding evidence. |
| `PHASE-TAX-SURV-C-TAXABLE-ACCOUNT-SURVIVORSHIP.md` | Untracked | Include | Survivorship implementation and regressions. |
| `PHASE-TAX-SURV-C1-EFFECTIVE-OWNERSHIP-CORRECTION.md` | Untracked | Include | Synthetic legacy versus fresh investigation. |
| `PHASE-TAX-SURV-D-INTEGRATED-CERTIFICATION.md` | Untracked | Include | Integrated certification and policy visibility. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/CertificateOfDepositAccount.java` | Untracked | Include | New CASH account subtype. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/MoneyMarketAccount.java` | Untracked | Include | New CASH account subtype. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/TaxableOtherAccount.java` | Untracked | Include | New CASH account subtype. |
| `src/main/java/com/daviddunn/retirementplanner/domain/financial/TreasuryBillsAccount.java` | Untracked | Include | New CASH account subtype. |
| `src/main/java/com/daviddunn/retirementplanner/domain/projection/TaxableAccountSuccession.java` | Untracked | Include | One annual taxable/cash survivor resolver. |
| `src/test/java/com/daviddunn/retirementplanner/domain/projection/TaxableCashSurvivorshipTest.java` | Untracked | Include | Inherited funding and chronology controls. |
| `PHASE-TAX-SURV-E-FINAL-DOCUMENTATION-AND-CHECKPOINT.md` | Untracked | Include | Final reconciliation and checkpoint plan. |
| `AGENTS.md` | Tracked, modified | Exclude | Preexisting repository guidance edit outside the feature checkpoint. |

## Proposed Windows PowerShell checkpoint commands

The following is a later authorized operation. The inventory is explicit and no staging, commit, push, permission change or lock removal was performed in E. Before running, establish that the Git directory is writable in the authorized environment. This session allows Git directory reads only. No `index.lock` was observed, and the index file has no Windows read-only attribute. That does not override the managed restriction.

```powershell
# Run from the retirement-planner repository root after separate authorization.
$expectedHead = '926d922228e4fe95ad1e6b7138bd07c498720749'
if ((git branch --show-current) -ne 'main' -or (git rev-parse HEAD) -ne $expectedHead) {
    throw 'Branch or checkpoint changed. Review the repository again.'
}
if ((git rev-parse '@{upstream}') -ne $expectedHead) {
    throw 'Local upstream changed. Review the repository again.'
}
$lockPath = git rev-parse --git-path index.lock
if (Test-Path -LiteralPath $lockPath) { throw 'Git index.lock exists. Stop and investigate.' }
if (@(git diff --cached --name-only).Count) { throw 'The index is already populated. Review before staging.' }
git status --short --branch

$taxSurvPaths = @(
    'docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md'
    'docs/DOC-1-POLICY-RECONCILIATION-REPORT.md'
    'src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java'
    'src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfReport.java'
    'src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/Account.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountFactory.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/model/AccountType.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedAccountSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedWithdrawalAllocator.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/dialogs/AccountDialog.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java'
    'src/test/java/com/daviddunn/retirementplanner/app/montecarlo/MonteCarloStrategyComparisonTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/SurvivorHouseholdPoolingCharacterizationTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/wizard/AccountsWizardStepTest.java'
    'PHASE-TAX-SURV-A-UNIFIED-TAXABLE-ACCOUNT-SURVIVORSHIP-ARCHITECTURE.md'
    'PHASE-TAX-SURV-B-ACCOUNT-TYPES-AND-FUNDING.md'
    'PHASE-TAX-SURV-C-TAXABLE-ACCOUNT-SURVIVORSHIP.md'
    'PHASE-TAX-SURV-C1-EFFECTIVE-OWNERSHIP-CORRECTION.md'
    'PHASE-TAX-SURV-D-INTEGRATED-CERTIFICATION.md'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/CertificateOfDepositAccount.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/MoneyMarketAccount.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/TaxableOtherAccount.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/TreasuryBillsAccount.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/TaxableAccountSuccession.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/TaxableCashSurvivorshipTest.java'
    'PHASE-TAX-SURV-E-FINAL-DOCUMENTATION-AND-CHECKPOINT.md'
)
$worktreePaths = @((git diff --name-only), (git ls-files --others --exclude-standard)) |
    ForEach-Object { $_ } | Sort-Object -Unique
if (Compare-Object -ReferenceObject @($taxSurvPaths + 'AGENTS.md' | Sort-Object -Unique) -DifferenceObject @($worktreePaths)) {
    throw 'The working-tree inventory changed. Review new or missing files before staging.'
}
git diff --check
if ($LASTEXITCODE -ne 0) { throw 'Resolve whitespace findings before staging.' }

git add -- @taxSurvPaths
if ($LASTEXITCODE -ne 0) { throw 'Path-scoped staging failed. Inspect the index before any retry.' }
$stagedPaths = @(git diff --cached --name-only)
if (Compare-Object -ReferenceObject @($taxSurvPaths | Sort-Object) -DifferenceObject @($stagedPaths | Sort-Object)) {
    throw 'The staged inventory differs from the approved list.'
}
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Resolve staged whitespace findings before committing.' }
git diff --cached --stat
git diff --cached --name-status
git diff --cached --numstat
git diff --cached --no-ext-diff
# Review the complete staged diff locally for credentials, personal information,
# real plan data, private paths, generated output and binary files before committing.
```

After the staged privacy review and separately authorized commit:

```powershell
git commit -m 'Certify taxable and cash account spousal survivorship'
if ($LASTEXITCODE -ne 0) { throw 'Commit did not succeed. Review Git status.' }
git log -1 --format='%h %s'
git status --short --branch
```

A later push requires explicit approval and a clean review of the intended remote and branch.

```powershell
git push origin main
```

## Final Git status and blockers

`main` and its local upstream reference both point to `926d922228e4fe95ad1e6b7138bd07c498720749`. The index remains empty and unchanged. HEAD was preserved. E changed only the two living documents and added this report. No technical blocker prevents preparing the checkpoint. Execution remains pending explicit authorization and an environment with permitted Git index writes.
