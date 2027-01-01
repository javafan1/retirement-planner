# ROTH-TARGET-REPAIR implementation report

December 31, 2026 • Implementation and automated verification complete. January 1, 2027 update. Owner acceptance 7/7, zero differences, evidence and regression retention and limited historical incompatibility approved. See the [final certification](ROTH-TARGET-REPAIR-CERTIFICATION.md). [Decisions](STATE-RESTORE-3A-OWNER-DECISIONS.md) • [Evidence](ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md) • [Acceptance](ROTH-TARGET-REPAIR-NATIVE-WINDOWS-ACCEPTANCE.md)

## Certified entry and custody

Branch main. HEAD, local main, origin/main, live main and both peeled copies of `aledrix-state-restore-2b-certified` resolve to `3d46c5d9dc965e24190b4e093c3cdcda22241329`. The local type is tag. Local and remote annotated objects match `d74fffa6c58baef33715a770dbd301f6fc71a5b5`. Verified all three [2B](STATE-RESTORE-2B-CERTIFICATION.md) hashes and counts before implementation. The [financial record](ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md#permanent-comparison-and-history) gives entry and candidate hashes and admission counts.

Recomputed the [3A manifests](STATE-RESTORE-3A-NUMERICAL-AND-SOURCE-EVIDENCE.md#1-checkpoint-and-custody) before edits and after verification. All matched. The 41 protected status entries hash to `9911d6aeb6d04ad37f39e68ab2a05c84c7bc538ed2338e1eef95ba276f0985ab`. The three untracked 3A assessments in status format hash to `0d2f7367b6ea87f9bb8bcaf6ea82f61d748a1f8ddacdde107bc0f6c4f76b57cd`. Also matched 78 tracked samples including three owner edits, 20 2B samples, three readiness files, 42 other ignored files and 736 Maven cache files. The 144,580 original target files hash to `0c45a8eb24fde6a5394cbad7580aee2ba24e05fd87fc0045fe4e9dd7101f273f` excluding only the new isolated target/rtr directory. No private plan was used for financial analysis.

## Reuse audit and correction

Under `src/main/java/com/daviddunn/retirementplanner/`, the only production calculator caller is `domain/projection/ProjectionEngine.java`. RunPricing binds annual pricing and funding together. calculateProjectionYear applies RMD and spending before deciding fixed or targeted conversion. Lines 2372–2383 select funded settlement for Detailed attributable cutoffs and Estimator, or ordinary calculation for the remaining shared targets. Controlled Arkansas takes its separate proof branch. Standard targets use the published/projected bracket resolver. Execution limits the request to eligible same-owner transfers, prices actual conversion and funding and repeats from opening balances for Medicare as needed.

The 12 calculateConversion overloads in [RothConversionBracketFillCalculator.java](../src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionBracketFillCalculator.java) converge on the final overload at line 350. Its funded zero result determines initial room. It returns immediately for nonpositive room and calls iterate without a previous point otherwise. At the two first-trial prices documented in [3A](STATE-RESTORE-3A-NUMERICAL-AND-SOURCE-EVIDENCE.md#target-miss), the unbracketed correction becomes negative. The old guard then returned zero. The legitimate zero, scheduling, financial refusal and unavailable-capacity paths are distinct.

**Only iterate changed.** Save the initial funded room before capacity clamping. When there is no previous difference, the first trial is positive and its ordinary next step would be nonpositive, use (0, funded room) as the previous point. The current difference must then be negative. The existing sign-change interpolation has a nonzero denominator and proposes a point inside that bracket. Pricing continues through the existing callback. This supplies the missing lower observation without another tax evaluation. Existing positive first updates, terminal capacity and tolerance exits are unchanged.

The [Estimator precedent](TAX-CONFIG-B2-EST-RESTORE-6-ROTH-CONVERSION-INTEGRATION.md) already passes a previous difference into iterate through calculateFundedConversion. Its behavior, the shared transfer and attribution workers, portfolio selection for trials, final pricing and [Medicare settlement](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) remain unchanged. Unconditional seeding would also change ordinary overshoots with positive corrections. No universal search, arbitrary floor, extra iteration, new calculation service, Arkansas proof transfer or modification to funding objectives was needed. This bounded repair retains 100 iterations and absolute 0.01 taxable-income tolerance. It gives no general convergence or discontinuity guarantee.

## Historical impact

Before production edits, inspected the following paths under the same Java root and inventoried the synthetic financial histories.

* **Live and frozen inputs.** ui/controller/ApplicationController.beginIndependentTaxProjection freezes selection and inputs. app/projection/CompleteProjectionSnapshot.FrozenIndependentTaxInputs.execute selects scoped federal V10, Estimator, or IndependentTaxProjection.executeFrozen for V4. The shared engine also serves eligible legacy deterministic runs, baseline projections and delegated integrated financial calculations. Neither Basic nor Advanced was added to pricing. Fixed amounts bypass target search.
* **Evidence.** CompleteProjectionSnapshot.captureIndependentTaxPolicy and captureIndependentAnnual bind the original input document, rules, provenance, NIIT scope and actual years. app/socialsecurity/results/RetainedProjectionSnapshot supplies the annual graph. The matrix observed V4/16 federal, V4/21 Estimator and V4/1 Michigan, with existing Detailed forms 8, 9 and 22 for other profiles. Construction and restoreProjection call replayIndependentTaxPolicy, which executes frozen inputs and requires identical annual evidence, summaries, people and assets. A changed conversion fails that comparison even with identical frozen inputs. No new authority or schema.
* **Legacy distinctions.** Federal-only, frozen Advanced IRA, Basic estimated, federal Traditional IRA, applied scheduling, Roth succession and applicable spousal histories use their existing replay or validation branches. An ordinary false zero can conflict wherever those branches recompute the affected worker. Estimator and controlled proofs are unchanged. Other historical branches restore retained years without rerunning the target choice. Such a readable historical value remains the original value. An explicit new calculation can differ. No universal legacy compatibility claim.
* **Open and publication.** persistence/JsonRetirementPlanRepository loads editable inputs and the role manifest. ApplicationController.restoreProjectionSnapshots and restoreRole read components through ProjectionSnapshotComponents, AnalysisSnapshotCodec and the complete snapshot validator. A rejected role is explicitly unavailable with its reference retained. This differs from a valid but outdated result after input edits. A valid other role can still load. A fresh Current requires an explicit successful calculation. Publication retains owner, input and stale-work checks. Results and reports follow the accepted role.
* **Baseline and persistence.** getBaselineProjection requires the installed component for a bound ID. Comparison and Swap cannot silently substitute recomputed results for a missing role. Save and Save As revalidate referenced history, bindings and pins, including unloaded components, so a rejected Baseline or pinned result may prevent saving even after Current is recalculated. ProjectionHistoryRecovery covers a narrow historical federal Medicare mismatch. It does not authorize removal of target evidence. No baseline was detached or rewritten.
* **Analyzers.** Independent launches remain gated. Social Security-only uses its own benefit calculator. IntegratedSocialSecurityStrategyEvaluator, LongevityContinuationSession, MonteCarloAnalyzer and MonteCarloStrategyComparisonAnalyzer can consume eligible engine runs indirectly. Stored associations identify original projections and any alternative or pinned dependencies. A missing required component cannot serve as validated evidence. No association rewrite, analyzer admission, history migration or analyzer implementation.

The pre-edit inventory contained 119 archived 2B snapshots in target/sr2b/before, 64 lifecycle components in target/sr2b (32 IDs) and four protected 2A components (four IDs). No target election appeared in those inputs. After repair, all 187 files decoded and restored using the production codec. File counts include repeated role copies. Legacy analyzer fixtures are separate from deterministic Current/Baseline files.

**Observed conflict and disposition.** Saved new disposable Current histories A–D on certified production code before editing. Reopening those files on the repaired build rejected A and B as `Current (INDEPENDENT_REPLAY_EVIDENCE) unavailable. Component validation failed. Saved references were preserved.` C and D restored with unchanged input and annual digests. No existing affected accepted history was found within the named inventory. Other unexamined development histories are unknown. Keep the old files intact and explicitly calculate fresh inputs on separate copies. This follows existing pre-production handling. No compatibility change or separate historical decision is needed for the tested inventory. If an active rejected baseline or analyzer dependency emerges, preserve it and request owner review. Recreating a detached working plan forfeits old associations. Preserving execution of the old defect would add version-specific pricing and maintenance. Neither disposition was applied to existing files.

## Verification record

Temurin 25.0.4.1, bundled IntelliJ Maven, offline. Copied src, pom.xml, root and docs CSVs and the necessary synthetic samples into a fresh ignored `target/rtr`. Synchronized the edited source, tests and new samples there. The harness opens relative target files for writing and reconstructs earlier streams, so the entire Maven working directory was isolated. Keep this output until evidence disposition. No clean or replacement of the original streams.

From target/rtr the invocation for each selector was

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selector" test
```

| Log in target/rtr | Selector or group | Final distinct passes |
|---|---|---:|
| green.log | RothTargetRepairTest | 30 |
| cross.log | Cross-configuration selector below | 147 |
| workflow.log | AnalyzerAssociationStorageTest, IndependentTaxPolicyPersistenceTest, SurvivorIraRothExecutionTest#saveAsOpenAndSwapKeepSeparateAppliedSourcePolicies | 21 |
| workflow2.log | ProjectionPdfExportTest#rothTargetHistory | 4 |
| permanent.log | TaxCompatibilityTest | 1 |

```text
RothConversionBracketFillCalculatorTest,MultiOwnerRothConversionProjectionTest,ProjectedPortfolioRothConverterTest,EstimatorRothTest,MedicareSettlementTest,BoundedNiitProjectionTest,DetailedRetirementTest#scheduledFundedTargets+scheduledCapacityAndRefusals+scheduledSurvivor+originalRothFundedTargets+mixedSchedulesKeepBrokerageLimitsThroughBracketTrials+scheduledBenefitFunding+originalRothSuccession,SurvivorIraRothExecutionTest#targetSolverUsesSuccessorCapacityAndActualReceipt+legacyPolicyAndBeneficiaryTreatmentCannotSupplySuccessorConversion+originalSourcePriorityAndExhaustion+postRbdDeathPaysDeathYearMinimumBeforeReverseDirectionSuccession,ArkansasFundingCounterexampleTest,ArkansasTargetCertificationTest#realMfjRmdPoolsCreateDisconnectedFeasibleConversionRegions+terminalFractionAndRothFundingWorkAfterAllDeferredSourcesAreConverted,ArkansasProjectionIntegrationTest#discontinuitySurplusIsDebitedOnceAndSpentFromRetainedPoolAfterGrowth+originalTargetedCaseUsesTheActualEngineAndPostConversionBalances+futureLowIncomeRefusalStopsTheProjectionRatherThanAcceptingAPrefix+knownPensionQualificationAndSurvivorOwnerAreRequiredForBothDeathOrders
```

**203 distinct passing cases**, including one permanent comparison. No final failures, errors or skips. Results by suite in cross.log are 5 bracket calculator, 7 multi-owner, 14 transfer, 49 Estimator, 24 Medicare, 10 bounded NIIT, 21 Detailed, 4 survivor IRA, 5 Arkansas funding, 3 Arkansas target and 5 Arkansas integration. Counts exclude diagnostic observations, development reruns and the 3,095 individual attempts inside the comparison.

Development record. The initial red.log exposed a test-only identity comparison across independent frozen account instances. The new fixed-price comparison uses source values and explicit account type and owner checks. With the capacity case included, red2.log had exactly 12 numerical failures and 18 passes against certified production. Both targets failed on the six expected forms each. In workflow.log four new JavaFX cases expected the federal-only header on Detailed annual 1. Inspection of ResultsView confirmed independentTaxDisclosure is the actual header for that form. Only those four tests were repeated after correcting the new assertion. No existing assertion or evidence pin changed.

The four sample tests open writable copies, publish, Save, capture Baseline, change the first opening balance by 100, recalculate, Save As, replace the active plan, reopen and Swap both ways with Save and reopen. They compare IDs, frozen documents and annual graphs, load Summary, Yearly Details and the ledger, check transfer activity and compare extracted View and Save PDF text with injected preview and file destinations for three role states per plan. The owner subsequently reported all seven native acceptance groups passing. Scratch Probe.java, Matrix.java and Archive.java with pre.log, post.log, matrix.log and archive.log preserve supplemental controller observations and old-file replay checks under target/rtr.

## Scope and limits

The [financial matrix](ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md) covers Single, joint, both death directions, original and survivor sources, primary, spouse and joint funding, ordinary and survivor minima, pension and conditional income, retirement and cash products, both orders, all independent selections, strict and bounded NIIT and legacy controls. The permanent inventory retains all existing product families. The new numerical witnesses isolate IRA feedback. Product-specific tax and admission rules are unchanged. No exhaustive product-by-state or legacy-mode cross product was required. Owner-accessible withdrawals remain a modeling assumption. Actual employer restrictions and early-distribution penalties are outside the model. Brokerage gains and pension qualification remain bounded by existing policy.

Controlled Arkansas, unsupported schedules and analyzer gaps retain the [approved boundaries](STATE-RESTORE-3A-OWNER-DECISIONS.md). No broader certification or analyzer restoration was attempted. Consolidated bounded verification belongs to STATE-RESTORE-4 after this certified checkpoint.

## Exact task file inventory

Seven tracked edits and nine new project files, excluding the protected entry inventory and ignored verification output. No staging or Git history operations during implementation. The certification manifest adds the three original 3A assessments and final certification.

```text
AGENTS.md
docs/Roadmap.md
docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md
docs/TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md
docs/STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md
src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionBracketFillCalculator.java
src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/RothTargetRepairTest.java
docs/STATE-RESTORE-3A-OWNER-DECISIONS.md
docs/ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md
docs/ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md
docs/ROTH-TARGET-REPAIR-NATIVE-WINDOWS-ACCEPTANCE.md
docs/ROTH-TARGET-REPAIR-samples/A-13400.json
docs/ROTH-TARGET-REPAIR-samples/B-18000.json
docs/ROTH-TARGET-REPAIR-samples/C-1000.json
docs/ROTH-TARGET-REPAIR-samples/D-married.json
```
