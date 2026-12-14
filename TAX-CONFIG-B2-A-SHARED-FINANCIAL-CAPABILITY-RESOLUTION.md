# TAX-CONFIG-B2-A — Shared financial capability resolution

## Executive summary

B2-A is implemented and verified alongside the certified dispatch. No production entry point calls the new decision. All 1,495 accepted families matched. The comparison also identified 803 matching refusal boundaries, four matching independent refusals with non-equivalent legacy behavior and 73 cases in which an earlier guard intervened. There were zero unexplained mismatches. Both B1 outputs are byte-identical to the certified outputs.

This is an internal capability checkpoint. It does not certify universal eligibility, sufficiency of funds, independent desktop activation or a migration. No existing production file, formula, admission outcome, authority, schema, UI, licensing, analyzer or historical reader changed. No B2-B work, staging or publication occurred.

## Starting state and preservation

On 14 December 2026 the branch was `main`. HEAD, main, origin/main and the result of `git ls-remote origin refs/heads/main` all matched the B1 commit below. Local `git show-ref -d --tags` and the corresponding remote annotated and peeled refs agreed.

| Tag | Annotated object | Peeled commit |
| --- | --- | --- |
| aledrix-tax-config-b1-certified | 7d80e0a0a28b0c3ba3c8327ef3fd4321745370ec | 62cb0639e1f4b1ff21611ce3e1ef5cc4d7b05752 |
| aledrix-tax-config-a-audit-complete | d4e1a6021f13f37e48059c151410b900eca067f3 | e577c89180812a19f4194a51ec89d05d72785a6a |
| aledrix-restore-r4e-certified | 2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47 | a7a9c8013e68b191ed2650701b9b8148357f4421 |

The index was empty of changes. Only AGENTS.md was modified, with 21 untracked owner files. The entry manifest below was rechecked byte-for-byte. No override was present. The working copy's risk-based policy was recognized before implementation. Source, tests, fixture register, expectations and pom matched the B1 tree. Its certification closure and both pre-existing JSONL hashes corroborated the baseline. No extra baseline execution or isolated reproduction was needed.

Rule SHA-256 values agreed in source and the Maven runtime copies. No resource, Git configuration or attributes changed.

| Resource | SHA-256 |
| --- | --- |
| government-rules-2026.json (CRLF) | ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2 |
| niit-2013-v1.json (LF) | 3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c |
| rmd-single-life-v1.txt (LF) | 292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94 |

## Investigation and implementation

Reviewed AGENTS.md, the [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [roadmap](docs/Roadmap.md), [mode audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), [inventory](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv), [migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md), [B1 verification](TAX-CONFIG-B1-CANONICAL-FINANCIAL-POLICY-RESOLUTION-AND-COMPATIBILITY-CHARACTERIZATION.md), [compatibility guide](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md), [register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv), [admission audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) and [R4E-D](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md). The source trace confirmed three responsibilities.

| Responsibility or predicate | Existing production path and reuse |
| --- | --- |
| Policy and legacy compatibility | TaxPolicyResolution.fresh uses IndependentPlanTaxPolicy, TaxCalculationOptions and LegacyTaxPolicyCompatibility. Explicit independent options win. Raw mode survives as provenance. Missing mode keeps ambiguous intent, even where FinancialCalculationPolicy infers guarded NIIT for an annuity. Missing applicable preference leaves selection unresolved. FIFTY_STATES retains wire token 50_STATES. |
| Execution selection | ApplicationController checks restored/independent ownership, then the enabled explicit Basic estimator, then controlled Arkansas. Synchronous getCurrentProjection distinguishes federal-only from detailed state. Federal selection checks bounded NIIT before designated Roth, then the qualifying SEP/SIMPLE, employer or IRA profile, otherwise ordinary. An ordinary pretax employer account alone need not select frozen execution. |
| Financial eligibility | FederalRetirementDecision, EffectiveHouseholdDeathView, SpousalIraRmdPolicy and SpousalInheritanceAdmission check actual exposure, chronology, elections, opening obligations, cohorts, RBD and RMD evidence. An inventory of deceased accounts alone cannot establish exposure. The Florida route failure map describes compatibility, never a national veto. |
| Integration and source qualification | FederalRetirementIntegration checks ordinary and frozen succession, conditional sources and conversion restrictions. RothEmployerSuccession checks receiving IRA and rollover linkage. NonqualifiedAnnuityAdmission and ConditionalBenefitAdmission supply existing bounded, strict, principal and jurisdiction checks. |
| State requirements | IndependentPlanTaxPolicy.requireSupported, estimator readiness, StateTaxJurisdiction.productionAdmitted, usesNoGeneralIndividualIncomeTaxModel and ProjectionEngine.selectsArkansas distinguish supported entries. An unavailable detailed calculator has no substitute. |
| Temporary restrictions | Private controller estimator checks, IndependentTaxProjection.executeFrozen and requireCapability, engine validation and state-specific worker checks remain in place. Copying these would create another admission matrix. The harness retains their exact diagnostics. |
| Settlement and history | ProjectionExecutionResult.InsufficientFunds identifies actual shortfalls. Annual source attribution, withdrawal reconciliation, NIIT receipts, complete capture and replay determine accepted evidence. Historical authority selection stays in CompleteProjectionSnapshot and the existing retained annual contracts. |

On detailed ordinary execution the controller also orders federal Traditional integration, Roth succession, combined families, original rollover, versioned scheduling, post-RBD owner/401(k), death-year and applied spousal handling before normal fallback. This inner dispatch remains worker-owned. The estimator worker binds reviewed assumptions. Independent frozen inputs select estimator, federal or Michigan pricing. The controlled paths retain existing cancellation, revision, stale-result and publication guards.

### Files and contract

All Java paths below are relative to `src/main/java/com/daviddunn/retirementplanner/` for production or `src/test/java/com/daviddunn/retirementplanner/` for tests.

| Change | Responsibility |
| --- | --- |
| Added app/projection/FinancialCapabilityResolution.java | Inputs.capture and resolve reuse canonical freeze, restoreInputs and executionPlan. assess composes B1 policy, scenario facts, state, NIIT, entry and known boundaries. requiredEvidence identifies the kind of proof a worker would need. This is the missing shared fresh decision for future controller and analyzer use. |
| Added domain/projection/FederalRetirementCapability.java | inspect, select and checkSuccession compose existing domain predicates, including package-local validators. They isolate the federal profile choice now embedded in the controller. The existing frozen engine factory supplies rules for queries only. No worker runs and no mode is manufactured. |
| Added ui/controller/FinancialCapabilityResolutionTest.java | Focused policy, household, retirement, evidence, immutability, preference and publication checks. |
| Added ui/controller/CapabilityComparison.java | Compares each decision with a subsequent real observation, verifies receipts and writes a separate sorted-key stream. |
| Modified ui/controller/TaxCompatibilityTest.java | Invokes the observer around the existing session, verifies population and adds a policy hash assertion. Original financial assertions, CompatibilityFixtures, CompatibilityLedger and TaxPolicyResolutionTest are unchanged. |
| Added this root report | TAX-CONFIG-B2-A-SHARED-FINANCIAL-CAPABILITY-RESOLUTION.md |

Capture a coherent plan revision before work begins. Inputs holds the canonical financial document, immutable estimator assumptions omitted by that document, and the applicable Boolean preference. Resolution reconstructs only a private evaluation graph. The result contains immutable observations and copied collections. The plan digest binds omitted detail such as amounts and terms. It alone cannot key the decision because review and preference are separate. Bundled validated rules identify the available deterministic context. No arbitrary rule override, mutable settings, result role or analyzer path is read. A cohort without an available age remains unknown.

The candidate describes the outer entry and, for federal OFF-state execution, its inner profile. The state field describes the jurisdiction path even if independent support fails. A configuration refusal or unresolved preference cannot confer execution support. A pending execution boundary means remaining admission, available balances, settlement and evidence are unverified. Source and retirement restrictions identify known gates without promising which worker diagnostic occurs first. The owner-accessible flag records a need, not proof of an applied stamp. No version, schema, annual liability or accepted authority is assigned prospectively.

The existing policy, predicates, pricing and historical validation were reusable. The missing composition is now shared. Private worker admission and analyzer context need later integration. The only transitional overlap is the small outer selection and federal precedence needed to compare with the untouched controller. The domain profile and evidence enums describe current capabilities only. They are neither selectable nor persisted. No alternative financial calculation, complete dispatch tree or eligibility table was added.

## Comparison results

Every row below counts distinct inputs unless stated otherwise. There were 3,051 original identities plus 12 controls and 32 additional alias attempts, giving 3,063 distinct and 3,095 attempts. All entries matched. Frozen decisions precede Session.observe. The comparison checks the actual entry, accepted profile, stamp, retirement status when applicable and NIIT presence and bounded exclusions across years. Existing B1 assertions independently protect the register, annual schemas, diagnostics, ledger, inputs, reporting and replay. No observed output feeds resolution.

| Classification | Count | Interpretation |
| --- | ---: | --- |
| EXACT_FAMILY | 1,495 | Accepted family and applicable receipt checks matched. Success was observed only after execution. |
| EXACT_BOUNDARY | 803 | Same known guard or review boundary. |
| NON_EQUIVALENT_T02 | 4 | Same predicted independent refusal, counted separately to expose the legacy difference. |
| EARLIER_GUARD | 73 | Source gate identified, but 42 succession, 19 independent Michigan Brokerage, six scheduling and six expanded-account guards intervened. Both reasons are retained. |
| WORKER_RESTRICTION | 304 | Private or worker-only checks. Estimator rejected 150 married, 89 inventory/ownership, 29 conversion and six conditional cases. There were 19 Michigan Brokerage, eight independent raw-profile and three Michigan filing-status refusals. |
| POST_SELECTION_REFUSAL | 344 | Actual worker checks comprised 237 succession, 31 expanded-account, 31 strict growth, six scheduling, 12 estimator funding-proof, 13 state qualification and 14 controlled Arkansas refusals. |
| FUNDING_SHORTFALL | 32 | Structured funding failures preserved within B1's refusal total. No unsupported configuration inferred. |
| EXECUTION_ERROR | 8 | Existing IRMAA lookup errors. No accepted evidence. |
| Unexplained mismatch or separate post-execution evidence refusal | 0 | No hidden unknown category. |

Thus 2,298 ordinary exact comparisons plus four explicitly paired matching refusals make 2,302. The remaining 761 require the specific precedence, admission, annual, funding or error evidence above. There were zero missing preferences in the register. Missing context is tested separately. Of 880 prospective restrictions, 149 were configuration, six review, 29 jurisdiction, 223 retirement and 473 source. The 2,183 pending candidates yielded 1,495 successes, 680 refusals and eight errors. The detailed first refusal is in each row's msg or funding, with stage and exception where supplied. No refusal is assigned an unobserved inner worker as an accepted family.

### Configuration and provenance

| Requested pair across all origins | Inputs | Calculated | Refused | Errors | Independent calculated / inputs |
| --- | ---: | ---: | ---: | ---: | ---: |
| T01 OFF / OFF | 671 | 540 | 128 | 3 | 85 / 103 |
| T02 OFF / ON | 673 | 386 | 284 | 3 | 28 / 107 |
| T03 ESTIMATOR / OFF | 385 | 91 | 292 | 2 | 17 / 107 |
| T04 ESTIMATOR / ON | 103 | 0 | 103 | 0 | 0 / 103 |
| T05 INDIVIDUAL_STATE / OFF | 254 | 159 | 95 | 0 | 50 / 123 |
| T06 INDIVIDUAL_STATE / ON | 977 | 319 | 658 | 0 | 25 / 123 |
| Total | 3,063 | 1,495 | 1,560 | 8 | 205 / 666 |

Independent errors were zero. Raw Basic, Advanced and absent independent controls yielded 100/310, 104/350 and 1/6. The opposite preference cannot override those choices. The independent federal OFF/OFF worker still needs explicit Basic. Strict federal and Michigan workers still require explicit Advanced. The independent estimator follows its own review and worker checks. No independent policy is automatically activated on the ordinary desktop.

| Legacy family | Inputs | Calculated | Refused | Errors |
| --- | ---: | ---: | ---: | ---: |
| L01 Basic preference off | 564 | 451 | 110 | 3 |
| L02 Basic preference on | 278 | 74 | 202 | 2 |
| L03 Advanced preference off | 565 | 357 | 205 | 3 |
| L04 Advanced preference on | 853 | 293 | 560 | 0 |
| U01 absent preference off | 5 | 5 | 0 | 0 |
| U02 absent preference on | 132 | 110 | 22 | 0 |

### Candidate families and accepted evidence

| Entry or legacy federal profile | Inputs | Calculated | Refused | Errors | Observed complete version and annual schemas |
| --- | ---: | ---: | ---: | ---: | --- |
| Ordinary federal | 855 | 612 | 237 | 6 | V2 / 16, 17, 18, 20 |
| Estimator | 278 | 74 | 202 | 2 | V3 / 21 |
| Independent frozen | 666 | 205 | 461 | 0 | V4 / 1, 16, 20, 21 |
| Frozen IRA | 34 | 19 | 15 | 0 | V5 / 16 |
| SEP/SIMPLE | 32 | 22 | 10 | 0 | V6 / 16 |
| Pretax employer | 26 | 17 | 9 | 0 | V7 / 17, 18, 20 |
| Designated Roth | 37 | 8 | 29 | 0 | V8 / 20 |
| Bounded federal | 150 | 135 | 15 | 0 | V9 / 16 (81), 20 (54) |
| Ordinary individual state | 715 | 268 | 447 | 0 | V2 / 1, 2 |
| Shared zero-general-income-tax | 237 | 130 | 107 | 0 | V2 / 1 |
| Controlled Arkansas | 33 | 5 | 28 | 0 | V2 / 3 |

V2 covers 1,015 accepted outcomes. The owner-accessible successor stamp occurs on five V2, three V5 and two V7 results. Ordinary withdrawals retain the owner-access assumption. It establishes no real-world plan access, penalty exemption, conversion eligibility or rollover authority. No added age or employment gate applies.

All 135 original V9 successes survived. L03-FL-all18Owner, all18Ben, all18SpouseDiesOwner and all18SpouseDiesBen select bounded execution before narrower profiles. Their four I02-FL counterparts retain independent strict federal execution with MODE_INTEGRATION_UNAVAILABLE at succession. Same T02 request, different original inputs and contracts. The independent record never becomes V9. Mixed pretax employers, SEP/SIMPLE coexistence, designated Roth succession, Brokerage spending and tax funding, opening cash and retained growth remain covered. Retained-only future growth cannot retroactively trigger bounded selection.

### Household and product scope

| Shape or election | Inputs | Calculated | Refused | Errors |
| --- | ---: | ---: | ---: | ---: |
| Single | 1,629 | 964 | 659 | 6 |
| Married both survive | 276 | 156 | 118 | 2 |
| Primary dies | 787 | 293 | 494 | 0 |
| Spouse dies | 371 | 82 | 289 | 0 |
| Owner election | 842 | 319 | 523 | 0 |
| Beneficiary election | 306 | 56 | 250 | 0 |
| No election including inapplicable | 1,915 | 1,120 | 787 | 8 |

Election rows are a separate partition. Both pre- and post-RBD deaths are exercised. The actual decedent, account exposure, remaining horizon and dated obligations determine relevance. Joint ownership occurred in 554 cases with 241 successes. Primary-only portfolios had 1,037/1,832, spouse-only 131/311, and portfolios with both individual owners and no joint account 86/366.

| Single-account product | Inputs | Calculated | Refused | Errors |
| --- | ---: | ---: | ---: | ---: |
| Traditional IRA | 1004 | 586 | 412 | 6 |
| Rollover IRA | 32 | 13 | 19 | 0 |
| SEP IRA | 38 | 10 | 28 | 0 |
| SIMPLE IRA | 32 | 9 | 23 | 0 |
| Traditional 401(k) | 38 | 17 | 21 | 0 |
| Traditional 403(b) | 32 | 13 | 19 | 0 |
| Traditional governmental 457(b) | 32 | 9 | 23 | 0 |
| Roth IRA | 34 | 14 | 20 | 0 |
| Roth 401(k) | 34 | 14 | 20 | 0 |
| Roth 403(b) | 28 | 7 | 21 | 0 |
| Roth governmental 457(b) | 28 | 7 | 21 | 0 |
| Brokerage | 35 | 16 | 19 | 0 |
| Checking | 191 | 136 | 55 | 0 |
| Savings | 29 | 24 | 5 | 0 |
| Certificate of Deposit | 29 | 21 | 8 | 0 |
| Money Market | 29 | 21 | 8 | 0 |
| Treasury Bills | 29 | 21 | 8 | 0 |
| Taxable Other | 29 | 24 | 5 | 0 |
| Inherited Traditional IRA | 28 | 0 | 28 | 0 |
| Inherited Roth IRA | 28 | 0 | 28 | 0 |
| Multiple accounts, separate group | 1304 | 533 | 769 | 2 |

These are inventory partitions, not product approval rates. Inherited openings remain separate from modeled spousal succession. No new distribution semantics apply.

### Income, state and NIIT

* Pension scenarios yielded 248/374 with NIIT OFF and 0/408 with ON. Positive survivor terms appeared in 141 cases, 28 successful. Employer classification and state pension facts cannot by themselves prove NIIT exclusion. Ordinary and survivor pension evaluators and attribution are unchanged.
* Conditional and annuity cases included age, fixed-date and death triggers, recurring and lump sums, recipient and qualification checks. There were 92/290 taxable conditional, 31/71 qualified life principal and 36/74 annuity successes. By state method these combined groups had 92/193 OFF, 0/69 estimator and 67/173 detailed. Within federal requests 0/32 with supported retirement composition and 92/161 without required succession succeeded. A qualified exclusion alone does not guarantee execution.
* Social Security appeared in 531 cases, 264 successful. Enabled conversions had 130/307 unversioned and 32/124 versioned successes. Scheduling, beneficiary source restrictions, accessible funding and prior RMD obligations remain independent constraints.
* All 50 estimator residences appeared. Of 482 reviewed matching scenarios, 91 succeeded, 389 refused and two hit IRMAA errors. All 211 reviewed married cases refused. Two missing, two draft and two mismatched estimates refused. T04 stops at configuration. Estimator Social Security can fail annual funding proof.
* Federal-only ignores state calculation in taxable and shared-zero residences. Detailed registration retains all 21 existing production jurisdictions, including eight shared-zero states and controlled Arkansas. There were 29 unavailable legacy jurisdiction checks. Independent detailed execution remains Michigan-only with its existing Brokerage restriction. Michigan exposed succession refusals persist.
* Across accepted scenarios, NIIT receipts showed 552 strict zero, 18 strict positive, 134 bounded zero and one bounded positive. Another 638 legacy omissions and 152 independent explicit OFF results had no receipt. Positive means at least one modeled positive year. No pre-run liability inference applies. R4E limited-scope NIIT excludes unclassified Brokerage income and gains, cash growth and retained growth. Missing basis is unknown. Federal taxable income, MAGI, NIIT and dependent outcomes may be understated. No gains, reinvestment or annual distributions were synthesized.

### Numerical and historical preservation

Fresh targeted tests used the original fixtures and dates. The mixed 2040 RMD and AGI were each $72,000, federal tax $4,280 and designated Roth transfers $475,000. Survivor commencement retained $15,000 in 2037 for owner and 2035 for beneficiary. Cutoff retained $50,000 RMD, $0 conversion and $1,780 tax. The funded survivor retained $40,000 RMD, $20,000 conversion, $60,000 MAGI, $12,434.80 Brokerage spending, $2,840 tax debit and $84,725.20 closing Brokerage. The positive NIIT case retained $5,760 recognized investment income, $300,000 MAGI, $218.88 NIIT and $49,686.88 federal tax. California's reviewed 4% estimator retained $1,800.95 and Arizona $5,020 federal with $1,097.50 state.

The observer verifies unchanged inputs, preference and accepted object identity before each real run. B1 policy tests cover historical roles and copying. MixedFederalRestorationTest includes historical ledger and both swaps. The financial stream protects original identities, evidence hashes, annual observations, funding, ownership, ledger and restored projections. No current rules are consulted by historical readers through these additions. Existing Save, Save As, reopening, historical analysis, report and Swap verification remains applicable under unchanged schemas and readers. No new retained events or authorities require new PDF or persistence certification. This does not establish byte identity of entire historical files.

## Risk-based verification

Fresh Maven results with Temurin 25 and IntelliJ bundled Maven were 116/116 focused plus 1/1 compatibility, zero failures, errors or skips. FinancialCapabilityResolutionTest contributed 37, TaxPolicyResolutionTest 22, FederalRetirementFoundationTest 5, IndependentTaxProjectionTest 8, BasicEstimatedLiveProjectionTest 18, BoundedNiitProjectionTest 10 and MixedFederalRestorationTest 16. An earlier 24-case development run is subsumed by the 37. TaxCompatibilityTest is one test. The scenario counts are separate from JUnit counts.

| Regenerated target file | SHA-256 |
| --- | --- |
| tax-compatibility.jsonl | 12214408E0F7D9F0381ECD4BE0A3F16C2F52D06271F4A14131509C22C182B30C |
| tax-policy.jsonl | 8C173C467367B64F76E8F991BB986ABF087E890294702BAE8B9A6F440F6D5F8C |
| tax-capability.jsonl | B0499C5F60E025716D84BDA3EA00FEE47DD9E9827BD90E30B0E8B01584584D26 |

Run from the repository root with the verified resource bytes and populated local cache. The first two outputs are protected by assertions. The third is a diagnostic comparison. Join by id and fingerprint and exclude alias=true for distinct counts. The controller observations are synthetic. No target files are tracked.

```powershell
$maven='C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo='-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused='FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,FederalRetirementFoundationTest,IndependentTaxProjectionTest,BasicEstimatedLiveProjectionTest,BoundedNiitProjectionTest,MixedFederalRestorationTest'
& $maven -o $repo "-Dtest=$focused" test
& $maven -o $repo '-Dtest=TaxCompatibilityTest' test
Get-FileHash target/tax-*.jsonl -Algorithm SHA256
$rows = Get-Content target/tax-capability.jsonl -Encoding UTF8 | ConvertFrom-Json | Where-Object { !$_.alias }
$rows | Group-Object comparison | Select-Object Name,Count
$rows | Group-Object stateMethod,niitSelection,outcome | Select-Object Name,Count
git diff --check
```

Reused B1 certification evidence comprises 23/23 B1, 884/884 prior focused and 6,837 bounded with 6,802 passes, 35 approved skips and zero failures or errors. These overlapping populations are prior results. The B1 classes were exercised in this phase's selectors. The whole 884 and bounded populations were not repeated. No active consumer, financial dependency, build configuration, resource, persistence or replay implementation changed. The first two hashes matched before and after, so no wider run was warranted. Reserve full bounded verification for consolidated B2 unless risk changes. No desktop walkthrough was needed for this inactive addition.

No unfiltered pass is claimed. The inherited StateTaxPerformanceAuditTest.financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline and StateTaxPerformanceAuditTest.illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline failures remain untouched. Eight inherited IRMAA errors affected married filing separately, head of household and qualifying surviving spouse. These are execution errors, never ordinary refusals. No assertion or skip was weakened.

## Remaining boundaries and sequencing

All restrictions below predate this change and are evidenced on B1. No previously working admission was removed. Earlier support outside the reviewed evidence is unknown. Future phases require owner authorization. No restrictions below are permanent licensing or product rules.

| Boundary and affected users | Dependency, history and proposed restoration |
| --- | --- |
| Compatibility selection and desktop | Independent raw-profile gates, absence and annuity ambiguity, missing preference, independent desktop availability and legacy migration remain TAX-CONFIG-B decisions. Keep V9 until equivalent funding, attribution and evidence are demonstrated. Ordinary desktop configuration and defaults remain untouched. |
| Retirement admission | Older cohorts, standalone Roth succession, mixed retirement with conditional benefits, legacy conversion schedules and inherited openings need FED-COMPAT review. Preserve required elections, receiving accounts, authorized rollover, timing, beneficiary restrictions and valid opening evidence. New inherited distributions require separate policy approval. |
| Source admission and settlement | Pension and taxable conditional NIIT qualification, strict retained-only growth and bounded scope require NIIT-RESTORE. The R4E subset remains working. BASIS, INVEST-INCOME and NIIT-COMPLETE own future recognition, distribution and reinvestment rules. Comprehensive insurance is outside approved scope. |
| Estimator admission and pricing | Narrow accounts, marriage, Social Security, conversions, conditional income and NIIT ON need EST-RESTORE funding, annual pricing and replay evidence. |
| State integration | Detailed succession, Brokerage classification, Arkansas evidence and independent jurisdiction limits need STATE-RESTORE. Additional calculators beyond existing coverage belong to EXPANSION. Never substitute estimation or zero. |
| Execution failures | The IRMAA bracket gaps require separately authorized filing-status and rule review before any broader certification. Inherited performance hashes need separate investigation. No restoration milestone for these defects was approved. |
| Historical capture | Existing receipts require compatible input identity, frozen rules, annual evidence, provenance and replay. A novel financial combination needs explicit review of the smallest adequate contract before live admission. There is no new history version here. |
| Analyzers | ANALYZER-CORE must bind each isolated strategy and path to the applicable input revision and rules. SS-RESTORE and MC-RESTORE follow. No new analyzer or comparison coverage is certified. |

Reevaluate on changes to household, owners, balances, recipient availability, death timing, horizon, rules, RMD history, election, rollover links, claims, pensions, benefits, jurisdiction, review, growth, spending, conversion terms or applicable preferences. Keep the chosen policy stable unless explicitly changed. Recompute path-specific facts for mortality overrides, exact second-death horizons including opening deaths, claiming dates, economic and expense paths, conversion trials and both sides of comparisons. The configured document alone cannot represent run-only overrides. Retained balances and actual tax-funding feasibility emerge during execution. Preserve cancellation, stale checks, copying, comparison identities and analyzer fingerprints. Benefit-only Social Security remains independent of full-plan taxation.

### Proposed B2-B, pending approval

Use high reasoning effort. Replace only the legacy federal frozen-profile selection in ApplicationController.getCurrentProjection with the new federal profile from the same captured revision and rules. Keep dispatch to existing freezeAdvancedBoundedNiit, freezeAdvancedRothEmployer, freezeAdvancedIra or ordinary projectFederalOnly. Leave worker validation and error ordering authoritative. Do not reject on a prospective source diagnostic. Do not redirect independent V4 or detailed state requests. The independent and legacy raw guards can retire only after equivalent scenario, price and receipt contracts are demonstrated. No extra preparatory phase is necessary.

Expected primary files are ApplicationController.java, FinancialCapabilityResolution.java and FederalRetirementCapability.java as needed for binding and reuse. Keep ProjectionEngine and CompleteProjectionSnapshot workers and historical readers unchanged if possible. Verify that the frozen document, estimator review, preference revision and actual rule digests are consistent at selection and publication. Remove the superseded controller selection in the same change. Retain bounded-first precedence, owner accessibility and the actual V5–V9 capture checks. Keep historical Current and Baseline outside fresh resolution.

No NIIT repricing is needed for this first switch. Any later pricing change must carry the same explicit mode or omission, frozen rules, bounded authority, exclusions and qualified sources through ProjectionEngine, TaxFundingCalculator, RothConversionBracketFillCalculator, federal and applicable state trial prices, tax gross-up, executed debit reconciliation, final tax, MAGI, Medicare and retained evidence together. The principal risks are loss of V9, inconsistent trial prices, changed first refusal and replay drift.

Require the same single and married, both death directions and elections, pre/post-RBD, 18 isolated and mixed products, inherited refusals, pensions, conditionals, conversions, Brokerage/cash and retained-growth coverage. Repeat focused tests, controller invalidation and publication checks, history and Swap tests, and the full compatibility comparison. Include native Windows acceptance for live initiation and Results. A strictly equivalent selection-only switch with those checks would ordinarily defer full bounded regression to consolidated B2. A material shared worker, pricing or authority change would justify earlier full verification and separate approval.

Owner decisions are acceptance of this slice, any later Git checkpoint and authorization for the proposed first live switch. No new financial policy decision is needed for B2-A. A later checkpoint may reuse evidence after verifying these exact tested files, applicable resources, fingerprints and scope.

## Integrity appendix

Final Git scope consists of the five Java files listed above plus this report, alongside the untouched owner manifest. No staged changes. Git diff whitespace check passed. The following SHA-256 values identify the tested Java files.

```text
40058BBB8AB5F93F3AE44C8FC7337BEAAEEBDDCD13A37105E62F16B99C6479DB  FinancialCapabilityResolution.java
350C2B3182027F99B4EDC6D0CF652188377B6B717ACEDE0B5D6C86FD8A3ADBF1  FederalRetirementCapability.java
E7F83DEE379A360EBAA440E809654D20D03E899AAD60533DEC5C346934FDEF0E  CapabilityComparison.java
90A63FB3B52309CBF182E11E756D0437800B898FA7430E9DB9D9A23459846E1B  FinancialCapabilityResolutionTest.java
F1130F24BBD7147352088442CE4E86EBD1B29B297939A0B13FB6F1AF2D1734FD  TaxCompatibilityTest.java
```

### Pre-existing owner SHA-256 manifest

```text
B4889E9D5BA79A38A66D3DEFA92E342DAA4F140EDE785E017876B4D9B3335A90  PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md
FD328BE6DA131758EB7E9484B0EE7CC3A39DBBD53DAC5B4B974AD319CBE9FFAC  PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md
C2B18203A59F7CEF14B620E235311B0F31F7CC5A4E9EB03D62530263D9408F2E  PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md
48A33BF2306EC523C8ACC97C2700F4B123AC4A1E959A44A03344E23AD84BE1AF  PHASE-ALEDRIX-RESTORE-R4A-ADVANCED-IRA-SPOUSAL-SUCCESSION.md
BED685179CE2B5ED5430FF0950FB466FB4A883A5416126558FC4198A98551F15  PHASE-ALEDRIX-RESTORE-R4A-R1-ADVANCED-IRA-ZERO-NIIT.md
FED063F400D0F663FF4D2DBE93224D9CE6648D752A964736A39BD9B4B4092C14  PHASE-ALEDRIX-RESTORE-R4A-R2-FROZEN-RULE-ADVANCED-SUCCESSION.md
3C653A0352274EE985FA51DE3AF153DD1D07CAB61FFDF640E3CCA11C5F0CDF63  PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
4AE94FF30ADC30F75CE53AA486A2362E1B7DBA784397141C3F80B78043E49B73  PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
E918933BB46EA43ED2E100985C7435646A90719746BACC621DF373918C22DA54  PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
1B610EC62BD28C9C6A8E736E008212B642D64669EB71D024611C933DB2BB5CD0  PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
31BE55396EC615524F5DA5D70D1ABCD531CA26DD80296D17A560820A1B0DA754  PHASE-STATE-EST-B5B2-CONTROLLED-LIVE-ACTIVATION-AND-CERTIFICATION.md
E725A36575C781849A9CFB08F9532CA41FD5DD78152965E683DB3D2B98E59A24  PHASE-STATE-EST-B5B2-FINAL-LIVE-ACTIVATION-AND-REGRESSION.md
FB75512DC1A38D42812776A3712E0CDED32851BBA0281169E000E6CF7741886B  PHASE-STATE-EST-B5B2-LIVE-BASIC-STATE-TAX-AND-COMPLETE-REPLAY-CERTIFICATION.md
D04F8BA4F7ACCBE316B526B078F78F2E61A111827BBD7D6E86746950D7CB4B58  PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
15782E3DCB407EC205CCACBE89F3D5F83BAC5EE75248B4F3E30193E904DFEF94  PHASE-STATE-EST-B5C1-STATE-TAX-DECOUPLING-AND-FULL-CAPABILITY-AUDIT.md
3A5D8CB0BB78C30FD4FE790879E0B07AC015023629464851E20BC9BF0502C0E7  PHASE-STATE-EST-B5C3-INDEPENDENT-TAX-POLICY-AND-UI-MIGRATION-AUDIT.md
B26CFA87BEBC659889D3D7FE0F24CEF435D888DC55C4A5CB0F878348B2B11873  PHASE-STATE-EST-B5C4C-INDEPENDENT-TAX-POLICY-PERSISTENCE-AND-REPLAY.md
4055222142C02B7847BA08E9DC05B0D46D66FD72451F47FCE2E9029C7F3FA051  PHASE-STATE-EST-B5C4D-B1-LEGACY-ADVANCED-CAPABILITY-AND-ROUTING-AUDIT.md
F95AFEEEDC9698DA0B48FDC43680B80EA697BA874DD83678D3161B3876F84A6F  docs/b5b2e-staged-controller-tests.patch
554655C3B643AB38E7130F2DCC8B0097442B67CB9F58A76D81E7F4321BBF54CE  docs/b5b2f-async-candidate.patch
2AB3C6B67301CBA1EC1AC7A1852CAA7E4AF17EEA5979C936D5F6DEF872BA2105  docs/b5b2g-publication-candidate.patch
CDFA8A6C56A24995EB8B83C858DAC1F6FA4B9E86DE44AA95177710780B6C328E  AGENTS.md
```

## Certification closure · 14 December 2026

The owner accepted TAX-CONFIG-B2-A. Certification covers only the internal shared capability decision and its comparison with existing execution for the scenarios above. No existing production source changed and no live caller uses the decision. Dispatch, admission, financial calculations, history, persistence, reporting, UI, analyzers and licensing remain unchanged. Mode-independent live execution is still pending. B2-B remains unstarted.

All five tested Java SHA-256 values in the integrity appendix matched. The B1 parent, fixtures, expectations, dependencies, build configuration and all three rule resources were verified. The three saved JSONL outputs matched the SHA-256 values in Risk-based verification, including both protected B1 fingerprints and the B2-A capability fingerprint. All 21 untracked owner files matched the manifest. Only the risk-based testing policy was selected from AGENTS.md.

Existing evidence was reused without running any tests again. The saved results show 116 focused passes (including 37 capability tests) and one harness pass with no failures, errors or skips. The 3,095 attempts covered 3,063 distinct scenarios with 1,495 matching successes including all 135 original V9 successes, 1,560 refusals, eight inherited IRMAA execution errors and zero unexplained mismatches. Prior B1 focused and bounded results above remain separate overlapping evidence.

All documented restrictions and both inherited unfiltered benchmark failures above remain open. No restored admissions or unfiltered pass are certified. Native Windows acceptance was unnecessary because no user workflow changed. Full bounded regression remains planned for consolidated B2 unless an intervening change warrants earlier verification.
