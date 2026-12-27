# TAX-CONFIG-B2-EST-RESTORE-7 · Spousal retirement account succession

**27 December 2026 · EST-RESTORE-7 certified for deterministic independent ESTIMATOR with NIIT OFF.** Both deaths, both traditional elections and all 11 executable retirement products are covered within the existing T01 boundaries. The permanent comparison adds 29 calculations. The owner confirmed all [native Windows checks](TAX-CONFIG-B2-EST-RESTORE-7-NATIVE-WINDOWS-ACCEPTANCE.md) passed, including 7A–7C succession, R1 and R2 lifecycle checks and successful R3 personal plan recovery.

Tag `aledrix-tax-config-b2-est-restore-7-certified`. Certification reuses the recorded automated evidence, including 263 passing R3 focused tests and 3,095 passing permanent comparison attempts. The compatibility, policy and capability fingerprints remained unchanged through R1–R3. No suites were repeated for certification. The restrictions below remain in force. The 7,000+ bounded regression remains deferred to consolidated estimator certification.

## Explicit recovery

**EST-RESTORE-7-R3 · Owner confirmed successful recovery.** The owner supplied R2 diagnostics confirming `BASELINE`, `LEGACY_FEDERAL_ONLY`, complete V2, annual 16, worker `FEDERAL-ONLY-STATE-LOCAL-OFF-V1`, reason `FEDERAL_REPLAY_MEDICARE_MAGI`. Both Save and Save As need the old component during `PROJECTION_COMPONENT_PREPARATION`. Plan writing and atomic replacement had not started. The independent T03 Current calculated and rendered successfully. The R2 synthetic samples below reproduce that exact rejection. The code establishes a Medicare MAGI difference. The diagnostic alone cannot date the owner's worker or rule out other differences. The investigation used diagnostics and synthetic plans.

### Save Recovered Copy

1. Ordinary Save and Save As still reject the incompatible component. Unloaded references are checked before staging a fresh Current. A typed failure from strict replay lets the worker review only the confirmed V2/schema 16 federal-only incompatibility. It verifies the Current against the editable inputs, checks source bindings, digests, identities and historical inputs, and follows analyzer dependencies through either referenced projection. A log message never authorizes recovery. A failed Current, missing component, checksum failure or unrelated replay refusal cannot be waived.
2. The prompt identifies whether the Baseline and its frozen inputs will be lost, counts incompatible projections and removed pins, and lists dependent analyzer results by type and acceptance time. **Cancel** keeps the active document. **Save Recovered Copy…** accepts the listed exclusions and opens a new chooser. Cancelling the chooser also stops recovery. The controller binds consent to that review and rechecks the active document, revision, projection generation and manifest. The worker repeats the review before filtering a detached copy.
3. The copy omits the rejected roles, dependent analyzer links and payloads, and pins no retained result needs. It filters the same run IDs from separate last-success analyzer copying. Accepted analyzer parameter settings remain. A compatible Baseline, other linked results and required pins survive. The source retains its old evidence. No MAGI adjustment, fabricated Baseline, legacy worker restoration, schema, authority or financial rule change is involved.
4. Save As assigns a fresh storage owner and path binding. The recovered Current retains its projection ID, original source identity, acceptance time, input document and digest, authority, annual results and reporting. The repository checks exact serialized editable inputs and separate estimator assumptions after a JSON round trip, plus the rebound manifest and matching Current. Retained components pass the existing bounded codec and replay checks before the plan is published.
5. Recovery requires a fresh JSON destination outside projection storage, with no existing plan, adjacent backup or backup ownership marker. The atomic writer forces and verifies a sibling temporary file. A hard link gives that verified file its final name atomically and refuses an intervening destination. Cleanup removes the temporary name. No link points to the source plan. Unsupported volumes fail closed. Normal Save retains its existing atomic replacement and backup path.
6. The controller activates the copy after publication and a final unchanged-document check. A concurrent edit can leave a durable copy without switching the active plan. A failed write can leave an unused lock or components under the fresh identity, as with Save As. Independent last-success analyzer copies remain asynchronous with storage warnings. The published plan and linked components can reopen independently. Use **Save Current as Baseline** to establish a new comparison in the copy.

### R3 evidence

The R2 production G1H-3 fixtures `couple`, `couplePrimaryDiesRmd` and `coupleSpouseDiesRmdPost` all passed recovery, Close/Open, full input and estimator equality, exact Current equality after storage-owner rebinding, and unchanged source primary and component hashes. The probe and generated plans are local build artifacts. The compatible `coupleBothPension` control retains the R2 evidence below.

The focused selection passed **263 tests, zero failures, errors or skips**. The JavaFX test exercises Save, both cancellation points and consent. It checks the source plan, backup, backup marker and complete source component inventory by SHA-256, a dependent analyzer linked to the rejected Baseline, its latest-result slot, and an unrelated retained pin and analyzer. The converse case rejects only a pin and preserves a valid Baseline. The full scheduled household includes account identities, primary, spouse and joint ownership, balances, opening RMD evidence, retirement and survivor income, conditional income, spending, withdrawals, inheritance, conversions, Brokerage, cash and independent tax settings. Exact input comparisons include all fields in the frozen editable plan plus the separate estimator review.

Failure cases include stale consent, an altered component after consent, source or occupied destination, existing backup, blocked path, injected write failure and a competing destination at publication. The extended R2 lifecycle covers both original save failures, normal Save and Save As after recovery, Close/Open, a new Baseline, repeated estimator edits and recalculations, comparison and both swaps with saved and reopened results. Compatible history, absent Baseline, V3/V4 replay, financial mutations and corruption remain covered. The first JavaFX fixture lacked required mortality categories. Supplying them on the synthetic household fixed the setup without changing validation.

The single separate **TaxCompatibilityTest** run passed all 3,095 attempts across 3,063 distinct scenarios, with 1,665 primary calculations, 1,386 primary expected refusals and all protected historical reversals intact. The computed compatibility, policy and capability SHA-256 values match the EST-RESTORE-7 column of [Permanent comparison](#permanent-comparison) byte for byte. No protected assertion or reference stream was regenerated.

Use the Maven variables in [Verification](#verification). Intermediate recovery checks overlap the final focused selection.

```powershell
$r3 = 'ProjectionHistoryRecoveryTest,EstimatorHistoryRepairTest,PlanSaveDiagnosticsTest,IndependentTaxPolicyPersistenceTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,PlanFileOperationsTest,TransactionalPlanPersistenceTest,SocialSecurityReductionSaveWorkflowTest,AnalysisIdentityTest,AnalyzerAssociationStorageTest,AnalysisResultStoreTest,PersistenceRecoveryWorkflowTest,JsonRetirementPlanRepositoryTest'
& $maven $repo "-Dtest=$r3" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

R3 reuses 7A–7C, R1 and R2 evidence for single and married calculations, both deaths, all 18 products and applicable ownership, ordinary and survivor RMDs, Owner and Beneficiary elections, Roth transfers and conversions, income, funding, reporting and the existing Basic, Advanced and independent state/NIIT routes. Recovery changes how accepted results are copied. All admissions, rules, shared financial behavior and exclusions remain as recorded below. The consolidated bounded regression remains deferred.

**R3 files** under `com/daviddunn/retirementplanner` plus the two documents in `docs`

- Production — `app/projection/CompleteProjectionSnapshot.java`, `app/socialsecurity/results/AnalysisResultStore.java`, `persistence/AnalysisSnapshotCodec.java`, `persistence/AtomicFileWriter.java`, `persistence/JsonRetirementPlanRepository.java`, `persistence/PlanSaveDiagnostics.java`, `persistence/ProjectionHistoryRecovery.java` (new), `persistence/ProjectionSnapshotComponents.java`, `ui/MainWindow.java`, `ui/controller/ApplicationController.java`.
- Tests — `persistence/TransactionalPlanPersistenceTest.java`, `ui/controller/EstimatorHistoryRepairTest.java`, `ui/controller/ProjectionHistoryRecoveryTest.java` (new).
- Documentation — `TAX-CONFIG-B2-EST-RESTORE-7-SPOUSAL-RETIREMENT-SUCCESSION.md` and `TAX-CONFIG-B2-EST-RESTORE-7-NATIVE-WINDOWS-ACCEPTANCE.md`.

## EST-RESTORE-7-R2 · Existing plan persistence and Baseline repair

**R2 investigation and accepted lifecycle checks.** Valid saved results can be used across Apply, recalculation and both save operations. An incompatible retained result still blocks ordinary publication. The original stack supplied method names only. The later R2 diagnostics confirmed the exact role and versions recorded in R3 above.

### Reproduction and cause

I built the historical production sources at G1H-3 (`30fa898043ae1a58e2fec5a81cb6fe5338e2ffd7`) in an isolated directory under `target`. The government rules match the working tree. I used the compatibility fixture builder with reviewed Michigan settings, legacy Basic and the state preference off, captured Baseline, recalculated to obtain a distinct Current and saved. The four synthetic plans and scratch probes are in `target/est-r2-audit`. Reopening with the R1 implementation and explicitly selecting T03 reproduced the reported failures.

| Married profile | Old annual rows with different Medicare MAGI | Old result restored | T03 recalculation | Retained Baseline |
| --- | ---: | --- | --- | --- |
| couple | 2 | No | Accepted | Rejected |
| couplePrimaryDiesRmd | 2 | No | Accepted | Rejected |
| coupleSpouseDiesRmdPost | 2 | No | Accepted | Rejected |
| coupleBothPension | 0 | Yes | Accepted | Available |

The full pre-repair exception in each failing Save and Save As was `java.lang.IllegalArgumentException: Federal-only history differs from independent replay.` at `CompleteProjectionSnapshot.replayFederalOnly:742`. All three failures selected **Baseline**, complete V2, annual 16, worker `FEDERAL-ONLY-STATE-LOCAL-OFF-V1`. Both original roles carried the earlier evidence. Inputs and policy stamps matched. Comparing exact-decimal annual documents isolated Medicare MAGI as the only annual difference. The [G1H-4 settlement change](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) corrected the timing of income used for Medicare after tax funding. The old and corrected results share an authority and schema. Even an unchanged premium cannot prove that a different recorded income is authentic.

1. Open previously loaded both references in one operation. One rejection prevented installation of either result. The references and Baseline metadata survived. Apply changes the independent policy, invalidates the editable projection and requests no new financial calculation. It does not convert the history.
2. Explicit Recalculate runs the normal independent worker. Acceptance installs V4, annual 21, `INDEPENDENT_ESTIMATOR_NIIT_OFF_V1` as Current. The controller retains the original Baseline reference and any analyzer pins. Results previously called comparison from the selected-year listener during table population. A Baseline reference without a validated projection triggered the reported readiness exception. An invalid previous Current alone could cause this symptom even with a valid Baseline.
3. Both saves prepare the complete role manifest before the plan writer starts. A missing in-memory Baseline requires a read from the source even for a different destination. Federal-only V1/V2 replay requires a completed historical execution, exact policy stamp, exact annual evidence and matching reporting. T03 Current uses independent replay. A superseded Current is only retained separately if pinned. A pinned reference can also fail preparation. The two exceptions share the failed restore in the three samples. Row selection has no part in save validation.

### Repair and remaining boundary

Open validates distinct roles independently with the existing bounded component reader and preserves shared references. A rejected role stays unavailable and is reported. An edit during Open cannot install a stale current projection. An unchanged, verified Baseline remains available to the next run. Results compares full horizons once after loading, with readiness and displayed-plan checks. It reports missing evidence or different tax policies, keeps unavailable comparison amounts out of the PDF model and preserves valid Swap eligibility. Compatible T03 pairs still compare after rate edits. Existing comparison policy excludes a numerical comparison between state OFF and state ESTIMATOR.

The writer, backup checks, manifest format, checksums and economic acceptance criteria are unchanged. Rejected federal replay now distinguishes incomplete execution, policy, Medicare MAGI and other annual evidence. The Medicare reason identifies a difference, not necessarily the only one. Diagnostics select Current, Baseline, both or pinned, identify the authority family and versions when readable, and include a recognized legacy worker and application method/line numbers. Only fixed reason codes are emitted. Unknown messages are classified as `UNCLASSIFIED`. No exception text, input document, untrusted provenance, personal or component identifier, balance, filename or path is copied into these fields. The save alert now describes the history stage.

**R2 decision, resolved in R3.** R2 retained the evidence and deferred recovery pending owner confirmation. There is no reliable G1H-3 marker in these V2 records. The owner subsequently approved a separate working copy with explicit review of exclusions. R3 implements that option above. The original replay requirements remain in force.

### Verification and scope

R2 reuses the existing frozen worker, strict component reader, comparison service and atomic writer. Role availability and diagnostics needed extension. No financial service, formula, authority or schema was added. The synthetic old-worker check above is distinct from the new automated negative test, which mutates Medicare income and recomputes the outer digest to reach economic validation. Before repair, two of four initial cases reproduced the JavaFX exception. The valid federal and absent Baseline controls passed.

**New focused evidence.** Bundled IntelliJ Maven, Java 25 and the project-local repository passed 272 tests with zero failures, errors or skips. The intermediate eight passing checks overlap this selection. The single separate permanent comparison passed all 3,095 attempts for 3,063 distinct scenarios, including 1,665 primary calculations and 1,386 primary expected refusals. All protected historical reversals passed. The three computed SHA-256 values match the EST-RESTORE-7 column in [Permanent comparison](#permanent-comparison) exactly. Use the Maven variables in [Verification](#verification).

```powershell
$r2 = 'EstimatorHistoryRepairTest,PlanSaveDiagnosticsTest,EstimatorDesktopTest,IndependentTaxPolicyPersistenceTest,BasicEstimatedReplayContractTest,ProjectionSnapshotPersistenceTest,ProjectionSwapTest,ProjectionSwapViewTest,BaselineDetailsViewTest,PlanFileOperationsTest,TransactionalPlanPersistenceTest,SocialSecurityReductionSaveWorkflowTest,BasicCandidateLifecycleTest'
& $maven $repo "-Dtest=$r2" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

The new cases use the JavaFX Apply and Recalculate controls, row selection, asynchronous controller Save and Save As, Close/Open and both Swap directions. They cover absent and valid federal Baselines, independently rejected Current and Baseline, an input change while restoration is queued, and repeated rate edits against a T03 Baseline. The invalid Baseline test checks unchanged plan and backup bytes, absent fork, retained role and accepted Current, and both write flags. The restored original V2 control from G1H-3 also passed Save As, T03, Save, another Save As and reopening through V4 → V2 → V4 with exact IDs, input documents, stamps and annual evidence. The three older failing plans produced the expected Baseline and MAGI reason on both save paths. Logs and scratch probes are local build artifacts.

**Reused scope.** The R2 inventory leaves the 7A–7C financial workers, R1 editor, rules, dependencies and oracle files unchanged. Government and Single Life hashes match the values below. The focused suites include the R1 married transitions, single V3 to independent V4, independent policy persistence, atomic stages, corruption and mutation protection. The original evidence below remains applicable to all 18 products, individual and eligible joint ownership, ordinary and survivor RMDs, both death directions, both traditional elections, Roth succession and conversions, pensions and survivor benefits, conditional income, Brokerage and cash funding. The controller repair introduces no Basic, Advanced, state or NIIT admission changes. Analyzer execution, pinned analyzer recovery, ledger and PDF rendering have no new worker or schema here. Their previous evidence covers unchanged behavior only. G2D's inherited skips and performance exclusions remain as recorded below. No shared financial behavior changed, so the full bounded suite remains deferred to consolidated estimator certification.

R2 changes the following files under `com/daviddunn/retirementplanner` and the two EST-RESTORE-7 documents.

- Production — `app/projection/CompleteProjectionSnapshot.java`, `persistence/AnalysisSnapshotCodec.java`, `persistence/JsonRetirementPlanRepository.java`, `persistence/PlanSaveDiagnostics.java`, `persistence/ProjectionSnapshotComponents.java`, `ui/MainWindow.java`, `ui/controller/ApplicationController.java`, `ui/views/ResultsSummaryView.java`.
- Tests — `persistence/PlanSaveDiagnosticsTest.java` and `ui/controller/EstimatorHistoryRepairTest.java`.
- Documentation — this report and [native acceptance guide](TAX-CONFIG-B2-EST-RESTORE-7-NATIVE-WINDOWS-ACCEPTANCE.md).

## EST-RESTORE-7-R1 · Existing plan authoring

**Diagnosis.** A synthetic married Michigan plan with accepted settings, explicit Basic, state taxes enabled and no independent policy reproduced “Basic estimated state tax currently supports single-person plans only.” PlanningModeView offered only the legacy preference and mode. With those inputs, fresh dispatch selects the V3 estimator. ApplicationController.requireBasicAdmission checks review and residence, then rejects a spouse on that route. Explicit T03 already calls ProjectionEngine.requireIndependentEstimatedHousehold and uses the existing independent V4 execution path. The missing capability was authoring a plan policy. No personal plan was inspected.

**Repair.** In Planning Mode & State Taxes, legacy plans can select **Use independent State Estimator (NIIT OFF)** and **Apply Configuration**. Resolve pending Assumptions or preference edits first. The selection alone has no financial effect. Cancel clears it and ordinary Save cannot authorize it. Apply writes only the existing version-1 independent policy, reloads the editor and uses normal plan invalidation and readiness. The application preference, raw mode and saved estimator review stay intact. Results still requires explicit Recalculate. Draft, missing or mismatched reviews and unsupported cases keep their existing checks. This editor offers no reverse migration. Previously explicit plans retain their policy.

**Verification.** The five new married desktop cases first stopped at the missing control. After repair, both surviving with a pension produced $3,060 final-year state tax. Primary death with scheduled conversions produced $2,803.97 under Owner and $3,167.10 under Beneficiary. Spouse death produced $2,803.97 and $3,211.07 respectively. The tests compare frozen inputs with only the explicit policy added and separately compare the estimator settings. They exercise Cancel, Apply, manual Recalculate, a baseline and rate edit, Save, Close/Open and both swaps. A sixth test keeps a single-person V3 baseline across explicit T03 Apply, Save As, reopening and both swaps. It checks that ordinary Assumptions save cannot commit the selection. The existing independent controls include absent, Basic and Advanced raw modes and opposite preferences.

Bundled Maven with the local repository passed 219 tests without failures or skips using `EstimatorDesktopTest,PlanningModeViewTest,AssumptionsViewTest,IndependentTaxPolicyPersistenceTest,BasicEstimatedReplayContractTest,EstimatorRestorationTest,BasicCandidateLifecycleTest`. The five initial passing transition cases are counted once.

Reuse 7A–7C below for all 18 products, primary, spouse and applicable joint accounts, ordinary and survivor RMDs, traditional and Roth succession, pension and conditional receipts, Brokerage and cash funding, conversion settlement, ledger and PDF output. No financial worker, schema, authority, admission rule, analyzer or reporting path changed. Other state and NIIT combinations have no new authoring support here. Existing limits below still apply. No consolidated regression was warranted. The owner confirmed the R1 checks passed.

R1 changes `ui/views/PlanningModeView.java` and `ui/views/AssumptionsView.java` under the production package, `ui/controller/EstimatorDesktopTest.java` under the test package, this report, the native guide and both roadmaps listed below. The original checkpoint file counts exclude R1. Separate post-MC-RESTORE planning edits are excluded from this checkpoint.

## Entry and reuse audit

Local main, origin/main, live remote main and the peeled local and remote tag `aledrix-tax-config-b2-est-restore-6-certified` matched `02584d3aa92f561f6e6ac81fd3038c0e87079dd6`. The annotated tag object was `efa19a6ce6c615adc9ebb6dbf1958769b8f31222`. Tracked files were clean. Pre-existing untracked reports, lock file and patches were left alone.

| Finding | Implementation |
| --- | --- |
| Already implemented | T01 supplies FederalRetirementDecision, source validation, the SpousalIraRmdPolicy and RothEmployerSuccession workers, projected ownership, payer attribution, rollover chronology, eligibility and cutoff history. T03 supplies reviewed inclusions, cash settlement, funded bracket iteration and Medicare retries. |
| Required extension | Independent setup evaluates the proposed schedule. Readiness and execution apply the federal decision to exposed accounts. ProjectionEngine binds the same workers for T01 and T03. Unexposed plans retain their ordinary path. The estimator passes the annual withdrawal strategy and attribution function into the existing cover search. Available capacity includes eligible positions and retained cash. Both the covering debit and its lower cent are independently allocated and priced. |
| Required extension | Zero, capacity, intermediate transfers and execution share the eligible survivor sources. Each trial prices the resulting portfolio with the same benefit selections, actual taxable receipts and effective payers. A premium change restarts the year from opening positions. Only the settled allocation supplies the result. |
| Required extension | The existing V4 independent inputs and annual schema 21 carry the existing optional beneficiary, rollover, source and Roth evidence. A standalone annual record cannot reconstruct successor receipts that require the frozen plan. Complete replay reruns the bound worker and compares evidence and reporting. The selected snapshot supplies the ledger, disclosures and PDF. |
| Missing outside scope | No approved standalone inherited distribution schedule or third-party authority was identified. No new financial policy, solver, event type, rule table, authority, schema, dependency or build change was necessary for the supported spouse cases. |

## 7A · IRA succession

The initial eight focused cases reproduced the blanket refusal. The nine IRA checks then passed along with the corrected married controls. The previous independent refusal assertion now checks the requested T03 transition and retains the V3 refusal. Retained household cash has no individual owner.

- Traditional, Rollover, SEP and SIMPLE IRAs ran with both deaths and both elections. A July 2035 start used $246,000 prior balance, $10,000 statutory, $4,000 prepaid, $6,000 remaining cash and $500 estimated tax. January 2036 death before the April required beginning date produced no repeat obligation. Beneficiary payments begin in 2037.
- In the post-RBD example, the $50,000 death-year total includes $40,000 from the deceased position, paid to the survivor. State tax was $2,500. In 2041 the Owner pool required $42,362.87. Beneficiary treatment required $64,425.90 in total with a separate divisor of 14.1. Missing required opening evidence failed.
- In the younger example, the original account remains identifiable. The survivor paid $40,000 spending and the additional tax from that account after authority began. The taxable receipts match both debits. A locked death-year balance alone could not cover unpaid tax.

## 7B · Employer and Roth accounts

The product checks exposed a state-OFF-only guard for a deceased Roth IRA and a missing Recalculate consent step. Both were corrected before 7C. The checkpoint passed 16 domain cases and five desktop consent cases, with all 11 products represented across both deaths and elections.

- Traditional 401(k), 403(b) and governmental 457(b) tests each retained the $768,000 position after the death-year payment. The next $54,468.09 plan minimum preceded a $713,531.91 Owner direct rollover. The modeled IRA keeps the original occurrence. Beneficiary positions retain separate obligations. Younger survivors could spend and fund tax under either election.
- Roth IRA and designated Roth 401(k), 403(b) and governmental 457(b) tests kept $350,000 through death. Following-January ownership or direct transfer used Owner treatment under either traditional election. The survivor Roth IRA paid $850 of tax with zero taxable withdrawal. Federal AGI was $16,400 and state tax $820. Missing destinations require consent. Reapplication creates no duplicate.

## 7C · Combined settlement and conversion

- All 18 ordinary products together ran with both deaths, both elections and both withdrawal orders. The mixed case preserved $72,000 of death-year minima, four following-year employer obligations and three designated transfers totaling $475,000. Owner had four pretax rollovers. Beneficiary had none. Eligible originals came first on the $300,000 request. Opted-in Owner IRA funds completed it. Beneficiary execution reported the actual shortfall. Rolled employer positions were excluded.
- Fixed transfers matched the funded 12%, 22%, 24% and custom targets for each IRA type in both directions. Taxable income reached $50,400, $105,700, $201,775 and $120,000 respectively within a cent. The last three raised premiums above $2,434.80. The checks compare economic receipts, same-owner destination, estimate and household settlement across detached runs. The death-year minimum preceded any eligible conversion.
- Continue, Skip and Permanent use the survivor's attributable history from death. A $60,000 deceased minimum alone did not block the survivor's $5,000. A subsequent survivor minimum suppressed the latter two schedules. Original owner order and account order remain intact. Opt-in cannot override the January 1 age 59½ test, employer exclusion or Beneficiary exclusion.
- Ordinary and survivor pensions, Social Security, death-triggered and fixed conditional receipts, life principal, taxable survivorship and bounded Brokerage remain covered. A combined case refused the annuity under both deaths. Removing it left $18,000 selected Social Security and $6,000 included other income. Joint ownership applies to eligible taxable and cash accounts. Retirement positions remain individual.
- For every completed domain example the test checks opening assets plus growth and guaranteed cash less ordinary expenses, Medicare and both taxes against ending assets. It also checks unchanged inputs, AGI, actual conversion and replay. A separate 27-year $500,000 source case preserved the 2060 withdrawal shortage of $1,836.1568. The additional funded desktop case uses $550,000. No shortfall was waived.

### Saved projections and selected results

Owner, Beneficiary, younger access and opted-in SEP examples exercised production Save, Save As, Close/Open, baseline, both Swap directions and replay. Results View PDF and Save PDF agreed for each selected result. Checks include projection identity, election, original account, effective owner, funding, transfer details and the $3,600 to $3,100 estimate change after a $10,000 deduction. Removing Roth transfers from a retained result failed frozen replay. Conversion editors and Recalculate exercise cancel and confirm separately. Basic and Advanced raw values and preferences confer no independent authority.

The V4 stamp remains `INDEPENDENT_ESTIMATOR_NIIT_OFF_V1`. Government rules are frozen. Like T01, relevant beneficiary and rollover executions use the pinned bundled Single Life table. Its SHA-256 is `292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94`. Replay depends on that verified resource. The 2026 government rule digest remains `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`.

## Permanent comparison

**R1 rerun.** `TaxCompatibilityTest` passed separately. All 3,095 attempts and all protected reversals passed. SHA-256 values for compatibility, policy and capability matched the EST-RESTORE-7 column below exactly. R1 adds no admissions and changes no refusal or financial result.

All 3,095 attempts were compared, comprising 3,051 primary requests, 32 aliases and 12 supplements. Of 3,063 distinct scenarios, 1,675 matched the exact family classification. Primary calculations rose from 1,636 to 1,665 and expected refusals fell from 1,415 to 1,386. Only the named I03-MI C23 exposures changed. Financial and capability streams each changed 39 lines and policy changed 29. Aliases, supplements, legacy, T01, T02, T04, T05 and T06 stayed unchanged.

All 29 admissions matched the calculation status of their I01 counterparts. The table uses the final year of each permanent fixture with its own reviewed settings. Dollar figures are taken from the comparison stream. Funding is the additional withdrawal to cover taxes.

| I03-MI suffix | Year | RMD | Conversion | State | Funding |
| --- | ---: | ---: | ---: | ---: | ---: |
| reportedOwner | 2037 | 14806.26 | 0 | 629.27 | 0 |
| reportedBen | 2037 | 19118.96 | 0 | 812.56 | 0 |
| all18Owner | 2041 | 92035.59 | 0 | 3911.51 | 0 |
| all18Ben | 2041 | 103405.39 | 0 | 4394.73 | 0 |
| couplePrimaryDiesYoung | 2029 | 0 | 0 | 1411.76 | 3217.91 |
| couplePrimaryDiesRmd | 2037 | 38856.85 | 0 | 1651.42 | 0 |
| coupleSpouseDiesRmdPost | 2037 | 38955.16 | 0 | 1655.59 | 0 |
| couplePrimaryDiesPension | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| couplePrimaryDiesPensionSurv | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| coupleSpouseDiesBothPensionSurv | 2029 | 0 | 0 | 2295 | 0 |
| couplePrimaryDiesCondDeath | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| coupleSpouseDiesCondDeathLump | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| couplePrimaryDiesCondLife | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| couplePrimaryDiesCondDate | 2029 | 0 | 0 | 1535.32 | 3690.34 |
| coupleSpouseDiesRmdBen | 2037 | 52871.81 | 0 | 2247.05 | 0 |
| couplePrimaryDiesRmdBen | 2037 | 51837.25 | 0 | 2203.08 | 0 |
| couplePrimaryDiesBroker | 2029 | 0 | 0 | 1522.08 | 3639.73 |
| scheduledOwner | 2041 | 0 | 20000 | 850 | 1240 |
| scheduledBen | 2041 | 42666.67 | 20000 | 2663.33 | 0 |
| couplePrimaryDiesRmdConvertSched | 2037 | 36407.95 | 25000 | 2803.97 | 4567.93 |
| couplePrimaryDiesRmdConvertSchedBen | 2037 | 49519.92 | 25000 | 3167.1 | 0 |
| coupleSpouseDiesRmdConvertSched | 2037 | 36407.95 | 25000 | 2803.97 | 4567.93 |
| coupleSpouseDiesRmdConvertSchedBen | 2037 | 50554.48 | 25000 | 3211.07 | 0 |
| couplePrimaryDiesFullNoBenefitSchedOwner | 2037 | 38838.13 | 25000 | 5008.12 | 0 |
| coupleSpouseDiesFullNoBenefitSchedBen | 2037 | 52853.09 | 25000 | 5603.76 | 0 |
| couplePrimaryDiesFullNoBenefitNoPenSchedOwner | 2037 | 38838.13 | 25000 | 2713.12 | 0 |
| coupleSpouseDiesFullNoBenefitNoPenSchedBen | 2037 | 52853.09 | 25000 | 3308.76 | 0 |
| couplePrimaryDiesFullSchedOwner | 2037 | 38838.13 | 25000 | 5263.12 | 0 |
| coupleSpouseDiesFullSchedBen | 2037 | 52853.09 | 25000 | 5858.76 | 0 |

Ten exposed refusals now identify the underlying issue. One lacks an election, one is outside the 1960-or-later cohort and eight need a version-1 conversion schedule, including two with conditional income. Their scheduled counterparts calculate. The other three I03 refusals are unchanged review safeguards for draft, mismatched or missing assumptions.

ApprovedAdmissions reverses exactly those 39 named transitions before the existing historical checks. The reviewed reverse streams matched the saved entry streams byte for byte. All earlier hash assertions remain in force. The register was unchanged.

| SHA-256 stream | EST-RESTORE-6 reconstructed | EST-RESTORE-7 |
| --- | --- | --- |
| compatibility | `2a3835986320d3677b506bd94750e3cb41c67af1ec138add6d0c67fde222fb7b` | `69d387206687afdbdb088c4df48b3dd234cc2b61608c18e6873476075458cb50` |
| policy | `78ac9d695eab9a047797eb7c855135244ed642cf03aa13af878b657a878887af` | `0e6fdb5296d1f5026318c4d0d71ae04d2d7a77d19aa1eaa01687c65c2e4f3bc8` |
| capability | `904cccba08799ff5b79e67d68254aeb0f836cc2dfc94ce08c5a793100b309c59` | `24320c8d0a8bbfd7dae84b25342cf925b97df0bfe5b0f42e1baace04005f6eeb` |

## Remaining T03 restrictions and T04 readiness

The [capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) records the applicable T03 changes. The [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) give the planning assumptions. No previously admitted case was removed. Earlier support beyond documented workers and historical comparisons is unknown.

| Category | Impact and disposition |
| --- | --- |
| Required evidence and actual limits | A reviewed residence, compatible household references, supported opening balances and distributions, election and valid same-owner destinations are essential. Insolvency, invalid ownership, unavailable conversion funds, the opt-in age test and Beneficiary conversion exclusion retain their existing effects. A supported election cannot supply missing evidence or cash. |
| Existing financial model limits | Ordinary access assumes plan availability. Actual employment restrictions, penalties, Roth qualification clocks and mixed basis are unmodeled. Brokerage liquidation gains and investment income are unknown and omitted under the bounded model. Separate basis and investment-income work is needed. Standalone inherited IRA records and third-party beneficiaries need independent policies and evidence before distributions can be modeled. No prior certified payout worker was found. |
| Existing federal admission limits | T01 and now T03 require supported cohorts and a year after exposed death. Enabled conversions with succession require a versioned schedule. Older cohorts, final-year death and unsupported combinations remain excluded pending separate validation. Where the original Roth-only branch applies, it retains its Roth IRA, Checking and survivor Traditional IRA inventory with conversions and conditional benefits off. |
| Composition limits | T03 without retirement exposure already supports wider conditional income and annuities. Exposed succession uses T01's narrower combination of an exposed Traditional IRA, Traditional and Roth IRAs, Checking and optional Brokerage with supported life principal or non-annuity death and fixed-date triggers. Other mixes, including annuity recovery with succession, lack joint source and replay evidence. Any expansion requires separate review. |
| Routing and presentation | Explicit independent inputs are required. Existing single, married both-alive, unexposed death, legacy Basic V3, Advanced, federal OFF and detailed state workflows keep their prior scope. T05/T06 adapters, independent setup and analyzer restoration have separate roadmap dependencies. This deterministic change establishes no new analyzer or detailed-state support. |

**T04 is ready for a separate design and verification decision.** The common succession and T03 funding path now provides actual payer, transfer and taxable receipt evidence. T04 remains blocked. The estimator worker selects NIIT OFF and its retained evidence does not authorize NIIT. A separately approved integration must bind strict source qualification through zero, conversion, tax funding, premium retries, final settlement and frozen comparison. Reuse T02's recognized-source limits. Preserve refusals for unsupported classifications, including unknown investment amounts. Verify source-specific pension and conditional limits, NIIT effects on funding and selected reporting before admitting any T04 case. No T04 or EST-RESTORE-8 implementation began.

## Verification

**1,140 distinct passing tests across incremental runs.** The focused succession, desktop and two Results methods contributed 29 + 35 + 8. The dependency selection ran 1,067 including the permanent comparison. One obsolete authoring assertion expected refusal of a newly supported Owner case. The final four-test run passed the amended Beneficiary refusal and additional Owner consent case, the annuity safeguard and the permanent comparison after precision changes to two schedule messages. Count the new Owner case once. No final failure or skip remains in these selections.

IntelliJ bundled Maven ran under Java 25 with the project-local repository. These selectors identify the tested union. Early focused runs used subsets of the same methods during 7A, 7B and 7C. The last selector identifies the correction run. For the five synthetic plans alone, use the sample selector in place of the other selections. The samples already exist under `target\est-restore-7` in this workspace.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$samples = 'ProjectionPdfExportTest#estimatorSuccessionHistoryAndResultsPdf,FederalRothDesktopTest#recalculateRequiresConsentForMissingRolloverDestination'
$focused = 'EstimatorSuccessionTest,FederalRothDesktopTest,ProjectionPdfExportTest#estimatorSuccessionHistoryAndResultsPdf+estimatorConversionHistoryAndResultsPdf,TaxCompatibilityTest'
$related = 'TaxCompatibilityTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,EstimatorRestorationTest,EstimatorDesktopTest,EstimatorAccountsTest,EstimatorConditionalTest,MarriedEstimatorTest,EstimatorRothTest,BasicEstimatedTaxFundingCoverTest,BasicStateTaxEstimatorTest,BasicEstimatedLiveProjectionTest,BasicEstimatedReplayContractTest,FederalSuccessionCapabilityTest,FederalCombinationSchedulingTest,FederalCombinationHistoryTest,FederalRothAuthoringTest,IndependentFederalRestorationTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,SpousalIraDeathYearExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,SpousalSuccessorOrdinaryWithdrawalTest,SpousalPostRbd401kOwnerExecutionTest,SpousalBeneficiary401kRmdExecutionTest,RothEmployerSuccessionExecutionTest,SpousalRothRolloverLinkageTest,SurvivorIraRothExecutionTest,CombinedSpousalExecutionTest,RothSuccessionHistoryTest,RothSuccessionGrowthTest,RolloverIraSpousalExecutionTest,LedgerTraditionalAuthorityTest,AccountProjectionLedgerTest,RothConversionBracketFillCalculatorTest,ProjectedPortfolioRothConverterTest,MedicareSettlementTest,MedicareSettlementHistoryTest,BoundedNiitProjectionTest,BoundedNiitHistoryTest,BasicCandidateLifecycleTest,TaxableCashSurvivorshipTest,FederalOnlyExecutionTest'
$correction = 'FederalRothAuthoringTest#estimatorOwnerConsentCreatesOnlyTheSurvivorDestination+unsupportedRequestsRemainRefused,EstimatorSuccessionTest#noExpansionToAnnuitiesWithSuccession,TaxCompatibilityTest'
& $maven $repo "-Dtest=$samples" test
```

**Regression decision.** Reused the [EST-RESTORE-6 evidence](TAX-CONFIG-B2-EST-RESTORE-6-ROTH-CONVERSION-INTEGRATION.md) and [G2D federal evidence](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) for unchanged rules, dependencies, RMD and tax formulas, allocation, Medicare iteration and prior workflows. Focused tests covered the shared worker extraction, estimator funding inputs, history validation and selected output. The comparison preserved every earlier calculation and all protected reversals. No material shared change invalidated prior evidence. Under AGENTS.md, defer the 7,000+ bounded suite to consolidated estimator certification. G2D's 35 historical skips and two excluded StateTaxPerformanceAuditTest failures remain uncleared. Coverage samples combinations and boundaries. It does not exhaust every portfolio, rule year or threshold.

## Changed files

Under `src/main/java/com/daviddunn/retirementplanner/` (15)

- `app/export/ProjectionPdfExporter.java`
- `app/projection/CompleteProjectionSnapshot.java`
- `app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `domain/projection/AnnualStateTaxPolicy.java`
- `domain/projection/FederalRetirementCapability.java`
- `domain/projection/FederalRetirementIntegration.java`
- `domain/projection/ProjectionEngine.java`
- `domain/projection/SpousalIraRmdPolicy.java`
- `domain/roth/RothConversionBracketFillCalculator.java`
- `domain/roth/RothConversionConfiguration.java`
- `domain/tax/BasicEstimatedTaxFundingCover.java`
- `ui/MainWindow.java`
- `ui/views/AccountProjectionLedger.java`
- `ui/views/AccountProjectionLedgerView.java`
- `ui/views/AssumptionsView.java`

Under `src/test/java/com/daviddunn/retirementplanner/` (8)

- `domain/projection/EstimatorSuccessionTest.java`
- `domain/projection/MarriedEstimatorTest.java`
- `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/ApprovedAdmissions.java`
- `ui/controller/CapabilityComparison.java`
- `ui/controller/FederalRothAuthoringTest.java`
- `ui/controller/FederalRothDesktopTest.java`
- `ui/controller/TaxCompatibilityTest.java`

Under `docs/` (6)

- `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `Roadmap.md`
- `TAX-CONFIG-B2-EST-RESTORE-7-NATIVE-WINDOWS-ACCEPTANCE.md`
- `TAX-CONFIG-B2-EST-RESTORE-7-SPOUSAL-RETIREMENT-SUCCESSION.md`
- `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`
- `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`
