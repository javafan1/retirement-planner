# B2-G1A | Canonical federal dispatch

**A. Ordinary T01 implementation complete. [Native Windows acceptance](TAX-CONFIG-B2-G1A-NATIVE-WINDOWS-ACCEPTANCE.md) passed.** The same explicit state OFF / NIIT OFF request now produces matching results with the old mode absent, BASIC or ADVANCED in **319 of 468** supplemental comparisons, up from 61. The 258 gains reuse existing V4 calculations. All three permanent streams match B2-E2 byte for byte. The wider bridge and B3 remain open.

The owner approved [G0A Option B](TAX-CONFIG-B2-G0A-PROPOSED-IMPLEMENTATION-PLAN.md) for ordinary T01. The pre-production policy removes a product obligation to support obsolete releases. This increment retains every reader, writer, financial assertion and current-version workflow. No permanent transition, license check, UI, state calculator, analyzer, resource, formula or schema change was needed.

## What changed

1. `FinancialCapabilityResolution.freshEntry` and `entryFor` (161–205) recognize explicit policy. `IndependentPlanTaxPolicy.requireSupported` validates configuration. `FederalRetirementCapability.select` (65–82) distinguishes ordinary independent pricing from forward bounded pricing. The controller's controlled path (`ApplicationController.beginIndependentTaxProjection`, 1252–1289, completion 1360–1426) captures the request, uses the frozen execution path and still owns publication. Legacy entry retains its original interpretation.
2. `CompleteProjectionSnapshot.FrozenIndependentTaxInputs.execute` reaches `IndependentTaxProjection.executeFrozen`. Previously, after narrow exceptions, `requireCapability` rejected an otherwise eligible T01 request unless `getFinancialCalculationMode() == BASIC`. The first G0A Brokerage test reproduced this for `I01null-MI-singleBroker` before the fix. The first focused proof also included `I01-MI-singleBroker` and `I01adv-MI-singleBroker`. Their frozen fingerprints are in the [crosswalk](TAX-CONFIG-B2-G1A-T01-MODE-INDEPENDENCE-CROSSWALK.csv). First-year withdrawal was $32,434.80 and ending assets were $567,565.20. Ledger rows digest `f93ebbd8adec5372297b5c829cad9ae3c5e352cb1704a93f6d4482cd20f70bd2` and replay digest `033c71d758e33372613fc74bcddc98a939fdf4ea51d073305fddb3112c9e5bac` matched the previous oracles.
3. Only [IndependentTaxProjection.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjection.java) changed in production. The guard receives the already configured engine. For OFF/OFF it accepts the ordinary family before consulting raw identity when no product requires SEP/SIMPLE or expanded employer handling and the existing federal decision is `NO_FEDERAL_SUCCESSION_REQUIRED`. Both call sites pass their engine. The package helper still excludes T01. Frozen rule argument validation and engine binding now precede this guard. Malformed direct calls with multiple invalid arguments may therefore report a rule error first. All registered diagnostics were identical.
4. `ProjectionEngine.federalOnlyRetirementDecision` (658–666) delegates to `FederalRetirementDecision.assess` using the same government rules. It checks opening beneficiary obligations and financial exposure through the modeled horizon, including prior-value evidence. A spouse's death alone does not establish a retirement transfer. `projectFederalOnly` (858–943) repeats this decision within its own contract and executes once. It retains safe fallback, versioned scheduling, `FederalRetirementIntegration` succession validation, ownership and opening RMD requirements. There is no exception-based selection, retry, input rewriting or new worker.
5. The engine applies `withoutStateLocalTax()` for spending and tax settlement. `pricingFor` uses explicit NIIT OFF without a mode receipt. A throwing Michigan calculator on the same federal worker demonstrated bypass during a positive funding case. Its complete captured annual evidence matched real frozen execution. Across accepted independent observations we checked disabled state/local tax, empty state, estimator and Arkansas results, zero state liability, absence of NIIT and mode receipts and **State income tax: OFF | NIIT: Not Modeled**.

## Why V4 suffices

`FrozenIndependentTaxInputs` (64–159) preserves the actual plan including original owners, raw absence or value, independent policy v1 and frozen government rules. SHA-256 of the government binding was `ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2`. This execution requires no state, NIIT or beneficiary table or forward scope. All 258 gains use annual schema 16 and exactly `INDEPENDENT_STATE_OFF_NIIT_OFF_V1/FEDERAL-ONLY-STATE-LOCAL-OFF-V1/NO_FEDERAL_SUCCESSION_REQUIRED`.

`CompleteProjectionSnapshot` (364–428) derives the worker stamp from actual policy and decision, rejects incompatible receipts, captures federal years and requires canonical decoding, identical execution, annual rows, non-investable assets, summary and people on replay. Raw identity still matters to matching and history. Fresh and replay eligibility widened together for this ordinary predicate. No existing accepted V4 changed meaning. A forged plan with recomputed input digest and unchanged results failed validation. No V11, annual schema, saved-plan extension or migration was required.

## Supplemental comparison

The unit is one original G0 legacy success. Each row has a fresh legacy control and three explicit probes, giving 1,872 observations including 1,404 independent requests. The original financial inputs and settings were held fixed. These are overlapping comparisons with the permanent set, never additive admissions.

| Measurement | G0 | G1A |
|---|---:|---:|
| Legacy controls | 468 | 468 |
| At least one independent success | 461 | 461 |
| Absent / BASIC / ADVANCED successes | 61 / 461 / 61 | 319 / 461 / 319 |
| All three match | 61 | 319 |
| BASIC only | 400 | 142 |
| All three refused | 7 | 7 |
| Financial or ledger differences among accepted variants | 0 | 0 |
| Applied policy or disclosure differences among accepted variants | 0 | 0 |
| Annual, reporting or replay differences among accepted variants | 0 | 0 |
| Triples with distinct original input identities | 61 | 319 |
| Unexpected execution errors | 0 | 0 |

**Method.** Using the G0 ordered identifiers in `target/b2g/ids` filtered to I01, the disposable `target/b2g1a/Probe.java` ran `CompatibilityFixtures` through `TaxCompatibilityTest.Session.observe`. As in G0, where a builder supplied a mode, the absent control copied genuine absence from U01 before freezing. Omission was checked on the document. The probe checked unchanged input after execution, exact accepted document, re-encoding, rules, tax isolation and replay. Compare local `cases.jsonl` against G0 cases plus its corrected `absent.jsonl`. Every previous success and every remaining refusal matched its prior fields. The crosswalk records route IDs, frozen probe fingerprints, accepted input digests, ledger and financial evidence, disclosure, first diagnostics and class per legacy ID. A blank digest indicates no accepted independent role for that variant. BASIC ORACLE ONLY means there is no alternate success to compare.

For successful alternatives the plan bytes differ solely at `financialCalculationMode`. Probe ID, raw presence, legacy resolution diagnostic, plan SHA, probe fingerprint and accepted input digest were checked separately. Absent resolves to the legacy Advanced diagnostic for five annuity controls and Basic for the other 314 matches. This diagnostic never chose the explicit worker. Every other observation field matched the Basic-provenance independent reference, including full serialized annual, assets, summary and people evidence, ordered source and account records, policy stamp, ownership, access, disclosures, ledger and replay. Monetary comparisons retained original serialized precision. Re-created crosswalk bytes matched the delivered CSV.

**Legacy comparison is separate.** All 468 legacy controls retained V2. For 461 with an independent result, the ledger and replay match. Four annual/report payloads are identical and 457 differ only by the verified legacy zero-valued Basic policy marker in each year. The comparison checked the exact kind, purpose, label, year, zero amounts, mode and null fields before comparing the remaining bytes. It never removes this record in permanent checks. V2 always signals taxable survivorship while V4 uses annual transfer evidence (`appliesTaxableSurvivorship`, 610–621), producing 342 pre-existing flag differences. Five existing successor access stamp differences remain in the deferred group. These differences are recorded separately in the CSV. They were unchanged and were never treated as proof of interchangeable history.

**Coverage of the 258 gains.** 56 had a registered standard independent counterpart and 202 used supplemental controls. The 516 newly accepted alternate observations have 512 distinct probe fingerprints, zero among permanent inputs. There are 195 singles and 63 couples (32 both survive, 21 primary deaths and 10 spouse deaths), including 21 taxable/cash transfers. All 50 residences occur with tax OFF. Positive tax funding occurs in 106, RMDs in 17, conversions in 21, growth in 70 and ending retained surplus in 31. These counts overlap.

Coverage includes primary, spouse and applicable joint ownership, Traditional and Rollover IRAs, traditional 401(k) and 403(b), Roth IRA and Roth 401(k), Brokerage and the six cash products including Taxable Other. Two zero-exposure inherited placeholders confer no opening inherited authority. The evidence covers pension and survivor pension, Social Security, conditional benefits, existing annuity cases, spending and funding order, RMD payers, conversion debits and destinations, investment growth, retained amounts, tax, Medicare/IRMAA and account balances. Net worth is protected through both asset series. No new succession election or survivor conversion treatment was admitted.

## Remaining T01 boundaries

All 149 remaining absent and Advanced alternatives first report `Federal-only execution without NIIT requires the certified Basic retirement capability.` The 142 Basic successes split as follows. Counts use the Basic worker stamp and decision. A deeper guard is a source finding, not a claim that the alternate ran past its first refusal.

| Class | Count | Next dependency |
|---|---:|---|
| No retirement succession, SEP or SIMPLE | 14 | Separate product and resolved-mode check in ProjectionEngine.validateProjectionInputs, 77–92 |
| No retirement succession, expanded employer | 19 | Same check, including governmental 457(b) or expanded designated Roth. Retain opening-year, RMD and account evidence |
| Supported succession, expanded employer | 57 | 54 also have SEP/SIMPLE. Both product and transfer contracts apply |
| Supported succession, ordinary federal stamp | 25 | 10 also have SEP/SIMPLE. Prove Owner/Beneficiary eligibility, access, chronology and applicable divisor evidence |
| Survivor conversion | 12 | Attributable RMD and conversion schedule |
| Mixed IRAs / original rollover | 4 / 5 | Original ownership and retirement transfer policy |
| Traditional 401(k) / 403(b) succession | 3 / 3 | Plan or contract chronology and election |

The last five rows total 109 retirement succession comparisons. Six other composition successes that already matched all three forms remain in the 61 starting matches. The scope boundary was deliberately left at ordinary eligibility.

**Seven original Roth cases.** The Basic-provenance independent counterpart first reports `Spousal IRA RMD treatment unavailable (YEAR). The original Traditional IRA succession prerequisites are not satisfied.` The old `SpousalIraRmdPolicy.originalRothRequest` (135–142, constructor 268–290) requires a genuine legacy request. No independent request was converted into one. The corresponding I01, I01null and I01adv identifiers and full diagnostics are in the CSV.

| Original legacy ID | Year |
|---|---:|
| L01-MI-successPrimaryDiesRmdLateReserveComboOwner-ROTH_IRA-PRIMARY | 2037 |
| L01-MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY | 2037 |
| L01-MI-successPrimaryDiesRmdPostReserveOwner-ROTH_IRA-PRIMARY | 2036 |
| L01-MI-successPrimaryDiesRmdPostReserveBen-ROTH_IRA-PRIMARY | 2036 |
| L01-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY | 2027 |
| L01-MI-successSpouseDiesRmdPostReserveOwner-ROTH_IRA-SPOUSE | 2036 |
| L01-MI-successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE | 2036 |

## Verification and reproducibility

Starting main, HEAD, local origin/main and annotated B2-F tag target were `5981702a932806136b63c0702d5ce1bd295cefc7`. B2-E2 target was `7a54e37491963143cf2233624dad35f03fb0c762`. These are local checks. All 1,680 E2 manifest entries matched before edits. Afterward only the production guard file and existing domain test differ in that manifest. The new [controller test](src/test/java/com/daviddunn/retirementplanner/ui/controller/T01FederalDispatchTest.java) complements [IndependentTaxProjectionTest](src/test/java/com/daviddunn/retirementplanner/domain/projection/IndependentTaxProjectionTest.java). No build or resource edits. Owner changes, prior untracked work, G0/G0A evidence, certification references and the index were preserved. The roadmap change is limited to its B2-G checkpoint entry.

| New execution | Result | Local evidence under target/b2g1a |
|---|---|---|
| Initial G0A test before and after, then focused expansion | Initial raw absence failure reproduced, then 1/1 and 29/29 green. During test development a codec visibility error and a success-only observation path for shortage were corrected using the controller | red.log, green.log, expand-red.log, expand-red2.log, expand.log |
| Final focused selector below | 593 passed, 0 errors, failures or skips, including 22 in T01FederalDispatchTest | focused.log |
| Permanent TaxCompatibilityTest | 1 harness test passed, 0 errors, failures or skips | permanent.log |
| G0 T01 probe | 468 complete groups, no unexplained errors | supplement.log, cases.jsonl |
| Optional Windows fixture generation | Three repeated lifecycle cases passed with export and reopen | native.log, windows/ |

Earlier runs and fixture generation overlap the focused tests. Use the [native document](TAX-CONFIG-B2-G1A-NATIVE-WINDOWS-ACCEPTANCE.md) Maven and local repository settings with `-Dtest=TaxCompatibilityTest` for the permanent harness. The focused selection used this exact value of `-Dtest` without the export property.

```text
T01FederalDispatchTest,IndependentTaxProjectionTest,FederalOnlyExecutionTest,FederalSuccessionCapabilityTest,FederalAdmissionTest#executeAndRestore+shortageIsNotADeathYearRothWithdrawal+cancelledOrEditedIndependentSuccessionDoesNotPublish,StateAdmissionTest#priceAndReplay+mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies+changedStateMethodOrPreferenceRejectsCompletedWork+positiveMichiganLiabilityAboveRetirementDeduction,FinancialCapabilityResolutionTest,TaxPolicyResolutionTest,LiveFederalCapabilityTest,AdvancedStatePreservationBaselineTest,ProjectionPdfExportTest#independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory,ProjectionSwapTest,Phase12FAnalyzerSwapTest,CalculationModeMonteCarloTest,CalculationModeHistoryTest,ProjectionSnapshotPersistenceTest#forwardIndependentAuthorityRejectsMismatchedEvidence
```

**Lifecycle and defenses.** Production capture, Save, Save As, plan replacement and reopen, both Swap directions, original ownership and role IDs, ledgers and disclosure were checked. The three histories use `MI-singleRmdConvertBroker`. A stale completion and a cancelled completion preserved the last accepted result. Negative controls include shortage, missing and wrong-year RMD evidence, joint ownership on a single plan, missing election, unsupported cohort, schedule and original Roth transfer. Existing calculation mode, Monte Carlo, Social Security Swap and PDF tests passed. Fresh analysis stays blocked on the explicit inputs tested. No new independent analyzer access is claimed.

**Permanent population.** 3,095 attempts including 32 aliases, 3,063 distinct, 1,588 successes, 1,467 expected refusals including the 40 funding shortages, eight inherited IRMAA errors, zero new errors or transitions. Counts by V2 through V10 remain 1,028 / 103 / 241 / 20 / 22 / 17 / 8 / 142 / 7. Permanent explicit T01 remains 93 successes and ten refusals out of 103 (two conditional, one cohort, six schedule, one missing election). All registered T02–T06 outcomes, coverage and representations were unchanged. The 51 proposed transitions and four NIIT conflicts remain untouched.

| Stream | B2-E2 and G1A SHA-256 |
|---|---|
| Financial | `62E07AB71E07E4742227E7C3F14DE28B5639C9CC9E7950D5F10E065D5F0FE5FA` |
| Policy | `70CA55A57D0E2555B49FD9F94240D33F26E5862F777F99EBF8CF30751F590AF8` |
| Capability | `3AF2B706903112FECB440F1B6700F1EB88FB26BEEDA20A3DFA54689E59070FAB` |

The permanent harness checked the existing ApprovedAdmissions reversal chain through B2-C, D and E. Direct byte comparison with pre-run copies found no differences. No expected values or register entries changed.

**Regression decision.** The production delta is one eligibility guard and its engine binding. The financial workers, release formats, historical comparison, shared dispatch services and controller are unchanged. Focused paths plus exhaustive registered and T01 comparisons cover this increment. Reuse [B2-E2](TAX-CONFIG-B2-E2-INDEPENDENT-FEDERAL-RESTORATION.md) for unaffected behavior (combined 7,046 tests, 7,011 passes including the corrected JavaFX class once, 35 approved skips). No new full bounded run or full certification claim. Preserve the two inherited unfiltered StateTaxPerformanceAuditTest failures and D01 investigation. Use the established bounded selector at consolidated bridge integration or earlier upon material shared changes.

## Owner decisions and next increment

1. The owner confirmed that native Windows checks passed for ordinary T01. No additional authority or permanent admission approval is needed for this result. The target remains all six independent configurations. Ordinary T01 equivalence alone does not release B3.
2. Separately authorize a narrow T01 no-succession SEP/SIMPLE probe on the 14 existing Basic successes. Reuse the explicit OFF/OFF worker and first prove whether the second resolved-mode check can be isolated under unchanged V4. This excludes strict T02 SEP. V11 has no demonstrated necessity for that next probe. Stop if a new applied worker, access stamp, frozen rule or other evidence cannot be derived truthfully. A thin discriminated complete version would then need separate review. No blanket authority, transition, policy resolution or analyzer approval is requested.
3. Review these **proposed insertions**. Existing owner edits in both documents were left intact.

**AGENTS.md, under Mandatory Reuse-First Financial Architecture Policy**

> Aledrix is pre-production. Compatibility with obsolete development-release plans, saved projections and analysis formats is optional. Preserve certified calculations, capabilities, safeguards, meaningful regression oracles and current-version integrity. Simplify historical infrastructure only for demonstrated benefit with explicit scope approval. Keep existing readers and writers until retirement is authorized. Never change an oracle merely to accommodate a representation change.

**Central modeling policies, under historical integrity**

> Distinguish financial behavior from release-format compatibility. Current-version evidence, deterministic replay, reporting, Save, Save As, Close/Open, Current/Baseline, Swap and reproducible analyzer associations remain required. A materially different serialized meaning needs a distinct version. Obsolete development data may be recreated when approved. This grants no change to financial policy, admission or expected results.
