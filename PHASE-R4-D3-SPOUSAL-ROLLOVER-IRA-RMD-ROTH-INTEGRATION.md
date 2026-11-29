# R4-D3 spousal rollover IRA integration

## 1. Executive summary

**Stopped at the required historical compatibility gate.** Federal rules support treating a fully pretax original rollover IRA as a traditional IRA under an otherwise eligible spousal route. The current applied policy excluded the persisted rollover subtype, and a synthetic reproduction proves that an existing protected result can be accepted and independently restored with that subtype present. Replacing the subtype predicates in the existing applied policy would make the same frozen input fail today’s opening-at-death evidence checks. Simply skipping those checks would expose omitted mandatory distributions or an unsupported funding shortfall.

The recommended next change is a separately bound rollover-IRA-family execution revision. Existing R2, R3 and R4 identities and original schema numbers can remain intact if the new marker and existing rows suffice. Financial implementation is pending approval of that compatibility approach and of the handling of death-year amounts already paid before projection begins.

## 2. Federal rule and model boundary

- A same-owner traditional IRA remains a traditional IRA after eligible employer-plan assets have previously been rolled into it. Its current IRA status governs this succession question, while original model occurrence and subtype remain useful for reporting. Under the supported fully pretax assumption, traditional distributions and conversions are taxable as applicable. An account label does not establish IRA basis, beneficiary designations, or unrestricted withdrawal rights. [IRS Publication 590-A, 2025](https://www.irs.gov/publications/p590a) · [IRS rollover guidance](https://www.irs.gov/retirement-plans/plan-participant-employee/rollovers-of-retirement-plan-and-ira-distributions)
- A qualifying sole surviving spouse with unrestricted rights can treat the IRA as their own, or can retain beneficiary treatment under the appropriate rules. R2's January 1 of the following year is a modeled effective date. First distribution year and statutory required beginning date are distinct. Where a decedent minimum is due, satisfy the remaining amount from the applicable decedent group, separate from the survivor's own obligation and any discretionary conversion. A required distribution is ineligible for rollover or conversion. [IRS Publication 590-B, 2025](https://www.irs.gov/publications/p590b) · [IRS Publication 590-A, 2025](https://www.irs.gov/publications/p590a)
- Use the traditional and rollover occurrences in the same eligible IRA group when their ownership, beneficiary and valuation facts permit. Multiple designated-beneficiary patterns can change death-year satisfaction rules and remain outside scope. Retained beneficiary assets require their own after-death rules. Aledrix's exclusion of those assets from the R4 ordinary source allocator is a model boundary. [T.D. 10001, 26 CFR §1.408-8, generally applicable to RMD years starting January 1, 2025](https://www.irs.gov/irb/2024-33_IRB)

The proposed admission assumes the same sole eligible spouse, unrestricted rights and fully pretax compatible history as the existing applied R2 path. `RetirementOwnershipResolver.resolveForPlanning` already makes those explicit scenario assumptions. A rollover subtype supplies no new evidence to extend them. A newly modeled employer direct rollover requires separate plan terms and mandatory exclusion, and its original 401(k) identity remains authoritative.

## 3. Account identity

| Position | Persisted or derived identity | Consequence |
| --- | --- | --- |
| Original traditional IRA | `TraditionalIRA`, `TRADITIONAL_IRA`, JSON `traditional` | Current applied spousal IRA route |
| Original rollover IRA | `RolloverIRA`, `ROLLOVER_IRA`, JSON `rollover` | Current living owner IRA/Roth path. Proposed succession binds this same original occurrence |
| Pre-existing external inherited traditional IRA | `InheritedTraditionalIRA`, JSON `inheritedTraditional`, separate original-owner metadata | D2 positive-balance guard retained. No external payout schedule |
| Modeled spousal succession of an original IRA | Original occurrence plus annual effective owner or beneficiary disposition | One projected balance and separate legal recipient evidence. Do not create a second position |
| Modeled employer direct rollover | Original `TRADITIONAL_401K` occurrence plus `Spousal401kRollover` evidence | Distinct employer-origin history. No new successor Roth authority here |

## 4. Pre-change source and predicate audit

1. `AccountType.getRmdAccountCategory`, `RmdBalanceAggregator`, `OwnerRmdCalculator`, `RmdBalanceSnapshot` and `ProjectedWithdrawalAllocator.applyOwnerIraRmd` already group traditional and rollover IRA balances for ordinary owner RMDs and debit eligible occurrences. `OpeningRmdCalculator` distinguishes prior value, required amount and presatisfied distribution for ordinary owners. `RothConversionEligibilityPolicy.isSupportedPretaxSource` already admits original rollover IRAs, subject to same-owner destination, projected available principal and the rest of the existing gates.
2. `SpousalIraRmdPolicy.requested` and `beneficiaryRequested` request only `TRADITIONAL_IRA`. `SpousalInheritanceAdmission` exposes those results while counting literal ordinary traditional IRAs separately from the full deceased type breakdown. The D2 Florida Basic live guard rejects unsafe non-applied execution. R3's outer death gate independently requires a supported applied route or the N3 no-source branch.
3. `SpousalIraRmdPolicy` constructor only recognizes ordinary traditional IRAs for IRA completeness, prior-payment and cleared-history evidence. A positive other-family occurrence can refuse under the death-year gate. `membership` excludes positive deceased rollover IRAs and separately excludes positive survivor-original rollover IRAs. `ProjectionEngine.requiresSpousalOpeningHistory` exposes the same ordinary IRA-only boundary for the opening workflow.
4. `SpousalInheritanceDisposition` and `RetirementOwnershipResolver` have literal subtype gates when building own-IRA assumptions, preserving beneficiary status and binding a death-year recipient. `SpousalIraRmdMembership` separately has literal family gates for beneficiary group, successor-owner balance and death-year aggregate. All of these must use the same scoped revision. `ProjectedWithdrawalAllocator` and successor ordinary attribution must debit only positions in the admitted group.
5. `SurvivorIraConversionSources.from` only authorizes an eligible ordinary traditional successor. `IncomeSourceAttribution` also has exact traditional subtype guards on successor conversion and death-year authorization. `ProjectedPortfolioRothConverter` and the bracket trial must use the same eligible occurrences, exact original type and actual effective recipient. R3 positive-RMD events, retries, taxes and Medicare operate from the resulting accepted mandatory and conversion rows.
6. `CompleteProjectionSnapshot.validateSpousalIraRmd` independently recalculates protected annual data using versioned or schema-directed execution. `RetainedProjectionSnapshot.restoreSpousalIraRmd` also rebuilds ownership for receipt reconstruction. Changing only admission, only annual allocation or only one of those replay/restore paths is insufficient.

## 5. Reproduced compatibility blocker and financial controls

`RolloverIraHistoricalBoundaryTest` builds synthetic Florida Basic 2040 cases in both death directions and with both spousal elections. The owner dies at age 80 after RBD, the survivor turns 75, and all current balances remain separate. The protected death-year schema records **$50,000**, from $808,000 ÷ 20.2 plus $246,000 ÷ 24.6. The same frozen input carries a deceased `ROLLOVER_IRA` with $0 current and a persisted $202,000 prior December 31 amount. The old completeness gate ignores a zero-current nonmatching subtype and the ownership resolver omits it. It therefore contributes $0 to the old result and replay reproduces $50,000.

Under a simple family replacement, the existing constructor would now enforce opening-at-death equal prior/opening balances on that rollover occurrence and refuse it. That would make the already valid retained artifact unreadable through independent verification. If the balance check were bypassed, the new obligation from the persisted prior value would add $10,000 before considering any payment or funding evidence. The $50,000 assertion characterizes old execution and does not endorse omitting that amount under new live treatment.

Proposed financial oracles for approved implementation:

| Fixture | Expected result |
| --- | --- |
| Before RBD and before first distribution year, one $100,000 fully pretax rollover IRA, survivor of eligible age, zero growth and no spending | No inherited-source conversion in death year. Owner, explicit R4 and Continue can convert $20,000 in first following year if there is no applicable minimum or ordinary debit. Balance $80,000, Roth +$20,000, one $20,000 survivor taxable conversion, no household spending cash. Beneficiary and absent R4 each yield $0 inherited conversion |
| Post-RBD, age 80, $202,000 prior December 31 IRA total split over ordinary and original rollover occurrences | $10,000 decedent group RMD. Independently owned $246,000 survivor IRA value at age 75 yields separate $10,000. Group draws cannot use survivor balance to satisfy decedent requirement. Repeat both election and death direction, multiple occurrences, depletion and resolved group-level presatisfaction |
| Same $10,000 decedent obligation with $4,000 proven previously paid or $10,000 fully paid | Remaining in-period cash $6,000 or $0. Positive mandatory event remains $10,000. Underlying taxable amounts attributed and accounted for once under an approved timing/receipt policy. Existing January 1 route refuses nonzero opening-at-death paid data, so this is an oracle proposal rather than a certified path |
| Successor conversion request $40,000, $15,000 surviving original capacity and at least $25,000 admitted successor capacity after mandatory debits | Original $15,000 then successor $25,000. Survivor Roth credited and taxable conversion recognized once for $40,000. Repeat fixed and bracket trial across both original IRA subtypes and prove retained beneficiary and employer rollover remain excluded |
| R3 policies with $10,000 current aggregate obligation and a later zero-RMD year in window | Continue can convert after RMD; Skip resumes in the later year; Permanent preserves the earlier trigger. Presatisfied minimum is a real event. Zero amount in a recognized family is not an event |

## 6. Production changes and coverage status

No production changes. Existing IRA scope remains active. Rollover-only pre/post-RBD succession, both-election mixed family treatment, successor conversion, rollover-specific funding/Medicare, and PDF receipt certification remain unimplemented. The new test is a compatibility characterization using existing financial paths. Ordinary R2/R3/R4 and D2 tests verify existing boundaries, including opening evidence, withdrawal allocator, 401(k) routing, frozen tamper rejection and supported source policy.

## 7. R3/R4 and unsupported combinations

The proposed change extends only source-family membership. Keep Continue, Skip and Permanent driven by actual aggregated mandatory obligations. Require the existing explicitly selected R4 source policy, effective own-IRA date, age 59½ and a valid survivor Roth IRA for any newly authorized successor conversion. Keep original-owner source order first. Do not reinterpret a legacy schedule as R4.

Keep D2 safety protection, empty inventory behavior, existing inherited-account refusal, unsupported Roth and 403(b) succession, uncertified mixed post-RBD IRA/employer routes and multiple modeled deaths. Do not change employer plan terms, mandatory exclusion, nontaxable rollover accounting or tax-mode scope.

## 8. Smallest compatibility proposal and approval required

1. Bind a distinct applied original-IRA-family execution revision to frozen inputs, applicable election, existing R2 policy, R3 and R4 policies, annual graph and rollover source occurrence. Use an orthogonal provenance marker and existing annual account type and source references if sufficient. Introduce a new schema only upon finding evidence that cannot be represented reliably with the existing format.
2. Retain original family semantics for marker-absent historical replay and ownership reconstruction, including the zero-current fixture above. Future live execution selects the approved revision when an original rollover IRA is relevant to a certified modeled death. Keep genuine no-op and unguarded historical arithmetic separate from new live execution. Existing ordinary traditional-only live paths retain their meaning.
3. Carry one family revision through request, route selection, opening evidence, mandatory debits, effective ownership, beneficiary/ordinary tax attribution, R4 authorization, PDF and exact replay. Reject a removed or forged marker when the selected treatment or annual evidence requires it. Do not infer the revision from account names or accept a regenerated digest as proof of the annual graph.
4. Certify unpaid at-death opening and following-year Owner/Beneficiary first. Separately approve what the already-paid RMD evidence means when opening and modeled death coincide. Today the applied route refuses paid or conflicting opening-at-death history. Paid and partially paid cases need a clear date and recipient convention and separate in-period cash versus taxable receipt treatment. If retained existing fields cannot prove those facts, preserve the refusal pending specific approval.

## 9. Verification and changed files

Starting and tracked checkpoint `2be520b0db95283853101e646e51fcb1678f724a`. Existing unstaged D2 differences in projection, controller, persistence tests and its untracked safety test were present on entry and preserved. This phase adds this report and `src/test/java/com/daviddunn/retirementplanner/domain/projection/RolloverIraHistoricalBoundaryTest.java` only.

Maven uses Java 25 and IntelliJ's bundled Maven with `-o` and the project `.codex-m2/repository`. Focused selector is `RolloverIraHistoricalBoundaryTest,SpousalIraDeathYearExecutionTest,SpousalLiveAdmissionSafetyTest,*Rmd*Test,RothSchedulingExecutionTest,SurvivorIraRothExecutionTest,*401k*ExecutionTest,ProjectedWithdrawalAllocatorTest,ProjectionSnapshotPersistenceTest`. Bounded selector is the unchanged `target/r2a4-suite-selector.txt`. It excludes `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest` and `MonteCarloExpenseGeneratorTest`.

| Run | Passed | Failed | Errors | Skips | Exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Initial focused | 284 | 0 | 0 | 0 | 0 |
| Final focused | 288 | 0 | 0 | 0 | 0 |
| Established bounded | 5,863 | 0 | 0 | 35 | 0 |

The historical reproduction passed all eight combinations, including both versioned and legacy request shapes. Logs are `target/d3-focused.log`, `target/d3-focused-verified.log` and `target/d3-bounded.log`. Git whitespace checks passed. The index is empty and HEAD remains at the starting checkpoint.

## 10. Native Windows checklist after approval and implementation

1. Create synthetic Florida Basic rollover-only and mixed ordinary/rollover plans. Apply both death directions and elections, with deaths before RBD and after RBD. Check same original subtype, original source occurrence and actual recipient.
2. Reconcile the decedent minimum separately from survivor RMD, ordinary withdrawal, Medicare and funding. Check fully/partially paid conditions against the approved timing boundary. Compare original-only and explicit R4 fixed and bracket policies, and all R3 stop modes.
3. Reopen an older frozen result like the compatibility fixture. Verify its original UUID, old financial rows, PDF and two-way Swap. Then recalculate its live input and verify the new admitted scope or actionable refusal without altering the historical artifact.
4. Confirm that no-source and unsupported-family protections remain in place and that pending adoption creates no new accounts or phantom RMDs.

Await approval of the applied revision and opening-payment scope before production changes.
