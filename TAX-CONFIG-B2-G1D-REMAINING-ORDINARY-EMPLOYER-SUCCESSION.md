# TAX-CONFIG-B2-G1D · Mixed IRA, original rollover and traditional employer succession

**A. Certified for the 15 authorized T01 comparisons.** All 15 independent BASIC oracles now match with the raw mode absent, BASIC and ADVANCED. The [ordered crosswalk](TAX-CONFIG-B2-G1D-T01-MODE-INDEPENDENCE-CROSSWALK.csv) records 392 of 468 three-way matches (83.8%). On December 19, 2026, the owner confirmed that all five [native Windows acceptance cases](TAX-CONFIG-B2-G1D-NATIVE-WINDOWS-ACCEPTANCE.md) passed. G1E has not started.

## Scope and starting evidence

Before editing, branch `main`, HEAD, local `origin/main`, remote main and the locally and remotely peeled `aledrix-tax-config-b2-g1c-certified` agreed at `d7b8c2eb1f94026e59b3255589f47c44eff1d08d`. The remote tag object was `4c16cb46f2086e21729cb016bf81ee5ebd737d54`. The three starting streams matched the [certified G1C record](TAX-CONFIG-B2-G1C-ORDINARY-FEDERAL-SUCCESSION.md). The [G1C Windows record](TAX-CONFIG-B2-G1C-NATIVE-WINDOWS-ACCEPTANCE.md) is prior owner evidence only.

Selection used [G1C](TAX-CONFIG-B2-G1C-T01-MODE-INDEPENDENCE-CROSSWALK.csv) `BASIC_ONLY` and the four exact workers below. All use `INDEPENDENT_STATE_OFF_NIIT_OFF_V1/<worker>/FEDERAL_COMPOSITION_SUPPORTED`. No alternate input fingerprint is in the permanent stream. Two Michigan mixed cases are paired and the other 13 are supplemental.

| Stage | Existing federal worker | V4 annual schema | Groups restored | New alternate successes |
|---|---|---:|---:|---:|
| G1D-1 | `FEDERAL-ONLY-STATE-LOCAL-OFF-MIXED-IRAS-V1` | 16 | 4/4 | 8 |
| G1D-2 | `FEDERAL-ONLY-STATE-LOCAL-OFF-ORIGINAL-ROLLOVER-IRAS-V1` | 16 | 5/5 | 10 |
| G1D-3 | `FEDERAL-ONLY-TRADITIONAL-401K-SIMPLIFIED-PLAN-V1` | 17 | 3/3 | 6 |
| G1D-4 | `FEDERAL-ONLY-TRADITIONAL-403B-SEPARATE-CONTRACTS-V1` | 18 | 3/3 | 6 |

### Exact legacy controls in comparison order

The amount column is household RMD in dollars from the first year shown. The CSV preserves original precision including the longer Owner rollover amounts. Recipient means the surviving spouse. Both employer stages also ran mirrored spouse-death tests outside the 468 groups.

| Control | Stage | First year | Death | Recipient and treatment | RMD by year |
|---|---|---:|---:|---|---|
| `L01-FL-preRbdOwner` | G1D-1 | 2033 | 2034 | Spouse as Owner | 0 / 0 / 0 / 0 / 15000.00 |
| `L01-FL-preRbdBen` | G1D-1 | 2033 | 2034 | Spouse as Beneficiary | 0 / 0 / 15000.00 / 14807.69 / 19607.59 |
| `L01-MI-reportedOwner` | G1D-1 | 2033 | 2033 | Primary as Owner | 0 / 0 / 15000.00 / 14936.71 / 14806.26 |
| `L01-MI-reportedBen` | G1D-1 | 2033 | 2033 | Primary as Beneficiary | 0 / 0 / 10000.00 / 9957.81 / 19118.96 |
| `L01-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY` | G1D-2 | 2034 | 2036 | Spouse as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-ROLLOVER_IRA-PRIMARY` | G1D-2 | 2026 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-successPrimaryDiesRmdPostReserveBen-ROLLOVER_IRA-PRIMARY` | G1D-2 | 2034 | 2036 | Spouse as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successSpouseDiesRmdPostReserveOwner-ROLLOVER_IRA-SPOUSE` | G1D-2 | 2034 | 2036 | Primary as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successSpouseDiesRmdPostReserveBen-ROLLOVER_IRA-SPOUSE` | G1D-2 | 2034 | 2036 | Primary as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY` | G1D-3 | 2034 | 2037 | Spouse as Owner | 0 / 30487.80 / 30359.16 / 30094.02 / 44856.59 |
| `L01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_401K-PRIMARY` | G1D-3 | 2034 | 2037 | Spouse as Beneficiary | 0 / 30487.80 / 30359.16 / 30094.02 / 44856.59 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_401K-PRIMARY` | G1D-3 | 2026 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_403B-PRIMARY` | G1D-4 | 2034 | 2037 | Spouse as Owner | 0 / 30487.80 / 30359.16 / 30094.02 / 44856.59 |
| `L01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY` | G1D-4 | 2034 | 2037 | Spouse as Beneficiary | 0 / 30487.80 / 30359.16 / 30094.02 / 44856.59 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_403B-PRIMARY` | G1D-4 | 2026 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |

## Implementation and evidence

The [Option B plan](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md), pre-production policy and [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) govern this slice. The capability decision, four workers, access policies, reviewed divisor loader, frozen ownership resolver, V4 codec and economic replay were reusable. Admission, table selection and reporting selection required extension. No new calculation, authority or schema was needed. **No demonstrated necessity for V11.**

Production files under `src/main/java/com/daviddunn/retirementplanner/` changed as follows.

* [domain/projection/IndependentTaxProjection.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java) extends `ordinaryFederalSuccession`. The existing OFF/OFF path requires an actual supported federal composition and ordinary tax sources. Mixed IRA uses the existing Traditional IRA prerequisites and a surviving original Roth owner. Original rollover uses rollover IRAs with optional Checking. A single traditional employer family can coexist with Checking and survivor Traditional IRAs. Existing Traditional, SEP and SIMPLE paths remain. Deferred combinations keep the previous guard. The new decision uses original financial facts without assigning a mode, rewriting inputs, substituting accounts, catching failures for dispatch or retrying legacy execution.
* [domain/projection/ProjectionEngine.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java) uses the existing verified Single Life table for post-RBD employer Owner rollovers as well as the Beneficiary cases admitted by the extended predicate. The January employer payment before rollover requires the divisor even under Owner. The original policy precedence, funding, RMD, conversion and succession workers remain intact.
* [app/projection/CompleteProjectionSnapshot.java](src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java) includes the four verified OFF/OFF composition stamps in `usesFrozenFederalOwnershipForReporting`. The existing `RetainedProjectionSnapshot.traditionalOwnershipForReporting` matches occurrences and resolves retained rollover events with the accepted government rules. This reporting selection follows the verified worker stamp even for previously saved BASIC executions. The serialized meaning and evidence checks are unchanged.

The controller retains independent intent through `FinancialCapabilityResolution` and freezes the original request. `FederalRetirementCapability.inspect` selected ORDINARY. `IndependentTaxProjection.executeFrozen` supplied OFF pricing and the frozen government rules. `FederalRetirementDecision.assess`, `SpousalInheritanceAdmission` and `FederalRetirementIntegration` retained exposure, chronology, election, opening evidence and source checks. Completed decisions matched inspection. `ProjectionEngine.projectFederalOnly` selected the actual worker. `SpousalIraRmdPolicy`, `SpousalIraRmdMembership`, `RetirementOwnershipResolver` and `ProjectedWithdrawalAllocator` retained effective authority, mandatory payments, access, ordinary funding and account attribution. The mixed worker also checks original Roth treatment through `RothEmployerSuccession.federalOriginalRothIra`.

`FrozenIndependentTaxInputs` retained distinct original documents, modes and digests. All 45 independent observations used V4 without NIIT rules or forward scope. `captureFederalOnly` and complete independent replay retained the appropriate annual records, assets, summary and people. V4 already represents the amounts, retained obligations, source references, authority and rollover events. No writer, migration, saved-plan schema, authority retirement, planner UI, financial formula, resource or dependency changed.

### What the comparisons establish

There were 11 primary and four spouse deaths, nine Owner and six Beneficiary elections. All 15 are married at input. Joint Checking in all groups and joint Brokerage in the two Florida cases pass to the survivor in the death year. Joint retirement ownership is inapplicable. All start January 1, have no opening RMD record and report zero distributed before projection. Later minima use prior projected December 31 balances. No opening inherited obligation, conflicting records or final-year death gained admission. The joint deduction of $32,200 persists through death and becomes $16,100 afterward.

* **Mixed IRA.** Both Florida controls retain a zero spouse Roth and the Michigan controls a $10,000 primary Roth. Neither passes through succession. The original deceased account is Traditional. Florida Owner pools the IRAs for $15,000 in 2037. Beneficiary first pays $15,000 on $246,000 at 16.4 in 2035, then uses 15.6 and 14.8. Michigan starts at spouse death. Beneficiary records three deferred years with no divisor, then $9,248.12 on $123,000 at 13.3 in 2037, alongside $9,870.84 from the surviving primary IRA. The separate Owner result is $14,806.26.
* **Original rollover IRA.** Original product and owner remain identifiable under either election. January 2036 follows the first distribution year but precedes the April 2036 required beginning date. There is no decedent minimum that January. The $479,674.80 prior balance yields $20,946.50 as Owner or $36,065.77 at 13.3 as Beneficiary in 2037. Owner uses Checking for $11,488.30 of spending and $484.6500000000000000 of tax funding. The Beneficiary distribution covers spending and tax without a separate tax debit.
* **Traditional 401(k) and 403(b).** Each worker retains its product, participant facts and distinct treatment codes. A January 2037 post-RBD death requires $20,062.68 from the original employer occurrence and $10,031.34 from the survivor IRA. Ordinary employer spending remains restricted that year. In 2038 each election first pays $34,870.85 on $439,372.68 at 12.6. Owner rolls $404,501.83000000000000 into virtual IRA treatment within the original occurrence. It pays the $9,985.74 pooled requirement. Beneficiary keeps the contract and the separate survivor IRA pays $9,985.74. The Owner annual total is `44856.59000000000000` and Beneficiary is `44856.59`. Each matched its own BASIC evidence exactly. Young Owner rolls $500,000 in 2028 without a minimum. The separate-contract policy and simplified sole-spouse, pretax, commencement and plan-permission assumptions remain. Existing multi-contract regressions exercise separate payers.
* **Access and funding.** All 15 have withdrawals, 12 RMDs, 12 Medicare, ten federal tax, ten retained balances and two additional tax withdrawals. Counts overlap. There are 22 successor RMD receipts across the 15 BASIC oracles. Checking covers ordinary shortfalls. Three young Owner profiles carry a legacy access stamp while V4 derives access from frozen facts. Separate tests reduced Checking to $60,000, exhausting it through death. In each family and mode the under-59½ successor then paid $30,000 spending and $1,613.6357854412800000 tax funding from the original occurrence in each of 2028 and 2029. Existing access assumptions do not establish legal withdrawal rights, actual plan permission or penalty-free treatment.
* **Conversion and other inputs.** No target requests conversion, growth, pensions, conditional benefits or taxable sales. Ordinary access confers no conversion eligibility. Beneficiary positions and employer-origin virtual balances stay excluded. Original rollover conversion policy, same-owner destinations, minimum exclusion and schedule checks remain with the existing workers. Focused tests exercise those boundaries, pension and survivor-pension variants, single-person accounts, conditional and mixed paths, state and NIIT controls, analyzer Swap and Monte Carlo. No new certification is claimed for those capabilities, partial years or households without spousal succession.

### Comparison method and results

| Classification | G1C | G1D |
|---|---:|---:|
| All three match | 377 | 392 |
| BASIC only | 84 | 69 |
| All refused | 7 | 7 |
| Total | 468 | 468 |

All 468 legacy controls calculated. Absent, BASIC and ADVANCED successes were 392, 461 and 392. Of 1,872 observations, 1,713 calculated and 159 refused as expected. No unexpected errors. All 1,842 unaffected lines, including the 15 BASIC oracles and every deferred diagnostic, matched the G1C output byte for byte. The 30 changed lines retained the old raw plans, preferences, fingerprints and resolutions. The mode field was genuinely omitted for absent requests, including builders that initially set a value.

The G1C probe and comparator were reused under `target/b2g1d` with G1D target IDs, expected worker/schema pairs and product evidence. The ID file SHA-256 is `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393`. The pre-existing G1C observations SHA-256 was `01C07DFD296E44A908EECF1A2645ADFC642E0390FCF74FBD86D799B7CAE99EF0`. All four stage outputs (16, 20, 12 and 12 observations) recurred exactly in the final run. They are subsets. Local comparison reproduction uses `node target/b2g1d/build.cjs cases` on the retained outputs.

The comparison checked the raw difference explicitly and separated route ID, mode, resolution and input identities. Full serialized annual data, non-investable values, summary, people, receipts, disclosure strings, ledger and restored projection digests matched with original numeric tokens and order. The 15 BASIC oracles represent 68 years and 206 account-year balances. All alternate observations matched including growth, cash, mandatory debits, income, AGI, deductions, federal tax, Medicare, retained amounts, balances and estate. State tax was disabled and zero, with no NIIT or mode receipts. Nine IRA and four employer beneficiary obligation records matched, including pre-commencement deferrals. No material difference was normalized. Legacy evidence retains its separate zero marker and three access stamp differences.

Filter `G1DChange` to the four restored stages. The CSV preserves G1C order, earlier classifications, first restrictions and BASIC evidence. The new position field lists occurrence, product, owner and opening balance. RMD payer and funding fields give year, occurrence, recipient, amount and treatment or purpose. Rollover evidence gives occurrence, survivor, date and eligible amount. Successor RMD start means first observed successor payment after death. Blank new detail fields on unchanged rows indicate no G1D reclassification.

## Permanent compatibility

The unchanged `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` passed. There were **3,063 distinct scenarios, 3,095 attempts including 32 aliases, 1,588 successes, 1,467 expected refusals and eight inherited IRMAA errors**. The same two married-separate, three head-of-household and three qualifying-surviving-spouse bracket gaps remain. Zero new errors and zero admission transitions. The ApprovedAdmissions reversal chain to B1, B2-D and B2-E passed unchanged. V2 through V10 success counts were 1,028 / 103 / 241 / 20 / 22 / 17 / 8 / 142 / 7.

| Explicit configuration | Success | Refusal |
|---|---:|---:|
| T01 OFF / OFF | 93 | 10 |
| T02 OFF / ON | 50 | 57 |
| T03 estimator / OFF | 20 | 87 |
| T04 estimator / ON | 0 | 103 |
| T05 individual state / OFF | 58 | 65 |
| T06 individual state / ON | 27 | 96 |

| Stream | G1C and newly measured G1D SHA-256 |
|---|---|
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

All three matched both the certified report and the preserved pre-edit files under `target/b2g1d/before`. No register, reversal, financial oracle or expected fingerprint changed.

## Current-version integrity and tests

Test files under `src/test/java/com/daviddunn/retirementplanner/` changed as follows.

* [domain/projection/IndependentTaxProjectionTest.java](src/test/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjectionTest.java) forces young successor debits in all three products, with original plan and annual equality checks.
* [ui/controller/T01FederalDispatchTest.java](src/test/java/com/daviddunn/retirementplanner/ui/controller/T01FederalDispatchTest.java) exercises the 15 groups, both directions including six extra mirrored employer profiles, full mode comparisons, ledger, authority, prior balances, rollover sequencing, role restoration and fixture generation.
* [persistence/ProjectionSnapshotPersistenceTest.java](src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java) checks V4 codec round trips and rejects forged owner, election and chronology even with recomputed input digests. Targeted changes also corrupt Roth or rollover identity, first distribution year, successor treatment, employer prior balance, divisor, death-year product or rollover amount.
* [ui/charts/ProjectionPdfExportTest.java](src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java) checks restored Results Summary, annual Details, original and effective ledger ownership and both Results PDF actions. JavaFX tests exercise the workflow with controlled chooser and preview callbacks. The owner also verified both PDF actions on Windows.

Four representative independent histories exercised production Save, Save As, close via new plan, reopen, replay, both Swap directions and role checks. The fifth synthetic file is a fresh legacy young 403(b) Owner control. The [acceptance procedure](TAX-CONFIG-B2-G1D-NATIVE-WINDOWS-ACCEPTANCE.md) gives commands and current/original values, including the $100 edit that changes employer RMDs. No history files are committed.

**Isolated replay.** The reused G1C class-loader probe restored all eight roles without installed government or NIIT resources. Frozen government SHA-256 is `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. Applied divisors remain in V4 annual evidence. The reviewed installed Single Life table SHA-256 is `292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94`. With the table hidden, then altered by one newline, the six roles needing it refused in both runs, including the 401(k) Owner. Both original rollover Owner roles still loaded each time. This dependency also applies to BASIC. The installed resources were untouched.

### Commands and measured results

All new Maven runs used the IntelliJ Maven executable and isolated repository shown in the [Windows instructions](TAX-CONFIG-B2-G1D-NATIVE-WINDOWS-ACCEPTANCE.md) with `-o`, `-Dtest=<selector>` and `test`. Logs are under `target/b2g1d`. The populations overlap.

| Log | Selector or purpose | Result |
|---|---|---|
| red | T01FederalDispatchTest#mixedIraSuccession | Four new checks reproduced the missing frozen reporting selection before implementation |
| mixed | T01FederalDispatchTest#mixedIraSuccession+rawProvenanceCannotAuthorizeJointCashOrUnprovenSuccession,MixedFederalRestorationTest | 23 passed |
| rollover | T01FederalDispatchTest#originalRolloverSuccession,IndependentTaxProjectionTest#youngSuccessorFundsSpendingAndTaxAfterReserveRunsOut,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest | 29 passed |
| 401k | T01FederalDispatchTest#traditionalEmployerSuccession,IndependentTaxProjectionTest#youngSuccessorFundsSpendingAndTaxAfterReserveRunsOut,SpousalPostRbd401kOwnerExecutionTest,SpousalPostRbd401kExecutionTest,SpousalBeneficiary401kRmdExecutionTest,Spousal401kRolloverExecutionTest | 54 passed |
| 403b | T01FederalDispatchTest#traditionalEmployerSuccession,IndependentTaxProjectionTest#youngSuccessorFundsSpendingAndTaxAfterReserveRunsOut,FederalOnlyExecutionTest#employerRolloverYearBracketPricesMandatoryCashAndOnlyConvertsAnIra,EmployerPlanRmdServiceTest | 14 passed |
| lifecycle | T01FederalDispatchTest#mixedAndEmployerHistory+youngEmployerLegacyInput,ProjectionSnapshotPersistenceTest#ordinaryIndependentSuccessionRejectsFalseEvidence,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions | 28 of 31 initially passed. Three new PDF checks expected household totals where this report itemizes successor payments. Kept the totals as annual assertions and checked individual PDF amounts. |
| native | T01FederalDispatchTest#mixedAndEmployerHistory+youngEmployerLegacyInput,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions with `-Daledrix.g1d.fixtures=true` | 25 passed, five files created |
| focused | Exact selector below, including all lifecycle checks | **1,038 passed, zero failures, errors or skips** |
| permanent | TaxCompatibilityTest | 1 passed |
| s1–s4, cases, check, isolated | Existing supplemental and isolation probes | All comparisons and expected refusals verified |

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions+restoredSuccessionUsesBothResultsPdfActions+independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence+ordinaryIndependentSuccessionRejectsFalseEvidence,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest,AccountProjectionLedgerTest,SinglePersonAccountProjectionLedgerTest,ProjectionYearDetailsOrganizationTest,SpousalSuccessorOrdinaryWithdrawalTest,SpousalIraDeathYearExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,IndependentFederalRestorationTest,BoundedNiitProjectionTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest,RetirementOwnershipResolverTest,EmployerPlanRmdServiceTest,Spousal401kRolloverExecutionTest,SpousalBeneficiary401kRmdExecutionTest,SpousalPostRbd401kExecutionTest,SpousalPostRbd401kOwnerExecutionTest,CombinedSpousalExecutionTest,FederalOnlyDesktopHistoryTest
```

**Regression decision.** The production changes select supported T01 workers, an existing verified divisor loader and frozen ownership reporting. They leave shared settlement, succession calculations, serialization and authority semantics intact. The focused suite, permanent harness, complete supplemental comparison and isolated replay cover the changed boundary. No full bounded or unfiltered run was performed. Prior major-phase evidence, approved skips and limitations remain historical. Full consolidated bridge certification is required before B3.

## Remaining boundaries and recommended G1E sequence

* **57 G1E groups** still work with BASIC only under the expanded employer worker and schema 20. After separate approval, group by original exposed products, authority and retained events. Prove the simplest pretax employer profiles first, then multiple simultaneous minimum payers, then designated Roth transfers with their original source, authorization and destination links. Include both deaths, elections, funding and mixed portfolios. Verify the applicable access and divisor policies, frozen reporting, corruption, full role lifecycle and each exact BASIC comparison before extending admission. Stop the affected family on an unrepresentable event. A shared worker label alone cannot establish equivalent evidence.
* **12 G1F groups** retain BASIC-only survivor conversion success. Scheduled source authority, minimum exclusion, actual conversions and tax funding require separate proof. **Seven original Roth cases** retain legacy success and all independent refusals. They lack a successful independent oracle and require a separate admission decision. Wider historical support is unknown.
* No prior success was withdrawn. T02–T06 restoration, 51 proposed permanent transitions, four NIIT conflicts, analyzer restoration, licensing, B3, basis, taxable investment distributions, migrations and reader retirement remain outside this approval. The [roadmap](docs/Roadmap.md) retains the consolidated gate. Current independent authoring and unrestricted analyzer support remain deferred.

The starting inventory of 39 tag references, 21 unrelated untracked owner files and 38 tracked TAX-CONFIG files plus AGENTS.md and the modeling policies was preserved. The certification tag is `aledrix-tax-config-b2-g1d-certified`. This checkpoint uses the recorded regression results and owner acceptance without rerunning tests.
