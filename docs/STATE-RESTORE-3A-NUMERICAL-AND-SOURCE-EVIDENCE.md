# STATE-RESTORE-3A numerical and source evidence

Assessment at `3d46c5d9dc965e24190b4e093c3cdcda22241329`. Read the [architecture review](STATE-RESTORE-3A-ARKANSAS-EXECUTION-ARCHITECTURE-REVIEW.md) for interpretation and the [decision sheet](STATE-RESTORE-3A-PROPOSED-OWNER-DECISIONS.md) for scope. All money below describes the application's model. Historical numbers come from named reports or tests. New observations are explicitly labeled. No private plan was opened for financial analysis.

## 1. Checkpoint and custody

[2B certification](STATE-RESTORE-2B-CERTIFICATION.md) A, E, I–M records the scope and owner-confirmed native Windows **7/7 PASS**. The Git objects supply the checkpoint identity. The Group D commit in section C is 2B's predecessor.

| Inspection | Entry and completion |
|---|---|
| Branch | `main`, tracking `origin/main` |
| HEAD, local main, local origin/main, live refs/heads/main | `3d46c5d9dc965e24190b4e093c3cdcda22241329` |
| `aledrix-state-restore-2b-certified`, local type `tag`, advertised remote tag | `d74fffa6c58baef33715a770dbd301f6fc71a5b5` |
| Local and live remote peeled commit | `3d46c5d9dc965e24190b4e093c3cdcda22241329` |
| target/tax-compatibility.jsonl | `7dee7d84d97bfbab24e19716350d785ab29bd1c0487b4657217d549e9490148f` |
| target/tax-policy.jsonl | `1c8d29d19dba341c02126568dab83616f52d5754c7a6adcc58bade4eec8da2d9` |
| target/tax-capability.jsonl | `68d7ce9cf4954c0a2abc6f146c655cb1412da71503dd91dd343b7ae1d6f4969a` |

Each stream has 3,095 observations. Compatibility gives 1,925 calculations and 1,170 expected refusals. Join `tax-capability.jsonl` by `id` to the 3,051 `Scenario ID` values in `ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv`, then group independent requests by `stateMethod` and `niitSelection`. This excludes 12 supplements and 32 aliases. Filtering only on `alias=false` would include four additional T02 calculations. Counts in order Off/Off, Off/On, Estimator/Off, Estimator/On, Detailed/Off, Detailed/On are **93/103, 79/103, 94/107, 79/103, 110/123, 96/123**. Filtering the last group by `facts.residence=MI` gives **74/100**. No evidence regeneration.

| Protected inventory | Files | SHA-256 of manifest at entry and completion |
|---|---:|---|
| [2B Appendix B](STATE-RESTORE-2B-READINESS-AND-ARCHITECTURE-ASSESSMENT.md#appendix-b-protected-local-artifacts), each path, status and digest compared individually | 41 | `9911d6aeb6d04ad37f39e68ab2a05c84c7bc538ed2338e1eef95ba276f0985ab` |
| Tracked `docs/*samples/*` including the three local work copies | 78 | `0e3030b6866252afc6eeca79b0b692f65ed83ecfe4f78db30c2aa2ca6c7240b1` |
| 2B sample subset | 20 | `1badb0a53c0eaea5fc2916950e4f39c39c97d821147d114c9f5d66744d660b1b` |
| Formerly protected 2B readiness MD and two 2B CSVs now committed | 3 | `4a45d0952cb56ef3ea50e6ef6c0c84fda2a76c5b7ec95b33b4d790fad7cc30f2` |
| Entire existing ignored `target` tree, including diagnostic archives, prior probes, histories, logs, compiled output and streams | 144,580 | `0c45a8eb24fde6a5394cbad7580aee2ba24e05fd87fc0045fe4e9dd7101f273f` |

The unrelated modifications are the 2A sample JSONs `I05-MI-couplePrimaryDiesRmdBen`, `I05bas-MI-couplePrimaryDiesRmd` and `I05null-MI-reportedOwner`. The other 38 are the root lock, 18 phase notes, three bindings and four compressed histories, nine sample sidecars and three diagnostic patches. The linked appendix is the per-file inventory. No source or tests differed from the tag. Only the three 3A documents are added to status.

Recheck with `git status --porcelain=v1 -uall`, `git rev-parse HEAD refs/heads/main refs/remotes/origin/main refs/tags/aledrix-state-restore-2b-certified 'refs/tags/aledrix-state-restore-2b-certified^{}'`, `git cat-file -t` on the tag, and `git ls-remote origin refs/heads/main refs/tags/aledrix-state-restore-2b-certified 'refs/tags/aledrix-state-restore-2b-certified^{}'`. Hash file bytes with SHA-256. For the status manifest use Git order, preserve the leading status column, exclude the three new documents and append space plus uppercase hex to each status line. For other manifests sort repository-relative forward-slash paths in JS default order, append space and lowercase hex. Hash the UTF-8 lines joined by LF without a final LF. Sets overlap.

**Supplemental ignored-file check.** The certified 41-path inventory does not cover all ignored local files. A later inspection of `git status --porcelain=v1 --ignored=matching` separately fingerprinted the other 42 files (38 root logs, `plan.json` and three IDE XML files) as `0bad6111471363d1aa2210134717dbebdb5ed7f126f1a27d220443626b4eae0e`, and all 736 files in the local Maven cache as `e1389011cc6a697c0d5c0263fdeb7cb64b76837631b420ff822f7b14695a80bd`. These supplementary first-observation and final values match. They were first hashed during final inventory review, so no turn-entry hash is claimed for them. No write targeted them.

<a id="target-miss"></a>

## 2. New diagnostic finding — a shared bracket-fill miss

**Confirmed at frozen deterministic execution, including Michigan T06 V4/annual 1 capture.** This is independent of Arkansas and of state tax being positive. It is material for a personal plan using a custom taxable-income target. No UI run, history write, admission bypass, permanent test or change of expected results occurred.

### Inputs and result

Use `domain/projection/EstimatorRothTest.benefitTarget` lines 208–228 and `EstimatorAccountsTest.benefits` 336–357. Single Michigan resident born 1961-01-01, one year starting 2028-01-01, no growth, $500,000 primary Traditional IRA, same-owner Roth destination initially empty, taxable-first order, age-67 monthly SS $1,500 ($18,000 gross), expenses $31,565.20, no RMD, pension, other tax cash or taxable investments. Base annual premium $2,434.80. Thus ordinary distributions before conversion and tax are $16,000. Estimator uses 4.25%, 100% inclusions and zero deduction. Only change independent selections, target, schedule representation or the named fixed comparison. The legacy stored mode gives no pricing authority.

| Frozen run | Target | Conversion | Final federal taxable | Federal | State | Tax draw | Ending assets |
|---|---:|---:|---:|---:|---:|---:|---:|
| T01/T02 version 1 and unversioned, T05/T06 MI unversioned | 13,400 | 0 | 0 | 0 | 0 | 0 | 484,000 |
| Same | 18,000 | 0 | 0 | 0 | 0 | 0 | 484,000 |
| T03/T04 version 1 | 13,400 | 6,386.244608 | 13,399.991912 | 1,359.999029 | 1,253.75 | 2,613.75 | 481,386.250971 |
| T03/T04 version 1 | 18,000 | 8,125.233639 | 17,999.994732 | 1,911.999368 | 1,449.25 | 3,361.25 | 480,638.750632 |
| T01/T02 and MI T05/T06 unversioned, fixed | 13,400 reference | 7,640 | 13,399.997943 | 1,359.999753 | 0 | 1,359.998629 | 482,640 |
| Same fixed | 18,000 reference | 9,574.48 | 17,999.979943 | 1,911.997593 | 0 | 1,911.995645 | 482,088 |
| Same fixed | 18,000 reference | 9,574.49 | 18,000.003722 | 1,912.000447 | 0 | 1,911.998498 | 482,088 |
| MI T06 unversioned fixed, subcent witness | 18,000 reference | 9,574.488 | 17,999.998966 | 1,911.999876 | 0 | 1,911.997928 | 482,088 |

All premium results in the table are $2,434.80. V1 T05/T06 on this fixture threw `SchedulingUnavailable` before settlement. Those are separate unsupported controls. Replacing the single-year schedule with the corresponding unversioned one-time NEVER request permits the comparisons above. T01/T02 version 1 fixed $7,640 and $9,574.48 also matched their unversioned results. No positive NIIT here. The ordinary MI calculation returned zero state liability for these distributions. Estimator conversion differences are expected because the tax draw is different.

**Reference.** Let X = 16,000 + actual conversion C + taxable funding W. Here taxable SS is 0.5(X − 16,000) to X = 25,000, then 4,500 + 0.85(X − 25,000) capped at 15,300. Federal taxable is max(0, X + taxable SS − 16,100). At $13,400, X = 25,000, tax = 1,240 + 0.12 × 1,000 = 1,360. C = 7,640 without state tax, or 6,386.25 with $1,253.75 Estimator tax. At $18,000, X = 25,000 + 4,600/1.85, tax = 1,912. C ≈ 9,574.486486 without state tax, or 8,125.236486 with $1,449.25 Estimator tax. These give feasible neighborhoods under the existing $0.01 taxable-income tolerance. The subcent witness is a domain value. It makes no claim about editor precision. The $7,640 whole-dollar witness alone establishes the miss.

**Mechanism.** `RothConversionBracketFillCalculator.calculateConversion` 436–517 prices zero but passes null as previous difference into `iterate` 540–616. In the final premium-aware pass taxable at zero is zero. The first C is therefore the target. Fixed probes at C = 13,400 and 18,000 produced taxable 27,096.656482 and 37,445.454122, with W = 3,003.598098 and 4,245.454122 (T01 and Michigan T05/T06). The unbracketed update computes C + target − taxable, giving −296.656482 or −1,445.454122. It returns zero at 610–611 after **one** nonzero outer trial in this pass. The trial count follows from source and the reproduced prices. No inner counters are exposed. The two passes start with zero funded premium and then the stable base premium. The separate `calculateFundedConversion` path at 521–538 already saves zero for interpolation. See [EST-RESTORE-6](TAX-CONFIG-B2-EST-RESTORE-6-ROTH-CONVERSION-INTEGRATION.md) lines 29–39, `02584d3`. Its original $13,400 and $18,000 failures motivated that change.

The zero cases conserve cash exactly but miss the target by its entire amount. Estimator residuals against target are −0.008088 and −0.005268, with exact ending reconciliation including retained excess. The $7,640 fixed case misses by −0.002057. The $9,574.488 case misses by −0.001034. Opening + income − spending − Medicare − liability − reported ending equals +0.000247 and +0.000124 respectively at displayed precision, consistent with the ordinary rounded ending contract. Snapshot consistency cannot detect a reproducible wrong choice. No evidence here of an erroneous levy on the conversion actually executed, an Arkansas-style funding cycle, or a failure of every standard bracket.

### Reproduction without a test-tree change

Diagnostics ran via Temurin 25.0.4.1 JShell on stdin with the existing 2B `target/test-classes`, `target/classes` and repository-local dependency classpath from the Surefire XML `java.class.path`. No stale production or used fixture source relative to the compiled files was identified by timestamp. No clean rebuild or bytecode equivalence claim. No diagnostic files created. The helper's path is unused for these fixture families. Use it only with the stated profiles. Code below reproduces the core comparison with public production frozen inputs. The controller's UI preflight and publication are outside this probe.

```java
import java.math.*;
import java.nio.file.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.rules.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;

for (var goal : java.util.List.of("13400", "18000")) {
    for (int t = 1; t <= 6; t++) {
        var plan = EstimatorRothTest.benefitTarget(Path.of("target", "unused-3a"), goal);
        var method = t <= 2 ? StateIncomeTaxMode.OFF
                : t <= 4 ? StateIncomeTaxMode.ESTIMATOR : StateIncomeTaxMode.FIFTY_STATES;
        var niit = t % 2 == 0 ? NiitCalculationMode.ON : NiitCalculationMode.OFF;
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(method, niit)));
        if (t >= 5) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2028, BigDecimal.ZERO,
                    RothConversionStopRule.NEVER, RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                    RothConversionFrequency.ONE_TIME, new BigDecimal(goal)));
        }
        var in = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                CompleteProjectionSnapshot.freeze(plan), BasicEstimatedGovernmentRules.captureBundled(),
                t % 2 == 0 ? FrozenNiitRules.captureBundled() : null,
                t == 3 || t == 4 ? plan.getBasicStateTaxEstimatorAssumptions() : null);
        var result = (ProjectionExecutionResult.Completed) in.execute();
        var y = result.completedYears().getFirst();
        System.out.println(t + " " + goal + " " + y.getRothConversion() + " "
                + y.getFederalTaxableIncome() + " " + y.getTaxFundingWithdrawal());
    }
}
```

For unversioned T01/T02 use the same request replacement. For fixed controls replace amount zero by the stated amount, strategy by `FIXED_AMOUNT` and target by null. For version 1 keep the original `getScheduling()` as the last argument and null stop rule. For the T06 $18,000 capture pair call `CompleteProjectionSnapshot.captureIndependentTaxPolicy(java.util.UUID.randomUUID(), in, result, java.time.Instant.EPOCH)`. Both accepted V4/1 in memory. Compare getters for guaranteed income, expenses, annual Medicare, total income tax and ending investable assets. No JavaFX or Save/Open conclusion follows.

## 3. Historical numerical record

Phase keys below resolve to the exact reports in section 7. For the older gated cases use the tax regime stated here. T01–T06 did not yet exist. Dollar amounts refer to synthetic fixtures unless explicitly marked as a redacted diagnostic. A blank in the retained evidence means unknown. Neither a feasible result nor private monetary inputs are inferred from an exception.

### 3.1 A fixed point does not exist on the applicable branches

M §13 → N2 → O §§8–10,16 → P2 §§21–22 → P3B §§10–13. 2026 Single, 60, $1,000,000 own IRA, deferred first, $86,197 taxable spending draw, no outside tax cash, SS, RMD, Medicare, conversion or NIIT. Pool used $6,000, standard deduction $2,470, credit $29. Net N = 77,727 + W. Federal F = 10,133.34 + .22W on this segment. State before final rounding is 2,479.699 + .037W below the switch and 2,476.999 + .037W immediately above. Initial due $10,133.34 + $2,479.70 = $12,613.04. W is ordinary taxable IRA funding.

| W | N | Federal raw | State | Due | W minus due |
|---:|---:|---:|---:|---:|---:|
| 16,972.94 | 94,699.94 | 13,867.3868 | 3,107.70 | 16,975.0868 | −2.1468 |
| 16,975.09 | 94,702.09 | 13,867.8598 | 3,105.08 | 16,972.9398 | +2.1502 |
| 16,973.99 | 94,700.99 | 13,867.6178 | 3,107.74 | 16,975.3578 | −1.3678 |
| **16,974.00** | **94,701.00** | **13,867.6200** | **3,105.04** | **16,972.6600** | **+1.3400** |

The first two rows alternate on the cent worksheet. The shared solver uses raw federal amounts. Its 100-update nonconvergence and unchanged real account are asserted in `domain/tax/state/arkansas/ArkansasFundingCounterexampleTest` 115–134 using an injected **test-only FL key**. No production Florida or previously admitted Arkansas run failed here. Lower and upper branch roots before state rounding are 16,975.826… and 16,972.192…, each outside its region. State rounding cannot close a gap over a dollar. Subsequent $100 spans add about $74.30 net slack before each $10 jump. Increasing the iteration count cannot resolve this case.

`ArkansasFundingArchitectureTest` and the original settlement rejection at O:251 establish the second issue. An equality-only cash ledger could not attribute this genuine surplus. `ArkansasAccountFundingTest` 71–151 and `ArkansasProjectionIntegrationTest` 40–89 now prove first sufficiency, a real shortfall at capacity $16,973.99, a single $16,974 debit, IRA $896,829, retained $1.34 and investable assets $896,830.34. After-tax estate $672,623.09 at the fixture's 25% haircut on the IRA. The next year's growth and spending use the retained balance. This is a demonstrated prior rejection, not evidence a posted ledger lost $1.34. P2 measured 16 candidates/39 bounds, P3B integrated first year 15/41. Do not merge those runs. M's alternative $66,197 distribution plus $20,000 conversion was an arithmetic construction.

### 3.2 Multiple solutions and exact capacity

O:101, P2:143–148. Same inputs under the **alternative ES worksheet**, never the production choice. $16,973.36 covers raw $16,973.3592 by $0.0008. The upward ES step at $16,974 can restore insufficiency. $16,974.79 looks balanced in cents but owes $16,974.7938. $16,974.80 is the later sufficient cent. Selecting a local root, testing only maximum capacity or bisecting a presumed monotone funded predicate can miss the earlier cheaper solution. The separate terminal test uses $0.0050154 still due, $0.004 capacity insufficient, $0.006 sufficient with $0.0009846 retained. These are reference counterexamples to shortcuts, not observed bad production debits.

### 3.3 Conversion proof failures and controls

* **P2 §§13–14 → P3A §§15–18 → P3B §9.** 2026 Single age 60, $50,000 ordinary modeled investment base without spendable tax cash in this validation fixture, $90,000 IRA, empty same-owner Roth, no SS, RMD or premium. Federal target $50,400. $20,000 Checking available first allowed $16,500 conversion in one trial. Without Checking the original 32-point descending search refused. The initial no-funding upper bound was too loose. It never certified an incorrect optimum. P3A proves the deferred solution C = $8,949.09, W = $7,550.91. Both controls add $16,500 pretax, reach $50,400, owe $5,800 federal plus $1,750.91 state on N = $58,030 and reconcile exactly. Only the second has taxable W. See `ArkansasAccountFundingTest` 232–270 and `ArkansasProjectionIntegrationTest` 90–125. This modeled investment base is injected test evidence.
* **Disconnected feasible set.** P3A:78 and `ArkansasTargetCertificationTest` 62–89. 2026 actual MFJ, both born 1950-01-01, gross SS $20,000, modeled taxable interest $99,640.97, RMDs $5,999.93 primary and $5,900.05 spouse, expenses $17,904.68, premium input zero. Other tax cash $13,995.30. Spouse IRA opened at $6,060.05 and funds first. Primary IRA opened at its RMD plus $0.09 or $0.25 and converts first to its Roth. Target $96,440.95. Moving exclusion usage across the $94,701 edge allows $0.02, excludes $0.03–$0.09 and allows $0.10 and $0.25 with capacity. Exhaustive cents agree with maxima $0.02 and $0.25. This demonstrates non-monotone feasibility. The oracle shares inner funding and independently tests outer choice. It supplies no failing ordinary application result. All 29 adjustment starts plus exit also have adjacent-cent controls.
* **Ordering witness.** O:253 uses a $1,100 request, $1,000 transferable primary and $90 spouse lacking a destination. A $150 pre-transfer funding estimate incorrectly describes primary dollars for a post-transfer question. After the actual $1,000 transfer the allocator uses spouse $90 and Roth $60. This establishes dependence on the post-transfer portfolio, not an admitted Arkansas Roth-tax qualification or a posted double debit.

**New arithmetic cross-check, diagnostic only.** For the disconnected MFJ case, the seed before conversion and tax draws has A $111,540.95, taxable SS $17,000, federal taxable $96,340.95, state N $94,700.97, federal $11,064.914 and state $3,020.74. At the seed the liability less available cash is $90.354. In memory, independently scan W from $0 to $160 by cents for each C below, stopping at first sufficiency. This uses integer cents with exact finer federal units. Each row required 100 × W + 1 evaluations. The spouse's $160 available funds the entire search, no eligible funding source changes within the range. Both seniors claim their near-full pools. For reproducibility use

```text
N = 111540.95 + C + W − min(5999.93 + C,6000) − min(5900.05 + W,6000) − 4940
S = round_half_up_to_cents(.037 × N − (N >= 94701 ? 369.90 : 367.20) − 116)
F = 2480 + .12 × (96340.95 + C + W − 24800)
residual = 13995.30 + W − S − F
```

| C | First W | N | F | S | Cash residual | Federal taxable vs $96,440.95 |
|---:|---:|---:|---:|---:|---:|---:|
| 0 | 99.98 | 94,701.00 | 11,076.9116 | 3,018.04 | +0.3284 | −0.02 |
| 0.02 | 99.98 | 94,701.00 | 11,076.9140 | 3,018.04 | +0.3260 | 0 |
| 0.03 | 99.98 | 94,701.00 | 11,076.9152 | 3,018.04 | +0.3248 | +0.01 |
| 0.09 | 99.96 | 94,701.00 | 11,076.9200 | 3,018.04 | +0.3000 | +0.05 |
| 0.10 | 99.63 | 94,701.00 | 11,076.8816 | 3,018.04 | +0.0084 | −0.27 |
| 0.25 | 99.65 | 94,701.15 | 11,076.9020 | 3,018.04 | +0.0080 | −0.10 |

The first sufficient draw can fall by $0.33 when conversion increases by a cent. Positive residual is real retained cash under the controlled contract. Positive taxable difference fails the controlled cap. The sampled outcomes agree with the retained exhaustive test. This worksheet has no application admission or account posting. It tests only the branch reached with these facts.

### 3.4 Exact-price budgets exhausted despite feasible finances

| Evidence | Observed failure and financial control | Resolution |
|---|---|---|
| P3D2D §§7–10, P3D2E, `ArkansasCappedExclusionProofTest` | Synthetic Basic Single, 2028, born 1965-07-01, $200,000 IRA, $30,000 Checking, empty Roth, no growth, SS, RMD or Medicare. Monthly $2,000 documented employer and $5,000 unknown-origin pension, $84,000 spending. No surplus cash. A documented receipt already saturated the $6,000 cap. Direct and $5,000 fixed exhausted funding proof, 22% fill failed inside target. Taxable-first reached 512 exact prices/526 bounds. At W $5.11 the zero-conversion deficit was still $12,043.30. Deferred-first direct also failed (512/529). | Compare capped certainty and possibility before abandoning the floor. Checking covers $9,650 + $2,398.41 = $12,048.41 (11 prices), fixed $13,333.41 (13), targeted $37,800 conversion and $17,966 + $4,084.31 = $22,050.31 (13) at $105,700. Each has zero taxable funding. No inference of unknown origin. |
| P3D2F §§7–12, P3D2G §§8–13, `ArkansasSourceReachabilityTest` 71 onward | Redacted saved replay had 185 funded target misses, 4,089 inner prices consumed and only seven available on trial 186. Reached 4,096 with 405 outer visits and 252 boxes. No proof of unsaved input parity. Synthetic Basic 2028 MFJ, two $250,000 own IRAs, empty primary Roth, $1,000 spouse inherited IRA last, $84,000 annual documented pension, $90,000 expenses, $6,000 spending draw, 22% target and zero indexing. Portfolio-wide exclusion of the state floor caused 189 trials, 4,096 prices, 417 visits and zero state outer calls. | Prove the inherited source unreachable under the federal ceiling before using the ordinary state floor. No inherited debit. $211,400 + $32,200 − $90,000 = $153,600 combined room. C $109,197.48 and W $44,402.52. Federal $35,932 and state $8,470.52 on N $232,660. Residual zero, previous cent short $0.0078. Two trials, 42 prices, 94 bounds, 31 visits. Saved replay after correction used two trials/40 prices in each of the initial and premium-aware passes. Native checkpoint confirmed in P3D2G:161. |

The first mechanism exhausted a local allowance and the second exhausted the shared target allowance. Neither is a numerical cycle or proof of insufficient assets. P3D2D's separate $5.11/$5.12 case tests the boundary between a last permitted success and requiring a 513th price. Increased budgets alone would mask weak exclusion bounds.

For completeness, initial pre-conversion and pre-funding worksheet comparisons derived from the stated inputs are $3,820 federal plus $1,362.41 regular state on the $50,000 P2 investment base before any IRA exclusion, and $6,440 federal plus $2,500.02 state on the $90,000 P3D2G joint base (no SS, RMD or premium). The P3D2E fixed split is $10,750 + $2,583.41. P3D2F's redacted failure occurred before the initial Medicare recalculation. The original unsaved monetary inputs and initial liability are not established.

### 3.5 Qualification, attribution and evidence failures

* P3D3C1:45–53 and P3D3C3:58–61. 2028 MFJ after January 1 death, under-65 couple, $60,000 ordinary pension replaced by $30,000 survivor pension, enough survivor IRA, no conversion. With $70,000 obligations and no life payment, $40,000 spending draw makes the ordinary base $70,000. W $6,880.22, state $2,014.59, federal $4,865.6264, excess $0.0036. A qualifying $100,000 payment removes that draw. Base $30,000 and lowest net $19,060 no longer clear the $39,292 gross and $30,200 net proof bounds. Strict refuses at zero funding. Regular Tax Only gives $302.04 state, no federal tax, retained $59,697.96. With $30,000 obligations and no payment the regular-only minimum is $312.67 because $312.66 still owes $312.67. This is an election and qualification gap. The original private low-income trial is unknown.
* P3D3C4/A/B. In 2056 an inactive primary IRA supplied **ordinary spending** during initial pricing with W = 0 and the spouse the sole active filer. The later native diagnostic resolved the source. The synthetic ages 61/62 failed while 63/64/67 finished. Timing changed which source was reached. A prior life receipt passed validation. No evidence of a funding loop or the private amounts. The rejection exposed household pooling without established tax payee succession.
* P3D3C4D0R §§4, 2035–37 examples. After a 2034 pre-RBD death, generic historical MI/FL attributed a $10,000 RMD ($246,000/24.6) to the inactive primary and stopped a $1,000 schedule. MI state $174.25. Controlled Arkansas and lifetime excluded that owner but missed successor assets, yielding $4,878.05 in 2037 versus $14,878.05 on $366,000 under the illustrated Owner assumption. This drove shared succession work, not a reason to change tax iteration. Do not carry these historical observations forward as current 2B MI failures or certify Arkansas succession by analogy.
* P3D1B documents 18,616 complete pension rows against 10,000 in v1. Computation finished but provenance capture refused. P3D2/2A record a Save election defect, History presentation and missing release files. These are storage, UI and packaging issues. No evidence that they changed the funding equation.

Per-iteration streams, initial liabilities, full taxable draws or premium sequences absent from these reports are unknown unless derived explicitly. No private replay was attempted. The historical record establishes rejected calculations and proof limits more often than wrong accepted amounts.

## 4. Matched controls and numerical safeguards

**New limited comparison.** Use `CompatibilityFixtures.planForResults` with `I0{1..4}-AR-singleHigh` and `I0{1..4}-AR-singleRmdHigh` in the same frozen helper, keeping the fixture's accepted 4% Estimator assumptions. These are supplemental applications of the production domain entry. Both two-year profiles completed for each lower configuration. First-year 2026 observations are identical across the two profiles. Compare with certified controlled High/RmdHigh values below. $500,000 IRA, $90,000 expenses, zero growth, no income before withdrawals or conversion. No independent AR Detailed admission.

| Method | Taxable federal | Federal | State | W | Medicare | Ending | Economic residual against displayed ending |
|---|---:|---:|---:|---:|---:|---:|---:|
| T01/02 | 91,085.640164 | 14,750.840836 | 0 | 14,750.840164 | 2,434.80 | 392,814.36 | −0.000836 |
| T03/04 | 98,431.35 | 16,366.897 | 4,581.25 | 20,948.15 | 3,583.20 | 385,468.653 | 0 |
| Controlled legacy High | 97,361.53 | 16,131.5366 | 3,746.79 | 19,878.33 | 3,583.20 | 386,538.4734 | 0 |

Off stays below MAGI $109,000. The other two exceed it. Estimator retains $0.003, controlled $0.0034. No inner iteration counters exported. The certified controlled records, all authority 2 and annual schema 3, are `U02-AR-singleBroker` (2026 zero income taxes and $567,565.20 ending), `U02-AR-singleRegular` (2026 $556.90 state, $2,578.50 funding), `U02-AR-singleHigh`, `L04-AR-singleHigh` and `L04-AR-singleRmdHigh`. Last two preserve modeled NIIT zero in both years. RmdHigh has $14,586.36 actually distributed in 2027. The U02 histories omit NIIT. The two L04 successes explain the two reserved 2B NIIT histories. None is independent T06.

**Existing non-Arkansas checks.**

* [G1H-4](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) 17–42 and `MedicareSettlementTest` 112–193. Single 2026 $500,000 IRA, $93,000 spending. Premium $0 → $2,434.80 → $3,583.20, funded AGI $107,910.26 → $111,031.79 → $112,504.10. Eleven inner updates per worksheet pass and final repricing. Last debit $15,920.901634 vs liability $15,920.902359. The older premium selection could stop too early. `9d32a40` introduced the shared closure. P3B's older Medicare description is superseded. `ArkansasProjectionIntegrationTest` 290–301 uses injected $105,000 interest, $25,394.55 tax draw and final $133,977.75 MAGI at $3,583.20.
* [2B annual evidence](STATE-RESTORE-2B-ANNUAL-EVIDENCE.md) and G1H-4. $294,240 conversion and $5,760 taxable of $14,400 annuity. Adding $218.88 NIIT and funding through an IRA crosses joint $410,000. Premium $14,109.60 → $17,580, funding $75,829.35 → $77,213.26. Florida positive controls do not prove simultaneous positive independent Detailed state and NIIT. Michigan indMI state $259.25, NIIT zero.
* `ArkansasAccountFundingTest` 294–309 reprices $195,000 evidenced interest through Single $200,000 MAGI with .038 × (W − 5,000) rounded. `ArkansasTargetCertificationTest` 262–276, $199,999.90 interest, $0.30 IRA, $100,000 Checking, target $183,900.15, C $0.25 and $0.01 NIIT. `ArkansasProjectionIntegrationTest` 275–286 yields $218.88 NIIT once on the annuity control under validation. These are isolated controls with injected facts or validation context. They establish algorithmic hooks only.
* `VirginiaFundingTest` 58–82. Single senior, $23,900 IRA spending, initial adjusted base $11,900 below $11,950. W = (780 + .02 × 1,420)/.88 ≈ $918.64. The threshold is crossed and the test converges. At $50,000 the 11.5% effective VA slope in phaseout gives W = (3,820 + 1,324.90)/.765 ≈ $6,725.36. No assumption that this proves every location near the jump.

* [STATE-EST-B0](../PHASE-STATE-EST-B0-ADVANCED-STATE-REGRESSION-BASELINE.md) 75–84 records a legacy 2026 joint $211,400 target. Michigan C $203,563.35, state $4,104.65, pretax funding $40,036.65, AGI $243,600.01. FL/IL C $207,668, state zero, W $35,932, AGI $243,600.00. The recorded cent difference was accepted at ordinary tolerance. It illustrates why imposing an exact non-exceedance rule everywhere would be a financial decision.

## 5. Source-level call paths

Line numbers refer to the entry commit. Class paths below are relative to [production](../src/main/java/com/daviddunn/retirementplanner/) or the parallel [test root](../src/test/java/com/daviddunn/retirementplanner/). PE = `domain/projection/ProjectionEngine`, AC = `ui/controller/ApplicationController`, CP = `app/projection/CompleteProjectionSnapshot`, RP = `app/socialsecurity/results/RetainedProjectionSnapshot`. Method names followed by ranges identify the relevant call sites.

### Fresh routing

```text
ui/MainWindow 1593–1635, runArkansasProjection 1282–1359 (shared asynchronous UI)
  AC.freshProjectionEntry 500 → app/projection/FinancialCapabilityResolution.freshEntry 162
    TaxPolicyResolution.fresh 45–69 → stateFor 168 → entryFor 179
    independent intent wins → Entry.INDEPENDENT even if state == ARKANSAS
      AC.beginIndependentTaxProjection 1433–1471
        domain/projection/IndependentTaxProjection.requireConfiguration 193
          domain/tax/IndependentPlanTaxPolicy.requireSupported 37–41
          PensionNiitPolicy.requireSupported, DetailedRetirementProfile.select 29
          domain/tax/state/ProductionStateTaxService.requireRetirement 50
        CP.FrozenIndependentTaxInputs 74–178 → execute 171
          T01 / ordinary T02 → IndependentTaxProjection.executeFrozen 211–235
            PE.forFrozenIndependentTaxPolicy → projectFederalOnly 1101
            or projectIndependentStrict 1058 → product profile → projectFederalOnly
          scoped T02 → PE.projectFrozenIndependentFederal 1039 → strict successor or bounded
          T03/T04 → PE.projectIndependentEstimated 584 → projectBasicEstimated 594
          ordinary T05/T06 → IndependentTaxProjection.executeFrozen → projectDetailed 238
            PE.projectDetailedRetirement 494 → requireDetailedRetirement, bindSuccession
            or ordinary shared profile → PE.projectWithOutcome
            or prior MI profile → PE.projectLiveNormalWithoutSpousalTreatment
    legacy Detailed Arkansas → Entry.ARKANSAS → AC.beginArkansasProjection 1288
      PE.forArkansasProduction 258 → AC.calculateControlledArkansas 1512
      PE.projectArkansasWithOutcome 184 → withArkansasRunControl 205
      projectWithOutcome → executeInternal 1581–1618 → runProjection
```

`FinancialCapabilityResolution.assess` 190–205 previews failures. `LegacyTaxPolicyCompatibility.interpret` 34–50 plus `TaxPolicyResolution.fresh` distinguish state-enabled explicit Basic (Estimator since B5B2D), Advanced (Detailed with guarded NIIT) and absent (Detailed, possible annuity inference). Off has separate federal behavior. Earlier Basic controlled tests and history still matter. Explicit independent configuration does not inherit those mode rules. PE:251 tests residence and :1587–1595 guards the general outcome entry. Dedicated Off and Estimator workers can run Arkansas residence, as section 4 shows. Removing one jurisdiction check cannot turn a Detailed request into a supported calculation.

### Annual loop and pricing

```text
PE.runProjection 1728–1974
  pricingFor 751 → TaxFundingCalculator.forProjection 70 → AnnualStateTaxPolicy + bracket fill
  validateProjectionInputs 69,1749 → separate ProjectedPortfolio, projected rules
  SocialSecurityProjectionIncomeProvider.calculate 1803
  annual taxable succession, applicable rollovers, RMD membership 1856–1889
  calculateProjectionYear 2017
    growth, active owners, selected pension and annual pricing 2093–2098
    opening RMD 2138, calculateRequiredMinimumDistribution 2703
    ProjectedWithdrawalAllocator.allocateHouseholdRmds 2203
    spending allocateAdditionalWithdrawal 2222 → TaxHouseholdContext.capture 2263
    schedule, fixed or bracket/custom target 2309–2368
    ├ Off / ordinary Detailed → RothConversionBracketFillCalculator.calculateConversion
    │   or attributable Detailed → calculateFundedConversion 2372
    │   ProjectedPortfolioRothConverter.convertHousehold 2459
    │   AnnualStateTaxPolicy.Disabled / Detailed.settle → settleOrdinary 70–92
    │   TaxFundingCalculator.calculate 484–743 → TaxIncomeCalculator.calculate
    │   → FederalTaxCalculator.calculate → optional ProductionStateTaxService.calculate 65
    ├ Estimator → calculateFundedConversion 2377 → same converter
    │   AnnualStateTaxPolicy.Estimated.settle 113–133 → BasicEstimatedTaxFundingCover
    │   .solveIndependent 103–133 → price 161 → BasicEstimatedStateTaxSettlement.price
    └ controlled → save target 2368 → ArkansasProjectionValidation.execute 2435
        → chosen conversion and funded allocation (below)
  MedicarePremiumCalculator.calculate 2490 → MedicareSettlement.retry 15–33
    changed premium → restart calculateProjectionYear 2498 from same opening state
    stable → HouseholdCashSettlement, actual portfolio, retained balance 2523–2603
  ProjectionYear 2635–2695 → next year RmdBalanceSnapshot.from 1950
```

All paths consume selected household SS, attributed spending and RMD traces, opening distribution separately, survivor filing context and actual conversions. Only supported profiles receive successor workers. `RunPricing.forPensions` 733 and `TaxFundingCalculator.withAnnualPensions` 143 bind annual independent receipts. `FederalTaxCalculator.calculate` 56–145 composes taxable SS, federal taxable income, rate tax and applicable `NetInvestmentIncomeTaxCalculator.calculate` 23/81. `TaxIncomeAttribution` and the seed contract separate input sources from completed NIIT evidence. `TaxFundingCalculator` 92–123 distinguishes retaining state pricing with `withBoundedNiit` from disabling state via `forBoundedFederalNiit`. T01/03/05 omit NIIT. ON requires a receipt even at zero.

### Controlled replacement inside the same year

```text
domain/projection/ArkansasProjectionValidation.execute 70–146
  active owners, selected pensions, dated facts, life principal, low-income selection
  domain/tax/ArkansasAnnualFunding.captureIncome 134–175 → Facts with federalPricing()
  ArkansasRothFunding.fixed 65 or targeted 77
    execute 93 → ProjectedPortfolioRothConverter.convertHousehold(active owners)
    targeted → ArkansasTargetBounds.federalUpper 144, prepareReachableStateFloor 126
      excludes 174 → taxFloor 204 → federalLiability 269 and optional state floor
      ArkansasRothFunding.Pass.search 200 → exact 218 → conversion then funding
  ArkansasMinimumFundingSolver.solve 54–98 → segments 103 → Pass.search 151
    ArkansasAnnualFunding.Evaluator.evaluate 236–281
      allocateTaxFundingWithdrawal → actual trace and balance delta
      rebuild TaxIncome, federalPricing.calculate → AnnualIncomeTaxFacts
      domain/tax/state/ArkansasProductionTaxCalculator.calculateUnregistered 179
        ArkansasIncomeReconciliation.reconcile → state/arkansas/ArkansasJointWorksheet
        → ArkansasRateWorksheet + ArkansasTaxRules
      candidate.deficit 193 / surplus 194 → interval taxFloor 284 where proved
  no target room → fixed zero fallback, proof gap → unavailable
  exhausted → priceTerminal 340 → verify deficit → FundingConstraint
  success → ArkansasValidationTax + ArkansasAnnualProvenance.capture 68
PE 2531 → ArkansasAnnualFunding.settle 204 → settleMinimumSufficient → accepted portfolio
```

Production supplies `AnnualEvidence.EMPTY` at PE:258–260. Test-only evidence injection in the package constructor at 287 does not grant public investment inputs. `ProductionStateTaxService` 41–42 rejects AR registration. `ProjectionYear` 702–716,830,1122 distinguishes estimated, ordinary and controlled evidence. The generic class names “Validation” and “Unregistered” still occur in live code.

### Acceptance, replay, reports and analyzer boundaries

| Consumer | Source and obligation |
|---|---|
| Independent | CP.captureIndependentTaxPolicy 445, independentProvenance 456, captureIndependentAnnual 481–528. Off uses federal evidence (V4 or scoped V10), Estimator requires estimated results, ordinary Detailed validates exactly one calculated state result and NIIT receipt count/scope. Profile-specific capture chooses annual 1/8/9/22 in the 2B inventory. CP.replayIndependentTaxPolicy 530 recomputes with frozen inputs and compares provenance and annual results. |
| Controlled | AC:1517–1533 rebuilds legacy input and preserves raw mode. CP.captureArkansas 1143 → RP.captureArkansas 548, gated capture 576–589. CP:625–638,1082–1128,1161–1196 check frozen origins, life payment and policy. RP:384–405,879–948,1531–1649 validates annual 3 and restores the retained evidence. Restore is distinct from rerunning today's optimizer. |
| Publication | AC.finishControlledArkansasProjection/finishControlledArkansasWork 1541–1599 also finish independent work. Cancellation, epoch, owner, revision and frozen input identity protect replacement. Failure keeps the prior accepted result. UI consumers can be located by `ResultsSummaryView` and `ProjectionYearDetailsPane` in section 7. `app/export/ProjectionPdfExporter` 146 and `ProjectionCsvExporter` 31 use `ArkansasValidationReport.captureAccepted` 42 for the controlled disclosure. |
| Fresh analysis | `ui/MainWindow` 451–496,523–534 and AC.blocksFreshBasicAnalysis 1329–1339 currently gate independent live input, accepted and baseline snapshots, estimates and menu state-tax availability. AC:261–315 checks current controlled association and `ConditionalBenefitAdmission.requireAnalyzerSupported`. SS-only uses `domain/socialsecurity/analysis/SocialSecurityStrategyCalculator` without this financial loop. |
| Integrated SS | `ui/socialsecurity/SocialSecurityStrategyAnalyzerDialog` 1045,1102–1104,1139,1276 and `SinglePersonIntegratedView` 207–232 → `ArkansasAnalysisProvenance` 192–315 → PE.runArkansasAnalysis/observeArkansasRuns 199–243. `app/socialsecurity/IntegratedSocialSecurityStrategyEvaluator` 139–148 and `LongevityContinuationSession` 118–149 are engine consumers. Exact ending and coverage checks still matter. |
| Monte Carlo | `ui/montecarlo/MonteCarloAnalysisView` 387–406, `MonteCarloStrategyComparisonView` 254–300 → `ArkansasAnalysisProvenance.runProduction` 291 or `runPairedProductionV2` 137. `app/montecarlo/MonteCarloAnalyzer` 176,368,438 and `MonteCarloStrategyComparisonAnalyzer` 195 use outcome projections. Check both roles even when projection UUIDs match. |
| Association and retention | AC:334–491 and `persistence/ProjectionSnapshotComponents.validateArkansasAnalyzer` 207 check original sources. `ArkansasAnalysisProvenance` 401–544 validates policies, payload, request, association and dependencies. `AnalysisCompatibilityPolicy` 14–25 marks stale policies. `persistence/AnalysisSnapshotCodec` 79–138,405–453,518–524 enforces digest and capacity. |

## 6. Scope of verification and reproducible size measurement

Read-only inspection used the governing [AGENTS](../AGENTS.md), [roadmap](Roadmap.md), [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [G1G sequence](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [STATE-RESTORE-1 decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) 133–183 and [audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md) 71–141. Compared [readiness](STATE-RESTORE-2B-READINESS-AND-ARCHITECTURE-ASSESSMENT.md), [implementation](STATE-RESTORE-2B-IMPLEMENTATION-REPORT.md), [admissions](STATE-RESTORE-2B-ADMISSION-MATRIX.md) 126–182, [annual evidence](STATE-RESTORE-2B-ANNUAL-EVIDENCE.md), [native record](STATE-RESTORE-2B-NATIVE-WINDOWS-ACCEPTANCE.md) and [certification](STATE-RESTORE-2B-CERTIFICATION.md). Follow-up evidence includes [Basic migration](../PHASE-STATE-EST-B5B2D-FRESH-BASIC-POLICY-MIGRATION-AND-ARKANSAS-RECONCILIATION.md) 71,102–124 and [explicit NIIT pricing](../TAX-CONFIG-B2-C-EXPLICIT-NIIT-PRICING-AND-FUNDING-INTEGRATION.md) 44–60.

No Maven, JUnit suite, permanent comparison, bounded regression, formal performance run, native acceptance or history migration in this phase. Existing tests below are source or previously reported evidence. The new numerical work was in-memory deterministic probes in sections 2 and 4 and the independent worksheet in section 3.3. One initial classpath precheck encountered a trailing empty separator. Later invocations trimmed it and verified the classpath entries against the workspace. No temporary files required.

For the size review use `git ls-files '*.java'`, count physical lines including comments/blanks, ignore a final empty split element, partition by `src/main/` and `src/test/` and by filename prefix `Arkansas`. Count other files and lines matching `Arkansas|ARKANSAS|Jurisdiction\.AR\b` once per line. This includes imports, messages and comments. To measure literal overlap, trim each line, drop empty lines and lines starting with slash, asterisk, `package` or `import` followed by a space, form overlapping windows of five retained lines **within** each file and match exact strings. Count each covered line on the Arkansas side once. This is a conservative textual measure, sensitive to naming and formatting. The 11-file comparison set is TaxFundingCalculator, RothConversionBracketFillCalculator, BasicEstimatedTaxFundingCover, AnnualStateTaxPolicy, ProjectionEngine, MedicareSettlement, HouseholdCashSettlement, ProjectedPortfolioRothConverter, ProjectedWithdrawalAllocator, FederalTaxCalculator and TaxIncomeCalculator. No conclusion about equivalent intent follows from an exact-match count.

## 7. Indexed sources

Phase keys M through P3D3C4D0R refer to the repository-root files below. Later C4D work separates shared succession, scheduling and MI evidence from Arkansas qualification. Use `git log --diff-filter=A --format="%h %s" -- <path>` to recover the first retained commit. A bundled commit can contain several earlier design steps.

### Later routing, evidence and dependency checks

* [R4-D5F5](../PHASE-R4-D5F5-FEDERAL-RETIREMENT-POLICY-INDEPENDENCE-ARCHITECTURE.md) 47–74 and the [admission audit](../ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) 107–219 distinguish shared federal work from the controlled state workflow.
* [B5B2E](../PHASE-STATE-EST-B5B2E-FRESH-SPOUSAL-ROTH-ADMISSION-AND-ACCEPTED-RESULT-PRESERVATION.md) 107–125, [B5B2F](../PHASE-STATE-EST-B5B2F-BASIC-UI-ADMISSION-ASYNC-LIFECYCLE-CERTIFICATION.md) 80–92 and [B5B2H](../PHASE-STATE-EST-B5B2H-STARTUP-WIZARD-AND-READINESS-RECONCILIATION.md) 62,182,314 distinguish legacy detailed tests and asynchronous workflow changes from fresh Basic. [B5C2](../PHASE-STATE-EST-B5C2-SHARED-STATE-TAX-POLICY-BOUNDARY.md) 47–51 retained the controlled exception when introducing the shared state policy boundary.
* [R4E-A](../R4E-A-INVESTMENT-INCOME-NIIT-ARCHITECTURAL-AUDIT.md) 193–240 and [R4E-A2](../R4E-A2-HISTORICAL-BROKERAGE-NIIT-COEXISTENCE-REGRESSION-AUDIT.md) 126–154 distinguish proof dependencies from future investment modeling.
* [Configuration dependency audit](../TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md) 83–159, [target architecture](../TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md) 49–75 and [B1](../TAX-CONFIG-B1-CANONICAL-FINANCIAL-POLICY-RESOLUTION-AND-COMPATIBILITY-CHARACTERIZATION.md) 80–103 explain missing-mode, Advanced, stale and controlled differences. [B2-A](../TAX-CONFIG-B2-A-SHARED-FINANCIAL-CAPABILITY-RESOLUTION.md) 36–75, [B2-F](../TAX-CONFIG-B2-F-CONSOLIDATED-CERTIFICATION-AND-B3-READINESS.md) 31–123 and the [B3 specification](../TAX-CONFIG-B2-F-B3-IMPLEMENTATION-SPECIFICATION.md) 26–130 preserve controlled entry and reporting boundaries.

### Design through succession

- [PHASE-6E-M-ALABAMA-ARKANSAS-TAX-AUDIT.md](../PHASE-6E-M-ALABAMA-ARKANSAS-TAX-AUDIT.md)
- [PHASE-6E-N2-ARKANSAS-PREPARATION.md](../PHASE-6E-N2-ARKANSAS-PREPARATION.md)
- [PHASE-6E-O-ARKANSAS-TAX-FUNDING-ARCHITECTURE.md](../PHASE-6E-O-ARKANSAS-TAX-FUNDING-ARCHITECTURE.md)
- [PHASE-6E-P1-ARKANSAS-TAX-IMPLEMENTATION.md](../PHASE-6E-P1-ARKANSAS-TAX-IMPLEMENTATION.md)
- [PHASE-6E-P2-ARKANSAS-FUNDING-SETTLEMENT-IMPLEMENTATION.md](../PHASE-6E-P2-ARKANSAS-FUNDING-SETTLEMENT-IMPLEMENTATION.md)
- [PHASE-6E-P3A-ARKANSAS-ROTH-OPTIMALITY-CERTIFICATION.md](../PHASE-6E-P3A-ARKANSAS-ROTH-OPTIMALITY-CERTIFICATION.md)
- [PHASE-6E-P3B-ARKANSAS-INTEGRATION-ADMISSION-REPORT.md](../PHASE-6E-P3B-ARKANSAS-INTEGRATION-ADMISSION-REPORT.md)
- [PHASE-6E-P3C1-PENSION-SOURCE-QUALIFICATION.md](../PHASE-6E-P3C1-PENSION-SOURCE-QUALIFICATION.md)
- [PHASE-6E-P3C2-ARKANSAS-DURABLE-HISTORY-PROVENANCE.md](../PHASE-6E-P3C2-ARKANSAS-DURABLE-HISTORY-PROVENANCE.md)
- [PHASE-6E-P3C3-ARKANSAS-PRODUCTION-READINESS.md](../PHASE-6E-P3C3-ARKANSAS-PRODUCTION-READINESS.md)
- [PHASE-6E-P3D1-ARKANSAS-PRODUCTION-ACTIVATION.md](../PHASE-6E-P3D1-ARKANSAS-PRODUCTION-ACTIVATION.md)
- [PHASE-6E-P3D1B-ARKANSAS-ANALYZER-PROVENANCE-CAPACITY.md](../PHASE-6E-P3D1B-ARKANSAS-ANALYZER-PROVENANCE-CAPACITY.md)
- [PHASE-6E-P3D1B-ARKANSAS-PROVENANCE-V2-IMPLEMENTATION.md](../PHASE-6E-P3D1B-ARKANSAS-PROVENANCE-V2-IMPLEMENTATION.md)
- [PHASE-6E-P3D2-ARKANSAS-NATIVE-ACCEPTANCE.md](../PHASE-6E-P3D2-ARKANSAS-NATIVE-ACCEPTANCE.md)
- [PHASE-6E-P3D2A-ARKANSAS-RELEASE-INTEGRITY.md](../PHASE-6E-P3D2A-ARKANSAS-RELEASE-INTEGRITY.md)
- [PHASE-6E-P3D2B-ARKANSAS-CONDITIONAL-INCOME-AND-UI-AUDIT.md](../PHASE-6E-P3D2B-ARKANSAS-CONDITIONAL-INCOME-AND-UI-AUDIT.md)
- [PHASE-6E-P3D2C-ARKANSAS-PROJECTION-FAILURE-UI.md](../PHASE-6E-P3D2C-ARKANSAS-PROJECTION-FAILURE-UI.md)
- [PHASE-6E-P3D2D-ARKANSAS-FUNDING-BUDGET-AUDIT.md](../PHASE-6E-P3D2D-ARKANSAS-FUNDING-BUDGET-AUDIT.md)
- [PHASE-6E-P3D2E-ARKANSAS-CAPPED-EXCLUSION-PROOF.md](../PHASE-6E-P3D2E-ARKANSAS-CAPPED-EXCLUSION-PROOF.md)
- [PHASE-6E-P3D2F-ARKANSAS-ACTUAL-PLAN-FUNDING-DIAGNOSTICS.md](../PHASE-6E-P3D2F-ARKANSAS-ACTUAL-PLAN-FUNDING-DIAGNOSTICS.md)
- [PHASE-6E-P3D2G-ARKANSAS-SOURCE-REACHABILITY-PROOF.md](../PHASE-6E-P3D2G-ARKANSAS-SOURCE-REACHABILITY-PROOF.md)
- [PHASE-6E-P3D3A-ARKANSAS-CONDITIONAL-BENEFITS-ARCHITECTURE.md](../PHASE-6E-P3D3A-ARKANSAS-CONDITIONAL-BENEFITS-ARCHITECTURE.md)
- [PHASE-6E-P3D3C-ARKANSAS-LIFE-PRINCIPAL-IMPLEMENTATION.md](../PHASE-6E-P3D3C-ARKANSAS-LIFE-PRINCIPAL-IMPLEMENTATION.md)
- [PHASE-6E-P3D3C1-ARKANSAS-DEATH-LOW-INCOME-AUDIT.md](../PHASE-6E-P3D3C1-ARKANSAS-DEATH-LOW-INCOME-AUDIT.md)
- [PHASE-6E-P3D3C2-ARKANSAS-NATIVE-LOW-INCOME-DIAGNOSTICS.md](../PHASE-6E-P3D3C2-ARKANSAS-NATIVE-LOW-INCOME-DIAGNOSTICS.md)
- [PHASE-6E-P3D3C3-ARKANSAS-REGULAR-TAX-ONLY.md](../PHASE-6E-P3D3C3-ARKANSAS-REGULAR-TAX-ONLY.md)
- [PHASE-6E-P3D3C4-ARKANSAS-DEATH-RECEIPT-AUDIT.md](../PHASE-6E-P3D3C4-ARKANSAS-DEATH-RECEIPT-AUDIT.md)
- [PHASE-6E-P3D3C4A-CLAIMING-AGE-DIFFERENTIAL-AUDIT.md](../PHASE-6E-P3D3C4A-CLAIMING-AGE-DIFFERENTIAL-AUDIT.md)
- [PHASE-6E-P3D3C4B-HOUSEHOLD-COMMINGLING-AUDIT.md](../PHASE-6E-P3D3C4B-HOUSEHOLD-COMMINGLING-AUDIT.md)
- [PHASE-6E-P3D3C4C-SPOUSAL-SUCCESSION-DESIGN.md](../PHASE-6E-P3D3C4C-SPOUSAL-SUCCESSION-DESIGN.md)
- [PHASE-6E-P3D3C4D-R1-SURVIVOR-OWNERSHIP-FOUNDATION.md](../PHASE-6E-P3D3C4D-R1-SURVIVOR-OWNERSHIP-FOUNDATION.md)
- [PHASE-6E-P3D3C4D-R2A-SURVIVOR-RMD-IMPLEMENTATION.md](../PHASE-6E-P3D3C4D-R2A-SURVIVOR-RMD-IMPLEMENTATION.md)
- [PHASE-6E-P3D3C4D-R2A1-UNIFIED-SPOUSAL-INHERITANCE.md](../PHASE-6E-P3D3C4D-R2A1-UNIFIED-SPOUSAL-INHERITANCE.md)
- [PHASE-6E-P3D3C4D-R2A2A-SPOUSE-OWNER-IRA-RMD.md](../PHASE-6E-P3D3C4D-R2A2A-SPOUSE-OWNER-IRA-RMD.md)
- [PHASE-6E-P3D3C4D-R2A2A1-ATTRIBUTION-REUSE.md](../PHASE-6E-P3D3C4D-R2A2A1-ATTRIBUTION-REUSE.md)
- [PHASE-6E-P3D3C4D-R2A2A2-OWNER-IRA-RMD-EXECUTION.md](../PHASE-6E-P3D3C4D-R2A2A2-OWNER-IRA-RMD-EXECUTION.md)
- [PHASE-6E-P3D3C4D-R2A2B-401K-SPOUSAL-ROLLOVER.md](../PHASE-6E-P3D3C4D-R2A2B-401K-SPOUSAL-ROLLOVER.md)
- [PHASE-6E-P3D3C4D-R2A3A-SPOUSE-BENEFICIARY-IRA-RMD.md](../PHASE-6E-P3D3C4D-R2A3A-SPOUSE-BENEFICIARY-IRA-RMD.md)
- [PHASE-6E-P3D3C4D-R2A3B-401K-BENEFICIARY-RMD.md](../PHASE-6E-P3D3C4D-R2A3B-401K-BENEFICIARY-RMD.md)
- [PHASE-6E-P3D3C4D-R2A4-M1-REGRESSION-TEST-MAINTENANCE.md](../PHASE-6E-P3D3C4D-R2A4-M1-REGRESSION-TEST-MAINTENANCE.md)
- [PHASE-6E-P3D3C4D-R2A4-SUCCESSOR-ORDINARY-WITHDRAWALS.md](../PHASE-6E-P3D3C4D-R2A4-SUCCESSOR-ORDINARY-WITHDRAWALS.md)
- [PHASE-6E-P3D3C4D-R2B-A-DEATH-YEAR-POST-RBD-RMD-AUDIT.md](../PHASE-6E-P3D3C4D-R2B-A-DEATH-YEAR-POST-RBD-RMD-AUDIT.md)
- [PHASE-6E-P3D3C4D-R2B-B-IRA-DEATH-YEAR-POST-RBD-EXECUTION.md](../PHASE-6E-P3D3C4D-R2B-B-IRA-DEATH-YEAR-POST-RBD-EXECUTION.md)
- [PHASE-6E-P3D3C4D-R2B-C-401K-POST-RBD-BENEFICIARY-EXECUTION.md](../PHASE-6E-P3D3C4D-R2B-C-401K-POST-RBD-BENEFICIARY-EXECUTION.md)
- [PHASE-6E-P3D3C4D-R2B-D-401K-POST-RBD-OWNER-ROLLOVER.md](../PHASE-6E-P3D3C4D-R2B-D-401K-POST-RBD-OWNER-ROLLOVER.md)
- [PHASE-6E-P3D3C4D-R3-A-ROTH-CONVERSION-POLICY-AUDIT.md](../PHASE-6E-P3D3C4D-R3-A-ROTH-CONVERSION-POLICY-AUDIT.md)
- [PHASE-6E-P3D3C4D-R3-B-ROTH-SCHEDULING-CONFIGURATION.md](../PHASE-6E-P3D3C4D-R3-B-ROTH-SCHEDULING-CONFIGURATION.md)
- [PHASE-6E-P3D3C4D-R3-C-ROTH-SCHEDULING-FINANCIAL-EXECUTION.md](../PHASE-6E-P3D3C4D-R3-C-ROTH-SCHEDULING-FINANCIAL-EXECUTION.md)
- [PHASE-6E-P3D3C4D-R3-D-ROTH-SCHEDULING-INTEGRATION-ACCEPTANCE.md](../PHASE-6E-P3D3C4D-R3-D-ROTH-SCHEDULING-INTEGRATION-ACCEPTANCE.md)
- [PHASE-6E-P3D3C4D-R3-E1-MICHIGAN-ROTH-SCHEDULING-CERTIFICATION.md](../PHASE-6E-P3D3C4D-R3-E1-MICHIGAN-ROTH-SCHEDULING-CERTIFICATION.md)
- [PHASE-6E-P3D3C4D-R3-E1A-MICHIGAN-SHARED-FACTS-DEDUCTION-ELECTIONS.md](../PHASE-6E-P3D3C4D-R3-E1A-MICHIGAN-SHARED-FACTS-DEDUCTION-ELECTIONS.md)
- [PHASE-6E-P3D3C4D-R4-A-SURVIVOR-ROTH-SOURCE-ARCHITECTURE.md](../PHASE-6E-P3D3C4D-R4-A-SURVIVOR-ROTH-SOURCE-ARCHITECTURE.md)
- [PHASE-6E-P3D3C4D-R4-B-SURVIVOR-IRA-ROTH-CONVERSION-EXECUTION.md](../PHASE-6E-P3D3C4D-R4-B-SURVIVOR-IRA-ROTH-CONVERSION-EXECUTION.md)
- [PHASE-6E-P3D3C4D0R-RMD-ROTH-MINIMAL-CHANGE-AUDIT.md](../PHASE-6E-P3D3C4D0R-RMD-ROTH-MINIMAL-CHANGE-AUDIT.md)

### Production files and Results views

- [app/export/ArkansasValidationReport.java](../src/main/java/com/daviddunn/retirementplanner/app/export/ArkansasValidationReport.java)
- [app/socialsecurity/results/ArkansasAnalysisEvidenceV2.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasAnalysisEvidenceV2.java)
- [app/socialsecurity/results/ArkansasAnalysisProvenance.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasAnalysisProvenance.java)
- [app/socialsecurity/results/ArkansasAnalysisProvenanceReader.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasAnalysisProvenanceReader.java)
- [app/socialsecurity/results/ArkansasDeterministicEvidence.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasDeterministicEvidence.java)
- [app/socialsecurity/results/ArkansasIndividualMortalityEvidence.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasIndividualMortalityEvidence.java)
- [app/socialsecurity/results/ArkansasPairedEvidence.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasPairedEvidence.java)
- [app/socialsecurity/results/ArkansasWeightedAttribution.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasWeightedAttribution.java)
- [domain/model/ArkansasLowIncomePolicy.java](../src/main/java/com/daviddunn/retirementplanner/domain/model/ArkansasLowIncomePolicy.java)
- [domain/projection/ArkansasAnnualProvenance.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ArkansasAnnualProvenance.java)
- [domain/projection/ArkansasLowIncomeDiagnostic.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ArkansasLowIncomeDiagnostic.java)
- [domain/projection/ArkansasProjectionUnavailableException.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ArkansasProjectionUnavailableException.java)
- [domain/projection/ArkansasProjectionValidation.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ArkansasProjectionValidation.java)
- [domain/projection/ArkansasValidationTax.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ArkansasValidationTax.java)
- [domain/tax/ArkansasAnnualFunding.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/ArkansasAnnualFunding.java)
- [domain/tax/ArkansasMinimumFundingSolver.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/ArkansasMinimumFundingSolver.java)
- [domain/tax/ArkansasRothFunding.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/ArkansasRothFunding.java)
- [domain/tax/ArkansasTargetBounds.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/ArkansasTargetBounds.java)
- [domain/tax/state/ArkansasIncomeReconciliation.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasIncomeReconciliation.java)
- [domain/tax/state/ArkansasPensionPreflight.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasPensionPreflight.java)
- [domain/tax/state/ArkansasProductionTaxCalculator.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasProductionTaxCalculator.java)
- [domain/tax/state/ArkansasRecipientDiagnostic.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasRecipientDiagnostic.java)
- [domain/tax/state/ArkansasTaxEvidence.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasTaxEvidence.java)
- [domain/tax/state/ArkansasTaxIssue.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasTaxIssue.java)
- [domain/tax/state/arkansas/ArkansasJointWorksheet.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasJointWorksheet.java)
- [domain/tax/state/arkansas/ArkansasRateWorksheet.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasRateWorksheet.java)
- [domain/tax/state/arkansas/ArkansasRetirementEligibility.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasRetirementEligibility.java)
- [domain/tax/state/arkansas/ArkansasTaxRules.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasTaxRules.java)
- [ui/ArkansasProjectionWarning.java](../src/main/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionWarning.java)
- [ui/controller/ArkansasLowIncomeDiagnosticFile.java](../src/main/java/com/daviddunn/retirementplanner/ui/controller/ArkansasLowIncomeDiagnosticFile.java)
- [ui/controller/ArkansasRecipientDiagnosticFile.java](../src/main/java/com/daviddunn/retirementplanner/ui/controller/ArkansasRecipientDiagnosticFile.java)
- [ui/summary/ProjectionYearDetailsPane.java](../src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java)
- [ui/views/ResultsSummaryView.java](../src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java)

### Arkansas fixtures and tests

- [app/socialsecurity/ArkansasLongevityValidationTest.java](../src/test/java/com/daviddunn/retirementplanner/app/socialsecurity/ArkansasLongevityValidationTest.java)
- [app/socialsecurity/ArkansasProvenanceV2CapacityProbeTest.java](../src/test/java/com/daviddunn/retirementplanner/app/socialsecurity/ArkansasProvenanceV2CapacityProbeTest.java)
- [app/socialsecurity/results/ArkansasFundingProvenanceTest.java](../src/test/java/com/daviddunn/retirementplanner/app/socialsecurity/results/ArkansasFundingProvenanceTest.java)
- [domain/projection/ArkansasLifePrincipalProjectionTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasLifePrincipalProjectionTest.java)
- [domain/projection/ArkansasLowIncomeDiagnosticsTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasLowIncomeDiagnosticsTest.java)
- [domain/projection/ArkansasProductionPerformanceTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasProductionPerformanceTest.java)
- [domain/projection/ArkansasProjectionIntegrationTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasProjectionIntegrationTest.java)
- [domain/projection/ArkansasRecipientClaimingAgeTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasRecipientClaimingAgeTest.java)
- [domain/projection/ArkansasRegularTaxOnlyTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasRegularTaxOnlyTest.java)
- [domain/projection/ArkansasValidationAnalysisTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/ArkansasValidationAnalysisTest.java)
- [domain/tax/ArkansasAccountFundingTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasAccountFundingTest.java)
- [domain/tax/ArkansasCappedExclusionProofTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasCappedExclusionProofTest.java)
- [domain/tax/ArkansasDomainCalculationTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasDomainCalculationTest.java)
- [domain/tax/ArkansasLowIncomeExactFundingDiagnosticsTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasLowIncomeExactFundingDiagnosticsTest.java)
- [domain/tax/ArkansasSourceReachabilityTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasSourceReachabilityTest.java)
- [domain/tax/ArkansasTargetCertificationTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/ArkansasTargetCertificationTest.java)
- [domain/tax/state/ArkansasLifePrincipalReconciliationTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasLifePrincipalReconciliationTest.java)
- [domain/tax/state/ArkansasRecipientDiagnosticTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/ArkansasRecipientDiagnosticTest.java)
- [domain/tax/state/arkansas/ArkansasFundingArchitectureTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasFundingArchitectureTest.java)
- [domain/tax/state/arkansas/ArkansasFundingCounterexampleTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasFundingCounterexampleTest.java)
- [domain/tax/state/arkansas/ArkansasWorksheetTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/tax/state/arkansas/ArkansasWorksheetTest.java)
- [ui/ArkansasProjectionFailureUiTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/ArkansasProjectionFailureUiTest.java)
- [ui/ArkansasWorkflowUiTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/ArkansasWorkflowUiTest.java)
- [ui/controller/ArkansasControlledWorkflowTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/ArkansasControlledWorkflowTest.java)
- [ui/controller/ArkansasRecipientDiagnosticFileTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/ArkansasRecipientDiagnosticFileTest.java)
- [ui/montecarlo/ArkansasMonteCarloLaunchTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/montecarlo/ArkansasMonteCarloLaunchTest.java)
- [ui/socialsecurity/ArkansasExhaustiveLaunchTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasExhaustiveLaunchTest.java)
- [ui/socialsecurity/ArkansasIndividualAnalyzerLaunchTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasIndividualAnalyzerLaunchTest.java)
- [ui/socialsecurity/ArkansasSocialSecurityLaunchTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasSocialSecurityLaunchTest.java)
- [ui/socialsecurity/ArkansasWeightedLauncherPerformanceTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/socialsecurity/ArkansasWeightedLauncherPerformanceTest.java)
- [ui/wizard/ArkansasHistoryUiTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/wizard/ArkansasHistoryUiTest.java)
