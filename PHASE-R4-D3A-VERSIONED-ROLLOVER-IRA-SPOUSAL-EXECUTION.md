# R4-D3A versioned original rollover IRA spousal execution

## Scope and baseline

Florida Basic normal desktop projections select an original IRA-family execution revision when there is an eligible spousal IRA route and an original rollover IRA occurrence. The revision supports either election and both modeled death orders under the existing chronological, pretax and sole-spouse assumptions. Scope selection uses account type, owner, supported election and modeled horizon. It does not classify by account name or a positive balance threshold.

Local and tracked `main` started at `2be520b0db95283853101e646e51fcb1678f724a`. The D2 report was committed, while its financial/persistence implementation and safety test were still present in the worktree. D3 audit files were also present. All prior work was preserved. No personal retirement plan was inspected.

## Provenance and need for schema 12

Existing applied schemas have meaning independent of the inputs' literal account list. The D3 fixture can contain a zero-current rollover IRA with $202,000 prior December 31 value and still reproduce $50,000 under the original rules. It may fail opening evidence validation under the new route, even though its retained historical result is valid. A marker alone cannot identify an expanded calculation if the marker is removed and the resulting rows happen to match an old calculation. Therefore schema 12 supplies a separate mandatory discriminator. Its existing account and annual receipt rows suffice without adding any new row fields.

Schema 12 requires `FL-BASIC-SPOUSAL-ORIGINAL-ROLLOVER-IRA-V1` plus the existing applied binding of policy, frozen input digest and annual data. R3 and R4 identities remain separately bound when used. The reader independently runs the identified calculation and compares newly captured annual rows. Old schemas reproduce their original eligibility and remain unaffected by the new live dispatch. A marker removal or replacement on the revised retained schema is rejected. An untrusted author constructing an entirely new internally consistent result is distinct from a corrupted artifact; digest and replay checks are consistency controls.

## Production integration

| Boundary | Change |
| --- | --- |
| Admission and dispatch | `ProjectionEngine` exposes a dedicated revised execution route and the controller selects it before legacy fallback. The D2 guard still refuses unsupported fallback. Existing R3 replay uses the historical gate. |
| Opening evidence and eligible balances | `SpousalIraRmdPolicy` binds rollover occurrences under the revised scope and groups them with original ordinary IRAs. Where death coincides with opening, the existing chronological checks require sufficient matching evidence and fully unpaid amounts. `requiresSpousalOpeningHistory` includes the revised scope for the existing opening workflow. |
| Effective owner and statutory recipient | `RetirementOwnershipResolver` uses the cleared source set to admit a rollover occurrence with its original identity. `SpousalIraRmdMembership` includes approved occurrences in independent decedent, survivor and beneficiary groups and supplies those groups to the existing debit allocator. |
| Roth and cash attribution | `SurvivorIraConversionSources` and `IncomeSourceAttribution` accept an IRA-category occurrence only when its validated ownership evidence permits the supplier/recipient relationship. Rollover-origin predecessor 401(k) positions are outside this category. `RothConversionDestinationService` preserves the existing transactional confirmation for prospective successor conversions. |
| History, Results Summary and PDF | `RetainedProjectionSnapshot`, `SpousalInheritancePlanningEvidence` and `CompleteProjectionSnapshot` retain the exact source subtype, policy and receipts. Frozen results use the inherited scope disclosure. PDF additionally prints actual rollover successor receipts with calendar year, original participant, recipient and amount. |

The own-IRA treatment and owner-versus-beneficiary election use the same supported R2 bounds. The IRS distinguishes an own-IRA election from beneficiary treatment, requires taking the original owner's applicable death-year minimum to the extent still due, and excludes required distributions from rollover or conversion. [IRS Publication 590-A](https://www.irs.gov/publications/p590a) · [IRS Publication 590-B](https://www.irs.gov/publications/p590b)

## Synthetic financial controls

- Both death directions and both elections with a decedent original rollover of $202,000 at divisor 20.2 and an independently owned survivor IRA of $246,000 at divisor 24.6. The tests assert $10,000 from the decedent and $10,000 from the survivor, separate projected balances of $192,000 and $236,000, total AGI of $20,000, original rollover subtype and correct taxable recipient.
- Before RBD with $15,000 available original survivor principal and an eligible $100,000 successor rollover. A $40,000 fixed conversion pays $15,000 from original assets and $25,000 from the successor; the beneficiary election without R4 caps at $15,000. The custom-target fixture uses a $23,900 taxable-income target plus $16,100 modeled deduction for the same $40,000 transfer. Settlement and independent replay agree. The death year has no inherited conversion.
- Mixed original IRA group of $165,000 yields $6,707.32 at divisor 24.6. Continue executes a separate $20,000 conversion, while Skip and Permanent block in the positive-RMD year.
- Rollover source cash funding control reconciles actual successor debits to ending principal and AGI separately from a $150,000 conversion. The test requires positive Medicare and tax funding, without changing the existing premium calculation or retry logic.
- A pre-D3A fixture with zero current rollover value and $202,000 of prior evidence protects the original $50,000 result across both elections, both death directions and both request shapes. Independent replay preserves its prior interpretation; the live controller refuses the contradictory opening evidence under the revised route.
- New history round-trips Save/Open and Save As, swaps both ways and exports a PDF with rollover attribution. Missing and forged revision markers fail construction.

The funding control checks the actual Medicare expense and principal/tax reconciliation after settlement. It does not independently assert an IRMAA tier or count retries. The old $50,000 fixture is reconstructed and independently verified from its retained representation. The separate Save/Open/Swap test exercises new schema 12 history.

## Unsupported boundaries and follow-up

Partially or fully paid opening-at-death RMDs produce an actionable unpaid-opening requirement. Unresolved pre-existing inherited positions, deceased Roth and 403(b) succession, uncertified employer mixtures, multiple-death succession, conflicting opening evidence and unsupported plan rights remain outside this revision. Time-of-death rules, Table II, external inherited payout rights, broader state and analyzer certification, additional employer source rights and prior-payment modeling remain separate decisions. A zero-current unsupported non-IRA occurrence with positive opening evidence is still rejected from revised execution. None of these boundaries creates another balance or reclassifies another account subtype.

## Verification and files

D3A production changes are in `ProjectionEngine.java`, `SpousalIraRmdPolicy.java`, `SpousalInheritanceAdmission.java`, `RetirementOwnershipResolver.java`, `SpousalIraRmdMembership.java`, `SurvivorIraConversionSources.java`, `RothConversionDestinationService.java`, `IncomeSourceAttribution.java`, `ApplicationController.java`, `RetainedProjectionSnapshot.java`, `SpousalInheritancePlanningEvidence.java`, `CompleteProjectionSnapshot.java` and `ProjectionPdfExporter.java`. Tests are new `RolloverIraSpousalExecutionTest.java` and updates to `RolloverIraHistoricalBoundaryTest.java` and `SpousalLiveAdmissionSafetyTest.java`. The D2 negative rollover fixture now removes the required election so it remains an unsupported input under the new certified scope. The legacy history fixture explicitly builds the old artifact because the new live route cannot publish it.

Used Java 25 and the mandated IntelliJ Maven with `-o` and project-local `.codex-m2/repository`. Focused selection covers both rollover tests, `*Spousal*Test`, `*Rmd*Test`, `RothSchedulingExecutionTest`, `SurvivorIraRothExecutionTest`, `ProjectionSnapshotPersistenceTest`, `ProjectedWithdrawalAllocatorTest` and `ProjectionPdfExportTest`. The unchanged bounded selector excludes `*BenchmarkTest`, `*PerformanceTest`, `*PerformanceAuditTest`, `*Capacity*Test`, `LongevityWeightedProductionDistributionTest`, `LongevityIntegratedCharacterizationTest`, `LongevityEquivalenceValidationTest`, `LongevityEquivalencePrefixCharacterizationTest`, `LongevityWeightedPrefixEquivalenceTest`, `LongevityWeightedIntegratedStrategyComparisonTest`, `ArkansasLongevityValidationTest`, `MonteCarloMortalityDistributionTest`, `NoIncomeTaxIntegratedAnalysisTest`, `SinglePersonMortalityAnalysisTest`, `AnalysisSnapshotMeasurementTest` and `MonteCarloExpenseGeneratorTest`.

| Run | Passed | Failures | Errors | Skips | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Focused before resolver correction | 368 | 0 | 0 | 0 | 0 |
| Initial bounded | 5,877 | 1 | 0 | 35 | 1 |
| Final focused | 402 | 0 | 0 | 0 | 0 |
| Final bounded | 5,878 | 0 | 0 | 35 | 0 |

The initial bounded run found that a direct generic resolver call with an ordinary successor assumption could admit a rollover occurrence. The resolver now requires explicit revised scope and cleared occurrence evidence, while its original overloads preserve the existing family. No existing generic resolver assertions were changed. The rerun adds `RetirementOwnershipResolverTest` to the focused selector and keeps the bounded selector unchanged.

Final logs are `target/d3a-focused-recheck.log` and `target/d3a-bounded-recheck.log`. Both Git whitespace checks passed. Nothing was staged, committed or pushed.

## Native Windows acceptance

1. Create Florida Basic rollover-only and mixed traditional/rollover IRA plans. Run both death directions and both elections before and after RBD. Verify subtype, account balances and death-year payer versus taxable recipient.
2. Confirm unpaid opening evidence admits and paid or conflicting evidence refuses. Check the two separate $10,000 minimums in the synthetic control, then the $15,000 plus $25,000 conversion split with an explicit R4 request. Compare Continue, Skip and Permanent and a retained beneficiary election.
3. Confirm the earlier frozen $50,000 history opens and replays, including after Save As and Swap. Open a revised result and verify its inheritance disclosure and original rollover receipts in the PDF. Verify no new account positions were created.
4. Confirm a genuinely empty inheritance inventory and the prior unsupported-family refusal behavior. Finish native acceptance before considering further scope.
