# STATE-RESTORE-2B · Detailed state calculations with federal NIIT

Readiness and architecture assessment · 31 December 2026 · Certified Group D source · **Decision requested, no implementation authorized**

[All 123 T06 scenarios](STATE-RESTORE-2B-T06-ADMISSION-INVENTORY.csv) · [69 proposed transitions](STATE-RESTORE-2B-PROPOSED-ADMISSION-TRANSITIONS.csv)

## 1. Executive summary

**Approve one coordinated increment for 69 named transitions and equivalent financial facts.** Compose the existing Detailed settlement with the existing strict and bounded NIIT pricing. Retain the state adapter, one annual solver, the pension calendar, the applicable succession worker and V4 replay. Verify strict first, bounded next, then make one permanent comparison. No new tax formula, investment return assumption, Michigan route, migration or annual form is justified.

The measured starting point is **27/123**. The proposed result is **96/123**, with 27 expected refusals. Michigan would move from **27/100 to 74/100**, including 29 additional married cases (7/58 to 36/58 married and 20/42 to 38/42 single). The most useful personal-plan controls combine two positive Social Security records, survivor pensions, original Traditional and Roth IRAs, joint Checking and Brokerage, RMDs, fixed V1 conversions and Medicare. The expanded employer household is a different tested portfolio. The proposed Michigan cases all expect computed zero NIIT. **Positive NIIT on a Michigan personal plan remains unproven and unavailable from the modeled inputs in this inventory.** Two Florida controls exercise real positive NIIT.

The principal work is to carry the correct financial decisions through setup, source checks, pricing, annual evidence and reopening. Simply relaxing the first refusal would sometimes disable state tax, omit pension evidence or leave an unreadable history. All 96 refusals have dispositions. No proposed T06 result has been executed or certified.

## 2. Certified entry and method

On `main`, HEAD, local main, origin/main, live remote main and both peeled copies of `aledrix-state-restore-2a-group-d-certified` resolved to `1fc9de9a2bea8622be7b067dd5a2d2341a993bb5`. Local type `tag` and both annotated objects matched `b4cc5908e2caa283704c4fc22f5293adf4eac941`. The owner explicitly protected the three modified synthetic plans and 38 untracked files after the initial stop. Appendix B records their entry status and byte fingerprints. All deliverable paths were absent. Source, fixtures, register, reports and crosswalk came from that commit via Git. No local sample or untracked document supplied evidence.

[Group D certification](STATE-RESTORE-2A-GROUP-D-CERTIFICATION.md) records owner Windows 8/8, 463 distinct focused JUnit passes and a passing permanent comparison, 3,095 attempts, 1,856 calculations, 1,239 expected refusals, T05 110/123 and T06 27/123. Exactly five T05 admissions changed. The certification records byte recovery of all three C-D2 streams by reversal. This review checked the current hashes against the [implementation report](STATE-RESTORE-2A-GROUP-D-IMPLEMENTATION-REPORT.md#permanent-comparison) and reconciled the results without rerunning or rewriting that comparison.

| Retained target stream | Verified SHA-256 |
|---|---|
| tax-compatibility.jsonl | `4f29f57d5cd35fc1275b1e6f0aa8a2bff369ae2cc1202b006ce2f2a19b0e1810` |
| tax-policy.jsonl | `370cf3d96bb08691735057529bcd5c9a4cd5399fd82cb1520136a4ef33a2a790` |
| tax-capability.jsonl | `94b0893c6f520c8019274b80a1fe8057c76ca86ebff84699d62b5ff3e952987d` |

**Evidence order.** Use the [register](../ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) for primary IDs, route and fixture facts, the three certified streams for actual outcomes and the certified source for current guards. Earlier register outcome and source-location columns predate restorations. Checked ordered IDs across streams, capability outcomes and input fingerprints, including register pins. The 3,051 primaries produced 1,816 calculations and 1,235 refusals. The 32 aliases and 12 supplements account for the other 40 calculations and four refusals. `TaxCompatibilityTest:68-132` defines these populations. None is a census of possible plans.

**Governing record.** [Roadmap](Roadmap.md), [model limits and cross-configuration policy](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [G1G roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [STATE-RESTORE-1 audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md), [state matrix](STATE-RESTORE-1-STATE-EXECUTION-PATH-AND-DEPENDENCY-MATRIX.csv), [earlier inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv), [owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) and [B3A](B3A-IMPLEMENTATION-REPORT.md) govern. Later certification supersedes earlier counts and proposed authority numbers. Apply, save and Results recalculation remain separate. Preserve accepted evidence across edits.

## 3. Six independent configurations

Numbers in parentheses count successful primary scenarios. V denotes complete authority, the number after the slash denotes annual form.

| Pair | Primary | Calculated | Refused | Observed evidence and current constraints |
|---|---:|---:|---:|---|
| T01 Off / Off | 103 | 93 | 10 | V4/16 (91), /20 (2). Federal worker, no NIIT. Eight succession schedules, cohort and election fail. |
| T02 Off / On | 103 | 79 | 24 | V4/16 strict (60), V10/16 strict successor (1) and bounded (16), V10/20 bounded (2). T01 limits plus 13 further taxable conditional cases and one retained-only growth case. |
| T03 Estimator / Off | 107 | 94 | 13 | V4/21 (94). Reviewed estimator settlement. T01 limits and three missing, draft or mismatched reviews. |
| T04 Estimator / On | 103 | 79 | 24 | V4/21 (61 strict, 18 bounded). Same refusal set by key as T02. Separate accepted estimator assumptions. |
| T05 Detailed / Off | 123 | 110 | 13 | V4/1 (81), /8 (11), /9 (6), /22 (12). Ten common financial limits, two Michigan annuities and Arkansas. |
| T06 Detailed / On | 123 | 27 | 96 | V4/1 (27), all Michigan strict zero. Sections 4–9 explain the remaining gates. |

[Shared capability resolution](../TAX-CONFIG-B2-A-SHARED-FINANCIAL-CAPABILITY-RESOLUTION.md), [explicit pricing](../TAX-CONFIG-B2-C-EXPLICIT-NIIT-PRICING-AND-FUNDING-INTEGRATION.md), [state routing](../TAX-CONFIG-B2-D-INDEPENDENT-STATE-TAX-ROUTING-AND-CAPABILITY-EXPANSION.md) and [historical authority](../TAX-CONFIG-B2-G-HISTORICAL-AUTHORITY-AND-ANALYZER-READINESS.md) explain the separate compatibility branches. G1A–F and [G1I](TAX-CONFIG-B2-G1I-CONSOLIDATED-T01-CERTIFICATION.md) establish federal account and succession composition. [G1H-3](TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md) and [G1H-4](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) supply funding and Medicare controls. [G2A](TAX-CONFIG-B2-G2A-ORDINARY-FEDERAL-NIIT-MODE-INDEPENDENCE.md), [G2B](TAX-CONFIG-B2-G2B-STRICT-SPECIALIST-FEDERAL-NIIT-RESTORATION.md), [G2C](TAX-CONFIG-B2-G2C-BOUNDED-NIIT-RESTORATION-AND-AUTHORITY-RECONCILIATION.md) and [G2D including R1–R3](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) establish strict, bounded, schedule and access behavior. [Estimator 8](TAX-CONFIG-B2-EST-RESTORE-8-STRICT-NIIT.md), [9](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md) and [10](TAX-CONFIG-B2-EST-RESTORE-10-CONSOLIDATED-ESTIMATOR-CERTIFICATION.md) demonstrate independent state settlement with that pricing.

| Compatibility route | Primary calculated / refused | Evidence retained |
|---|---:|---|
| L01 Basic state off, U01 implicit off | 464/100 and 4/0 | V2 federal 16–18 and 20 across these routes |
| L03 Advanced state off | 364/200 | V2 and frozen V5–V9, including V9 bounded, annual 16–18 and 20 across these routes |
| L02 Basic estimate | 103/175 | V3/21. No equivalent legacy estimator NIIT pair |
| U02 implicit Detailed off | 107/21 | V2/1 and /3 |
| L04 Advanced Detailed on | 292/559 | V2/1, /2 availability, /3 controlled |

The [B2-G crosswalk](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) separately counts 468 T01, 366 T02, 103 T03, 109 T05 and 294 T06 historical successes, including supplemental observations. All 294 T06 legacy IDs still calculated with matching input fingerprints. V2 forms 1/2/3 account for 288/4/2, with 278 strict zeros and 16 strict positives. Two Arkansas references are reserved. The other 292 comprise 104 MI, 82 shared-zero and 106 other individual. Only 43 have corresponding independent primary keys (24 currently calculated MI and 19 refused singles). The other 251 include 80 MI and 169 other ordinary plus two Arkansas. Preserve working history and compare those ordinary counterparts separately. Successful L04 alone cannot establish T06 eligibility. The 16 `positiveClean` legacy successes outside Michigan are useful strict controls. Historical dispatch, raw stamps and analyzer association have compatibility value. They confer no current licensing entitlement or automatic independent expansion.

## 4. Complete refusal classification

The inventory uses one primary code per refusal. Resolve Arkansas and missing state treatment first, then the common cohort, election and schedule failures, unsupported taxable income or growth, then classify eligible cases by bounded, strict pension, strict retirement or ordinary scope. PriorAuditGroup uses the older grouping independently. P identifies the 27 preserved results.

| Code and cause | Count | Representative suffix | Mechanism, effort and disposition |
|---|---:|---|---|
| A · ordinary jurisdiction gate | 19 | IL-single | Low. Reuse strict IRA and registered adapter. Correct jurisdiction provenance. |
| B · strict retirement path disconnected | 15 | reportedBen, product-SEP_IRA-PRIMARY, couplePrimaryDiesRmdConvertSched | Medium to high. Reuse T05 succession and strict sources. Match setup, chronology and annual validation. |
| C · strict pension policy disconnected | 17 | indMI, couplePrimaryDiesPensionSurv | Medium. Bind the existing calendar to state-enabled trials and disclosure. |
| D · bounded NIIT unavailable with Detailed | 18 | FL-positive, all18Owner, singleRetainGrow | High integration risk. Retain state pricing and validate scoped evidence. Four also contain pensions. |
| E · missing taxable conditional classification | 13 | singleCondAge, coupleSpouseDiesFullSchedBen | High. Evaluator exists, recognized-source semantics missing. Hold for shared policy and evidence review. |
| F · state annuity treatment missing | 2 | MI-positiveClean, MI-positiveCleanBelow | High. Federal annuity math exists. Require separately approved Michigan treatment and deduction/receipt tests. |
| G · unversioned succession conversion | 8 | couplePrimaryDiesRmdConvert, couplePrimaryDiesFullOwner | Existing V1 mechanism. Retain these inputs. A user-applied schedule is a different request. Two also have E. |
| H · controlled Arkansas | 1 | AR-single | Separate annual proof and low-income qualification. Keep controlled behavior through 3A review. |
| I · unsupported survivor cohort | 1 | couplePrimaryDiesOldRmd | 1954 births fail the 1960+ succession policy. Separate cohort modeling and validation required. |
| J · missing election | 1 | missingElection | Existing evidence requirement. User must choose a treatment, then revalidate. No default. |
| K · retained-only growth | 1 | singleSurplusGrow | Strict growth safeguard. No qualifying opening exposure. Broader recognition or a scope change requires approval. |
| **Total** | **96** | | **69 proposed, 27 retained** |

Primary codes A–D need scope approval, integration and validation, with no new financial rule or evidence meaning identified. E, F, I and K require separate financial scope before any expansion, with evidence needs dependent on that design. G and J need no algorithm or schema change to preserve refusal. H remains a reserved decision. No refusal first fails exclusively at replay. No unexplained primary case remains.

| First observed diagnostic family | Total | Proposed | Held |
|---|---:|---:|---:|
| Michigan-only configuration | 23 | 22 | 1 |
| Unclassified Brokerage | 19 | 13 | 6 |
| Generic pension | 15 | 15 | 0 |
| Unsupported inheritance account family | 13 | 8 | 5 |
| State integration unavailable | 12 | 9 | 3 |
| Other taxable conditional | 8 | 0 | 8 |
| Unclassified growth | 2 | 1 | 1 |
| Michigan annuity | 2 | 0 | 2 |
| Missing election | 1 | 0 | 1 |
| SEP / expanded account mode | 1 | 1 | 0 |

The first 23 fail at independent admission, the other 73 at controlled execution/publication. All 96 exact messages agree with the earlier inventory. Overlaps include 26 pension-bearing refusals, 22 with funded Brokerage, 15 taxable conditional, 10 proposed V1 schedules and 11 proposed SEP or annual 22 validator conflicts. The six held Brokerage messages conceal four missing schedules and two otherwise scheduled taxable survivor benefits. `singleRetainGrow` hits pension first, then needs bounded growth. Evidence checks would still block all 18 bounded cases even after financial connection.

## 5. Matched comparisons

| T05 against T06 | T06 calculated | T06 refused | Total |
|---|---:|---:|---:|
| Calculated | 27 | 83 | 110 |
| Refused | 0 | 13 | 13 |
| Total | 27 | 96 | 123 |

Replaced only the route number, preserving suffix, preference, raw-field variant, jurisdiction, product and owner. All available matched capability facts agreed after removal of the policy-dependent document digest. `CompatibilityFixtures:55-105` builds the same plan before route overrides. T03/T04 add reviewed estimator inputs. An absent key never counts as a refusal. For `I06bas-MI-single` the ordinary T01/T03/T04 keys already use Basic. The register has different raw-mode variant names.

| Within the 83 | Rows | Finding |
|---|---:|---|
| Same key T01–T04 all calculate | 50 | T02 V4/16 strict 31, V10/16 strict 1, V10/16 bounded 16, V10/20 bounded 2. T04 V4/21 strict 32, bounded 18. Same source scope, potentially different tax and withdrawal values. |
| T01/T03 calculate, T02/T04 refuse | 14 | Eight ordinary taxable conditional, three direct and two mixed scheduled taxable survivor cases, one strict retained-only growth. All five Group D transitions stay T05-only. |
| Other-state single IRA lacks T01–T04 key | 18 | MI and AZ single controls establish equivalent federal facts. Each has same-state T05 and L04 success. Require exact residence T02/T04 confirmation during implementation. AZ itself is in the 50. |
| MI-indMI lacks T01–T04 key | 1 | Supplemental T02 and T04 controller executions both succeeded, strict zero, Appendix A. |

Of the 13 joint refusals, ten fail all six, two Michigan annuities calculate T01–T04 and Arkansas lacks the corresponding independent lower-route key. The 27 common successes comprise 26 complete six-key matches and the Basic suffix case. Both NIIT comparators succeed for **50 exact + 1 diagnostic**, with equivalent support for **18**. Thus 69 are justified candidates. Requiring cross-configuration equivalence protects all 14 lower-route financial refusals. No T02/T04 repair is proposed.

## 6. Source-level execution and integration

Line references use the certified revision. CSV abbreviations link to [IndependentTaxProjection (ITP)](../src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java), [DetailedRetirementProfile (DRP)](../src/main/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementProfile.java), [ProjectionEngine (PE)](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java), [TaxFundingCalculator (TFC)](../src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java), [CompleteProjectionSnapshot (CPS)](../src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java) and [RetainedProjectionSnapshot (RPS)](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java).

1. **Request and execution.** `ApplicationController.taxConfigurationNotice` and `beginIndependentTaxProjection` (1404–1457) use `TaxPolicyResolution.fresh`, preliminary profile checks and frozen inputs. `FinancialCapabilityResolution:162–235` distinguishes independent dispatch from the state family. Its forecast marks bounded Estimator and federal cases but checks Detailed with the strict deterministic guard. Change preview and execution together. Keep execution-required status when amounts determine eligibility. Preserve cancellation and stale publication behavior.
2. **Admission.** `IndependentPlanTaxPolicy:28–36` excludes non-MI T06. ITP:182–235 and 265–310 require NIIT Off for shared Detailed profiles and the ordinary Brokerage exception. Most residual cases need raw Advanced. DRP:31 excludes every T06 retirement profile. The fallback calls PE:704–713 with a narrow retirement decision and reaches `requireFloridaBasic` or `SpousalInheritanceAdmission.requireSafeLiveFallback`. The SEP message at PE:78–87 is another symptom. These gates explain why a supported IRA gets an account-family or mode error. Preserve options-only callers at ITP:238–260 separately.
3. **Selection.** Reuse ITP:69–106 `niitScope`, PE:953–1005 and the financial source checks. Keep `forwardScope` federal-only. A strict successor classification can require additional federal evidence in T02. The Detailed worker already handles its own succession. `FederalRetirementCapability.select:71–80` returns ORDINARY for non-federal independent plans, so its return cannot prove Detailed eligibility. Share relevant source checks from `requireEstimatorSources` without invoking its federal-only schedule or state-off preconditions. Never retry a failed strict run as bounded.
4. **Retirement.** Select the T05 financial inventory before legacy fallback. `ProductionStateTaxService.requireRetirement` checks adapter coverage. PE:443–504 uses `FederalRetirementDecision.assess` with applicable family switches, `FederalRetirementIntegration.requireFederalSuccessionSources`, `bindSuccession` and one `runProjection`. Preserve cohort, election, opening evidence, actual distribution recipient, prior projected December balances, death-year minimum, survivor access, rollover consent and original Roth transfer chronology. Retain the C8/C9 first distribution year check. PE:784–793, `FederalRetirementCapability.requireSetup` and `RothConversionConfiguration:108–126` must agree with execution. An edit must preserve an existing valid schedule.
5. **Annual sources.** PE:2085–2100 and 2257–2275 select one pension calendar, household Social Security, opening distributions and conditional receipts. RMD cash precedes discretionary spending. `AnnualStateTaxPolicy.Inputs.afterConversion` supplies actual allocations and post-transfer balances. TFC:582–629 attaches trial debits with `TaxIncomeAttribution.attach`, replacing aggregates with attributed receipts, preventing double-counting. Preserve original occurrence, authorized recipient, purpose, year, taxable amount and principal recovery. Bind canonical trial attribution when required, including bounded and successor paths. Preserve existing T05 trial behavior elsewhere.
6. **Federal pricing.** `FederalTaxCalculator:78–136` adds taxable Social Security to ordinary income before Social Security. This modeled AGI is the NIIT MAGI input. `NetInvestmentIncomeTaxCalculator:32–92` reconciles pension, retirement, conversion, annuity and interest totals. It prices the lesser of recognized taxable annuity plus taxable interest and positive MAGI excess over the frozen filing threshold, at the frozen rate, rounded HALF_UP to cents. The modeled deduction and MAGI adjustment are zero. Retirement income and actual conversions can raise MAGI without becoming investment income. One NIIT amount enters federal cash tax.
7. **Joint funding.** TFC:626–725 calls `ProductionStateTaxService.calculate` with the same trial income and federal result. Required debit is positive federal including NIIT plus state less available cash. Allocate again, recalculate final federal and state, check convergence and cash rounding, append one receipt. Additional deferred draws can raise taxable Social Security, NIIT and state liability. Preserve the existing 0.01 tolerance, iteration and shortage safeguards, final debit reconciliation and one retained surplus. Never debit NIIT separately. PE:2529–2564 verifies priced versus executed sources. Check that successor and joint attribution agree even when the spending and tax payers differ.
8. **Roth and Medicare feedback.** PE:2281–2397 prices the eligible V1 successor bracket trial through `calculateFundedConversion` and `Detailed.settle(afterConversion(trial))`. Ordinary `RothConversionBracketFillCalculator:436–516` reprices zero and trial amounts with funding. It retains historical jurisdiction-dependent capacity checks and can price on the original portfolio. Test source exhaustion and trial/final agreement. Do not copy those jurisdiction tests or replace iteration. PE:2447–2514 caps and converts by owner, settles the actual transfer and recalculates Medicare/IRMAA on final funded income. A premium change retries from annual inputs. Keep the same NIIT scope on every pass, alive and age-eligible coverage, filing through death year and Single thereafter, one premium expense and one closing surplus.

**Reusable versus missing.** No new worker is needed. The missing part is state-preserving composition. `TFC.forBoundedFederalNiit:92–95` deliberately disables state, which works for federal and Estimator because `AnnualStateTaxPolicy.Estimated` prices state separately. `AnnualStateTaxPolicy.ordinary:65–90` would select Disabled. Retain that helper's contract for current callers. Bind the same frozen rules, original Brokerage references and canonical receipts while preserving ENABLED for admitted Detailed runs. Preserve annual pension context when deriving pricing. Extend state-enabled validation at PE:95–106 through `ConditionalBenefitAdmission` and `NonqualifiedAnnuityAdmission` with explicit scope while keeping state-specific source checks. The existing bounded federal validator alone skips state qualification. Keep licensing mode out of these decisions and existing historical dispatch intact.

## 7. Temporary pension treatment

The [audit](PENSION-NIIT-RESTORE-A.md), [certified pension implementation](PENSION-NIIT-RESTORE.md) and approved future policy already supply the assumption. **21 proposed rows contain pensions**. They are E1 (14 including indMI and the ON preference control), C5 (3), E2 singleRetainGrow (1), C9 two-pension schedules (2) and B positivePension (1). Five proposed rows configure a nonzero survivor benefit. Twenty have direct pension matches. Only indMI required a probe. Five further pension rows remain blocked by conditional classification or schedules.

`PensionNiitPolicy.applies:16–18` is limited to T02/T04. `NonqualifiedAnnuityAdmission:60` passes null on state-enabled execution. `TFC.withAnnualPensions:139–145` also requires state disabled. Both admission and integration must change. Reuse `RunPricing.forPensions:724–738`, `HouseholdPensionIncomeCalculator.calculateWithSources` and `PensionNiitPolicy.reconcile:49–78` unchanged in financial intent. Keep ordinary employer and eligible unknown-origin payments fully taxable under existing treatment, including survivor payments to the living recipient. Exclude them from NII. Match description and original facts, recipient, year, amounts, source set and count. Reject missing, duplicate, contradictory, individually purchased or special inputs, including configured unsupported origins with no current payment. Disclose the assumption on frozen results. A pension can raise NIIT on a separate annuity. It supplies no automatic state qualification. No new pension input. Broader choices remain with PRE-BASIS.

## 8. Brokerage, retained assets and positive NIIT

**18 bounded candidates** include 16 with positive Brokerage and two cash-growth cases. Opening Brokerage or cash with modeled nonzero growth, plus separately supported mixed specialist combinations, can establish scope. `BoundedNiitAuthority:16–49` binds an original Brokerage occurrence, positive debit, owner, spending or tax purpose and unknown gain, without a transfer destination. Economic balances and ordinary withdrawal access remain intact. Gross proceeds are neither a recognized gain nor proof of zero actual gain. Omitted income can affect taxable income, MAGI, state liability, NIIT and Medicare. PE:2634–2644 sets annual Brokerage, cash-growth and retained-growth flags from actual activity. Keep flags even when all are false. Use retained assets first and credit growth once. No invented basis, yield, return split, dividends, gains or automatic cash interest.

`singleCashGrow` and `singleRetainGrow` have opening Checking. `singleSurplusGrowBroker` has funded Brokerage. `singleSurplusGrow` has only later retained growth, so PE:1817–1818,1885 still requires strict refusal. Dividend, capital gain and other unclassified receipts remain unsupported. The NIIT calculator accepts attributed taxable interest, but `AnnualStateTaxPolicy:84–90` supplies zero interest to ordinary settlement. The supported positive fixture supplies a domestic nonqualified annuity. `NonqualifiedAnnuityAdmission.requireState` excludes Michigan even when Brokerage is empty. No supported positive Michigan generator was demonstrated. BASIS and INVEST-INCOME & NIIT-COMPLETE retain their existing scope.

## 9. Evidence, replay and reporting

| V4 Detailed form | T05 now | T06 now | Proposed additions strict / bounded | Held among T05 successes |
|---|---:|---:|---:|---:|
| 1 ordinary, shared zero and single SEP | 81 | 27 | 34 / 11 | 9 |
| 8 reported and direct successor | 11 | 0 | 7 / 1 | 3 |
| 9 death-year and post-RBD schedules | 6 | 0 | 6 / 0 | 0 |
| 22 expanded employer or scheduled original Roth | 12 | 0 | 4 / 6 | 2 |
| **Total** | **110** | **27** | **51 / 18** | **14** |

Group D uses 8 and 22. Other ordinary conditional receipts use 1. No form is selected for an actual refusal. T02 16/20 and T04 21 prove pricing and receipt support, while T05 supplies the state and ownership graphs. Use the T05 form for each corresponding T06 case.

- **Inputs and scope.** CPS:74–175 freezes the document, certified government rules and NIIT rules. V10 also binds federal scope and Single Life rules. V4 Detailed keeps the existing T05 succession and reporting binding (PE:500, CPS:294–316). Verify beneficiary tables, access and exact replay for young, post-RBD and expanded cases. Do not transplant V10, overwrite a V4 input or assume that V4 stores a separate Single Life table.
- **Representation.** RPS:1163–1271,1358–1401 already carries a zero-gross, zero-taxable NIIT evidence row, model, filing status, MAGI, taxable annuity, interest, deductions, adjustment, threshold, rate, tax and optional three flags. Account, pension, conditional, successor, RMD, conversion and funding receipts remain distinct. Preserve state jurisdiction, method, calculated status, amount and details, Medicare, balances, obligations and transfers. Never store a mode receipt for independent calculations.
- **Validation.** CPS:440–450 currently assigns Michigan provenance to every Detailed NIIT-on result. Preserve existing MI identity and derive other jurisdiction identities using the existing Detailed convention. Match NIIT selection from frozen facts. CPS:144–146,464–507,546–561 must agree on bounded status and require exactly one matching receipt per modeled year, zero included, and none when off. RPS:159–176,469–484 currently forbids NIIT for single SEP and all 22. Permit only consistent modeled receipts under verified independent authority. Keep transfers, years, Medicare, calculated state and non-scheduled conversion restrictions. Forms 8 and 9 do not share that blanket guard. Do not relax standalone or legacy readers.
- **Replay.** `AnalysisSnapshotCodec:256–277` supplies bounded context, rules and mode to the decoder from verified frozen inputs. Reuse that handoff. Reject missing, malformed, extra or wrongly scoped flags. CPS:510–524 reconstructs and compares provenance, annual graph and reporting. Derive scope deterministically from certified inputs as T04 does, independently of mutable preferences. Verify pre-existing T06 strict histories select their old path, including non-register variants. Stop if any previously valid frozen input would be reclassified.
- **Presentation.** Extend CPS:384–426 disclosures for the actual residence, calculated status, limited scope and configured pensions. Retain Michigan successor caveats. Exercise `ResultsView`, `ResultsSummaryView`, `ProjectionYearDetailsPane`, `AccountProjectionLedgerView` and `ProjectionPdfExporter:208–221,329–330` using accepted data. Verify any label that assumes Estimator or Michigan. Preserve historical analyzer association without enabling analyzer calculation.

No missing serialized financial fact is established. These are new allowed combinations of existing evidence and provenance, requiring validation tests. If identical frozen inputs ever require two irreconcilable semantics, stop and show the conflicting histories. First consider an explicit discriminator in existing provenance under separate review. A new field, authority, annual schema or migration would require separate evidence and approval.


## 10. Michigan personal-use readiness

**Current** means demonstrated for the named facts. **Reuse** means certified component behavior exists. **Integration** means additional pricing, selection or validation must pass. **Insufficient** means the exact bundle lacks proof. **New/deferred** requires separate treatment or scope. Every proposed case remains subject to end-to-end verification.

| Capability | Readiness and limits |
|---|---|
| Single and married, both survive | Current ordinary IRA single/couple, RMD and fixed controls. The 20 single and seven married MI successes include four no-exposure deaths. Integration adds 18 single, three both-survive married and 26 exposed deaths (17 primary first, nine spouse first). |
| Traditional, Rollover and SEP/SIMPLE IRAs | Current ordinary Traditional and second-IRA RMD controls. Reuse single SEP and expanded Traditional/Rollover/SEP/SIMPLE distributions. Integration for owner or beneficiary succession, including prior and opening balances. No blanket inherited-account treatment. |
| Traditional 401(k), 403(b), governmental 457(b) | Current 401(k) product and employer RMD mix including 403(b). Reuse all18 for expanded family accounting and spousal rollover. Separate employer eligibility, contract and conversion rules remain. |
| Roth IRA and designated Roth | Current ordinary Roth IRA and Roth 401(k). Integration for original Roth IRA succession in C8/C9 and employer 401(k)/403(b)/governmental 457(b) transfers in all18. Preserve receiving account and consent. No Beneficiary conversion authority. |
| Brokerage and joint taxable succession | Integration for ordinary, pre-distribution direct pair, expanded and mixed schedules. Verify separate spending, tax debit and survivor authority. Basis, realized gains and estate basis adjustments deferred. |
| Checking, Savings, CD, money market, Treasury bills, taxable other | Current simple Checking. Integration for growing Checking and all six joint cash products in all18. Presence alone supplies no proof that every product paid a tax debit. Test actual payer changes. |
| Pensions and both Social Security records | Integration for ordinary and survivor pensions, spouse-only, multiple and both-owner income. C9 exercises positive benefits for both spouses. Reported, all18 and C7 use zero Social Security placeholders. Insufficient evidence for an arbitrary both-survive multi-product plan with both positive benefits, pensions and scheduled conversions. |
| Death, RMD and traditional succession | Current no-exposure and ordinary RMD. Reuse C1–C7 for Owner/Beneficiary, pre-distribution, first-year and post-RBD treatment, both directions where qualified. Require mirror controls. Do not substitute current balances or count prepaid minima as new cash. |
| Fixed conversions and bracket fill | Current ordinary fixed conversions. Integration for C7 stop and C8/C9 continuing V1 schedules. Existing eligible funded bracket-fill logic is reusable. No permanent T06 bracket-fill proof. Test eligible strategy substitutions. General both-survive V1, unscheduled exposed conversions and all18 plus conversion are outside these transitions. |
| Spending, tax funding, Medicare and IRMAA | Current ordinary settlement. Integration for taxable draw feedback, joint funding, retained cash and final income retries. Preserve partial opening years, annual eligible coverage, owner access and cash conservation. |
| Conditional income | Current qualified principal without exposure. Reuse C6 principal with IRA succession. Taxable age/date/death and mixed scheduled payments need new shared classification, including the five 2A-D profiles. |
| Genuine zero and positive NIIT | Current strict zeros. Integration adds 32 strict and 15 bounded MI zeros. Positive federal calculation is reusable, but MI commercial annuity treatment is missing and taxable account distributions are unmodeled. Positive MI readiness remains deferred. |

The strongest end-to-end MI controls are `couplePrimaryDiesFullNoBenefitSchedOwner` and `coupleSpouseDiesFullNoBenefitSchedBen`. They draw on a different inventory from `all18Owner/Ben`. Do not claim a single combined employer, rollover, dual-pension, both-benefit, arbitrary-cash, scheduled-death plan from their union. Positive NIIT alongside positive state liability needs a supported independent supplemental control. Social Security claiming and Monte Carlo analysis remain unavailable for this newly proposed scope until their own phases.

## 11. Jurisdiction implications

Use the same financial capability rules for equivalent inputs. `ProductionStateTaxService:16–80` registers 12 individual adapters and the shared affirmative-zero worker for eight other jurisdictions. `requireRetirement` checks profile coverage, then the actual adapter checks trial facts. General availability never overrides a missing classification.

| Jurisdictions | Required controls |
|---|---|
| AK, FL, NV, NH, SD, TN, TX, WY | Affirmative zero, actual method, year and residence. Mirror three Florida annuity profiles across eight only with T05 and NIIT prerequisites. No substitution of state Off. |
| MI, IL, AZ, NC, VA | Preserve Michigan original eligibility, age and receipt timing, unverified successor deduction exclusion and pension decisions. Check IL subtractions, AZ adjustments, NC taxable source/basis, VA age and phaseout. |
| PA, IA | Preserve missing young distribution basis/qualification, pension and conditional-source safeguards. Do not infer relief from federal classification or a pension label. |
| KY, GA, OK, MS, AL | Preserve recipient exclusions, source-sensitive trials and mixed-product limits. AL requires original DB/DC facts when outcomes differ. `AlabamaFederalLiabilityDeduction:23–47` uses a separate worksheet including evidenced NIIT once. Check both eligible deduction and cash tax. |

Use [A](STATE-RESTORE-2A-GROUP-A-IMPLEMENTATION-REPORT.md) for 19 new singles and [B](STATE-RESTORE-2A-GROUP-B-IMPLEMENTATION-REPORT.md) for the eight-state shared-zero family. Preserve [C-A](STATE-RESTORE-2A-GROUP-C-A-ADMISSION-MATRIX.md) 79/100 calculations including the seven jurisdictions refusing expanded and SEP profiles, [C-B](STATE-RESTORE-2A-GROUP-C-B-ADMISSION-MATRIX.md) young versus later distributions, [C-C](STATE-RESTORE-2A-GROUP-C-C-ADMISSION-MATRIX.md) 87/100 pension/principal/Brokerage, [C-D1](STATE-RESTORE-2A-GROUP-C-D1-ADMISSION-MATRIX.md) 80 schedule controls and [C-D2](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md) with [228/240](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md) and its [qualification investigation](STATE-RESTORE-2A-GROUP-C-D2-PENSION-QUALIFICATION-INVESTIGATION.md). [D](STATE-RESTORE-2A-GROUP-D-ADMISSION-MATRIX.md) 88/100 protects T05 only. These are prior T05 controls, never predicted T06 success rates. Annual 22 follows the [C-D2 evidence review](STATE-RESTORE-2A-GROUP-C-D2-EVIDENCE-ARCHITECTURE-ASSESSMENT.md).

Historical and supplemental controls outside the primary set must be reported separately. Evaluate matching support and explain any additional calculated shapes before certification. Do not admit by fixture ID or convert historical breadth into an unlimited state permission. Arkansas remains outside the registry. Keep its annual proof, low-income, Regular Tax Only, funding and historical routes untouched.

**Historical coverage outside the primary register.** Of the 188 ordinary non-MI legacy successes, 152 are eight profiles repeated in 19 states (single, singleRmd, singleConvert, couple, singleHigh, singleRmdHigh, singleSS, singleRmdSS). Another 17 are no-exposure life-principal cases, 16 are positiveClean, two are annuity and one is arizona. The 19 plain singles are in the proposal. Equivalent single-IRA high-spend and RMD variants can share the ordinary gate where the facts qualify. Compare remaining shapes by actual source eligibility, T05 state coverage and T02/T04 scope. A larger legacy-only annuity or other unmatched household expansion needs separate evidence. Existing legacy successes remain protected. Earlier independent refusal history outside these records is unknown.

## 12. Alternatives

Estimated production component counts refer to affected classes, overlapping across steps. They are planning ranges. No runtime forecast or performance measurement was made.

| Option | Expected primary effect and Michigan | Production and evidence | Risk, verification and maintenance |
|---|---|---|---|
| **A. Coordinated shared increment** | +69 to 96, MI +47 to 74. Includes mixed schedules and expanded employer succession. | About 12–16 classes. One integrated strict/bounded selection, state-enabled binding, V4 scope, validation and disclosure. | Highest simultaneous exposure, lowest repeated work. Order internal tests and run one comparison. One owner scope decision plus acceptance criteria. Recommended. |
| **B. Two dependency increments** | Strict +51 to 78, MI +32 to 59. Bounded +18 to 96, MI +15 to 74. | About 9–13 then 6–10 overlapping classes. Same final contracts. | Easier isolation if bounded funding or decoder stability fails. Two approval/checkpoint cycles if released separately. Repeated UI, replay and acceptance work. First release lacks joint Brokerage mixes and positive controls. |
| **C. Profile releases** | Earlier A +19 to 46, B +3 to 49, C +25 to 74, E +22 to 96 if all proven. MI stays 27 through A/B, then 52 and 74. | Roughly 4–10 classes per release, same shared surface overall. B already needs most bounded and pension work. | Smaller admission deltas, high repeated evidence work and risk of diverging selectors. Multiple approvals/comparisons, slower personal readiness. Reserve isolation for a demonstrated unique failure. |

All three reuse existing financial math, require the same eventual V4 safeguards and leave the same 27 holds. A and B can have identical runtime if they converge on the same implementation. C risks repeated eligibility checks or duplicated decisions. For future Monte Carlo, bind immutable scope once per run. Annual classification and funding/Medicare retries incur real work, especially inside bracket fill. Never run full T02/T04 projections as live eligibility checks. Measure only in the planned performance phase. No evidence favors a fourth architecture.

## 13. Recommended implementation scope

1. Lock diagnostic, raw-mode, annual and financial controls before edits. Require equivalent T02 and T04 support by facts. Confirm all 18 residence analogs and indMI. Check the 104 historical MI cases across absent, Basic and Advanced. Preserve current successful variants, including the 27 controls. Eliminate raw-mode restrictions for supported explicit profiles without changing historical mode semantics.
2. Align configuration, forecast, setup and frozen execution. Select the existing Detailed profile and independent NIIT scope separately. Bind verified strict rules and eligible pensions. Exercise SEP, direct and scheduled succession and V4 evidence internally.
3. Bind bounded rules and original accounts with state enabled. Verify state, conversion trials, Medicare retries, exclusions, disclosures and final debits. Never route through a parallel calculator. Preserve the existing federal and estimator bindings and unrelated refusal diagnostics.
4. Verify capture, negative decoding, historical replay, desktop and cross-jurisdiction controls. Reconcile one permanent comparison. Split only if a specific incompatibility prevents proof. Any additional shared financial change or materially narrower release requires owner review.

## 14. Proposed admissions

The [transition CSV](STATE-RESTORE-2B-PROPOSED-ADMISSION-TRANSITIONS.csv) is the exact proposed register delta. The plan restores the eligible A, B, C and E groups together. The prior D group supplies refusal controls. These are evidence groupings only.

| Prior group | Strict | Bounded | Total |
|---|---:|---:|---:|
| A ordinary IRA | 19 | 0 | 19 |
| B shared-zero annuity | 0 | 3 | 3 |
| C1 reported and expanded | 2 | 2 | 4 |
| C2 SEP, C3 younger pair, C4 RMD | 6 | 0 | 6 |
| C5 pension, C6 principal and Brokerage | 4 | 1 | 5 |
| C7 stop, C8 original Roth schedules | 6 | 0 | 6 |
| C9 mixed schedules | 0 | 4 | 4 |
| E1 pensions, E2 growth and Brokerage | 14 | 8 | 22 |
| **Total** | **51** | **18** | **69** |

If verified, 78 strict and 18 bounded T06 calculations would include 94 computed zeros and two positives. With all other attempts unchanged, the comparison would yield 1,925 calculations and 1,170 expected refusals across 3,095. These are reconciliation expectations only. No proposal is an implementation permission.

**CSV reading guide.** `ScenarioID` and `InputSHA256` bind the synthetic primary. `FundingEvidence` names the actual calculated route used for annual amounts and payer summaries. For refused T06 this is T05 when available. With neither Detailed result, there is no observed Detailed debit. Zero annual withdrawal can coexist with positive tax funded from income. Opening RMD data uses zero-based account positions. Monthly amounts, scheduled terms, filing, return and ownership come from the register, capability facts and fixture builders. NIIT numbers in comparison cells summarize distinct annual amounts. Evidence hashes are from the named permanent counterpart or identified analog. Supplemental probe hash columns are blank. `PriorAuditGroup` and transition `Group` refer to STATE-RESTORE-1. `PrimaryCode` uses section 4. Java references give class and line ranges.

## 15. Retained refusals and limitations

Retain 26 Michigan cases and AR-single. The 13 primary E rows plus two overlapping G rows require income classification beyond the approved pension rule. Keep qualified personal life principal distinct. Preserve all eight unversioned requests, the missing election and old cohort. Preserve `singleSurplusGrow` and the two Michigan annuities. These were refusals in the certified primary evidence. Previous equivalent successes outside recorded controls are unknown. No previously working calculation is proposed for removal.

Ordinary spending, healthcare, Medicare and tax funding assume authorized owner access irrespective of age or employer restrictions. Actual distribution rights and early penalties are outside the model. Preserve conversion, rollover and succession eligibility separately. Keep excluded taxable gains, unclassified interest and economic growth limitations visible. Existing estate and cash treatment continues. No universal household, bracket-fill, inherited-product or analyzer certification follows from primary coverage.


## 16. Proportionate verification plan

**Future tests only.** Start with targeted JUnit methods using the project JDK 25, IntelliJ Maven and repository-local `.codex-m2/repository`. Reuse certified T05 numerical controls and T02/T04 classification rather than regenerating their baselines. Keep unique assertions when combining selectors.

| Gate | Tests and pass criteria |
|---|---|
| Source and formula | Extend `NetInvestmentIncomeTaxCalculatorTest`, `PensionNiitPolicyTest`, `PensionNiitTest`, `BoundedNiitSourceTest` and `RunNiitPricingTest`. Check below, at and just above frozen thresholds with rounding, MAGI-excess versus investment-income limits, zero NII above threshold, recognized interest at calculator level, pension plus annuity, duplicate/missing/year/recipient errors, unsupported contracts, unsupported taxable conditional, dividends and gains. |
| End-to-end pricing | Extend `SharedDetailedStateTest`, `OrdinaryDetailedTaxTest`, `BoundedNiitProjectionTest` and `DetailedRetirementTest`. Assert taxable Social Security, actual RMD and conversion, taxable trial funding, both withdrawal orders, gross versus taxable amounts, nonnegative residual, spent and retained cash, joint receipt authority, annual exclusions, shortage and unchanged original accounts. Test small liquid balances that force additional deferred funding, crossing the NIIT threshold and an IRMAA tier. Require the same eligible behavior in T02 and T04. |
| Succession and conversion | Reuse `DetailedRetirementHistoryTest` and `RothConversionBracketFillCalculatorTest`. Mirror deaths, elections, distribution age and actual RBD boundaries, partial first year, prepaid RMD, prior closing balance, original Roth transfer, actual employer transfer, missing consent, same-owner capacity, Beneficiary exclusion, stop/skip/continue, V1 fixed and eligible 12/22/24 fill. Compare zero trial, actual trial portfolio, final taxable income, final conversion, funding and `MedicareSettlementTest` retries. Test high requested amount with insufficient capacity. |
| State independence | Cross six options, absent/Basic/Advanced and both application preferences on representative controls and all newly shared profiles. Keep independent outcomes invariant to licensing and preference. Verify review versus refusal, actual jurisdiction, calculated-zero versus Off, active owner, receipt classification and detailed rule provenance. Use existing twenty-state parameter sets for affected profiles, including PA/IA refusals, classified and unknown AL pension cases, KY/GA/OK attribution, MS restrictions and IL subtractions. |
| Combined positive tax | Use the two FL positive and one below-threshold cases. Separately check a B2-G `positiveClean` state accepting the commercial annuity, such as AL, against same-fact T05 and T02/T04 eligibility. Preserve its strict legacy control. For positive state plus NIIT feedback exercise existing supported adapter and combined pricing tests if fresh eligibility fails. No new independent profile is implied. A component test cannot certify an unavailable desktop combination. |
| Evidence | Extend `DetailedRetirementEvidenceTest`, `AnalysisSnapshotCodecTest`, `BoundedNiitHistoryTest`, `LegacyDetailedStateHistoryFixtureTest` and `TaxConfigurationWorkspaceTest`. Corrupt rules, scope, individual flags, stamp, jurisdiction, pension, payer, annual amount, transfer link and NIIT count individually. Fail closed, including modeled zero, NIIT Off, legacy and unrelated schema negatives. Exercise accepted controller publication, cancellation, stale results, analyzer association and no plan mutation. |
| Real persistence and output | For each changed evidence combination use production Save, Save As, Close/Open, historical replay, both Swap directions and re-open. Compare inputs, annual graph, totals, ledger, method, limitation text and Results View PDF and Save PDF. Cover 1 strict/SEP/bounded, 8 strict/bounded, 9 strict and 22 strict/bounded including both transfer families. Reopen existing accepted T05/T06 and federal/Estimator examples after live settings change. |

**Numerical anchors from the retained streams.** These are existing observations used to test the prediction. Keep full precision for assertions.

- `I02-FL-positive` and `I04-FL-positive` show 14,400 gross, 5,760 taxable, 294,240 conversion, 300,000 MAGI, 218.88 NIIT, 49,686.88 federal tax and 10,639.20 Medicare. Brokerage pays 16,239.20 for cash flow and 49,686.88 for taxes. T05 federal tax is 49,468. The pension variant has 336,000 MAGI and the same NIIT. Below-threshold MAGI 5,760 yields a receipt for zero. Confirm the actual T06 state remains calculated zero.
- `I05-MI-singleRmdConvertBroker` in 2027 has RMD 18,867.92, conversion 25,000, Brokerage spending 13,566.88 and Brokerage funding 3,084.1504. `I05-MI-couplePrimaryDiesRmdConvertSched` in 2035 funds tax from the spouse IRA after conversion. Test additional deferred funding explicitly. C9 surplus cases alone cannot prove tax draws.
- `I05-MI-all18Owner` opens 2040 with 72,000 RMD, 4,280 federal tax and 2,558.50 MI tax. In the C9 two-pension Owner and mirrored Beneficiary controls, 2036 Medicare differs at 3,583.20 and 5,319.60. Check recipients, funding and final AGI separately by election.

**Owner Windows acceptance.** Use fresh synthetic copies with explicit Detailed plus NIIT. Apply, save and recalculate in Results. Check each display against the automated annual observations.

1. MI `indMI`. Verify unknown pension disclosure, taxable income source, zero NIIT, Checking tax funding and 259.25 first-year Michigan tax. Toggle NIIT Off and back.
2. MI `couplePrimaryDiesFullNoBenefitSchedOwner` and `coupleSpouseDiesFullNoBenefitSchedBen`. Check both benefits, survivor pension, RMD, conversion, retained cash and Medicare across death. Save As, reopen, Swap both ways and inspect both PDFs.
3. MI `all18Owner/Ben` and a mirrored supplemental household. Check employer and Roth transfers, ownership, joint cash, RMD ledger and scope flags. Confirm unavailable successor deduction where applicable.
4. MI `singleRmdConvertBroker` and `singleRetainGrow`. Confirm Brokerage debits, omitted gains, growth flags and no duplicated retained credit. Include a qualifying scheduled bracket-fill variant and a stopped conversion in automated coverage.
5. MI `couplePrimaryDiesFullSchedOwner` and `positiveClean`. Verify explanatory refusal, retained prior result and recovery with eligible inputs. Check PA or IA qualification and AL unknown versus classified pension separately.
6. FL `positivePension` and `positiveBelow`. Verify positive versus computed-zero NIIT, affirmative state zero, annuity recovery, pension disclosure, ledger, reopen and both PDF actions. Never use a Michigan zero as proof of positive pricing.

**Comparison checkpoint.** Run one `TaxCompatibilityTest.reproduceRegisterAndObserveAcceptedHistory` after targeted proof. Predeclare transition IDs, inputs and expected stream changes. Reconcile all 3,095 attempts, policy, capability, annual, ledger and replay data. Require unchanged inputs, 69 intended primary transitions, no lost successes and no unexplained differences. Reverse the delta in scratch and recover the three Group D hashes. Explain any changed preview classification separately before acceptance. Check all 292 ordinary historical references with existing comparisons and material independent alternatives, especially raw-mode and scope differences. Preserve controlled Arkansas history separately. Run earlier broad regression only for evidence of a shared solver, authority or historical regression. Keep consolidated bounded regression at STATE-RESTORE-4.

## 17. Owner decisions and sequencing

The two approval questions at the end cover implementation scope and its verification boundary. Pension and unknown-basis assumptions, spousal access, state separation and restoration order are already directed. No new assumption is requested.

Preserve **STATE-RESTORE-2B → STATE-RESTORE-3A** (Arkansas execution architecture review) **→ STATE-RESTORE-3B** (separately approved implementation) **→ STATE-RESTORE-4 → B3B → ANALYZER-CORE → SS-RESTORE → MC-RESTORE → MC-PERF-BASELINE → LEGACY-CLEANUP-A/B/C → MC-PERF-OPTIMIZATION → PRE-BASIS → BASIS → INVEST-INCOME & NIIT-COMPLETE**. No sequence change is recommended. Reusing one pricing context reduces later analyzer integration work without starting it.

## 18. Uncertainties and stop conditions

All 123 primary scenarios are accounted for. The 69 proposed results are estimates. Joint execution with Detailed pricing, full V4 recapture and existing-history stability still require implementation proof. The 18 analogs need direct paired checks. The scope of supplemental admissions outside the register is unmeasured. Test representative practical households explicitly. A successful legacy or simpler calculation cannot certify a new mixed household. Stop for review if any approval would require new investment recognition, different pricing semantics, bypassed state qualification, broader schedule authority, changed historical meaning or an additional permanent transition.

### Appendix A. Targeted diagnostic record

**Question.** Does the additional MI Checking plus unknown-origin pension scenario actually calculate with explicit T02 and T04? No such primary exists. The options-only refusal in `IndependentTaxProjectionTest:544–550` exercises a different authority. `CompatibilityFixtures.create` and `TaxCompatibilityTest.Session.observe` were invoked only for the two missing counterparts. The isolated archive used certified source and resources with the required government-rule line endings, repository-local dependency jars and no existing compiled project classes. No Maven suite, full test method, UI session, permanent stream generation or implementation experiment ran.

**Result.** JDK 25 compilation and execution exited 0 with compiler notes only. Both 2026 and 2027 calculated with 12,000 AGI and MAGI, 0 federal tax and a strict NIIT receipt of 0. T02 V4/16 had state off and no tax draw. T04 V4/21 had 510 of estimator tax and Checking funding in each year. Both produced ledger and restored-projection digests. This observation establishes the missing prerequisite only. T05's Michigan liability remains the separate oracle.

Exact PowerShell invocation from repository root, including the temporary adapter. The occupied-directory check prevents accidental reuse.

```powershell
$ErrorActionPreference='Stop'
$d='target/state2b-1fc9de9a'
if (Test-Path $d) {throw 'Occupied'}
New-Item -ItemType Directory -Path $d | Out-Null
git -c core.autocrlf=false archive --format=tar -o "$d/src.tar" 1fc9de9a2bea8622be7b067dd5a2d2341a993bb5 src
tar -xf "$d/src.tar" -C $d
$gov="$d/src/main/resources/rules/government-rules-2026.json"
[IO.File]::WriteAllText($gov,([IO.File]::ReadAllText($gov) -replace "\r?\n","`r`n"))
if ((Get-FileHash $gov).Hash -ne 'ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2') {throw 'Rule mismatch'}
$xml=[xml](Get-Content -Raw target/surefire-reports/TEST-com.daviddunn.retirementplanner.ui.controller.TaxCompatibilityTest.xml)
$cp=(($xml.testsuite.properties.property | Where-Object name -eq 'java.class.path').value.Split(';') | Where-Object { $_.StartsWith("$PWD\.codex-m2\repository\") -and $_.EndsWith('.jar') }) -join ';'
Set-Location $d
@'
package com.daviddunn.retirementplanner.ui.controller;
import java.nio.file.*;
class Check {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createDirectory(Path.of("check"));
        var fixtures=new CompatibilityFixtures(dir);
        try (var session=new TaxCompatibilityTest.Session(dir,false)) {
            for(String id:args){
                var observed=session.observe(id,fixtures.create(id));
                System.out.println(observed);
            }
        }
    }
}
'@ | Set-Content Check.java -Encoding ascii
javac -proc:none -encoding UTF-8 -cp "$cp" -sourcepath "src/main/java;src/test/java" -d bin Check.java
if ($LASTEXITCODE -eq 0) {java "-Duser.home=$PWD" "-Djava.io.tmpdir=$PWD" -cp "bin;src/main/resources;src/test/resources;$cp" com.daviddunn.retirementplanner.ui.controller.Check I02-MI-indMI I04-MI-indMI}
```

### Appendix B. Protected local artifacts

`git status --porcelain=v1 -uall` and `Get-FileHash -Algorithm SHA256 -LiteralPath` captured each pre-existing change below. Entry and conclusion checks compare status, path and bytes. The diagnostic archive, compilation and scratch settings are isolated in ignored `target/state2b-1fc9de9a`. The three deliverables are the only additions to Git status. All 41 protected status, path and SHA-256 entries matched at conclusion.

```text
 M docs/STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesRmdBen.json 3FE727A1BC286C728CF604DEACFEA3FF06C3EE0CB0B5826AA95BCCADD3775072
 M docs/STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesRmd.json 9062E36908387C09385F9FF22FFF7A76CA784CFEA3CA94753F2B174FB88AE819
 M docs/STATE-RESTORE-2A-samples/I05null-MI-reportedOwner.json 6462F6B9BE269789635302139FEACE9C3A1505A4B8345737392030BC93C6C41D
?? .~lock.ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv# 3FF48616072C6A4EF435280404F7CFF3BA3C4E13D2A9D5CE390A2EBDAD16AFC2
?? PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md B4889E9D5BA79A38A66D3DEFA92E342DAA4F140EDE785E017876B4D9B3335A90
?? PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md FD328BE6DA131758EB7E9484B0EE7CC3A39DBBD53DAC5B4B974AD319CBE9FFAC
?? PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md C2B18203A59F7CEF14B620E235311B0F31F7CC5A4E9EB03D62530263D9408F2E
?? PHASE-ALEDRIX-RESTORE-R4A-ADVANCED-IRA-SPOUSAL-SUCCESSION.md 48A33BF2306EC523C8ACC97C2700F4B123AC4A1E959A44A03344E23AD84BE1AF
?? PHASE-ALEDRIX-RESTORE-R4A-R1-ADVANCED-IRA-ZERO-NIIT.md BED685179CE2B5ED5430FF0950FB466FB4A883A5416126558FC4198A98551F15
?? PHASE-ALEDRIX-RESTORE-R4A-R2-FROZEN-RULE-ADVANCED-SUCCESSION.md FED063F400D0F663FF4D2DBE93224D9CE6648D752A964736A39BD9B4B4092C14
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md 3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md 4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md 1B610EC62BD28C9C6A8E736E008212B642D64669EB71D024611C933DB2BB5CD0
?? PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md 31BE55396EC615524F5DA5D70D1ABCD531CA26DD80296D17A560820A1B0DA754
?? PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md E725A36575C781849A9CFB08F9532CA41FD5DD78152965E683DB3D2B98E59A24
?? PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md FB75512DC1A38D42812776A3712E0CDED32851BBA0281169E000E6CF7741886B
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md D04F8BA4F7ACCBE316B526B078F78F2E61A111827BBD7D6E86746950D7CB4B58
?? PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md 15782E3DCB407EC205CCACBE89F3D5F83BAC5EE75248B4F3E30193E904DFEF94
?? PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md 3A5D8CB0BB78C30FD4FE790879E0B07AC015023629464851E20BC9BF0502C0E7
?? PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md B26CFA87BEBC659889D3D7FE0F24CEF435D888DC55C4A5CB0F878348B2B11873
?? PHASE-STATE-EST-B5C4D-B1-LEGACY-ADVANCED-CAPABILITY-AND-ROUTING-AUDIT.md 4055222142C02B7847BA08E9DC05B0D46D66FD72451F47FCE2E9029C7F3FA051
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/1ea8d350-8a84-4ffe-8bda-9a69ebca07fe/.binding 0F21960CB3676EDE4B6AC913A4CFB0D202071A5F89EDA85031F3336F09939C29
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/1ea8d350-8a84-4ffe-8bda-9a69ebca07fe/339e8496-fe8c-4240-9a6b-fbbf9799a975.json.gz 63F39B8000E1A78A361A6F8328A465AF5B7B55B8A4C955A83984DFB8986008C6
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/d6f5f905-3de4-491a-a80e-fa89e37e1afb/.binding 03088874AB997C53AC3F7DC9A0BA26FF8B38EAEC0902BA19DB88B05BE44C57DF
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/d6f5f905-3de4-491a-a80e-fa89e37e1afb/2f836ba1-2fbf-426b-b629-6a58e4954ea5.json.gz F26280651BBA2A239569F4A0BDEBCA0F629F338DF8D9E6B1F14011172F445497
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/e18e5d79-df81-4f33-ae62-5e0432026f6a/.binding 439B137764853A1CB8D2DA60D2386AE8320A759BB98145D8882386A91A3D95A5
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/e18e5d79-df81-4f33-ae62-5e0432026f6a/76a770e4-d941-47f2-98a2-ca47b3e93481.json.gz BCCE138BF3F2CF4477DA1DB34A0CE6679316839574C838E52E68F2738B5F50F8
?? docs/STATE-RESTORE-2A-samples/.retirement-planner-projections/e18e5d79-df81-4f33-ae62-5e0432026f6a/eaba8982-0127-42a2-af82-79a52d3c86ce.json.gz 45B4B5028FAC2E3DC6F4A58A2174DAE2844C7264216C35584207AFE951935507
?? docs/STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesRmdBen.json.bak C45B9C7899DAE41AA2AB9E9294293E9998886A1709D29EB421418CE8B03E651B
?? docs/STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesRmdBen.json.bak.rp-owner 673646FCC85C6C760A78C41CCDEFABBB9B1617E73BF76BA1370644783F3CC0F9
?? docs/STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesRmdBen.json.rp-lock E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855
?? docs/STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesRmd.json.bak 9CAA5366E42CEAC1908B130C81EA94AEFD5AFF275BDCC3BF3088B5B76774062C
?? docs/STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesRmd.json.bak.rp-owner E219DA9E8392A49A88F0BB6D55A3D4172A555E7F98BE39CC9383E294323B127B
?? docs/STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesRmd.json.rp-lock E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855
?? docs/STATE-RESTORE-2A-samples/I05null-MI-reportedOwner.json.bak 6462F6B9BE269789635302139FEACE9C3A1505A4B8345737392030BC93C6C41D
?? docs/STATE-RESTORE-2A-samples/I05null-MI-reportedOwner.json.bak.rp-owner F5C5725C6D11BF56962B2A15B6CDF79DF54E7DF5EDB33CCBD188E02432843F68
?? docs/STATE-RESTORE-2A-samples/I05null-MI-reportedOwner.json.rp-lock E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855
?? docs/b5b2e-staged-controller-tests.patch F95AFEEEDC9698DA0B48FDC43680B80EA697BA874DD83678D3161B3876F84A6F
?? docs/b5b2f-async-candidate.patch 554655C3B643AB38E7130F2DCC8B0097442B67CB9F58A76D81E7F4321BBF54CE
?? docs/b5b2g-publication-candidate.patch 2AB3C6B67301CBA1EC1AC7A1852CAA7E4AF17EEA5979C936D5F6DEF872BA2105
```

## Decisions for the owner

1. **Authorize one shared implementation of the 69 listed transitions and financially equivalent inputs?** Choose coordinated A, strict then bounded B, or separately isolated C. Recommend A. It gives the mixed Michigan controls in one pass, targets 96/123 and keeps one solver. Apply the directed pension assumption and limited investment policy only to proven profiles. Keep the 27 holds, state safeguards and later modeling phases. Require equivalent T02/T04 support and report material supplemental coverage before certification.
2. **Authorize the existing V4 forms and the proposed verification boundary for that scope?** Choose policy-aware validation and disclosure with one final comparison, or split verification and withhold affected cases pending separate proof. Recommend the first. It preserves financial definitions, avoids migration and permits all 69 candidates to be tested, including 18 bounded and 11 SEP/22 validation cases with overlap. Require exact historical replay, meaningful financial controls and native acceptance before certification. If existing evidence proves insufficient, stop for separate review. No new authority, broader financial policy, analyzer work or Git checkpoint is included.
