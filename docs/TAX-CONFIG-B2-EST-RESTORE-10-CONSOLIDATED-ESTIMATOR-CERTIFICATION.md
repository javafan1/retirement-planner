# EST-RESTORE-10 · Consolidated State Tax Estimator certification

**28 December 2026 · Owner certified EST-RESTORE-10. Deterministic estimator restoration gate closed.** The verified scope is deterministic independent ESTIMATOR with NIIT OFF (T03) or ON (T04). All previously supported scenarios in the certified inventories remain supported. No new admission, financial assumption, production code, rule, authority, schema, migration or analyzer path. The original bounded invocation failed. See [regression and targeted closure](#regression-and-targeted-closure) for the separate results.

**Entry gate passed.** The [pension report](PENSION-NIIT-RESTORE.md) and annotated tag `aledrix-pension-niit-restore-certified` record owner acceptance of four Windows checks. Local and remote tag objects matched `ffcfb8a0e2744599f8ea5f0b3b157182e1c74567`. Both peeled to `67ddf362deedcbd14dd52c795d4ef44ee9cfae19`, matching HEAD, main, origin/main and live remote main. The tracked tree started clean. Reference streams were saved and verified before execution.

| Primary inventory | Calculated | Refused | NIIT evidence |
|---|---:|---:|---|
| T03 | 94/107 | 13 | Omitted |
| T04 | 79/103 | 24 | 61 strict and 18 bounded |
| T02 preservation control | 79/103 | 24 | 61 strict and 18 bounded |

## Deterministic coverage

| [Matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) | Evidence on the certified implementation |
|---|---|
| H01–H06, X01–X04, X06 | Single and married, both living and either death. January 1 changes payees, ownership and Medicare coverage. Joint filing through death, Single thereafter. Reviewed residence, rate and inclusions continue. One annual household deduction, indexed when selected, zero floor and cent rounding. |
| A01–A11, A14–A20, R01–R14 | All 18 executable products, single and mixed. Individual retirement ownership and primary, spouse or joint taxable holdings. Prior December and prepaid opening evidence, IRA pooling, separate employer minimums and death-year payment. Both Traditional elections, employer rollovers, Roth ownership and designated transfers. Mixed RMD $72,000 then $92,035.59 Owner or $103,405.39 Beneficiary. |
| C01–C16 | Required distributions and spending precede eligible same-owner conversions. Fixed, 12/22/24% and custom funded targets. Original priority, availability, shortfalls, consent, continue/skip/stop schedules. Opted-in eligible Owner IRA successors from the following year at 59½ on January 1. No Beneficiary or employer-successor conversion. |
| I01–I11, N01–N06 | Gross retirement, spousal and survivor Social Security enters cash once. State inclusion uses its federal taxable part. Ordinary and survivor pensions enter MAGI under the [unverified pension assumption](PENSION-NIIT-RESTORE.md). T03 covers supported conditional payments, lumps and V1/V2 annuity recovery. T04 retains eligible life principal exclusion and requires V1 annuity evidence. Only the taxable annuity portion enters investment income in the positive controls. Separate premiums remain expenses. |
| F01–F07, F11 | Income and RMD cash, retained assets, then actual taxable-first or tax-deferred-first payers for spending and taxes. Both federal and state reprice with taxable draws, conversions and same-year Medicare retries. Accepted premium charged once. Surplus retained once. Shortages still fail. |

The [Michigan funding controls](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md#financial-examples) give tax debits of $62,436.88 and $96,146.66 respectively, including $218.88 NIIT in federal tax. One cent less fails coverage. In `I04-FL-positivePension` the $36,000 pension raises MAGI to $336,000. NII stays $5,760, NIIT $218.88, combined tax $58,326.88, Medicare $10,639.20 and Brokerage tax funding $38,566.08. No inference of verified pension qualification.

## Remaining estimator restrictions

Use the suffixes below after `I03-MI-` or `I04-MI-`. Each column counts each refusal once. The paired T01 and T02 controls retain the corresponding 10 and 24 restrictions, respectively, with route-specific diagnostics.

| Matrix and reason | Exact suffixes | T03 | T04 |
|---|---|---:|---:|
| L02 · missing, draft or wrong residence review | `noReview`, `reviewDraft`, `reviewMismatch` | 3 | — |
| H07 · unsupported cohort | `couplePrimaryDiesOldRmd` | 1 | 1 |
| R05–R09 · required election absent | `missingElection` | 1 | 1 |
| C06–C11 · enabled succession conversion lacks V1 schedule | `couplePrimaryDiesRmdConvert`, `couplePrimaryDiesRmdConvertBen`, `coupleSpouseDiesRmdConvert`, `coupleSpouseDiesRmdConvertBen`, `couplePrimaryDiesFullNoBenefitOwner`, `couplePrimaryDiesFullNoBenefitNoPenBen` | 6 | 6 |
| C06, I07 · both missing schedule and taxable conditional succession | `couplePrimaryDiesFullOwner`, `coupleSpouseDiesFullBen` | 2 | 2 |
| I07, N06 · other taxable conditional succession | `couplePrimaryDiesCondDeath`, `coupleSpouseDiesCondDeathLump`, `couplePrimaryDiesCondDate`, `couplePrimaryDiesFullSchedOwner`, `coupleSpouseDiesFullSchedBen` | 0 | 5 |
| I04–I05, N06 · unclassified taxable conditional income | `singleCondAge`, `singleCondDate`, `singleCondLump`, `coupleCondToSpouse`, `couplePrimaryDiesNoExposureCondDeath`, `couplePrimaryDiesNoExposureCondDate`, `couplePrimaryDiesNoExposureCondDeathLump`, `coupleSpouseDiesNoExposureCondDeath` | 0 | 8 |
| F07, N04 · retained growth alone cannot select bounded NIIT | `singleSurplusGrow` | 0 | 1 |
| **Expected refusals** | **No new exclusions** | **13** | **24** |

T03 has 93/103 common calculations plus `I03-CA-estCA` and the three review checks. T04's five overlapping pension cases are the four Full cases with conditional income and `couplePrimaryDiesFullNoBenefitOwner`. Their other restrictions still apply. The eight [X05 invalid filing attempts](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#x05--exact-validation-transitions) remain pre-publication refusals (two Married Filing Separately, three head of household, three qualifying surviving spouse). No new IRMAA schedule.

**Other limits.** The [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) assume authorized owner access for spending and taxes. Actual restrictions and penalties are unmodeled. Exposed succession requires a following year and supported combinations. No annuity with exposed succession (I11), V2-only NIIT (I09), private or special pension qualification (N06), or standalone inherited/third-party payout (A12–A13, H08–H10). PENSION-QUALIFICATION stays low priority and unscheduled. Other conditional classifications require separate approval. INHERITED-IRA needs beneficiary rules. BASIS and INVEST-INCOME retain unknown gains and unclassified investment income (F08–F10, N04–N06). Bounded exclusions preserve economic balances and disclose Brokerage, cash or retained growth. No fallback after strict failure. No prior certified support was lost. History outside the named evidence is unknown.

## Regression and targeted closure

This was the deferred consolidation point. The federal run predates the combined estimator, funding, persistence and desktop changes. The register alone cannot verify all those interactions. One offline IntelliJ Maven invocation used Temurin 25.0.4.1 and the unchanged [approved selector](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#reproduction), file SHA-256 `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`. No additional exclusions. The permanent harness and estimator inventories ran inside it.

| Fresh execution | Run | Passed | Skips | Failures | Errors | Exit |
|---|---:|---:|---:|---:|---:|---:|
| Bounded, 729 classes | 7,971 | 7,927 | 35 | 5 | 4 | 1 |
| Succession and unchanged layout | 34 | 31 | 0 | 0 | 3 | 1 |
| PDF and legacy dialog methods | 4 | 4 | 0 | 0 | 0 | 0 |
| Layout, software rendering | 3 | 2 | 0 | 0 | 1 | 1 |
| Layout, alternate JVM compilation and GC | 3 | 0 | 0 | 0 | 3 | 1 |
| Layout, separate default Maven process | 3 | 0 | 0 | 0 | 3 | 1 |
| Layout, JUnit class in a fresh JVM | 3 | 1 | 0 | 0 | 2 | 1 |
| Layout, final three JUnit processes, one size each | 3 | 3 | 0 | 0 | 0 | 0 |

The rechecks overlap. Each of the 7,936 non-skipped cases has a pass after including targeted results. The full bounded command still has exit code 1.

* **Two superseded pension refusals.** Targeted probes confirmed strict ordinary pension cash stops at death and the bounded positive control retains the approved $218.88 with an additional employer account. Both refused private and special origins. `FederalSuccessionCapabilityTest` now asserts the certified success and unsupported origin in each family, retaining conditional, Brokerage, missing rule and wrong scope checks. All 31 passed.
* **Three PDF failures and one dialog error.** The old test expected all T04 attempts to be unsupported. `ProjectionPdfExportTest` now checks the precise review refusal before continuing through history and both PDF actions in all three raw forms. `CalculationModeUiTest` checks the current domestic standard-deduction text and the explicit legacy source restrictions. All four passed. No production changes or regenerated financial expectations.
* **Three JavaFX timeouts.** The unchanged `LongevityWeightedIntegratedLayoutTest` timed out measuring wrapped labels in the FX task. Software rendering passed 1180×820 and 900×650. A further default Maven layout run timed out on all three and standalone JUnit class execution timed out on the last two. **All three passed separately** under JUnit Platform 1.12.2 in fresh Windows Java processes (1180×820 in 6.694 s, 900×650 in 6.581 s, 1366×768 in 5.865 s). No test, timeout or assertion changed here. The class remains timing-sensitive. The samples do not establish a cause.
* **Inherited exceptions.** All 717 prior classes remain, with unchanged skip counts by class and 12 additional classes. The [35 skips across 23 classes](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#measured-results) match G2D-R3. Separate from those skips, the selector still excludes both unresolved `StateTaxPerformanceAuditTest` cases, `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. Neither was run or cleared.

<details>
<summary>Exact selectors and evidence locations</summary>

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$bounded = '*,!*BenchmarkTest,!*PerformanceTest,!*PerformanceAuditTest,!*Capacity*Test,!LongevityWeightedProductionDistributionTest,!LongevityIntegratedCharacterizationTest,!LongevityEquivalenceValidationTest,!LongevityEquivalencePrefixCharacterizationTest,!LongevityWeightedPrefixEquivalenceTest,!LongevityWeightedIntegratedStrategyComparisonTest,!ArkansasLongevityValidationTest,!MonteCarloMortalityDistributionTest,!NoIncomeTaxIntegratedAnalysisTest,!SinglePersonMortalityAnalysisTest,!AnalysisSnapshotMeasurementTest,!MonteCarloExpenseGeneratorTest'
& $maven -o $repo "-Dtest=$bounded" test
& $maven -o $repo '-Dtest=FederalSuccessionCapabilityTest,LongevityWeightedIntegratedLayoutTest' test
& $maven -o $repo '-Dtest=ProjectionPdfExportTest#independentNiitSurvivesProductionHistoryAndBothPdfActions,CalculationModeUiTest#addingFirstAnnuityToLegacyInputsDisclosesProspectiveGuardedNiit' test
$layout = '-Dtest=LongevityWeightedIntegratedLayoutTest'
& $maven -o $repo $layout '-DargLine=-Xms1024m -Xmx2048m -Dprism.order=sw' test
& $maven -o $repo $layout '-DargLine=-Xms2048m -Xmx2048m -XX:+UseParallelGC -XX:CompileThresholdScaling=0.4 -Dprism.order=sw' test
```

Local `target/est-restore-10` retains the corresponding `bounded`, `succession-layout`, `desktop`, `layout` and `layout-jit` logs, reference files, supplemental probes and comparisons. The default isolated Maven check used `& $maven -o $repo $layout test` in a hidden process with redirected logs. The standalone JUnit checks used the compiled classes with `-Xms1024m -Xmx2048m -Dprism.order=sw`. Direct diagnostics for invocation 3 timed out with those flags, with 100% scale, and with serial GC and ScriptMapper inlining. A launcher syntax error before discovery ran no tests. The full standalone class used `selectClass`. For the final separate passes, `LayoutCheck.java` used `selectUniqueId` in a fresh hidden process per index, with standard streams redirected. All three indices were required.

```text
[engine:junit-jupiter]/[class:com.daviddunn.retirementplanner.ui.socialsecurity.LongevityWeightedIntegratedLayoutTest]/[test-template:fullContentCollapseKeyboardAndBoundedTable(int, int)]/[test-template-invocation:#N]
```

Use N = 1, 2, 3. See `isolated1.log`, `isolated2.log` and `isolated.log` respectively.

</details>

## Permanent comparison and supplements

**Zero unexplained differences.** `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` ran once. The 3,051 primaries produced 1,764 calculations and 1,287 expected refusals. Twelve supplements added 10 and 2, giving 3,063 distinct inputs. The 32 aliases added 30 and 2. **3,095 attempts, 1,804 calculations, 1,291 expected refusals, zero execution errors.** Primary calculations for T01–T06 were 93/103, 79/103, 94/107, 79/103, 58/123 and 27/123. T02 and T04 each retain one positive and 60 zero strict cases, plus two positive and 16 zero bounded cases. Positive suffixes are `MI-positiveClean`, `FL-positive` and `FL-positivePension`.

| SHA-256 | Current, byte-identical to the pension reference | Reconstructed EST-RESTORE-9/R1 |
|---|---|---|
| Financial | `607c44943d848ef652a3e246501c56fdc42fb88e3c9a2419ef64428b13d2ef34` | `65ad9229fc796f596c58776d1a0a70e9cb7709b2eb38977b6f29d49a51713f72` |
| Policy | `c810d6958e9533ce0a83f2df77b22ef0629ff7192d7bb5791ea3b2378ac76813` | `b2b11c5a5f07080b218d54d5c9cbb07ae93f2d3f15c553f8af5899e8ccc503d2` |
| Capability | `82ec338c99184d6c1f871f151cef15f154711685c770913c57c3eb088ddaeb37` | `62a7768b2cba08f958b1e41939e5393c716a9422b0630b4770345d7966768022` |

The unchanged [harness](../src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java) reversed only the approved pension transitions, then checked all three streams at EST-RESTORE-8 through 1, G2B, G2A/G1H-4, G1H-3 and the B2-E, B2-D and B1 checkpoints. Joining the [G crosswalk](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) to reconstructed G1H-3 matched all 1,340 legacy fingerprints, authorities, schemas, inputs, evidence, ledger and replay digests. All still calculate today, including 109 detailed state references with NIIT OFF and 294 with NIIT ON. Historical Medicare differences use the existing approved reversal. No state transitions were taken.

* **In-suite inventories.** `EstimatorRestorationTest#reviewedSinglesMatchHistoricalInputsAndCurrentLegacyExecution` compared 103 historical V3 singles across 50 residences with 309 V4 runs, 618 annual comparisons. `#marriedCandidatesUseIndependentExecutionAndPreserveLegacyBoundary` covered all 25 C23 candidates. Both preferences and absent, Basic and Advanced forms are covered across the controller, financial and desktop suites. Explicit policy governs execution.
* **Separate federal inventories.** Reused the [G2D-R3 probes and files](TAX-CONFIG-B2-G2D-R3-ORDINARY-FEDERAL-ROTH-SCHEDULING.md) once against current classes. The two `Probe` mains used `supp/cases.ids` (T01, 468) and `niit.ids` (T02, 366). `Cash` covered 24 groups and `Mixed` 28. All four files matched the [published digests](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#one-consolidated-comparison) byte for byte. `Gap` preserved 17 further groups, bringing the total to 903 groups with three explicit variants each. The additional 44 former T02 refusals were checked in absent and Basic forms. Only the 20 certified pension IDs per form now calculate, with matching receipts, authority, evidence, ledger and replay. The other 48 observations still refuse. The adapted local probe checked these transitions against the saved pension reference. The current Gap file hashes to `8215d1c6e9108c54d4b103b77afee53e39e5d9de0f774d57c65bd045028ec528`. Restoring just the 40 verified prior refusal records recovered `9983908352d487e3c9eb82cfc33d61214e63813a97fc7378452cc190de0559af`. These groups overlap the register.

## Current lifecycle and Windows evidence

L01–L09 retain the [7A–7C and R1–R3 corrections](TAX-CONFIG-B2-EST-RESTORE-7-SPOUSAL-RETIREMENT-SUCCESSION.md), [strict T04](TAX-CONFIG-B2-EST-RESTORE-8-STRICT-NIIT.md), [bounded T04 and R1](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md) and pension behavior. Legacy opt-in, explicit Apply then Recalculate, refusal retention, valid Baseline saves and consent-only recovered copies remain distinct. V4 with annual 21 freezes plan, review and applicable rules. Current, Save, Save As, Close/Open, Baseline, both saved History Swaps, replay and tamper rejection retain selected identities. Summary, Yearly Details, ledger, View PDF and Save PDF follow the selected evidence.

The bounded run includes 33 estimator desktop, 38 restoration, 5 history repair, 2 recovery, 13 independent persistence and 71 snapshot persistence cases. Two additional standalone calls to `EstimatorRestorationTest.changedReviewOrCancellationCannotReplaceAcceptedHistory` passed for `I04null-MI-couplePrimaryDiesPension` and `I04adv-MI-all18Ben`, extending stale/cancel and saved Swap checks to both NIIT scopes. Existing associations passed in `MonteCarloProjectionAssociationTest` (8) and `Phase12EAssociationTest` (21). Z01–Z04 retain original pins and dependencies within existing support. No expansion of analyzer execution or certification.

**Windows acceptance.** The owner accepted reuse of the prior native Windows confirmations linked in the [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), including 7-R3 recovery, all eight [9/R1 checks](TAX-CONFIG-B2-EST-RESTORE-9-NATIVE-WINDOWS-ACCEPTANCE.md) and all four [pension checks](PENSION-NIIT-RESTORE.md#native-windows-acceptance). No new native run is needed on this unchanged production tree. Only if a subsequent change affects the workflow, use a disposable `I04-FL-positivePension.json` copy. Recalculate, save ON as Baseline, apply OFF and recalculate. Save, reopen and Swap twice. Verify $218.88 versus unmodeled NIIT, selected IDs, ledger and both PDF actions.

**Owner decision, 28 December 2026.** The owner accepted all 3,095 permanent comparisons (1,804 calculations, 1,291 expected refusals, zero unexplained differences), the three unchanged pension reference fingerprints and all protected predecessor reconstructions. The owner accepted the original bounded exit code 1 and targeted closure. The bounded run passed 7,927 cases. Targeted rechecks supplied the remaining nine passes, covering all 7,936 non-skipped cases across executions. The 35 inherited skips, JavaFX timing sensitivity and two separately excluded performance audit exceptions remain disclosed and accepted. Both audit exceptions remain open. Prior Windows acceptance applies because production code did not change. No tests were rerun for this checkpoint.

**Scope and next step.** Certification closes deterministic T03/T04 restoration within the documented limits. The [approved sequence](Roadmap.md#dependency-order-after-r4e-d) places STATE-RESTORE-1 next, then B3A before detailed state implementation. Both await separate direction. No detailed state admissions or analyzer expansion are authorized.

**Changed files.** This report, [project roadmap](Roadmap.md), [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv), [policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and three tests under `src/test/java/com/daviddunn/retirementplanner/` — `domain/projection/FederalSuccessionCapabilityTest.java`, `ui/charts/ProjectionPdfExportTest.java` and `ui/views/CalculationModeUiTest.java`.
