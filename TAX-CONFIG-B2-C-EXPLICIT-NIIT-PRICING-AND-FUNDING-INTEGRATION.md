# TAX-CONFIG-B2-C | Explicit NIIT pricing and funding integration

## Review status

**B2-C certified for the verified production implementation. Automated verification passed on 15 December 2026. Owner-reported native Windows acceptance passed 6/6.** The change binds the existing federal price to a projection, including conversion trials, gross-up, settlement and the evidence published for that run. The three comparison streams are byte-identical to B2-B. No loss, new production admission, formula change, unexplained financial difference, weakened financial safeguard or historical format change was observed. B2-D has not started. The owner authorized this certification checkpoint.

The [restriction review](TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-REMOVAL-EVALUATION.md) and [inventory](TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) separate 113 experimental completions from production. They need owner decisions and additional proof. The implementation leaves every production refusal in the protected population in place.

## Starting repository verification

The branch was `main`. HEAD, local main, origin/main and the live `git ls-remote origin refs/heads/main` agreed on `fc2f3c6489fb3712620ac7a4c103f8757f94298e`. The following annotated tag objects and peeled commits matched live remote references.

| Tag | Object | Commit |
| --- | --- | --- |
| aledrix-tax-config-b2-b-certified | 23d881ff9ecd8d7806e89093974e68d7bf40e10a | fc2f3c6489fb3712620ac7a4c103f8757f94298e |
| aledrix-tax-config-b2-a-certified | 7d32661f6fffe0ede2fc72e15a73cb9c7513ffd1 | ebab0813a80b4e20292c009be7aca26012752ed2 |
| aledrix-tax-config-b1-certified | 7d80e0a0a28b0c3ba3c8327ef3fd4321745370ec | 62cb0639e1f4b1ff21611ce3e1ef5cc4d7b05752 |
| aledrix-tax-config-a-audit-complete | d4e1a6021f13f37e48059c151410b900eca067f3 | e577c89180812a19f4194a51ec89d05d72785a6a |
| aledrix-restore-r4e-certified | 2dfef0e8c15bc901ebc2aec52c4cc7f35d05ea47 | a7a9c8013e68b191ed2650701b9b8148357f4421 |

No staged entries. Only AGENTS.md had tracked edits. The entry manifest below includes 21 untracked files. The working AGENTS.md governs risk-based verification, reuse, scope, access, succession, licensing separation and Git. No descendant instructions or override applied. The B2-B tag and [certification closure](TAX-CONFIG-B2-B-LIVE-FEDERAL-EXECUTION-INTEGRATION.md#certification-closure) both record **8/8 owner-operated Windows passes**. The B2-A to B2-B diff covered three production files, the controller test and report. SHA-256 for each Java file matched the closure. Entry Git objects were src `8577237210f3038fcfecefcab151ee1b702678e5`, pom.xml `7d461b7c98d95ea6349a7b922332eeeed0273981` and matrix CSV `bb280164cea271f111a1e897b544510f900b0c05`. No intervening source, oracle, dependency, build or resource changes. Copied the original three verified comparison files to ignored `target/b2c/` before testing. No redundant pre-change harness run.

| Rules in source and compiled resources | Verified SHA-256 |
| --- | --- |
| government-rules-2026.json | ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2 |
| niit-2013-v1.json | 3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c |
| rmd-single-life-v1.txt | 292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94 |

No resource discrepancy. Git warns of possible future LF to CRLF normalization on some Java files. Maven reports existing native-access and compiler warnings. Attributes, line-ending settings and rules were untouched.

## Reuse and file scope

The [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [roadmap](docs/Roadmap.md) govern. Reviewed the [A audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), [inventory](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv), [migration plan](TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md), [B1](TAX-CONFIG-B1-CANONICAL-FINANCIAL-POLICY-RESOLUTION-AND-COMPATIBILITY-CHARACTERIZATION.md), [B2-A](TAX-CONFIG-B2-A-SHARED-FINANCIAL-CAPABILITY-RESOLUTION.md), B2-B, [compatibility matrix](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md), its [register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv), [admission audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) and [R4E-D](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md). Supporting implementation evidence includes conditional income 22B2, frozen retirement R4A through R4D including ownership reporting, R4E-A2/B/C and independent STATE-EST-B5C4B and C-F1/F2/F3. The second report traces admission and history in detail.

**Already reusable.** FinancialCalculationPolicy handles implicit annuities. IndependentPlanTaxPolicy and TaxCalculationOptions express the two choices. TaxPolicyResolution preserves intent, FinancialCapabilityResolution and FederalRetirementCapability select or describe workers, and the original factories freeze inputs. Existing calculators handle income, withdrawal attribution, actual owner conversions, regular tax, NIIT, state costs, Medicare and funding. Existing codecs capture all needed facts.

**Needed extension.** Legacy frozen rules carried no explicit price into FederalTaxCalculator. Trial services could re-read annual source metadata, and a default bracket calculator could lose the injected service. Arkansas used separately constructed federal calculators. **Missing** was a single binding for all those consumers with independent receipt provenance. No new financial algorithm was needed.

Paths are relative to `src/main/java/com/daviddunn/retirementplanner/domain/` for production and the parallel `src/test/java/com/daviddunn/retirementplanner/domain/` for tests.

| Changed file | Responsibility and rationale |
| --- | --- |
| projection/ProjectionEngine.java | Replaced engine-wide settlement and conditional default bracket calculators with one private RunPricing per run, passed unchanged through every year and Medicare retry. Reuses the actual worker's binding for admission, evidence and final scope. |
| tax/TaxFundingCalculator.java | A private NiitPricing record groups effective choice, frozen rules, bounded authority and legacy receipt provenance. forProjection resolves legacy pricing once. State and canonical copies carry the entire binding. Exposes the immutable federal calculator to the controlled solver. |
| projection/ArkansasProjectionValidation.java | Passes that same federal calculator to annual seed and trial inputs. No change to dispatch, issue mapping or state review. |
| tax/ArkansasAnnualFunding.java | Carries the calculator in ephemeral Facts and uses it for seed and exact candidates including terminal prices. Existing standalone constructors and capture calls retain annual-source behavior. This record is internal calculation transport, never added to a wire contract. |
| tax/ArkansasTargetBounds.java | Uses the same federal seed price and its applicable NIIT rules for the existing bound. No interval, budget, proof or target algorithm change. |
| tax/BasicEstimatedTaxFundingCover.java | Its validated OFF-only contract now prices every trial, covering debit and adjacent cent with an immutable OFF federal calculator. Existing admission still rejects modeled NIIT. No new estimator combination. |
| projection/RunNiitPricingTest.java | New. Five focused checks covering trial prices, copied policy and rule identity, Brokerage, controlled settlement and receipt distinctions. |
| tax/BasicEstimatedTaxFundingCoverTest.java | Checks NIIT absence on both the covering and immediately lower debit in the original worksheet. |

Other changes are only the three root deliverables named above including this report. No production controller, UI, plan, analyzer, annual schema, historical reader, registration, resource or build changes.

## Execution and evidence

1. The live controller keeps the B2-B detached document, captured preference revision, state branch and worker order. Independent workers use their explicit options, including Michigan OFF even when Advanced is present. Prospective policy and capability inspection confer no additional admission. Each worker binds from its own actual plan and supplied calculator. No preference lookup during pricing.
2. Ordinary and frozen legacy runs use FinancialCalculationPolicy.modelsNiit(plan) at the run boundary. A null mode plus a qualifying annuity remains modeled. The annual evaluator creates annuity receipts even for zero payments. Omission without annuity stays unmodeled. An effective OFF price on this legacy branch leaves explicitNiitMode empty. Explicit legacy Basic and Advanced retain their original annual calculation-policy receipt. Absent remains absent. V4 explicit OFF has no modeled receipt and no legacy annual mode. V4 strict ON and V9 bounded ON also omit legacy annual mode. V9 remains a legacy Advanced envelope. FederalOnlyEvidence retains the captured raw input separately from the modeled flag.
3. The existing validation flags keep strict opening cash, growth, pension, annuity basis and conditional checks distinct from bounded eligibility. Governments and RMD factors remain on the selected engine. Frozen V5-V8 use withFrozenLegacyNiitRules, V4 ON uses withFrozenNiitRules and V9 uses forBoundedFederalNiit with original account references. withCanonicalTrialReceipts and withoutStateLocalTax preserve the same pricing record. Reasserting ON via withNiitMode preserves frozen rules and authority. Explicitly contradictory builder sequences that previously discarded authority now fail for frozen ON to OFF or explicit to frozen legacy. These are API integrity checks on calculator construction. No protected plan calls such sequences.
4. Annual income uses the same household Social Security, pension selection, conditional receipts, prior-year RMD obligations and income attribution. RothConversionBracketFillCalculator receives the run's funding calculator for the initial price and each trial. Same-owner allocation and actual capacity still determine final conversion. Each gross-up reattributes withdrawals and reprices regular federal tax and supported NIIT. Enabled ordinary state pricing receives that same federal result in the trial and final request. Disabled bypasses state. The estimator and controlled Arkansas remain separate solvers. ArkansasIncomeReconciliation independently reconstructs federal evidence from sources to detect inconsistency. Standalone calls without a projection keep the old annual inference path.
5. TaxIncomeAttribution prevents completed receipt reuse. NetInvestmentIncomeTaxCalculator still requires complete classification even below threshold. Interest and taxable annuity amounts can enter recognized income. Attributed retirement distributions and conversions affect AGI without becoming investment income. Bounded Brokerage withdrawals retain unknown gains, original account and purpose. Executed debits reconcile before final annual scope flags for Brokerage, cash and retained growth are attached to the NIIT receipt. No imputed yield, gain, basis, distribution or reinvestment. Actual MAGI, tax, Medicare or state tax may differ because excluded sources remain unmodeled.
6. Final federal, state, MAGI and Medicare results feed the original cash settlement. Available retained assets fund withdrawals first. Unspent surplus posts once and earns the configured return. The same RunPricing survives premium recalculation. Role capture still uses RetainedProjectionSnapshot and CompleteProjectionSnapshot with original rule identities. Accepted roles restore their own inputs without consulting the new live selector. No missing receipt is rewritten. V1-V9 readers, provenance, digests, historical ledger and reporting paths remain unchanged.

## Fresh verification

IntelliJ bundled Maven, Temurin 25.0.4.1, offline project-local repository. Exact selectors below. Logs in `target/b2c`. All four commands returned zero. The first development pass had three tests. The pricing pass included four RunNiitPricingTest methods and the last focused pass included all five. **255 distinct focused passes** (56 + 203 less four repeats), zero failures, errors or skips, plus one permanent compatibility test. The smaller runs overlap. The fifth check was added before the last focused and harness runs. Production was unchanged between pricing, focused and harness.

```powershell
$mvn='C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo='-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
& $mvn -o $repo '-Dtest=RunNiitPricingTest' test *> target/b2c/new.log
& $mvn -o $repo '-Dtest=RunNiitPricingTest,BasicEstimatedTaxFundingCoverTest,ArkansasProjectionIntegrationTest,ArkansasAccountFundingTest#verifiedNiitIsRepricedAcrossMagiThreshold,ArkansasTargetCertificationTest#exactNiitAndFederalTargetAreDifferentQuantities,StateTaxArchitectureTest' test *> target/b2c/pricing.log
& $mvn -o $repo '-Dtest=RunNiitPricingTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,LiveFederalCapabilityTest,TaxFundingCalculatorTest,NetInvestmentIncomeTaxCalculatorTest,FrozenNiitRulesTest,BoundedNiitSourceTest,NonqualifiedAnnuityFinancialTest,IndependentTaxProjectionTest,BoundedNiitProjectionTest,MixedFederalRestorationTest,RothConversionBracketFillCalculatorTest,BracketFillCapacityEvidenceTest,MedicareCashFlowProjectionTest,MedicareDeathCoverageProjectionTest,BoundedNiitHistoryTest,MixedFederalHistoryValidationTest,IndependentTaxPolicyPersistenceTest,NonqualifiedAnnuityHistoryTest,BasicEstimatedLiveProjectionTest,ArkansasControlledWorkflowTest#changedTaxPreferenceRejectsControlledPublication+cancellationBeforeExecutionAndDuringAnnualWorkPreservesAcceptedHistoryAcrossSaveAs+editsSupersessionAndPlanReplacementCannotCommitLateResults' test *> target/b2c/focused.log
& $mvn -o $repo '-Dtest=TaxCompatibilityTest' test *> target/b2c/compatibility.log
```

The new recording state adapter delegates to production Florida and observes initial, distinct candidate conversions, taxable funding and final requests. All observed prices keep the exact supplied frozen rules object, with the same MAGI and final receipt. The custom taxable target gives approximately $248,313.92 converted plus $45,926.08 IRA funding plus $5,760 taxable annuity, reaching $300,000 AGI. The $49,686.88 liability includes $218.88 NIIT and the authoritative premium is $10,639.20. Additional checks cover the $38 single threshold excess calculation, legacy omission versus OFF, V9 copied authority with real Brokerage debits, implicit annuity then Basic on the same controlled engine, Arkansas threshold-crossing funding and exact target, and estimator lower-cent proof.

### Permanent results

CompatibilityFixtures, TaxCompatibilityTest.Session, CompatibilityLedger and CapabilityComparison were unchanged. We compared each full ordered output against its original copy using byte equality in addition to the protected assertions. This covers input fingerprints, financial rows, original and effective account debits, funding, annual evidence, ledger and replay hashes, authority, schema, refusal diagnostics, policy and capability. Generated UUIDs, timestamps and serialized archive layout remain outside the B1 comparison. Neither baseline nor expectations were regenerated.

| Stream under target | Fresh and entry SHA-256 |
| --- | --- |
| tax-compatibility.jsonl | 12214408E0F7D9F0381ECD4BE0A3F16C2F52D06271F4A14131509C22C182B30C |
| tax-policy.jsonl | 8C173C467367B64F76E8F991BB986ABF087E890294702BAE8B9A6F440F6D5F8C |
| tax-capability.jsonl | B0499C5F60E025716D84BDA3EA00FEE47DD9E9827BD90E30B0E8B01584584D26 |

3,051 register inputs plus 12 controls and 32 additional aliases yielded 3,095 attempts. All **3,063 distinct** inputs retained the same outcomes. 1,495 successes, 1,560 refusals and eight execution errors. Exact family 1,495, exact boundary 803, non-equivalent T02 4, earlier guard 73, worker restriction 304, post-selection refusal 344, funding shortfall 32 and execution error 8. Zero unexplained. Unchanged accepted versions V2 1,015, V3 74, V4 205, V5 19, V6 22, V7 17, V8 8 and **V9 135** (81 schema 16 and 54 schema 20). V1 is reader-only here. Omitted 638, explicit OFF 152, strict zero 552, strict positive 18, bounded zero 134 and bounded positive 1. A computed zero still carries a receipt.

| Scope | Evidence and gaps |
| --- | --- |
| Household | Single 964/1,629, married both survive 156/276, primary dies 293/787, spouse dies 82/371. Pre- and post-RBD, Owner and Beneficiary, primary, spouse, joint taxable, original and successor authority. No new inherited-opening distribution model. |
| Retirement | Isolated and mixed Traditional, Rollover, SEP, SIMPLE and Roth IRAs, Traditional and Roth 401(k), 403(b) and governmental 457(b). RMD and death-year obligations precede conversions. Existing conversion capacity, schedule, rollover confirmation and recipient limits stand. |
| Non-qualified | Brokerage, Checking, Savings, Certificate of Deposit, Money Market, Treasury Bills and Taxable Other, including joint processing, retained growth, spending and tax funding. Economic growth does not establish taxable interest or gains. |
| Income | Ordinary and survivor pensions, Social Security, annuities, recurring and lump sums, date, age, death and qualified principal. Existing limitations and experimental counts are in the review. Modeled accessibility assumes authorized ordinary withdrawals regardless of age or employment. Actual plan restrictions and early penalties remain unmodeled. No implication of legal or penalty-free access or conversion rights. |
| Tax and history | Legacy Basic, Advanced, absent and independent routes, OFF, estimates, detailed, shared zero and controlled Arkansas. Includes residence, conditional and source refusals. Fresh focused tests include save, Save As, reopen, both Swaps, tampering, frozen replay and controller lifecycle. Older unsampled variants rely on unchanged readers and prior evidence. No fresh certification of all PDF paths. |
| Analysis | Existing projection callers get per-run pricing for their actual context. No analysis admission, mortality, equivalence, reporting, licensing or persistence change. Analyzer restoration and independent desktop activation remain future work. No broad analyzer recertification. |

### Original numerical worksheets

| Original fixture | Fresh result |
| --- | --- |
| L03-FL-all18Owner, all18Ben, all18SpouseDiesOwner, all18SpouseDiesBen | All V9/20. 2040 RMD and AGI $72,000, federal $4,280. Three designated Roth transfers total $475,000 in 2041. Owner RMD $92,035.59, Beneficiary $103,405.39. Matching I02 controls still refuse. |
| MixedFederalRestorationTest.preRbd and cutoff | 2034 death, first $15,000 in 2037 Owner or 2035 Beneficiary. Cutoff $50,000 minimum, $0 conversion, $1,780 federal. |
| fundedSurvivor | 2040 RMD $40,000, conversion $20,000, MAGI $60,000, spouse effective on joint Brokerage. $12,434.80 spending and $2,840 tax leave $84,725.20. |
| BoundedNiitProjectionTest.positiveNiitFixture | 2030 recognized $5,760, MAGI $300,000, NIIT $218.88 and federal $49,686.88. Other variants check zero, cash and retained growth. |
| L02-CA-estCA and L04-AZ-arizona | 2026 California reviewed 4% estimate $1,800.95. Arizona $5,020 federal, $1,097.50 state and $6,117.50 Checking tax funding. |

### Regression decision

Deferred the unchanged full bounded selector to consolidated B2. Changes to shared services are confined to binding and carrying the existing price. No formula, convergence condition, solver proof, routing, persistent component or historical authority changed. The risk was disagreement across copies and iterative consumers. Recording real state trials, running both controlled proofs, threshold and conversion feedback tests, and comparing every protected row directly address it. No unexplained regression triggered escalation. Residual risk is outside the sampled portfolios and analysis contexts. Reconsider full verification for solver, format or financial changes or unexpected differences.

Reused B2-B entry evidence of 110 focused passes, one harness and 8/8 Windows checks solely for the starting reference and unchanged behavior. B1 bounded 6,837 tests, 6,802 passes and 35 approved skips with no failures or errors remains historical. No unfiltered or bounded full-suite pass is claimed here. Existing unfiltered StateTaxPerformanceAuditTest failures `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline` remain documented. No benchmark, skip or error was changed. The eight protected IRMAA errors involve married filing separately, head of household or qualifying surviving spouse.

## Remaining dependencies and sequencing

TaxPolicyResolution and FinancialCalculationPolicy retain absent/raw compatibility and annual readers. FinancialCapabilityResolution, FederalRetirementCapability, the frozen factories and historical CompleteProjectionSnapshot keep original worker identity. ProjectionEngine still gates expanded products, conditional routes and UI eligibility. SpousalIraRmdPolicy, FederalRetirementIntegration and IndependentTaxProjection retain transitional mode checks alongside genuine election, source, receiver and chronology requirements. The estimator, Florida, Arkansas and Michigan restrictions and analyzer guards remain. The [inventory](TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv) distinguishes their purposes.

For B2-D, bind the existing state worker from the actual state request and reviewed jurisdiction while keeping the shared federal calculator. Maintain OFF bypass, explicit zero-tax availability, estimator minimum coverage, controlled Arkansas and unavailable-state errors. Carry B2-E evidence for approved new combinations. Remove temporary raw predicates only where the owner accepts the paired admission and history proof. Finish B2 and B3 before broader restoration.

## Native Windows acceptance

**Completed by the owner.** The original checklist follows. See the [certification closure](#certification-closure) for the results. Use disposable copies of the six verified JSON inputs in [target/b2c/windows](target/b2c/windows/). The first five existing fixture identities come from B2-B. The additional target plan comes from the permanent annuity builder and the existing fixed-point worksheet. It was saved and reloaded and priced via the unchanged controller entry, separately from candidate comparisons. No independent controls needed.

Record original preferences. For each file select **File > Open**, **View > Planning Mode & State Taxes**, verify mode, residence and state treatment and Apply if needed. Use **View > Results Summary > Recalculate Projection**, **View Yearly Details** and **View > Account Projection Ledger**. Check scope via the Results label and tooltip, and **View PDF** for the federal NIIT line where needed. Keep dates and account values. Use displayed precision, up to two cents for the iterative target. Fail an unexpected refusal, stale result, incorrect identity, amount, scope, payee or debit. Restore preferences afterward.

| File | Steps and pass criteria |
| --- | --- |
| [L03-FL-positive.json](target/b2c/windows/L03-FL-positive.json) | Advanced, Florida, State Taxes OFF. 2030 MAGI $300,000. $5,760 recognized annuity, $218.88 NIIT included in $49,686.88 federal tax funded from Brokerage. Limited scope excludes gains. |
| [L03-FL-target.json](target/b2c/windows/L03-FL-target.json) | Advanced, Florida, OFF. Check **View > Roth Conversions** for the stored one-time 2030 target $267,800 and return to Results. Conversion $248,313.92, IRA tax funding $45,926.08, MAGI $300,000, Medicare $10,639.20, federal $49,686.88 including $218.88 NIIT. Ending $954,073.92. |
| [L03-FL-funded.json](target/b2c/windows/L03-FL-funded.json) | Advanced, Florida, OFF. 2040 bounded modeled zero NIIT. Survivor RMD $40,000, conversion $20,000, MAGI $60,000 and joint Brokerage under spouse authority with spending $12,434.80, tax $2,840 and end $84,725.20. |
| [L01-MI-single.json](target/b2c/windows/L01-MI-single.json) | Basic, Michigan, OFF. 2026 NIIT unmodeled, federal about $1,945.65 and state $0. Primary IRA funding and $465,619.55 ending assets. |
| [L04-AZ-arizona.json](target/b2c/windows/L04-AZ-arizona.json) | Advanced, Arizona, Detailed State Calculations. 2026 $60,000 conversion, $5,020 federal, $1,097.50 Arizona and $6,117.50 Checking funding. Verify enabled state evidence. |
| [L03-FL-all18Owner.json](target/b2c/windows/L03-FL-all18Owner.json) | Advanced, Florida, OFF. Verify the mixed 2040/41 figures above and limited-scope zero. **File > Save As** a fresh working file, **File > Save Current as Baseline**, **View > Assumptions > Spousal Retirement Account Inheritance**. Select **Spouse as Beneficiary**, Apply, recalculate and **File > Save**. Close and reopen before recalculating. Confirm distinct Current and Baseline IDs where shown, Beneficiary $103,405.39 and Owner $92,035.59 RMD in 2041. From Results **Swap Current and Baseline**, save, swap back, save. Both ledger roles, election, transfer, scope and IDs must move together and return without repricing. |

### Recreating the inputs after clearing target

Use the focused command above after creating `target/b2c`. Use a new output directory. This helper matches the one used to verify the prepared files.

```powershell
$out='target/b2c/windows-recreated'
New-Item -ItemType Directory -Path $out -ErrorAction Stop | Out-Null
$xml='target/surefire-reports/TEST-com.daviddunn.retirementplanner.domain.projection.RunNiitPricingTest.xml'
$cp=([xml](Get-Content -Raw $xml)).testsuite.properties.property |
    Where-Object name -eq 'java.class.path' | Select-Object -ExpandProperty value
if (!$cp) { throw 'Run focused verification first.' }
@'
package com.daviddunn.retirementplanner.ui.controller;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.roth.*;
import java.nio.file.*;
import java.math.BigDecimal;
class VerifyInputs {
    public static void main(String[] args) throws Exception {
        var root = Path.of(args[0]);
        var fixtures = new CompatibilityFixtures(Files.createTempDirectory(root, "scratch"));
        var repo = new JsonRetirementPlanRepository();
        for (var id : new String[]{"L01-MI-single","L03-FL-positive","L03-FL-funded",
                "L03-FL-all18Owner","L04-AZ-arizona","L03-FL-target"}) {
            boolean target = id.endsWith("target");
            var plan = fixtures.create(target ? "L03-FL-annuity" : id).plan();
            if (target) {
                plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(BigDecimal.ZERO);
                plan.setRothConversionRequest(new RothConversionRequest(true,2030,BigDecimal.ZERO,
                        RothConversionStopRule.NEVER,RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                        RothConversionFrequency.ONE_TIME,new BigDecimal("267800")));
            }
            var path = root.resolve(id + ".json");
            if (!Files.exists(path)) repo.save(plan, path);
            if (!CompleteProjectionSnapshot.freeze(plan).equals(CompleteProjectionSnapshot.freeze(repo.load(path))))
                throw new AssertionError(id);
            System.out.println(id + " verified");
        }
    }
}
'@ | Set-Content -Encoding Ascii "$out/VerifyInputs.java"
javac -proc:none -cp "$cp" -d $out "$out/VerifyInputs.java"
if ($LASTEXITCODE) { throw 'Fixture compilation failed.' }
java -cp "$out;$cp" com.daviddunn.retirementplanner.ui.controller.VerifyInputs $out
if ($LASTEXITCODE) { throw 'Verification failed.' }
```

## Integrity and handoff

Working tree at handoff consists of the unchanged owner entries below, six unstaged production modifications, one modified test, one new untracked test and three untracked deliverables. No staged changes, commits, tags or pushes. Probe classes, alternative source copies, logs, JSONL and synthetic inputs are ignored in target. Reuse these verified results at checkpoint if implementation, oracles, resources and build remain unchanged and the owner accepts the native checks.

### Tested Java file SHA-256

```text
C16C5597170319D8680B8204F173571A64AB77E55007C5AD7C9DEDABC85DC06B  RunNiitPricingTest.java
6726F39B8634B4CFC0AADA51AF3BA9A6D6362F63A9E1F7FD892EB5D3807DBBC0  ArkansasProjectionValidation.java
6B3B1E95AFAEB09C8C6835E24F2F0A92A5E886AD8B4E202342252D6DDA4CA3D6  ProjectionEngine.java
1FBB8427400B43080D55C31BF2C8B867A279ADDC9C973FF7712BB46D48EB73C2  ArkansasAnnualFunding.java
A9AFCBAA8674859A0575C8C4C0A806C928AAAEE27DD063BFE4CB41666137D14D  ArkansasTargetBounds.java
4C44C9678A5A36207D8A7E6B5074246FBAD271DA391DD660A75F95CB1F73735D  BasicEstimatedTaxFundingCover.java
8C8584AFE5909ED4AA256DD6E45E92EDBCBDC9073AC8DE197C90644663485CED  TaxFundingCalculator.java
CE9AEF3E41B6AAB1A305033B8ACB69B7340DD810D5E8234C6AE6F7FD2D6F7D94  BasicEstimatedTaxFundingCoverTest.java
```

### Entry owner manifest

Only AGENTS.md was tracked. All 22 SHA-256 values rechecked at handoff.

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

## Certification closure

The owner formally accepted B2-C. The owner initially reported five passes with check 3 pending, then confirmed all six native Windows checks passed.

| Owner-operated native Windows check | Final result |
| --- | --- |
| 1. Genuine positive NIIT | PASS |
| 2. NIIT and Roth conversion bracket-fill | PASS |
| 3. Bounded zero NIIT and survivor Brokerage funding | PASS |
| 4. Legacy NIIT omission | PASS |
| 5. Detailed state calculation | PASS |
| 6. Mixed all-18 account projection and historical isolation | PASS |

**6 passed, 0 failed, 0 pending.**

Certification covers consistent NIIT pricing for existing production paths through projection, Roth trials, gross-up, applicable state trials, controlled Arkansas, OFF-only estimation, settlement, MAGI, Medicare retries and historical evidence. Calculator construction rejects contradictory bindings. Financial formulas, plan admission, source qualifications and exclusions, receipts, annual and persistence schemas and V1–V9 authorities remain unchanged.

All eight tested Java SHA-256 values above matched. The three rule files matched in source and compiled resources. No intervening fixture, expectation, dependency or build changes invalidated verification. The financial, policy and capability SHA-256 values in [Permanent results](#permanent-results) matched both the B2-C outputs and retained B2-B copies. The 3,095 attempts covered 3,063 distinct scenarios with 1,495 successes including all 135 V9, 1,560 refusals, eight inherited IRMAA errors and zero unexplained differences.

We reused 255 distinct focused passes and one permanent harness pass with zero JUnit failures, errors or skips. Earlier B2-B, B2-A and B1 results overlap and remain historical. The checkpoint ran zero Maven tests and repeated no desktop checks or experiments. The unchanged implementation supports reuse under the risk-based policy. Full bounded regression remains scheduled for consolidated B2. The two inherited unfiltered benchmark failures and scope gaps in [Regression decision](#regression-decision) remain open.

The accompanying evaluation and CSV publish the original review of 27 B2-B and 37 B2-C safeguards. The evaluation's closing recommendation predates owner acceptance. All 113 experimental completions remain uncertified and outside the production baseline. No restriction was removed. Independent T02 remains distinct from bounded V9. Existing estimator, pension, conditional income, state succession, Michigan Brokerage, raw mode, desktop and analyzer restrictions remain in effect.

The proposed sequence requires separate owner approval and the inventory's financial, source, ownership, funding, capture and replay proofs. B2-D would consider B01/B02, C26/C27 and C02 (46). B2-E would consider B03, C01 and B10 (41). Those 87 opportunities and the later C23 and C03 group (26) carry no guarantee of admission. B2-D has not started.
