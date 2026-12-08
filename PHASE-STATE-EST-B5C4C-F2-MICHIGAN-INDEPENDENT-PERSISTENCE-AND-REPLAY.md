# B5-C4C-F2 independent Michigan persistence and replay

## Scope and predecessor

F2 supports the existing C4B Michigan scenario domain under the saved independent state mode 50_STATES and NIIT mode OFF. Results and PDFs disclose Detailed State Calculations, Michigan, and NIIT Not Modeled. State selection comes from the saved plan. The global state tax switch cannot veto the protected F2 ticket.

Local main, origin/main, GitHub main, and the peeled F1 tag all resolved to 1ab5a861370a6cb67969613ee9c0818faeebb7ce. The annotated F1 tag object was 083c5f7d489b9a953dae18c997542d57d860f99b locally and remotely. The index was empty, git diff --check passed, and no merge or rebase was active. Pre-existing work comprised modified AGENTS.md, the untracked State-Est A architecture report, seven earlier B5 implementation or activation reports, the C1 and C3 audits, the C4C blocker report, and three experimental patches under docs/.

## Reuse-first audit

| Capability | Classification | Implementation |
| --- | --- | --- |
| Editable plan policy, copy, baseline, Save/Open and Save As | Already reusable | The F1 plan binding and canonical input copy keep both choices and residence. |
| Michigan valuation and admission | Already reusable | IndependentTaxProjection delegates to the same C4B ordinary detailed path with the existing certified retirement capability and the existing account restrictions. |
| Frozen ordinary and Michigan rules | Bounded extension | The F1 government rule binding supplies the existing GovernmentRules payload. GovernmentRuleProjectionService projects it and MichiganProductionTaxAdapter uses its Michigan parameters for the existing calculator. |
| NIIT OFF execution and funding | Already reusable | The existing explicit OFF funding calculator flows through input admission, trial pricing, final pricing, and receipts. The state and other financial admission checks remain active. |
| Version 4 independent snapshot and retained annual graph | Bounded extension | A distinct Michigan policy identifier selects detailed annual capture and full frozen replay. The original federal-only branch and its serialized field order are preserved. |
| NIIT OFF receipt exclusion on decode | Genuinely missing | The version-aware reader rejects any NIIT evidence field before legacy NIIT evidence construction. |
| Controller and reporting | Bounded extension | F1's existing protected ticket flow accepts both profiles. The same Results view and PDF pipeline disclose the applied accepted policy. |

The F2 branch uses INDEPENDENT_MICHIGAN_DETAILED_NIIT_OFF_V1. Version 4 still retains the canonical plan document and frozen government payload. Federal NIIT snapshots serialize their existing niitRules property and preserve their original provenance. Michigan snapshots omit it. The two profiles are authorized by their explicit plan options and residence, and replay must reproduce the exact retained provenance, annual graph, non-investable results, summary, and people evidence. Versions 1–3 keep existing paths. No new annual graph, policy editor, funding solver, tax formula, or analyzer workflow is introduced.

The Michigan branch allows the certified 2026.1 government bytes with SHA-256 CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2 or the LF form with SHA-256 6B2AB9E9CE09CE101D84B6D9C1128C2F40D1F22ED17F46F6B2DF5292560BD0AF. The frozen binding checks the exact saved bytes against their digest. Replay does not load installed rules. The installed NIIT and government rules are hidden by the production history test's isolated class loader. No second Michigan resource is needed.

## Production workflows

The protected controller verifies plan identity, revision, canonical frozen inputs, owner thread, epoch, and cancellation before publication. Unsupported Michigan residence and canceled or stale tickets preserve the accepted result. Legacy mode edits cannot change the independent choices.

Production tests cover Save, Save As, plan departure, reopen and recalculation from the restored frozen input document. They compare projection IDs, input digests and complete annual evidence across both Michigan swap directions and both mixed pairings with federal-only F1 and legacy federal-only history. The Results view and both existing PDF actions display the accepted Michigan policy, actual tax and original projection identity. Neither a calculated zero NIIT receipt nor a legacy mode label stands in for NIIT Not Modeled. F1 retains its independent State OFF label and exact NIIT calculations.

Tamper tests cover incorrect rules digest, modified Michigan rate with recomputed digest, unsupported rule format, incompatible state and tax mode, corrupted input document, altered annual tax, injected zero or positive NIIT evidence, and contradictory annual data or profile provenance between F1 and F2. Direct C4B tests continue to cover unsupported accounts, unsupported detailed state, Arkansas and estimator combinations, and unrelated annuity requirements.

## Financial evidence

| Oracle | Expected result |
| --- | --- |
| Detailed Michigan pension | $12,000 pension and AGI, $6,100 Michigan taxable base, $259.25 state income tax funded from checking, $9,740.75 closing checking, $0 ordinary federal tax, no modeled NIIT. |
| Detailed Michigan retained cash | $11,740.75 opens year two. Growth at 10% rounds to $1,174.08. Year-two closing retained cash is $24,655.58. |
| F1 federal-only positive NIIT | $300,000 AGI, $267,800 taxable income, $49,468 ordinary federal tax, $218.88 NIIT, $49,686.88 total federal liability, $10,639.20 Medicare, $45,926.08 checking funding, $1,454,073.92 ending investable assets, zero RMD and state tax. |
| Basic estimator years one and two | $5,023.81 funding each year. Federal tax $3,222.8572 and $3,222.856864. State tax $1,800.95 each year. Closing IRA $54,976.19 and $9,952.3828. Cash $0.0028 and $0.003136. The adjacent lower cent fails. |

F2 preserves existing Michigan Advanced, original detailed Basic, Arkansas, Basic estimator history, and federal-only legacy paths. Existing analyzer fingerprints stay on their original paths. The inherited controller gate keeps independent current and baseline results out of analyzers.

## Changed files

Production paths under src/main/java/com/daviddunn/retirementplanner:

- app/projection/CompleteProjectionSnapshot.java
- app/socialsecurity/results/RetainedProjectionSnapshot.java
- domain/projection/IndependentTaxProjection.java
- domain/projection/ProjectionEngine.java
- domain/tax/IndependentPlanTaxPolicy.java
- persistence/AnalysisSnapshotCodec.java
- ui/controller/ApplicationController.java
- ui/views/ResultsSummaryView.java

Tests under src/test/java/com/daviddunn/retirementplanner:

- domain/projection/IndependentTaxProjectionTest.java
- ui/charts/ProjectionPdfExportTest.java

This report is the only documentation addition.

## Verification and stop gate

IntelliJ bundled Maven ran offline with the repository-local cache. The bounded selector is target/r2a4-suite-selector.txt with SHA-256 57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9. The bounded run sets -Dsurefire.timeout=1200 and uses the original benchmark, capacity, longevity, and Monte Carlo exclusions.

| Run | Passed | Failures | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| Initial independent profile checks | 10 | 0 | 0 | 0 |
| Initial production workflow checks | 4 | 0 | 0 | 0 |
| Initial expanded focused | 558 | 0 | 1 | 0 |
| Final focused | 559 | 0 | 0 | 0 |
| Bounded | 6,648 | 0 | 0 | 35 |

The first expanded focused run hit a Windows JUnit temporary-file cleanup error in an existing federal Roth employer rollover Save/Open and Swap test. The .settings temporary file could not be deleted during teardown. The unchanged rerun passed all 559 tests. No source or test assertion changed between the two runs.

Logs are target/b5c4c-f2-focused-initial.log, target/b5c4c-f2-development.log, target/b5c4c-f2-workflow.log, target/b5c4c-f2-focused.log and target/b5c4c-f2-bounded.log. The focused selection includes ProjectionPdfExportTest, ProjectionSnapshotPersistenceTest, ProjectionSwapTest, IndependentTaxProjectionTest, FrozenNiitRulesTest, NonqualifiedAnnuityFinancialTest, BasicEstimatedLiveProjectionTest, BasicEstimatedReplayContractTest, AdvancedStatePreservationBaselineTest, FederalOnlyExecutionTest, MichiganAttributedGoldenTest, ArkansasControlledWorkflowTest, LegacyDetailedStateHistoryFixtureTest, and RetainedProjectionCodecTest.

Both final Maven runs exited 0. The bounded run executed 6,683 tests, adding three passes to F1. Its 35 skips match the F1 inventory across all 23 affected classes. Every excluded worktree file still matched its preflight byte hash.

F3 and C4D remain separate. No additional state admissions, policy selectors, or analyzers are enabled. The F2 checkpoint is gated on final verification. The post-push verification log at target/b5c4c-f2-checkpoint.log records the actual commit, annotated tag object, and peeled remote ref once GitHub synchronization succeeds.
