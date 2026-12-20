# TAX-CONFIG-B2-G1F — Final federal succession restoration

**A. Certified for all 19 restored T01 comparisons.** On December 20, 2026, the owner confirmed that all five [native Windows acceptance cases](TAX-CONFIG-B2-G1F-NATIVE-WINDOWS-ACCEPTANCE.md) passed across ten saved roles. On December 19, 2026, the [T01 crosswalk](TAX-CONFIG-B2-G1F-T01-MODE-INDEPENDENCE-CROSSWALK.csv) reached **468/468 three-way matches** with 1,872 successful calculations. Certification covers G1F only. Consolidated bridge certification remains pending.

## Starting evidence and scope

HEAD, main, origin/main, remote main and both peeled `aledrix-tax-config-b2-g1e-certified` tags agreed at `2115b05e290961e893e4620e2a5144ed2cd3f390`. Both annotated objects were `18f8caf4b3e1d98c83d3874f48b64c07e77aa2b1`. The retained [G1E](TAX-CONFIG-B2-G1E-EXPANDED-EMPLOYER-SUCCESSION.md) ordered IDs, observations and three pre-edit streams matched the published hashes. The [G1E Windows procedure](TAX-CONFIG-B2-G1E-NATIVE-WINDOWS-ACCEPTANCE.md) supplied the lifecycle pattern. [Option B](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md), [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and the pre-production policy in AGENTS.md govern the work.

The crosswalk preserves all IDs, order, original fingerprints, prior classifications and initial refusals. Filter `G1FChange` for membership and `FirstG1EAlternateRestriction` and `FirstG1EBasicRestriction` for the two dispatch diagnostics. Occurrences are zero-based. The 10 paired BASIC oracles already belonged to the permanent register. The other two Part A controls and all seven Part B controls are supplemental.

## Part A — 12/12 groups, 24 new successes

Each uses `FEDERAL-ONLY-SURVIVOR-CONVERSION-ATTRIBUTABLE-RMD-V1`. The capability already supported the composition. The ordinary tax-source predicate excluded enabled conversions and sent both alternate variants to the BASIC restriction. The revised gate accepts the existing versioned schedule with ordinary IRA sources and no conditional benefits. The worker retains the election, chronology, mandatory settlement, age, source and destination checks.

| Stage | Exact legacy IDs, each prefixed with `L01-` | Groups | Scheduled sources and settlement |
|---|---|---:|---|
| G1F-1 | `FL-cutoff` | 1 | A1 spouse Traditional, A3 spouse Roth. Beneficiary. Permanent Stop triggers in 2040. |
| G1F-2 | `MI-scheduledOwner`, `MI-scheduledBen` | 2 | A1 to A3. Decedent and inherited RMDs excluded from the trigger. Owner uses retained cash in 2041. |
| G1F-3 | `FL-funded` | 1 | A1 to A3, Owner. Brokerage funds spending and tax. |
| G1F-3 | `MI-couplePrimaryDiesRmdConvertSched`, `MI-couplePrimaryDiesRmdConvertSchedBen`, `MI-coupleSpouseDiesRmdConvertSched`, `MI-coupleSpouseDiesRmdConvertSchedBen` | 4 | Continue. A1 to A3 after primary death, A0 to A2 after spouse death. Both elections. Pretax tax-funding feedback. |
| G1F-3 | `MI-couplePrimaryDiesFullNoBenefitSchedOwner`, `MI-coupleSpouseDiesFullNoBenefitSchedBen`, `MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner`, `MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen` | 4 | Continue. A1 to A5 or A0 to A4. Social Security with and without pension income. No separate tax withdrawal. |

Eight primary deaths, four spouse deaths and six of each election. The 12 independent BASIC oracles contain 40 years, 196 account-year balances, eight opening RMD records, ten beneficiary obligations, eight original Roth ownership events and 30 taxable conversion receipts. Six groups use separate tax funding in 13 years. All schedules select original sources only. The existing optional successor-source election remains distinct. Beneficiary balances and virtual employer rollovers cannot supply conversions. Ordinary spending access gives no conversion authority.

* **Cutoff.** In 2040 A0 pays $40,000 and A1 pays $10,000. Only A1 triggers the stop. The $20,000 annual schedule requests and executes zero both years. A0 owes $54,468.09 on $768,000 at 14.1 next year and A1 pays $9,957.81. Retained assets end at $102,225.192.
* **Attribution.** Both Michigan schedules convert $20,000 twice. The 2040 $40,000 decedent minimum and 2041 Beneficiary $42,666.67 on $768,000 at 18.0 remain paid and taxable. Owner has no 2041 minimum and uses $2,434.80 retained for Medicare plus $390 for tax. Both finish with $60,000 in A1 and $50,000 in A3. The funded Florida control draws $12,434.80 then $2,434.80 from Brokerage for ordinary needs and $2,840 then $390 for tax. Its taxable gain stays unknown.
* **Execution.** The eight Continue schedules convert $25,000 in each of 2035–37. In the four retirement-only portfolios the survivor pays $20,325.20 or $18,895.68 minimum in 2035. Tax funding $2,877.471696222224384 enters AGI $60,312.271696222224384, taxable income $28,112.271696222224384 and federal tax $2,877.47260354666692608. Owner pools minimums from 2036. Beneficiary retains separate obligations. In 2037 Owner spends $330.8048 retained and $673.190667874435072 pretax for tax. The crosswalk retains original decimal tokens, source occurrences and purposes.
* **Negative checks.** A separately configured beneficiary successor-source request refuses. Without the survivor destination the death-year $25,000 request produces zero actual and $25,000 shortfall. Existing tests protect age, account restrictions, employer virtual balances, schedule behavior and mixed funding. No comparison fixture changed.

## Part B — G1F-4 investigation

**All seven had the same two artificial restrictions.** The pre-change recheck matched all 28 G1E records byte for byte. Absent and ADVANCED first failed the BASIC gate. BASIC reported “The original Traditional IRA succession prerequisites are not satisfied.” at the year below. `FederalRetirementCapability.inspect` returned ORDINARY, `FEDERAL_COMPOSITION_UNSUPPORTED` and `UNSUPPORTED_POLICY_OR_ACCOUNT` for all 21 variants. Before admission the 21 fingerprints had zero intersections with the 3,051-row matrix or the full 3,063-fingerprint register including supplements.

`FederalRetirementDecision.assess` builds `SpousalIraRmdPolicy`. Its existing original Roth alternative required a null independent policy. This left no matching deceased Traditional source. Five controls have no Traditional IRA. The other two have only a living spouse's Traditional IRA. The legacy worker explicitly admits this Roth composition, checks the spouse and election, verifies the actual death and following year, and separately tests whether decedent pretax obligations exist. The Traditional prerequisite remains necessary for deceased Traditional positions. Requiring one to establish Roth own-account authority was unnecessary here.

### G1F-5 — 7/7 groups, 21 new successes

All rows use the exact prefix `L01-MI-`. Each retains the original $500,000 Roth IRA A0, has joint Checking A1, and restores through `FEDERAL-ONLY-STATE-LOCAL-OFF-MIXED-IRAS-V1`. The traditional election is recorded even when no traditional inheritance occurs.

| Control suffix | First BASIC refusal year | Traditional election | Disposition and Roth owner from following January |
|---|---:|---|---|
| `successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY` | 2027 | Owner | Restored, spouse 2028, age 50 |
| `successPrimaryDiesRmdPostReserveOwner-ROTH_IRA-PRIMARY` | 2036 | Owner | Restored, spouse 2037 |
| `successPrimaryDiesRmdPostReserveBen-ROTH_IRA-PRIMARY` | 2036 | Beneficiary | Restored, spouse 2037 |
| `successSpouseDiesRmdPostReserveOwner-ROTH_IRA-SPOUSE` | 2036 | Owner | Restored, primary 2037 |
| `successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE` | 2036 | Beneficiary | Restored, primary 2037 |
| `successPrimaryDiesRmdLateReserveComboOwner-ROTH_IRA-PRIMARY` | 2037 | Owner | Restored, spouse 2038, A2 remains spouse-owned |
| `successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY` | 2037 | Beneficiary | Restored, spouse 2038, A2 remains spouse-owned |

**Independent checks against legacy.** Over 30 years and 70 account-year positions, zero growth and $30,000 annual expenses imply $580,000 ending assets for the young household. In the four 2036 cases, $700,000 less two years each of $34,869.60 and $32,434.80 leaves $565,391.20. The two later deaths start at $950,000. Three two-person and two one-person Medicare years at $202.90 per person per month leave $780,521.60 after expenses. Dividing A2's prior balances by 24.6, 23.7, 22.9 and 22.0 with cent rounding yields $10,162.60, $10,119.72, $10,031.34 and $9,985.74. These fund expenses before Checking. A2 ends at $209,700.60 and A1 at $70,821. All federal taxes are zero. Tests check every annual balance and AGI.

**Authority and access.** The event in `rothSuccession.ownAccounts` supplies original occurrence, owner, survivor, date and principal. A Roth IRA has no Traditional RMD disposition or recipient. Its separate ownership event and ledger establish succession. No destination or employer rollover is needed. All seven transfer lists are empty. No new account, inherited Roth minimum, tax or cash arises. In a separate young-survivor test $30,000 reserve causes a death-year shortage. With $60,000, two subsequent qualified $30,000 debits leave $440,000 Roth and zero AGI. Existing employer transfer linkage and occurrence checks remain in force.

## G1F-6 — combined verification

| Measurement | G1E | Through G1F-3¹ | Final measured |
|---|---:|---:|---:|
| Three-way matches | 449 | 461 | 468 |
| BASIC only | 12 | 0 | 0 |
| All refused | 7 | 7 | 0 |
| Coverage | 95.9% | 98.5% | 100% |
| Calculations / observations | 1,827 / 1,872 | 1,851 / 1,872 | 1,872 / 1,872 |
| Expected refusals | 45 | 21 | 0 |
| Newly successful / unchanged | 0 / 1,872 | 24 / 1,848 | 45 / 1,827 |

¹ Intermediate totals apply the staged comparisons to G1E. The full 468-group probe ran once at the final boundary. All 76 observations from stages 1, 2, 3 and 5 recur exactly. All 468 legacy and 1,359 previously successful independent records matched G1E byte for byte. Zero supplemental errors.

**Equivalence.** Reused G1E's probe, fixtures, sessions, ledger and precision-preserving comparator under `target/b2g1f`. Each changed observation retained its exact previous frozen plan, fingerprint, preference and raw presence. Across independent variants only request identity, raw mode, resolution and derived digests differ. Annual records, numeric tokens, balances, events, obligations, sources, taxes, settlement, summary, people, non-investable assets, disclosures, ledger and deterministic replay matched. The 12 BASIC oracles stayed byte-identical. For all 19 the legacy raw graph also matched after verifying and removing exactly one legacy zero-gross, zero-taxable BASIC policy marker per year. Legacy V2 identifies the mode. Independent V4 binds the explicit OFF/OFF policy and omits financial-mode receipts. No financial tolerance or regenerated oracle.

The four retirement-only `RmdConvertSched` controls retain the G1E label difference. V2 reports taxable survivorship V1 by version. V4 derives it from actual taxable succession events and displays `Legacy (not modeled)` when there are none. These four have only Traditional and Roth IRAs. All independent labels match their BASIC oracles. V4's separate schedule banner remains empty as in G1E. The accepted schedule is frozen, the PDF reports its settings, and Details and the ledger show execution. In Part B inheritance and taxable-survivorship disclosures match legacy, including qualified treatment and the death-year restriction.

| SHA-256 verification | Value |
|---|---|
| G1E and G1F `cases.ids` | `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393` |
| G1E `cases.jsonl` | `C4B36D7136193CF51D6967DB3067B0E3D76B210743378730F66CD4BA3EE3EB2A` |
| G1F `cases.jsonl` | `9B6D7B18D9CAC65C94C9B5DFA359196BDC9CDBE6322C60F770A9E6F54EE20671` |
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

**Permanent harness passed.** All three measured streams match G1E and the pre-edit copies byte for byte. `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` checked the unchanged ApprovedAdmissions reversal chain. 3,095 attempts, 3,063 distinct, 1,588 successes, 1,467 expected refusals, eight inherited missing IRMAA brackets (two married separate, three head of household, three qualifying surviving spouse), zero new errors and zero permanent transitions. T01–T06 success/refusal totals remain 93/10, 50/57, 20/87, 0/103, 58/65 and 27/96.

**Current history.** Five production histories passed Save, Save As, close via new plan, reopen, deterministic restoration and both Swaps. Five restored originals passed JavaFX Summary, Details, ledger and Results View PDF and Save PDF using controlled callbacks. Corruption checks reject changed ownership, missing or incompatible election, chronology, schedule, RMD treatment, inherited amount, source, destination, taxable amount, funding, AGI, Roth effective date and principal. Input changes include recomputed digests. Cancellation and stale work preserve the previous result.

All ten roles replayed with installed government and NIIT resources hidden. Embedded government SHA-256 `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. The four cutoff and scheduled Beneficiary roles require the verified installed Single Life table `292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94`. All four refused both missing and altered tables. The other six replayed in both runs, including the Roth-only succession with a survivor Traditional IRA. No installed resource changed.

## Changed files and tests

Production files under `src/main/java/com/daviddunn/retirementplanner/` and tests under the corresponding `src/test/java/` tree are listed below. The other changes are this report, the crosswalk, Windows instructions and [roadmap](docs/Roadmap.md).

| File | Change |
|---|---|
| `domain/projection/IndependentTaxProjection.java` | Route supported OFF/OFF scheduled IRA and original Roth requests by capability. |
| `domain/projection/ProjectionEngine.java` | Use the shared pretax or employer predicate for the verified divisor route, including survivor schedules. |
| `domain/projection/SpousalIraRmdPolicy.java` | Reuse the original Roth request when OFF/OFF has no deceased Traditional source. Keep existing eligible products, elections, chronology and tax-source limits. |
| `app/projection/CompleteProjectionSnapshot.java` | Recognize the supported conversion stamp for frozen ownership reporting. |
| `domain/projection/IndependentTaxProjectionTest.java` | Cutoff, attributable minima, funding, beneficiary and destination negatives, young Roth access. |
| `ui/controller/T01FederalDispatchTest.java` | All 19 three-way profiles, legacy and independent checks, ownership, cancellation and desktop history. Former dispatch refusals now require successful financial evidence. |
| `persistence/ProjectionSnapshotPersistenceTest.java` | Extend corruption coverage to five G1F histories. |
| `ui/charts/ProjectionPdfExportTest.java` | Check restored views, ledger and both PDF commands. |

All Maven tests used the IntelliJ command and isolated repository in the acceptance guide with `-o`, `-Dtest` and `test`. Logs below are in `target/b2g1f`. Populations overlap.

| Log | Newly executed verification |
|---|---|
| `red`, `cutoff` | New cutoff method reproduced the two mode refusals. After routing, all nine checks including ScheduledRothConversionPolicyTest passed. |
| `sources` | Attribution test, SurvivorIraRothExecutionTest and RothConversionEligibilityPolicyTest, 66 passed. |
| `conversions`, `funding` | Scheduled dispatch, FederalOnlyExecutionTest, MixedFederalRestorationTest and funding, initially 246/249. Corrected a test assumption about unknown Brokerage gain and verified AGI. All three funding reruns passed. |
| `original` | Original Roth access, seven comparisons, refusal guards, RothSuccessionHistoryTest and RothSuccessionGrowthTest, 20 passed. |
| `lifecycle`, `native` | 47/49 initially. An invalid enum was rejected before the replay test could run. Omitted the required election to exercise replay rejection. All 23 native preparation, corruption and destination checks passed. |
| `focused`, `permanent` | **1,309 focused tests passed**, zero failures, errors or skips. One permanent harness passed separately. |
| `s1` through `s5`, `cases`, `check`, `isolated` | Staged probes, refusal investigation, complete comparison and resource isolation passed. Recheck retained evidence with `node target/b2g1f/build.cjs cases`. |

The exact final focused selector is also saved as `focused.selector`.

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions+restoredSuccessionUsesBothResultsPdfActions+independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence+ordinaryIndependentSuccessionRejectsFalseEvidence+federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest,AccountProjectionLedgerTest,SinglePersonAccountProjectionLedgerTest,ProjectionYearDetailsOrganizationTest,SpousalSuccessorOrdinaryWithdrawalTest,SpousalIraDeathYearExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,IndependentFederalRestorationTest,BoundedNiitProjectionTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest,RetirementOwnershipResolverTest,EmployerPlanRmdServiceTest,Spousal401kRolloverExecutionTest,SpousalBeneficiary401kRmdExecutionTest,SpousalPostRbd401kExecutionTest,SpousalPostRbd401kOwnerExecutionTest,CombinedSpousalExecutionTest,FederalOnlyDesktopHistoryTest,RothEmployerSuccessionExecutionTest,RothSuccessionHistoryTest,RothSuccessionGrowthTest,SpousalRothRolloverLinkageTest,EmployerRothAvailabilityTest,SurvivorIraRothExecutionTest,ScheduledRothConversionPolicyTest,RothConversionRequestTest,RothConversionRequestJacksonTest,RothConversionExecutorTest,RothConversionDestinationServiceTest,RothConversionBracketRoomCalculatorTest,RothConversionBracketFillStrategyTest,RothConversionBracketFillCalculatorTest,RothConversionTargetBracketResolverTest,RothConversionProjectionTest,MultiOwnerRothConversionProjectionTest,RothConversionPersistenceTest,TaxFundingCalculatorTest,StateTaxFundingFeedbackTest,SpousalIraRmdExecutionTest,TaxIncomeSourceAttributionTest,IncomeSourceAttributionProjectionTest
```

## Boundaries and next decision

The reusable path is `FederalRetirementCapability` and `FederalRetirementDecision` through `FederalRetirementIntegration`, `projectFederalOnly`, `SpousalIraRmdMembership`, `RothEmployerSuccession.federalOriginalRothIra`, existing conversion and tax-funding workers and frozen V4 replay. Only admission and reporting selection needed extension. **No demonstrated V11 need.** Annual schema 16 already captures the required occurrences, ownership events, settlement and conversion receipts. No formula, new policy, migration, new schema, authority or retirement of historical infrastructure was needed.

These are married spousal events. Single households cannot produce them. The 19 controls exercise Traditional IRA, Roth IRA, Checking and Brokerage. Other products, pensions including survivor benefits, conditional income, both analyzer paths, state methods and NIIT retain existing regression coverage. No new analyzer, state or NIIT admission is claimed. All controls start January 1. Owner accessibility and qualified Roth treatment are model assumptions. Actual plan access, early penalties, qualification clocks, basis and inherited Roth beneficiary schedules remain outside the model.

**Regression decision.** No full bounded or unfiltered Maven run at this incremental boundary. The changes select existing OFF/OFF workers and the frozen ownership resolver. Shared settlement, conversion eligibility, succession timing, evidence meaning and serialization are unchanged. Focused numerical and lifecycle coverage, all permanent streams and the complete T01 comparison address these risks. Full consolidated bridge certification remains mandatory before B3.

Protected inventory checked against 94 pre-edit hashes including 21 owner files, 44 earlier TAX-CONFIG files, AGENTS.md, modeling policies, pom.xml and 26 resources. All 41 existing local tags were unchanged at implementation verification.

Investigation of the strict T02 SEP evidence gap requires separate authorization before wider NIIT and state dispatch. The 51 proposed transitions, four NIIT conflicts, B3, licensing, analyzer restoration, basis, taxable distributions and further products remain deferred.
