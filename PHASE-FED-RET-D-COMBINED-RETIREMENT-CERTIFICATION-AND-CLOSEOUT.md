# FED-RET-D combined retirement certification and closeout

## Executive summary and Git preflight

FED-RET-D reconciles ordinary cash access for authorized survivors while keeping mandatory distributions and elective transfers on their existing rules. Current admitted desktop results identify the successor cash rule when it can affect outcomes. Frozen predecessor results keep the original rule. B1 and B2/B3 native Windows acceptance was reported by the user. Targeted FED-RET-D native acceptance remains open.

Preflight on December 5, 2026 found `main`, HEAD and upstream `origin/main` at `8ac7d28697ae9770433ce3aa4ada86bbb37eeb58`, with an empty index. The origin fetch and push URL is `https://github.com/javafan1/retirement-planner.git`. Read-only remote inspection confirmed that commit on remote main and as the peeled target of the immutable annotated `tax-surv-v1-certified` tag. The proposed `fed-ret-v1-certified` tag was absent locally and remotely. The working tree included cumulative FED-RET work and pre-existing user-owned AGENTS.md edits.

Evidence reviewed includes the [FED-RET-A architecture](PHASE-FED-RET-A-RETIREMENT-ACCOUNT-EXPANSION-AND-FEDERAL-CERTIFICATION-ARCHITECTURE.md), [B1 implementation](PHASE-FED-RET-B1-SEP-SIMPLE-IRA-IMPLEMENTATION-AND-CERTIFICATION.md), [RMD order audit](PHASE-FED-RET-B1-RMD-WITHDRAWAL-ORDER-AUDIT.md), [B2/B3 implementation](PHASE-FED-RET-B2B3-THREE-EMPLOYER-ACCOUNT-INTEGRATION-AND-CERTIFICATION.md), applicable FED-D3 and R4 succession and replay evidence, the FED-B3 50-state certification, and TAX-SURV-A through E. Captured baseline and new financial tests used synthetic fixtures.

## Production inventory

The type and factory declarations, account subtype persistence, projection admission, retained account registration, Ledger and PDF use original types and preserve portfolio occurrences, including duplicate display names. Retirement accounts have Primary or Spouse ownership. Joint retirement ownership is rejected. All rows below participate in ordinary modeled growth and funding in the admitted Basic/OFF profile, subject to authority. The income classification follows the third column.

| AccountType | Concrete class | Tax category | RMD and succession | Elective conversion |
|---|---|---|---|---|
| TRADITIONAL_IRA | TraditionalIRA | Pretax | Personal IRA group, Owner or Beneficiary | Eligible original or authorized survivor-own position subject to cutoff |
| ROLLOVER_IRA | RolloverIRA | Pretax | Personal IRA group, Owner or Beneficiary | Same IRA eligibility, distinct original product |
| SEP_IRA | SepIRA | Pretax | Personal IRA group, Owner or Beneficiary | Same IRA eligibility |
| SIMPLE_IRA | SimpleIRA | Pretax | Personal IRA group, Owner or Beneficiary | Same IRA eligibility after assumed completed two-year period |
| TRADITIONAL_401K | Traditional401K | Pretax | Per plan, bounded Owner rollover or retained Beneficiary | Eligible original plan with availability, employer-origin survivor limitation |
| TRADITIONAL_403B | Traditional403B | Pretax | Per contract, bounded Owner rollover or retained Beneficiary | Eligible original contract with availability, employer-origin survivor limitation |
| TRADITIONAL_GOVERNMENTAL_457B | TraditionalGovernmental457B | Pretax | Per governmental plan, bounded Owner rollover or retained Beneficiary | Eligible original direct rollover/conversion with availability, employer-origin survivor limitation |
| ROTH_IRA | RothIRA | Roth | No lifetime owner minimum, admitted spouse-own treatment | Eligible same-owner receiving account |
| ROTH_401K | Roth401K | Roth | No lifetime owner minimum, eligible spouse-own Roth IRA direct rollover | No elective source or destination |
| ROTH_403B | Roth403B | Roth | Same designated Roth succession, distinct original type | No elective source or destination |
| ROTH_GOVERNMENTAL_457B | RothGovernmental457B | Roth | Same designated Roth succession, governmental plans only | No elective source or destination |

The factory also represents `INHERITED_TRADITIONAL_IRA` and `INHERITED_ROTH_IRA`. General positive opening inherited positions remain outside certified admission. A modeled spouse beneficiary is a distinct, authorized capacity on the original occurrence and follows its own supported schedule. The seven TAX-SURV products comprise Brokerage, Certificate of Deposit, Money Market, Savings, Checking, Treasury Bills and Taxable Other. Brokerage is TAXABLE and the other six are CASH. Both combine in the taxable/cash aggregate category along with retained household surplus. Brokerage gains and basis retain their existing uncertainty boundaries.

## Ordinary successor access

`SpousalIraRmdMembership.permitsOrdinaryDebit` and `attributeOrdinaryDebit` now share the same current-versus-predecessor rule. The legacy test required the successor to reach 59½ by the first possible annual distribution date. It affected qualified inherited-as-owner cash authority on Traditional and Rollover IRAs and original 401(k) and 403(b) positions after their modeled Owner rollover. SEP, SIMPLE and governmental 457(b) already had ordinary access. Beneficiary distributions, Roth employer rollover and original living-owner ordinary access use their existing independent authorities.

`ApplicationController.getCurrentProjection` selects the versioned current engine for admitted deterministic desktop profiles where a younger Owner could encounter the old gate. Both ordinary spending and the trial/final tax-funding allocator then admit the authorized position. The effective payee remains the survivor and the taxable source retains its original type and occurrence. The separate elective age guard in `SurvivorIraConversionSources` continues to govern its own supported conversion path. Employer distribution availability and rollover permissions remain explicit. Compatibility and contextual analyzer execution retain predecessor behavior and their admission boundaries.

The independent younger Survivor test runs the seven pretax types under both death directions across its cases. In the survivor year with $40,000 spending, no RMD and no other funding balance, modeled single filing gives $2,977.27 federal tax and equal tax-funding debits to cents. The test derives that amount from the $16,100 deduction and 10% and 12% brackets plus tax-on-tax funding. The four legacy affected products refuse that funding under the predecessor engine. The other three can fund it under either policy.

## Aggregate financial certification

The mixed fixture includes all eleven retirement families and all seven taxable/cash products. The aggregate test seeds $10,000 in each taxable/cash product, exercises both standard strategies, and compares the full financial graph in all 50 states with state taxation disabled. The zero-growth first-year oracle starts with $1,700,400 pretax, $575,000 Roth and $70,000 taxable/cash. Mandatory debits are $72,000, giving $1,628,400 closing pretax before any later-year events. The first-year taxable distribution produces $72,000 AGI and $4,280 federal income tax in the companion tests. Across subsequent rows, ordinary cash, Medicare, RMD cash, additional tax funding and retained surplus reconcile. Annual retained balances reconcile opening balance plus growth plus deposits. Closing account balances plus retained cash reconcile to the reported investable aggregate after the established cent rounding. The earlier exploratory assertion used exact equality against the already rounded display aggregate and was corrected at the test boundary.

Further mixed cases cover both Owner and Beneficiary elections, each first-death direction, actual RMD payee and payer evidence, mandatory insufficiency and the same $475,000 shared Roth employer transfer composed of three original sources. A rollover debit and credit offset and create no taxable or household cash. Conversions are internal transfers, with the separately computed tax funded by the normal cash waterfall. Existing dedicated oracles in the bounded selector cover growth, tax brackets, Social Security, Medicare, terminal valuation and funding under low reserves. Aggregate reported investments are cent-rounded while underlying projected balances retain precision. Historical shortfall and cash tolerances retain their existing definitions.

## RMD, Roth and survivor rules

Owner RMDs use prior December 31 projected balances, cohort start age and the modeled divisor. Opening evidence distinguishes required, paid prior to projection, and remaining amounts. `OwnerRmdCalculator`, `OpeningRmdCalculator`, `EmployerPlanRmdService` and `ProjectedWithdrawalAllocator.allocateHouseholdRmds` retain the mandatory-first sequence. Within each eligible owner personal IRA pool, saved occurrence order supplies the first payer and continues sequentially if depleted. Inherited groups stay separate. Employer settlement preserves 401(k), 403(b), governmental 457(b) order and exact plan payer. Conservatively, 403(b) stays per contract. Personal IRA group calculation retains its existing rounding convention, which can differ from summing independently rounded account amounts.

Fixed and bracket-fill requests use same-owner Roth IRA destinations, actual eligible principal after mandatory settlement and actual conversion for taxable income. Original eligible sources retain order. Trial tax funding and final conversion retain shared eligibility and actual receipt classification. Beneficiary balances stay outside elective conversion, and employer-origin authority maintains its own restrictions after Owner rollover. A survivor's own RMD cutoff remains separate from inherited obligations. The governmental policy requires eligible direct rollover treatment after its separate minimum. In-plan transfers and indirect administration remain outside scope.

Traditional succession preserves applicable decedent death-year obligations, following-January treatment and effective survivor cash authority. Beneficiary and Owner retain their independent schedules. Designated Roth employer sources use `RothEmployerAccount` and `RothEmployerSuccession` for the surviving spouse's direct Roth IRA rollover irrespective of the traditional election. Qualified distributions are modeled tax-free. The model omits actual qualification verification, clocks, nonqualified earnings and early-distribution additional taxes. TAX-SURV taxable/cash V1 retains its own January 1 first-death authority chronology. Estate balances exclude duplicated accounts and apply the existing pretax heir-tax model.

## Funding, federal tax and execution boundaries

Mandatory distributions settle once and can finance expenses, healthcare, Medicare and taxes before additional household draws. Both Taxable First and Tax-Deferred First retain their ordinary strategies. Trial/final tax funding uses actual modeled taxable receipts. Pretax payments are ordinary taxable income, eligible Roth cash is modeled tax-free, and conversions increase federal AGI. The existing rules for taxable Social Security, deduction, survivor filing status, IRMAA and after-tax estate remain the calculation authorities. Ordinary accessibility supplies cash authority without overriding RMD, beneficiary authority or rollover eligibility.

Basic/OFF all-state tests use a throwing state tax collaborator and compare retained financial evidence across all 50 selections. They verify zero state tax, no state calculation evidence and identical federal financial outputs including survivor and estate evidence. State ON retains existing predecessor control and refusal boundaries, with a targeted Florida admitted history control for successor access. Expanded state-enabled and Advanced NIIT compositions remain subject to existing refusal logic. Retirement distributions affect MAGI where applicable. No NIIT-source or growth-classification change is included.

Existing contextual analysis, historical analyzer association and seeded Monte Carlo regressions inside the bounded selector retain their respective scope. New full-plan federal-only analyzer or sampled-survivorship admission is outside this certification. See the exact exclusions below.

## Frozen history, Ledger and Results PDFs

Annual Schema 18 retains the bounded 403(b) evidence, Schema 19 the earlier combined employer/Roth evidence, and Schema 20 the expanded employer product and transfer evidence. Complete envelope version 2 retains TAX-SURV V1 and still reads earlier accepted layouts. `CompleteProjectionSnapshot` records the affected ordinary-access policy as the exact terminal provenance token `owner-accessible-successors=V1`. Strict dispatch validates compatible frozen inputs, rejects unknown or malformed markers, and independently replays and compares the evidence under the selected policy. Old complete results without the marker replay through the original engine. The annual schemas require no new fields because the existing snapshots already retain actual balances, payer, recipient, taxable receipt and noncash transfer evidence.

`ProjectionPdfExportTest.resultsHandlerExportsReopenedAndSwappedFederalHistory` exercises application controller Save, Save As, fresh controller reopen, both Swap directions, Ledger and both Results View/Save PDF handler paths using the frozen selection. Its cases include predecessor and expanded families, plus Basic/OFF and admitted Florida successor access. The tests refuse altered or removed current successor policy when the evidence requires that policy, preserve the marker through reopen and keep export free of history creation. Automated handler execution neither establishes native window behavior nor confirms OS viewer integration.

## Modeling Policy Documentation Impact

The [canonical modeling policy](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) now records the original retirement taxonomy, tax categories, governmental-only scope, SIMPLE period, qualified Roth assumptions, Owner-Accessible model, mandatory order, succession and history policy. [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) separates automated certification, user-reported native acceptance, supported and refused profiles, frozen history and deferred capabilities. The [backlog](docs/backlog.md) marks the implemented and native-accepted B1 and B2/B3 milestones and the outstanding targeted retest. The Account Distribution Order Aggregate Materiality Assessment follows retirement integration, the Basic state estimator and federal NIIT. Any priority controls depend on measured aggregate impact. Taxable investment income and aggregate cost basis retain existing deferment and dependencies.

## Known limits and unsupported scenarios

Fully pretax traditional balances and qualified Roth distributions are planning assumptions. The model excludes mixed basis, nongovernmental 457(b) and 457(f), actuarial or special-table obligations outside admission, real plan withdrawals/rollover eligibility verification, first-period SIMPLE rules, third-party succession, general opening inherited schedules and retained inherited Roth employer schedules. Early-distribution additional taxes are outside scope. Current balances are planning results, including estimated heir tax and known brokerage uncertainty. A change to source priority is outside scope.

## Source and test cross-reference

| Surface | Production authority and test evidence |
|---|---|
| Registration and admission | `AccountType`, `Account`, `AccountFactory`, `FederalRetirementDecision`, `RetainedProjectionSnapshot`. Codec and projection tests exercise distinct source and destination types, per-occurrence amounts and admission. |
| IRA and employer RMD | `ProjectedWithdrawalAllocator.allocateHouseholdRmds`, `FederalOnlyExecutionTest.allFourOwnerIraProductsShareTheSameObligationAndActualDebit`, `contractSuccessionKeepsPerContractRmdsAcrossAllStates`, `governmental457bRmdRunsAfterOtherEmployerFamiliesWithoutReorderingPositions`. |
| Mandatory-first conversion and funding | `RothConversionEligibilityPolicy`, `SurvivorIraConversionSources`, `FederalOnlyExecutionTest.governmental457bRmdHasPriorityOverConversionAndNeedsItsOwnAvailableBalance`, `sixFamilyBracketFillPricesOnlyEligibleTraditionalConversion`, `sixFamilyLowReservesSettleSpendingPremiumsAndTaxFeedback`. |
| Aggregate balances and authority | `FederalOnlyExecutionTest.mixedCategoriesConserveCashAndAssetsAcrossStates`, `expandedEmployerMixKeepsMandatoryFamiliesAndRothTransfersAcrossStates`, `currentOwnerAccessFundsSpendingAndTaxesWhileLegacyRemainsReproducible`, `taxableCashSurvivorAuthorityUsesOriginalOccurrenceInAllStates`. |
| History and reporting | `CompleteProjectionSnapshot.restoreProjection`, `RetainedProjectionCodecTest`, `ProjectionPdfExportTest.resultsHandlerExportsReopenedAndSwappedFederalHistory`. |

FED-RET-D changed `ProjectionEngine.java`, `SpousalIraRmdPolicy.java`, `SpousalIraRmdMembership.java`, `ApplicationController.java`, `CompleteProjectionSnapshot.java`, and `AccountProjectionLedgerView.java`, plus `FederalOnlyExecutionTest.java` and `ProjectionPdfExportTest.java`. This report and the three updated documentation files complete the phase-specific inventory. The full repository-relative cumulative list below includes the predecessor changes.

## Targeted native Windows acceptance

1. Use synthetic Basic/OFF plans. Check an original retirement owner younger than 59½ can fund ordinary spending and verify taxable characterization.
2. Set first death in each direction in two scenarios. Set the survivor under 59½ in the first successor year and select Owner. Verify legacy Traditional and Rollover IRA, 401(k) and 403(b) origin cash for ordinary spending and tax funding.
3. Repeat with SEP, SIMPLE and Traditional Governmental 457(b). Check existing cash availability, separate governmental minimum, and original product attribution.
4. Select Beneficiary. Confirm separate RMD group/schedule, correct payee and preserved ordinary authority. Attempt a survivor conversion where restricted and compare a permitted survivor-own conversion. Verify age, inheritance and RMD cutoff rules remain distinct.
5. Check household withdrawals, taxable distributions, conversions, retained cash, closing tax categories and estate. Select another residence with state/local taxes OFF and compare federal outcomes.
6. Reopen a predecessor projection with the original ordinary-access rule. Run a new affected Owner projection and Save As. Close and reopen. Swap both ways and confirm old and new results retain their own evidence and balances.
7. Open the selected historical Ledger and use Results View PDF and Results Save PDF for each selection. Verify the successor policy disclosure, frozen owner/payee evidence and zero extra history from export.

Once the user accepts the native correction, revalidate the exact inventory, then await separate checkpoint authorization. The next authorized development phase would be the Basic state income-tax estimator after the checkpoint gate.
## Automated verification

IntelliJ bundled Maven 3.9.9 ran offline using the workspace-local `.codex-m2/repository` with Eclipse Temurin 25.0.4.1. The focused selector was `FederalOnlyExecutionTest,ProjectionPdfExportTest,RetainedProjectionCodecTest`. The final focused execution passed 271 tests with zero skipped, failures or errors and Maven exit 0. An earlier compile attempt found a test helper variable leaking into an unrelated test and exited 1. The next run executed 271 tests and exited 1 on two assertions comparing higher-precision account sums directly to the cent-rounded display total. Both test defects were corrected and the final focused run repeated.

The bounded selector uses the established literal contents of `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The new run passed 6,332 tests, with 35 skipped, zero failures and zero errors across 6,367 tests. Maven exited 0 after 10 minutes 53 seconds. B2/B3's 6,321 passed and 35 skipped are predecessor evidence.

Preserved exclusions are `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest`, and `MonteCarloExpenseGeneratorTest`.

`git diff --check` exited 0. Git reported normal Windows line-ending conversion notices. All 11 untracked paths passed checks for trailing horizontal whitespace, extra terminal blank lines and final line termination. The documented PowerShell blocks passed static parsing and the proposed array matched the exact live candidate path set.

## Final status and approval gate

Automated certification, documentation and checkpoint preparation passed. Targeted native Windows acceptance remains open. Final local `main` and `origin/main` remain at the preflight commit. The index is empty. There are 46 tracked modifications and 11 untracked files, including the excluded local AGENTS.md edit among the tracked changes. Staging, commit, tag creation and push await targeted native acceptance and separate authorization. No state estimator, NIIT, or account-priority implementation began.

## Privacy and exact cumulative checkpoint inventory

The staged index was empty. The inventory below includes all cumulative FED-RET work and the three reconciled documentation files. The candidate set consists of Java source/test and Markdown only. Review covered tracked additions and untracked contents for credentials, tokens, personal financial data and identifiers, plan payloads, private document paths, local settings and generated artifacts. Test balances are synthetic. Public IRS PDF links and workspace-related development paths in predecessor reports are acceptable. No plan documents were opened. Ignored `target/` and `.codex-m2/` output stays outside the explicit inventory.

AGENTS.md is the only excluded dirty path. Its complete live diff is one insertion hunk at `@@ -412,3 +412,58 @@` with 55 added lines and zero deletions. It adds the Mandatory Reuse-First Financial Architecture Policy, lifecycle/PDF verification requirements, and Financial Account Withdrawal Accessibility. The access guidance informs this phase and the remainder governs broader work. Preserve the whole user-owned file and require separate approval to include any portion. The full local diff is available with `git diff -- AGENTS.md`.

The following 56-path array is the proposed checkpoint set. It is also the exact cumulative change inventory for this initiative.

```powershell
$fedRetPaths = @(
    'docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md'
    'docs/backlog.md'
    'docs/DOC-1-POLICY-RECONCILIATION-REPORT.md'
    'PHASE-FED-RET-A-RETIREMENT-ACCOUNT-EXPANSION-AND-FEDERAL-CERTIFICATION-ARCHITECTURE.md'
    'PHASE-FED-RET-B1-RMD-WITHDRAWAL-ORDER-AUDIT.md'
    'PHASE-FED-RET-B1-SEP-SIMPLE-IRA-IMPLEMENTATION-AND-CERTIFICATION.md'
    'PHASE-FED-RET-B2B3-THREE-EMPLOYER-ACCOUNT-INTEGRATION-AND-CERTIFICATION.md'
    'PHASE-FED-RET-D-COMBINED-RETIREMENT-CERTIFICATION-AND-CLOSEOUT.md'
    'src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java'
    'src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/Account.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountFactory.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountPortfolio.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/Roth401K.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/Roth403B.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/RothEmployerAccount.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/RothGovernmental457B.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/SepIRA.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/SimpleIRA.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverAuthorization.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkage.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/financial/TraditionalGovernmental457B.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/model/AccountType.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedWithdrawalAllocator.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccession.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalRothOpeningTransfer.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipDisposition.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipResolver.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/Spousal401kRollover.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/Beneficiary401kRmd.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/EmployerPlanRmdService.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/OpeningRmdCalculator.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/OwnerRmdCalculator.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/OwnerRmdResult.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/RmdAccountCategory.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdMembership.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionDestinationService.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionEligibilityPolicy.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/dialogs/AccountDialog.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/dialogs/OpeningRmdDialog.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/AccountsView.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/ProductionExhaustiveInterningTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/roth/EmployerRothAvailabilityTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/roth/RothConversionEligibilityPolicyTest.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/roth/RothEligibilityExecutionTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java'
)
```

## Prepared Git synchronization workflow

Run only after successful targeted native acceptance and separate checkpoint authorization. Run from the IntelliJ terminal at the repository root. Take each block in sequence and stop on failed checks. Preserve the prior checkpoint tag and the local AGENTS.md edits.

```powershell
$baseline = '8ac7d28697ae9770433ce3aa4ada86bbb37eeb58'
$tagRef = 'refs/tags/fed-ret-v1-certified'
$peeled = "$tagRef^{}"
$originUrl = 'https://github.com/javafan1/retirement-planner.git'
if ((git branch --show-current) -cne 'main' -or
    (git rev-parse HEAD) -cne $baseline -or
    (git rev-parse --abbrev-ref '@{upstream}') -cne 'origin/main' -or
    (git rev-parse '@{upstream}') -cne $baseline -or
    (git remote get-url origin) -cne $originUrl -or
    (git remote get-url --push origin) -cne $originUrl) {
    throw 'Git baseline or origin mismatch.'
}
git remote -v
git status --short --branch
git diff --name-status
git ls-files --others --exclude-standard
if (@(git diff --cached --name-only).Count) { throw 'Expected an empty index.' }
git diff --check
if ($LASTEXITCODE -ne 0) { throw 'Working-tree whitespace validation failed.' }

git show-ref --exists $tagRef
if ($LASTEXITCODE -ne 2) { throw 'Expected absent local checkpoint tag.' }
$remote = @(git ls-remote origin refs/heads/main $tagRef $peeled)
if ($LASTEXITCODE -ne 0 -or $remote.Count -ne 1 -or
    $remote[0] -cne "$baseline`trefs/heads/main") {
    throw 'Remote baseline or checkpoint tag check failed.'
}
$pending = @(@(git diff --name-only HEAD) + @(git ls-files --others --exclude-standard) |
    Sort-Object -Unique)
$expected = @($fedRetPaths | Sort-Object -Unique)
$expectedWorktree = @($expected + 'AGENTS.md' | Sort-Object -Unique)
if (Compare-Object $expectedWorktree $pending -CaseSensitive) { throw 'Working-tree inventory changed.' }

git add -- @fedRetPaths
if ($LASTEXITCODE -ne 0) { throw 'Git staging failed. Inspect the index.' }
$actual = @(git diff --cached --name-only | Sort-Object -Unique)
if (Compare-Object $expected $actual -CaseSensitive) { throw 'Staged inventory mismatch.' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Staged whitespace validation failed.' }
git diff --cached --stat
git diff --cached --name-status
git diff --cached --numstat
git diff --cached --no-ext-diff
```

Review the full staged contents and confirm privacy and inventory before the commit. If sandbox protection blocks Git metadata updates, request authorization for the required execution. Preserve Git configuration, permissions and locks.

```powershell
git commit -m 'Certify expanded federal retirement account support'
if ($LASTEXITCODE -ne 0) { throw 'Commit failed.' }
$commit = git rev-parse HEAD
$committed = @(git diff-tree --no-commit-id --name-only -r HEAD | Sort-Object -Unique)
if ((git rev-parse 'HEAD^') -cne $baseline -or
    (Compare-Object $expected $committed -CaseSensitive) -or
    (git status --porcelain=v1 --untracked-files=all) -cne ' M AGENTS.md') {
    throw 'Commit inventory, parent, or working tree differs from expectation.'
}
git log -1 --format='%H %s'
git status --short --branch

git show-ref --exists $tagRef
if ($LASTEXITCODE -ne 2) { throw 'Expected absent local checkpoint tag.' }
$remoteTag = @(git ls-remote origin $tagRef $peeled)
if ($LASTEXITCODE -ne 0 -or $remoteTag.Count) { throw 'Remote checkpoint tag check failed.' }
git tag -a fed-ret-v1-certified -m 'FED-RET-A through D: Expanded retirement account integration and federal certification'
if ($LASTEXITCODE -ne 0 -or (git cat-file -t $tagRef) -cne 'tag' -or
    (git rev-parse $peeled) -cne $commit) { throw 'Annotated tag verification failed.' }

$remote = @(git ls-remote origin refs/heads/main $tagRef $peeled)
if ($LASTEXITCODE -ne 0 -or $remote.Count -ne 1 -or
    $remote[0] -cne "$baseline`trefs/heads/main" -or
    (git remote get-url --push origin) -cne $originUrl) {
    throw 'Remote identity, baseline or checkpoint tag changed before push.'
}
git push origin main
if ($LASTEXITCODE -ne 0) { throw 'Branch push failed. Inspect local and remote refs.' }
git push origin refs/tags/fed-ret-v1-certified
if ($LASTEXITCODE -ne 0) { throw 'Tag push failed. Inspect local and remote refs.' }

git fetch origin main
if ($LASTEXITCODE -ne 0) { throw 'Remote verification fetch failed.' }
if ((git rev-parse HEAD) -cne $commit -or
    (git rev-parse refs/remotes/origin/main) -cne $commit -or
    (git rev-parse $peeled) -cne $commit) { throw 'Local and tracking ref verification failed.' }
$remote = @(git ls-remote origin refs/heads/main $tagRef $peeled)
if ($LASTEXITCODE -ne 0 -or $remote.Count -ne 3 -or
    $remote -cnotcontains "$commit`trefs/heads/main" -or
    $remote -cnotcontains "$(git rev-parse $tagRef)`t$tagRef" -or
    $remote -cnotcontains "$commit`t$peeled") {
    throw 'Remote branch or annotated tag verification failed.'
}
git status --short --branch
git log -1 --format='%H %s'
```
