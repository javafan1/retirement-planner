# R4-D2 spousal inheritance admission safety

## Root cause and reproduced behavior

The starting local and tracked main checkpoint was `b97e7fcbfdd13a3a8c9edba15792e3a43f21c342`. The D1 report was already untracked. All fixtures are synthetic.

`ApplicationController.getCurrentProjection` checks the normal R2/R3 route predicates before publishing a result. A false R2 request could mean empty inventory, missing election, unsupported source family, or a death in the final projection year. With a legacy request, all of these outcomes previously fell through to `projectWithOutcome`. `ProjectionEngine.executeInternal` then called `runProjection` without `SpousalIraRmdPolicy`. In ordinary non-lifetime execution the eligible-owner set could still contain the deceased owner, and the generic allocator used the original owner and that owner's Roth destination. `RetirementOwnershipResolver` never supplied a successor binding to that execution.

Before editing production, a focused controller run passed eight characterization cases (Maven exit 0). Seven showed generic execution: ordinary IRA without an election before and after RBD, ordinary IRA on a source-bearing final-year death, standalone rollover IRA, standalone traditional 403(b), and two pre-existing inherited account cases. The three ordinary IRA cases and the rollover IRA and 403(b) cases executed a $20,000 conversion attributed to the deceased original owner in the death year. The two inherited cases completed with a separate survivor-original conversion; that conversion was lawful on its own and was not evidence of an inherited-source conversion. The inherited types have no ordinary owner RMD and the generic run supplies no beneficiary membership. The eighth control ran a certified IRA Owner case and executed no death-year conversion.

| Scenario | Before | D2 normal live behavior |
| --- | --- | --- |
| Certified ordinary IRA or traditional 401(k) route | R2 constructor and annual treatment; supported chronology and qualified evidence required | Same financial dispatch and independent replay |
| Positive deceased-owned retirement source without an applied route | Generic legacy controller could execute with original deceased-owner RMD/conversion identity | Typed refusal with account family and reason |
| Source-bearing final-year death | Legacy fallback possible; R3 already refused | Legacy fallback refuses; R3 refusal retained |
| Truly empty deceased inventory, with independently owned survivor assets | N3 supported under the existing normal R3 gate | Retained. Ordinary live guard also permits zero-balance placeholders without opening RMD exposure |
| Positive pre-existing inherited traditional/Roth IRA | Existing R2 applied constructor refused. Ordinary fallback could run; versioned no-death ordinary route could run | Explicit Florida Basic normal live refusal, including no new death. No new distributions are modeled |
| Mixed family already caught by certified constructor/membership | R2 typed refusal | Retained; no expansion |

## Exact correction

- `ProjectionEngine.projectLiveNormalWithoutSpousalTreatment` is the explicit desktop fallback boundary, called by `ApplicationController` in place of the unqualified generic method. It reuses the existing Florida Basic resolved-mode predicate. It checks original account ownership, modeled date, horizon, and relevant balance/opening evidence before calling the existing financial engine.
- `SpousalInheritanceAdmission` rejects a deceased-owner retirement source with positive current balance or positive applicable prior/distributed opening evidence when the desktop fallback would otherwise omit treatment. Positive pre-existing inherited positions are separately rejected. Identifier-free detail names the family and distinguishes a final-year death or missing election where applicable. The existing `SpousalIraRmdUnavailable` channel already presents concise text and leaves accepted results intact.
- `ProjectionEngine.projectNormalWithRothScheduling` applies the inherited-position check before the versioned live run. The existing versioned death gate, certified source checks and R4 scope still determine which source-bearing or no-op death scenarios are allowed. `CompleteProjectionSnapshot` uses the explicitly named versioned replay entry point so a historically retained run can still be independently recalculated using the earlier applied scope and compared to its stored annual graph.
- Generic engine overloads used as historical/analysis primitives retain their original arithmetic and API. This phase does not certify or change projections outside Florida Basic normal live workflow, and it does not introduce a new financial analysis admission policy. A caller that explicitly invokes those compatibility primitives can still obtain generic arithmetic for unsupported retirement inputs. Ordinary historical results restore their retained payload and identity. No plan serialization, schema, tax rule, RMD formula, scheduling policy, allocator or UI input changed.

## Test and preservation evidence

`SpousalLiveAdmissionSafetyTest` now tests the eight pre-change fixture combinations at the guarded boundary. It also tests both positive inherited types without a new death under legacy and explicit R3, verifies historical versioned calculation remains available for comparison, verifies final-year refusal keeps the prior accepted UUID and conversion, and verifies a zero deceased-owned Roth and an independently owned survivor IRA allow one $20,000 survivor receipt. The final-year preservation control confirms a positive ordinary RMD while alive and then refuses the changed death input before a replacement projection can be published.

Focused coverage includes R2 IRA/401(k) mandatory and beneficiary receipts, direct rollover identity, R3 scheduling, R4 successor tax attribution, owner priority, bracket/fixed paths, and replay/tamper assertions. Existing numeric controls include the $246,000 ÷ 24.6 = $10,000 mandatory distribution and separate $20,000 conversion, and the post-RBD employer fixture's $35,609.76 January minimum, $402,390.24 direct rollover and $45,496.77 household taxable RMD total.

The persistence test previously had the live controller create a legacy no-election result as setup. It now asserts the live refusal and constructs the same kind of legacy artifact using historical arithmetic. Its original assertions still round-trip Save/Open and two-way Swap and compare the retained legacy UUID, inputs and annual rows against the separately certified result.

Production files changed: `ProjectionEngine.java`, `SpousalInheritanceAdmission.java`, `ApplicationController.java`, `CompleteProjectionSnapshot.java`. Test files changed: new `SpousalLiveAdmissionSafetyTest.java`; updated `ProjectionSnapshotPersistenceTest.java`.

## Verification

Focused selector: `SpousalLiveAdmissionSafetyTest,*Spousal*Test,*Roth*Test,ProjectionSnapshotPersistenceTest`. Bounded selector: unchanged `target/r2a4-suite-selector.txt`. Its exclusions are `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest`, and `MonteCarloExpenseGeneratorTest`.

| Run | Passed | Failures | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Pre-change reproduction | 8 | 0 | 0 | 0 | 0 |
| Final focused | 491 | 0 | 0 | 0 | 0 |
| Established bounded | 5,855 | 0 | 0 | 35 | 0 |

Logs are `target/d2-before.log`, `target/d2-focused-verified.log`, and `target/d2-bounded.log`. Early focused runs exposed that the historical test produced its artifact via the live fallback and then that the replacement fixture needed the complete noninvestable year records and the original financial mode stamp. Those are fixture corrections, and the live refusal and frozen-history assertions now run together.

The bounded run executed 5,890 tests including 35 established skips and passed the Stage 5D cancellation and worker-cleanup tests. Git worktree and index whitespace checks passed. The index remains empty and HEAD is unchanged.

## Deferred scope and native Windows retest

Inherited beneficiary schedules for positions already present at opening, statutory final-year-only execution, standalone original rollover IRA/403(b) succession, combined post-RBD families, and Roth beneficiary treatment remain deferred. Employing the oldest compatibility engine as a new projection route would bypass this phase's live admission. Future work should first certify independent owner/recipient and mandatory-debit arithmetic before widening supported paths.

1. In a synthetic Florida Basic file, accept a no-death or truly empty-decedent projection. Check both death directions and elections and compare survivor RMDs, tax-funding cash and same-owner Roth receipts with the original input.
2. With a positive decedent rollover IRA or 403(b), or a traditional IRA and no election, apply death. Verify the new reason identifies the family, plan edits remain intact, and the previous accepted graph remains available. Repeat a final-year death where a mandatory distribution is due.
3. Add a positive inherited IRA already at opening, with no new death. Verify a beneficiary-treatment refusal instead of an ordinary fallback. Remove it in the synthetic file and confirm a certified R2 case works afterward.
4. Open retained pre-D2 historical results and use Save As and two-way Swap. Compare UUIDs, applied policy disclosure and frozen financial rows. Explicit recalculation of an unsupported live input should now refuse even when the frozen artifact remains valid.
5. Stop for native acceptance before starting another phase.
