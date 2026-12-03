# FED-D2 closeout and Git checkpoint review

## Decision

**READY for an explicitly authorized checkpoint.** Native acceptance, final regression, policy reconciliation and the scope/privacy audit all passed.

The user confirmed **FED-D1 and FED-D2 native Windows acceptance passed**. This closeout changes documentation only. Git remains an audit-only operation pending separate authorization.

## Baseline

Main and its locally tracked origin/main both pointed to `7e82aaf1e662a4996ac0137958356e946b1e9eb9`, **FED-A through FED-B3A: federal-only architecture and certification**. The index was empty. Before closeout, the working tree contained 18 tracked modifications and two untracked FED-D1/D2 reports. It matched the recorded phase inventory. Relative to that baseline this phase adds one closeout report and reconciles documentation across the existing modified and untracked files. No unrelated paths were identified.

## Supported scope and limitations

| Milestone | Native-accepted scope |
| --- | --- |
| FED-D1 | Basic/OFF original Traditional and Roth IRA mixed succession with the existing deceased-owned original Traditional IRA occurrence and supported chronology/opening evidence. Both modeled death directions and Traditional Owner or Beneficiary. Roth spouse-as-owner treatment begins the following January under either election. Qualified Roth distributions are assumed federally tax-free. Statutory Traditional RMDs, federal tax and Medicare funding continue. Schema 16 uses `FEDERAL-ONLY-STATE-LOCAL-OFF-MIXED-IRAS-V1`. |
| FED-D2 | The same bounded survivor composition supports fixed and federal bracket-target conversions with an explicitly applied version-1 start/end schedule. Eligible original Traditional sources and authorized Owner successor sources can convert. The survivor's separate original IRA can supply conversions under Beneficiary. Inherited beneficiary-retained assets remain ineligible. An authorized same-effective-owner Roth destination is required. Schema 16 uses `FEDERAL-ONLY-SURVIVOR-CONVERSION-ATTRIBUTABLE-RMD-V1`. |
| Strategy versus statutory obligations | All statutory RMDs remain funded, recorded and taxable as applicable before conversions. The existing household planning trigger applies while both spouses live. Beginning in the modeled death year, actual original and effective successor own-IRA RMDs of the survivor count toward Skip or Permanent. Decedent death-year and beneficiary-retained obligations remain mandatory and are excluded from that planning trigger. A decedent-only Permanent Stop can resume within the original window. A survivor-attributable Permanent Stop remains binding. |
| Continuing limits | Roth-only succession, including when only the survivor owns original Traditional IRAs, employer succession, inherited opening IRA positions, unsupported conditional benefits, Advanced survivor mode and legacy schedules in the new survivor-conversion profile remain outside these admissions. Basic omits NIIT. Pretax Traditional and qualified Roth assumptions are preserved. Enabled-state financial policies and approved ordinary profiles remain separately governed. |

The D1 and D2 50-state tests compare complete federal retained graphs with state/local taxation OFF. Existing funding and Medicare assumptions apply.

[FED-D1](PHASE-FED-D1-MIXED-TRADITIONAL-ROTH-SPOUSAL-INHERITANCE.md) · [FED-D2](PHASE-FED-D2-SURVIVOR-ROTH-CONVERSION-INTEGRATION.md) · [R3](PHASE-6E-P3D3C4D-R3-C-ROTH-SCHEDULING-FINANCIAL-EXECUTION.md) · [R4](PHASE-6E-P3D3C4D-R4-B-SURVIVOR-IRA-ROTH-CONVERSION-EXECUTION.md) · [C5](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md) · [FED-B3A](PHASE-FED-B3A-NATIVE-SPOUSAL-IRA-ADMISSION-INVESTIGATION.md)

## Final bounded regression and replay

The final unchanged bounded run reported **6,152 executed**, **6,117 passed**, **35 skipped**, **0 failures**, **0 errors**, and **Maven exit 0**.

Selector SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Log is `target/fed-d2-closeout-bounded.log`. Maven ran offline with IntelliJ bundled Maven and Java 25, using the project-local repository and the unmodified selector as the `-Dtest` argument. Maven marked production outputs current and recompiled all 728 test source files for release 25. A source-to-bytecode timestamp check covered all 15 changed Java files. Both final test classes ran within this selector.

~~~powershell
$maven = Join-Path $env:ProgramFiles 'JetBrains/IntelliJ IDEA Community Edition 2025.2.6.2/plugins/maven/lib/maven3/bin/mvn.cmd'
$repository = Join-Path (Get-Location) '.codex-m2/repository'
$selector = (Get-Content target/r2a4-suite-selector.txt -Raw).Trim()
& $maven "-Dmaven.repo.local=$repository" -o "-Dtest=$selector" test *> target/fed-d2-closeout-bounded.log
~~~

`FederalOnlyExecutionTest` compares retained federal graphs and tests actual RMD attribution and funding oracles. `FederalOnlyDesktopHistoryTest` covers prior OFF Schema 16, frozen replay, tampering, reporting and role changes. `SpousalProjectionDesktopProvenanceTest` exercises D1/D2 UI execution, occurrence-linked taxable conversions, Owner/Beneficiary, tamper refusal, ledger, PDF/CSV, Save As/Open and two-way Swap. `ProjectionSnapshotPersistenceTest`, `RothSuccessionHistoryTest`, R3/R4 execution tests and enabled-state tests preserve existing contracts. No payload migration or golden edits were made in closeout. Source review found the prior phase assertion adjustments belonged to changed admission or policy-stamp expectations. Financial numeric goldens remain intact.

## Modeling Policy Documentation Impact

The living policy and DOC-1 now record both native acceptances and agree on supported modes, source and election authority, the applicable statutory-versus-planning distinction, tax funding, Medicare, and replay identities. The phase reports link to this closeout and the canonical backlog retains the federal-first sequence. FED-D3 starts with an audit of prior rollover and employer support and family-specific rules, followed by D4 opening inheritance, D5 nonretirement ownership and taxation, D6 SEP/SIMPLE, D7 cross-account integration and the remaining FED-B4 execution surfaces. Generic Basic state tax, Advanced NIIT, detailed Advanced state reintegration and generic Other Account remain future work.

[Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) · [Backlog](docs/backlog.md)

## Privacy, whitespace and exclusions

The tracked diff and all candidate Markdown reports were reviewed for scope and private data. The test fixtures use synthetic labels, balances, ownership and election inputs. No private saved plan, local plan path, credential, generated PDF/CSV, financial payload or test log belongs to the checkpoint. Ignored build outputs under `target/`, the project-local Maven cache under `.codex-m2/`, and ignored local IDE configuration remain excluded. There are no unrelated versionable paths to exclude. Tracked and untracked-report whitespace checks found no errors. Git emitted only line-ending conversion notices. Relative documentation links resolve.

## Proposed checkpoint inventory and commands

The following allowlist names all 21 proposed paths. The commands are for use only after separate authorization, from the repository root. Begin with an empty staging index and stop on an unexpected baseline, file list, or build result.

~~~powershell
$paths = @(
    'docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md'
    'docs/DOC-1-POLICY-RECONCILIATION-REPORT.md'
    'docs/backlog.md'
    'src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYearCalculation.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccession.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionExecutionEvidence.java'
    'src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/controls/PendingRothSchedulingView.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java'
    'src/main/java/com/daviddunn/retirementplanner/ui/views/RothConversionView.java'
    'src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java'
    'PHASE-FED-D1-MIXED-TRADITIONAL-ROTH-SPOUSAL-INHERITANCE.md'
    'PHASE-FED-D2-SURVIVOR-ROTH-CONVERSION-INTEGRATION.md'
    'PHASE-FED-D2-CLOSEOUT-AND-GIT-CHECKPOINT-REVIEW.md'
)
git status --short --branch
git rev-parse HEAD '@{u}'
$expectedHead = '7e82aaf1e662a4996ac0137958356e946b1e9eb9'
if ((git rev-parse HEAD) -ne $expectedHead -or (git rev-parse '@{u}') -ne $expectedHead) {
    throw 'Checkpoint base changed. Review before staging.'
}
git diff --cached --quiet
if ($LASTEXITCODE -ne 0) { throw 'The staging index must be empty.' }
$pending = @(git diff --name-only) + @(git ls-files --others --exclude-standard)
if (Compare-Object ($paths | Sort-Object) ($pending | Sort-Object)) { throw 'Working-tree inventory differs from the audited allowlist.' }
$selectorHash = (Get-FileHash target/r2a4-suite-selector.txt -Algorithm SHA256).Hash
if ($selectorHash -ne '57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9') {
    throw 'The bounded selector differs from the audited version.'
}
git add -- $paths
if ($LASTEXITCODE -ne 0) { throw 'Staging failed.' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Staged whitespace check failed.' }
$staged = @(git diff --cached --name-only)
if (Compare-Object ($paths | Sort-Object) ($staged | Sort-Object)) { throw 'Staged inventory differs from the audited allowlist.' }
git diff --cached --stat
git diff --cached
git status --short --branch
~~~

Review the staged diff before committing. Use the exact message below and push only after explicit authorization and a remote check. A remote mismatch or a rejected ordinary push requires review.

~~~powershell
git commit -m 'FED-D1-D2: certify mixed IRA succession and survivor Roth conversions'
if ($LASTEXITCODE -ne 0) { throw 'Commit failed.' }
git show --stat --oneline HEAD
git status --short --branch
$remoteMain = git ls-remote --exit-code origin refs/heads/main
if ($LASTEXITCODE -ne 0 -or ($remoteMain -split '\s+')[0] -ne $expectedHead) {
    throw 'Remote main differs from the audited base.'
}
git push origin HEAD:refs/heads/main
if ($LASTEXITCODE -ne 0) { throw 'Push failed. Review without force-pushing.' }
git status --short --branch
~~~

## FED-D3 handoff

FED-D3 remains unstarted. Its first gate is the prior implementation and certification audit for Rollover IRA, Traditional 401(k), Traditional 403(b) and Roth 401(k), after checkpoint authorization and completion. This closeout includes no staging, commit or push.
