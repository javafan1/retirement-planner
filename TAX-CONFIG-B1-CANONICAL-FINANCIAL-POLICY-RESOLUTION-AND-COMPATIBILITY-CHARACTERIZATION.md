# TAX-CONFIG-B1 — Canonical financial policy resolution and compatibility characterization

14 December 2026 · Implementation evidence for owner review · No publication

## Executive summary

B1 resolves the six requested tax pairs and preserves the source of each selection. The only production addition is a read-only Java type. No production caller uses it. Live dispatch, admission, calculations, persisted bytes, history readers, UI actions, application defaults and licensing are unchanged.

The permanent diagnostic reran **3,051 original distinct financial inputs** plus **12 new controls**. All original fingerprints matched. The existing and candidate executions produced identical comparison files, including 135 original V9 successes. All four matched Florida independent T02 requests refused where legacy Advanced with state tax OFF used V9. Substituting the independent worker would lose coverage.

This evidence establishes behavior preservation for the named scenarios. It does not establish full decoupling, independent desktop access, general support for all six choices or financial correctness for every successful projection. The eight inherited IRMAA errors and two unfiltered benchmark failures remain separate limitations. B2 and B3 have not started.

## Starting point and integrity

| Reference | Verified value |
| --- | --- |
| Branch | `main`, tracking `origin/main` |
| HEAD, local main, local origin/main and queried remote main | `e577c89180812a19f4194a51ec89d05d72785a6a` |
| `aledrix-tax-config-a-audit-complete` | Annotated object `d4e1a6021f13f37e48059c151410b900eca067f3`, peeled to HEAD |
| `aledrix-restore-r4e-certified` | Annotated object `2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47`, peeled to `a7a9c8013e68b191ed2650701b9b8148357f4421` |
| Initial worktree | No staged files. Only `AGENTS.md` modified, 21 untracked files. The manifest below identifies all 22 paths. |

`git ls-remote` independently confirmed both objects and peeled commits. Only instructions and documentation changed between the checkpoints. No branch switch, staging, history operation, tag or push. No applicable override was found. The active [instructions](AGENTS.md), [modeling policy](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [roadmap](docs/Roadmap.md) govern financial scope and separation.

### Reuse audit and implementation

Reviewed the [source audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), [dependency inventory](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv), [migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md), [compatibility matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md), [register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv), [admission audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) and [R4E-D](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md). Cross-checked B5-C4A, C4C persistence and frozen replay work, C4D-A bridges, R4E mixed-account investigation, R4E-B/C and UI-MODE-A against current source, fixtures and test selectors. Earlier mode descriptions explain compatibility only.

| Finding | Reuse decision |
| --- | --- |
| Already available | `IndependentPlanTaxPolicy` V1, `TaxCalculationOptions`, `StateIncomeTaxMode` and `NiitCalculationMode` are the configuration. The constructor validates representation. `requireSupported` remains an existing execution gate. |
| Already available | `LegacyTaxPolicyCompatibility.interpret` handles explicit legacy intent and missing context. `FinancialCalculationPolicy.modelsNiit` supplies legacy annuity inference. `BasicStateTaxEstimatorAssumptions.readiness` checks residence and review. |
| Requires composition | Neither the legacy interpreter nor the display label preserves all of explicit policy precedence, raw presence, prospective implicit behavior and applicable preference. `ProjectionInputs` freezes configured values without the live preference or estimator review. Frozen estimator, independent and Advanced bindings are authority-specific. Extending their wire contracts would risk replay. |
| Missing | A single transient reading of those facts and reproducible full-register comparison source. B1 adds both. No new financial algorithm, scenario eligibility list, price solver or persisted policy. |

```text
RetirementPlan + supplied preference --> TaxPolicyResolution.fresh --> Fresh
   independent options or legacy interpreter + NIIT inference + review readiness
Accepted Current OR Baseline ---------> TaxPolicyResolution.historical --> Historical
   CompleteProjectionSnapshot.restoreInputs + authority, schema, provenance, digest

CompatibilityFixtures --> TaxCompatibilityTest --> existing ApplicationController
    request and observed entry/outcome             existing workers / engine
    joined by scenario ID <----------------------- accepted snapshot or diagnostic
                         CompatibilityLedger <--- original annual evidence

Future B2 only    Fresh + scenario facts + rules --> shared capability decision
                                                    preflight, pricing, capture
Historical readers stay pinned to their original contracts.
```

New files under `src/main/java/com/daviddunn/retirementplanner/` and `src/test/java/com/daviddunn/retirementplanner/` are listed by role.

| Root | File | Responsibility |
| --- | --- | --- |
| Main | `app/projection/TaxPolicyResolution.java` | Sealed immutable fresh and historical results. Keeps the existing domain types and separates a run request from a retained role. No mutable plan, settings, controller or snapshot reference escapes. |
| Test | `ui/controller/CompatibilityFixtures.java` | Recreates the original synthetic name grammar and calls existing authoritative builders. Replaces the disposable scenario-construction source. |
| Test | `ui/controller/TaxCompatibilityTest.java` | Replays the register, verifies identities and outcomes, records diagnostics, executes original historical replay separately and compares the protected behavior fingerprint. |
| Test | `ui/views/CompatibilityLedger.java` | Reads the package-private ledger without expanding the UI API. Captures original observation text and hashes all occurrence rows, ownership, balances and activity. |
| Test | `ui/controller/TaxPolicyResolutionTest.java` | Tests provenance, invalid inputs, immutability, analyzer boundaries and both role swaps. |

This report is the only documentation addition. Existing files were left intact. The future use of the interpretation is to eliminate scattered decisions about which request applies. Raw mode and the legacy setting remain temporary compatibility facts for existing plans. The diagnostic observer is test-only and makes no production dispatch decision.

## Intent, capability and evidence

`Fresh.intent` uses the existing configured or unresolved result. `prospective` is the candidate for a fresh run. Both the optional raw field and the optional independent record survive coexistence. The preference is applicable only for legacy input. No settings service is consulted. The observed worker and admission are separate test evidence. A valid unexecuted request has unverified capability. No usable context leaves an unresolved request. Invalid wire values fail before interpretation. The observer records supported, refused, invalid input per register, funding failure or execution error. Only accepted results have an authority and annual schema. A first refusal can mask later checks.

### Legacy request interpretation

| Raw source | Flag OFF | Flag enabled | Evidence from original distinct cases, calculated / attempted |
| --- | --- | --- | --- |
| Basic | T01, NIIT unmodeled | T03, reviewed estimator | L01 451/564, L02 74/278 |
| Advanced | T02, strict or bounded | T06, detailed or controlled Arkansas | L03 356/564, L04 292/851 |
| Absent, no annuity | Candidate T01 | Candidate T05 | U01 4/4, U02 107/128. Original intent remains ambiguous. |
| Absent with nonqualified annuity | Candidate T02 | Candidate T06 | Additional Florida controls use V2/16 and V2/1 respectively with annual zero NIIT receipts. The equivalent explicit Advanced controls also calculate, with distinct input evidence. |
| Independent present | Exact versioned options | Same | Raw Basic, Advanced or absence still matters to compatibility gates. No fallback. |
| No applicable preference evidence | No prospective legacy pair | No prospective legacy pair | Explicit mode gives missing-preference status. Both missing leaves ambiguous mode. |
| Historical role | Original evidence | Original evidence | A separate factory takes only the accepted snapshot. Original legacy intent cannot be inferred from today's setting. |

In Michigan the implicit single displays Basic yet enters ordinary state calculation with NIIT omitted, V2/1 and $0 state tax in year one. Explicit Basic uses V3/21 and $1,535.32. No property is stamped. A missing mode can also infer Advanced without activating raw Advanced gates. Arkansas Regular Tax Only succeeded on the missing-mode control and refused on explicit Advanced. The absent-mode life-principal probe got past the raw guard and failed low-income qualification. The Advanced conditional guard rejects that profile earlier. State OFF bypasses state pricing. No estimator substitution or invented zero is allowed.

### Independent requests

Counts are controlled controller executions on original distinct inputs. They include wrong or missing raw modes, reversals and negative probes. The desktop Results action still starts no independent worker. Individual State Calculations retains Java `FIFTY_STATES` and wire `50_STATES`.

| ID | State / NIIT | Calculated / attempted | Observed support and first boundaries |
| --- | --- | --- | --- |
| T01 | OFF / OFF | 85/103 | Explicit Basic required. Single, married, mixed and supported survivor federal profiles. V4/16 or 20. |
| T02 | OFF / ON | 28/103 | Explicit Advanced, strict frozen NIIT. V4/16. Positive recognized annuity control works without positive Brokerage. Unsupported growth, Brokerage or succession can refuse. |
| T03 | ESTIMATOR / OFF | 17/107 | V4/21. Raw Basic unnecessary. Accepted matching single reviewed inputs work. Married, SS, conversions, conditional benefits and out-of-scope accounts refuse. |
| T04 | ESTIMATOR / ON | 0/103 | Valid stored pair. Existing V1 support check refuses it. No accepted projection or authority. |
| T05 | INDIVIDUAL_STATE / OFF | 50/123 | Michigan, explicit Advanced, V4/1. Ordinary pension control succeeds. Positive Brokerage and other jurisdictions refuse. |
| T06 | INDIVIDUAL_STATE / ON | 25/123 | Michigan, explicit Advanced, V4/1. Strict qualification still excludes positive Brokerage and unproved income. L04 has wider jurisdiction coverage. |

All six retain precedence under opposite settings. The original independent `single` and `singlePension` preference reversals exercise actual execution. Unconfigured, draft and mismatched review remain distinct from accepted assumptions. Tests cover unsupported versions, missing options, invalid tokens, raw absence, explicit invalid data and preservation of current defaults. Neither enum nor Jackson behavior changed.

## Observed capability and household scope

In `ApplicationController`, restored and independent requests return cached projections from `getCurrentProjection`. The harness explicitly uses the existing independent, estimator or Arkansas controlled start and finish calls where applicable. For the rest it calls the ordinary controller. The controller determines the actual frozen federal precedence using `requiresBoundedFederalNiit`, designated Roth and retirement predicates, or normal federal execution. Enabled ordinary execution can also involve authorized survivor funding. Engine validation, source qualification, state solver, funding and capture may still fail after dispatch. An entry on a failed row says which boundary was attempted. It cannot establish which complete authority would have succeeded.

| Complete authority | Original successes | Annual schemas observed | Meaning in these probes |
| --- | ---: | --- | --- |
| V2 | 1,009 | 1, 2, 3, 16, 17, 18, 20 | Ordinary federal and state, zero-general-tax, implicit and controlled Arkansas results with taxable survivorship evidence |
| V3 | 74 | 21 | Basic estimate |
| V4 | 205 | 1, 16, 20, 21 | Independent frozen execution |
| V5 | 19 | 16 | Frozen retirement / IRA succession |
| V6 | 22 | 16 | SEP / SIMPLE |
| V7 | 17 | 17, 18, 20 | Pretax employer |
| V8 | 8 | 20 | Designated Roth |
| V9 | 135 | 16, 20 | Bounded federal NIIT, including mixed retirement and taxable assets |

V1 is readable legacy history. It was not newly issued in this register. Ten accepted snapshots explicitly carried owner-accessible successor evidence across V2, V5 and V7. Account availability for ordinary spending stays separate from rollover, conversion and inheritance authorization. Actual employer restrictions and early-distribution penalties remain outside the model. The complete version alone cannot identify every calculation, and the annual version alone cannot establish ownership semantics.

### Scope matrix

Original distinct household counts use the audit's actual members and mortality facts. A single household has no applicable spousal death, joint owner, survivor pension or spousal election. Couples cover those dimensions.

| Dimension | Evidence and boundaries |
| --- | --- |
| Single | 1,626 inputs, 962 successes. Ordinary spending, retirement income, RMD, conversions, SS, pensions, benefits, account and state variants. |
| Married, both survive | 272 inputs, 152 successes. Primary, spouse, applicable joint ownership, combined conversions, pensions, SS and funding. |
| Primary dies / spouse dies | 784 / 369 inputs and 293 / 82 successes. Pre-commencement, commencement and later deaths, ordinary, death-year and survivor RMDs. 839 Owner and 304 Beneficiary settings across the register. An election on a plan need not produce an actual transfer. |
| Retirement accounts | Traditional IRA, Rollover IRA, SEP IRA, SIMPLE IRA, Roth IRA, pretax and designated Roth 401(k), 403(b) and governmental 457(b). Individual product probes, employer availability, transfers, same-owner conversion and scheduling, additional accounts, exposed and unexposed deaths and mixed all-18 controls. |
| Taxable and cash | Brokerage, Checking, Savings, Certificate of Deposit, Money Market, Treasury Bills and Taxable Other. Positive and zero balances, applicable joint funding, spending, taxes, growth, retained surplus and shortfall. 32 structured shortages retain their original stage and amounts. |
| Separate inherited openings | 64 attempts after grouping. Six zero-balance legacy controls calculated, 58 refused. No positive opening acceptance observed. New distribution semantics require a separate owner decision. Spousal succession during projection remains distinct. |
| Income and taxes | Both legacy modes, omitted mode, independent choices, settings reversals and state variations. The table below identifies representative interactions. No entitlement inference. |
| Reports, history and analysis | Complete evidence and ledger checks for successes, targeted persistence, role, PDF, fingerprint and copy tests below. No new event, historical reader or report schema. |

### Income, succession and settlement

The following Michigan IDs use the register suffix after the route and state. Listed routes calculated. The other original L01–L04 and I01–I06 probes for each named suffix refused. These are observed combinations and first boundaries, not general eligibility rules.

| Suffix | Successful routes |
| --- | --- |
| `singlePension`, `singlePensionClass` | L01, L02, I01, I03, I05 |
| `singlePensionSS` | L01, I01, I05 |
| `couplePrimaryDiesPensionSurv`, `coupleSpouseDiesBothPensionSurv` | L01, I01 |
| `couplePrimaryDiesNoExposurePensionSurv` | L01, I01, I05 |
| `singleCondAge`, `singleCondDate`, `singleCondLump`, `coupleCondToSpouse` | L01, I01, I05 |
| `couplePrimaryDiesCondDeath`, `coupleSpouseDiesCondDeathLump`, `couplePrimaryDiesCondLife` | None with the tested retirement exposure |
| `couplePrimaryDiesNoExposureCondLife`, `coupleSpouseDiesNoExposureCondLife` | L01, L03, L04, I01, I02, I05, I06 |
| `singleSS`, `singleRmdSS`, `singleRmdConvert` | L01, L03, L04, I01, I02, I05, I06 |
| `couplePrimaryDiesRmdConvertSched`, `coupleSpouseDiesRmdConvertSchedBen` | L01, L03, I01 |

The fixture grammar retains ordinary single-life and classified pensions, $3,000 monthly payments and applicable $1,500 survivor benefits. Conditional probes include $500 monthly recurring and $10,000 one-time amounts with age, fixed-date and death triggers. Qualified personal death principal is distinct from taxable non-pension income. Pension or receipt source qualification can block guarded NIIT even when the liability would otherwise appear small. An annuity has its own recognized amounts and qualification. No tax classifications or evaluators changed.

### NIIT counterexamples and unchanged numerical anchors

* Florida `L03-FL-all18Owner`, `all18Ben`, `all18SpouseDiesOwner` and `all18SpouseDiesBen` all produced V9/20, including a bounded zero with Brokerage excluded. Matching I02 plans retained those financial inputs and explicit Advanced, adding the independent T02 policy. All four encountered `SpousalIraRmdUnavailable` for unavailable mode with federal Traditional succession. None published. The same requested pair does not establish authority equivalence.
* `L03-MI-singleSurplusGrow` refuses unclassified retained growth. Adding positive Brokerage in `singleSurplusGrowBroker` takes V9 and records exclusions. I02 refuses both. Standalone Traditional IRA can use V2, SEP IRA V6 and Roth 403(b) V8. An opening Brokerage balance can require V9 even without an inferred gain. Existing selection examines opening facts and retirement composition. It cannot universally anticipate later retained cash.
* The 1,489 original successes include 788 without a NIIT receipt, 682 with modeled zero and 19 with at least one positive amount. Explicit OFF and legacy omission remain distinguishable through input provenance. Of 135 V9 successes, 134 have zero liability and one is positive. The exclusions remain per-year evidence. Strict `I02-MI-positiveClean` gives $218.88 without positive Brokerage. The funded `I02-FL-positive` refuses Brokerage qualification. Neither a missing receipt nor a source refusal represents a calculated zero.

| Existing test fixture | Preserved result |
| --- | --- |
| `MixedFederalRestorationTest.mixed` | Both directions and elections, 2040 RMD and AGI each $72,000, federal $4,280. Three designated Roth transfers total $475,000 to the survivor. |
| `preRbd`, `cutoff` | First $15,000 survivor RMD in 2037 Owner or 2035 Beneficiary. Cutoff has $50,000 RMD, $0 conversion, $1,780 federal. |
| `fundedSurvivor` | $40,000 RMD, $20,000 conversion, $60,000 MAGI. Joint Brokerage under effective spouse ownership pays $12,434.80 spending and $2,840 tax, leaving $84,725.20. |
| `BoundedNiitProjectionTest.positiveNiitFixture` | 2030 recognized annuity investment income $5,760, MAGI $300,000, NIIT $218.88, federal tax and Brokerage tax debit $49,686.88. No assumption about excluded gains. |
| `BasicEstimatedLiveProjectionTest.plan` | California reviewed 4% control, $1,800.95 in 2026 under V3 and V4. |
| Arizona `BoundedNiitProjectionTest.fixture` with AZ residence | 2026 $5,020 federal and $1,097.50 detailed state tax. |
| `reportedMichigan` | 2033 spouse death with exposed Traditional succession, both elections. L04, I05 and I06 refuse. L03 federal-only uses V5. |

Amounts refer to the authoritative dated builders, not independently constructed summary inputs. The existing numerical tests remain the oracles. B1's fingerprint is a change detector only.

### States

The original `single` sweep covered all 50 residences. L01 and L03 state OFF and L02 reviewed estimates each calculated in all 50. L02 uses the source catalog suggestions and the original synthetic fallback where a suggestion was absent. The observed single primary estimator product controls admitted Traditional IRA, Checking, Savings and Taxable Other. A missing review, draft or different jurisdiction blocks admission.

L04 ordinary single controls calculated in 20 jurisdictions. The registry includes MI, IL, PA, IA, AZ, NC, KY, GA, VA, OK, MS and AL, plus shared no-general-income-tax AK, FL, NV, NH, SD, TN, TX and WY. Arkansas adds controlled execution, with higher-income successes and strict qualification refusals. Across original successes, 268 used the ordinary individual state entry, 128 the shared no-general-tax entry and three controlled Arkansas. The other 29 state selections lack a production detailed admission in this registry. State OFF, enabled zero, estimated settlement, detailed liability and unavailable treatment retain independent evidence.

## Historical preservation and analyzers

Every accepted diagnostic snapshot is read by `historical` using only its validated inputs and immutable metadata. It does not call `restoreProjection`. The test separately exercises the original replay and hashes the restored annual observations. Existing production replay checks original frozen rule identities, policy, digest, ownership and settlement. Tests exercise raw absence through production save/open, full plan serialization before and after, unchanged preference revision, dirty and source revision, no speculative publication, stable displayed projection and component identities. A V2 federal Baseline and V4 Michigan Current retain their own evidence after a preference change and two swaps. The test saves before swapping a modified plan.

`IndependentTaxPolicyPersistenceTest`, `ProjectionSnapshotPersistenceTest`, `MixedFederalHistoryValidationTest`, `BoundedNiitHistoryTest`, `AccountProjectionLedgerTest`, `SpousalProjectionDesktopProvenanceTest` and `ProjectionPdfExportTest` cover existing Save, Save As, reopen, role exchange, disclosure, ledger and reporting paths. Mutation controls include digest, version, scope, amount and payee. The register replays in memory. It does not repeat a file lifecycle or both PDF actions for every synthetic input. No new schema requires separate desktop certification. JavaFX tests and the absence of production callers protect the UI. No new owner-operated native walkthrough was performed.

* **Social Security.** Benefit-only fingerprints match when the same SS facts carry different financial policies. Full-plan `AnalysisFingerprintService` rejects the unclassified independent field. `RetirementPlanScenarioCopyService` preserved the independent choice and reviewed inputs in an isolated copy. Optimization and weighted continuation still have their original eligibility conditions. No analyzer menu was enabled.
* **Monte Carlo.** The document round trip preserved the independent field on the probe but removed estimator settings. `MonteCarloFingerprintService` has a separate allowlist. `MonteCarloStrategyComparisonRunService` and `BaselineProjectionService` rebuild sides without a full independent and estimator binding. There is no claim of integrated support.
* **Break-Even and comparison.** `BreakEvenAnalyzer` consumes annual series. The old comparison helper can prefer the current resolved mode. Common-mode reruns copy sides, require enabled state taxation and have additional independent, estimator, federal and spousal exclusions. Legacy freshness and analyzer UI predicates still inspect the global preference. No B1 code forces a common policy, recalculates history or changes analysis fingerprints.
* **ANALYZER-CORE.** The request and provenance are necessary but insufficient. Carry each side's rules, residence, review, source scope, scenario overrides, mortality horizon and result identity separately. Verify cache keys, role compatibility, cancellation, paired worlds and benefit-only separation before SS-RESTORE or MC-RESTORE.

## Reproduction and comparison protocol

The source inventory included the 48-column register, the original `Audit.java`, `Ledger.java`, `Desktop.java`, generation scripts, classpath and current/R4D JSONL in disposable `target/compat-a`. Also inspected the R4E-D 11-input generator, regenerated controls, certified selectors, canonical `CompleteProjectionSnapshot.freeze/digest`, retained annual codec, ledger, analysis fingerprints and existing numerical tests. The register alone omits construction details. The surviving driver and permanent test builders supplied those details. The new tests have no dependency on any archived target path.

### What reproduced

| Population | Count | Evidence |
| --- | ---: | --- |
| Original register | 3,051 | Distinct audit input hashes |
| Original exact matches at the audit identity boundary | 3,051 | All 3,083 unique attempt IDs including 32 aliases matched SHA-256 of the actual frozen plan string, separator, exact estimator string, separator and supplied preference. R4D and R4E archived fingerprints agreed by ID. |
| Semantic-only reconstructions / missing inputs | 0 / 0 | No unmatched original register case |
| New distinct financial probes | 12 | Four I02 mixed Florida comparisons, four Florida annuity comparisons and four implicit or regular-only Arkansas controls. Six successes and six refusals. |
| Total distinct / emitted attempts | 3,063 / 3,095 | Alias attempts run separately. Repeat builds and focused JUnit executions add no distinct cases. |

**Exactness limit.** There is no complete archive of original serialized owner-plan files or snapshot envelopes for all attempts. Zero claims of byte-identical whole original files. All original *financial probe identities* were verified. The old helper deliberately stabilized generated UUIDs in mixed and positive fixtures by encounter order. The generator uses the same rule and also applies it to the new annuity fixtures. Conditional IDs derive from the fixture name in UTF-8. Plan, session, result and source IDs, acceptance clocks, scratch names, stack locations, compressed container bytes and asynchronous timing are outside the paired financial hash. Original canonical plan and accepted document hashes, occurrence and owner data, posted balances, rule identities and annual details are inside it. Same-run side-effect tests also compare actual serialized role evidence including identities.

Before adding any production source, the R4E-D focused selector passed. The harness ran against the unchanged starting production tree. Its output was preserved separately in ignored `target/b1/stable.jsonl` and repeated with Maven before implementation. A direct check of the archived current observations matched all 3,533 annual rows (3,477 distinct-case years), including exact decimals, the closing reconciliation delta and the bounded exclusion flags. The historical R4D comparison identifies 135 V9 gains. B1 compares against R4E's accepted behavior, not R4D's narrower admission.

A first repeat differed only on Arkansas evidence digests. Trying the possible version-map orders reproduced every differing digest with the same values. The diagnostic evidence writer therefore orders map keys. It leaves all entries, list order, exact values and original canonical documents intact. Production serialization is untouched.

### Permanent outputs

* `target/tax-compatibility.jsonl` records each ID, raw mode, resolved label, independent record, setting and revision, state, plan digest, original helper identity, entry and observation. Failures preserve the primary exception and stage or full funding diagnostic. Controlled failures unwrap the completion wrapper. The original register classification is a reference label. It supplies 93 invalid-input classifications inside the 1,554 non-error refusals. Another 32 are funding shortages and 1,429 are other refusals. Unknown changes cannot pass on aggregate counts alone.
* Calculated rows include actual authority, schema, stamp, input digest, successor facts, annual federal/state amounts and OFF flag, NIIT receipt amount when present, exclusions, MAGI, AGI, RMD, household and individual conversions, Medicare, withdrawals, account debits with purposes and ownership, ending balances, retained growth and balances, investable assets and estate. An absent `niit` key means no receipt. A zero with a non-null `bounded` object has a different scope from strict zero. SHA-256 also covers full retained annual evidence, summary, people, non-investable results, ledger rows and historical replay observations.
* `target/tax-policy.jsonl` joins by ID and separately records intent source or ambiguity, prospective pair, review status, observed entry, admission category and any actual complete and annual versions. It deliberately has no historical authority on refusals. All 12 single and pension preference reversals preserved the corresponding outcome, input digest, financial evidence or refusal diagnostic.
* Paired pre/post SHA-256 of the financial output is `12214408E0F7D9F0381ECD4BE0A3F16C2F52D06271F4A14131509C22C182B30C`. B1 interpretation output SHA-256 is `8C173C467367B64F76E8F991BB986ABF087E890294702BAE8B9A6F440F6D5F8C`. The register and aggregate fingerprint are enforced together. A mismatch requires per-ID investigation against the baseline. Do not regenerate expectations to admit a change.
* The comparison found **zero** lost or added admissions, changed diagnostics, changed schema or authority, ownership, funding, financial or replay differences for the paired scope. Every one of the eight inherited errors remains an execution error. Nothing in the source or test evidence indicates live entry-point changes.

### Commands and build prerequisites

Run in the project root with Temurin 25, IntelliJ Maven and the populated repository-local cache. Maven's test home and JUnit scratch storage isolate the synthetic controllers. Normal test execution regenerates everything after a clean. No generated plans, archive or target directory needs to be tracked.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = "-Dmaven.repo.local=$PWD\.codex-m2\repository"
$b1 = 'TaxPolicyResolutionTest,TaxCompatibilityTest'
& $maven -o $repo "-Dtest=$b1" test
Get-FileHash target/tax-*.jsonl
$recipe = Get-Content R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md
$focused = ($recipe | Where-Object { $_.StartsWith('$focused = ') }).Split("'")[1]
$bounded = ($recipe | Where-Object { $_.StartsWith('$bounded = ') }).Split("'")[1]
& $maven -o $repo "-Dtest=$focused" test
& $maven -o $repo "-Dtest=$bounded" test
& $maven -o $repo test
git diff --check
```

**Compare like resource bytes.** The accepted Windows baseline has CRLF `government-rules-2026.json` (`ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`), LF `niit-2013-v1.json` (`3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c`) and LF `rmd-single-life-v1.txt` (`292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94`). An all-CRLF archive failed at the first V9 case. Git had changed both strict LF resources. This was an environment difference. It did not occur in the paired source tree. The final test preflights the existing rule loaders and exact comparison vintage. A different government digest can be accepted by an existing reader while still changing the financial comparison bytes.

For a new checkout with different line endings, the following isolated export was verified with an empty build directory. It does not rewrite working files or change Git settings. Use the same root variables as above. The explicit copies include this review's untracked Java files. The script assumes the reviewed R4E-D / TAX-CONFIG-A base is available locally.

```powershell
$base = 'e577c89180812a19f4194a51ec89d05d72785a6a'
$work = Join-Path 'target' ('b1-' + [guid]::NewGuid())
$tree = Join-Path $work 'tree'
New-Item -ItemType Directory -Path $tree -Force | Out-Null
git -c core.autocrlf=false archive --format=tar -o "$work/source.tar" $base pom.xml src ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv
if ($LASTEXITCODE) { throw 'Source export failed' }
tar -xf "$work/source.tar" -C $tree
git -c core.autocrlf=true archive --format=tar -o "$work/rules.tar" $base src/main/resources/rules/government-rules-2026.json
if ($LASTEXITCODE) { throw 'Rule export failed' }
tar -xf "$work/rules.tar" -C $tree
$files = @(
    'src/main/java/com/daviddunn/retirementplanner/app/projection/TaxPolicyResolution.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/controller/CompatibilityFixtures.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxPolicyResolutionTest.java'
    'src/test/java/com/daviddunn/retirementplanner/ui/views/CompatibilityLedger.java'
)
foreach ($file in $files) {
    Copy-Item -LiteralPath $file -Destination (Join-Path $tree $file)
}
Push-Location $tree
try {
    & $maven -o $repo "-Dtest=$b1" test
    if ($LASTEXITCODE) { throw 'B1 reproduction failed' }
    Get-FileHash target/tax-*.jsonl
} finally {
    Pop-Location
}
```

## Automated verification

| Run | Classes | Total | Passed | Skipped | Failures | Errors |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Existing focused before | 48 | 884 | 884 | 0 | 0 | 0 |
| Existing focused final | 48 | 884 | 884 | 0 | 0 | 0 |
| B1 focused, including full register | 2 | 23 | 23 | 0 | 0 | 0 |
| R4E-D and pre-existing bounded subset, each | 697 | 6,814 | 6,779 | 35 | 0 | 0 |
| Unchanged bounded selector including B1 | 699 | 6,837 | 6,802 | 35 | 0 | 0 |
| Unfiltered Maven | 730 | 6,986 | 6,938 | 46 | 2 | 0 |

Compared the retained R4E-D and CALC-COMPAT-A bounded logs by class, then compared the candidate with R4E-D. Every pre-existing class retained its test, failure, error and skip counts. Only `TaxPolicyResolutionTest` and `TaxCompatibilityTest` were added. The pre-change and final focused populations also match by class.

**Unfiltered Maven remains red.** All 727 classes from the archived R4E-C unfiltered run retained their counts. The difference from 6,954 is nine existing UI-MODE-A tests in `PlanningModeViewTest` and 23 new B1 tests. Both failing assertion messages matched the archived expected and actual maps exactly, covering 16 plus eight workload hashes. No additional failure or error occurred. Bounded verification passed. No unfiltered pass or certification checkpoint is claimed.

`git diff --check` passed. All six B1 additions are unstaged and untracked. The original modified file and 21 untracked owner files retain their initial hashes. The index remains empty of changes.

The unchanged [R4E-D recipe](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md) defines both existing selectors. Bounded selector SHA-256 including the original CRLF is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The 48 focused classes, two B1 classes and bounded classes overlap. The harness is one JUnit test regardless of how many financial cases it executes. The 22 other tests check interpretation and compatibility boundaries. Two isolated source exports with pinned resources reproduced both output hashes. No tests or performance assertions were disabled.

An intermediate focused run hit a Windows file lock during JUnit temporary-directory cleanup for `ProjectionSnapshotPersistenceTest.federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps[2]`. The failing operation was removal of a temporary settings file after the test body. All 54 tests in that class passed on the unchanged rerun. No financial or historical expectation was adjusted.

The inherited IRMAA errors are the L01 and L03 married-filing-separately probes plus L01, L02 and L03 for each of head of household and qualifying surviving spouse. These remain outside financial correctness certification. The separate performance benchmarks are `StateTaxPerformanceAuditTest.financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. R4E-D records that they reproduced on R4D. No benchmark, expected value or selector changed.

## Outstanding scope, risks and decisions

B1 preserves admissions, failures and first diagnostics including challenged combinations. No approved characterization dimension was dropped. The following are excluded **changes**. Where a broader prior success is unknown, no regression or historical capability is assumed.

| Affected scenarios | Evidence and technical dependency | Later boundary and impact |
| --- | --- | --- |
| Existing legacy and independent desktop plans | Both legacy routes work within scope. Independent controller access is bounded, ordinary fresh Results activation absent. Settings can alter fresh legacy work. The pair omits source scope and eligibility. | B2 parity before B3 settings, consent, defaults, migration, workspace and worker access. No live integration certified here. |
| Ordinary and survivor federal, older cohorts, pension, conditional and standalone Roth combinations | Tested R4E successes and refusals above. Broader history unknown. Require actual death timing, RMD chronology, source classification, elections, ownership and authorized rollover destinations. | FED-COMPAT including IRMAA triage. Opening inherited products require separate payout-policy approval. |
| Retained growth, Brokerage and strict versus bounded NIIT | Existing V9 and omitted-source reporting work on the stated controls. Strict substitution loses coverage. Broader prior support unknown. Need consistent qualification through bracket-fill, funding trials, settlement and evidence. | NIIT-RESTORE after federal parity. No added source, invented gain, assumed basis or earnings. BASIS, INVEST-INCOME and NIIT-COMPLETE cover future basis, distributions, reinvestment and qualification. |
| Estimation and individual states | Existing reviewed single estimates, Michigan independent subset and legacy calculators work on the named probes. No T04 acceptance. Broader history unknown. Require settlement, reviewed matching, source and per-state solver proof. | EST-RESTORE and STATE-RESTORE. Additional jurisdictions need EXPANSION approval. No new state integration or substitution. |
| Integrated analysis and unequal roles | Existing benefit-only scope and historical readers remain. Clone, mode forcing and fingerprint gaps prevent a shared guarantee. Full prior equivalence unknown. | ANALYZER-CORE then SS-RESTORE and MC-RESTORE. No menu, optimizer or fingerprint changes. |
| Historical authorities and reporting | Existing versions only. The fresh register samples V2–9 and eight annual versions. Unsampled historical variants rely on existing tests and readers. Additional semantics need version-specific validation, lifecycle and both Results PDF actions. | Separate approval before new authority, formula, schema, token, default or replay meaning. No recertification of every old format. |
| Insurance, new benefits, licensing and unrelated UI | Existing annuity and qualified principal controls only. No approved new product or entitlement policy. Prior general support unknown. | Separate owner scope. Future availability stays at the UI layer. No licensing infrastructure. |

**Recommended B2 boundary, subject to approval.** Use one scenario-specific capability decision alongside the existing dispatch, bound to immutable financial facts and actual rule identities. Retain independent and implicit provenance through state and NIIT pricing, bracket-fill, every funding trial and capture. Require exact comparisons including negative paths before switching any caller. Keep all old readers pinned. Avoid a new enum for editions or a worker per pair. Defer admission expansion and desktop configuration to their separate phases.

**Owner decisions.** Review B1 evidence and the known unfiltered exceptions before any checkpoint. Authorize B2 separately. Later decide confirmation of ambiguous plans, defaults, rule refresh, comparison policy and any additional historical contract or source treatment. Consider a separate repository line-ending policy review for the strict rule assets. This phase changed no Git configuration, build settings or resource bytes.

## Owner file SHA-256 manifest

The first row was the only modified tracked path. All remaining rows were untracked at entry. Each byte hash was checked again at handoff.

```text
C5B9B55D4F05DBB8632C41A8C9AC56C17A1F39A2E33D80856C7E41F0827F321B  AGENTS.md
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
```

## Certification closure · 14 December 2026

The owner accepted the automated evidence for the read-only B1 resolver and permanent compatibility tests. No production entry point consumes the resolver. Dispatch, admission, financial calculations, persistence, historical authority, defaults, UI and analyzers remain unchanged. No licensing infrastructure was added. No separate native Windows walkthrough was required.

Fresh offline Maven runs using the selectors above passed. B1 passed 23 of 23 and R4E-D passed 884 of 884. The owner required a fresh bounded run for this checkpoint. Its 699 classes matched the prior B1 counts by class, with 6,802 passes, 35 approved skips and zero failures or errors across 6,837 tests. The only additions to R4E-D were the two B1 classes. These populations overlap.

Both fresh characterization runs matched the two SHA-256 values above and all three rule resources matched their required bytes. All 3,051 original financial probe identities matched, with zero missing or semantic-only reconstructions. The 12 controls brought the total to 3,063 distinct inputs and 3,095 attempts including aliases. There were 1,495 successes, 1,560 refusals and eight inherited IRMAA execution errors. No admissions were lost or added. Financial results, refusal diagnostics, ownership, funding, authorities, annual schemas and replay observations matched. Whole historical file identity remains outside this claim.

The archived unfiltered log confirmed the two inherited benchmark failures above. The optional unfiltered run was omitted after bounded verification passed. Independent T04, T02 versus bounded V9, detailed state, desktop and analyzer limitations remain. This checkpoint certifies no live decoupling or expanded capability. B2 remains unstarted and requires separate approval. Further consolidated verification belongs at a separately authorized integration milestone.

All 22 owner files matched the manifest at entry. During verification the owner workspace gained an append-only risk-based testing policy in `AGENTS.md` (new SHA-256 `CDFA8A6C56A24995EB8B83C858DAC1F6FA4B9E86DE44AA95177710780B6C328E`). The original bytes remain intact. The updated file and all 21 unchanged untracked files are excluded from this checkpoint.
