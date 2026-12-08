# B5-C2 shared state-tax policy boundary

## Summary and verified checkpoint

The ordinary annual path now selects Disabled, Estimated, or Detailed policy once when constructing the engine. The annual projection loop supplies one request and consumes the certified solver's settlement. Arkansas continues through its existing controlled workflow. Basic, Advanced, and OFF admissions remain at their existing entry points. Michigan is the representative registered detailed state because its Advanced and historical Basic B0 snapshots provide exact pre-existing oracles for the same detailed registry path that the adapter invokes.

Local branch `main`, HEAD, local tracking tip, GitHub main, and the peeled `state-est-b5-b2h-certified` tag pointed at `3e919a5e21716545f15856965b5151877876a226`. The remote tag object was `49c2208c2fc97d1e4a0f21faf61bffa664ce40e6`, and the local tag type was `tag`. The index was empty and preflight whitespace checks passed. B5-B2H automated evidence and user-approved 19/19 native scenarios belong to that checkpoint.

<details>
<summary>Pre-change worktree status</summary>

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
?? docs/b5b2e-staged-controller-tests.patch
?? docs/b5b2f-async-candidate.patch
?? docs/b5b2g-publication-candidate.patch
```

</details>

Only these paths are in scope for B5-C2:

- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/AnnualStateTaxPolicy.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedLiveProjectionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/StateTaxArchitectureTest.java`
- `PHASE-STATE-EST-B5C2-SHARED-STATE-TAX-POLICY-BOUNDARY.md`

## Resolved boundary and financial preservation

`AnnualStateTaxPolicy.Inputs` transports the existing annual year, filing, planning and state assumptions, projected federal rules, household tax context, actual spending withdrawal sources, conversion, opening RMD, pension and Social Security evidence, post-spending funding portfolio and external household cash. It preserves the existing successor withdrawal attribution callback. The selected adapter invokes the existing solver. Each solver still builds each trial's actual income and same-pass federal result before state price. The boundary does not rerun federal tax outside those solvers.

| Family | Adapter and authoritative result |
|---|---|
| Disabled | Existing state-disabled `TaxFundingCalculator`. Federal allocation/pricing runs as before and bypasses state calculation, state income admission, pricing and funding. Existing federal-only residence/labels remain; no enabled state settlement is generated. |
| Estimated | Binds accepted assumptions and the original immutable `BasicEstimatedGovernmentRules`; projected rules used in the adapter come from that binding. The existing `TaxIncomeCalculator` and `TaxIncomeAttribution` construct the same seed, then `BasicEstimatedTaxFundingCover` prices it through the existing exact solver. Its terminal candidate and `BASIC_ESTIMATED_STATE_TAX_V1` evidence remain authoritative, including at 0%. No catalog look-up. |
| Detailed | Invokes the original `TaxFundingCalculator` and through it the existing `ProductionStateTaxService`, request, calculator and original detailed output. This is one adapter path shared by ordinary registered states, with Michigan as the independently characterized reference. |
| Controlled Arkansas | Keeps the direct controlled call, source qualification, Medicare passes, callback/cancellation scope, separate funding proof and Roth target path. Its annual result is consumed as before. |

The change removes Basic funding construction and the annual Basic-versus-ordinary execution conditional from `ProjectionEngine`. The selected policy is package-local and never used as a serialized policy identifier. The existing engine compatibility switch for state-disabled federal plumbing is intentionally retained, including its use inside the estimated profile where the separate solver owns actual state pricing. It cannot be substituted for accepted output identity. The Settings control, persistence and UI behavior are untouched.

The existing Florida-linked versioned retirement handlers, `FederalRetirementIntegration.requireFloridaBasic`, `SpousalIraRmdPolicy` and detailed compatibility routing remain. The OFF certificate is exercised across multiple residences and retains federal execution refusal boundaries. Named Arkansas and bracket-fill dependencies remain ratcheted. Moving them without a dedicated proof is deferred.

The frozen version-3/annual-21 graph continues replaying the original plan, assumptions and rules payload, including account and cash evidence, exact tax and canonical source identity. Legacy detailed Basic and Advanced retain their codec and historical dispatch. No snapshot, PDF, settings, or source-revision implementation changed. Analyzer entry remains gated. The new boundary accepts annual context independent of the desktop worker, so an eventual frozen scenario execution port can use it for integrated claiming variants or Monte Carlo. Those callers still need explicit immutable run-policy and rules selection, context applicability, and independent stochastic funding evidence before any enablement.

## Guardrail

`StateTaxArchitectureTest` scans generic projection/withdrawal/federal retirement classes, shared funding, and RMD and Roth packages. The lexical check strips comments and string literals and counts named-state Java identifiers, explicit jurisdiction constants and single leading switch labels per file and symbol. It permits jurisdiction transport and generic policy/result dependencies. It exempts the registry/state packages by scope and lists the existing Florida gates, Arkansas annual control and worksheet dependencies, Michigan context references and named Roth trial-routing predicates as exact count allowances. New occurrences need a documented architecture review. The ratchet is a source constraint, not proof against dynamically constructed names, disguised aliases, or every grouped switch label. Financial oracles independently guard monetary semantics.

## Pre-change evidence and exact financial parity

The characterization ran against the checkpoint production sources before extraction. The new test checks an enabled 0% estimate against OFF in both modes across California, Michigan and Arkansas, with estimator assumptions removed for OFF. The first characterization attempt expected a cent-rounded federal-only debit. The untouched engine instead produced the exact debit `2977.2716604620800000`. The test was pinned to that pre-extraction result and the baseline reran successfully. This captures the existing ordinary solver's precision rather than substituting Basic cent rounding. The 272-case baseline passed, with zero failures, errors or skips, Maven exit 0.

Existing immutable oracles used in the same baseline include Michigan B0 (31 tests), original Arkansas controlled execution, all-state federal-only evidence with a throwing state collaborator, frozen legacy Basic history, Basic estimates and full replay, and accepted-source PDF paths. No golden outputs were regenerated. The Basic live two-year oracle requires these exact values:

| Evidence | Year 1 | Year 2 |
|---|---:|---:|
| IRA spending | 40,000.00 | 39,999.9972 |
| Additional funding | 5,023.81 | 5,023.81 |
| Federal tax | 3,222.8572 | 3,222.856864 |
| Estimated state tax | 1,800.95 | 1,800.95 |
| Closing IRA | 54,976.19 | 9,952.3828 |
| Retained exact cash | 0.0028 | 0.003136 |

The existing independent lower-cent tests require 5,023.80 to fail in both years. Michigan's preserved graph covers detailed tax, account funding, balances and output identity. Arkansas tests cover the separate controlled outcomes and refusals. The saved projection tests exercise package boundaries, Save/Open, Save As, Swap, freeze/replay, policy labeling, and PDF provenance. Advanced and both OFF tests use their original expectations.

## Verification commands and results

Bundled IntelliJ Maven runs used the existing workspace-local `.codex-m2/repository` with `-o`. In the commands below, `$mvn` is `C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd` and `$repo` is the absolute workspace path to `.codex-m2\repository`.

```powershell
& $mvn "-Dmaven.repo.local=$repo" -o '-Dtest=BasicEstimatedLiveProjectionTest,FederalOnlyExecutionTest,AdvancedStatePreservationBaselineTest,ArkansasProjectionIntegrationTest,LegacyDetailedStateHistoryFixtureTest,ProjectionPdfExportTest' test
& $mvn "-Dmaven.repo.local=$repo" -o '-Dtest=BasicEstimatedLiveProjectionTest,FederalOnlyExecutionTest,AdvancedStatePreservationBaselineTest,ArkansasProjectionIntegrationTest,LegacyDetailedStateHistoryFixtureTest,ProjectionPdfExportTest,StateTaxArchitectureTest,BasicStateTaxEstimatorTest,BasicEstimatedTaxFundingCoverTest,BasicEstimatedGovernmentRulesTest,BasicEstimatedReplayContractTest,BasicCandidateLifecycleTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,RetainedProjectionCodecTest,*Roth*Bracket*Test,*Rmd*Test,*ProductionTaxCalculatorTest,StateTaxFundingFeedbackTest,ArkansasControlledWorkflowTest,ArkansasHistoryUiTest' test
$selector = (Get-Content -Raw target/r2a4-suite-selector.txt).Trim()
& $mvn "-Dmaven.repo.local=$repo" -o "-Dtest=$selector" '-Dsurefire.timeout=1200' test
```

The bounded selector's SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its existing exclusions were carried forward.

| Run | Passed | Skipped | Failed | Errors | Maven exit |
|---|---:|---:|---:|---:|---:|
| Pre-extraction characterization | 272 | 0 | 0 | 0 | 0 |
| Final focused regression | 1,022 | 0 | 0 | 0 | 0 |
| Final bounded regression | 6,613 | 35 | 0 | 0 | 0 |

Final focused results include 18 live/characterization cases, 31 B0 cases, 173 federal-only cases, 34 Basic funding cases, 80 replay-contract cases, 54 persistence cases, 25 Swap cases across domain and UI, 34 PDF cases, and the architecture test. Arkansas integration, controlled workflow and history passed 15, 12 and 2 cases respectively. Logs are under `target/b5c2-baseline-confirmed.log`, `target/b5c2-focused.log`, and `target/b5c2-bounded.log`.

The bounded run added two passes to the B5-B2H baseline, one for the zero-rate/OFF characterization and one for the architecture ratchet. The 35 skips match B5-B2H by test class and count. Michigan Advanced and legacy Basic golden hashes remained `755F798E7EC7F4B031BACC8976B8C863A32AD6D964AFE19F50B47221BFFE775E` and `7B9D67BB9F19A889B76DC6FCB6147CA7EF81EE848F5AB35808C67A3158D3F8E5`. Git whitespace checks passed, the 13 pre-existing worktree paths retained their hashes, and the index remains empty.

## Native Windows acceptance checklist

1. Run Basic/OFF and confirm federal-only results.
2. Run Advanced/OFF and confirm federal-only results under its existing mode rules.
3. Apply accepted Michigan Basic settings and explicitly recalculate.
4. Run a supported Advanced Michigan detailed projection and compare its existing result.
5. Compare Basic/ON at 0% with OFF, including admission, labels and saved evidence.
6. Close and reopen Settings to verify the existing toggle persists.
7. Toggle the setting in both directions and exercise Recalculate and retained-result behavior.
8. Verify Results policy labels and accepted source.
9. Save, reopen, Save As, and swap Basic estimated and detailed history.
10. View and Save PDF and verify source and policy labels.
11. Exercise a supported and a refused controlled Arkansas Advanced scenario.
12. Refuse an unsupported Basic shape and confirm prior accepted results remain.

The next proposed phase would address typed receipt ownership or a single bounded state-specific orchestration seam behind parity tests. Native acceptance and separate explicit scope approval are required first. No B5-C3 work has begun.
