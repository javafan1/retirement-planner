# TAX-CONFIG-B2-B · Live federal execution integration

## Executive summary

**Certified 15 December 2026 for live legacy federal profile selection. Owner-reported native Windows acceptance passed 8/8.** On 14 December 2026 the fresh legacy federal path in `ApplicationController.getCurrentProjection` began consuming the shared federal profile. One decision now serves prospective characterization and live selection. The controller maps the profile to existing workers. Their admission checks, first refusals, formulas, funding, errors and evidence remain authoritative.

Implementation verification passed 110 focused tests and one permanent harness test. All three ordered comparison streams matched the certified SHA-256 values byte-for-byte. The 3,063 distinct inputs retained 1,495 successes including 135 V9 results, 1,560 refusals including 32 funding shortages, and eight inherited IRMAA execution errors. There were zero unexplained mismatches. This is bounded evidence for selection parity. It does not certify new financial eligibility, universal numerical correctness or a completed mode migration.

The [Windows checklist](#native-windows-acceptance) uses seven prepared synthetic plans. No production changes to independent or state-enabled execution, pricing, admission, persistence, history, reporting, analyzers or licensing were made. B2-C has not started.

## Starting repository and evidence identity

Branch `main`, HEAD, local main, origin/main and the live remote main all resolved to `ebab0813a80b4e20292c009be7aca26012752ed2`. Local tag objects and peeled commits agreed with `git ls-remote origin`. B2-A has the B1 commit as its parent. Its annotated certification and accepted report identify the inactive shared decision and the same baseline counts.

| Tag | Annotated object | Peeled commit |
| --- | --- | --- |
| aledrix-tax-config-b2-a-certified | 7d32661f6fffe0ede2fc72e15a73cb9c7513ffd1 | ebab0813a80b4e20292c009be7aca26012752ed2 |
| aledrix-tax-config-b1-certified | 7d80e0a0a28b0c3ba3c8327ef3fd4321745370ec | 62cb0639e1f4b1ff21611ce3e1ef5cc4d7b05752 |
| aledrix-tax-config-a-audit-complete | d4e1a6021f13f37e48059c151410b900eca067f3 | e577c89180812a19f4194a51ec89d05d72785a6a |
| aledrix-restore-r4e-certified | 2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47 | a7a9c8013e68b191ed2650701b9b8148357f4421 |

The starting index had no changes. Only AGENTS.md was modified, with 21 untracked owner files. The [entry manifest](#owner-file-manifest) records them all. Root AGENTS.md contained the risk-based testing policy and the working copy also included scope, reuse, withdrawal and Git rules. No applicable override or nested instructions were found. Selection-only changes call for focused financial, lifecycle and historical checks plus permanent compatibility verification. Consolidated B2 remains the next full bounded milestone.

Before editing, the source, tests, fixture register and build matched B2-A. Its src tree was `6c920d4136f0c7e043a992e64ecbf2129348ab6e`, pom.xml blob `7d461b7c98d95ea6349a7b922332eeeed0273981` and compatibility CSV blob `bb280164cea271f111a1e897b544510f900b0c05`. All five B2-A tested Java file hashes matched its integrity appendix. All three saved JSONL hashes matched before the fresh run. The B1 to B2-A diff added the two prospective classes, their observer and tests, extended TaxCompatibilityTest and changed policy/documentation only. B1 fixtures, worker implementations, oracles, dependency declarations, build and rules were unchanged. Offline Maven used the project cache.

| Resource under src/main/resources/rules and target/classes/rules | Verified SHA-256 |
| --- | --- |
| government-rules-2026.json | ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2 |
| niit-2013-v1.json | 3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c |
| rmd-single-life-v1.txt | 292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94 |

No resource discrepancy. No Git line-ending, attributes or resource edits. Git warned about future LF to CRLF conversion of the two shared Java files. Maven emitted existing native-access, module and compiler warnings. None caused failures.

## Reuse audit and implementation

Reviewed the [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [roadmap](docs/Roadmap.md), [mode audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), [inventory TC0041–44](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv), [migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md), [B1](TAX-CONFIG-B1-CANONICAL-FINANCIAL-POLICY-RESOLUTION-AND-COMPATIBILITY-CHARACTERIZATION.md), [B2-A](TAX-CONFIG-B2-A-SHARED-FINANCIAL-CAPABILITY-RESOLUTION.md), [matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md), [register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) and [R4E-D](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md). The source trace confirmed that the canonical policy, federal predicates, execution factories, evidence contracts and test builders were reusable. The shared selector was private to full prospective inspection. The missing piece was live access to just that decision with the actual engine and revision. No new financial service or algorithm was needed.

### Exact file scope

Paths below are relative to `src/main/java/com/daviddunn/retirementplanner/` for production and `src/test/java/com/daviddunn/retirementplanner/` for tests.

| File | Change |
| --- | --- |
| ui/controller/ApplicationController.java | +11 / −17. Replaced the ordered predicate tree with an exhaustive worker mapping. Clarified the detached versus live plan comment. |
| app/projection/FinancialCapabilityResolution.java | +19 / −7. Added legacyFederalProfile using TaxPolicyResolution.fresh and the supplied engine. Deferred loading the full diagnostic rule set until inspection so ordinary dispatch does not acquire new frozen-resource prerequisites. |
| domain/projection/FederalRetirementCapability.java | +14 / −4. Shared one select implementation. The live overload defers the final retirement query until needed. Inspection supplies its existing decision. |
| ui/controller/LiveFederalCapabilityTest.java | New. 17 controller tests observing selection, workers, rule identities, stale work, history and isolation. |
| TAX-CONFIG-B2-B-LIVE-FEDERAL-EXECUTION-INTEGRATION.md | This root report and native checklist. |

The three production files total +44 / −28 lines. The count of independent outer federal selection trees fell from two to one. There is no fallback retry, shadow dispatcher, new persisted choice or additional product mode. CompleteProjectionSnapshot, ProjectionEngine, pricing, conversions, withdrawals, persistence, historical readers and the permanent harness were untouched.

### Former controller predicates and current precedence

Previously the controller computed SEP/SIMPLE and pretax inventory flags, gated on raw Advanced with state OFF, called the bounded and designated predicates, scanned for Traditional governmental 457(b), tested supported federal composition and passed inventory flags to the IRA factory. All those federal profile decisions left the controller. It retains the existing fresh-entry and cache guards, state branch, owner-accessible engine choice, execution, summary, validation, snapshot capture and guarded publication. The federal Traditional check inside the enabled detailed branch has a separate purpose and remains intact.

| Shared decision in order | Existing controller mapping | Distinct scenarios / accepted |
| --- | --- | ---: |
| BOUNDED_NIIT via requiresBoundedFederalNiit | freezeAdvancedBoundedNiit(document), V9 | 150 / 135 |
| DESIGNATED_ROTH via requiresFrozenAdvancedRothEmployer | freezeAdvancedRothEmployer(document), V8 | 37 / 8 |
| SEP_SIMPLE via hasSepSimpleIra | freezeAdvancedIra(document, true), V6 | 32 / 22 |
| PRETAX_EMPLOYER when the qualifying branch has a pretax employer plan | freezeAdvancedIra(document, false, true), V7 | 26 / 17 |
| IRA in the remaining qualifying branch | freezeAdvancedIra(document), V5 | 34 / 19 |
| ORDINARY including Basic and omitted legacy mode | engine.projectFederalOnly(executionPlan), V2 | 855 / 612 |

Only genuine legacy Advanced inputs can select a frozen worker. Qualifying after SEP/SIMPLE means a Traditional governmental 457(b) or FEDERAL_COMPOSITION_SUPPORTED from federalOnlyRetirementDecision. The live ordering short-circuits at 457(b) as before. A lone ordinary 401(k) can stay V2. SEP/SIMPLE plus a pretax employer already selects V9 before either narrower family. Existing predicates retain positive Brokerage, opening cash with return, mixed families, applicable Roth exposure, effective deaths, chronology, horizon, election, ownership, opening obligations and cohort tests. Future retained growth alone does not force V9.

### Coherent binding and refusal order

1. The controller captures the committed tax preference including revision. Restored and independent plans bypass live federal selection. Enabled estimator, Arkansas and detailed routes stay separate. The fresh run retains the plan reference, source revision, epoch, session identity, details inputs and canonical frozen document.
2. The existing detached legacy graph comes from that document, including conditional benefits, raw mode or absence, accounts, planning assumptions, conversions and non-investable assets. B1 interprets that same graph and captured preference. The shared entry checks its legacy OFF precondition. No other mutable setting is read for selection. Estimator review is inapplicable under OFF. The established estimator binding and prospective Inputs capture keep review separately from canonical plan bytes where applicable.
3. The live selector queries the chosen engine, including existing owner-accessible treatment. The ordinary worker receives that same plan object. Frozen workers receive the identical document and bind the existing certified bundled government, NIIT and beneficiary rules through their original factories. Government RMD rules drive profile queries. NIIT and beneficiary pricing tables are worker inputs, not additional eligibility gates. Tests compare decoded worker documents and all three digests against prospective evidence. The ordinary route keeps its existing bundled rules and receipt contract.
4. Full prospective inspection still records retirement and source restrictions. Live selection does not run checkSuccession, preempt worker source validation or reject a diagnostic boundary. FrozenAdvancedIraInputs.execute and projectFederalOnly retain detailed worker checks, including successor authority, receiving accounts, rollovers, RMDs, qualification, pricing, funding and settlement. Failures do not trigger a second selection.
5. Completed evidence, summary and chart are prepared before publication. The settings lock checks the captured Boolean and revision, including OFF → ON → OFF. Plan identity, revision, epoch and canonical bytes must still match. Shortfalls publish only the structured failure. Refusals and execution exceptions retain their original types and messages. A synchronous federal run has no separate cancellation job. Existing invalidation and asynchronous cancellation guards remain intact.

## Compatibility and numerical results

The permanent TaxCompatibilityTest runs the original 3,051 distinct register inputs plus 12 controls with 32 additional alias attempts. CapabilityComparison resolves the synthetic request before Session.observe invokes the production controller. The prediction does not read execution output. Both now intentionally share the profile predicate. Independent protection comes from the fixed register, original numerical oracles and the ordered B1 fingerprints covering each scenario, including authority, annual and ledger evidence, replay, exception and refusal data. The full streams cover all 3,095 attempts. No expected file was regenerated or weakened.

| Fresh target stream | SHA-256, identical to entry and certification |
| --- | --- |
| tax-compatibility.jsonl | 12214408E0F7D9F0381ECD4BE0A3F16C2F52D06271F4A14131509C22C182B30C |
| tax-policy.jsonl | 8C173C467367B64F76E8F991BB986ABF087E890294702BAE8B9A6F440F6D5F8C |
| tax-capability.jsonl | B0499C5F60E025716D84BDA3EA00FEE47DD9E9827BD90E30B0E8B01584584D26 |

| Distinct classification | Count |
| --- | ---: |
| EXACT_FAMILY | 1,495 |
| EXACT_BOUNDARY | 803 |
| NON_EQUIVALENT_T02 | 4 |
| EARLIER_GUARD | 73 |
| WORKER_RESTRICTION | 304 |
| POST_SELECTION_REFUSAL | 344 |
| FUNDING_SHORTFALL | 32 |
| EXECUTION_ERROR | 8 |
| Unexplained | 0 |

The six refusal classifications sum to 1,560. No eligibility exchange, first-guard change, shortfall conversion or metadata drift was found. The accepted complete counts are V2 1,015, V3 74, V4 205, V5 19, V6 22, V7 17, V8 8 and V9 135. V9 retained 81 schema-16 and 54 schema-20 results. Florida L03 all18Owner, all18Ben, all18SpouseDiesOwner and all18SpouseDiesBen all retained V9/schema 20. All four matching I02 controls retained the independent SpousalIraRmdUnavailable refusal with MODE_INTEGRATION_UNAVAILABLE. The same requested OFF/ON pair does not imply the same execution contract.

### Household, products and income

| Household | Inputs | Accepted |
| --- | ---: | ---: |
| Single | 1,629 | 964 |
| Married both survive | 276 | 156 |
| Primary dies first | 787 | 293 |
| Spouse dies first | 371 | 82 |

The unchanged register and B2-A characterization cover pre- and post-RBD cases, Owner and Beneficiary in both directions, separate original and effective payees, primary and spouse ownership, joint taxable succession and Roth transfers. Applicable retirement cases retain prior obligations, scheduling, cutoff, source and receiving-account restrictions. Ordinary withdrawals retain the owner-accessible assumption. Actual employer access restrictions and early-distribution penalties are outside the model. Access does not imply legal availability, penalty exemption or conversion or rollover authority.

Each of the 18 original products had isolated cases and participated in mixed coverage. Counts below are accepted / isolated inputs across all routes. They do not imply blanket product admission.

| Products | Accepted / inputs in the same order |
| --- | --- |
| Traditional IRA, Rollover IRA, SEP IRA, SIMPLE IRA | 586/1,004 · 13/32 · 10/38 · 9/32 |
| Traditional 401(k), 403(b), governmental 457(b) | 17/38 · 13/32 · 9/32 |
| Roth IRA, Roth 401(k), Roth 403(b), Roth governmental 457(b) | 14/34 · 14/34 · 7/28 · 7/28 |
| Brokerage, Checking, Savings, Certificate of Deposit | 16/35 · 136/191 · 24/29 · 21/29 |
| Money Market, Treasury Bills, Taxable Other | 21/29 · 21/29 · 24/29 |
| Separate inherited Traditional IRA and inherited Roth IRA openings | 0/28 each |
| Multiple accounts | 533/1,304 |

Ordinary and survivor pensions, classification, Social Security, annuities, age/date/death triggers, taxable recurring and lump-sum receipts, qualified life principal, recipients, conversions, RMDs, cash funding and retained growth remain covered by unchanged evidence. In the preserved B2-A breakdown 28 of 141 positive survivor-term cases succeeded, as did 264 of 531 Social Security cases, 92 of 290 taxable conditional cases, 31 of 71 qualified life cases and 36 of 74 annuity cases. These groups overlap. No new source or beneficiary qualification was inferred.

Legacy omission and independent explicit OFF retained 638 and 152 accepted cases without NIIT receipts. Strict modeled zero/positive counts were 552/18 and bounded zero/positive were 134/1. Unclassified Brokerage income and gains, cash growth and retained growth remain excluded under the bounded contract. Unknown basis stays unknown. Taxable income, MAGI, NIIT and dependent outcomes may be understated. No gains, taxable distributions, reinvestment or new selectable NIIT mode were introduced.

### Original numerical controls

| Fixture | Fresh preserved observations |
| --- | --- |
| MixedFederalRestorationTest.mixed, all four combinations | 2040 RMD and AGI $72,000 each, federal $4,280. Three 2041 designated Roth transfers total $475,000. The positive-return variant credits $3,264.26 of retained growth once. |
| preRbd | 2034 death. First $15,000 survivor RMD in 2037 for Owner and 2035 for Beneficiary. |
| cutoff | $50,000 RMD, $0 conversion, $1,780 federal. |
| fundedSurvivor | $40,000 RMD, $20,000 conversion, $60,000 MAGI. Joint Brokerage under spouse authority funds $12,434.80 spending and $2,840 tax, leaving $84,725.20. |
| BoundedNiitProjectionTest.positiveNiitFixture | $5,760 recognized investment income, $300,000 MAGI, $218.88 NIIT and $49,686.88 federal. |
| L02-CA-estCA and L04-AZ-arizona | California reviewed 4% estimate $1,800.95. Arizona detailed $5,020 federal and $1,097.50 state. |

The mixed test invokes the controller for the all-product cases and uses the original direct frozen worksheets for several other anchors. The permanent harness independently exercises the live controller and protects the corresponding annual and retained observations. No dates or expected amounts changed.

## Lifecycle, history and unaffected entries

The test-only engine probe observes the existing bounded predicate on the shared call stack and delegates to its real implementation. A direct controller predicate tree would fail this check. Tests also check ordinary object identity, actual accepted versions, document and rule identities, no second selection on a cache hit, plan edits, stale revision alone, unannounced document change, preference round trip, invalidation alone, recalculation, refusal originating inside V9, insufficient funds and IRMAA errors. The test uses reflection to install its observer and depends on the current engine field and call structure. Production has no test hook.

Accepted Current and Baseline reopen with their own IDs and no live selection. Fresh tests cover Save, Save As, reopen, both Swap directions, role-specific ledger and payee evidence, stale restoration, invalid baseline capture, tampering and bounded replay in a separate JVM and with bundled rules hidden. Bounded history also tests direct PDF export. Historical readers, canonical documents, authorities V1–V9, annual schemas, digests and original analysis contracts are unchanged. V1 is outside the new fresh-success population. Historical coverage here is selected replay plus prior unchanged reader evidence, without claiming byte identity of entire saved files or a fresh native PDF exercise.

The non-federal entries retained estimator 74/278, independent 205/666, individual detailed 268/715, shared zero 130/237 and controlled Arkansas 5/33 accepted. All six independent representations, opposite preferences, raw-profile restrictions, implicit annuity behavior, estimator review, unavailable jurisdictions and private solver restrictions remain. Independent plans still require their controlled worker. Normal independent desktop Results was not activated. No detailed state calculator was replaced. Cancellation and late completion were checked at the existing controlled boundary.

## Risk-based verification

**Implementation testing** used IntelliJ bundled Maven 3.9.9 offline, Temurin 25.0.4.1 and the workspace repository on Windows. All three commands succeeded with zero JUnit failures, errors or skips. Test counts are separate from scenarios.

| Class or selected methods | Passed | Why |
| --- | ---: | --- |
| LiveFederalCapabilityTest | 17 | Live path and stale-publication controls above |
| FinancialCapabilityResolutionTest | 37 | Shared selector, precedence, diagnostics and isolation |
| FederalRetirementFoundationTest | 5 | Federal refusal and both-direction/election replay |
| MixedFederalRestorationTest | 16 | All products, succession, funding, controls and swaps |
| BoundedNiitProjectionTest | 10 | Bounded pricing, exclusions, growth, bracket feedback and shortage |
| FederalOnlyDesktopHistoryTest | 7 | OFF, preference, tamper, reopen and mixed history |
| BoundedNiitHistoryTest | 2 | Frozen V9 lifecycle and evidence mutation |
| MixedFederalHistoryValidationTest | 1 | Combined authority, payee and receipt integrity |
| ApplicationControllerTest | 4 | Readiness, revision, replacement and baseline |
| TaxPolicyResolutionTest selection | 1 | V4 versus legacy roles after preference change and swaps |
| ArkansasControlledWorkflowTest selection | 3 | Canceled work, stale preference, supersession and edits |
| AccountProjectionLedgerTest selection | 3 | Both Roth recipients and restored roles |
| ProjectionSnapshotPersistenceTest selection | 2 | Stale restoration and failed or canceled capture |
| ProjectionSwapTest selection | 2 | Single and married double swaps |
| TaxCompatibilityTest | 1 | Permanent register, prospective comparison, policy, historical and financial fingerprints |

### Reproduction

From the project root with the populated project cache. The 17 new tests ran first, followed by 93 selected existing tests and a single harness execution. Each line invoking Maven ran separately with exit code checked. The logs below and Surefire XML under `target/surefire-reports` are disposable.

```powershell
$mvn='C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo='-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
& $mvn $repo -version
& $mvn -o $repo '-Dtest=LiveFederalCapabilityTest' test *> target/b2b-live.log
& $mvn -o $repo '-Dtest=FinancialCapabilityResolutionTest,FederalRetirementFoundationTest,MixedFederalRestorationTest,BoundedNiitProjectionTest,FederalOnlyDesktopHistoryTest,BoundedNiitHistoryTest,MixedFederalHistoryValidationTest,ApplicationControllerTest,TaxPolicyResolutionTest#acceptedRolesRemainIndependentAfterPreferenceChangeAndBothSwaps,ArkansasControlledWorkflowTest#changedTaxPreferenceRejectsControlledPublication+cancellationBeforeExecutionAndDuringAnnualWorkPreservesAcceptedHistoryAcrossSaveAs+editsSupersessionAndPlanReplacementCannotCommitLateResults,AccountProjectionLedgerTest#ledgerReadsTheSelectedFrozenRoleAfterReopenAndSwap+rothEmployerRecipientRemainsDistinctFromOriginalOwnerAfterTransfer,ProjectionSnapshotPersistenceTest#queuedRestorationCannotAttachToAnotherPlanOrReplaceANewAcceptedRun+baselineCaptureRejectsStaleInputsAndRetainsOriginalThroughFailuresAndCancellation,ProjectionSwapTest#exactDoubleSwapRestoresInputsResultsAllThirteenChartsAndAnnotations' test *> target/b2b-focused.log
& $mvn -o $repo '-Dtest=TaxCompatibilityTest' test *> target/b2b-compatibility.log
Get-FileHash target/tax-*.jsonl -Algorithm SHA256 | ForEach-Object { $_.Hash+"  "+(Split-Path $_.Path -Leaf) }
$all=Get-Content target/tax-capability.jsonl -Encoding UTF8 | ForEach-Object { $_ | ConvertFrom-Json }
$rows=$all | Where-Object { !$_.alias }
$all.Count; $rows.Count; ($rows.fingerprint | Sort-Object -Unique).Count
$rows | Group-Object comparison | Select-Object Name,Count
$rows | Group-Object outcome | Select-Object Name,Count
$rows | Group-Object authority | Select-Object Name,Count
$rows | Where-Object { $_.id -match '^(L03|I02)-FL-all18' } | Format-Table id,entry,comparison,authority,schema,result
$rows | Where-Object { $_.candidate -eq 'FEDERAL' } | Group-Object {$_.federal.profile} | ForEach-Object { $_.Name+" "+$_.Count+" "+@($_.Group | Where-Object authority).Count }
$rows | Group-Object observedNiit | Select-Object Name,Count
git diff --check
git diff --cached --name-status
git status --short --branch -uall
```

**Reused evidence** comes from the B2-A and B1 certification closures linked above. B2-A had 116 focused passes including 37 capability tests and one harness pass. B1 had 884 prior focused passes and 6,837 bounded tests with 6,802 passes, 35 approved skips and zero failures or errors. The selectors and results are recorded in those reports. These populations overlap the fresh work. Earlier evidence supports unchanged components and baseline identity only.

**Deliberately omitted** were a second baseline harness, a repeat of the entire B2-A or 884-test selection, full bounded regression and an unfiltered suite. The only production change is profile selection and its binding. Shared financial execution, formulas, history, persistence, state execution and build did not change. No unexplained failures or differences triggered escalation. No new retained event, schema or report workflow required fresh full PDF certification. Analyzers, licensing, migration and user controls did not change. Reserve full bounded regression for consolidated B2 unless risk changes.

The inherited unfiltered failures remain `StateTaxPerformanceAuditTest.financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `StateTaxPerformanceAuditTest.illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. The eight IRMAA errors concern married filing separately, head of household and qualifying surviving spouse. They remain observed execution errors. No skip, expectation or benchmark was altered. No unfiltered pass is claimed.

## Native Windows acceptance

**Completed by the owner.** The [certification closure](#certification-closure) records the results. The original checklist follows for reproduction. Use disposable copies of the seven JSON files in [target/b2b-windows](target/b2b-windows/). These were generated from the permanent builders, saved and reloaded with JsonRetirementPlanRepository, and matched to the original register fingerprints. Use this directory for acceptance. A preliminary disposable set under target/b2b-acceptance used a pension refusal whose desktop alert is generic. The final set uses an explicit succession warning instead.

Record the original global tax preference and restore it afterwards. For each file use **File → Open**, **View → Planning Mode & State Taxes**, verify the stated mode, residence and treatment and Apply any change. Use **View → Results Summary → Recalculate Projection**, then **View Yearly Details** and **View → Account Projection Ledger** for the stated year and role. OFF means **State Taxes OFF**. Keep the saved dates and balances. Do not change a separate NIIT setting. Compare values at displayed precision. Record the accepted ID where shown. A previous result alone cannot pass a fresh run. Fail any unexpected warning, new result on refusal, wrong payee, missing evidence, changed amount or stale identity.

| Check and file | Settings and actions | Pass criteria |
| --- | --- | --- |
| 1. Ordinary single · [L01-MI-single](target/b2b-windows/L01-MI-single.json) | Basic Mode, Michigan, OFF. Recalculate and inspect 2026. | Federal about $1,945.65, state $0, RMD $0, ending investable $465,619.55. Primary IRA debit, no modeled NIIT. |
| 2. Mixed V9 · [L03-FL-all18Owner](target/b2b-windows/L03-FL-all18Owner.json) | Advanced Mode, Florida, OFF. Primary dies in 2040, Spouse as Owner. Inspect 2040 and 2041. Keep this copy for check 3. | 18 products, 20 occurrences. 2040 RMD and AGI $72,000, federal $4,280, state $0. Results identifies modeled NIIT and exclusions. Three 2041 designated Roth transfers total $475,000 to the spouse. Owner rollover treatment and 2041 RMD $92,035.59. |
| 3. Edit, recalculate, reopen and swap | On check 2 use **File → Save As** to a new working file, **File → Save Current as Baseline**, then **View → Assumptions → Spousal Retirement Account Inheritance**. Change only to **Spouse as Beneficiary**, Apply, recalculate and **File → Save**. Exit and reopen the working file. Inspect both ledger roles before recalculating. In Results Summary use **Swap Current and Baseline**, save, swap back and save. | Fresh Beneficiary Current and frozen Owner Baseline have distinct IDs. Both keep the 2040 figures. Beneficiary retains original employer minimums and 2041 RMD $103,405.39. Owner has $92,035.59. Both retain $475,000 Roth transfers. Reopen restores the saved pair. Swap moves IDs, election, RMD and ledger together and back without a new calculation. |
| 4. Reverse mortality · [L03-FL-all18SpouseDiesBen](target/b2b-windows/L03-FL-all18SpouseDiesBen.json) | Advanced Mode, Florida, OFF. Spouse dies in 2040, Spouse as Beneficiary treatment. Recalculate. | Same 2040 $72,000 RMD and AGI, $4,280 federal, $0 state. In 2041 the surviving primary receives the $475,000 Roth transfers. Beneficiary RMD $103,405.39. Original spouse occurrences remain distinguishable. |
| 5. Brokerage · [L03-FL-funded](target/b2b-windows/L03-FL-funded.json) | Advanced Mode, Florida, OFF. Inspect 2040 and joint Brokerage. | RMD $40,000, conversion $20,000, MAGI $60,000. Joint original, spouse effective. Spending $12,434.80 plus tax $2,840 leaves $84,725.20. |
| 6. Positive NIIT · [L03-FL-positive](target/b2b-windows/L03-FL-positive.json) | Advanced Mode, Florida, OFF. Inspect 2030, hover the scope label and use Results **View PDF** for the Federal NIIT line if needed. | MAGI $300,000, NIIT $218.88 included in $49,686.88 federal tax. Brokerage funds that tax, with Brokerage gains still excluded. The underlying recognized annuity amount is $5,760. |
| 7. Existing refusal · [L03-MI-couplePrimaryDiesCondDeath](target/b2b-windows/L03-MI-couplePrimaryDiesCondDeath.json) | Advanced Mode, Michigan, OFF. Recalculate with the stored death-triggered benefit. | Spousal IRA RMD treatment unavailable in 2027 because federal-only survivor succession does not support conditional benefits. No successful ID, partial annual table or new accepted ledger. |
| 8. Detailed state · [L04-AZ-arizona](target/b2b-windows/L04-AZ-arizona.json) | Advanced Mode, Arizona, Detailed State Calculations. Recalculate and inspect 2026. | $60,000 conversion, $5,020 federal, $1,097.50 state, $6,117.50 tax funding from Checking. Arizona state evidence, no federal-only label. |

### Recreating the disposable inputs

If target is cleared, run the live test command above and use a fresh output folder. Compare the printed fingerprints to the register's Frozen probe SHA256 column. Generated file identities are disposable.

```powershell
$out='target/b2b-windows'
if (Test-Path -LiteralPath $out) { throw 'Choose a fresh output directory.' }
New-Item -ItemType Directory -Path $out | Out-Null
$xml='target/surefire-reports/TEST-com.daviddunn.retirementplanner.ui.controller.LiveFederalCapabilityTest.xml'
$cp=([xml](Get-Content -Raw $xml)).testsuite.properties.property |
    Where-Object name -eq 'java.class.path' | Select-Object -ExpandProperty value
if (!$cp) { throw 'Run LiveFederalCapabilityTest first.' }
@'
package com.daviddunn.retirementplanner.ui.controller;
import java.nio.file.*;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
class Inputs {
    public static void main(String[] args) throws Exception {
        var root = Path.of(args[0]);
        var repo = new JsonRetirementPlanRepository();
        var fixtures = new CompatibilityFixtures(Files.createDirectory(root.resolve("scratch")));
        for (var id : new String[]{"L01-MI-single", "L03-FL-all18Owner", "L03-FL-all18SpouseDiesBen",
                "L03-FL-funded", "L03-FL-positive", "L03-MI-couplePrimaryDiesCondDeath", "L04-AZ-arizona"}) {
            var scenario = fixtures.create(id);
            var file = root.resolve(id + ".json");
            repo.save(scenario.plan(), file);
            var doc = CompleteProjectionSnapshot.freeze(repo.load(file));
            if (!doc.equals(CompleteProjectionSnapshot.freeze(scenario.plan()))) throw new AssertionError(id);
            System.out.println(id + " " + CompleteProjectionSnapshot.digest(doc + "|null|" + scenario.enabled()));
        }
    }
}
'@ | Set-Content -Encoding Ascii "$out/Inputs.java"
javac -proc:none -cp "$cp" -d $out "$out/Inputs.java"
if ($LASTEXITCODE) { throw 'Fixture compilation failed.' }
java -cp "$out;$cp" com.daviddunn.retirementplanner.ui.controller.Inputs $out
if ($LASTEXITCODE) { throw 'Fixture generation failed.' }
```

## Remaining dependencies and proposed B2-C

**Recommendation only.** Carry one run-specific explicit NIIT choice through the existing federal pricing and settlement path in a single coherent change. Keep legacy omission distinct from explicit OFF, and model strict or bounded ON under their existing authorities. Neither scope adds a third selectable mode. Bind the actual rules and source inventory once. Preserve compatibility provenance and the original replay paths. Require separate owner approval before implementation.

1. Trace ProjectionEngine.modelsNiit, validateProjectionInputs and annual source construction together. FinancialCalculationPolicy still infers from raw mode, annuities and annual attribution. Explicit mode currently changes whether a legacy financial-mode receipt is emitted. Simply setting ON could change historical evidence. Keep legacy receipts and unchanged implicit behavior.
2. Propagate the same choice, rule identity and applicable BoundedNiitAuthority through TaxFundingCalculator construction and copies. Check forBoundedFederalNiit, withFrozenLegacyNiitRules, withFrozenNiitRules, withNiitMode, withCanonicalTrialReceipts and withoutStateLocalTax. Legacy frozen rules currently leave explicit mode absent. Reuse existing binding, without opening independent V4 or enabling another state route.
3. Bind RothConversionBracketFillCalculator to the same funding calculator for its initial price and iterative conversion trials. ProjectionEngine currently injects it for state-disabled or explicit runs and otherwise has a default constructor path. Preserve authoritative Social Security, pension, RMD, actual conversion capacity, conditional source and withdrawal attribution. A one-pass bracket price would miss taxable funding feedback.
4. Keep TaxIncomeAttribution, FederalTaxCalculator and NetInvestmentIncomeTaxCalculator consistent in every gross-up iteration and final repricing. Preserve recognized interest and taxable annuity inputs, retirement exclusions, taxable MAGI effects, unknown-basis treatment and unsupported-source refusals. ProductionStateTaxService must receive the corresponding federal price on each applicable state trial and final call. OFF still bypasses it. Keep estimator and Arkansas solver contracts separate and unchanged unless explicitly authorized.
5. Reconcile actual allocated tax debits against priced source, owner, purpose, succession and taxable evidence. Preserve cash settlement, shortfalls, final federal liability, MAGI, Medicare premium feedback and retained growth. Bind annual Brokerage, cash and retained exclusions to the final NIIT receipt. Verify IncomeSourceAttribution, RetainedProjectionSnapshot, complete capture, reporting and replay against the same frozen policy. Keep all V1–V9 readers on original contracts. Do not silently change a receipt or introduce a replacement authority.

Test trial/final equality, conversion feedback, omitted/OFF/zero/positive distinctions, thresholds, unsupported sources, both household shapes, mixed succession, Brokerage and state controls together. Keep source qualification restoration separate from selection and pricing propagation. Broader cost basis, investment income and reinvestment require distinct approved financial semantics.

### Existing limitations and scope ownership

All boundaries below predate B2-B. No working admission was removed in the protected population. Prior operation outside reviewed evidence is unknown. These are current limitations, with future work subject to owner approval. None is a new permanent product restriction.

| Affected scenarios and existing evidence | Dependency and completion impact |
| --- | --- |
| Implicit modes, annuity inference, independent raw requirements and desktop Results | Existing policy compatibility, controlled V4 and explicit legacy guards remain. TAX-CONFIG-B must prove equivalent execution and evidence before removing further raw-mode checks, migrating inputs or exposing configuration. Licensing remains deferred. |
| Older cohorts, standalone Roth succession, conditional survivor combinations, inherited openings and beneficiary conversion limits | FED-COMPAT must review chronology, opening obligations, schedules, receiving accounts, authorizations and missing distribution semantics. Preserve currently working combinations. No inherited-opening restoration is certified. |
| Pension and survivor qualification, taxable conditional benefits, retained growth and excluded investment sources | FED-COMPAT and NIIT-RESTORE need source and receipt proof. BASIS, INVEST-INCOME and NIIT-COMPLETE cover later recognition. Comprehensive insurance modeling has no approved implementation here. |
| Estimator marriage, filing, funding, account and T04 restrictions, detailed succession, independent Michigan and unavailable jurisdictions | EST-RESTORE and STATE-RESTORE need their original solver, jurisdiction and history evidence. Additional calculators belong to EXPANSION. No substitution or six-pair universal admission. |
| Analyzers and comparison | ANALYZER-CORE can reuse shared selection on each isolated financial revision and actual scenario context. Rebind death dates, exact horizons, strategy overrides, ownership, paths, rules and settings before each applicable run. A configured document alone cannot key run-only variations. Preserve copying, fingerprints, cancellation, comparison roles, restrictions and historical results. Social Security benefit-only analysis stays separate. SS-RESTORE and MC-RESTORE remain future work. |
| IRMAA lookup errors and two performance fingerprints | Existing gaps need separately approved filing-status/rule and benchmark investigation. No repair scheduled or broad clean-suite claim. |

**Owner decision** — The owner accepted B2-B and authorized certification and GitHub publication. B2-C requires separate authorization.

## Integrity appendix

Tested source SHA-256 values for subsequent verification follow.

```text
9C8C78C3D985DF4602E96BDB543AB940B8800482FE7040681D5B56D63DABE7B8  FinancialCapabilityResolution.java
416E839EE2527E0D14E5534C7AB39FB937A51AB22A0601221D4790D3B4D6CEC7  FederalRetirementCapability.java
1A087AC40337D386CAA825FE503218CF4155005164264A766A3F394812BAD010  ApplicationController.java
D28A938C779DFC026D17EC17C7903336971BDCC37D41EF99D1D704714F300DCD  LiveFederalCapabilityTest.java
```

### Owner file manifest

Pre-existing modified AGENTS.md and 21 untracked files, SHA-256 captured before work and checked again at handoff. All 22 matched. At implementation handoff the tree added the three unstaged production modifications and two new untracked files listed in Exact file scope. The index was unchanged at handoff. Maven outputs and acceptance inputs are ignored.

```text
CDFA8A6C56A24995EB8B83C858DAC1F6FA4B9E86DE44AA95177710780B6C328E  AGENTS.md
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

## Certification closure

On 15 December 2026 the owner accepted B2-B. Certification covers only the replacement of the controller’s duplicate legacy federal selection logic with the shared selector. Existing workers retain admission, refusal order, pricing, funding and historical authority. Bounded V9 retains precedence. Independent V4 and state-enabled execution remain unchanged. The three existing production files include a private nested `Bundled` class for deferred rule loading. No top-level production class was added.

### Owner-reported native Windows acceptance

1. Ordinary federal-only projection: PASS
2. Mixed all-18 account V9 projection: PASS
3. Edit, recalculate, reopen and History Swap: PASS
4. Reverse mortality direction: PASS
5. Brokerage spending and tax funding: PASS
6. Genuine positive NIIT: PASS
7. Existing financial refusal: PASS
8. Unaffected detailed state calculation: PASS

Total: 8 passed, 0 failed.

### Evidence reused at certification

All four tested Java SHA-256 values in the integrity appendix matched. The source inventory against B2-A showed no intervening changes to tests, fixtures, build configuration, dependencies or rules. All three rule hashes matched in source and compiled resources. The saved financial compatibility, financial policy and capability characterization streams matched all three [recorded fingerprints](#compatibility-and-numerical-results). The saved classifications confirmed 3,095 attempts, 3,063 distinct scenarios, 1,495 successes including all 135 V9 successes, 1,560 refusals, eight inherited IRMAA execution errors and zero unexplained mismatches.

The implementation passed 110 focused tests (17 new and 93 existing) and one permanent harness test with zero JUnit failures, errors or skips. The earlier B2-A and B1 populations above overlap. No tests were repeated at this checkpoint. Unchanged tested inputs and the documentation-only closure support reuse. Full bounded regression remains planned for consolidated B2.

The [existing limitations](#existing-limitations-and-scope-ownership) and both inherited unfiltered benchmark failures remain open. Independent T02 remains distinct from bounded V9. Estimator with NIIT ON remains unsupported. Existing married estimator, pension and conditional income NIIT, detailed state succession, independent desktop and analyzer restrictions remain in place. This certification adds no financial eligibility. B2-C has not started.
