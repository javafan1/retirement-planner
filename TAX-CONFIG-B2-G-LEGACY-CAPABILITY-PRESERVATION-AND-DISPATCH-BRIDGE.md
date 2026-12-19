# TAX-CONFIG-B2-G | Legacy capability preservation and dispatch bridge

18 December 2026 · **B. PARTIALLY COMPLETE — OWNER AUTHORIZATION REQUIRED**

**Keep the existing selector.** Of 1,340 working legacy inputs, 435 failed the standard explicit counterpart, 608 more depended on a particular raw mode and four changed NIIT coverage. The remaining 293 passed the annual, ledger and NIIT comparisons in all three raw forms. This last count proves neither full workflow recovery nor analyzer availability.

G0 characterization is complete. The first live change in G1 would require a historical decision. V4 re-executes the current admission check. Widening that check in place would also change what old history can validate. The SEP control additionally needs a permanent transition. No production or test code changed. G1–G4 implementation, native acceptance and B3 remain pending. See the [authority and analyzer proposal](TAX-CONFIG-B2-G-HISTORICAL-AUTHORITY-AND-ANALYZER-READINESS.md), [crosswalk](TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) and [51 proposed transitions](TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv). None is approved.

## Checkpoint and evidence custody

On main, HEAD, local main, origin/main, live refs/heads/main and peeled `aledrix-tax-config-b2-f-audit-complete` all matched `5981702a932806136b63c0702d5ce1bd295cefc7`. The annotated object is `1504e07226b7507fce56aebe1bb55f37ba027a5b`. The sole parent and peeled `aledrix-tax-config-b2-e2-certified` match `7a54e37491963143cf2233624dad35f03fb0c762`, annotated object `b09518b362be6826d91fe8a87edcb909daf28083`. HTTPS ls-remote succeeded for main and both annotations and targets. B2-F added its four documents and edited only the roadmap. No fetch or publication.

Read the working 808-line AGENTS.md. No nested instructions found. Index empty. Recorded the owner's modified AGENTS.md and 21 untracked files (18 PHASE reports and three docs/b5b2 patches) by SHA-256. Verified all 1,680 entries of target/b2e2/final.sha256 against working bytes, including sources, tests, both resource sets, POM and registers. Git src tree `e620527ff3c7100a836cb6c6e42b339690e1db9e`, main resources `0fa85c324ccbeeed26d373f8b2a77dfd2333c048`, POM `7d461b7c98d95ea6349a7b922332eeeed0273981`.

### Unchanged reference

Rehashed the three ordered JSONL streams in each directory. The hashes below are financial, policy and capability in order. Each matches the corresponding assertion in TaxCompatibilityTest lines 118–146.

```text
B2-C   target/b2c
12214408e0f7d9f0381ecd4be0a3f16c2f52d06271f4a14131509c22c182b30c
8c173c467367b64f76e8f991bb986abf087e890294702bae8b9a6f440f6d5f8c
b0499c5f60e025716d84bda3ea00fee47dd9e9827bd90e30b0e8b01584584d26
B2-D   target/b2e
679d7dd17717641e6f970caf4e9689a647ddffbfbcd604bd43a7f6a8482d2d12
72ef24f38a79bc1be7c20b9e79d97b68056b20027247d109e01ad854d5cbb89e
598900b69301a1ae8372595ea8560975b2274eb5aa2c0b2b989f8e50b080ef25
B2-E   target/b2e2
340fef688aed1222b2e937b6b23d5cb131297af684e138b856b8e3f9aea66b33
6d3b72fdc6d78f46a4a07d5b7bc82590ae18b6296fcac60136bedc6e0b50608b
2a8729aedac1dd66a5c514c8776d463c1c5c6263818190f3d97fd49801ea97a4
B2-E2  target
62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA
70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8
3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB
```

The [permanent matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) has 3,051 originals. Twelve supplements and 32 alias attempts give 3,063 distinct fingerprints and 3,095 attempts. Verified register and alias hashes against the streams. The later results include D +46, E +40 and E2 +7. ApprovedAdmissions still reverses the exact deltas including the eight E shortage diagnostics. No expected value regenerated. The [64 earlier restrictions](TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) describe earlier boundaries, not current counts.

| Accepted authority | V2 | V3 | V4 | V5 | V6 | V7 | V8 | V9 | V10 | Total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Distinct successes | 1,028 | 103 | 241 | 20 | 22 | 17 | 8 | 142 | 7 | 1,588 |

V1 remains a reader. The streams retain 1,467 expected refusals including 40 shortages. Eight additional attempts ended in IRMAA execution errors. NIIT outcomes comprise 851 without a receipt, 571 strict zero, 18 strict positive, 147 bounded zero and one bounded positive.

## What was exercised

All probes used synthetic CompatibilityFixtures and ordinary TaxCompatibilityTest.Session controllers with isolated settings and history under target/b2g. Temurin 25.0.4.1+1, javac -proc:none, java -Xmx1200m and the retained TaxCompatibilityTest Surefire classpath. No installed preference changes, routing override, alternative pricing after refusal or permanent harness edits.

1. Follow the [B2-F directional join](TAX-CONFIG-B2-F-CONSOLIDATED-CERTIFICATION-AND-B3-READINESS.md#exact-route-crosswalk). Select distinct successful L/U attempts and substitute the I01–I06 prefix from tax-policy.prospective. All 219 registered matches agree on capability facts apart from documentDigest. Compared the frozen documents too. Only independentTaxPolicy is added for 208, with a raw field also present on the independent side for 11 U cases. Estimator assumptions agree. Captured legacy preference remains part of each fingerprint even though explicit requests ignore it.
2. Probe.java generated 1,340 groups of four observations via Session.observe. For each standard independent ID run the null suffix and opposite bas or adv suffix as separate synthetic inputs. In 151 cases a preconfigured fixture retained Advanced despite the null suffix. Absent.java repeated only those positions using copyFinancialCalculationModeFrom on a fresh synthetic fixture with the absent field of U01-MI-single. Verified actual absence, independent policy, unchanged economic fields and estimator. No registered null attempt was replaced. The corrected comparison uses three raw forms per legacy input.
3. Inverse.java checked 194 other refused standard I01/I02/I05/I06 IDs against L01/L03/U02/L04 with the same suffix, ensuring U02 had genuine absence. Of 194 reverse controls, 129 had registered legacy refusals and 65 lacked that legacy ID. Only 19 calculated, all U02 without NIIT. These controls extend the proposal only. Annuitized U02 can imply ON and cannot prove T05.
4. Desktop.java saved and loaded **input-only** files through JsonRetirementPlanRepository for all 1,340 and the 19 additional successes. Applied the federal destination preflight on loaded copies. No change was needed. Ran the normal fresh controller entry and checked scheduling eligibility, analysis block, acceptance and restored evidence. All 1,359 reproduced fingerprint, stamp, authority, schema, input digest, evidence, ledger and replay. Analyzer.java checked eight input identities separately. Details are in the proposal.
5. Compare.cjs checked original stream fields including exact numeric tokens, frozen inputs, receipts, account ledger, policy and evidence. Recomputed SHA-256 of the ordered-map Jackson serialization of [annual, nonInvestable, summary, people] for each accepted observation. Validated the specific source differences below against the original bytes. Local scratch logs are run.log, absent.log, inverse.log, desktop.log and analyzer.log alongside cases.jsonl, absent.jsonl, inverse.jsonl and desktop.jsonl. These disposable files and repeated observations are outside the permanent population.

### Reading the crosswalk

Every row represents one original success. Register describes the original independent counterpart. MISSING means absent in B2-E2. StandardProbe, Absent, Basic and Advanced are new observations. The raw columns concern the explicit request. OppositeSHA256 is the opposite of IndependentRaw. SHA256 input columns use the harness fingerprint including estimator and preference. InputDigest identifies the accepted envelope. AccessStamp and TaxableSurvivorshipFlag show legacy / explicit. A blank independent result means no acceptance.

LegacyAnnual uses one group per year in this order — year / statutory RMD / conversion / AGI / federal tax / state tax / tax funding / ending investable / NIIT MAGI / NIIT / exclusion flags. The three flags are Brokerage, cash growth and retained growth. A dash means absent. OriginalAccounts preserves occurrence order, owner, zero balances and opening RMD years. Cohorts gives birth year and applicable starting age. Consult actual opening and death-year evidence before inferring a minimum. Class groups shared decisions by pair, worker, observed route and blocker. The other columns retain household, income, product, ownership, jurisdiction, coverage, authority and desktop distinctions within each group. NONE means no detected dispatch or coverage difference in this probe.

## Preservation population

| Legacy worker | All | Existing success | Existing refusal | Missing | Missing success | Missing success in all raw forms |
|---|---:|---:|---:|---:|---:|---:|
| T01 V2 ordinary federal |468|93|0|375|368|49|
| T02 V2 ordinary federal |157|27|0|130|130|49|
| T02 V5 IRA |20|10|0|10|5|5|
| T02 V6 SEP/SIMPLE |22|0|1|21|0|0|
| T02 V7 pretax employer |17|0|0|17|0|0|
| T02 V8 designated Roth |8|0|0|8|0|0|
| T02 V9 bounded |142|10|12|120|48|48|
| T03 V3 reviewed estimate |103|16|0|87|87|87|
| T05 V2 individual |58|7|0|51|0|0|
| T05 V2 shared zero |48|0|0|48|0|0|
| T05 V2 controlled AR |3|0|0|3|0|0|
| T06 V2 individual |210|24|11|175|80|1|
| T06 V2 shared zero |82|0|8|74|0|0|
| T06 V2 controlled AR |2|0|0|2|0|0|
| Total |1340|187|32|1121|718|239|

The crosswalk groups the full population into 30 dispatch classes. All 27 classes represented among the 1,121 missing pairs were exercised. The 718 successes comprise 669 V4 and 49 V10. Of these, 479 needed a matching raw field. The 403 refusals split into 130 federal and 273 state. Of 718 successes, 49 had identical payloads and 669 differed only in the legacy marker. Missing rows include 741 singles, 107 couples both surviving, 231 primary deaths and 42 spouse deaths, with 239 Owner and 34 Beneficiary elections. Coverage includes 564 omitted NIIT, 421 strict zero, 16 strict positive and 120 bounded zero. L and U can converge on one explicit input. There are 1,119 distinct standard missing fingerprints and 1,334 across all 1,340 comparisons. No new distinct permanent successes follow from these counts.

Across the full set, 297 calculated in all three forms with identical explicit evidence, ledger, stamp, authority and replay. Four still differ from legacy coverage. Of 608 raw-dependent successes, 400 require Basic for T01 and 103 T02, six T05 and 99 T06 require Advanced. The other 435 refused in all forms. In 136 of those a raw prerequisite masked a different refusal. Eliminating raw checks alone cannot establish capability.

## Exact financial and historical differences

All 187 registered successes matched the complete ledger digest and observation. V4 took 180 and V10 took seven. The annual schemas matched in all pairs (31 schema 1, 132 schema 16, eight schema 20 and 16 schema 21). All 187 accepted input digests and provenance identities differ. Those fields sit outside the four-element evidence digest.

| Field comparison | Registered pairs | Supplemental missing pairs that calculated |
|---|---:|---:|
| Byte-identical evidence |17|49|
| Only Basic source marker differs |105|455|
| Only Advanced source marker differs |61|214|
| Only bounded exclusions object differs |4|0|
| Total |187|718|

The 17 equal payloads are 11 absent-mode cases and six V9 to V10 cases. The 166 marker differences comprise 89 V2 Basic, 16 V3 Basic, 51 V2 Advanced and ten V5 Advanced. The legacy annual years[].sources[] include exactly one FINANCIAL_CALCULATION_POLICY receipt per such year (277 Basic and 154 Advanced). It carries purpose INCOME, corresponding description, tax year and calculationMode, gross and taxable zero, and null owner, account, destination and pension. RunPricing.receiptMode suppresses it under explicit pricing. Verified exact marker content, count and year, then verified all remaining bytes in order for each of these pairs. No other source, debit, balance, benefit, person, summary, annual schema or asset field differed. This comparison explains the differing hashes without altering either serialized history or the harness.

The V2 input is the original frozen plan. V3 adds the legacy estimate policy, accepted assumptions and government rules. V5–V9 bind original family policy, government, NIIT and beneficiary rules. V4 uses an independent plan and government with applicable NIIT or estimator. V10 also records scope and beneficiary rules. These are different replay obligations even with identical annual values. Applicable V4 beneficiary replay retains the installed digest-verified dependency. V10 uses its embedded table. State and income provenance, election, financial execution policy and applicable reporting are retained separately. Every jointly successful federal pair carried the same federal execution policy identifier.

**Two reporting differences outside the digest need explicit checks.** CompleteProjectionSnapshot lines 591–620 treats V2 as having taxable survivorship even without a taxable succession receipt. Later versions inspect actual balances. In 138 registered pairs (574 across all successes) that flag changes true to false with no taxable transfer on either side. The label can change. Also L01-MI-couplePrimaryDiesYoung and four supplemental L01 young reserve Owner controls (Traditional IRA, Rollover IRA, Traditional 401k and 403b) have the V2 owner-access suffix and lack it on V4. IndependentTaxProjection.executeFrozen enables access for this OFF/OFF profile. V4 independentProvenance omits the suffix, so inheritancePlanningDisclosure lacks the affirmative statement. The debit sequence and ownership evidence agree. Preserve historical meaning and require affirmative access proof for future bindings. V10 young strict already carries it.

### Four material receipt differences

L03-MI-couple{Primary,Spouse}DiesRmdConvertSched with and without Ben vs I02, 2034–37. Both are OFF/ON. The original deceased Roth IRA with exposure triggers ProjectionEngine.requiresBoundedFederalNiit in the succession branch. This portfolio has two Traditional and two Roth IRAs with no positive Brokerage. IndependentTaxProjection.forwardScope leaves it strict. V9 and V4 both use schema 16 and the survivor-conversion execution policy.

| Death and election | 2034 NIIT MAGI | 2035 | 2036 | 2037 |
|---|---:|---:|---:|---:|
| Primary Owner |35166.22|60312.27|63165.46|62413.63|
| Primary Beneficiary |35166.22|60312.27|76519.15|74769.68|
| Spouse Owner |35166.22|60312.27|63165.46|62413.63|
| Spouse Beneficiary |35166.22|60312.27|77529.41|75755.40|

Display rounded to cents. Compared the exact NIIT receipt MAGI, distinct from the Medicare field. Joint threshold $250,000 through 2035, single $200,000 thereafter, rate 0.038. Retirement distributions and conversions contribute to MAGI. Taxable annuities, taxable interest, deductions, MAGI adjustment, net investment income and tax are all zero. V9 records boundedExclusions with brokerage, cashGrowth and retainedSurplusGrowth all false in all 16 receipts and discloses no activity in those categories. V4 records no exclusions object. Removing only those exact objects in the pairwise diagnostic leaves byte-identical payloads. The annual comparison rows and replay hashes differ on coverage. The other 183 registered pairs and all 718 additional successes matched replay. This is a real source-policy distinction caused by worker selection, with no unsupported source observed in these years. Preserve both contracts.

## Desktop reach and financial scope

ApplicationController.freshProjectionEntry delegates to FinancialCapabilityResolution. MainWindow runs the normal Results path, including destination setup and the controlled estimator and Arkansas starts. Session.observe exercises these production branches, with fresh newPlan inputs, no cached accepted role and no DetailedProjectionTestFixture. This is automated evidence of live controller reach. It cannot certify every keystroke, dialog or saved analysis. The test fixture overrides explicit Basic estimator entry to detailed. It supplies no evidence for that route in the normal application.

* PlanningModeView and AssumptionsView expose L01 Basic OFF (464), L02 reviewed Basic ON (103), L03 Advanced OFF (365) and L04 Advanced ON (293). These include all 32 original refusal controls on selectable Advanced paths. AccountDialog uses AccountFactory.getSupportedTypes, including SEP and Brokerage. The two scheduled refusal controls pass the scheduling predicate. The positive annuity cases need the original verified qualification, opening basis and recipient, even where the dialog warns about strict Brokerage limits.
* On 24 legacy federal schedules, supportsFederalOnlySurvivorScheduling allowed 22. L01-MI-couplePrimaryDiesFullSchedOwner and L01-MI-coupleSpouseDiesFullSchedBen recalculate but conditional income disables direct scheduling on those populated plans. Creation order needs native proof. AssumptionsView lines 1527–1541 offers 21 jurisdictions while taxes are enabled, all 50 while disabled and retains the selection. Thirty estimator controls outside those 21 exercise saved residence and review, not direct selection from the enabled list.
* U01 (five) and U02 (110) are older files with no raw field. Users can recalculate and edit under retained absence. The wizard and newUserPlan set a default mode. A user cannot select absence as a new mode. The Florida annuity U controls imply ON. Controlled independent starts use beginIndependentTaxProjection. Normal getCurrentProjection only returns the existing explicit cache. Historical Current/Baseline display, prior E2 Swap and PDF acceptance do not establish a fresh independent launch.
* Full population includes 866 singles, 129 married both surviving, 276 primary deaths and 69 spouse deaths, 291 Owner and 54 Beneficiary elections. Account order and exposure, primary, spouse and permitted joint ownership, pre-commencement, first distribution year, post-commencement, opening and survivor obligations, Roth succession, 131 enabled conversion inputs, spending and tax funding are kept per row. Presence does not imply a positive event. There are 230 inputs with Social Security and 123 with pensions including 24 with survivor terms. Conditional sources include age, fixed date, recurring, lump sum, death-triggered, qualified life principal and nonqualified annuities.
* Products observed include TRADITIONAL_IRA, ROLLOVER_IRA, SEP_IRA, SIMPLE_IRA, TRADITIONAL_401K, TRADITIONAL_403B, TRADITIONAL_GOVERNMENTAL_457B, ROTH_IRA, ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B, BROKERAGE, CHECKING, SAVINGS, CERTIFICATE_OF_DEPOSIT, MONEY_MARKET, TREASURY_BILLS and TAXABLE_OTHER. Six inert inherited controls grant no opening-obligation eligibility. Retain fully pretax Traditional treatment, assumed qualified Roth, cash principal including Taxable Other, unknown Brokerage gains, ordinary owner access and distinct conversion and rollover rules. Actual restrictions, penalties and five-year clocks remain outside the model.

## Verification boundary

Reused [B2-E2 certification](TAX-CONFIG-B2-E2-INDEPENDENT-FEDERAL-RESTORATION.md), [seven exact admissions](TAX-CONFIG-B2-E2-APPROVED-ADMISSION-TRANSITIONS.csv), [Windows acceptance](TAX-CONFIG-B2-E2-NATIVE-WINDOWS-ACCEPTANCE.md) and the [B2-F selector and hashes](TAX-CONFIG-B2-F-CONSOLIDATED-CERTIFICATION-AND-B3-READINESS.md#checkpoint-and-evidence-custody). Rechecked bounded.log, desktop.log and final.sha256 hashes and 706 class totals. Original 7,046 with one JavaFX error, then corrected SpousalProjectionDesktopProvenanceTest 33/33 replacing that class once. Combined 7,011 passes, 35 approved skips, zero outstanding failures/errors. Earlier C/D/E, E2 focused and harness results overlap. No new JUnit, Maven, permanent baseline, bounded run or native acceptance. The probes used the existing test classes. There is no dispatch change to certify.

The E2 young I02-MI-couplePrimaryDiesYoung control retains 2028 A0 $470,000 less $30,000 spending and approximately $1,613.64 tax, ending $438,386.36 with A1 $470,000. Six all18 controls retain 2040 RMD and AGI $72,000, federal $4,280, assets $2,338,685.20 and following January transfers $475,000. In 2041 Owner RMD/tax/assets are $92,035.59 / $11,417.83 / $2,324,832.57 and Beneficiary $103,405.39 / $13,919.19 / $2,322,331.21. Exact harness fields compared. Reuse IndependentFederalRestorationTest tolerances and original supplemental I02-FL-positive-with401k proof for $294,240 conversion, $5,760 recognized annuity, $300,000 MAGI, $218.88 NIIT, $49,686.88 inclusive federal and $39,073.92 closing Brokerage. The permanent I02-FL-positive lacks the extra employer account and remains refused.

No change to death-year, beneficiary conversion, rollover confirmation or recipient, chronology, funding, source, corruption or publication safeguards. FED-COMPAT retains eight IRMAA errors, D01 Medicare MAGI $33,217.91 vs final AGI $36,125.14 and both inherited unfiltered StateTaxPerformanceAuditTest failures. Keep approved exclusions. No support inferred for untested combinations or earlier undocumented releases. The next execution milestone is focused proof and the permanent harness on authorized dispatch integration, then one bounded execution and native acceptance at actual closure. B3 remains blocked.
