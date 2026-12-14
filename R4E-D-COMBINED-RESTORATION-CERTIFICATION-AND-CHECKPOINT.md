# R4E-D combined restoration certification and checkpoint

**14 December 2026 · Bounded restoration certification**

The owner accepted R4E-C on native Windows and explicitly approved UI-MODE-A. This checkpoint covers the tested federal restoration, the Planning Mode & State Taxes workspace, historical and reporting controls, and the CALC-COMPAT-A admission audit. It leaves broader federal, state, NIIT and analyzer integration open. R4E-D adds documentation and certification only. All production and test changes in this commit came from the accepted preceding phases.

## Starting repository and provenance

| Item | Verified at entry |
| --- | --- |
| Branch and upstream | `main` tracking `origin/main` |
| HEAD, local main, origin/main and live GitHub main | `125032f53fb610534dd4589a20d548fc5a7ed3d4` |
| R4D comparison | Local and live `aledrix-restore-r4d-certified` annotated object `8cd9f5f654a18879af669c1ee3083340034f7769`, peeled to that commit |
| Origin fetch and push | [javafan1/retirement-planner](https://github.com/javafan1/retirement-planner.git) |
| Reference check | Remote branch fetch without tag updates. Zero commits ahead or behind. All 17 existing certification tag references matched. The proposed tag was absent locally and remotely. |
| Worktree | 31 tracked modifications and 40 untracked files. Empty index. No active operation. |

The R4D protected manifest matched all 22 original paths. The four R4E prerequisite reports and the R4E-B report matched the prior integrity record. Of 20 R4E-B implementation and documentation hashes, 17 remained identical. R4E-C superseded the modeling policy, `CompleteProjectionSnapshot` and `ProjectionEngine`. All seven R4E-C final hashes matched. All 51 pre-UI hashes matched, as did the 67 pre-audit hashes. The three audit documents and an office lock file account for the four subsequent paths. The audit's original manifest records working-copy bytes before documentation updates and Git line-ending normalization.

The earlier stop reports, pending acceptance labels and phase proposals are historical evidence. The acceptance and development sequence here supersede earlier status and scheduling notes. No new financial architecture or modeling rule is approved here.

## Owner-operated native Windows acceptance

**22 passed, 0 failed, 0 pending.** The owner initially recorded failures for 11 and 12, then confirmed that both Michigan Detailed State Calculations projections refused succession. Preserving these existing refusals is the expected result. This record makes no assertion about observed warning wording or screenshots.

| # | Owner check | Result |
| --- | --- | --- |
| 1 | Michigan federal-only Owner and Beneficiary succession | PASS |
| 2 | All 18 accounts, Owner | PASS |
| 3 | All 18 accounts, Beneficiary | PASS |
| 4 | Pre-RBD survivor RMD commencement | PASS |
| 5 | Survivor Roth conversion cutoff | PASS |
| 6 | Brokerage spending and tax funding | PASS |
| 7 | Genuine $218.88 NIIT | PASS |
| 8 | Basic/OFF all-18 portfolio | PASS |
| 9 | Basic California estimator | PASS |
| 10 | Advanced Arizona detailed calculations | PASS |
| 11 | Michigan Detailed Owner expected refusal | PASS |
| 12 | Michigan Detailed Beneficiary expected refusal | PASS |
| 13 | Save As | PASS |
| 14 | Close and reopen | PASS |
| 15 | Account Projection Ledger | PASS |
| 16 | Results Summary | PASS |
| 17 | Save Owner as Baseline | PASS |
| 18 | Recalculate Beneficiary | PASS |
| 19 | History Swap to Owner | PASS |
| 20 | History Swap to Beneficiary | PASS |
| 21 | View PDF | PASS |
| 22 | Save PDF | PASS |

The owner separately accepted [UI-MODE-A](UI-MODE-A-PLANNING-MODE-AND-STATE-TAXES-WORKSPACE.md). This is explicit approval of the workspace. No additional manually operated checklist is inferred.

## Financial and historical evidence

The values below are assertions and recorded observations for synthetic fixtures. They describe Aledrix execution under the tested assumptions. They do not establish general statutory correctness.

- **Product coverage.** `MixedFederalRestorationTest` requires a positive balance for every original product. The 20 occurrences cover Traditional, Rollover, SEP and SIMPLE IRAs, Traditional 401(k), 403(b) and governmental 457(b), Roth IRA, Roth 401(k), Roth 403(b) and governmental Roth 457(b), Brokerage, Checking, Savings, Certificate of Deposit, Money Market, Treasury Bills and Taxable Other. Opening inherited IRA products are outside this count.
- **Succession.** Both death directions crossed with Traditional Owner and Beneficiary elections retain the 2040 $72,000 RMD and AGI, $4,280 federal tax, and closing pretax, Roth and taxable/cash totals of $1,628,400, $575,000 and $70,000. Three applicable designated Roth transfers total $475,000 to the survivor in 2041. The 5% growth check credits retained growth of $3,264.26 once. With state taxes OFF the residence sweep preserves the federal results.
- **Minimums and conversions.** The ordinary and successor tests cover death-year attribution, employer and IRA minimums, and pre-RBD commencement. Owner starts at $15,000 in 2037 and Beneficiary at $15,000 in 2035. The cutoff case has a $50,000 RMD and no conversion. The funded survivor case retains the earlier $40,000 RMD, $20,000 conversion, $60,000 MAGI and $2,840 federal tax.
- **Funding and ownership.** The funded case uses joint Brokerage under effective spouse ownership for $12,434.80 of spending and $2,840 of taxes, leaving $84,725.20. `TaxableCashSurvivorshipTest` and bounded projection tests cover ownership, cash principal, retained growth and unknown Brokerage gain. Economic growth does not itself supply recognized investment income here.
- **Genuine bounded NIIT.** A separate admitted annuity fixture provides $5,760 recognized net investment income and $300,000 joint MAGI. The modeled excess exceeds $5,760, so 3.8% of $5,760 produces **$218.88**. Federal tax of $49,686.88 is funded from Brokerage. The source tests distinguish recognized amounts, limited-scope zero and inconsistent evidence. No gain, basis or annual distribution is inferred for omitted sources. This fixture does not establish positive NIIT combined with every succession profile.
- **State and independent controls.** Basic/OFF preserves $72,000 RMD and $4,280 tax with NIIT omitted. The reviewed California 4% estimate gives $1,800.95 state tax. Detailed Arizona gives $5,020 federal and $1,097.50 state tax. Both Michigan succession elections retain the 2033 state-enabled refusal and no accepted snapshot, while OFF retains the V5 federal control. Independent controller and persistence tests retain supported behavior and all six stored policy choices. A fresh independent desktop calculation remains open work.

### Frozen history and reporting

[R4E-B](PHASE-R4E-B-BOUNDED-NIIT-AUTHORITY-AND-TAXABLE-ACCOUNT-RESTORATION.md) introduced complete envelope V9 with frozen rules, recognized-source scope and input digest. [R4E-C](R4E-C-MIXED-ACCOUNT-COEXISTENCE-AND-SPOUSAL-RMD-RESTORATION.md) reused it for eligible mixed federal portfolios with the existing annual schemas. The funded and all-product examples use schemas 16 and 20 respectively. Earlier strict and omitted-NIIT histories retain their authorities.

`BoundedNiitHistoryTest` and `MixedFederalRestorationTest.mixedHistoryPreservesAuthorityLedgerAndBothSwaps` exercise production Save, Save As, close/reopen, Current and Baseline, and Swap to Owner and back to Beneficiary. The mixed test checks identity, source plan, copy ownership, inputs, digest, provenance, annual graph, summary and effective RMD payee. `MixedFederalHistoryValidationTest` checks equivalent JSON and rejects altered digest, version, scope, amount or payee. Ledger, snapshot persistence and Results PDF tests supplement those paths.

Prior R4E-C desktop logs show matching accepted IDs and annual hashes for funded Owner and both all-18 elections on calculation and fresh-JVM reopen. Both all-18 histories also replayed with live rules hidden. Results View PDF and Save PDF used the production actions with test adapters. The owner-operated checks above cover the native workflows separately.

### UI isolation

The pre-UI hash comparison and file review place UI-MODE-A changes in settings, navigation, forms, styling and tests. The shared draft preserves unchanged Social Security dates and protects independent elections. The original settings preference remains distinct from persisted plan choices. UI-MODE-A changed no projection formula, financial admission rule, calculation authority, schema or historical replay. The earlier UI comparison recorded 12 successful preference, Cancel, Apply and file round trips, including all six independent options. Its financial comparisons used frozen inputs and annual evidence. The fresh tests below include the relocated controls, desktop provenance, independent policy persistence and prior numerical assertions.

## Automated regression evidence

IntelliJ bundled Maven 3.9.9 ran offline with Temurin 25.0.4.1 and the project-local cache. The focused and bounded populations overlap and must not be added. The two latest prior logs, UI-MODE-A final and CALC-COMPAT-A, agree class by class.

| Run | Classes | Total | Passed | Skipped | Failures | Errors |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| R4D bounded | 691 | 6,775 | 6,740 | 35 | 0 | 0 |
| R4E-B bounded | 694 | 6,788 | 6,753 | 35 | 0 | 0 |
| R4E-C bounded | 696 | 6,805 | 6,770 | 35 | 0 | 0 |
| UI-MODE-A final and CALC-COMPAT-A bounded, each | 697 | 6,814 | 6,779 | 35 | 0 | 0 |
| R4E-D focused | 48 | 884 | 884 | 0 | 0 | 0 |
| R4E-D bounded | 697 | 6,814 | 6,779 | 35 | 0 | 0 |

The R4D-to-candidate increase is 13 bounded NIIT tests, 17 mixed restoration and history tests, and 9 Planning Mode tests. No predecessor class lost tests or changed its skip count. Both R4E-D Maven runs exited 0. All 697 class totals, failures, errors and approved skip counts matched the latest baseline in both directions. The selector digest was unchanged and `git diff --check` passed.

**Unfiltered status remains failing in the last recorded run.** R4E-C recorded 6,954 total, 6,906 passed, 46 skipped, 2 failures and 0 errors. The two `StateTaxPerformanceAuditTest` assertions were `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. Both reproduced on the archived R4D sources, with no differences across the 24 compared workload fingerprints. R4E-D did not rerun the unfiltered suite or change its benchmarks, oracles or selector. The bounded result cannot establish an unfiltered pass.

### Reproduction from the repository root

The certified selector in `target/r2a4-suite-selector.txt` has SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The literal below preserves it even when Maven clean has removed local evidence. Append one CRLF when checking the original ASCII file hash. Use a populated project-local Maven cache for offline execution.

~~~powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = "-Dmaven.repo.local=$PWD\.codex-m2\repository"
$focused = 'AccountProjectionLedgerTest,AlabamaProjectionAcceptanceTest,ApplicationSettingsUiTest,ArizonaBrokerageProjectionRegressionTest,ArizonaProjectionAcceptanceTest,ArkansasProjectionFailureUiTest,AssumptionsLayoutTest,AssumptionsMainWindowTest,AssumptionsViewTest,AssumptionsWizardStepTest,BasicEstimatedLiveProjectionTest,BasicEstimatedTaxFundingCoverTest,BasicStateTaxEstimatorPaneTest,BasicStateTaxReferencePaneTest,BoundedNiitHistoryTest,BoundedNiitProjectionTest,BoundedNiitSourceTest,CalculationModeUiTest,ConditionalBenefitUiFinancialTest,FederalOnlyExecutionTest,FederalTaxCalculatorTest,FrozenNiitRulesTest,GeorgiaProjectionAcceptanceTest,IndependentTaxPolicyPersistenceTest,IndependentTaxProjectionTest,KentuckyProjectionAcceptanceTest,MainWindowViewNavigationTest,MississippiProjectionAcceptanceTest,MixedFederalHistoryValidationTest,MixedFederalRestorationTest,NetInvestmentIncomeTaxCalculatorTest,NonqualifiedAnnuityFinancialTest,NorthCarolinaProjectionAcceptanceTest,OklahomaProjectionAcceptanceTest,PlanningModeViewTest,ProjectionPdfExportTest,ProjectionSnapshotPersistenceTest,RothConversionBracketFillCalculatorTest,SpousalBeneficiaryIraRmdExecutionTest,SpousalIraDeathYearExecutionTest,SpousalIraRmdExecutionTest,SpousalProjectionDesktopProvenanceTest,StateTaxFundingFeedbackTest,StateTaxWizardIntegrationTest,SurvivorIraRothExecutionTest,TaxableCashSurvivorshipTest,TaxFundingCalculatorTest,VirginiaProjectionAcceptanceTest'
$bounded = '*,!*BenchmarkTest,!*PerformanceTest,!*PerformanceAuditTest,!*Capacity*Test,!LongevityWeightedProductionDistributionTest,!LongevityIntegratedCharacterizationTest,!LongevityEquivalenceValidationTest,!LongevityEquivalencePrefixCharacterizationTest,!LongevityWeightedPrefixEquivalenceTest,!LongevityWeightedIntegratedStrategyComparisonTest,!ArkansasLongevityValidationTest,!MonteCarloMortalityDistributionTest,!NoIncomeTaxIntegratedAnalysisTest,!SinglePersonMortalityAnalysisTest,!AnalysisSnapshotMeasurementTest,!MonteCarloExpenseGeneratorTest'
& $maven -o $repo "-Dtest=$focused" test
if ($LASTEXITCODE) { throw 'Focused regression failed.' }
& $maven -o $repo "-Dtest=$bounded" test
if ($LASTEXITCODE) { throw 'Bounded regression failed.' }
git diff --check
~~~

## CALC-COMPAT-A admission evidence

The [technical audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md), [compatibility matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md) and [scenario register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) form a single comparison record. R4E-D checked the saved paired execution evidence without rerunning the entire probe. The CSV has 48 columns, 3,051 unique IDs and fingerprints, and no empty fields. All 3,083 attempts per build pair by fingerprint, including 32 aliases. Both Markdown route tables, the 25 family totals and 680 profile cells reconcile to the underlying observations.

| Distinct outcome | Count | Meaning |
| --- | ---: | --- |
| Calculated | 1,489 | 13 consistent with fixture evidence and 1,476 with execution evidence only |
| Current-scope refusal | 1,554 | Includes temporary blockers and other documented boundaries |
| Execution error | 8 | Inherited IRMAA filing-status cases requiring triage |

All 1,354 R4D successes retained their observed authority, schema, ledger and annual values, excluding the new bounded descriptor. The 135 additional admissions all used Advanced/OFF (L03) through V9. The 1,562 other inputs retained their diagnostic or structured refusal. The comparison found zero confirmed and zero suspected admission regressions. This audit establishes executable coverage for these inputs. It does not certify the financial correctness of 3,051 scenarios.

The audit retains construction, identity, dispatch, grouping and comparison instructions. R4E-D repaired the displayed Maven paths and clarified audit-time acceptance labels. The CSV measurements are unchanged. Disposable helpers and raw JSONL are excluded. Exact automation of a fresh full sweep after cleaning requires recreating the driver from the recorded method.

## Acceptance fixture regeneration

The 11 disposable `target/r4ec/acceptance/<name>/input.json` files originated from permanent test builders. The original writer under `target/` is disposable. R4E-D ran the recipe below in a separate folder and compared every parsed document to the original with generated UUIDs mapped by first occurrence, preserving repeated references. All 11 matched. Fresh UUIDs, later accepted result IDs, local settings and generated PDFs are not reproducible byte identities.

Run the Maven tests above first. From the repository root, use PowerShell and Java 25. Choose a new output folder for every run. Use the named inputs with the R4E-C native checklist. For Basic/OFF, switch a copy of all18-owner to Basic with state taxes OFF. For Michigan, keep the residence fixed and exercise both preference positions. Save the Owner baseline before recalculating Beneficiary. The application preference is separate from the file.

~~~powershell
$out = 'target/r4ed/regenerated'
if (Test-Path -LiteralPath $out) { throw 'Choose a fresh output directory.' }
New-Item -ItemType Directory -Path $out | Out-Null
$xml = 'target/surefire-reports/TEST-com.daviddunn.retirementplanner.domain.projection.MixedFederalRestorationTest.xml'
$cp = ([xml](Get-Content -Raw $xml)).testsuite.properties.property |
    Where-Object name -eq 'java.class.path' | Select-Object -ExpandProperty value
if (!$cp) { throw 'Run the focused Maven tests first.' }
@'
import java.nio.file.*;
import com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.BoundedNiitProjectionTest;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import static com.daviddunn.retirementplanner.domain.projection.MixedFederalRestorationTest.*;

class Inputs {
    static Path root;
    static void save(String name, RetirementPlan plan) throws Exception {
        var dir = Files.createDirectory(root.resolve(name));
        new JsonRetirementPlanRepository().save(plan, dir.resolve("input.json"));
    }
    public static void main(String[] args) throws Exception {
        root = Path.of(args[0]);
        save("funded-owner", fundedSurvivor());
        for (boolean ben : new boolean[]{false, true}) {
            var suffix = ben ? "beneficiary" : "owner";
            save("all18-" + suffix, mixed(true, ben));
            save("pre-rbd-" + suffix, preRbd(ben));
            save("michigan-reported-" + suffix, reportedMichigan(ben));
        }
        save("conversion-cutoff", cutoff());
        save("positive-niit", BoundedNiitProjectionTest.positiveNiitFixture());
        save("basic-estimator", BasicEstimatedLiveProjectionTest.plan());
        var az = BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "0", true);
        az.setPlanningAssumptions(az.getPlanningAssumptions()
            .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.AZ)));
        save("advanced-arizona", az);
    }
}
'@ | Set-Content -Encoding Ascii "$out/Inputs.java"
java -cp "$cp" "$out/Inputs.java" $out
if ($LASTEXITCODE) { throw 'Fixture generation failed.' }
~~~

## Remaining work and certification boundary

These are unresolved development or verification items. Preserving a current refusal does not approve it as a permanent product exclusion.

| Area | Open work |
| --- | --- |
| Tax configuration | Independent NIIT ON/OFF user control and fresh desktop projection dispatch for independent policies. |
| Federal compatibility | Remaining ordinary federal retirement gaps, generic pension NIIT classification, conditional income alone and with succession, certain older birth cohorts, review of standalone Roth succession restrictions and retained-only investment growth admission coupling. |
| Basic estimator | Married households, Social Security, Roth conversions and additional account products. |
| Detailed and state-enabled routes | Retirement succession integration, Brokerage and NIIT restrictions, and Arkansas controlled calculation limitations. |
| Execution and verification | Triage the eight inherited IRMAA filing-status errors and the two pre-existing unfiltered benchmark assertions. |
| Analyzers | Shared infrastructure, Social Security and Monte Carlo restoration. |
| Investment modeling | Aggregate cost basis, annual investment income and reinvestment, expanded NIIT sources and classifications. |

Comprehensive insurance product modeling remains outside approved Aledrix product scope. The existing owner-accessible account assumption does not establish legal access or penalty-free distributions. Real plan restrictions and early distribution penalties remain outside the modeled calculations.

### Roadmap and development policy

The [authoritative roadmap](docs/Roadmap.md#dependency-order-after-r4e-d) prioritizes independent NIIT ON/OFF configuration. The approved dependency order is TAX-CONFIG-A → TAX-CONFIG-B → FED-COMPAT → NIIT-RESTORE → EST-RESTORE → STATE-RESTORE → ANALYZER-CORE → SS-RESTORE → MC-RESTORE → BASIS → INVEST-INCOME → NIIT-COMPLETE → EXPANSION. Architecture and internal phase boundaries remain subject to owner approval after the relevant design audits. TAX-CONFIG-A has not begun.

[Mandatory financial scope management](AGENTS.md#mandatory-financial-scope-management) requires explicit evaluation of household, death, ownership, account, RMD, conversion, succession, pension, conditional income, funding, route, state, NIIT, analyzer, persistence, reporting and replay coverage. Document the reason, affected users, former behavior, dependencies, restoration phase and completion or certification impact of each material exclusion. Obtain explicit approval before narrowing scope. Keep incremental checkpoints, bounded certification and full completion distinct.

## Exact proposed staging inventory

The 50 paths below comprise 36 implementation, resource and test files and 14 documentation, policy and audit files. The four prerequisite R4E reports document the original stop and the evidence behind R4E-B. They are included for traceability. Only the new scope-management section of `AGENTS.md` belongs in the index.

### R4E-B implementation and tests (16)

~~~text
src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
src/main/java/com/daviddunn/retirementplanner/domain/benefit/NonqualifiedAnnuityAdmission.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/BoundedNiitAuthority.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/FederalTaxCalculation.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/FederalTaxCalculator.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/NetInvestmentIncomeTaxCalculation.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/NetInvestmentIncomeTaxCalculator.java
src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java
src/main/java/com/daviddunn/retirementplanner/persistence/AnalysisSnapshotCodec.java
src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java
src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/BoundedNiitProjectionTest.java
src/test/java/com/daviddunn/retirementplanner/domain/tax/BoundedNiitSourceTest.java
src/test/java/com/daviddunn/retirementplanner/persistence/BoundedNiitHistoryTest.java
~~~

### Shared R4E-B and R4E-C implementation (2)

~~~text
src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
~~~

### R4E-C implementation and tests (3)

~~~text
src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/MixedFederalRestorationTest.java
src/test/java/com/daviddunn/retirementplanner/persistence/MixedFederalHistoryValidationTest.java
~~~

### UI-MODE-A implementation and tests (15)

~~~text
src/main/java/com/daviddunn/retirementplanner/application/settings/ApplicationSettingsService.java
src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
src/main/java/com/daviddunn/retirementplanner/ui/settings/ApplicationSettingsDialog.java
src/main/java/com/daviddunn/retirementplanner/ui/views/AssumptionsView.java
src/main/java/com/daviddunn/retirementplanner/ui/views/PlanningModeView.java
src/main/resources/css/assumptions.css
src/test/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionFailureUiTest.java
src/test/java/com/daviddunn/retirementplanner/ui/MainWindowViewNavigationTest.java
src/test/java/com/daviddunn/retirementplanner/ui/settings/ApplicationSettingsUiTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/AssumptionsLayoutTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/AssumptionsViewTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/BasicStateTaxEstimatorPaneTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/CalculationModeUiTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/PlanningModeViewTest.java
src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java
~~~

### CALC-COMPAT-A permanent audit (3)

~~~text
ALEDRIX-CALCULATION-ADMISSION-AUDIT.md
ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv
ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md
~~~

### R4E prerequisite evidence and implementation reports (7)

~~~text
PHASE-ALEDRIX-RESTORE-R4E-ADVANCED-FEDERAL-MIXED-ACCOUNT-PORTFOLIO-INTEGRATION.md
R4E-A-INVESTMENT-INCOME-NIIT-ARCHITECTURAL-AUDIT.md
R4E-A1-BASIC-INVESTMENT-GROWTH-TAXATION-VERIFICATION.md
R4E-A2-HISTORICAL-BROKERAGE-NIIT-COEXISTENCE-REGRESSION-AUDIT.md
PHASE-R4E-B-BOUNDED-NIIT-AUTHORITY-AND-TAXABLE-ACCOUNT-RESTORATION.md
R4E-C-MIXED-ACCOUNT-COEXISTENCE-AND-SPOUSAL-RMD-RESTORATION.md
UI-MODE-A-PLANNING-MODE-AND-STATE-TAXES-WORKSPACE.md
~~~

### Modeling documentation, roadmap, development policy and certification (4)

~~~text
AGENTS.md
docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md
docs/Roadmap.md
R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md
~~~

## Protected and excluded work

The original `AGENTS.md` contains an unstaged owner addition covering reuse-first architecture, withdrawal accessibility and Git operations. Its pre-R4E-D SHA-256 is `4FB50BC024456A696CA174B65D7A13D7D9C5FC82D168D6B79D657F3FAF4469C5`. Removing the new scope section in memory must reproduce that exact digest. The following 18 older owner reports and 3 temporary patches remain outside the index and are protected by the R4D manifest.

~~~text
PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md
PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md
PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md
PHASE-ALEDRIX-RESTORE-R4A-ADVANCED-IRA-SPOUSAL-SUCCESSION.md
PHASE-ALEDRIX-RESTORE-R4A-R1-ADVANCED-IRA-ZERO-NIIT.md
PHASE-ALEDRIX-RESTORE-R4A-R2-FROZEN-RULE-ADVANCED-SUCCESSION.md
PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md
PHASE-STATE-EST-B5C4D-B1-LEGACY-ADVANCED-CAPABILITY-AND-ROUTING-AUDIT.md
docs/b5b2e-staged-controller-tests.patch
docs/b5b2f-async-candidate.patch
docs/b5b2g-publication-candidate.patch
~~~

The additional temporary office file `.~lock.ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv#` is excluded and left untouched. All of `target/`, the project Maven cache, generated fixtures, probe programs, local settings, private plan data and machine-specific files are excluded. A clean index after commit can coexist with these local changes.

## Checkpoint and publication

- Proposed commit message — `Certify R4E federal restoration, planning configuration UI, and compatibility audit`
- Annotated tag — `aledrix-restore-r4e-certified`
- Intended publication — one fast-forward of `origin/main` and creation of that tag only, atomically where supported.

Before commit, compare the staged name/status and statistics against the list above, check the staged diff for whitespace, and verify the protected bytes. The resulting commit must have R4D as its sole parent. Verify the published identity with `git ls-remote origin refs/heads/main 'refs/tags/aledrix-restore-r4e-certified' 'refs/tags/aledrix-restore-r4e-certified^{}'`. The annotated tag object has its own ID. Its peeled commit must equal local HEAD, main, origin/main and live GitHub main. The publication receipt records the resulting hashes outside this pre-commit report.
