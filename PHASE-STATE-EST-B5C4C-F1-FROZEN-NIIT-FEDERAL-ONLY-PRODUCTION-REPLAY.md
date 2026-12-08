# B5-C4C-F1 frozen NIIT federal-only production replay

## Scope and predecessor

F1 supports the protected explicit State OFF and NIIT ON profile. The C4B annotated tag state-est-b5-c4b-certified has object SHA 164f3397c532f21ffdd1034b3d0eab2d7932b3b2 and peels to 5cd63af4709cbaeb5f075414bd3d8c51f2fe8531. Local main, origin/main and GitHub main all matched at preflight. The index was empty. Existing work included modified AGENTS.md, untracked earlier phase reports including the C4C blocker report, and three untracked experimental patches.

## Frozen rules and version-aware evidence

Version 4 of CompleteProjectionSnapshot binds the canonical plan input document, ordinary government rules, and exact NIIT content in its input digest. The annual economic representation is the existing federal-only evidence graph. The version 4 production codec checks the input digest and constructs the frozen rules before Jackson decodes annual receipts. A reader-scoped attribute supplies those rules to the existing retained income reader. Legacy readers still construct receipts with the original local rule validation, and the wire shape of the individual annual receipt stays the same.

The supported NIIT resource is rules/niit-2013-v1.json, SHA-256 3FAB782A08921243FEA5A55E1DA94F8AB94CB666E26F24EB5DEC405DCDB6956C. The new binding stores the actual bytes as UTF-8 content and validates them against the allowlisted version and digest. Trial and final federal pricing share one immutable TaxFundingCalculator and its frozen receipt validation context. Historical replay uses retained ordinary federal and NIIT rule inputs, re-executes the existing financial engine, and compares annual funding and economics, asset results, summary, and household evidence. The independent provenance carries the effective federal-only execution identity and retirement capability decision.

Focused tests check altered threshold and rate content, incorrect digest, missing content, unknown format, and conflicting annual receipt threshold. The production test reopens and replays a saved snapshot under an isolated class loader that hides the NIIT resource. It also confirms that the legacy local rule loader still fails when that resource is absent.

## Plan, publication and desktop workflows

Version 1 IndependentPlanTaxPolicy reuses the C4A option enums. Explicit F1 execution requires the existing certified Advanced retirement capability. State and NIIT are selected by the independent binding. No new Basic or Advanced annual calculation marker is generated. Old plans retain their original selection paths. The visible Assumptions and Application Settings controls are unchanged. A legacy mode change on an independently bound plan refuses.

The package-scoped controller entry takes a frozen plan and a ticket tied to the owner thread, plan identity, canonical inputs, revision, cancellation generation and projection epoch. The independent ticket has no global tax preference fence. Complete version 4 economic replay is required before the controller publishes accepted state. A canceled ticket and an unsupported estimator with NIIT ON preserve the previous accepted source.

Production tests exercise canonical acceptance, Save As and reopen, both History Swap directions with saved current and baseline snapshots, original projection IDs, repeated Save and Save As, departure to a new plan before reopening, frozen recalculation, the Results view, and its existing View PDF and Save PDF actions. The PDFs use the accepted source identity and report State income tax OFF and NIIT CALCULATED with actual liability. Legacy mode labels remain on legacy PDF paths. Independent current or baseline evidence closes the existing analyzer admission gate. F2 remains limited to separate authorization for independent Michigan history.

## Financial oracles

The fixed 2030 MFJ fixture uses a $294,240 Roth conversion and $5,760 of taxable annuity income. It retains AGI $300,000, federal taxable income $267,800, ordinary federal tax $49,468.00, NIIT $218.88, combined federal tax $49,686.88, Medicare $10,639.20, checking funding $45,926.08, ending investable assets $1,454,073.92, and zero state tax and RMD. A second accepted snapshot retains genuine calculated-zero NIIT.

The existing Basic estimator tests exercise funding of $5,023.81 in both years. Federal tax is $3,222.8572 and $3,222.856864. State tax is $1,800.95 each year. Closing IRA balances are $54,976.19 and $9,952.3828 and retained cash is $0.0028 and $0.003136. The adjacent lower funding cent is insufficient.

## Verification

IntelliJ bundled Maven ran offline with the repository-local cache. Build logs are under target/b5c4c-f1-*.log. The bounded selector SHA-256 is 57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9. The preserved selector excludes benchmark, performance, capacity, and specified long-running longevity and Monte Carlo suites. The bounded command passes the complete selector as -Dtest and sets -Dsurefire.timeout=1200.

| Run | Passed | Failed | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| Initial rule and financial checks | 27 | 0 | 0 | 0 |
| First production workflow | 1 | 0 | 0 | 0 |
| Initial expanded focused run | 500 | 1 | 55 | 0 |
| Expanded focused rerun | 556 | 0 | 0 | 0 |
| Bounded regression | 6,645 | 0 | 0 | 35 |
| Final workflow and rule verification | 2 | 0 | 0 | 0 |

The first expanded run exposed a misplaced JSON annotation on RetirementPlanSnapshot. Restoring the original null-mode omission fixed legacy snapshot reconstruction. The legacy test expectations and financial calculations stayed intact. The rerun used FrozenNiitRulesTest, IndependentTaxProjectionTest, NonqualifiedAnnuityFinancialTest, ProjectionPdfExportTest, ProjectionSnapshotPersistenceTest, ProjectionSwapTest, BasicEstimatedLiveProjectionTest, BasicEstimatedReplayContractTest, AdvancedStatePreservationBaselineTest, FederalOnlyExecutionTest, MichiganAttributedGoldenTest, ArkansasControlledWorkflowTest, LegacyDetailedStateHistoryFixtureTest, and RetainedProjectionCodecTest.

## F1 paths

- app/baseline/ProjectionInputs.java
- app/export/ProjectionPdfExporter.java
- app/export/ProjectionPdfReport.java
- app/projection/CompleteProjectionSnapshot.java
- app/socialsecurity/results/RetainedProjectionSnapshot.java
- domain/baseline/RetirementPlanSnapshot.java
- domain/model/RetirementPlan.java
- domain/projection/IndependentTaxProjection.java
- domain/projection/ProjectionEngine.java
- domain/tax/FederalTaxCalculator.java
- domain/tax/FrozenNiitRules.java
- domain/tax/IndependentPlanTaxPolicy.java
- domain/tax/NetInvestmentIncomeTaxCalculation.java
- domain/tax/NetInvestmentIncomeTaxCalculator.java
- domain/tax/TaxFundingCalculator.java
- persistence/AnalysisSnapshotCodec.java
- ui/controller/ApplicationController.java
- ui/views/ResultsSummaryView.java
- Test sources FrozenNiitRulesTest.java and ProjectionPdfExportTest.java
- This report

## Stop gate

All final Maven runs exited successfully. The 6,680 bounded cases include the original 35 skips, matching C4B by affected class and count. The final targeted run adds assertions for plan departure and reopen, refusal of tampered policy with a recomputed digest, missing rules, and recalculation using the restored frozen rule context. Production source stayed identical between the bounded run and this follow-up. This report is included in the F1 checkpoint. Commit and GitHub ref identities are verified after publication. No F2, C4D, estimator expansion, or analyzer enablement is in scope.
