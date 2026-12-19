# B2-G1C ordinary federal retirement succession

**Certified for the 25 authorized groups.** The owner confirmed [native Windows acceptance](TAX-CONFIG-B2-G1C-NATIVE-WINDOWS-ACCEPTANCE.md) passed on December 19, 2026. All 15 Traditional IRA and ten SEP/SIMPLE comparisons matched the accepted independent BASIC oracle in all three modes. No permanent admission changed.

## Scope and evidence

On `main`, HEAD, local `origin/main` and peeled `aledrix-tax-config-b2-g1b-certified` all resolved to `f156fb188a4b8b3a929ef91f00a2f3887dd5f097`. Before editing, the three local streams matched [accepted G1B](TAX-CONFIG-B2-G1B-SPECIALIZED-FEDERAL-ACCOUNTS.md). The [G1B desktop record](TAX-CONFIG-B2-G1B-NATIVE-WINDOWS-ACCEPTANCE.md) confirms owner acceptance. [Option B](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md) and the pre-production policy apply. The existing financial workers, access policy, table verifier, frozen reporting resolver, persistence and replay contracts were reusable. Only eligibility and dispatch needed extension. No missing financial algorithm or schema was found.

The [crosswalk](TAX-CONFIG-B2-G1C-T01-MODE-INDEPENDENCE-CROSSWALK.csv) keeps the 468 [G1B](TAX-CONFIG-B2-G1B-T01-MODE-INDEPENDENCE-CROSSWALK.csv) rows in order. The target filter is G1B `BASIC_ONLY` with actual worker `FEDERAL-ONLY-STATE-LOCAL-OFF-V1`. Use `G1CChange` for the restored groups. The ten paired rows and 15 supplemental rows have 24 distinct independent triples. The L01 and U01 controls for primary death at RMD commencement both count. No new alternate-mode input fingerprint occurs in the permanent register.

### Exact target groups

The four household RMD amounts run from 2026 to 2029 for 2027 deaths and from 2034 to 2037 otherwise. The original decedent is the other spouse. The first ten groups have primary and spouse Traditional IRAs, with joint Brokerage in the Broker case. The remaining 15 have a single IRA of the indicated type and joint Checking. All start January 1, with no opening RMD record or prior distribution. Cash funding, account references and full-precision obligations are checked separately.

| Legacy control in comparison order | Stage | Death | Recipient and election | Annual household RMD ($) |
|---|---|---:|---|---|
| `L01-MI-couplePrimaryDiesYoung` | G1C-1 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-couplePrimaryDiesRmd` | G1C-2 | 2035 | Spouse as Owner | 0 / 20325.20 / 39340.63 / 38997.04 |
| `L01-MI-coupleSpouseDiesRmdPost` | G1C-1 | 2036 | Primary as Owner | 0 / 39220.88 / 18815.95 / 39162.76 |
| `L01-MI-couplePrimaryDiesPension` | G1C-2 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-couplePrimaryDiesPensionSurv` | G1C-2 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-coupleSpouseDiesBothPensionSurv` | G1C-2 | 2027 | Primary as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-coupleSpouseDiesRmdBen` | G1C-1 | 2035 | Primary as Beneficiary | 0 / 18895.68 / 53704.57 / 53012.00 |
| `L01-MI-couplePrimaryDiesRmdBen` | G1C-1 | 2035 | Spouse as Beneficiary | 0 / 20325.20 / 52694.32 / 52026.29 |
| `L01-MI-couplePrimaryDiesBroker` | G1C-2 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `U01-MI-couplePrimaryDiesRmd` | G1C-2 | 2035 | Spouse as Owner | 0 / 20325.20 / 39340.63 / 38997.04 |
| `L01-MI-successPrimaryDiesRmdPostReserveOwner-TRADITIONAL_IRA-PRIMARY` | G1C-2 | 2036 | Spouse as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_IRA-PRIMARY` | G1C-2 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-successPrimaryDiesRmdPostReserveBen-TRADITIONAL_IRA-PRIMARY` | G1C-2 | 2036 | Spouse as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successSpouseDiesRmdPostReserveOwner-TRADITIONAL_IRA-SPOUSE` | G1C-2 | 2036 | Primary as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successSpouseDiesRmdPostReserveBen-TRADITIONAL_IRA-SPOUSE` | G1C-2 | 2036 | Primary as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successPrimaryDiesRmdPostReserveOwner-SEP_IRA-PRIMARY` | G1C-3 | 2036 | Spouse as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-SEP_IRA-PRIMARY` | G1C-3 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-successPrimaryDiesRmdPostReserveBen-SEP_IRA-PRIMARY` | G1C-3 | 2036 | Spouse as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successSpouseDiesRmdPostReserveOwner-SEP_IRA-SPOUSE` | G1C-3 | 2036 | Primary as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE` | G1C-3 | 2036 | Primary as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY` | G1C-3 | 2036 | Spouse as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successPrimaryDiesYoungReserveOwner-SIMPLE_IRA-PRIMARY` | G1C-3 | 2027 | Spouse as Owner | 0 / 0 / 0 / 0 |
| `L01-MI-successPrimaryDiesRmdPostReserveBen-SIMPLE_IRA-PRIMARY` | G1C-3 | 2036 | Spouse as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |
| `L01-MI-successSpouseDiesRmdPostReserveOwner-SIMPLE_IRA-SPOUSE` | G1C-3 | 2036 | Primary as Owner | 0 / 20325.20 / 0 / 20946.50 |
| `L01-MI-successSpouseDiesRmdPostReserveBen-SIMPLE_IRA-SPOUSE` | G1C-3 | 2036 | Primary as Beneficiary | 0 / 20325.20 / 0 / 36065.77 |

## Incremental result

1. **G1C-1** reproduced the exact certified Basic retirement capability refusal in four representative domain cases. The BASIC oracle succeeded and the absent request failed before the edit. G1B retained both alternate refusals. After the eligibility change, both directions and both elections passed the domain comparison and a 16-observation controller probe. The young primary-death case also exercised original A0 spending and tax funding below age 59½.
2. **G1C-2** included Checking and Brokerage alongside Traditional IRA and selected existing frozen government rules for V4 ownership reporting. Fourteen distinct independent profiles passed. The 60-observation controller probe verified all 15 groups including the duplicate pairing, adding 11 to the initial four.
3. **G1C-3** admitted original SEP IRA and SIMPLE IRA under the same capability and scoped the expanded-product check accordingly. All five of each passed, including both beneficiaries and the young Owner in each product family. The G1B test for two blocked products now checks those exact profiles as successes along with eight others. Employer and conversion exclusions remain explicit negative controls.

## Production path and changes

Paths below are relative to `src/main/java/com/daviddunn/retirementplanner/`. Four production files changed.

* [domain/projection/IndependentTaxProjection.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java#L91), lines 91–129. The first restriction was the OFF/OFF raw BASIC check even when the actual decision proved supported succession. The new predicate requires `FEDERAL_COMPOSITION_SUPPORTED`, the existing ordinary tax-source check and only Traditional, SEP or SIMPLE IRA, Checking and Brokerage products. It excludes enabled conversions and conditional benefits from the new branch. Existing conditional routes retain their own admission. The G1A/G1B no-succession decision still works. Unsupported or deferred requests keep their prior gates.
* [domain/projection/ProjectionEngine.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java#L858), lines 69–96, 858–955 and 1500–1515. Original plan policy and actual explicit OFF pricing scope the existing product exemption. Supported ordinary succession can bypass the second resolved-BASIC test for SEP/SIMPLE. A Beneficiary request on that path uses the existing digest-checked Single Life loader in settlement and replay. Strict and bounded NIIT selection, state dispatch, legacy exceptions and product validations are unchanged.
* [app/projection/CompleteProjectionSnapshot.java](src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java#L278), lines 278–294, and [app/socialsecurity/results/RetainedProjectionSnapshot.java](src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java#L523), lines 523–574. A verified V4 OFF/OFF ordinary federal composition stamp now routes reporting ownership through the existing frozen resolver. Previously that ledger path constructed a default engine using installed government rules. This also covers four already independent conditional cases with the same stamp. All four retained byte-identical observations. There is no new stamp, persisted field, reader, writer or annual schema.

**Reused path.** `app/projection/FinancialCapabilityResolution.freshEntry/entryFor` (161–187) selects independent intent. `ui/controller/ApplicationController` (1252–1270, 1360 onward) freezes the canonical request and guards publication. `FederalRetirementCapability.inspect/select` (34–101) reports ORDINARY for T01. The execution path calls `IndependentTaxProjection.executeFrozen` (53–70) and `ProjectionEngine.federalOnlyRetirementDecision` (659–666) with the supplied rules. `FederalRetirementDecision.assess` (21–96) checks original exposure, death inside the horizon, election and policy eligibility. `SpousalInheritanceAdmission` (48–82) retains opening inherited obligations and fallback checks. `FederalRetirementIntegration` (40–54, 200–219, 235–238) retains actual succession and source checks. No plan or account substitution, mode rewrite, exception-based selection, license lookup or legacy retry occurs.

`SpousalIraRmdPolicy` (298–421, 557–655) binds the original owner, beneficiary, prior balances, death-year policy and authorized spending. `ProjectionEngine` (1616–1650, 1959, 2836 onward) applies taxable survivorship, projected prior December 31 balances and annual filing status. `SpousalIraRmdMembership` (152–177, 238–321) retains authority, effective recipient, ordinary access and beneficiary factors. `ProjectedWithdrawalAllocator` (320–336, 492 onward) retains payer selection, mandatory distributions, strategy ordering and tax debits. No worker, formula, benefit, rule resource or source priority changed.

## V4 evidence and limits

All 75 target independent observations produced `INDEPENDENT_STATE_OFF_NIIT_OFF_V1/FEDERAL-ONLY-STATE-LOCAL-OFF-V1/FEDERAL_COMPOSITION_SUPPORTED`, V4, annual schema 16. The probe compared the actual completed retirement decision to inspection and checked original plan equality before and after execution. `FrozenIndependentTaxInputs` (64–159) binds original raw absence or value, accounts, policy and government rules. Complete capture and replay (372–437) validate canonical encoding, actual policy, annual records, assets, summary and people. Each variant has its own input digest. No NIIT or forward scope applies. **V4 suffices. No concrete need for V11 was found.**

* **Authority and access.** There were 16 primary and nine spouse deaths, 17 Owner and eight Beneficiary elections. The original occurrence remains identifiable. A deceased IRA is restricted during each represented death year. Ordinary access starts the following January. Both treatment status and recipient were checked even where Checking pays expenses and the IRA has no ordinary debit. Original joint Checking in 15 cases and Brokerage in one transfer to the survivor in the death year. The nine without such a transfer keep the existing V2 versus V4 taxable flag distinction.
* **Provenance.** The young two-IRA Owner and young Traditional IRA reserve Owner have a V2 access stamp and no V4 access suffix. The other three of G1A's five stamp differences remain deferred. V4 derives the access flag from the original owner, election, birth dates and chronology via `needsOwnerAccessibleSuccessorPolicy` (698–722). SEP/SIMPLE have their own ordinary access in membership. A missing legacy badge does not imply restricted access. The young A0 actually paid $30,000 spending and $1,613.6357854412800000 tax funding in 2028 and 2029 for the spouse. Across 25 BASIC oracles, 7 successor spending, 7 tax and 20 RMD receipts have verified treatment and recipient. All alternate receipts and ledger rows matched.
* **Chronology.** Eight deaths precede the first distribution year, four are in 2035 at commencement and 13 are January 1, 2036 after commencement but before April 1, 2036. All 25 precede the applicable RBD. There is no post-RBD decedent minimum in this population. The 17 true death-year policy flags do not establish an amount due from the deceased. Living survivor payments remain separate. For example, the 2035 primary-death Owner household pays $20,325.20 from the living spouse and $39,340.63 in 2036 under Owner pooling. Each reserve RMD case pays $20,325.20 in 2035, zero in 2036 and the applicable successor minimum in 2037. Prior balances come from projected closings. Opening-at-death, inherited obligations and true post-RBD calculations have no new admission.
* **Beneficiary.** Ten annual obligations across eight groups retain decedent, beneficiary, first distribution year, exact prior balance, divisor and amount. The 2035 deaths start in 2036 at 14.1 then 13.3. The six reserve Beneficiaries start in 2037 at 13.3. A $479,674.80 closing yields $36,065.77 versus $20,946.50 for Owner. Inherited positions remain excluded from conversion. Owner IRA pooling, product-specific identity, full pretax treatment, unsupported basis and the assumed completed SIMPLE two-year period follow the [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md). Actual legal access, plan restrictions and penalties remain outside the model.
* **Rule binding.** Frozen government SHA-256 is `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. V4 stores applied divisors and depends on the installed reviewed Single Life table. The ordinary branch previously used the shape-checked lookup alone. Reusing `FrozenSingleLifeRmdTable.captureBundled` verifies `292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94` before use, as on existing verified V4 paths. No table was embedded or replaced. A missing or altered installation now fails closed for this branch, including BASIC. This is an operational dependency for those histories.

## Comparison results

| Supplemental G1B ordered population | G1B | G1C |
|---|---:|---:|
| All three independent modes match | 352 | 377 |
| BASIC only | 109 | 84 |
| All refused | 7 | 7 |
| Total | 468 | 468 |

**80.6%** three-way independence and **98.5%** coverage by at least one mode (461/468). There were 468 legacy successes. Absent, BASIC and ADVANCED calculated 377, 461 and 377 respectively. Total 1,872 observations, 1,683 calculated, 189 expected refusals and zero unexpected errors. The 50 alternate-mode gains are supplemental. All other 1,822 lines are byte-identical to G1B.

The G1B probe, ID file and comparator were reused under `target/b2g1c`. ID file SHA-256 `62A09B073FCEF7FA55C90645F457606BB32D3355FE186675812BE280BD8B4393` matches G1B. `CompatibilityFixtures` and `TaxCompatibilityTest.Session.observe` executed each legacy control followed by its BASIC, absent and ADVANCED requests. Absent means actual omission before capture. The supplemental probe added decision, effective ownership and ledger assertions. Local reproduction from the captured observations uses `node target/b2g1c/build.cjs cases` and `node target/b2g1c/stats.cjs`. The first command writes a scratch CSV. The delivered crosswalk preserves G1B columns and adds prior classification, change, chronology, access, annual minimums, divisor evidence, reporting and diagnostics. Blank target-only fields on unchanged groups indicate no G1C reclassification.

For each gain, the BASIC line matched the old successful oracle byte for byte. The changed lines retained their G1B raw plan, resolution, preference and fingerprint. Within each successful triple the only distinguished fields were route ID, raw mode, legacy resolution, plan document with that single field changed and derived input identities. Numeric tokens were read at original textual precision. Full serialized annual, non-investable, summary and people payloads, receipt and debit order, original account references, ledger and restored-year digests had to match. No tolerance, receipt stripping or policy normalization was applied. Legacy controls remain separate. The G1B legacy differences for these groups include 24 zero-valued Basic markers and one identical annual payload, with the access and taxable flags above.

**Zero mismatches** in balances, growth, ownership, access, transfers, RMDs and payers, beneficiary evidence, spending, tax funding, income, deductions, AGI, taxable income, federal tax, Medicare/IRMAA, retained assets, net worth components, policies, disclosures, reports or deterministic replay. All accepted independent years showed state/local disabled, zero state tax, no state calculation, no NIIT receipt and no synthetic calculation-mode receipt. A throwing Michigan calculator confirmed bypass through the actual federal worker across both elections and product families. All three modes used the same deduction of $32,200 through death and $16,100 thereafter under the fixtures' zero indexing assumptions. The configured joint status changes to single in the following year.

There were 24 groups with withdrawals, 15 with tax funding, 17 with RMD, 22 with federal income tax, 21 with Medicare and 14 with retained cash. Counts overlap. One primary pension has no survivor election, one has survivor benefits and one reverse-death case has two pensions with survivor elections. No target has growth, conditional benefits, conversion, joint retirement ownership, single-person opening, both alive throughout, partial opening year, Roth or employer-plan succession. Those scenarios do not define these 25. Existing supported forms remain covered by unchanged controls and focused regressions. No previously successful path was withdrawn.

## Permanent compatibility

`TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` passed the register, capability checks and ApprovedAdmissions reversal chain. Its 3,095 attempts include 32 aliases for 3,063 distinct fingerprints. There were 1,588 successes, 1,467 expected refusals including 40 funding shortages, eight inherited IRMAA errors, **zero new errors and zero transitions**. The errors are the same two married-separate and six head-of-household or qualifying-surviving-spouse bracket gaps. V2 through V10 success counts were 1,028 / 103 / 241 / 20 / 22 / 17 / 8 / 142 / 7.

| Explicit configuration | Success | Refusal |
|---|---:|---:|
| T01 OFF / OFF | 93 | 10 |
| T02 OFF / ON | 50 | 57 |
| T03 estimator / OFF | 20 | 87 |
| T04 estimator / ON | 0 | 103 |
| T05 individual state / OFF | 58 | 65 |
| T06 individual state / ON | 27 | 96 |

Each stream matched the G1B report and the preserved pre-edit bytes in `target/b2g1c/before`. No expected fingerprint, register or ApprovedAdmissions entry changed.

| Stream | G1B and G1C SHA-256 |
|---|---|
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

## Lifecycle and regression record

Tests changed under `src/test/java/com/daviddunn/retirementplanner/`.

* [domain/projection/IndependentTaxProjectionTest.java](src/test/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjectionTest.java) exercises supported decisions, OFF pricing, both death directions, both elections, SEP/SIMPLE, conflicting opening data and final-year death. Existing negative controls protect missing election, earlier cohorts, inherited opening obligations, invalid joint ownership, schedules, unauthorized conversion, shortages, unsupported product sets and strict T02 SEP.
* [ui/controller/T01FederalDispatchTest.java](src/test/java/com/daviddunn/retirementplanner/ui/controller/T01FederalDispatchTest.java) compares all 24 distinct triples. Three representative histories use production controlled calculation, Save, Save As, close/reopen, Current and Original associations, two swaps with saves, ledger and replay. Fixture generation reopens the final saved copies. Three legacy inputs use real controller controls. All three independent profiles test cancellation and stale publication. No plan rewriting occurs during execution.
* [persistence/ProjectionSnapshotPersistenceTest.java](src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java) round-trips the codec and rejects eleven altered documents across young Owner and SEP Beneficiary. Changes to original owner, election, chronology and government identity use recomputed input digests. Changes to ordinary access treatment, added legacy stamp, prior balance and divisor probe retained evidence.
* [ui/charts/ProjectionPdfExportTest.java](src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java) reopens the three histories and exercises Results Summary, Yearly Details, annual ledger owner, effective recipient and status, plus View PDF and Save PDF with identical extracted text. The tests check OFF/OFF, projection identity and representative payment amounts. Native Windows acceptance included both swap directions.

**Isolated replay.** `target/b2g1c/Isolate.java` used a platform-parent class loader without installed government or NIIT resources. All six production roles restored with original account and ledger checks when the verified Single Life table was visible. With the table missing and again with only an extra newline, both Beneficiary roles failed closed each time. The four Owner roles still passed in each run. This probe changed no installed rule. See `isolated.log` and the [six fixture instructions](TAX-CONFIG-B2-G1C-NATIVE-WINDOWS-ACCEPTANCE.md).

**Maven results.** IntelliJ bundled Maven, Java 25, offline with the project-local Codex repository. Runs overlap and must not be added. Logs are under `target/b2g1c`.

| Log | Selector or scope | Outcome |
|---|---|---|
| red, domain-proof | IndependentTaxProjectionTest#ordinarySuccessionUsesActualDecisionAndBypassesState | Four expected pre-edit errors, then 4 passed before adding SEP/SIMPLE cases |
| traditional | T01FederalDispatchTest#traditionalSuccession, IndependentTaxProjectionTest, FederalSuccessionCapabilityTest | 62 passed |
| sep | T01FederalDispatchTest, IndependentTaxProjectionTest, FederalSuccessionCapabilityTest | 147 passed |
| lifecycle, history | T01FederalDispatchTest#successionHistory+successionLegacyInputs+traditionalSuccession+sepSimpleSuccession,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions | Missing test import corrected, then 46 passed |
| integrity | IndependentTaxProjectionTest,ProjectionSnapshotPersistenceTest#ordinaryIndependentSuccessionRejectsFalseEvidence+forwardIndependentAuthorityRejectsMismatchedEvidence | 37 passed |
| focused | Exact final selector below | 872 passed, zero failures, errors or skips |
| native | T01FederalDispatchTest#successionHistory+successionLegacyInputs with fixture generation | 6 passed |
| permanent | TaxCompatibilityTest | 1 passed |

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions+restoredSuccessionUsesBothResultsPdfActions+independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence+ordinaryIndependentSuccessionRejectsFalseEvidence,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest,AccountProjectionLedgerTest,SinglePersonAccountProjectionLedgerTest,ProjectionYearDetailsOrganizationTest,SpousalSuccessorOrdinaryWithdrawalTest,SpousalIraDeathYearExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,IndependentFederalRestorationTest,BoundedNiitProjectionTest,MixedFederalRestorationTest
```

**Regression decision.** The production diff is limited to T01 admission, selection of the existing verified beneficiary loader and dispatch to the existing frozen reporting resolver. Financial workers, settlement, succession and divisor algorithms, evidence contracts, serialization and all three streams remain unchanged. Focused, isolated, permanent and complete supplemental runs are sufficient for this boundary. No full bounded or unfiltered run is claimed. [E2](TAX-CONFIG-B2-E2-INDEPENDENT-FEDERAL-RESTORATION.md) and [B2-F](TAX-CONFIG-B2-F-CONSOLIDATED-CERTIFICATION-AND-B3-READINESS.md) remain prior evidence only. Existing approved skips, performance exclusions and inherited issues remain. Full consolidated bridge verification is required before B3. Legacy Social Security swap and Monte Carlo checks passed. Independent analyzer restoration remains deferred.

## Limits and owner decisions

The 84 BASIC-only comparisons still fail first at the certified Basic capability requirement for absent and ADVANCED. Seven original Roth groups still refuse every independent mode, including the original Traditional IRA prerequisites under BASIC. All of these observations match G1B. Failure diagnostics remain in the crosswalk. No new restriction was added for development convenience.

| Deferred G1B population | Count | Evidence to establish before restoration |
|---|---:|---|
| Mixed IRA | 4 | Original Roth identity, authorized transfers and retained beneficiary treatment |
| Original rollover | 5 | Original occurrence, opening facts, authority and young Owner access |
| Traditional 401(k) and 403(b) | 3 + 3 | Plan or contract minima, rollover evidence and successor access |
| Expanded employer | 57 | Product-specific authorities, minimum payers, mixed sources and retained transfers |
| Survivor conversions | 12 | Schedule, actual source authority, RMD exclusion and tax funding |
| Original Roth refusals | 7 | Separate financial admission decision, no successful independent oracle |

These are existing boundaries. The first five rows previously calculated under BASIC. The last row has legacy successes only. No wider support history is assumed. **Recommend G1D for the four mixed IRA groups** (`L01-FL-preRbdOwner`, `L01-FL-preRbdBen`, `L01-MI-reportedOwner`, `L01-MI-reportedBen`). There is insufficient evidence to combine the remaining families safely. They can share comparison tooling, with separate proof and stop decisions for distinct worker and evidence contracts. No sequencing change or combined admission is implied.

G1D requires separate authorization. No financial policy, migration, V11 or permanent admission approval is needed for G1C. Strict SEP T02, wider bounded NIIT, the 51 [proposals](TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv), four NIIT conflicts, state restoration, estimator plus NIIT, history retirement, B3, licensing, basis and taxable distributions remain deferred under the [roadmap](docs/Roadmap.md).

The pre-checkpoint inventory matched all 38 starting tag references, 21 pre-existing untracked files by SHA-256 and 35 tracked prior TAX-CONFIG files plus AGENTS.md by SHA-256. The index stayed clean. `git diff --check` passed. The certification tag is `aledrix-tax-config-b2-g1c-certified`.
