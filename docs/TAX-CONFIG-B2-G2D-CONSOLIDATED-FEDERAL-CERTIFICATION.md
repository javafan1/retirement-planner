# TAX-CONFIG-B2-G2D · Consolidated federal certification

## Final decision · 26 December 2026

**G2D, including R1, R2 and R3, is certified. The Federal Foundation Completion Gate is CLOSED** for the documented deterministic state/local OFF workflows under T01 (NIIT OFF) and T02 (recognized-source NIIT ON). The owner confirmed that all [native Windows checks](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md) passed on the corrected R3 build and accepted the bounded regression evidence below. This decision supersedes earlier open-gate recommendations. Checkpoint `aledrix-tax-config-b2-g2d-certified`.

| Gate evidence | Accepted result |
|---|---|
| [R1 admission](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md) | 903 groups preserved across absent, Basic and Advanced fields. The 468 T01 and 366 T02 historical groups include four reconciled authority differences. Another 21 controls matched and all 48 gaps (20 strict cash, 28 mixed) were restored across 144 requests. All 44 permanent T02 refusals remain separate and unchanged. |
| [R2 editing](TAX-CONFIG-B2-G2D-R2-PROJECTION-EDITING-AND-FEDERAL-SCHEDULING.md) | Date edits require review of stale opening RMD evidence. Refused date and mortality edits preserve the prior result under its original inputs. |
| [R3 scheduling](TAX-CONFIG-B2-G2D-R3-ORDINARY-FEDERAL-ROTH-SCHEDULING.md) | Both approved C07 routes support ordinary original sources under independent OFF/ON and legacy state OFF. Both Survive recalculates with the household cutoff. Survivor IRA requests still require eligible Owner succession. |
| Desktop and history | Both native scenarios passed, including Savings edits, two-way Swap, six-family succession, payer and transfer evidence, reopening and both Results PDF actions. The 12 earlier confirmations stand. |

### Accepted bounded regression

The [original R3 run and overlapping recheck](TAX-CONFIG-B2-G2D-R3-ORDINARY-FEDERAL-ROTH-SCHEDULING.md#bounded-regression-and-desktop-corrections) retain their separate outcomes.

| Invocation | Tests | Passed | Inherited skips | Failures | Errors | Exit |
|---|---:|---:|---:|---:|---:|---:|
| Bounded regression | 7,576 | 7,539 | 35 | 0 | 2 | **1** |
| Seven targeted classes after desktop corrections | 222 | 222 | 0 | 0 | 0 | 0 |

The recheck covered both original errors in legacy Roth refusal cache invalidation and opening RMD validation text. Counting overlapping tests once, 7,541 distinct non-skipped invocations have passing evidence across the two runs. The bounded invocation remains failed. No additional tests were run for certification.

Two inherited `StateTaxPerformanceAuditTest` exceptions remain excluded and unresolved outside the 35 skips — `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`.

### Certification boundary

The [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) retains 104 federal rows with 91 verified for T01 and 79 for T02. The [remaining dispositions](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#restrictions-and-gate) stand, including T02 restrictions I07, F07 and F08. Pension and survivor pension classification, unclassified taxable conditional income, retained growth and broader investment taxation remain subject to the documented limits. State integration, analyzers and B3 remain outside this decision. Estimator T03/T04 requires separate authorization.

## Historical evidence and earlier gate decisions

## R1 verification at the time of handoff

**22 December 2026 · Owner acceptance pending.** The owner authorized both repairs. [G2D-R1 verification](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md) restores 20 strict cash combinations and 28 mixed portfolios across all 144 explicit requests. The 834 historical comparisons, 21 additional successes and 44 permanent T02 refusals remain separate. The [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) now records 78 verified T02 rows and four restricted rows. Source classification remains deferred. Hold estimator integration through [two native checks](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md) and owner approval.

**Gate OPEN for native acceptance.** Automated functional criteria are satisfied with a focused recheck. The [R1 bounded run](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#bounded-regression) exited 1 with 7,483 passes, 35 inherited skips and one JavaFX settings timeout. All ten settings tests passed unchanged in isolation. Both supplemental and all three permanent files match G2C byte for byte.

## Original G2D findings on G2C

The following sections preserve the pre-repair observations, diagnostic hashes, matrix counts and recommendations. The R1 report supersedes the original gate recommendation.

**22 December 2026 · Federal Foundation Completion Gate OPEN. Hold estimator T03/T04.** The certified comparisons still reconcile. Outside those inventories, 48 additional plans calculated and replayed under legacy Advanced with state/local tax OFF, then refused under explicit T02 with the raw field absent, Basic and Advanced. This prevents equivalent editing or recalculation for previously supported households. No scope reduction is proposed. No admission, financial policy, source, test, rule, expectation or build change was made.

| Decision | Evidence |
|---|---|
| Preserve bounded certification | [G1I](TAX-CONFIG-B2-G1I-CONSOLIDATED-T01-CERTIFICATION.md) and [G2A](TAX-CONFIG-B2-G2A-ORDINARY-FEDERAL-NIIT-MODE-INDEPENDENCE.md), [G2B](TAX-CONFIG-B2-G2B-STRICT-SPECIALIST-FEDERAL-NIIT-RESTORATION.md) and [G2C](TAX-CONFIG-B2-G2C-BOUNDED-NIIT-RESTORATION-AND-AUTHORITY-RECONCILIATION.md) cover all 834 historical groups. No unexplained differences remain there. |
| Request a focused federal repair | 20 V5 strict IRA combinations and 28 V9 mixed compositions lost admission in independent execution. All 144 corresponding independent attempts refused. These are **additional** to the 44 permanent T02 refusals. |
| Preserve the financial safeguards | The 44 also refused in corresponding legacy cases. Pension and conditional classification need owner decisions before expansion. A green regression cannot establish reachability beyond its inputs. |
| Reassess after repair | Apply the [approved gate](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md#4-federal-foundation-completion-gate) and [two outstanding native checks](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md). G2D has no owner acceptance or Git checkpoint. |

## Entry and evidence identity

HEAD on main, local main, origin/main, remote main and both peeled `aledrix-tax-config-b2-g2c-certified` tags agreed at `eaeefb19a07ea7db3b938f4f1adc676ba9f9cc23`. Both annotated tag objects were `945d7f64607a2710bfed6cecacb862bb52f6086c`. G2C records owner acceptance. Index and tracked tree were clean. All 22 unrelated untracked files were preserved.

G2C is the tested implementation. No source, dependency or rule changes intervened. The live permanent streams matched before and after Maven. The retained G2C copies and both supplemental observation files matched the published digests. T01 also matched the G1I copy. No supplemental inventory regeneration or rerun was needed. On 22 December the Git references and evidence hashes still matched the 21 December run.

| G2C file under `target/b2g2c` | Verified SHA-256 |
|---|---|
| `tax-compatibility.jsonl` | `95383a7be170b17490d3cd122ab90c931e4cb3364e6ea3fdfe3a2c9d3dfb8e52` |
| `tax-policy.jsonl` | `e21f5b7e750b26bbaa963d200c664b5a8f552ab3ab8ec333bce22a5093ca9f29` |
| `tax-capability.jsonl` | `874f56d82e3c78e1fbdb5357e64bee779573e662c9a8438ec4febc736af03583` |
| `supp/cases.jsonl` | `b3db85b2ef16c4cc2747467c2f143e7d3af9b2927d6463ba2fa6f970ebe078d6` |
| `niit.jsonl` | `bd4753a46cc6b39bee46dfea2b71c5a63b4a4e285113723da90f8917cdd8165d` |

## Consolidated coverage

Each ordered group includes its historical oracle and three explicit variants. Years and balances are per variant. Counts overlap the permanent register. Do not add register, supplemental and focused test counts together.

| State/local OFF | Groups | Observations | Years | Account balances | Single / both alive / primary dies / spouse dies |
|---|---:|---:|---:|---:|---|
| [T01 NIIT OFF](../TAX-CONFIG-B2-G1F-T01-MODE-INDEPENDENCE-CROSSWALK.csv) | 468/468 | 1,872 | 1,133 | 3,857 | 278 / 37 / 120 / 33 |
| [T02 NIIT ON](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) | 366/366 | 1,464 | 898 | 3,512 | 196 / 34 / 108 / 28 |

* T01 retains 464 distinct explicit inputs plus 72 additional G1I profiles. Four legacy graphs matched directly. The other 464 differed by exactly 1,123 checked zero-dollar Basic markers. The 342 taxable-survivorship and five access stamp differences follow event versus legacy reporting. Original payers and recipients, ledger and restored amounts agree. No state settlement or NIIT receipt.
* T02 combines 123 earlier equivalents, 103 G2A ordinary, 52 G2B specialist, 84 G2C bounded and four reconciled groups. The 362 equivalents preserve financial and source graphs after applicable zero-dollar marker checks. Independent authorities comprise 202 strict V4, 26 V10 STRICT_SUCCESSOR and 138 V10 BOUNDED. Each variant preserves its own raw field and digest.
* Four `L03-MI-couple{Primary,Spouse}DiesRmdConvertSched` groups with and without `Ben` retain distinct contracts. Legacy V9 records three false flags in each of 16 annual receipts. Strict V4 omits the object. The deceased Traditional IRA and qualified scheduled sources support strict treatment despite original Roth succession. Ledger, underlying sources and remaining graph agree. Preserve separate evidence, disclosures and replay digests. A funded Brokerage position can change the selected scope.
* All **18 executable products** appear across the inventories. Traditional, Rollover, SEP and SIMPLE IRAs, Roth IRA, pretax and designated Roth 401(k), 403(b) and governmental 457(b), Brokerage, Checking, Savings, CD, Money Market, Treasury Bills and Taxable Other retain distinct rules. Product presence alone cannot certify every combination.
* The evidence covers primary, spouse and applicable joint ownership, ordinary and survivor minimums, prior December 31 balances, opening payments, actual payers, January death and following-January transfers, Owner and Beneficiary, original Roth succession and direct rollovers. It covers both withdrawal orders, income and retained cash, spending, Medicare, tax feedback, original and eligible successor conversions, estate, summary and non-investables. Ordinary owner access assumes liquidity. Actual restrictions and early penalties are outside the model. Conversion and rollover authority remain separate.
* T01 includes ordinary and survivor pensions, Social Security, recurring and lump conditional payments and supported annuity and life-principal treatment. T02 distinguishes calculated zero from omission. At $300,000 MAGI the $5,760 recognized annuity produces $218.88 NIIT. Brokerage gain, taxable cash growth and retained growth can be excluded with explicit flags. Gross proceeds and market return cannot supply basis or realized income. This certifies **bounded recognized-source NIIT only**.
* Accepted workflows include fresh and edited calculations, both Roth editors, destination consent and cancellation, stale publication rejection, Save, Save As, Close/Open, Current/Baseline, both saved Swaps, tamper rejection, replay, Summary, Yearly Details, Account Projection Ledger and Results View PDF and Save PDF. V10 freezes applicable Single Life rules. V4 can require the digest-matched installed table. The [native record](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md) reuses 12 owner-confirmed checks. No independent output exists for the 48 blocked plans.

## Additional controller evidence

The [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) left schedule, source combination and funding questions beyond the inventories. Targeted Java 25 probes used the compiled test classpath and `TaxCompatibilityTest.Session.observe` on synthetic inputs. Each positive reference used the production controller, accepted snapshot, ledger and replay. Checks retained the input document and full annual precision. No financial expectations were generated. The harness labels known exception types `EXPECTED_REFUSAL`. That label alone grants no approval.

Of **69 additional legacy controls**, 21 matched and 48 lost admission. Their 276 observations have no exact fingerprint overlap with the permanent or G2C T02 streams. This count makes no claim about semantic duplicates with earlier focused tests.

* **17 matched** across 28 years and 114 balances per variant. Five custom conversions from `FederalOnlyExecutionTest` used SEP/SIMPLE successor IRAs ($36,100) and three pretax employer families with a separate IRA conversion ($20,806.89 after $45,293.11 minimum). Four permanent-stop controls retained $20,000 conversions after decedent obligations. Two strict/bounded skip controls retained zero conversions in both minimum years. Three bounded bracket fills, strict and bounded $267,800 targets and the tax-deferred-first positive annuity case matched. All explicit proposals passed transition validation. Graphs matched after 21 exact Advanced markers. Replay, ledger and explicit disclosures agreed. The strict custom V2 survivorship stamp is true by version, V4 false with no transfer.
* **Four Checking controls matched** for both death directions and both elections, including setup, graph after marker verification, disclosures across explicit fields, ledger and replay. Only the cash product changed in the next 20 cases.

### 20 strict cash combinations · unnecessary architectural restriction

Start from `FederalOnlyExecutionTest.advancedFederalIraConversionUsesOnlyTheSurvivorsOriginalAuthority`. Use `survivorConversionPlan(primaryDies, beneficiary, 1970, "100000")`, remove the deceased Roth, retain the 2040–41 $20,000 annual permanent-stop schedule and add one $10,000 joint cash account at zero return. Legacy V5 accepts all six types. With Savings, CD, Money Market, Treasury Bills or Taxable Other, independent scheduling fails and fresh T02 refuses in all three variants. The Savings primary-death Owner reference ends 2041 at $1,019,900.40.

`FederalRetirementIntegration.requireFrozenAdvancedIraAccounts` admits all six. `ordinaryIraSources` names Checking alone among cash products. Without growth or other exposed sources, `IndependentTaxProjection.forwardScope` leaves this to V4. The fallback in `requireCapability` asks absent and Basic plans for Advanced. Advanced still fails the strict profile. Setup also reports unavailable mode. This is a real residual mode-dependent diagnostic and an all-mode admission loss.

**Smallest repair for approval.** Share the established cash inventory in the strict IRA predicate used by setup, selection and execution. Keep opening exposure, income, successor access, schedule and election checks. Check the independent path before any compatibility-only mode fallback. Do not let the broader cash list silently change original Roth or conditional authority. Preserve the existing growth selection and prove zero and positive balances at zero and nonzero returns.

### 28 mixed portfolios · unnecessary architectural restriction

Legacy `ProjectionEngine.requiresBoundedFederalNiit` recognizes portfolio combinations as well as opening exposure. Independent `forwardScope` misses these compositions and sends them to narrower strict product checks. All 28 legacy V9 results calculated zero NIIT with **three false flags in each of 56 years**. All 84 explicit variants refused. None needs invented gain, interest or a change to the retirement rules.

| Synthetic reference, zero return | Groups | Independent refusal |
|---|---:|---|
| `FederalOnlyExecutionTest.sixFamilyPostRbdPlan` | 4 | Designated Roth profile rejects Traditional IRA |
| `expandedEmployerPlan` with all seven taxable and cash positions empty | 4 | Multiple designated families |
| Six-family less Roth 401(k) | 4 | Two pretax employer families |
| Same less 403(b) contracts, first IRA replaced by SEP | 4 | SEP profile excludes 401(k) |
| Permanent-stop fixture above without cash, first IRA replaced by Rollover and $10,000 deceased Roth added | 4 | Specialist excludes deceased Roth |
| Same starting schedule without cash, first IRA replaced by SEP and empty Brokerage added | 4 | Specialist excludes Brokerage |
| Single Michigan product controls, SEP plus 401(k), SEP plus empty Brokerage, pretax governmental 457(b) plus Roth governmental 457(b), Roth 403(b) plus Roth governmental 457(b) | 4 | Same family exclusions or designated Roth rejects pretax holdings |

Each four-case succession row crosses both deaths and both elections. Single controls use the named `L03-MI-product-…-PRIMARY` fixture plus $10,000 in the added retirement product. The six-family primary-death Owner case pays $60,000 in 2040 and $77,501.65 in 2041. These are existing [mixed-account capabilities](../R4E-C-MIXED-ACCOUNT-COEXISTENCE-AND-SPOUSAL-RMD-RESTORATION.md). The precise date each combination first worked is unknown.

**Smallest repair for approval.** Extract the applicable financial composition tests beneath the legacy wrapper. Use them prospectively for otherwise unsupported, previously admitted combinations in shared setup and execution. Prefer existing V10 BOUNDED where that preserves V9 evidence. Preserve already supported strict choices, especially the four G2C contracts. An empty position alone establishes no excluded growth. Confirm the authority for mixed inventories containing empty Brokerage without treating it as funded. Never retry pricing after failure, relax valid source restrictions or rewrite history.

Local diagnostic files under `target/b2g2d` are build artifacts. `Extras.java`, `Gap.java`, `Cash.java` and `Mixed.java` used the G2C classpath with only the probe directory changed. The first cash probe reused a mutable plan across successive requests and hit a prior-acceptance assertion. Its partial output was discarded from the analysis. Fresh plans and isolated controller sessions produced the complete cash evidence below.

| Additional observation file | SHA-256 |
|---|---|
| `gap5055046150099157419/checks.jsonl` (68 positive and 88 refusal checks) | `9983908352d487e3c9eb82cfc33d61214e63813a97fc7378452cc190de0559af` |
| `cash11942681336798772390/checks.jsonl` (96) | `e6830e907895dc81f2e3f53b9cb39350c7ec9c764cea579c202f96e0d37c87af` |
| `mix16663947253335515832/checks.jsonl` (112) | `f536c2089d5b88b31a378e9a30070ef56991a3b7958ab56089c310fcc282de9e` |

## The 44 permanent T02 refusals

All 44 are distinct register fingerprints. The original raw Advanced attempts remain pinned. G2D ran only the missing 88 absent and Basic variants. Each matched its corresponding refusal class, stage, message and preference. Matching by fixture suffix and recorded capability facts apart from document identity, **all 44 also refused under L03**. T01 calculated 34 and refused ten. The preference-on pension repeat uses the same financial fixture. These are attempts, not 44 distinct economic designs.

| First reported restriction | Count | Root classification and disposition |
|---|---:|---|
| Succession profile | 18 | Split below. The general mode message hides specific missing facts. No change of raw field solves them. |
| Pension qualification | 15 | Missing source classification. Includes ordinary and survivor payments, both payees, multiple pensions, employer-defined benefit, Social Security, RMD, conversion, positive annuity and growth combinations. Keep the source guard pending policy. |
| Other taxable conditional income | 8 | Missing source classification. Age, date, death, recurring, lump and spouse receipt describe the payment, not its investment character. Require supported source evidence per payment before admitting. Keep separately qualified life principal excluded. |
| Older cohort | 1 | Necessary financial safeguard. `couplePrimaryDiesOldRmd` lacks supported succession chronology and factors. Extension requires separate policy and boundary tests. Ordinary owner RMD coverage stays intact. |
| Missing inheritance election | 1 | Necessary financial safeguard. Require the actual Owner or Beneficiary choice for `missingElection`. Never infer it. |
| Retained growth alone | 1 | Missing income classification. `singleSurplusGrow` has 4% growth without a qualifying opening exposure. Keep one economic credit and strict refusal. Recognition is deferred to INVEST-INCOME. No automatic bounded fallback. |

### What the 18 succession messages conceal

All 18 have a supported underlying retirement decision. `FederalRetirementIntegration.supportsStrictIraSuccession` checks scheduling and income before the common `MODE_INTEGRATION_UNAVAILABLE` message. The following disjoint groups use the `I02-MI-couple` prefix. P and S stand for primary and spouse death respectively.

| Suffix after PrimaryDies or SpouseDies | Count | Classification |
|---|---:|---|
| P and S `RmdConvert` with and without `Ben`, P `FullNoBenefitNoPenBen` | 5 | Necessary schedule safeguard only. Conversions are enabled without V1 evidence. Require a supported schedule or an explicit decision to disable. |
| P `Pension`, P `PensionSurv`, S `BothPensionSurv`, P `FullNoBenefitOwner`, P `FullNoBenefitSchedOwner`, S `FullNoBenefitSchedBen` | 6 | Missing pension classification. The unscheduled Full case also needs V1. |
| P `CondDeath`, P `CondDate`, S `CondDeathLump` | 3 | Missing conditional classification. Retain recipient and trigger requirements. |
| P `FullOwner`, S `FullBen`, P `FullSchedOwner`, S `FullSchedBen` | 4 | Both source classifications missing. Both unscheduled cases also need V1. Verify combined succession and taxable-source authority separately. |

Across all 44, 25 involve pensions, 15 taxable non-annuity conditionals and eight missing V1 schedules, with overlaps. Ten include a survivor pension provision. Three of the eight schedule cases also have a source problem. The ten T01 refusals are the same eight unscheduled fixtures (six schedule and two conditional diagnostics), cohort and election. Resolving the first reason alone is insufficient. Prefer a specific setup and execution explanation over the mode and annuity wording. Preserve the refusal and review any diagnostic fingerprint changes separately.

### Pension determination

**The model establishes the taxable amount and recipient. It cannot establish the federal exclusion.** A taxable distribution from a qualifying retirement plan contributes to AGI and therefore modeled MAGI. It is excluded from net investment income, even though it can increase NIIT on other recognized income. A genuine survivor distribution from that same qualifying plan follows the same source rule. A privately purchased nonqualified annuity may instead contribute its taxable portion to investment income. Return of investment is separate. See [26 CFR §1.1411-8](https://www.law.cornell.edu/cfr/text/26/1.1411-8) and [IRS Form 8960 instructions, lines 3 and 13](https://www.irs.gov/instructions/i8960).

* `HouseholdPensionIncomeCalculator` selects the living owner or surviving recipient, with dates, COLA and the entered survivor amount. `IncomeSourceAttribution.pension` retains original owner, recipient, amount and source facts. The projection passes the amount through cash, trial and final tax pricing. Existing T01 coverage and `PensionCashTaxConsistencyTest` protect this behavior.
* `RetirementIncomeSourceOrigin` distinguishes unknown, employer, private and special arrangements. `PensionPlanClassification` describes plan design. `RetirementParticipantFacts` records participant events. Even `singlePensionClass` with employer origin and §414(j) defined benefit lacks proof of a qualifying §1411 plan distribution. Neither a survivor election nor a state deduction supplies that fact.
* `NonqualifiedAnnuityAdmission` rejects a configured pension even before payment. `NetInvestmentIncomeTaxCalculator` separately rejects nonzero pension totals and unsupported receipts. Simply relaxing setup would fail pricing. V1 domestic General Rule annuity evidence can qualify the **taxable nonqualified annuity** for modeled NII. Contract-only V2 cannot. Generic taxable conditionals cannot be folded into that annuity total.
* **Owner decision for future coverage.** Prefer an explicit, default-unknown federal source fact per pension, carried from original arrangement to survivor and reconciled against each annual receipt. Confirm the modeled taxable amount assumption. Reuse the existing selection, AGI and NIIT workers through trials, funding, final pricing and replay. Keep unknown, special and private contracts guarded. Review inactive-only inputs separately if desired. No evidence establishes previous general NIIT pension support. Removing the guard or treating every pension as qualified would introduce new policy.

## Bounded regression

This was the requested consolidation point. G1I preceded changes to shared dispatch, ownership reporting and replay. Focused G2 tests and the register alone could miss interactions with persistence, desktop publication and other consumers. No equivalent full bounded result existed for G2C. Ran **once**, offline on Windows using Temurin 25.0.4.1, IntelliJ bundled Maven and the project-local repository, with the [certified G1H-4 selector](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#reproduction). Selector SHA-256 `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$bounded = (Get-Content target/r2a4-suite-selector.txt -Raw).Trim()
& $maven -o $repo "-Dtest=$bounded" test
```

| Log under target | Classes | Tests | Passed | Skips | Failures / errors |
|---|---:|---:|---:|---:|---:|
| `b2g1i/bounded.log` | 715 | 7,444 | 7,409 | 35 | 0 / 0 |
| `b2g2d/bounded.log` · 19m45s, exit 0 on 21 December | 715 | 7,497 | 7,462 | 35 | 0 / 0 |

All class names and per-class skip totals matched, including 35 inherited skips across 23 classes. All **53 added invocations passed**. The only class-count changes were `FederalSuccessionCapabilityTest` +7, `IndependentTaxProjectionTest` +18, `ProjectionPdfExportTest` +10, `FederalRothAuthoringTest` +2, `FederalRothDesktopTest` +2, `IndependentFederalRestorationTest` +7 and `T01FederalDispatchTest` +7.

The [two inherited performance-audit failures](../TAX-CONFIG-B2-F-CONSOLIDATED-CERTIFICATION-AND-B3-READINESS.md) remain outside this selector and the skip total. Neither `StateTaxPerformanceAuditTest.financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` nor `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline` was run or cleared. No exclusions were added.

* `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` ran once within Maven. Across T01–T06, 3,095 attempts produced 1,629 calculations and 1,466 expected refusals. The 3,063 distinct fingerprints include 1,601 calculations and 1,462 refusals including 40 funding shortages. Independent T01 has 95 calculations including two aliases and ten refusals. T02 has 65 including two aliases and 44 refusals.
* All 1,616 G1I calculated attempts remain. G2A retained the streams. The [13 approved T02 transitions](../TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv) comprise one G2B SEP and twelve G2C bounded admissions, already in the historical totals. Reversal checks preserve G2B, G2A, G1H-3 and earlier protected expectations. The 38 proposed state transitions remain pending.
* All [eight approved IRMAA validations](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#x05--exact-validation-transitions) remain invalid-input refusals before publication. Two Married Filing Separately, three Head of Household and three Qualifying Surviving Spouse attempts replaced earlier lookup errors. Six are federal and two estimator checks. No surrogate filing status or zero-coverage bypass. The approved Medicare and settlement precision changes remain pinned.

## Remaining scope and owner decisions

The [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) counts overlapping capabilities. T01 retains G1I's 91 verified and 13 limitations. T02 has 63 verified, 19 restricted, seven partial, eight unsupported, four insufficiently verified and three new-function rows among 104 federal rows. The lower verified count reflects newly demonstrated combinations. Named successes remain valid.

* A01, A16–A20, R03, R10, R13–R14, C10–C11, N03–N04 and L01 need the two admission repairs above. Preserve opening history, access, RMD priority, source order, same-owner links, consent, availability, funding and negative controls. Do not claim downstream editing, saved-role, reporting or replay parity until the blocked independent executions succeed.
* C06–C07 and C09/C12/C14 retain limited scheduling or verification scope. Ordinary V1 without succession currently requires NIIT OFF. No prior federal ON success was established for that route. Consider reuse only after proving cutoff, pricing and replay. Further skip/resume, split allocation, employer availability and insured premium (I10) combinations need targeted verification. No blanket admission follows from shared workers.
* I02–I05, I07 and I09 retain the source limits above. I11 lacks combined annuity and exposed succession payee authority. F07–F10 and N06 retain single-credit growth, no automatic interest producer and limited NIIT. Historical retained excess RMD interest was removed upstream and reintroducing it risks double credit. Leave it to INVEST-INCOME. BASIS owns realized gains and losses. Additional NIIT adjustments need separate policy.
* A12–A13 and H07–H10 retain inert inherited metadata, positive exposure refusals, chronology and payout limits. No previous standalone payout authority was established. INHERITED-IRA needs distribution rules and opening history. Additional Roth beneficiary or third-party succession and X05 filing coverage require separate rules. Keep the safeguards.
* L02 remains limited to existing authoring. The general independent selector is B3 work. Analyzer rows Z01–Z04 depend on separate policy propagation, admission and historical identity work. State and analyzer behavior remains outside this deterministic certification. Neither B3, state integration, analyzer restoration nor investment taxation began.

**Original recommendation.** Authorize only the two federal admission repairs and their regression controls first. Preserve V4, V5, V9 and V10 semantics. Require automated comparison of all additional controls, genuine refusals, both editors, Save/Save As, Close/Open, both Swaps, restored reports and both PDF actions, then native acceptance and gate reassessment. Any material narrowing requires explicit owner approval. After a pass, consider T03's 103 historical single controls and 25 experimental married candidates separately. T04 has no restored register success.

## Modeling Policy Documentation Impact

Six project documents changed. The policy text describes existing limitations without authorizing new behavior.

| File under `docs` | Change |
|---|---|
| `TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md` | New gate determination and evidence |
| [TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md) | New acceptance guide |
| [TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) | Revise T02 findings and follow-up for 26 rows |
| [ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) | Explain admission and pension limits |
| [TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md) | Define gate recheck |
| [Roadmap.md](Roadmap.md) | Hold estimator integration |
