# STATE-RESTORE-2A Group B — Shared zero-tax income restoration

**29 December 2026 · CERTIFIED.** The owner confirmed **PASS in all five [native Windows acceptance](STATE-RESTORE-2A-GROUP-B-NATIVE-WINDOWS-ACCEPTANCE.md) categories** with no defects or additional observations. All 144 controller combinations and 267 focused JUnit cases passed. The single permanent run changed exactly three admissions. T05 rose from **77/123 to 80/123**. The 3,095 attempts yielded **1,826 calculations, 1,269 expected refusals, zero execution errors, zero unexplained differences and zero lost capabilities**. Certification under `aledrix-state-restore-2a-group-b-certified` uses the accepted implementation evidence without repeating tests or audits.

## Entry and authority

The [certified Group A report](STATE-RESTORE-2A-GROUP-A-IMPLEMENTATION-REPORT.md), [accepted audit](STATE-RESTORE-1-ARCHITECTURE-AND-CAPABILITY-AUDIT.md), [inventory](STATE-RESTORE-1-PROPOSED-ADMISSION-TRANSITION-INVENTORY.csv), [restoration decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) and [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) supplied the prior evidence. The owner subsequently extended Group B to all eight existing shared zero-income-tax jurisdictions for the three T05 income profiles and equivalent supported inputs. The original inventory remains unchanged. No additional profile, positive-tax adapter expansion, Group C or D, T06 restoration or Arkansas change is authorized.

| Entry check | Verified locally and against live origin |
|---|---|
| HEAD, main, origin/main, remote main and both peeled tag targets | `80e011ddd0dfe7d338cd76b20eb7c79f51d42473` |
| Annotated `aledrix-state-restore-2a-group-a-certified` tag object | `fbd7ae8c7c9f32a01df19830f243b990030f479b` |

The annotation records Group A certification after native acceptance and permanent comparison. The three entry files matched the certified pins below and were copied before implementation. No tracked change was present at entry. Unrelated untracked owner files were left alone. The architecture audit and Group A certification were not repeated.

## Exact scope and numerical evidence

All three permanent primaries moved from `EXPECTED_REFUSAL` at independent admission to `CALCULATED`. Their original diagnostic was `Independent detailed state taxation supports Michigan only.` Each row below applies to all eight jurisdictions. Dollar figures are for the synthetic 2030 taxable-first controls.

| Permanent ID | Florida controls | Income | Conversion | MAGI | Medicare | Federal tax | Brokerage spending | Tax funding draw | Ending investable |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| `I05-FL-positive` | L01/I01-FL-positive | 14,400 | 294,240 | 300,000 | 10,639.20 | 49,468 | 16,239.20 | 49,468 | 1,089,292.80 |
| `I05-FL-positiveBelow` | L01/I01-FL-positiveBelow | 14,400 | 0 | 5,760 | 4,869.60 | 0 | 10,469.60 | 0 | 1,144,530.40 |
| `I05-FL-positivePension` | L01/I01-FL-positivePension | 50,400 | 294,240 | 336,000 | 10,639.20 | 58,108 | 0 | 38,347.20 | 1,116,652.80 |

- **Coverage.** Florida supplies three permanent rows. Alaska, Nevada, New Hampshire, South Dakota, Tennessee, Texas and Wyoming each passed all three profiles, adding **21 supplemental pairs** outside the register. Each of the 24 pairs ran with the raw field absent, Basic and Advanced, each with preference off and on. These 144 executions are nested in three parameterized JUnit cases. The absent-field control explicitly clears the historical fixture's Advanced default before applying independent policy.
- **Income.** Married filing jointly, both survive. One domestic General Rule V1 fixed single-life annuity pays the primary recipient 12 × $1,200. From $10,000 opening investment, $8,640 is recovered, $1,360 remains and $5,760 is taxable. In the pension variant the same primary owner receives $36,000 of taxable pension. The projection preserves the original owner and actual recipient. Neither owner receives positive Social Security in these controls.
- **Cash and tax.** The primary owns one original Traditional IRA, one Roth IRA and one funded Brokerage account. The optional one-time fixed conversion debits the IRA and credits the same owner's Roth. With $20,000 spending and two Medicare participants, the pension case has $19,760.80 left for taxes, reducing the required draw to $38,347.20. Brokerage proceeds have no assigned taxable amount. Investment income and gains remain unmodeled. Actual tax, MAGI and Medicare may differ. NIIT Off supplies no receipt or liability determination.
- **Additional settlement controls.** A three-year Texas test runs both taxable-first and tax-deferred-first through direct and frozen execution. Taxable annuity income progresses through $5,760, $13,040 and $14,400. It verifies actual spending and tax sources, IRA funding in repriced AGI and MAGI, Medicare, funded liability within one cent, ending values and unchanged source inputs. The permanent controls have no RMD.

## Architecture and compliance

**Extended admission only.** `IndependentTaxProjection` uses `usesNoGeneralIndividualIncomeTaxModel()` and the household, source, ownership and conversion facts. The general Michigan-only refusal and legacy Advanced prerequisite no longer block these profiles. Explicit matching Detailed / NIIT Off authority is required. Existing ordinary retirement selection and the no-succession decision bind the shared worker. No Florida test, fixture label, balance target, age, projection year or duration selects this path. The UI explains the married profile when admission fails.

**Reused unchanged.** The controller, capability resolution, annuity validation and evaluator, pension receipts, account workers, fixed Roth execution, `ProjectionEngine.projectWithOutcome`, annual detailed policy, `ProductionStateTaxService`, shared zero adapter, combined tax funding, final repricing and Medicare settlement already support these facts. No new financial algorithm, named-state branch in a shared worker, fallback, parallel calculation, schema, authority, migration or reader retirement was needed. Federal ownership, succession, RMD methodology and conversion authority remain independent of residence for equivalent facts. State liability can affect spending capacity and later balances.

| Existing dependency | Reason retained and next review, subject to separate authorization |
|---|---|
| Michigan specialist admission, raw-mode gates and historical stamps | Preserve earlier coverage and genuine qualification limits, including both commercial annuity refusals. Review equivalent source capabilities in 2A C/D and NIIT in 2B. Keep historical identity. |
| Florida Basic checks in legacy engine and federal retirement integration, including successor and rollover paths | Group B uses ordinary treatment with no death. Removing the legacy gates globally could admit unproven transfers. Review equivalent federal authority, death-year evidence and both elections in C, then the corresponding NIIT paths in 2B. |
| State lists in benefit admission and KY, GA, OK, MS and AL bracket-fill logic | Conditional receipts and executable transfer attribution can affect state qualification and deductions. Review capability-based classification for D and source-sensitive trial pricing for C/2B before removing names. Group B uses fixed conversions. |
| Arkansas controlled execution and reconciliation | Preserve the dedicated solver, qualifications and controls. STATE-RESTORE-3 is the separate integration review. Removal of the controlled exception is not planned. |

Historical jurisdictions supply numerical references. For C, compare equivalent households, ownership, RMDs and conversions wherever adapter facts suffice. For D, verify actual benefit recipients and state classification before extending coverage. For 2B, evaluate strict and bounded NIIT, pension reconciliation and actual funding independently of the reference state. These are opportunities only. The [project instructions](../AGENTS.md) and governing roadmaps now carry this rule.

## Historical evidence and reporting

The [B2-G preservation crosswalk](../TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv) supplies the Florida L01 and I01 federal-only counterparts. Fresh observations matched each original fingerprint, policy stamp, input, evidence, ledger and replay digest. The legacy and independent controls agreed on all financial rows. The new V4 results matched the independent control's account and source records, ledger digest and full annual financial rows, including balances, estate, debits and replay, after changing only the state-disabled flag in the comparison. The federal controls use annual 16. The detailed calculation uses **V4 with annual schema 1** and a separate affirmative state record.

Each result retains `INDEPENDENT_<code>_DETAILED_NIIT_OFF_V1`, the raw field as supplied, the frozen inputs and a calculated state liability of $0.00. Florida retains its established full-year disclosure. The other seven identify their residence, `no-general-individual-income-tax-2026-v1` and 2030. The existing replay validates the method, state, status, amount and complete annual evidence. Substituting a different zero jurisdiction, changing a rule version or substituting a non-pension history failed validation. State evidence is distinct from Off. No new rule-resource snapshot was introduced.

The automated desktop used the actual Tax Configuration and Results controls for Apply, Recalculate, Texas and Florida, and retention after a refused NIIT change. The Texas/Florida pension pair exercised Save, Save As, Current/Baseline, controller clear/Open, both saved Swaps, role IDs, ledger, View PDF and Save PDF. Reports agreed on the selected result, state, NIIT, Brokerage limits, conversion, income, tax and annuity evidence. New Hampshire also exercised both Swaps after a balance edit. The production JSON repository loaded all three disposable copies. The owner also confirmed application exit, relaunch and visual acceptance.

## Verification

IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven ran offline with Temurin 25.0.4.1 and `-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`. Both final runs used `-o -B -Dtest=<selection> test`. Local logs are `target/2ab-focused.log` and `target/2ab-permanent.log`. The final focused selection passed **267 cases**, zero failures, errors or skips.

| Exact focused selector | Passed |
|---|---:|
| `SharedZeroIncomeTest` | 5 |
| `SharedZeroIncomeHistoryTest` | 5 |
| `SharedDetailedStateTest#sharedAdmissionDoesNotExtendToT06OrOtherLegacyProfiles` | 1 |
| `OrdinaryDetailedTaxTest` | 40 |
| `FinancialCapabilityResolutionTest` | 41 |
| `IndependentTaxProjectionTest` | 73 |
| `NonqualifiedAnnuityEvaluatorTest` | 4 |
| `NonqualifiedAnnuityFinancialTest` | 18 |
| `NonqualifiedAnnuityPersistenceTest` | 2 |
| `ProductionStateTaxServiceTest` | 25 |
| `StateTaxFundingFeedbackTest` | 2 |
| `MedicareSettlementTest` | 24 |
| `TaxPolicyResolutionTest` | 22 |
| `ProjectionPdfExportTest#sharedZeroPensionAndAnnuityFollowBothSavedSwaps+detailedZeroAndPositiveReportsFollowBothSavedSwaps` | 2 |
| `TaxConfigurationWorkspaceTest#sharedZeroIncomePublishesOnlyOnRequestAndKeepsHistoryAfterNiitRefusal+detailedStateChangesPublishOnlyOnRequestAndRetainTheSelectedRole+unsupportedDetailedIncomeExplainsTheApplicableProfile` | 3 |

Development runs are excluded from the total. The initial four domain cases reproduced the admission barrier before implementation. The four-case domain and four-case history runs then passed. The first five-case desktop selection found a new assertion expecting cents on a whole-dollar chart. The final test checks the displayed $38,347 and the exact $38,347.20 retained draw, plus the PDF payment and basis details. No financial expectation or formula was changed for display.

### Permanent comparison

`TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` ran **once** after focused verification and passed in 38.15 seconds of test time. There were 3,051 primaries (1,786 calculated, 1,265 refused), 12 existing supplements and 32 aliases. The 3,063 distinct inputs include 1,796 calculations. The new supplemental jurisdiction cases remain outside those counts.

| Primary route | Group A | Group B | Refused now |
|---|---:|---:|---:|
| T01 Off / Off | 93/103 | 93/103 | 10 |
| T02 Off / On | 79/103 | 79/103 | 24 |
| T03 Estimator / Off | 94/107 | 94/107 | 13 |
| T04 Estimator / On | 79/103 | 79/103 | 24 |
| T05 Detailed / Off | 77/123 | **80/123** | 43 |
| T06 Detailed / On | 27/123 | 27/123 | 96 |

Before the permanent run, the three inventory IDs were matched to Group A refusals and independently verified Florida controls. Expected streams used only those three substitutions, the focused financial observations, the explicit supported policy and the existing shared-zero capability with the original facts. A separate line comparison found exactly **3,092 unchanged lines in each stream**, including every controlled Arkansas attempt. All three outputs matched their pre-run expectations byte for byte. Reversing the three transitions reproduced each entry file exactly. The earlier reconstruction chain also passed. No permanent output was used to generate an expectation.

| SHA-256 stream | Group A entry and reconstruction | Group B |
|---|---|---|
| Financial | `2c7a72a8d2e4c4724b8d87fdf345aa43aa379ea915c0a0e5d45e02b28fd103c7` | `891f01963d0b0a6d9c6fc1f8f4f079218c227223d231e98ab04f9ac39fe1eecf` |
| Policy | `5a01bde8f237e61879cea6bbe41b22226a5eb7bcd89fd22c976f7de77bf911fa` | `b8ff1e19c430dfbdd327d46e96269ecb048af220ae62ebe5f9ef4f7278483a01` |
| Capability | `3a96837a6fcbc58ca16e07a22a90d9481a517902cc0bca56558bebf08f778732` | `0144700f5c6a4628cd2b9a57f45cb1c1a7a13da7b40585f0e0c6f5678e011f09` |

### Coverage limits and reused evidence

Group A supplies the certified single-IRA baseline, state qualification coverage, analyzer association checks and accepted desktop lifecycle. The diff from its tag leaves the financial workers, state rules, replay authorities, persistence, analyzer code, dependencies and build unchanged. New tests rechecked affected admission, lifecycle and refusal paths. Group A's 815 cases and seven native categories are prior evidence. The permanent harness also retained the 106 historical non-Arkansas T05 controls. The 99 other non-Michigan T05 crosswalk refusals were rechecked.

| Dimension | Remaining scope and consequence |
|---|---|
| Household and retirement | Single cases retain prior treatment. Both death directions and spouse or joint Brokerage ownership remain outside the new primary-only profile and were refused. Opening RMD data, survivor RMDs, Traditional Owner and Beneficiary, Roth succession and rollovers need separate timing and authority proof in C. Existing ordinary projected RMD treatment is unchanged. |
| Products and funding | No new Checking, Savings, CD, Money Market, Treasury Bills, Taxable Other, SEP, SIMPLE, Rollover, inherited IRA, pretax or Roth employer 401(k), 403(b) or governmental 457(b) admissions. Broader mixes need the relevant C approval and transfer, source and funding evidence. Standalone inherited accounts have no new authority or scheduled expansion. Ordinary accessibility assumes owner access. Real plan restrictions and early-distribution penalties are unmodeled. |
| Income and reporting | Additional Social Security income, survivor pensions, special origins, other annuity qualifications and other conditional payments need separate C/D evidence or future qualification work. Michigan annuity treatment remains unavailable. No analyzer restoration or new historical authority. |
| Remaining routes | The 43 T05 refusals comprise 25 C, five D, two Michigan annuity, ten corresponding federal refusal controls and one Arkansas. Existing successful routes are preserved. Prior behavior outside documented populations is unknown. T06 requires 2B, controlled Arkansas phase 3 and any new state expansion separate authorization. |

Full bounded regression is deferred to STATE-RESTORE-4 under the owner’s incremental policy. No material calculation or schema change warranted an earlier run. Prior EST-RESTORE-10 qualifications remain as recorded by Group A, including initial exit 1, targeted closure of 7,936 non-skipped cases across runs, 35 inherited skips, timing-sensitive JavaFX checks and two excluded `StateTaxPerformanceAuditTest` exceptions. Group B certification covers the documented profiles and native workflows. Full-suite verification remains deferred.

## Changed files

Production paths under `src/main/java/com/daviddunn/retirementplanner/` are `domain/projection/IndependentTaxProjection.java` and `ui/ProjectionFailureMessages.java`.

Test paths under `src/test/java/com/daviddunn/retirementplanner/` are listed below.

- `domain/projection/OrdinaryDetailedTaxTest.java`
- `domain/projection/SharedZeroIncomeTest.java` (new)
- `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/ApprovedAdmissions.java`
- `ui/controller/CapabilityComparison.java`
- `ui/controller/CompatibilityFixtures.java`
- `ui/controller/FinancialCapabilityResolutionTest.java`
- `ui/controller/SharedZeroIncomeHistoryTest.java` (new)
- `ui/controller/TaxCompatibilityTest.java`
- `ui/controller/TaxConfigurationWorkspaceTest.java`

The instructions, roadmaps, policies, reports and synthetic files are listed relative to the repository root.

- `AGENTS.md`
- `docs/Roadmap.md`
- `docs/TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`
- `docs/STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md`
- `docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `docs/STATE-RESTORE-2A-GROUP-B-IMPLEMENTATION-REPORT.md` (this report)
- `docs/STATE-RESTORE-2A-GROUP-B-NATIVE-WINDOWS-ACCEPTANCE.md`
- [docs/STATE-RESTORE-2A-samples/I05null-FL-positivePension.json](STATE-RESTORE-2A-samples/I05null-FL-positivePension.json)
- [docs/STATE-RESTORE-2A-samples/I05bas-TX-positive.json](STATE-RESTORE-2A-samples/I05bas-TX-positive.json)
- [docs/STATE-RESTORE-2A-samples/I05-NH-positiveBelow.json](STATE-RESTORE-2A-samples/I05-NH-positiveBelow.json)
