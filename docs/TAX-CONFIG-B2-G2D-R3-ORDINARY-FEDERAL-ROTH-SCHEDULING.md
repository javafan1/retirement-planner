# TAX-CONFIG-B2-G2D-R3 · Ordinary federal Roth scheduling

**26 December 2026 · Certified with G2D.** The owner confirmed all native checks passed. The [final gate decision](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) supersedes pending actions in this historical report.

## Status at handoff

**25 December 2026 · Federal Foundation Completion Gate OPEN pending [owner acceptance](TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md).** Both owner-approved C07 changes are implemented. The original Savings plans now publish ordinary projections on Both Survive. A separate request to draw from survivor-owned inherited IRAs still requires eligible succession. T03/T04 remain on hold for separate authorization.

## What changed

The [R2 decision](TAX-CONFIG-B2-G2D-R2-PROJECTION-EDITING-AND-FEDERAL-SCHEDULING.md#c07-decision-requested) identified two architectural constraints in the ordinary V1 guard. It required an explicit policy and disabled NIIT. Existing financial workers already price these conversions. The change extends admission, editor validation and disclosure. No new formula, source classification, projection authority, serialized meaning or schema was needed.

1. **Shared admission.** Both editors assess an original-source draft so the owner can repair an invalid election. Destination consent checks the actual proposed schedule and effective federal scope. `FederalRetirementCapability.requireSetup` checks the retirement decision, safe fallback, `ProjectionEngine.requireOrdinaryFederalSchedule` and existing profile and income-source requirements. Execution and replay reach the same ordinary guard only after ruling out exposed succession. Legacy requests enter through state OFF. Explicit requests require state OFF and use their own NIIT selection across absent, Basic and Advanced raw fields. State-enabled paths retain their prior rules.
2. **Ownership and timing.** A scheduled transfer needs living eligible original capacity and a same-owner Roth. An empty decedent position alone cannot block or supply it. Current balances, prior balances and payments still count as exposure. Death after the horizon stays ordinary. Positive household minima count even when prepaid. Permanent stop looks back before the window. From an effective death, only the survivor's attributable minima count toward that cutoff. Settlement still pays the decedent's minimum. Beneficiary assets do not supply survivor conversion capacity. No automatic destination creation or silent removal of a source election.
3. **Existing pricing.** The run binds funding and bracket-fill pricing together. Mismatched explicit pricing is rejected. Legacy implicit annuity pricing remains available. RMDs go first. Actual taxable conversions enter MAGI, with qualified retirement receipts separate from recognized net investment income. The same workers calculate taxable Social Security, iterative funding, funded Medicare, shortages and nonconvergence. No retry under bounded NIIT or NIIT OFF.
4. **History.** Independent V4 and genuinely bounded V10 use the existing selection. V10 STRICT_SUCCESSOR and the four distinct G2C contracts remain intact. Legacy V2, specialist V5–V8 and bounded V9 retain their dispatch. Ordinary legacy V1 reuses the cutoff and source suffix on the federal stamp. Existing frozen inputs identify the schedule and strategy. Replay checks the applicable stamp and annual evidence. The applied schedule now discloses original sources and the household cutoff on ordinary federal history, including legacy. No old result was rewritten.
5. **Transition evidence.** New C07 checks are separate from the preserved register and supplemental comparisons below. R2 opening evidence review, refusal handling and the earlier independent status correction remain in place.

## Savings reproduction

`target/b2g2dr3/EditProbe.java` loaded the [R2 inputs](TAX-CONFIG-B2-G2D-R2-PROJECTION-EDITING-AND-FEDERAL-SCHEDULING.md#reproduction) through the repository and detached history on disposable copies. The production controller, ledger and replay observations are in `probe.log` and `probe11245088091286318722`. All 12 calculations use annual schema 16. Two survivor elections correctly refuse. OFF is an explicit diagnostic control.

| Input | NIIT | Primary death in 2040 | Both Survive | Both Survive after explicitly selecting original sources on a copy |
|---|---|---|---|---|
| Original legacy Advanced | ON | V5 | V2 | Already original |
| Original legacy Basic control | OFF | V2 | V2 | Already original |
| Original independent absent field | ON / OFF | V4 / V4 | V4 / V4 | Already original |
| Edited independent, 20 years, 12% fill | ON / OFF | V10 BOUNDED / V4 | Survivor sourcing refused for both | V10 BOUNDED / V4 |

All six death observations and the prior independent OFF/OFF Both Survive observation match R2 field for field. The two-year original death case retains $40,000 of opening RMD, $20,000 spouse conversions each year and $1,019,900.40 ending assets. On Both Survive all four original controls show $40,000 and $39,587.63 minimums, $780 and $738.763 federal tax, $4,869.60 annual Medicare and $1,016,742.04 ending assets. The first household obligation permanently stops both transfers. The primary still has no Roth destination. Results Summary Apply publishes a new matching result on success. On a genuine refusal it preserves the prior inputs and result, identifies Roth Conversions and leaves the saved election editable.

## Focused verification

Used the [G2D Windows Maven command](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md#bounded-regression) with the selectors below, Temurin 25.0.4.1, IntelliJ Maven offline and the project-local repository. Logs are under `target/b2g2dr3`. The runs overlap.

* `before.log` reproduced the original guard in three cutoff cases. `transition.log`, `history.log` and `expanded.log` exposed test assumptions about zero scale, independent-only detail on legacy history and the different funding in two Medicare fixtures. The new comparisons reconcile only zero scale and route-specific metadata and use the established financial oracles. No protected expectations changed.
* `focused.log` passed **380/380**. After covering a financially empty deceased position, `boundary.log` passed **79/79** in FederalCombinationSchedulingTest, FederalCombinationHistoryTest and FederalEditingTest. Both runs had zero skips.

```text
FederalCombinationSchedulingTest,FederalCombinationHistoryTest,FederalRothDesktopTest,ProjectionPdfExportTest#ordinaryFederalSchedulingUsesBothResultsPdfActions,FederalEditingTest,FederalRothAuthoringTest,OpeningRmdWorkflowServiceTest,RunNiitPricingTest,BoundedNiitProjectionTest,MedicareSettlementTest,IndependentTaxProjectionTest,RothEligibilityFinancialTest,RothConversionDestinationServiceTest,FederalSuccessionCapabilityTest,LiveFederalCapabilityTest,RothSchedulingConfigurationTest,SurvivorIraRothExecutionTest
```

The Florida and independent OFF/OFF controls check annual and one-time windows, Continue, Skip and Permanent, prepaid and zero minima, singles, couples, both death directions, empty positions and death outside the horizon. Fixed, custom and 12%, 22% and 24% targets exercise taxable funding. The unrounded comparisons retain owner amounts, debits, cash settlement and receipt evidence. With $600,000 requested and no destination the shortfall is $600,000. With a receiving Roth and separately funded expenses only the $500,000 eligible principal converts.

Thirteen one-time profiles across four routes match the existing ordinary worker's annual records, ledger digest, replay and evidence. These include SEP, SIMPLE, Rollover, 401(k), 403(b), open and closed governmental 457(b), cash and Brokerage. The positive control converts $294,240. Taxable annuity income of $5,760 produces $218.88 NIIT. Medicare is $10,639.20 with Brokerage and $14,109.60 on the clean funding control. The custom target reaches $267,800 within the established cent tolerance. Shared worker tests cover settlement limits, funding exhaustion and nonconvergence.

Seven annual history cases cover both preferences, independent raw fields, V2, V4, V9 and V10, Save, Save As, Close/Open, both Swaps and rejection of altered, redigested windows. Separate JavaFX checks exercise both editors, consent, retained results, publication and both Results PDF actions. Existing succession controls retain Owner, Beneficiary, IRA and employer safeguards, separate payers and Roth transfers.

## Consolidated comparison

The five supplemental streams were run once with the R1 probes, redirecting output to `target/b2g2dr3`. All five SHA-256 values equal the [R1 evidence](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#one-consolidated-comparison) byte for byte. The files are `supp/cases.jsonl`, `niit.jsonl` and `checks.jsonl` under `gap5628685641843946017`, `cash10516720518141223917` and `mix9638403728925306038`.

| Population | Preserved groups |
|---|---:|
| Historical T01 | 468 |
| Historical T02 including four distinct authority contracts | 366 |
| Additional conversion and funding controls | 17 |
| Checking / other cash / mixed retirement | 4 / 20 / 28 |
| Total | **903** |

This preserves all 18 executable products, applicable joint and individual ownership, both succession directions and elections, prior financial precision, NIIT receipts and exclusion flags. No new inventories or expectations were generated.

The single `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` invocation ran inside the bounded suite. All three permanent streams match [G2C and R1](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#bounded-regression) byte for byte. The register retains 1,629 calculations and 1,466 expected refusals across 3,095 attempts, including T01 at 95/10 and T02 at 65/44. All 13 prior T02 transitions and the [eight approved IRMAA validations](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#x05--exact-validation-transitions) stand. The six federal and two estimator IRMAA cases remain invalid before publication. These attempts overlap the comparison groups.

## Bounded regression and desktop corrections

Ran the certified selector `target/r2a4-suite-selector.txt` once, SHA-256 `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`. The two inherited `StateTaxPerformanceAuditTest` failures remain excluded and unresolved — `financialFingerprintsRemainAtTheUnmodifiedStageOneBaseline` and `illinoisWorkloadHashesRemainAtAcceptedPhase6D2Baseline`. No new exclusions, skip changes or timeout adjustments.

| Run | Classes | Tests | Passed | Skipped | Failures / errors | Exit |
|---|---:|---:|---:|---:|---:|---:|
| G1I | 715 | 7,444 | 7,409 | 35 | 0 / 0 | 0 |
| R1 | 716 | 7,519 | 7,483 | 35 | 0 / 1 | 1 |
| R3 `bounded.log`, 30m46s | 717 | 7,576 | 7,539 | 35 | 0 / 2 | 1 |
| R3 `desktop-recheck.log`, overlapping classes | 7 | 222 | 222 | 0 | 0 / 0 | 0 |

The same 23 classes account for the 35 skips. All R1 classes remain, including the settings class which passed 10/10 this time. The increase of 132 over G1I includes 75 through R1 and another 57 since that run. The latter comprise FederalCombinationSchedulingTest +5, ProjectionPdfExportTest +5, FederalCombinationHistoryTest +20, FederalEditingTest +12, FederalRothAuthoringTest +1, FederalRothDesktopTest +12 and OpeningRmdWorkflowServiceTest +2.

The bounded run exposed two existing desktop assertions affected by R2. Original Surefire text and XML are preserved under `target/b2g2dr3`. Both fixes are UI-only. The compiled financial workers, saved inputs and comparison outputs are unaffected.

* `ProjectionPdfExportTest.advancedDesignatedRothSurvivesProductionHistory[2]` correctly refused a replaced Roth 403(b) receiving account but retained the invalidated live cache. Legacy unsupported policy or account refusal now clears that cache and preserves the accepted snapshot, both roles and the warning. Scheduling and date edits still retain their historical display.
* `InputTooltipTest.openingRmdHelpDescribesHistoricalInputsWithoutSavingThem` found that the new field-specific blank amount message lost the non-negative requirement. The dialog now gives both instructions. No balance or payment is supplied automatically.

**Verification outcome.** Both original assertions now pass. The seven-class recheck passed 222/222 on the final build, including all 129 PDF tests, all 11 tooltip tests and the R2 date and mortality transitions. The exact selector was `ProjectionPdfExportTest,InputTooltipTest,FederalEditingTest,FederalRothDesktopTest,FederalRothAuthoringTest,OpeningRmdWorkflowServiceTest,ProjectionFailureMessagesTest`. All 7,541 distinct non-skipped invocations have passing evidence across the two runs. The single bounded invocation remains recorded as failed. It was not repeated. The approved C07 automated checks are satisfied with this focused recheck. The gate stays OPEN for the two native scenarios.

## Scope and files

The [matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) retains 108 rows including 104 federal rows. T01 remains at 91 verified. Moving C07 brings T02 to 79 verified, three restricted (I07, F07, F08), seven partial, eight unsupported, four insufficiently verified and three new functionality. The [remaining dispositions](TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md#restrictions-and-gate) stand. Generic pensions including survivor benefits and conditional source classification await separate policy approval. NIIT coverage is limited to recognized sources. Comprehensive investment taxation, state integration, analyzer restoration and B3 are outside this change.

R3 started from the R2 22-path identity over G2C `eaeefb19a07ea7db3b938f4f1adc676ba9f9cc23`. The bounded build's 30-path identity under the R1 convention is `235bcff4130690517d6a9e8e78f0fb4f6ecccc09346fb5ed20c6c1034eccd1c7`. After the two UI corrections the final 30-path identity is `31019a2d4f1b4e28218a860df9ca67ead3a435d0c7feb089a4b35e3814a10273`. R3 changed these files under `com/daviddunn/retirementplanner` in the main and test trees.

* Main — `app/projection/CompleteProjectionSnapshot.java`, `domain/projection/FederalRetirementCapability.java`, `domain/projection/FederalRetirementDecision.java`, `domain/projection/ProjectionEngine.java`, `domain/roth/RothConversionConfiguration.java`, `domain/roth/RothConversionDestinationService.java`, `ui/MainWindow.java`, `ui/ProjectionFailureMessages.java`, `ui/controls/PendingRothSchedulingView.java`, `ui/dialogs/OpeningRmdDialog.java`, `ui/views/RothConversionView.java`.
* Tests — `domain/projection/FederalCombinationSchedulingTest.java`, `ui/charts/ProjectionPdfExportTest.java`, `ui/controller/FederalCombinationHistoryTest.java`, `ui/controller/FederalEditingTest.java`, `ui/controller/FederalRothAuthoringTest.java`, `ui/controller/FederalRothDesktopTest.java`.
* Under `docs` — this report, `TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md`, `TAX-CONFIG-B2-G2D-R1-FEDERAL-ADMISSION-REPAIR.md`, `TAX-CONFIG-B2-G2D-R2-PROJECTION-EDITING-AND-FEDERAL-SCHEDULING.md`, `TAX-CONFIG-B2-G2D-NATIVE-WINDOWS-ACCEPTANCE.md`, `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`, `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `Roadmap.md` and `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`.
