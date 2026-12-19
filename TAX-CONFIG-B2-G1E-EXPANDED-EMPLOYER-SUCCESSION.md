# TAX-CONFIG-B2-G1E · Expanded employer succession

**Certified for 57 T01 expanded employer succession comparisons.** On December 19, 2026, all 57 targeted independent BASIC results matched raw mode absent and ADVANCED. The [crosswalk](TAX-CONFIG-B2-G1E-T01-MODE-INDEPENDENCE-CROSSWALK.csv) now has 449 three-way matches out of 468 (95.9%). The owner confirmed on December 19, 2026, that all four [native Windows acceptance cases](TAX-CONFIG-B2-G1E-NATIVE-WINDOWS-ACCEPTANCE.md) passed.

## Starting point and membership

HEAD, main, origin/main, remote main and both peeled `aledrix-tax-config-b2-g1d-certified` tags agreed at `26a88f1ddd8bad45cabf1a654af7d06c22f03b2f`. Both annotated tag objects were `938af653bed7b7db8b7a0a6e9c91d36614633ef1`. Verification used the [G1D report](TAX-CONFIG-B2-G1D-REMAINING-ORDINARY-EMPLOYER-SUCCESSION.md), [G1D ordered controls](TAX-CONFIG-B2-G1D-T01-MODE-INDEPENDENCE-CROSSWALK.csv), their retained observations and the three pre-edit streams. Prior [Windows acceptance](TAX-CONFIG-B2-G1D-NATIVE-WINDOWS-ACCEPTANCE.md) covers G1D alone.

Selection used G1D `BASIC_ONLY`, actual worker `FEDERAL-ONLY-EXPANDED-EMPLOYER-ACCOUNTS-V1` and supported composition. Original occurrences and retained events determined the stages. The two MI all18 cases are paired. The other 55 are supplemental. Each row has one legacy control and three independent variants.

| Stage | Exact legacy control membership | Restored | New alternate successes |
|---|---|---:|---:|
| G1E-1 | `L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY` | 1/1 | 2 |
| G1E-2 | `L01-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY` and the corresponding `ComboBen` | 2/2 | 4 |
| G1E-3 | `L01-<state>-all18Owner` for each of the 50 states, plus `L01-FL-all18Ben`, `L01-MI-all18Ben`, `L01-FL-all18SpouseDiesOwner`, `L01-FL-all18SpouseDiesBen` | 54/54 | 108 |

The 54 mixed portfolios also have simultaneous minima. Each is counted once in G1E-3 because each carries three designated Roth transfers. The crosswalk retains G1D order, original fingerprints, prior classifications and first restrictions. Filter `G1EChange` for the exact four IDs per group. Position indices start at zero. Opening evidence gives occurrence, year, prior balance and already distributed. Obligations identify source, year, prior, divisor and amount. Roth transfers give source, destination, date, amount and receiving principal before and after each credit. Authority records the original source and destination IDs, decedent, survivor and version. New evidence columns are blank where inapplicable.

## Reuse and production changes

The [Option B plan](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md), [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and pre-production compatibility policy apply. All three changes are under `src/main/java/com/daviddunn/retirementplanner/`.

* `domain/projection/IndependentTaxProjection.java` extends the existing OFF/OFF supported-composition predicate. A single pretax employer family can now be governmental 457(b) with Checking and an optional survivor Traditional IRA. For mixed Roth portfolios the new route requires actual financial exposure in a deceased owner's expanded designated Roth plan and surviving original Roth IRA ownership. Original Roth IRA succession remains separate. Ordinary tax sources still exclude enabled conversions and conditional benefits. The two former alternate-mode refusal examples in the dispatch test now have positive financial comparisons. Conversion refusals remain asserted.
* `domain/projection/ProjectionEngine.java` uses its existing pretax employer predicate for the verified post-RBD rollover divisor path. This includes the governmental plan even without a 401(k) or 403(b). Beneficiary execution continues to use the verified table.
* `app/projection/CompleteProjectionSnapshot.java` recognizes the expanded worker's supported V4 OFF/OFF stamp for frozen ownership reporting. This includes accepted BASIC history. Occurrence matching, frozen rules, original product references and retained rollover events feed the existing resolver.

The controller retains the explicit independent inputs. `FederalRetirementCapability.inspect` and completed decisions agreed. `FederalRetirementDecision`, `SpousalInheritanceAdmission` and `FederalRetirementIntegration` retain the election, exposure, chronology, opening and tax-source checks. `projectFederalOnly` uses the existing expanded worker, `SpousalIraRmdPolicy`, `SpousalIraRmdMembership`, ownership resolver and withdrawal allocator. `RothEmployerSuccession.federalRothEmployer` verifies each source with `SpousalRothRolloverLinkage.requireAuthorizedDestination`. No mode assignment, fixture dispatch, input substitution or fallback retry occurs in production.

**No demonstrated need for V11.** Existing V4 binds original documents and government rules. Annual schema 20 retains individual occurrences, opening evidence, balances, successor receipts, separate obligations, virtual rollover amounts and linked Roth transfer events. Restoration verifies the same execution against accepted annual data. No missing event, new formula, policy, reader, writer, migration, schema or dependency was required. No historical infrastructure retired.

## Financial evidence

All 57 start married, with 55 primary deaths and two spouse deaths, 53 Owner and four Beneficiary elections. Joint assets pass to the survivor at death. Retirement positions retain individual original owners. The 57 BASIC controls contain 122 years, 2,198 account-year balances, 432 opening RMD records, 545 successor RMD receipts, 218 employer obligations, three inherited IRA obligations, 206 virtual pretax rollover events and 162 Roth transfers. Amounts below are dollars. Full precision remains in the comparisons.

* **G1E-1.** The $500,000 governmental plan is unavailable for ordinary spending at primary death in 2027, before RBD. No minimum. On January 1, 2028 the survivor takes virtual IRA treatment within A0. Joint Checking starts at $200,000 and funds $30,000 per year. Separate tests mirrored the death and reduced the reserve in a dedicated primary-death funding test. With $60,000 exhausted through death, A0 funded $30,000 spending and $1,613.6357854412800000 tax withdrawals in each of 2028 and 2029 across the three modes. Expanded accounts already allow ordinary access without the older access correction stamp. The certified comparison inputs were untouched.
* **G1E-2.** No opening RMD record. Prior projected December 31 balances govern. The 2037 death-year governmental minimum of $20,062.68 and survivor IRA minimum of $10,031.34 total $30,094.02. Checking funds $2,340.78. In 2038 the original plan first pays $34,870.85 on $439,372.68 at divisor 12.6. Owner rolls the remaining $404,501.83 and A0 then pays the pooled $9,985.74. Beneficiary retains a separate plan and A2 pays $9,985.74. The respective totals `44856.59000000000000` and `44856.59` matched their own oracles. Both elections also passed mirrored spouse-death tests.
* **G1E-3.** Each portfolio has 20 occurrences across 18 products. In 2040 eight decedent opening records have zero previous distribution. Traditional, Rollover, SEP and SIMPLE IRA balances of $202,000, $202,000, $20,200 and $20,200 pool for $22,000 from A0. A2 401(k) pays $20,000. A3/A4 separate 403(b) contracts and A8 governmental 457(b) each pay $10,000. Death-year RMD is $72,000, federal tax $4,280. Seven joint Brokerage, cash and other taxable positions remain identifiable.
* **2041 minima.** At 14.8 the prior $384,000 and three $192,000 plan balances produce $25,945.95 and three $12,972.97 payments. Owner rolls only $358,054.05 and three $179,027.03 balances after mandatory settlement. A0 pays the pooled $27,170.73. Total $92,035.59. Beneficiary retains four separate employer positions. The inherited $422,400 IRA pool pays $28,540.53 and the survivor IRA pays $10,000. Total $103,405.39. No pretax rollover under Beneficiary.
* **Roth evidence.** Under either traditional election, A7 Roth 401(k), A11 Roth 403(b) and A12 Roth governmental 457(b) transfer $350,000, $50,000 and $75,000 on January 1, 2041. The three deceased sources close at zero. A6 survivor Roth IRA goes from $100,000 to $450,000, $500,000 and $575,000 in order. Each authorization matches the frozen occurrence IDs, owners and dates. Version 2 represents federal modeled permission. No explicit attestations, inherited Roth IRA event, spending, conversion income or minimum credit arise from these transfers. Ledger rows show original sources and surviving recipient.
* **Funding and scope.** All 57 have withdrawals. 56 have RMDs, Medicare, federal tax and retained balances. No comparison has separate tax funding, growth, conversion, pensions, conditional income or taxable sales. The additional funding test above exercises successor debits. Ordinary access grants no conversion authority. Beneficiary and employer-origin virtual balances retain their restrictions. Qualified Roth withdrawals, simplified plan access and eligible rollover assumptions do not verify actual permission, legal availability or early-distribution penalties. Single households cannot have spousal succession. Existing single, pension and survivor-pension, conditional, Brokerage, cash, conversion, analyzer and state controls provide regression coverage. No new support is claimed for those families, other tax combinations or partial-year scenarios.

## Measured verification

| Supplemental classification | G1D | G1E |
|---|---:|---:|
| All three match | 392 | 449 |
| BASIC only | 69 | 12 |
| All refused | 7 | 7 |
| Total | 468 | 468 |

**1,872 observations, 1,827 successes, 45 expected refusals, zero errors.** All 468 legacy controls, 461 BASIC, 449 absent and 449 ADVANCED succeeded. Exactly 57 absent and 57 ADVANCED refusals became successes. The other 1,758 JSONL records matched byte for byte, including all BASIC oracles and deferred diagnostics. No new alternate fingerprint appeared in the permanent register.

Reused the G1D probe, fixtures, session, ledger and comparator under `target/b2g1e`. Absent means the raw field is omitted, including fixtures initially built with a mode. Input and envelope identities remain distinct. Comparisons isolated only request identity and provenance and checked full serialized annual records, ordered numeric tokens, people, non-investable assets, summary, ownership, tax and funding receipts, retention, disclosures, ledger and deterministic restoration. No financial tolerance or regenerated oracle. The three stage outputs of 4, 8 and 216 observations recur exactly in the final output. Recheck retained outputs with `node target/b2g1e/build.cjs cases`.

| Local comparison evidence | SHA-256 |
|---|---|
| G1D and G1E cases.ids | `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393` |
| G1D cases.jsonl | `F14E12D2CF2992996B20141D9960FA150C2FD5A4B98AD63897BBA08903032D44` |
| G1E cases.jsonl | `C4B36D7136193CF51D6967DB3067B0E3D76B210743378730F66CD4BA3EE3EB2A` |

**Permanent harness.** `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` passed. 3,063 distinct scenarios, 3,095 attempts including 32 aliases, 1,588 successes, 1,467 expected refusals and eight inherited IRMAA errors (two married separate, three head of household and three qualifying surviving spouse). Zero new errors or permanent transitions. The unchanged ApprovedAdmissions reversal checks passed. T01 through T06 success/refusal counts remain 93/10, 50/57, 20/87, 0/103, 58/65 and 27/96 respectively.

| Stream | Newly measured SHA-256 matching both G1D and the pre-edit copy |
|---|---|
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

### Tests and current-version integrity

Test files under `src/test/java/com/daviddunn/retirementplanner/` changed as follows.

* `domain/projection/IndependentTaxProjectionTest.java` checks successor spending and tax funding and rejects a replacement IRA with matching name, owner and amount but missing destination identity in all modes.
* `ui/controller/T01FederalDispatchTest.java` checks alternate executions, both deaths and elections, opening and prior evidence, separate minimum payers, transfer sequencing, source authorization and original and effective ownership. Four histories exercised production Save, Save As, close via new plan, reopen, replay and both Swap directions.
* `persistence/ProjectionSnapshotPersistenceTest.java` checks V4 codec round trips and rejection of altered inputs with recomputed digests, election, chronology, opening distributions, prior balances, divisors, product, treatment, obligations, rollover amounts, Roth links, authority flags and credits.
* `ui/charts/ProjectionPdfExportTest.java` checks restored Results Summary, Yearly Details, Account Projection Ledger and both Results PDF actions with controlled preview and chooser callbacks.

**Isolated replay.** All eight roles restored with installed government and NIIT resources hidden. The embedded government digest was `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. V4 retains applied divisor evidence and depends on the verified installed Single Life table `292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94` when required. Six post-RBD roles refused both missing and modified tables. The two young roles replayed in each run. No installed resource changed.

All Maven runs used the [IntelliJ Maven and isolated repository command](TAX-CONFIG-B2-G1E-NATIVE-WINDOWS-ACCEPTANCE.md) with `-o`, the indicated `-Dtest` selector and `test`. Populations overlap. Logs and exact final selector are in `target/b2g1e`.

| Log | Newly executed checks | Result |
|---|---|---|
| red, young, young-access | T01FederalDispatchTest#youngGovernmentalSuccession and IndependentTaxProjectionTest#youngSuccessorFundsSpendingAndTaxAfterReserveRunsOut | Initial two reporting checks reproduced the gap. One new test initially assumed a legacy correction stamp. Verified the existing marker rule and actual debits. All six passed. Young profiles now run under traditionalEmployerSuccession. |
| payers | T01FederalDispatchTest#traditionalEmployerSuccession, EmployerPlanRmdServiceTest, SpousalPostRbd401kOwnerExecutionTest, SpousalPostRbd401kExecutionTest | 43 passed |
| roth | T01FederalDispatchTest#expandedEmployerSuccession+ordinarySuccessionDoesNotAuthorizeConversionProfiles, RothEmployerSuccessionExecutionTest, RothSuccessionHistoryTest, MixedFederalRestorationTest | 46 passed |
| lifecycle, native | T01FederalDispatchTest#expandedEmployerHistory, ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions, initially also ProjectionSnapshotPersistenceTest#ordinaryIndependentSuccessionRejectsFalseEvidence | Initial 34/38. Moved the forged balance edit away from accounts with opening evidence, aligned the young PDF fixture reserve and checked itemized successor amounts in PDFs. 28/28 native preparation checks passed. All ten corruption profiles passed again in focused. |
| focused | Selector below | **1,128 passed, zero failures, errors or skips** |
| permanent | TaxCompatibilityTest | 1 passed |
| s1, s2, s3, cases, check, isolated | G1D supplemental comparison and resource isolation with G1E targets | Passed |

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions+restoredSuccessionUsesBothResultsPdfActions+independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence+ordinaryIndependentSuccessionRejectsFalseEvidence+federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest,AccountProjectionLedgerTest,SinglePersonAccountProjectionLedgerTest,ProjectionYearDetailsOrganizationTest,SpousalSuccessorOrdinaryWithdrawalTest,SpousalIraDeathYearExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,IndependentFederalRestorationTest,BoundedNiitProjectionTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest,RetirementOwnershipResolverTest,EmployerPlanRmdServiceTest,Spousal401kRolloverExecutionTest,SpousalBeneficiary401kRmdExecutionTest,SpousalPostRbd401kExecutionTest,SpousalPostRbd401kOwnerExecutionTest,CombinedSpousalExecutionTest,FederalOnlyDesktopHistoryTest,RothEmployerSuccessionExecutionTest,RothSuccessionHistoryTest,RothSuccessionGrowthTest,SpousalRothRolloverLinkageTest,EmployerRothAvailabilityTest
```

**Regression decision.** No full bounded or unfiltered suite at this incremental boundary. The changes select an established OFF/OFF composition, verified divisor table and frozen ownership resolver. Shared settlement, succession rules, serialization and replay contracts are intact. Focused financial and lifecycle checks, whole permanent streams, all T01 observations and isolated replay cover the affected paths. Prior full-suite limitations remain historical. Consolidated certification remains mandatory before B3.

## Remaining work

**G1F has not started.** After separate approval, group the 12 BASIC-only `FEDERAL-ONLY-SURVIVOR-CONVERSION-ATTRIBUTABLE-RMD-V1` controls by scheduled source, election, first minimum cutoff, funding and actual execution. Start with cutoff and zero-conversion cases, then verify attributable minimum exclusions, same-owner destinations, survivor eligibility, actual taxable conversions and funding feedback. Compare all modes and validate preserved evidence, corruption, lifecycle and reporting before expanding dispatch. Stop if existing evidence cannot bind an event.

Seven original Roth succession cases have legacy success and no independent success. They require a separate decision. No earlier success was removed. Wider NIIT and state integration, 51 proposed transitions, four NIIT conflicts, analyzer restoration, licensing, B3, basis, taxable investment distributions and additional products remain outside this phase. See the [roadmap](docs/Roadmap.md).

The protected inventory of 91 files includes 21 unrelated owner files, 41 previous TAX-CONFIG files, AGENTS.md, modeling policies, pom.xml and 26 resources. Hashes and all 40 local tags matched. The G1E certification tag is `aledrix-tax-config-b2-g1e-certified`.
