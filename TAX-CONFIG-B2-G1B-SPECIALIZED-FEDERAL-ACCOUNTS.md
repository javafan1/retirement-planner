# B2-G1B | Specialized federal accounts without retirement succession

**G1B is certified for specialized T01 accounts without retirement succession.** The owner confirmed [native Windows acceptance](TAX-CONFIG-B2-G1B-NATIVE-WINDOWS-ACCEPTANCE.md) passed on December 19, 2026. All 14 SEP/SIMPLE and 19 expanded employer comparisons now match their established independent BASIC results with raw mode absent, BASIC or ADVANCED. This restores 33 three-way matches with no permanent admissions, new execution errors or changes to financial workers, formulas, resources, configuration, persistence, reports or analyzers.

Before G1B, HEAD on `main`, local `origin/main` and the peeled annotated tag `aledrix-tax-config-b2-g1a-certified` all resolved to `259487e96e16aedc23a6afb558ac749affa361f3`. The [accepted G1A implementation](TAX-CONFIG-B2-G1A-CANONICAL-FEDERAL-DISPATCH.md) and all three local G1A streams were checked before edits. The implementation follows [G0A Option B](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md) and the pre-production policy. Existing readers, writers, regression expectations and current-version integrity remain in place.

The final inventory matched all 37 starting tag references, SHA-256 values for all 21 pre-existing untracked files and 32 prior TAX-CONFIG evidence files. AGENTS.md, central policies, the register and ApprovedAdmissions are unchanged. The index was clean before staging G1B. `git diff --check` passed.

## Supplemental T01 results

The [crosswalk](TAX-CONFIG-B2-G1B-T01-MODE-INDEPENDENCE-CROSSWALK.csv) preserves the 468 original legacy successes in G1A order. Filter `G1BChange` for either stage. The appended columns retain the prior classification, stage, executed worker and actual retirement status. Blank independent evidence means no accepted role. First diagnostics are preserved for refusals. `OriginalRawModeDependency` is the inherited historical field.

| Measurement | G1A accepted | After G1B-1 | G1B measured |
|---|---:|---:|---:|
| All three modes match | 319 | 333 | 352 |
| BASIC only | 142 | 128 | 109 |
| All three refused | 7 | 7 | 7 |
| Total comparisons | 468 | 468 | 468 |

G1B-1 totals apply the 14 verified changes to G1A. Only the final boundary reran the full population. At least one independent mode worked in 461/468 (98.5%) throughout. Three-way equivalence reached 75.2%. Final successes by absent / BASIC / ADVANCED were 352 / 461 / 352.

| Target product | Restored | Positive RMD | Positive conversion | Annual schema |
|---|---:|---:|---:|---:|
| Traditional SEP IRA | 7/7 | 1 | 1 | 16 |
| Traditional SIMPLE IRA | 7/7 | 1 | 1 | 16 |
| Traditional governmental 457(b) | 9/9 | 1 | 2 | 20 |
| Roth 403(b) | 5/5 | 0 | 0 | 20 |
| Roth governmental 457(b) | 5/5 | 0 | 0 | 20 |

All five include primary spending, a zero occurrence with Checking, growth, two ordinary pensions and a spouse-owned account with both spouses alive. Each pretax family adds RMD and conversion. The 457(b) adds explicitly available and closed conversion cases. The set has 28 singles, five couples, 28 positive withdrawals, 17 positive tax-funding withdrawals, 22 positive federal taxes, five positive growth cases, five ending surpluses and 33 Medicare cases. Counts overlap.

## Reuse and source changes

The capability, worker, original product records, annual capture, reporting, replay and controller lifecycle already existed. Two checks required extension. No calculator or authority was missing. Only these production files changed.

* [IndependentTaxProjection.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java), `requireCapability` at 90–121. For explicit OFF/OFF the existing federal decision can establish no succession without excluding SEP/SIMPLE or expanded employer types first. G1B-1 removed only the SEP/SIMPLE exclusion. G1B-2 removed the employer exclusion after the first stage passed. Other decision statuses keep the previous contract.
* [ProjectionEngine.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java), `projectFederalOnly` at 858–950, private run and validation at 1490–1510 and 69–96. The federal worker passes its actual no-succession decision together with matching independent OFF/OFF policy and explicit NIIT OFF pricing as a scoped eligibility flag. Only that case can omit the second resolved-BASIC requirement for these products. State/local pricing must still be disabled. Other entry points pass false. Frozen legacy exceptions, bounded NIIT, designated Roth chronology and opening checks stay separate.

`FinancialCapabilityResolution.freshEntry/entryFor` (161–187) distinguishes explicit policy. `FederalRetirementCapability.select` (65–82) keeps the ordinary independent profile distinct from bounded NIIT and legacy profiles. The supplied government rules drive `federalOnlyRetirementDecision` (659–666) and `FederalRetirementDecision.assess`. The assessment checks inherited obligations and exposure including prior balances and opening distributions through the horizon. The engine still requires safe fallback and valid scheduling for no succession. Transfers retain `FederalRetirementIntegration.requireFederalOnlySuccession` and source validation. No exception selects a worker. There is no retry, synthetic mode, substitute account, license check or plan rewrite.

## V4 evidence and equivalence

`ApplicationController.beginIndependentTaxProjection` (1252) freezes the request and binds completion to the active plan and revision (1360 onward). `CompleteProjectionSnapshot.FrozenIndependentTaxInputs` (64–159) preserves the original canonical plan, including absent mode or actual raw value, account identities, owners, availability, opening facts and policy v1. Frozen government SHA-256 was `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. No state, estimator, NIIT, beneficiary-table or forward scope binding is needed for these executions.

V4 derives the stamp and annual capture from the completed worker (363–428). All gains have prefix `INDEPENDENT_STATE_OFF_NIIT_OFF_V1` and decision `NO_FEDERAL_SUCCESSION_REQUIRED`. SEP/SIMPLE use `FEDERAL-ONLY-STATE-LOCAL-OFF-V1` with schema 16. Employer cases use `FEDERAL-ONLY-EXPANDED-EMPLOYER-ACCOUNTS-V1` with schema 20. Re-execution validates eligibility and access from the original facts. Replay requires canonical input encoding, identical provenance, annual records, non-investable assets, summary and people. No serialized meaning changed. V11 is unnecessary here. No need for V11 has been established for subsequent work. Reassess only against concrete missing access, worker or rule evidence.

**Comparison method.** The G1A probe was reused locally under `target/b2g1b` with output paths and ID file selection changed. The four ID columns in the delivered order match the G0 T01 selection exactly. Four independent ID triples recur across different legacy controls, so comparison uses the full ordered group. `CompatibilityFixtures` and `TaxCompatibilityTest.Session.observe` ran 468 legacy controls plus 1,404 explicit requests. As in G1A the absent fixture uses actual omission before capture. Execution leaves frozen inputs unchanged.

* 1,806 observation lines were byte-identical to G1A. The other 66 retained the same probe inputs and changed only from alternate-mode refusal to success. None of their fingerprints is permanent. One BASIC comparator is paired with the register and 32 are supplemental.
* For all 352 matching triples, only raw field, route ID, legacy resolution diagnostic and derived input identities were distinguished. Each successful alternate matched the BASIC observation on every other field. This includes original serialized precision of annual and report payloads, opening and ending accounts, growth, ordered debits, income, AGI, taxable income, federal tax, Medicare/IRMAA, RMD payers, conversion destinations, spending, tax funding, retained cash, both asset series underlying net worth, ledger and replay. Zero financial, policy, disclosure, ownership, access, funding, evidence or replay mismatches. No tolerance was applied.
* All accepted independent years had state/local disabled, empty detailed, estimated and Arkansas results, zero state liability and no NIIT or calculation-mode receipt. The disclosure was `State income tax: OFF | NIIT: Not Modeled`. A throwing Michigan calculator verified bypass on the same worker including positive tax funding. The ledger and replay also match the legacy controls for the gains. The pre-existing V2 Basic zero marker and taxable survivorship flag difference remain visible separately. No permanent evidence was normalized.

## Financial safeguards and limits

The [modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) still apply. SEP and SIMPLE remain distinct fully pretax accounts without basis, with the SIMPLE two-year period assumed complete. Same-owner IRA RMD pooling and separate governmental plan minimums remain. In the original SEP case the 2027 minimum is $17,570.55. The available 457(b) converts $25,000 in 2026 to the same owner's Roth IRA. The closed plan converts zero. A mixed SEP and 457(b) with only a designated Roth destination also converts zero. Roth employer distributions remain qualified by assumption, with no lifetime owner minimum.

Ordinary owner access remains assumed regardless of age or employment. Actual legal access, early-distribution penalties, five-year clocks and additional employer evidence are outside this model. Spending access does not establish conversion or rollover permission. Negative controls cover pre-2024 designated Roth starts, invalid opening Roth information, missing and wrong-year pretax evidence, both inherited IRA types, invalid joint ownership, shortage, chronology, election, scheduling, unsupported sources and strict T02 SEP. No safeguard was relaxed.

No target has a death, survivor pension, conditional benefit, joint retirement ownership, survivor minimum, inherited election or survivor conversion. Those are outside these 33 by construction. Existing primary and spouse death, Owner and Beneficiary, Roth transfers, survivor pensions, conditional income, joint cash, Brokerage and tax settlement remain protected by focused and registered comparisons. Six previously three-way supported composition cases stayed supported. No succession capability was added.

## Current-version workflows and testing

Changed tests are [IndependentTaxProjectionTest.java](src/test/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjectionTest.java), [T01FederalDispatchTest.java](src/test/java/com/daviddunn/retirementplanner/ui/controller/T01FederalDispatchTest.java) and [ProjectionPdfExportTest.java](src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java). The five representative product histories cover all raw variants across the set. Production capture, Save, Save As, plan replacement and reopen, Current/Baseline IDs, both Swap directions and deterministic replay passed. Altering a balance and recomputing the input digest while retaining prior annual evidence was rejected. Cancellation and stale completion preserved accepted results. JavaFX Results Summary, Yearly Details amounts, ledger type and original owner, and both Results PDF actions passed. The owner also confirmed the native Windows checks passed. Existing Social Security Swap, Monte Carlo and calculation history tests passed. Fresh explicit analysis remains blocked where tested. No independent analyzer restoration is claimed.

| New run under `target/b2g1b` | Result |
|---|---|
| `ira-red.log`, `ira-first.log` | The two productTaxFund fixtures reproduced four absent/ADVANCED refusals. Two new assertions initially assumed positive tax withdrawals. The existing pensions cover tax and leave $2,555.20 retained. Corrected that test input expectation and retained positive funding coverage. Initial proof passed 7/7. |
| `ira-stage.log`, `ira.jsonl` | 293/293 and 14 exact groups including 28 unchanged legacy and BASIC observations before employer work |
| `employer-stage.log`, `employer-check.log` | All 33 controller comparisons passed. Three new negative cases used a display label in a fixture ID. Corrected to enum name and passed 146/146. |
| `history.log`, `native.log` | 88/88 UI and controller checks, 10/10 fixture runs. Ten distinct independent role IDs verified and all five Original input digests matched the probe. |
| `focused.log` | 740/740 across 21 classes, zero failures, errors or skips |
| `permanent.log` | TaxCompatibilityTest passed 1/1 including the ApprovedAdmissions reversal chain and protected stream assertions |
| `cases.log`, `cases.jsonl`, `build.cjs` | 468 complete groups, 1,872 observations and no execution errors |

These test sets overlap. Use the [Windows document](TAX-CONFIG-B2-G1B-NATIVE-WINDOWS-ACCEPTANCE.md) Maven executable and local repository with `-o` and `test`. The final focused `-Dtest` value was

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions+independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest,AccountProjectionLedgerTest,SinglePersonAccountProjectionLedgerTest,ProjectionYearDetailsOrganizationTest
```

The initial selector was `IndependentTaxProjectionTest#explicitFederalOffBypassesTheDetailedCalculatorEvenForTaxFunding`. Stage selectors were `IndependentTaxProjectionTest,T01FederalDispatchTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest` and `IndependentTaxProjectionTest,T01FederalDispatchTest,RothEligibilityExecutionTest,RothConversionEligibilityPolicyTest`. History used `T01FederalDispatchTest,ProjectionPdfExportTest#restoredStateAdmissionsUseBothResultsPdfActions`. The permanent selector was `TaxCompatibilityTest`. Local comparison can be repeated against the captured observations with `node target/b2g1b/build.cjs cases`.

## Permanent compatibility

All 3,095 attempts reproduced 3,063 distinct scenarios and 32 aliases. There were 1,588 successes, 1,467 expected refusals including 40 shortages, eight inherited IRMAA errors, zero new errors and zero transitions. The inherited cases remain the two married-separate and six head-of-household or qualifying-surviving-spouse bracket gaps. V2 through V10 counts were 1,028 / 103 / 241 / 20 / 22 / 17 / 8 / 142 / 7. Direct byte comparison against the accepted G1A files also passed.

| Stream | SHA-256 in G1A and G1B |
|---|---|
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

| Permanent explicit configuration | Successes | Refusals |
|---|---:|---:|
| T01 OFF / OFF | 93 | 10 |
| T02 OFF / ON | 50 | 57 |
| T03 estimator / OFF | 20 | 87 |
| T04 estimator / ON | 0 | 103 |
| T05 individual / OFF | 58 | 65 |
| T06 individual / ON | 27 | 96 |

**Regression decision.** No new full bounded or unfiltered run. The two eligibility checks leave shared calculations, resources, schema and replay logic unchanged. The targeted, permanent and full supplemental comparisons cover the change. [E2](TAX-CONFIG-B2-E2-INDEPENDENT-FEDERAL-RESTORATION.md) is prior evidence for unaffected paths only. Verified its manifest and both bounded and corrected desktop log hashes. Of 1,680 manifest entries only the two production and two then-existing test files above differ. The controller test was introduced in G1A. E2 combined 7,011 passes with 35 approved skips after its JavaFX recheck. Preserve the two excluded StateTaxPerformanceAuditTest failures and D01 Medicare MAGI investigation. Full consolidated bridge verification remains required before B3.

## Remaining scope and owner decisions

The 109 BASIC-only cases all involve retirement succession. They comprise 57 expanded employer, 25 ordinary federal, 12 survivor conversions, four mixed IRA, five original rollover, three Traditional 401(k) and three Traditional 403(b). All 116 remaining absent and ADVANCED requests per mode retain the certified Basic capability diagnostic. The seven original Roth cases also fail BASIC on original Traditional IRA succession prerequisites. Exact years and first diagnostics are in the crosswalk.

1. G1B certification covers the 33 comparisons above. It adds no new financial policy, schema or permanent admission.
2. G1C requires separate authorization for the 25 ordinary federal succession comparisons, including ten SEP/SIMPLE cases, both death directions and both elections. Establish access, chronology, opening and divisor evidence equivalence under V4 first. Seek a separate decision only if existing evidence or a genuine financial boundary prevents that scope.
3. Leave remaining succession, strict SEP and bounded NIIT dispatch, 51 proposed transitions, four coverage conflicts, estimator plus NIIT, detailed state restoration, history simplification, analyzers, B3, licensing, basis and taxable distributions on the [roadmap](docs/Roadmap.md).
