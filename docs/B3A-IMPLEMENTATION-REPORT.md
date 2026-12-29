# B3A — Permanent independent Tax Configuration workspace

**28 December 2026 implementation and verification · 29 December 2026 · B3A CERTIFIED**

The [accepted audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md) and [approved design](STATE-RESTORE-1-B3A-IMPLEMENTATION-DESIGN-AND-READINESS.md) govern this change. The [native checklist](B3A-NATIVE-WINDOWS-ACCEPTANCE.md) includes five synthetic plans. The owner confirmed all 12 categories passed with no defects or additional observations. Certification reuses 472 distinct passing focused tests and 3,095 permanent comparisons with all three certified fingerprints unchanged and zero financial admission changes. No tests or audits were repeated for certification.

## Entry and owner disposition

Verified [EST-RESTORE-10 certification](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md) before implementation. Local main, origin/main, live remote main and the peeled local and remote `aledrix-tax-config-b2-est-restore-10-certified` tag agreed at `b94b9350d361b4351e09c79014308fbd61b6ce45`. The annotated tag object was `cdff29f9e80a3cfa002180be6c4ad763e5841994`. There were no tracked edits at entry. The five local STATE-RESTORE-1 files were reused and unrelated untracked work was left in place.

The [owner disposition](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) records all nine decisions. The same disposition appears in both governing roadmaps and the modeling policy. B3A authorizes the editor and launch correction only. The original 38 proposals and every later financial transition require separate approval. Future shared restoration covers 20 ordinary jurisdictions in 2A and 2B. Michigan safeguards stay in place. Deduction-election enhancements remain deferred. The temporary ordinary and survivor pension NIIT assumption extends to eligible T06 cases only during separately authorized 2B. Controlled Arkansas proof remains a separate phase. New authorities, schemas or migrations require their own decisions after reuse of existing evidence has been assessed.

## Implementation

| Area | Behavior and evidence boundary |
|---|---|
| Navigation | View → Tax Configuration occupies the former Planning Mode & State Taxes position. The original workspace ID preserves navigation. A scrollable layout stacks columns on narrow screens. Full-name state choices support prefix typing. Independent plans support all 50 existing residence identities regardless of the application preference. Jurisdiction availability remains separate. |
| One editor | A method radio group and a single Federal Net Investment Income Tax choice replace the partial selectors. Off retains residence. Estimator makes the existing reference, inclusion, deduction, indexing and review controls available. Detailed exposes the existing Arkansas treatment for Arkansas and applicable pension warnings. Legacy mode, rate fields and application preference are separate. |
| Draft and validation | The editor uses a private plan root for proposed policy and review. It reads household and account objects without editing them. Residence, Arkansas and related assumptions use the existing Assumptions draft and validation transaction. Review and Apply and Save Draft inside the estimator update only the local proposal. Revert resets local field edits. Outer Cancel discards the shared draft. Suggested values alone cannot authorize review. Unfinished field edits require staging or reverting. Missing, draft and residence-mismatched reviews can be saved as valid configurations but block estimation. |
| Apply and file lifecycle | Apply Configuration validates the shared draft before updating the live plan and notifying the controller. An independent policy does not rewrite raw mode or global settings. The separately labeled preference writes only on an explicit preference edit. A change to the plan advances its source revision, cancels obsolete work and invalidates live applicability. Plan file, Swap and history restoration operations guard application and recalculation. Save and Save As persist the applied plan. Pending shared edits remain in the editor and Save on departure requires them to be resolved. Other Assumptions edits share Apply and Cancel, as disclosed in the workspace. |
| Legacy and creation | Legacy authoring remains available. Explicit adoption previews the current interpretation and discloses the effect on fresh analysis. Cancel, navigation, file saving and opening do not adopt. The user can save a separate copy before adoption and reopen the unconverted original. No null assignment, raw-mode fabrication or reverse migration exists. The new-plan wizard hands off to Tax Configuration for review before the first calculation. Legacy defaults remain available. |
| Availability | The preview reuses effective policy resolution, estimator readiness, existing household admission, a read-only entry into the existing detailed profile check, projection readiness and financial capability resolution. Known unsupported routes remain selectable and saveable. Cases requiring execution say so. A positive preflight never guarantees settlement. The worker remains authoritative for source, qualification, funding and annual evidence. |
| Dispatch | Results Summary → Recalculate Projection sends every explicit pair through the existing independent controller command, including Michigan detailed with NIIT Off and On. Existing federal and estimator setup and rollover consent are preserved. Genuine legacy commands retain their separate routes. Apply starts no projection. The usual handling of unrelated non-tax edits and existing legacy workers remains in place. No independent refusal selects a substitute configuration. |
| Publication and replay | Existing frozen inputs, session, revision, epoch, cancellation and completion checks govern publication. The retained role remains accessible when current inputs change. Fresh lookup checks applicability and comparison reads the displayed frozen pair under existing comparability rules. Summary marks an outdated result and preserves its acceptance time and original method. Yearly Details uses the original independent disclosure where the specialized header was empty. Ledger, PDF, recovery and Swap continue to use the existing identities and evidence. No new report calculation or persistence type was introduced. |
| Analyzers | Existing gates continue to apply to the editable plan and accepted roles. Changing an application preference cannot recover fresh independent analyzer access. Supported state-enabled legacy paths, saved pins, historical results and recovery remain available subject to existing prerequisites. No analyzer engine or association format changed. |

### Financial boundary

The only domain addition exposes the existing detailed preliminary profile check for read-only preview. The pricing path and predicates are unchanged. Existing version-1 options persist as `OFF`, `ESTIMATOR` or `50_STATES` (Java `FIFTY_STATES`) with `OFF` or `ON`. No change to the estimator version, Arkansas policy, annual schema, rule resources, calculation authority, plan migration or licensing.

Independent detailed remains Michigan-only within its existing profile. The registry of 21 jurisdictions and the 403 historical detailed successes in the audit do not confer independent execution. Basic, Advanced and absent raw fields remain preserved, including remaining profile restrictions. Existing T06 pension, source and product limitations remain. No new state, investment-income classification, pension qualification, inherited IRA treatment or analyzer coverage is implied.

## Focused verification

Used Java 25 with IntelliJ's bundled Maven in offline mode and `-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`. The focused selections below cover **472 distinct focused cases** across the final applicable runs. Repeated selections are counted once. All listed cases passed with no unresolved failures or skips. The permanent comparison is separate.

| Coverage | Test selections and passed counts |
|---|---|
| Domain and persistence | IndependentTaxProjectionTest 73, TaxCalculationOptionsTest 22, ProjectionSnapshotPersistenceTest 71, IndependentTaxPolicyPersistenceTest 13, TaxPolicyResolutionTest 22 |
| Editor and navigation | TaxConfigurationWorkspaceTest 12, AssumptionsViewTest 51, BasicStateTaxEstimatorPaneTest 2, PlanningModeViewTest 9, CalculationModeUiTest 7, MainWindowViewNavigationTest 13 |
| Calculation, recovery and wizard | EstimatorDesktopTest 33, EstimatorHistoryRepairTest 5, FederalRothDesktopTest 35, ProjectionHistoryRecoveryTest 2, ArkansasProjectionFailureUiTest 6, SpousalProjectionDesktopProvenanceTest 33, StateAdmissionTest#changedStateMethodOrPreferenceRejectsCompletedWork 1 |
| Frozen reports | AccountProjectionLedgerTest 8, SinglePersonAccountProjectionLedgerTest 5, LedgerTraditionalAuthorityTest 7, ProjectionPdfExportTest 8 across the five selections below |
| Analyzer access and associations | AnalyzerIntroductionMenuTest 3, ArkansasIndividualAnalyzerLaunchTest 1, ArkansasMonteCarloLaunchTest#fixedLongevityAndPairedLaunchesRetainObservedDependencies 1, MonteCarloProjectionAssociationTest 8, Phase12EAssociationTest 21 |

The selected ProjectionPdfExportTest methods were `independentNiitSurvivesProductionHistoryAndBothPdfActions`, `independentMichiganSurvivesProductionHistoryAndBothPdfActions`, `independentMichiganSwapsWithOriginalFederalHistory`, `independentMichiganWithNiitMatchesAdvancedAndSurvivesProductionHistory` and `independentEstimatorKeepsCertifiedFundingAcrossProductionHistoryAndPdf`. These exercise actual PDF actions and historical roles. The workspace tests also inspect the PDF report capture, Yearly Details header and ledger ID and tax policy after each of the six Michigan calculations and after the retained Illinois refusal. The owner confirmed the native usability and PDF categories passed.

The new workspace matrix stages, cancels, applies, saves, saves as and reloads all six pairs across absent, Basic and Advanced raw forms with both preferences (36 combinations). Separate cases cover explicit adoption with a residence-bound review, dormant Arkansas choices, invalidation of an in-flight request, guarded Apply while history is unavailable, retained evidence after reopen, the pension refusal and disposable sample round trips. Other focused cases check recovery consent, corrupted components, explicit setup, both saved Swap directions, refusal and cancellation, legacy launches, saved associations and original pins. The test matrix establishes desktop handling for those combinations. It does not establish that every financial profile can calculate.

**Development findings and resolution.** Earlier UI expectations relied on the former label, immediate estimator writes or automatic calculation. Updated interactions preserve financial assertions and exercise staging and separate recalculation. A prior focused invocation encountered test-class loading errors during overlapping Maven compilation. A separate lookup assertion exposed an accepted legacy projection being returned as current after adoption. Fresh applicability and display were separated. The resulting comparison issue opened a blocking test dialog for a stale estimator role with a baseline. The affected Surefire fork was stopped. Comparison now uses the displayed accepted pair, and the affected suites passed on sequential recheck. No financial oracle was changed.

Local logs under `target/` include `b3a-focus.log` (four completed suites totaling 172 reused passes before the interrupted invocation), `b3a-verify.log` (299 passes) and `b3a-guard.log` (17 passes including one added case and 16 rechecks). The 172 passes cover independent projection, calculation options, projection snapshot persistence and Arkansas warning recovery. The 299 include the eight PDF cases. The last recheck addresses the additional guard for applying while saved roles load. Diagnostic logs and generated Maven outputs are local build artifacts.

## Permanent comparison

After implementation, ran `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` exactly once. Maven exited 0. The [certified reference](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md) matched in all three files. The run log is `target/b3a-permanent.log`.

| Output under target | Lines | SHA-256 before and after |
|---|---:|---|
| tax-compatibility.jsonl | 3,095 | `607c44943d848ef652a3e246501c56fdc42fb88e3c9a2419ef64428b13d2ef34` |
| tax-policy.jsonl | 3,095 | `c810d6958e9533ce0a83f2df77b22ef0629ff7192d7bb5791ea3b2378ac76813` |
| tax-capability.jsonl | 3,095 | `82ec338c99184d6c1f871f151cef15f154711685c770913c57c3eb088ddaeb37` |

The financial output contains 1,804 calculations and 1,291 expected refusals across 3,095 attempts. No errors, unexplained differences or admission transitions were observed. The permanent population comprises 3,051 primaries, 32 aliases and 12 supplements. Joining the primary scenario IDs to the existing register yields the following unchanged results for the six independent routes.

| Route | State Tax Method | Federal NIIT | Calculated / primary | Admission change |
|---|---|---|---:|---:|
| T01 | Off | Off | 93/103 | 0 |
| T02 | Off | On | 79/103 | 0 |
| T03 | State Tax Estimator | Off | 94/107 | 0 |
| T04 | State Tax Estimator | On | 79/103 | 0 |
| T05 | Detailed State Calculations | Off | 58/123 | 0 |
| T06 | Detailed State Calculations | On | 27/123 | 0 |

The desktop correction makes an already admitted calculation reachable. It leaves the set of financially admitted cases unchanged.

## Reused evidence, exclusions and next decision

The audit supplies the state dependency and historical reference analysis. EST-RESTORE-10, federal and state certifications supply the existing financial oracles. The permanent controls preserve the documented coverage and exclusions across single and married households, both death directions, primary, spouse and joint accounts, the 18 executable products, ordinary and survivor RMDs, Traditional Owner and Beneficiary elections, Roth succession and conversion, pensions, Social Security, conditional income, annuities, both funding orders, Medicare, strict and bounded NIIT. These dimensions remain subject to the existing route restrictions. The workspace tests focus on changed interactions. No new exhaustive cross-product, independent jurisdiction coverage, legacy 403-case inventory or analyzer pricing study was commissioned.

No full bounded regression ran. This is a desktop dispatch and editing change with unchanged financial admission and pricing. The owner-accepted EST-RESTORE-10 evidence retains its original bounded exit 1 and targeted closure of all 7,936 non-skipped cases across executions, 35 inherited skips, JavaFX timing sensitivity and two open excluded performance audit exceptions. Those historical conditions are separate from B3A verification.

**Next phase · STATE-RESTORE-2A** covers shared detailed settlement with NIIT Off. It has not started and awaits separate owner authorization for implementation and financial admissions. All 38 proposed transitions remain unapproved.

## Changed files

Production paths relative to `src/main/java/com/daviddunn/retirementplanner/`

- `domain/projection/IndependentTaxProjection.java`
- `ui/MainWindow.java`
- `ui/controller/ApplicationController.java`
- `ui/views/AssumptionsView.java`
- `ui/views/BasicStateTaxEstimatorPane.java`
- `ui/views/PlanningModeView.java`
- `ui/views/ResultsSummaryView.java`
- `ui/views/ResultsView.java`

Test paths relative to `src/test/java/com/daviddunn/retirementplanner/`

- `ui/ArkansasProjectionFailureUiTest.java`
- `ui/MainWindowViewNavigationTest.java`
- `ui/controller/EstimatorDesktopTest.java`
- `ui/controller/EstimatorHistoryRepairTest.java`
- `ui/controller/TaxConfigurationWorkspaceTest.java` (new)
- `ui/views/AssumptionsViewTest.java`
- `ui/views/BasicStateTaxEstimatorPaneTest.java`
- `ui/views/PlanningModeViewTest.java`
- `ui/wizard/SpousalProjectionDesktopProvenanceTest.java`

Documentation paths relative to `docs/`

- `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `Roadmap.md`
- `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`
- `STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md`
- `STATE-RESTORE-1-B3A-IMPLEMENTATION-DESIGN-AND-READINESS.md`
- `STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md`
- `B3A-IMPLEMENTATION-REPORT.md` and `B3A-NATIVE-WINDOWS-ACCEPTANCE.md` (new)
- `B3A-samples/I03adv-MI-single.json`, `B3A-samples/I06-IL-single.json`, `B3A-samples/I06-MI-indMI.json`, `B3A-samples/L04-MI-single.json` and `B3A-samples/U01-MI-single.json` (new synthetic inputs)

The two pre-existing STATE-RESTORE-1 CSV files are unchanged. They retain the audit's original identifiers and proposed admission status. The certification checkpoint includes both CSVs, all three audit documents and the B3A files listed above under annotated tag `aledrix-tax-config-b3a-certified`.
