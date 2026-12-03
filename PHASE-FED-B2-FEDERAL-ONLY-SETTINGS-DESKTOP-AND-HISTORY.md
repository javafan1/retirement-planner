# FED-B2 — Federal-only Settings, desktop execution and history

## Repository baseline and scope

Started on main at `8285d2ce2e61a191970c0e996bbd1ac5698b0c28`, matching the local origin/main reference and containing the F7 checkpoint. The baseline had 21 tracked modifications, seven untracked paths and an empty index. The untracked FED-A, FED-B1 and Michigan F8/F8A/F8B reports and all B1 work were preserved. The implementation and verification use synthetic plans.

## Settings and normal desktop routing

**File → Application Settings → Enable state and local income taxes** uses the existing dialog save/cancel and atomic JSON settings service. Missing preference defaults to ON. Malformed persisted data is handled by the existing recovery mechanism. OFF supersedes plan-level tax assumptions without editing them or the plan. The assumptions view and wizard expose all 50 residences under OFF. Switching ON restores enabled choices and retains the selected residence, including one whose enabled treatment is unsupported.

The controller captures the committed preference and its revision before execution. It dispatches OFF directly through B1's shared `ProjectionEngine.projectFederalOnly`, before state admission and before the controlled Arkansas workflow. Startup, the assumptions view and the normal window skip Alabama pension preflight when OFF. B1's state-service bypass applies to trial and final settlement. OFF preserves federal taxes, Social Security taxation, Medicare, RMD-first ordering, authorized funding and bounded convergence. The enabled routes retain their established methods and admission.

The admitted scope includes ordinary Basic, admitted ordinary Advanced within existing NIIT evidence limits, and bounded Basic original Traditional IRA succession with either death direction and election. Federal evidence, prohibited sources, unsupported composition, advanced succession, and funding failures still refuse. The B1 bounds around active conversions in the succession profile, mixed families, conditional benefits and inherited opening positions continue to apply.

## Freshness and concurrency

Settings changes leave accepted projections and the plan's modified state intact. Current result policy comparison is separate from plan input comparison. The ledger identifies a retained Current result when its tax preference differs. The Settings status prompts a new projection. The controller checks its normal source/publication tokens and the captured Settings revision at publication, rejecting late work even if the preference has returned to its earlier value. Arkansas finish uses the same preference check. Fresh analyzer work and comparison repricing under OFF are deferred. Frozen results remain available. Mixed-policy results may coexist, while direct comparison and break-even require compatible tax policy.

## History and reporting

Option A adds retained Schema 16 within the existing complete snapshot envelope. `FEDERAL-ONLY-STATE-LOCAL-OFF-V1` is bound to frozen residence, federal mode, modeled NIIT, federal composition, election and death-year minimum policy. Frozen inputs and digest establish the complete execution facts. Schema 16 captures the actual annual financial graph and occurrence evidence. Capture of OFF through the legacy entry point remains blocked.

Independent replay calls the shared engine with frozen inputs before publication and on restore. The exact provenance and annual graph must equal replay. Complete validation checks noninvestable rows, frozen summary and person metadata as well. State tax evidence is absent and nonzero state/local tax is rejected. Schema 16 restores without consulting Settings. Schemas 1–15 retain their existing contracts. No experimental format was retired.

Accepted UUID and frozen policy follow the existing Save/Open, Save As, Current/Baseline, History and Swap contracts. Ledger authority uses frozen account occurrences and the OFF succession resolver. Summary, annual details, PDF and CSV read the displayed projection's tax policy. OFF reports retain residence and federal mode and disclose disabled state/local income taxation. PDF View and Save remain on the existing workflow. CSV suppresses enabled state-specific breakdowns for OFF.

## Changed files

B2 production changes, relative to the preserved B1 working tree:

- Settings and desktop: `ApplicationSettings.java`, `ApplicationSettingsService.java`, `ApplicationSettingsDialog.java`, `MainWindow.java`, `ApplicationController.java`, `AssumptionsView.java`, `AssumptionsWizardStep.java`, `NewRetirementPlanWizard.java`.
- Execution and history: `ProjectionEngine.java`, `CompleteProjectionSnapshot.java`, `RetainedProjectionSnapshot.java`.
- Reporting: `ResultsSummaryView.java`, `ProjectionYearDetailsPane.java`, `AccountProjectionLedgerView.java`, `ProjectionPdfExporter.java`, `ProjectionCsvExporter.java`.
- Tests: `FederalOnlyDesktopHistoryTest.java`, `ArkansasControlledWorkflowTest.java`, `ApplicationSettingsUiTest.java`, `MainWindowViewNavigationTest.java`.
- Documentation: [canonical backlog](docs/backlog.md) and this report. FED-001 through FED-004 and FED-009 describe the new implementation and pending certification. Generic Basic, NIIT expansion, and detailed state integrations remain deferred.

## Automated verification

Final focused run: 151 passed, zero failed, errored or skipped, Maven exit 0. An earlier bounded attempt ran 6,104 tests with three errors and 35 skips, Maven exit 1. The new Swap fixture had omitted the required Save step, and two navigation tests still expected no Settings entry in File. The final focused run verified all three corrections. The intermediate focused attempts and their diagnostics are retained under target. Final bounded run: 6069 passed, 35 skipped, zero failures or errors, Maven exit 0 (6104 total).

Maven ran serially under Temurin 25.0.4.1 using IntelliJ bundled Maven and the project-local offline repository. Commands used `-o -Dmaven.repo.local=<workspace>/.codex-m2/repository -Dtest=<focused classes or unchanged selector> test`. The bounded selector SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The File menu regression assertions now require the requested Settings entry while preserving the Settings gear checks. No test was excluded or financial golden changed.

The focused suite combines B1 state-layer non-invocation and financial invariance controls with B2 settings, controller, replay and frozen export coverage. The focused history suite rejects unknown policy and modified state or federal tax amounts, and swaps OFF and ON results in both directions while retaining UUID and annual graph. The controlled Arkansas completion test exercises a preference revision changed after work starts and before completion publishes. Native Settings interaction, live checkbox placement and rendering in both themes require Windows acceptance. B3 owns full 50-state financial certification and expanded lifecycle/tamper work. B4 owns execution-surface certification.

## Modeling Policy Documentation Impact

Reviewed [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). After native acceptance, record OFF precedence, normal desktop admission, Schema 16 replay, supported family/mode boundaries, continued federal tax and Medicare, and state-layer bypass. Preserve Florida Schema 15 acceptance and previous Michigan, Arkansas, Advanced NIIT and account-family boundaries.

## Native Windows acceptance checklist

1. In Light and Dark themes, open Application Settings. Cancel a toggle and verify it was ignored. Save OFF, restart and verify it persists.
2. Run the same supported synthetic plan under Florida, Michigan, Arkansas and California. Compare federal tax, Social Security, Medicare, funding, RMDs and balances. Confirm zero state/local tax and that Arkansas needs no controlled launch.
3. Use original Traditional IRAs with each death direction and both elections. Compare death-year authority, successor-year authority and RMDs in the ledger. Request an unsupported federal profile and confirm the last accepted UUID remains.
4. Save/Open and Save As an OFF result. Verify Current/Baseline, History and both Swap directions. Check ledger, View PDF, Save PDF and CSV disclosures against the selected frozen snapshot.
5. Turn ON and reopen the OFF result to verify its policy and UUID. Explicitly run enabled Florida or Arkansas and verify the existing route. In a valid residence lacking enabled support, confirm the enabled refusal preserves residence.

## Git, privacy and checkpoint

The current branch and HEAD still match the local upstream reference. R4-D4 checkpoint 856be76 is an ancestor. The index is empty. The cumulative working tree contains 38 tracked modifications and nine untracked paths, including inherited work and this report. Only synthetic plans and temporary test outputs were used. No private saved plans were accessed. No Git mutations were performed. Tracked and new-file whitespace checks found no errors. The report and backlog links resolve locally.

Native acceptance is pending. FED-B3 and checkpoint authorization remain separate.
