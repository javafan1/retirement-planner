# TAX-CONFIG-B2-E federal capability restoration and mode decoupling

## Certification decision

**Certified within verified scope. 40 of 41 candidates restored.** All 1,541 prior successes, including all 46 B2-D admissions and 135 V9 successes, remain equivalent. No unauthorized admissions or unexplained differences were found in 3,063 distinct inputs. One strict independent request still lacks an authorized owner-accessibility record. Owner-reported native Windows acceptance passed 8/8. B2-E2, B2-F and B3 remain unstarted.

| Group | Restored | Execution and complete authority | Remaining |
|---|---:|---|---|
| B03 | 13/14 | Controlled T02 strict V4 | Young successor needs historical approval |
| C01 | 13/13 | Six ordinary V2, six controlled T01 V4, one strict V5 | None in this set |
| B10 | 14/14 | Seven ordinary V2 and seven bounded V9 | Eight additional probes still short of cash |
| Total | 40/41 | 21 normal legacy, 19 controlled independent, all annual schema 16 | One refused |

[Transition register](TAX-CONFIG-B2-E-APPROVED-ADMISSION-TRANSITIONS.csv) records each original ID, fingerprint and diagnostic, implementation, scope, outcome, worker, authority, schema, oracle, ownership, life cycle and outstanding dependency. Accepted rows also pin canonical input digest, provenance, annual evidence, ledger and replay. [Independent V9 and B3 readiness](TAX-CONFIG-B2-E-INDEPENDENT-V9-INTEGRATION-AND-B3-READINESS.md) covers the six non-equivalent controls, all families, alternatives and decisions. B3 is blocked.

## Entry and repository integrity

On 2026-12-15 the current branch was main. HEAD, local main, local origin/main and live origin main all resolved to efe4242096c048ab65c8c033e186b07f4bdc17f9. Verified the tag object and peeled commit locally and with git ls-remote. B2-D's certification and report record 402 successful automated tests, all 46 transitions, 1,541 successful inputs, 135 V9, exact authorized comparisons and native 6/6. These are prior results. The annotated and peeled references agree with the remote.

```text
2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47 aledrix-restore-r4e-certified
a7a9c8013e68b191ed2650701b9b8148357f4421 aledrix-restore-r4e-certified^{}
d4e1a6021f13f37e48059c151410b900eca067f3 aledrix-tax-config-a-audit-complete
e577c89180812a19f4194a51ec89d05d72785a6a aledrix-tax-config-a-audit-complete^{}
7d80e0a0a28b0c3ba3c8327ef3fd4321745370ec aledrix-tax-config-b1-certified
62cb0639e1f4b1ff21611ce3e1ef5cc4d7b05752 aledrix-tax-config-b1-certified^{}
7d32661f6fffe0ede2fc72e15a73cb9c7513ffd1 aledrix-tax-config-b2-a-certified
ebab0813a80b4e20292c009be7aca26012752ed2 aledrix-tax-config-b2-a-certified^{}
23d881ff9ecd8d7806e89093974e68d7bf40e10a aledrix-tax-config-b2-b-certified
fc2f3c6489fb3712620ac7a4c103f8757f94298e aledrix-tax-config-b2-b-certified^{}
64a03076ce5a33db18c9fb94b80f48bdbc73bde8 aledrix-tax-config-b2-c-certified
9d3fd760b0e4d56b5529ecd3cba274d222ca8339 aledrix-tax-config-b2-c-certified^{}
39829cc9f5611b25d28efee4366b6e8c0db91c91 aledrix-tax-config-b2-d-certified
efe4242096c048ab65c8c033e186b07f4bdc17f9 aledrix-tax-config-b2-d-certified^{}
```

The index was empty. AGENTS.md was the sole tracked modification. The other 21 paths in the entry manifest below were untracked. No other applicable instructions or overrides were found. Verified all 22 owner hashes at handoff. No edits to their contents, earlier reports, earlier registers, build settings, resources or line ending configuration. The implementation phase ended before staging, commit, tag or publication.

## Architecture and scope

Reviewed the modeling policies, roadmap and root instructions, A audit, inventory and migration plan, B1, B2-A through D reports, B2-C restriction evaluation, experiments and inventory, B2-D register, compatibility matrix and audit, R4E-D checkpoint and related spousal, federal, conditional benefit, Roth, bounded NIIT and frozen evidence reports and tests. Used their original inputs and comparative worksheets. No repeat of the A audit, 880 experimental attempts or pre-change harness.

**Reusable unchanged.** TaxPolicyResolution preserves raw, implicit and independent choices. FinancialCapabilityResolution selects the fresh entry. FederalRetirementCapability and FederalRetirementDecision select and validate the federal profile. SpousalInheritanceAdmission, SpousalIraRmdPolicy and RothEmployerSuccession already determine valid requests, timing, effective ownership and transfers. Existing conditional eligibility, payment and pension services, withdrawal allocator, RMD and conversion services calculate amounts. IndependentPlanTaxPolicy and the frozen factories bind reviewed inputs. CompleteProjectionSnapshot and the annual and ledger readers supply historical validation. No new financial service, financial formula, persisted field, authority, annual schema or source classification was introduced.

**Extended in four production files.**

1. FederalRetirementIntegration.requireFederalOnlySuccession previously required resolved Basic even for an explicit federal request. Removed requireBasicMode there. Keep legacy modeled NIIT on its selected frozen route. For independent state OFF, assess strict source support, scheduled conversion, exposure, original product set and need for access evidence. The shared ordinaryIraSources check requires a spouse, exposed deceased Traditional IRA before the last year and only original Traditional IRA, Roth IRA, Checking or Brokerage. NonqualifiedAnnuityAdmission still blocks strict unqualified sources. Failed cases keep the prior diagnostic. The separate Florida requireBasicSuccessionSources guard is unchanged in meaning.
2. IndependentTaxProjection.requireCapability uses actual matching independent choices for this ordinary federal set, ON or with conditional benefits. It no longer separately requires raw Advanced or Basic for that subset. The worker still checks the election, timing and eligibility. The raw field is preserved, including when different from the usual pairing. No synthetic edition. Other independent and state bridges retain their existing guards.
3. FederalRetirementIntegration.requireFederalSuccessionSources replaces the blanket C01 guard with schedule, original IRA and benefit checks. Reuse the existing schedule check. Permit eligible fixed-date/death generic non-annuity cash flows without modeled NIIT and qualified principal within strict source limits. Modeled cases with Brokerage, unsupported schedules and missing access evidence stay blocked. ConditionalBenefitAdmission, recipient and source rules continue to apply. SpousalIraRmdPolicy now recognizes an exposed original Roth through its existing federal requestFailure check when Roth succession applies, without requiring an unrelated deceased Traditional account. The new match covers the legacy Roth IRA, Checking and Traditional IRA subset without conditional benefits or enabled conversions.
4. ProjectionEngine rejects mismatched explicit pricing for independent supported succession. Newly admitted V4 Beneficiary runs bind the reviewed FrozenSingleLifeRmdTable through the existing RMD service. Pricing stays immutable per run through initial federal tax, RMD and income attribution, bracket fill, funding retries, gross-up, state pricing, MAGI, Medicare and final settlement. Legacy omission, explicit OFF, strict and bounded ON remain distinct. No annual mode selection added.

**Missing.** V4 cannot affirm the young-successor access decision or independently bounded V9 scope. Candidate selection still validates sources both at capability inspection and at execution. This protects direct and frozen execution callers. Strict preflight also preserves the original diagnostic before the worker. Consolidate further only when both can consume a validated decision bound to the same frozen input. No parallel retirement algorithm or temporary override flag.

## Exact differential proof

| Distinct inputs | B2-C | B2-D | B2-E |
|---|---:|---:|---:|
| Calculated | 1,495 | 1,541 | 1,581 |
| Of which V9 | 135 | 135 | 142 |
| Refused | 1,560 | 1,514 | 1,474 |
| Inherited execution errors | 8 | 8 | 8 |
| Total | 3,063 | 3,063 | 3,063 |

ApprovedAdmissions checks the original B2-C inventory groups and exact ID sets, unique register rows, original diagnostic, stage, classification and fingerprint. The one unresolved row retains its old outcome. There is no alias permission. TaxCompatibilityTest pins the observed streams and separately reverses B2-E to B2-D, then includes the original B2-D reversal for B2-C. Reversal keeps input identity and reconstructs only the named old records. All other lines enter the protected digests unchanged. No global field exclusions.

A separate line-by-line comparison against the archived streams (target/b2e/compare.ps1) verified the same ordering, exactly 3,047 unchanged attempts and 48 changed attempts in **each** stream of 3,095, including preservation of the 32 aliases. All 46 earlier differences remain byte-identical to B2-D. For the 40 admissions, refusals become actual annual results, with supported capability, profile, pricing, evidence, stamp and replay specified in the register. B03 removes MODE_INTEGRATION_UNAVAILABLE, C01 removes TAX_SOURCE_ATTRIBUTION_UNSUPPORTED and B10 resolves UNSUPPORTED_POLICY_OR_ACCOUNT. Legacy L03 B10 now reaches bounded frozen execution instead of the rejected ordinary profile.

Eight B10 inputs change diagnostic only in the sense of admission. They remain refused with no accepted authority. The former missing Traditional prerequisite gives way to an eligible election, actual worker and a structured 2035 withdrawal failure. Required $30,000, available $0, shortfall $30,000. The exact identities are each prefix L01-MI-success and L03-MI-success combined with each suffix below.

```text
PrimaryDiesRmdOwner-ROTH_IRA-PRIMARY
PrimaryDiesRmdBen-ROTH_IRA-PRIMARY
SpouseDiesRmdOwner-ROTH_IRA-SPOUSE
SpouseDiesRmdBen-ROTH_IRA-SPOUSE
```

The 32 earlier shortages remain separately protected. All remaining refusals and eight inherited errors retain their original rows. No substitutions for the blocked case.

| SHA-256 | Financial | Policy | Capability |
|---|---|---|---|
| B2-C reconstructed | 12214408E0F7D9F0381ECD4BE0A3F16C2F52D06271F4A14131509C22C182B30C | 8C173C467367B64F76E8F991BB986ABF087E890294702BAE8B9A6F440F6D5F8C | B0499C5F60E025716D84BDA3EA00FEE47DD9E9827BD90E30B0E8B01584584D26 |
| B2-D reconstructed | 679D7DD17717641E6F970CAF4E9689A647DDFFBFBCD604BD43A7F6A8482D2D12 | 72EF24F38A79BC1BE7C20B9E79D97B68056B20027247D109E01AD854D5CBB89E | 598900B69301A1AE8372595EA8560975B2274EB5AA2C0B2B989F8E50B080EF25 |
| B2-E certified | 340FEF688AED1222B2E937B6B23D5CB131297AF684E138B856B8E3F9AEA66B33 | 6D3B72FDC6D78F46A4A07D5B7BC82590AE18B6296FCAC60136BEDC6E0B50608B | 2A8729AEDAC1DD66A5C514C8776D463C1C5C6263818190F3D97FD49801EA97A4 |

Successful inputs comprise 1,010 single, 156 married both surviving, 319 primary-first and 96 spouse-first. The 40 restorations comprise 26 primary-first, 14 spouse-first, 26 Owner and 14 Beneficiary settings. All target exposed survivor accounts. Single and both-surviving cases have no such new election. The successful authorities are V2 1,028, V3 103, V4 241, V5 20, V6 22, V7 17, V8 8 and V9 142. V1 remains historical. Entries are federal 834, independent 241, estimator 103, detailed 268, shared zero 130 and controlled Arkansas 5.


## Financial and historical evidence

Across 162 new annual rows the tests reconcile account opening plus recorded inflows less outflows to closing by account occurrence and original name and owner. They check effective payees, the death-year restriction or RMD, survivor status, source and destination types, conversion and distribution totals, tax versus ordinary debits and annual ledger digest. For these zero-growth fixtures, closing accounts plus retained assets equal opening wealth plus guaranteed receipts less ordinary spending, Medicare and federal tax within one cent. Retained assets cover ordinary need first, then applicable tax need. Transfers never create wealth. State tax is OFF. Independent and paired Roth economics are compared separately from NIIT receipts, which are checked in the complete streams and annual tests. Amount comparisons normalize decimal scale. No such normalization applies to protected streams.

### B03 ordinary federal succession

Thirteen T02 V4 successes agree with the corresponding L03 controls on economics and account ledger. Four RmdConvertSched controls use bounded V9. Their independent counterparts use strict ON and have no bounded exclusions. All restored modeled cases carry a real annual zero NIIT receipt. Both mortality directions, pre- and post-RBD controls, both Traditional elections, versioned conversions, zero conversions and the qualified principal case are covered.

* In scheduledOwner in 2040, $808,000 / 20.2 = $40,000 from the original primary IRA to the surviving spouse. The spouse converts $20,000 from the spouse IRA to the spouse Roth. AGI $60,000, federal $2,840. Closing balances in order are $768,000, $80,000, $100,000 and $30,000. In 2041 Owner has no RMD here. Scheduled Beneficiary requires $768,000 / 18 = $42,666.67. Beneficiary IRA dollars cannot fund the conversion.
* reportedOwner and reportedBen have 2035 household minimums of $15,000 and $10,000 respectively. The reported Beneficiary obligation starts in 2037. The separate pre-RBD controls first require $369,000 / 24.6 = $15,000 in 2037 for Owner and $246,000 / 16.4 = $15,000 in 2035 for Beneficiary. Conversion cutoff remains $50,000 RMD, zero conversion and $1,780 federal.

**Deferred B03** — I02-MI-couplePrimaryDiesYoung, e9313329590461e714fb1aaaf0e2b2ccd160f4bf29ffc649b1ee9936ff6c38e7. Both born in 1978, primary dies January 2027. The original A0 primary IRA remains restricted that year. In 2028 the supported L03 control uses A0's $470,000 opening for the spouse's $30,000 ordinary spending and $1,613.63578544128 tax debit, leaving $438,386.36 versus A1 $470,000. No minimum or conversion. B2-C's mode-only experiment reversed the balances. Passing the canonical access decision fixed the ledger in the access experiment (5dff68246826800b080230349f7de208843f71a933e9e33f00afd53536b57707) but still omitted the access marker. Current strict V4 execution does not enable that access policy. independentProvenance and replayIndependentTaxPolicy require the exact existing stamp. Adding OWNER_ACCESSIBLE_SUCCESSOR_STAMP or inferring it on read would extend the historical contract. The original refusal and absence of publication are tested. This input was previously refused. Seek separate approval for forward evidence and pass the same canonical decision into execution and replay before restoring it. No silent ownership change.

### C01 conditional income

* In 2027 the $10,000 qualified principal is excluded and reduces retirement funding to $22,434.80 including Medicare, AGI $22,434.80, tax zero. A $10,000 taxable lump sum instead enters AGI of $32,460.89 after funding and produces $26.09 tax. The subsequent single-filer control gives $1,945.65. Death-year filing stays joint despite January 1 death.
* The recurring payment is $500 × 12 = $6,000 annually from 2027 through 2029 in the death case. The fixed-date payment goes to the living primary in 2026 only. The tests verify each receipt against its definition, event and start dates, payee, months, gross, excluded and taxable portions, and zero receipts outside the payment period.
* Full scheduled controls have $105,048 gross before death. In 2035 the survivor receives $36,000 own pension, $18,000 survivor pension, $18,360 Social Security and $6,000 conditional income, totaling $78,360. $500,000 / 24.6 = $20,325.20 RMD. A $25,000 same-owner conversion follows. AGI $120,931.20, tax $10,151.74. In 2036 household minima are $40,281.64 Owner and $54,645.58 reverse Beneficiary. Beneficiary calculations check actual prior balance, first distribution year, factor and rounding, including 14.1 and 13.3 where applicable. No new insurance, pension or NIIT classification.

### B10 original Roth

Seven matched pairs across V2 and bounded V9 agree on economics and ledger. Both Traditional settings leave spousal Roth treatment as owner. The opening Roth stays $500,000. A restricted death-year Roth cannot close a cash gap. Ownership changes on January 1 the following year. There is no beneficiary Roth minimum or pretax conversion source. Qualified distributions remain assumed. In the young reserve fixture alone $200,000 joint Checking less four $30,000 payments leaves $80,000, giving $580,000 total. The post-reserve controls end at $565,391.20. Late combination cases include a separate $10,162.60 Traditional minimum in 2035 and end at $780,521.60. No special access clocks or penalty logic.

### Other protected controls

* All 18 products and V9 combinations are listed in the readiness assessment. The original mixed 2040 minimum and AGI remain $72,000, tax $4,280 and designated Roth transfers $475,000. 2041 Owner $92,035.59 and Beneficiary $103,405.39. Brokerage-funded survivor has $40,000 minimum, $20,000 conversion, $60,000 MAGI, joint Brokerage spending $12,434.80 and tax debit $2,840, closing $84,725.20. Positive bounded NIIT recognizes $5,760 with $300,000 MAGI, $218.88 NIIT and $49,686.88 federal.
* California reviewed 4% estimate $1,800.95. Arizona $5,020 federal plus $1,097.50 detailed state from Checking $6,117.50. B2-D employer estimate fixture retains $17,504.71 IRA, $7,547.17 401(k) and $5,660.38 403(b), total $30,712.26. Michigan OFF control has $18,867.92 RMD, $25,000 conversion, $43,867.92 AGI and zero state on those facts. All 46 earlier price and replay checks passed again. No change to estimator isolation, detailed availability or state preference.

### Capture, publication and reader limits

Every admitted record passed actual controller execution and acceptance, input fingerprint and digest, raw and independent policy, authority, annual evidence and replay checks. The independent cases used the existing controlled worker. Each case went through Save As, save Current as Baseline, add $100 to the final account, invalidate and recalculate a distinct Current, Save, Save As, replace active plan, reopen, restore both roles, swap, save, swap back and save. The test checks role IDs, documents, annual graphs, restored policy, ledger and replay. Cancelled and edited controlled work cannot publish. The shortage and blocked paths publish no incomplete snapshots.

Reopened Results View PDF and Save PDF actions were exercised programmatically with text comparison for I02 scheduledBen, I01 reverse FullSchedBen, L01 FullSchedOwner, L03 CondLife, L01 YoungReserveOwner and L03 reverse post-reserve Ben. The UI displays guaranteed income separately from RMD. Annual amounts and postings are checked at source. Native acceptance is separate.

All 40 have evidence under existing contracts. V4 includes frozen government rules and, for ON, frozen NIIT. **V4 has no embedded Single Life payload.** For the seven new V4 Beneficiary cases replay requires the installed digest-checked v1 resource. The annual evidence includes the applicable prior balance, commencement, divisor and obligation. A missing or changed table fails closed. V2 retains its existing replay dependencies. Frozen V5–V9 retain their own rule payloads. Earlier readers can reject newly admitted records under their old gates. No migration or reinterpretation of accepted records was made.

## Safeguards and remaining restrictions

Exact earlier populations are keyed by restriction ID and blocked/successful lists in the [B2-C inventory](TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv). All following gaps predate B2-E. Broader historical support before the recorded checkpoints is unknown unless described in those reports. No previously passing input was removed. Risk reflects financial and replay implications.

| ID and location | Evidence, purpose and disposition |
|---|---|
| B01–B05, B15, B22, B27. IndependentTaxProjection.requireCapability, FederalRetirementIntegration, SpousalIraRmdPolicy.requestFailure, ProjectionEngine scheduling helpers | Removed the ordinary federal proxy on the proved subset. Raw guards remain for unverified products and Florida state compatibility. Existing pending schedule UI gates can still reject conditional editing. Applied FullSched inputs execute. Preserve old state history and use shared capability when bridging new setup and dispatch. Medium to high risk before B3 and STATE-RESTORE. |
| B03, B16, B19–B21, B24. FederalRetirementCapability.select, validateProjectionInputs and frozen constructors | Other 27 B03 probes and the young case remain refused. The six I02 all18 controls expose strict Brokerage failure after product gates. Frozen provenance and family validation protect direct execution. Use existing bounded worker only with approval and correct evidence. High risk before B3. |
| B06–B14, B23, B25. SpousalInheritanceAdmission, SpousalIraRmdPolicy, RothEmployerSuccession and source checks | Keep household and account validity, opening exposure, positive balances, election, participant details, age cohort, RBD and death-year sequencing, rollover confirmation, receiver, versioned schedule, beneficiary and capacity safeguards. B2-C cutoff probes exposed additional chronology failures. FED-COMPAT must address pre-1960 and separately inherited openings with historical tests. High risk. |
| C01, C04–C09. requireFederalSuccessionSources and NonqualifiedAnnuityAdmission | Other 11 C01 probes include six schedule and five source blocks. Pension, positive survivor terms, taxable conditional, strict Brokerage and cash growth still need applicable qualification. Keep qualified principal distinct. Reuse statutory source checks and receipts in NIIT-RESTORE. High risk. |
| B17, B26. Allocator and controller | Actual funds, cancellation, detached input, captured configuration and preference revisions, cache identity and stale rejection are genuine safeguards. Eight newly reached B10 funding failures require cash, never an early transfer. |
| C03, C23. requiresBoundedFederalNiit and estimator admission | L03-MI-singleSurplusGrow and 25 married estimator successes in experiments remain exact refusals. Preserve strict worker choice and reviewed funding proof. NIIT-RESTORE and EST-RESTORE respectively, high risk. T04 and additional state succession remain deferred. |
| B18 and supplemental D01. IrmaaRules and ProjectionEngine settlement | Eight uncovered filing-status errors remain errors. Medicare MAGI $33,217.91 versus final AGI $36,125.14 in the estimator example reflects different pricing stages. No tier change established. FED-COMPAT must review lookback, status, MAGI definition, premium timing, taxable funding, possible threshold crossing and historical evidence before altering behavior. |

Ordinary withdrawals assume access by the authorized modeled owner irrespective of age or employer restrictions. Actual plan access and early penalties are outside the model. Economic access confers no rollover or conversion eligibility. No nondeductible IRA or after-tax employer basis, gain inference, investment distributions or reinvestment. Brokerage proceeds retain unknown taxable gain. Analyzer execution, optimization and licensing were untouched. Full analyzer equivalence is unverified and outside this phase.


## Verification and regression decision

IntelliJ bundled Maven, Java 25, offline with the project-local repository. Use the selectors below as the value of $selection, one per invocation. The logs are local under target/b2e. Supporting iterations, the isolated tag reproduction and repeated tests do not add to the total.

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selection" test
```

**664 distinct focused tests passed across the corrected selections.** The original focused.log selection ran 631, with 628 passing, one failure and two errors. Two old controller fixtures depended on overriding selectsFreshBasicEstimate after B2-D switched dispatch to FinancialCapabilityResolution.freshEntry. Both failed identically in six isolated tests on the B2-D tag (base.log). CombinedSpousalExecutionTest now exercises real pre-mode detailed dispatch and explicit Basic retained history including both refusal messages. FederalOnlyDesktopHistoryTest checks actual estimator selection and preserved accepted projection, then opens the historical Florida role for the existing swaps. No production state change. The third issue was a new test mutating locked independent settings. It now constructs the actual I02bas fixture. Earlier development iterations corrected test parsing, numeric scale and PDF field expectations. No financial expectations were adjusted to force success.

corrected.log passed 112/112, replacing the 79 tests of the four overlapping classes and adding 33 scheduling and survivor cases. final.log passed 126/126 including all changed controller and domain classes, the 46 state checks and the permanent harness after binding the five register evidence fields. These overlap the 664. No outstanding focused failures or skips. Six Results PDF cases passed in focused.log. The compatibility harness is one test, independent of its 3,063 scenarios.

**Focused selection**

```text
FederalSuccessionCapabilityTest,FederalAdmissionTest,ProjectionPdfExportTest#restoredSuccessionUsesBothResultsPdfActions,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,LiveFederalCapabilityTest,FederalRetirementFoundationTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalOnlyDesktopHistoryTest,SpousalLiveAdmissionSafetyTest,SpousalIraRmdExecutionTest,SpousalBeneficiaryIraRmdExecutionTest,SpousalIraDeathYearExecutionTest,SpousalSuccessorOrdinaryWithdrawalTest,RolloverIraSpousalExecutionTest,CombinedSpousalExecutionTest,RothEmployerSuccessionExecutionTest,RothSuccessionGrowthTest,RothSuccessionHistoryTest,ConditionalBenefitEvaluatorTest,ConditionalBenefitFinancialIntegrationTest,ConditionalBenefitReportingTest,ConditionalBenefitPersistenceTest,MixedFederalRestorationTest,MixedFederalHistoryValidationTest,FrozenAdvancedIraEnvelopeTest,RunNiitPricingTest,BoundedNiitSourceTest,BoundedNiitHistoryTest,BoundedNiitProjectionTest,StateAdmissionTest#priceAndReplay,ArizonaProjectionAcceptanceTest,BasicEstimatedLiveProjectionTest,TaxCompatibilityTest
```

**Corrected and additional selection**

```text
CombinedSpousalExecutionTest,FederalOnlyDesktopHistoryTest,FederalSuccessionCapabilityTest,FederalAdmissionTest,RothSchedulingExecutionTest,SurvivorIraRothExecutionTest#householdMinimumPrecedesConversionAndRemainsSeparate+postRbdDeathPaysDeathYearMinimumBeforeReverseDirectionSuccession+legacyPolicyAndBeneficiaryTreatmentCannotSupplySuccessorConversion+januaryAgeBoundaryIsExact+missingSurvivorDestinationRequiresConfirmation+taxableFundingAndMedicareDebitsReconcileWithSeparateConversion+targetSolverUsesSuccessorCapacityAndActualReceipt+rebuiltStampCannotCertifyForgedAnnualConversion
```

**Final overlapping verification**

```text
CombinedSpousalExecutionTest,FederalOnlyDesktopHistoryTest,FederalSuccessionCapabilityTest,FederalAdmissionTest,StateAdmissionTest#priceAndReplay,TaxCompatibilityTest
```

**Regression choice.** Broader targeted ownership, chronology, combined accounts, strict/bounded pricing, state, controller and historical tests were warranted. No shared financial algorithm, ownership calculation, solver, annual serialization, replay comparison or new worker was introduced. The changed admission and rule binding paths have per-case financial and lifecycle checks, exact protected streams and no unexplained differences. The complete bounded suite was not necessary again at this checkpoint. At B2-F consolidate coverage using the tested artifacts and repeat only where changes or outstanding integration risks require it. Inspect other uses of the obsolete controller override, including DetailedProjectionTestFixture and survivor conversion UI fixtures, before consolidated testing. They have not all been exercised here.

Reused B2-D's 402 successful checks and native 6/6 as prior evidence for unchanged areas, B2-C's targeted experiments, original reports, tag and comparison streams. B1's bounded 6,837 tests and 35 approved skips are historical. No complete unfiltered suite run or pass claimed. The inherited StateTaxPerformanceAuditTest.financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline and StateTaxPerformanceAuditTest.illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline remain untouched. No benchmark or skip changes.

All 26 rule files checked against the entry manifest, including detailed state resources. No discrepancy.

```text
ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2 government-rules-2026.json
3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c niit-2013-v1.json
292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94 rmd-single-life-v1.txt
```

## Native Windows acceptance

**Owner-reported native Windows acceptance results**

1. Existing comprehensive V9 mixed portfolio: PASS
2. Conditional survivor income with Owner conversion: PASS
3. Reverse mortality with Beneficiary treatment: PASS
4. Qualified death principal: PASS
5. Young original Roth succession and complete History Swap: PASS
6. Reverse original Roth succession: PASS
7. Expected genuine death-year funding shortage: PASS
8. Existing Arizona detailed state calculation: PASS

Passed: 8/8

Failed: 0

Pending: 0

### Reproduction procedure

Eight input-only files in [target/b2e/windows](target/b2e/windows/) were generated by FederalAdmissionTest#nativeFixturesRoundTrip with CompatibilityFixtures and the production JSON repository, reopened and exercised. To regenerate, use that method as the Maven selection above. These files and comparison streams are local build output. Copy only the .json inputs to separate working names. Preserve originals and record initial preferences.

For each, use **File > Open**, then **View > Planning Mode & State Taxes**. Check the stored mode and residence and set the state/local preference as listed. Apply if needed. Preserve the supplied dates, account sequence, death election and conversion schedule. Use **View > Results Summary > Recalculate Projection**, **View Yearly Details** and **View > Account Projection Ledger**. Compare at displayed precision. For checks 1–6 use the Results export action with **View PDF** and **Save PDF**. Reopen the saved file. Confirm the plan, years, applicable NIIT disclosure and amounts agree across both outputs and Results. Use the ledger for account details that are absent from PDF summaries.

| Check | File relative to target/b2e/windows/ | Settings | Pass criteria |
|---|---|---|---|
| 1 | L03-FL-all18Owner.json | Advanced, FL, OFF | Mixed V9. 2040 minimum and AGI $72,000, federal $4,280, $475,000 designated transfers, ending $2,338,685.20. 2041 minimum $92,035.59. Bounded disclosure. |
| 2 | L01-MI-couplePrimaryDiesFullSchedOwner.json | Basic, MI, OFF | Primary dies 2035. Survivor income $78,360 including $6,000 conditional. RMD $20,325.20, spouse converts $25,000, AGI $120,931.20, tax $10,151.74. 2036 RMD $40,281.64. 2037 end $1,439,634.14. |
| 3 | L01-MI-coupleSpouseDiesFullSchedBen.json | Basic, MI, OFF | Spouse dies 2035. Same 2035 amounts as check 2, primary converts own IRA. Beneficiary assets excluded from conversion. 2036 RMD $54,645.58. 2037 end $1,432,823.20. |
| 4 | L03-MI-couplePrimaryDiesCondLife.json | Advanced, MI, OFF | 2027 $10,000 qualified principal once, AGI $22,434.80, federal and modeled NIIT zero. 2028 no repeat, federal $1,945.65. |
| 5 | L01-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY.json | Basic, MI, OFF | 2026–29 annual $30,000 from joint Checking. Primary dies 2027, restricted then spouse owns Roth January 2028. 2029 Roth $500,000, Checking $80,000, total $580,000. Run history below. |
| 6 | L03-MI-successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE.json | Advanced, MI, OFF | Spouse dies 2036. In 2037 primary owns original spouse Roth despite Traditional Beneficiary election. No Roth RMD, tax or conversion. Checking $65,391.20, total $565,391.20. |
| 7 | L03-MI-successPrimaryDiesRmdOwner-ROTH_IRA-PRIMARY.json | Advanced, MI, OFF | Expected 2035 spending shortage $30,000 with zero accessible. No early Roth use or newly accepted partial result. |
| 8 | L04-AZ-arizona.json | Advanced, AZ, ON | 2026 $60,000 conversion, federal $5,020, detailed AZ $1,097.50. Checking funds $6,117.50 and ends at $93,882.50. |

**History for check 5.** File > Save As a working copy. File > Save Current as Baseline. In View > Accounts change only joint A1 Checking from $200,000 to $200,100, apply and recalculate. File > Save and then Save As a second copy. Close, restart and reopen that copy before recalculation. Verify 2029 Current $580,100 and Baseline $580,000 with $500,000 Roth in both. Use Results > Swap Current and Baseline, save, check reversed roles and ledger, swap back, save and reopen. Check 2027 restriction and 2028 survivor ownership in both. Record pass/fail for each numbered check and any discrepancy. Fail unexpected admission, refusal, stale result, ownership, amount, history or report mismatch. Restore initial preferences. Independent B03 initiation was automated through the controlled entry. Normal desktop initiation awaits B3.

## Next decision

Subject to separate B2-E2 authorization, resolve access evidence and independent bounded preservation as described in the readiness assessment. Prefer focused approved bridge work before consolidated certification. B2-F should consolidate B1 policy, B2-A shared capability, B2-B dispatch, B2-C run pricing, B2-D routing and 46 admissions, B2-E admissions, both reconstructed baselines and any separately approved bridge. Require both household shapes, mortality directions, all product families, V9, historical and publication proof, mode inventory disposition, reviewed test gaps and appropriate consolidated regression. Never certify a missing independent family as equivalent.

Retain the proposed sequence B2-E, B2-E2, B2-F, B3, FED-COMPAT, NIIT-RESTORE, EST-RESTORE, STATE-RESTORE for existing calculators, ANALYZER-CORE, SS-RESTORE, MC-RESTORE, PRE-BASIS, BASIS, INVEST-INCOME, NIIT-COMPLETE, then additional state expansion. Aggregate Brokerage basis waits for approved financial and analyzer coverage. New state implementations are not prerequisites.

## Exact change set and manifests

Four production and ten test sources, including new FederalSuccessionCapabilityTest and FederalAdmissionTest. The three new root deliverables follow. target/b2e contains local evidence only, including the tested file hashes, owner entry.csv and resources.csv. Recheck hashes before reusing these results for publication.

```text
src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyDesktopHistoryTest.java
src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalSuccessionCapabilityTest.java
src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/FederalAdmissionTest.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/StateAdmissionTest.java
src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java
src/test/java/com/daviddunn/retirementplanner/ui/views/CompatibilityLedger.java
TAX-CONFIG-B2-E-FEDERAL-CAPABILITY-RESTORATION-AND-MODE-DECOUPLING.md
TAX-CONFIG-B2-E-APPROVED-ADMISSION-TRANSITIONS.csv
TAX-CONFIG-B2-E-INDEPENDENT-V9-INTEGRATION-AND-B3-READINESS.md
```

### Owner files at entry, SHA-256

```text
CDFA8A6C56A24995EB8B83C858DAC1F6FA4B9E86DE44AA95177710780B6C328E AGENTS.md
B4889E9D5BA79A38A66D3DEFA92E342DAA4F140EDE785E017876B4D9B3335A90 PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md
FD328BE6DA131758EB7E9484B0EE7CC3A39DBBD53DAC5B4B974AD319CBE9FFAC PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md
C2B18203A59F7CEF14B620E235311B0F31F7CC5A4E9EB03D62530263D9408F2E PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md
48A33BF2306EC523C8ACC97C2700F4B123AC4A1E959A44A03344E23AD84BE1AF PHASE-ALEDRIX-RESTORE-R4A-ADVANCED-IRA-SPOUSAL-SUCCESSION.md
BED685179CE2B5ED5430FF0950FB466FB4A883A5416126558FC4198A98551F15 PHASE-ALEDRIX-RESTORE-R4A-R1-ADVANCED-IRA-ZERO-NIIT.md
FED063F400D0F663FF4D2DBE93224D9CE6648D752A964736A39BD9B4B4092C14 PHASE-ALEDRIX-RESTORE-R4A-R2-FROZEN-RULE-ADVANCED-SUCCESSION.md
3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63 PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73 PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54 PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
1B610EC62BD28C9C6A8E736E008212B642D64669EB71D024611C933DB2BB5CD0 PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
31BE55396EC615524F5DA5D70D1ABCD531CA26DD80296D17A560820A1B0DA754 PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
E725A36575C781849A9CFB08F9532CA41FD5DD78152965E683DB3D2B98E59A24 PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
FB75512DC1A38D42812776A3712E0CDED32851BBA0281169E000E6CF7741886B PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
D04F8BA4F7ACCBE316B526B078F78F2E61A111827BBD7D6E86746950D7CB4B58 PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
15782E3DCB407EC205CCACBE89F3D5F83BAC5EE75248B4F3E30193E904DFEF94 PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
3A5D8CB0BB78C30FD4FE790879E0B07AC015023629464851E20BC9BF0502C0E7 PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
B26CFA87BEBC659889D3D7FE0F24CEF435D888DC55C4A5CB0F878348B2B11873 PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md
4055222142C02B7847BA08E9DC05B0D46D66FD72451F47FCE2E9029C7F3FA051 PHASE-STATE-EST-B5C4D-B1-LEGACY-ADVANCED-CAPABILITY-AND-ROUTING-AUDIT.md
F95AFEEEDC9698DA0B48FDC43680B80EA697BA874DD83678D3161B3876F84A6F docs\b5b2e-staged-controller-tests.patch
554655C3B643AB38E7130F2DCC8B0097442B67CB9F58A76D81E7F4321BBF54CE docs\b5b2f-async-candidate.patch
2AB3C6B67301CBA1EC1AC7A1852CAA7E4AF17EEA5979C936D5F6DEF872BA2105 docs\b5b2g-publication-candidate.patch
```

### Synthetic native fixtures, SHA-256

```text
411BE719CDD569B4C9D2A189E4EF2A53D684AFAF84C91FF36CAA1B026F8EF38B L01-MI-couplePrimaryDiesFullSchedOwner.json
133FE7E561A3F0EAFD4C134166C026EC87A6877BE3EC029E68F4D665DFE5E7D9 L01-MI-coupleSpouseDiesFullSchedBen.json
51F4A5FBF8563C01582C09E150C208F2E81C2BDBFF02A89D660369554910E5E2 L01-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY.json
C1D3B3EED82AA21159DBE646AFA2EA47C86AC04053DFADAF03493C222AE4406E L03-FL-all18Owner.json
9F5D0AEA9EA8B46BD92C2E2F46C3FB8A8D31D4F720F852B341A5417A8F9BAC56 L03-MI-couplePrimaryDiesCondLife.json
4812337D1A449A192B8C258C774FA4D05D050782C63F44D81BD13F3640C3C4B3 L03-MI-successPrimaryDiesRmdOwner-ROTH_IRA-PRIMARY.json
CEBB43123D196B8B786D084BB4F06B350144B7F6697427B6A4A2A392C0646763 L03-MI-successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE.json
9A9DF29013B8387C550E5952B7C8431DC7D358DEEAE24A736E5775F90C52CBC5 L04-AZ-arizona.json
```

## Certification closure

The owner accepted the verified scope and reported 8/8 native passes. The three SHA-256 columns in Exact differential proof match the archived B2-C and B2-D streams and the certified B2-E outputs byte for byte. Rechecking all ordered records preserved every prior success, including the 46 B2-D restorations. The 40 approved admissions bring the baseline to 1,581 successes, including 142 V9. The eight newly exposed 2035 funding failures remain protected refusals alongside the 32 earlier shortages. No unauthorized admission, lost success or unexplained difference occurred.

The register matches the original inventory and all 40 schema 16 captures, including canonical identity, provenance, annual evidence, ledger and replay. Reused lifecycle evidence covers 162 annual rows, both saved roles and both Swap directions, with both Results PDF actions on six examples. Normal desktop execution covers 21 additions. The other 19 used controlled independent execution, and 17 earlier controlled B2-D cases also await desktop activation. The owner's eight checks apply only to available workflows. The seven V4 Beneficiary replays still require the installed digest-verified Single Life table. Older readers may refuse new records.

**Verification reused.** The two obsolete dispatch overrides reproduced on B2-D and the locked-settings fixture was corrected as described above. The corrected 112 and overlapping final 126 leave 664 distinct focused passes with zero outstanding failures, errors or skips. The permanent harness passed, including both protected reconstructions. This checkpoint ran zero Maven tests and repeated no native checks. Only this report changed after verification. Unchanged code, expectations, dependency declarations, configuration and resources support reuse. B2-F remains the consolidated bounded regression milestone and must review remaining obsolete overrides. Existing skips and both documented unfiltered benchmark failures stand.

**Open boundaries.** Of 113 original experimental completions, 46 plus 40 are certified. The 27 remaining are I02-MI-couplePrimaryDiesYoung (still refused without affirmative access evidence), 25 married estimator cases and one retained-only growth case. The six independent all18 refusals in the readiness assessment are additional controls outside the 113. Only future approval and verification of all seven proposed B2-E2 cases could raise the baseline to 1,588. Independent comprehensive V9 remains design-only. B3 stays blocked until equivalent execution is established and certified. Its UI and persistence work must preserve financial behavior and select by actual financial facts, state method and NIIT policy independently of commercial edition. B2-E2, B2-F and B3 remain unstarted. PRE-BASIS requires financially valid coverage within the approved geography and certification of both analyzers before aggregate Brokerage basis.

The eight inherited IRMAA execution errors remain open alongside the separate D01 investigation described above.

- L01-MI-couplefileMARRIED_FILING_SEPARATELY
- L03-MI-couplefileMARRIED_FILING_SEPARATELY
- L01-MI-fileHEAD_OF_HOUSEHOLD
- L02-MI-fileHEAD_OF_HOUSEHOLD
- L03-MI-fileHEAD_OF_HOUSEHOLD
- L01-MI-fileQUALIFYING_SURVIVING_SPOUSE
- L02-MI-fileQUALIFYING_SURVIVING_SPOUSE
- L03-MI-fileQUALIFYING_SURVIVING_SPOUSE

### Verified file identities

Each value below is both the expected and observed SHA-256 of the working file, checked against tested.csv and resources.csv. The implementation report entry describes its exact pre-closure bytes. Git stores text using its existing line-ending rules. With core.autocrlf true, the government JSON has CRLF locally and the state JSON has mixed endings. The index stores LF for both. No resource or configuration was rewritten. The 22 owner entries above also matched entry.csv and disk.

| Tested file | Expected = observed SHA-256 |
|---|---|
| src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java | 907BAE67CE37E2E5D0F44DA4C24EA305827CC0BB2B0DB68D7E19EAD68467268E |
| src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java | 92EF279EDDABEC2953DFE4743E7E58242192C4901A0AE4D77B8260DF0E56B03D |
| src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java | 8D61B2BCBB18E64BD1981DBB8152A51568264B5F2DC7FD32092EFCFC432F654E |
| src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java | 94D547C2700C68F320FB3E1B5140C577B748B605BC992460BB6E91F56CA7DE85 |
| src/test/java/com/daviddunn/retirementplanner/domain/projection/CombinedSpousalExecutionTest.java | 6F9890AD4B3C709B35EB6DF6D08B6ECAF71982EE2010DC764C721E76BF00F65F |
| src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyDesktopHistoryTest.java | 68B9074507414126A97268D3123D0D0264705A7CD837141F4304C337D4CFB288 |
| src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java | 3E039486B1E6FE7961B1275CF1123F48028210A01DD90652A9D6759F9616EF9E |
| src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java | 5F1FAE7B00F8363E0C39783CDC7F5F37CB8B35BE4146665C103E863803B24929 |
| src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java | 6402F37BFA2F5E1A2C8FDE8EA304098EE1A94CD9962D5C1F63EF96FFBB4243B6 |
| src/test/java/com/daviddunn/retirementplanner/ui/controller/StateAdmissionTest.java | 70542BFA7EA4973D01268A2E2DF75E00CEB094E5BF115CEE8271ECE0600B07C6 |
| src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java | 06F439EABE124671BDD3D960E3FDA0183CEB68B1B75086C6633C5E5B2694D97F |
| src/test/java/com/daviddunn/retirementplanner/ui/views/CompatibilityLedger.java | B54750786FC78A5067FC0755C413A2499F30495255730C47585CEE6EA4149C2F |
| src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalSuccessionCapabilityTest.java | 484AC5FD4120C4B486E0FF440080BE0F4E4F10F27BFD7E815460A425367A71B0 |
| src/test/java/com/daviddunn/retirementplanner/ui/controller/FederalAdmissionTest.java | B1415319B8997E9BAE67C844493DCD4CC2A472A0DC628D9E4FDB2473A191E955 |
| TAX-CONFIG-B2-E-APPROVED-ADMISSION-TRANSITIONS.csv | 7C75634200357351D8D9E44A1ABC5A8F25CA39ED3D78760BED4B6A7BBD06EE68 |
| TAX-CONFIG-B2-E-FEDERAL-CAPABILITY-RESTORATION-AND-MODE-DECOUPLING.md | A1F6D9450376974CF6F2C7CE62F8E8976F8FA43AC86ADBFA7113F4E98A166499 |
| TAX-CONFIG-B2-E-INDEPENDENT-V9-INTEGRATION-AND-B3-READINESS.md | EEFDF48A921EBB8F00F9D692DE32AF54C33646A86C7F39ACDC6923A2E1B4AD6E |
| pom.xml | D16BD1B7D3E5E436F0D2A303D5C30CE197DE39200EE82C51A50954C99FF1889A |
| TAX-CONFIG-B2-D-APPROVED-ADMISSION-TRANSITIONS.csv | 99C3F87F32EFF20C1D17FEBF036394CF79598D5A6507D5BF109883F0AE8BF0A0 |
| TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv | 17F439B857C37C959A0F228F4C17A02F9E9990DA93796E2D34561B2B01516895 |

<details>
<summary>All 26 resource identities</summary>

| Resource | Expected = observed SHA-256 |
|---|---|
| src/main/resources/application-branding.properties | 37945A2CEBD628AB73EA4DBF322F14976064F8EACCC83D38EFB5FB06CFC15586 |
| src/main/resources/css/application-about.css | EAD248647564276C86F05E8D6BDB69E5D3C215CC9E612BD1EB72E125120A152F |
| src/main/resources/css/application.css | 967AAA969B2C8AC238083C4DD2F41F6372252D97D5002B9603C22AE99475F50A |
| src/main/resources/css/assumptions.css | 678080AAE9D786616FDBE0A7C5B9AFF05E196F59AD1C1D7030D161766787147D |
| src/main/resources/css/baseline-details.css | F795617A084978CA1A12C5F600E2F9EB074EC2651DB03D6D416E9D1786520747 |
| src/main/resources/css/break-even.css | 4C99D5FAA37EF6A3AC356B6D9D3BC313550F8D0061D7302666CB8E300F33BA8F |
| src/main/resources/css/chart-timeline.css | A1BA5FE0235FF330EDCE9F6CC32DC90E60D82B37D21BAE7B9F974F852C9981C1 |
| src/main/resources/css/claiming-strategy-heat-map.css | DAB6D29E17D31DA81A0B2DD13F1BDE97DD0589F089A013FD5C58C802BD14FAB1 |
| src/main/resources/css/monte-carlo.css | 23B276644236E3104BD5581ACE3B8129F5AC6B7844408551A2BE9D03FDDC5FA2 |
| src/main/resources/css/new-plan-wizard.css | 33FCE4D9E016B573B73CF116F53EBD4F01472B0A48AAE21DAAB08125B5081824 |
| src/main/resources/css/projection-chart.css | 2DC5E4820BE81758F57C80DBC84DCECCD663C3DE102375AC2CD3D51A375EEC50 |
| src/main/resources/css/results-summary.css | 5F0A823ED770DBBF52686BF9A1E487E5F26031D845812A7EA7470D313A2E4D29 |
| src/main/resources/css/startup-splash.css | 019EDF013BB684EC4BEFB8145CB42590EC2DDCE02DF271C0FB0E747C3B44F290 |
| src/main/resources/css/theme-dark.css | E81E9DE83DABAEFC12C8F21018D70174A9390529BC7B6F29B3CFCED7119661C3 |
| src/main/resources/css/theme-light.css | 9898F8B41E2C06430E660A20009647C556A46284959BA8D5B824FF4CD498DB2F |
| src/main/resources/images/branding/aledrix-icon.png | 394CC7F9D611F93E9E0BEAF8314ED55BCD60E576A021B885A1ADC19D3BFB5E98 |
| src/main/resources/images/branding/aledrix-logo-reference.png | 805458B37F394CDB0C2343E53C8ECECE6CECD2857A9906F1060256E1B1E8306F |
| src/main/resources/images/branding/aledrix-logo.png | 5F94B4338D3B809987ED8254FA8247C4FF98D7BB02A261DF244D2DCBD1983C7C |
| src/main/resources/mortality/README.md | 966CE55966D0EBBFF81EA706C59342F03C4D04495B3C7AEB59A84623A8602DF6 |
| src/main/resources/mortality/ssa-period-life-table-2022.csv | AAEAA7F95A781AA1CB5690055641C3E5BE21F5C82782451CC507EF412E0ACFD0 |
| src/main/resources/rules/government-rules-2026.json | CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2 |
| src/main/resources/rules/niit-2013-v1.json | 3FAB782A08921243FEA5A55E1DA94F8AB94CB666E26F24EB5DEC405DCDB6956C |
| src/main/resources/rules/rmd-single-life-v1.txt | 292E292BEA25888CBD887679AF27E92E7626E1903158A3B76F18AB84ECED8C94 |
| src/main/resources/tax/basic-state-estimator-defaults.json | BF4A7FA87150F894B1BB15B706EBF1FD22CFD2DD01A514F6EC84DE0FCF4225CB |
| src/main/resources/tax/state/iowa-tax-2026.json | 3812F72B50EB098E2AE2DABBDF99D97C2692D0232D81720CD29B7F377295218A |
| src/main/resources/tax/state/state-tax-2026.json | BFFE4FA6337B85582670057616B591C5D0638889DB7D1A9ABEFBFDE16503A233 |

</details>
