# R4-D4 combined IRA and 401(k) spousal inheritance

## Scope and starting point

The repository started clean on local and tracked `main` at `01b206f9212c85d6aecfcc195119041d18772120`, which contains accepted D3A. The D3A rollover-only route and retained schema 12 are preserved. The combined revision is limited to Florida Basic normal desktop projections and independent replay. Previously certified pre-RBD ordinary IRA plus employer plans without original rollover occurrences retain their existing live route and historical identity.

## Federal boundary and audit

Required minimum distributions use applicable prior December 31 balances and the correct divisor. Eligible same-owner IRAs can satisfy an IRA group across its positions. Each eligible 401(k) must pay separately. A qualified surviving spouse may elect own treatment or use a supported beneficiary schedule. Employer plan terms and actual required beginning date still govern. Required distributions are excluded from rollover and conversion. The supported fully pretax payments enter the applicable recipient's taxable income, while a qualifying direct pretax rollover is an internal transfer. [IRS RMD FAQs, Q4–Q5](https://www.irs.gov/retirement-plans/retirement-plan-and-ira-required-minimum-distributions-faqs) · [2024 final RMD regulations, including §§1.401(a)(9), 1.402(c)-2 and 1.408-8](https://www.irs.gov/irb/2024-33_IRB) · [IRS Publication 590-B](https://www.irs.gov/publications/p590b) · [IRS beneficiary guidance](https://www.irs.gov/retirement-plans/plan-participant-employee/retirement-topics-beneficiary)

An original rollover traditional IRA is already an IRA. It retains its separate subtype and occurrence. A modeled employer-to-traditional rollover remains identifiable by the original 401(k) occurrence plus a dated transfer. A beneficiary-held original IRA or employer plan is distinct from the survivor's already owned assets. An inherited account entered at opening remains outside the approved execution path.

Before the change, desktop dispatch selected the original rollover route, a post-RBD employer route, or a death-year IRA route. Inside `SpousalIraRmdPolicy`, the family check and cleared evidence favored that one route. The initial combined oracle exposed another issue after composition. `SpousalIraRmdMembership.includes` admitted all deceased positions with death-year evidence into the IRA debit allocator. The aggregate household requirement was correct, but the employer position paid $30,000 while the IRA escaped its $10,000 debit. The group now admits only original IRA category occurrences for that debit, while employer obligations stay tied to each plan.

## Account-family composition, sequencing and replay

- `ProjectionEngine.projectCombinedSpousalFamilies` selects the existing Owner rollover or Beneficiary employer treatment with explicit combined membership. The live controller uses it for supported post-RBD mixed scenarios and pre-RBD mixtures requiring the original rollover revision.
- `SpousalIraRmdPolicy` validates and clears approved traditional/rollover IRA and each employer occurrence independently. Existing post-RBD employer verification of the April 1 beginning date, dated retirement evidence, compatible spouse payout assumptions and direct rollover permission remains in place. The age/chronology, opening valuation and prior payment guards remain active.
- The death-year group pays the IRA amount separately from actual employer plan debits and the survivor's own minimum. For a supported post-RBD Owner election, the next January obligation pass receives **only employer** occurrences. It calculates and debits each plan beneficiary minimum before eligible proceeds roll over. The annual survivor IRA calculation then uses the approved prior value membership and the existing receiving-IRA valuation convention. The original employer lineage remains identifiable and cannot supply an R4 conversion.
- For Beneficiary, the surviving spouse receives the retained IRA-group and per-plan employer obligations under the existing supported factors. The independently survivor-owned minimum stays separate. No default rollover or R4 authorization is granted to retained beneficiary balances.
- The transfer is distinguished from household cash and taxable receipts. Annual spending, bracket-fill trials, federal tax funding and Medicare use the established settlement order. R3 Continue, Skip and Permanent see the combined applicable minimum, and R4 can add own-treated original IRA occurrences only.
- Schema 13 identifies `FL-BASIC-SPOUSAL-COMBINED-IRA-401K-V1`. This is required because some pre-RBD mixtures have an older protected policy and a matching aggregate would not prove which rule executed. The existing annual records express actual IRA receipts, original employer references, separate employer minima, transfers and conversion receipts. The new schema requires its corresponding provenance and full independent financial replay. Older schema dispatch and financial inputs retain their meaning. The frozen disclosure names both groups, and combined death-year PDF details are rendered from actual receipts.

## Independent arithmetic and scope

| Control | Required result |
| --- | --- |
| Opening death at age 80, $202,000 original IRA and $404,000 employer at divisor 20.2 | $10,000 IRA and $20,000 employer, from separate balances |
| Survivor independently owns $246,000 at divisor 24.6 | $10,000 survivor IRA. Household $40,000 mandatory and $40,000 AGI before other receipts. Closing principal $192,000, $384,000 and $236,000 respectively |
| Following January, age-76 survivor and applicable beneficiary factor 14.1 | On Owner, $384,000 ÷ 14.1 = $27,234.04 plan minimum, then $356,765.96 pretax rollover. The owner's separate $428,000 IRA group ÷ 23.7 = $18,059.07. Total $45,293.11 |
| Following January under Beneficiary | $192,000 ÷ 14.1 = $13,617.02 retained IRA group and $384,000 ÷ 14.1 = $27,234.04 employer. The survivor's own minimum is separate |
| Multiple employer plans | $303,000 and $101,000 yield independent $15,000 and $5,000 debits, leaving $288,000 and $96,000. They cannot discharge the $10,000 decedent IRA requirement |
| Pre-RBD, two employer occurrences and mixed traditional/rollover IRA | With the existing supported chronology, zero death-year minimum. Owner moves $454,000 of plan principal the following January with zero transfer income; Beneficiary retains two employer obligations with deferred commencement and a distinct $202,000 IRA group |
| R3/R4 | In the positive mixed year Continue can convert $428,000 eligible original/successor IRA capacity in the oversized fixed test. Skip and Permanent execute zero. Employer-origin rollover remains excluded despite being available for a lawful own-IRA minimum debit |
| Custom taxable target | $50,000 target + $16,100 deduction − $45,293.11 mandatory income = $20,806.89 Roth conversion under the synthetic cash-supported conditions |
| Forced cash funding | $100,000 spending, no opening checking reserve, positive Medicare and tax funding. Reconcile the $812,000 retirement balance to separate mandatory and additional retirement receipts and the accepted taxable-income basis |

Both death directions and both elections run in the controls. Supported pre-RBD cases retain the existing eligibility assumptions. Post-RBD cases require the certified employer RBD and plan terms; the April-boundary chronology between the first applicable year and confirmed RBD is not newly modeled. Paid or conflicting death opening evidence, final-year source-bearing death, third-party/inherited opening assets, unsupported Roth and 403(b) succession, unsupported multiple-death chronology and other noncertified families remain refused. No employer source gains additional conversion rights.

The new cash-funding control verifies positive Medicare charges and reconciles the resulting settled principal, but does not independently calculate an IRMAA tier. New schema 13 is directly tested for Save/Open, Save As, two-way Swap, marker removal and frozen PDF attribution for both source families. The supplemental refusal test verifies the accepted UUID survives a paid-opening attempt and then an attempt with missing employer facts.

## Verification and changes

Production files changed are `ProjectionEngine.java`, `SpousalIraRmdPolicy.java`, `SpousalIraRmdMembership.java`, `RothConversionDestinationService.java`, `ApplicationController.java`, `CompleteProjectionSnapshot.java`, `RetainedProjectionSnapshot.java`, `SpousalInheritancePlanningEvidence.java`, and `ProjectionPdfExporter.java`. The new test is `CombinedSpousalExecutionTest.java`. No historical golden values or existing test expectations were changed. An initial focused run detected a legacy pre-RBD fixture being routed to the new identity; dispatch now preserves the previously certified path in that case.

Java 25 and IntelliJ bundled Maven use `-o` and the project-local `.codex-m2/repository`. Focused selection is `CombinedSpousalExecutionTest,*Spousal*Test,*Rmd*Test,RolloverIra*Test,RothSchedulingExecutionTest,SurvivorIraRothExecutionTest,ProjectionSnapshotPersistenceTest,ProjectedWithdrawalAllocatorTest,ProjectionPdfExportTest,RetirementOwnershipResolverTest`. The bounded selector is the unchanged `target/r2a4-suite-selector.txt`. It excludes `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest`, and `MonteCarloExpenseGeneratorTest`.

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Initial debit oracle | 0 | 4 | 0 | 0 | 1 |
| Corrected debit/scheduling tests | 8 | 0 | 0 | 0 | 0 |
| Initial wider focused | 414 | 1 | 0 | 0 | 1 |
| Focused before supplemental lifecycle checks | 417 | 0 | 0 | 0 | 0 |
| Initial bounded | 5,892 | 1 | 0 | 35 | 1 |
| Bounded retry | 5,894 | 0 | 0 | 35 | 0 |
| Final focused | 418 | 0 | 0 | 0 | 0 |

The first bounded run failed `Stage5DCoordinatorTest.reverseCompletionStillReturnsOriginalPositionsAndReleasesThreads` at the immediate thread-liveness check. The test uses a standalone coordinator and does not call the retirement projection engine. The same test and all 16 combined controls passed in the bounded retry without changing the selector or coordinator assertions.

Final logs are `target/d4-focused-verified.log` and `target/d4-bounded-retry.log`. Tracked and staged whitespace checks exited zero. HEAD and the index were unchanged. Nothing was staged, committed, or pushed.

## Native Windows acceptance and follow-up

1. In synthetic Florida Basic plans, apply both death directions and both elections with traditional, rollover IRA, and multiple employer occurrences. Verify early pre-RBD and confirmed post-RBD cases. Check plan-level refusals by omitting the required dated facts in a synthetic copy.
2. Verify the two decedent debits and the survivor's separate $10,000 RMD in the $40,000 control. For Owner, inspect January plan exclusion and remaining rollover. For Beneficiary, inspect separate ongoing amounts and verify no direct rollover.
3. Run fixed and bracket target with each R3 policy and explicit R4 where appropriate. Confirm the original and successor IRA receipts, Roth destination, ordinary/tax funding and Medicare effects. Verify zero employer-origin conversion.
4. Save, Save As and reopen. Confirm the retained combined identity, Swap and PDF attribution, then reopen existing schema 12 and earlier results. Verify no duplicate positions and last success remains available after unsupported input.
5. Stop for acceptance. Future work can assess paid opening evidence, unresolved chronology, other account families and any explicitly approved new conversion scope.
