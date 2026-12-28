# TAX-CONFIG-B2-EST-RESTORE-9 · Bounded estimator NIIT restoration

**28 December 2026 · EST-RESTORE-9 and R1 certified together.** The owner confirmed all four bounded estimator checks and all four selector checks passed on [native Windows](TAX-CONFIG-B2-EST-RESTORE-9-NATIVE-WINDOWS-ACCEPTANCE.md). Tag `aledrix-tax-config-b2-est-restore-9-certified`.

Certification reuses the 729 focused EST-RESTORE-9 cases and 57 focused R1 cases reported below. The selections overlap. No tests were rerun for publication. The source and test inventory matches the recorded changes, with no subsequent edits to code, rules or build inputs. The saved financial, policy and capability streams each match their protected SHA-256 values for both the EST-RESTORE-8 entry and the final R1 result. Each stream covers 3,095 attempts. The 44 T04 refusals remain in force. [PENSION-NIIT-RESTORE-A](PENSION-NIIT-RESTORE-A.md) is a completed audit. Pension implementation remains separate and EST-RESTORE-10 consolidated certification remains pending.

See the [capability matrix](TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv) and [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md).

| T04 primary scenarios | EST-RESTORE-8 | EST-RESTORE-9 |
| --- | ---: | ---: |
| Strict, positive / calculated zero | 1 / 44 | 1 / 44 |
| Bounded, positive / calculated zero | 0 / 0 | 1 / 13 |
| Calculating | 45 / 103 | **59 / 103** |
| Expected refusals | 58 | **44** |

## Entry and implementation

Verified [EST-RESTORE-8 certification](TAX-CONFIG-B2-EST-RESTORE-8-STRICT-NIIT.md), including three owner-confirmed native checks. HEAD, local main, origin/main, live origin main and the peeled annotated tag all matched `2d1830bead80d0da4f82dac86496dd7fbe7963dd`. Local and remote `aledrix-tax-config-b2-est-restore-8-certified` tag objects matched `9c24f7d418a71f985e1024bd1c62f8f370700bda`. The three saved entry streams matched the certified SHA-256 values below. Both roadmaps had pre-existing future planning edits. Those edits, the unrelated untracked files and the spreadsheet lock were left intact.

- **Reused.** [G2C](TAX-CONFIG-B2-G2C-BOUNDED-NIIT-RESTORATION-AND-AUTHORITY-RECONCILIATION.md) and [G2D](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) supply T02's source predicates, original Brokerage references, frozen NIIT pricing, annual exclusions and numerical controls. T03 supplies the account, succession, withdrawal, conversion, Medicare and state estimate workers. EST-RESTORE-8 already carries the selected federal calculator through every trial.
- **Extended.** Estimator readiness and execution classify sources with `IndependentTaxProjection.niitScope` before pricing. Strict and bounded inputs pass their respective source checks, including ordinary schedules or applicable succession. Eligibility still requires T03 admission. The decision binds one federal calculator to the entire estimator run. No exception triggers a pricing retry under different authority. The capability observer and codec derive the same coverage from explicit plan inputs. No financial rule depends on raw Basic, Advanced or the global preference.
- **Settlement.** `AnnualStateTaxPolicy.Estimated` uses `BasicEstimatedTaxFundingCover` for each bracket candidate and final settlement. Actual taxable income from the allocated tax debit enters the next price. The existing solver reprices the final and one-cent-lower withdrawals. The funded federal result controls the Medicare retry. Each pass includes recognized NIIT once. Annual flags describe actual opening Brokerage exposure, taxable cash growth and retained growth. A bounded mixed succession year can legitimately have all three flags false.
- **History.** V4 already freezes the plan, reviewed estimator assumptions, government and NIIT rules. The stamp `INDEPENDENT_ESTIMATOR_NIIT_ON_V1` still identifies the selected pairing. Schema 21 already stores typed NIIT including optional exclusions, state categories, account occurrences, succession and transfers. The codec requires the expected receipt shape from the frozen inventory. Complete economic replay checks the actual flags, annual data and summaries. ON requires one receipt even at zero. OFF cannot supply one. Annual-only restoration is refused. The pinned T03 Single Life path remains in effect. V10 retains its explicit federal-only scope and beneficiary table. No new schema, authority, field, retained event or serialized meaning was necessary.
- **Reporting.** Results Summary previously assumed every bounded receipt meant state OFF. It now shows the estimator residence, first-year amount and limited scope with the exclusion tooltip. Frozen disclosures identify the scope and unmodeled sources. Yearly Details, ledger and PDF use existing selected-result evidence.
- **Missing outside this phase.** No new tax algorithm, cost basis, annual investment classification, pension qualification, generic conditional classification or succession policy was introduced. These 14 scenarios were refusals at entry. Earlier history beyond the referenced evidence is unknown.

## Reconciliation of the 14 transitions

Every ID below has prefix `I04-`. The test pairs each with the same suffix under I02 and I03. All 32 bounded annual rows match T02 on filing status, recognized NIIT and each exclusion flag. All 31 zero rows match the complete T03 financial rows, including payer debits and ending balances, after removing the three NIIT fields and comparing numbers by value. The positive case has a separate incremental tax check. All 45 prior strict primaries and their two aliases retain their exact evidence.

| Scenario suffix | Verified result |
| --- | --- |
| FL-positive | $5,760 taxable annuity, $300,000 MAGI, $218.88 NIIT. Brokerage funds both needs. |
| FL-positiveBelow | $5,760 MAGI, zero conversion and calculated zero NIIT. |
| MI-all18Owner | $72,000 death-year RMD, then $92,035.59. Four pretax rollovers after minima. |
| MI-all18Ben | Same death-year RMD, then $103,405.39. No pretax rollovers. |
| MI-singleBroker | Brokerage spending, unknown taxable gain, zero modeled MAGI. |
| MI-singleCashGrow | Opening Checking growth increases balances with zero recognized interest. |
| MI-singleRmdBroker | $18,867.92 RMD and $1,078.69 combined tax debit in 2027. |
| MI-singleRmdConvertBroker | $25,000 conversion, $43,867.92 AGI and $4,948.55 tax debit in 2027. |
| MI-couplePrimaryDiesBroker | Joint Brokerage followed by taxable IRA funding. $3,639.73 tax debit in 2029. |
| MI-singleSurplusGrowBroker | Brokerage and retained surplus growth disclosed in 2027. |
| MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner | $38,838.13 RMD and $25,000 conversion in 2037. |
| MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen | $52,853.09 RMD and $25,000 original-source conversion in 2037. |
| MI-singleBrokerGrow | Economic return, no invented taxable gain. Ending assets $582,793.01. |
| MI-product-BROKERAGE-PRIMARY | Isolated Brokerage pays expenses and Medicare. Ending assets $435,130.40. |

### Financial examples

The Florida positive T03 federal total is $49,468. Adding $218.88 NIIT increases tax funding by exactly $218.88 and reduces ending assets by that amount. T04's reviewed zero estimate gives the same $49,686.88 federal total and funding as T02. The state estimate remains present. The $14,400 gross annuity and $16,239.20 Brokerage spending debit cover $20,000 ordinary expenses and $10,639.20 Medicare. Opening $1,100,000 plus $55,000 growth less both debits leaves $1,089,073.92.

| 2030 Michigan positive control, 4.25% | Taxable first | Tax deferred first |
| --- | ---: | ---: |
| Conversion | $294,240 | $294,240 |
| Funded MAGI | $300,000 | $419,326.66 |
| NIIT included in federal | $218.88 | $218.88 |
| Federal total | $49,686.88 | $78,325.2784 |
| State estimate | $12,750 | $17,821.38 |
| Medicare | $10,639.20 | $17,580 |
| Tax withdrawal | $62,436.88 | $96,146.66 |

Brokerage debits leave gains unknown. Pretax debits raise MAGI, ordinary federal tax, the estimate and premiums. The adjacent $96,146.65 debit reduces federal liability by $0.0024 and leaves state rounding unchanged. It cannot cover $96,146.6560. Funding $96,146.66 covers $96,146.6584 with $0.0016 retained. With Brokerage funding, $62,436.87 leaves a full cent unpaid. At exactly $250,000 joint MAGI the receipt is zero. Targets near $250,001 and $252,200 produce $0.04 and $83.60. Fixed conversions reproduce funded bracket-fill results.

State-dependent differences are expected even at zero NIIT. For singleRmdBroker the $276.792 federal liability plus $801.89 estimate requires rounding up to $1,078.69 with $0.008 retained. In couplePrimaryDiesBroker the 2029 taxable draw increases AGI from about $34,084.09 under T02 to $35,813.73. Federal tax rises from about $1,910.09 to $2,117.6476 alongside $1,522.08 estimated state tax. In all18Owner the RMD covers taxes. The $3,060 and $3,911.51 estimates reduce retained assets by $6,971.51 through 2041 without another withdrawal. The native mixed samples use 5% for continuity with EST-RESTORE-7, while the register uses 4.25%.

## Scope and remaining limits

- All 18 executable products ran under both withdrawal orders with primary, spouse and applicable joint ownership. The mixed tests cross both death directions and both traditional elections. They check original and successor payers, RMD timing, employer and Roth transfers, eligible Owner access, fixed and targeted conversions, beneficiary exclusion and cash conservation. Actual employer restrictions and early-distribution penalties remain outside the owner-access assumption. The model does not establish legal access or penalty treatment.
- The **44 unchanged refusals** group by first diagnostic. Twenty lack pension qualification, including survivor receipts. Eight lack taxable conditional classification. Seven combine conditional income with exposed succession. Six require a supported versioned schedule. One each needs supported cohorts, an inheritance election or classification of retained-only growth. Multiple restrictions can coexist. A qualifying V1 annuity remains distinct from contract-only V2. T03 continues to support its existing pension and conditional cases.
- Unknown Brokerage income and gains, unclassified taxable cash growth and retained growth remain outside modeled taxable income, state categories, MAGI and NIIT. Economic balances still change. A strict run with only later retained growth must refuse. BASIS and INVEST-INCOME remain future dependencies. Standalone inherited payouts require INHERITED-IRA. Additional qualification or succession work needs separate scope and authorization. No previously successful scenario was excluded.
- Only deterministic explicit ESTIMATOR / NIIT ON changed. State OFF, estimator OFF, detailed combinations and legacy routes retain their prior comparisons. The independent policy editor and integrated Social Security and Monte Carlo analyzers have separate roadmap phases. No analyzer admission, persistence or optimization changed. These tests do not establish analyzer support or all possible cross-products.

## Permanent comparison and fingerprints

One permanent run passed. The 3,051 primary requests yielded 1,724 calculations and 1,327 expected refusals. With 12 supplements there were 1,734 calculations and 1,329 refusals across 3,063 distinct scenarios. Adding 32 aliases gives 1,764 calculations and 1,331 refusals in 3,095 attempts. No execution errors. All three files changed on exactly the 14 listed IDs. All 3,081 other lines in each file were unchanged.

| SHA-256 | Reconstructed EST-RESTORE-8 | EST-RESTORE-9 |
| --- | --- | --- |
| Financial | `4baa1691bf598218517dd9a8d6954ccf628bc1cb690d3e077f5847bb0116f474` | `65ad9229fc796f596c58776d1a0a70e9cb7709b2eb38977b6f29d49a51713f72` |
| Policy | `171f32f75445f073520e2fab1fa89cb7728556366c152b83157a110798111c6a` | `b2b11c5a5f07080b218d54d5c9cbb07ae93f2d3f15c553f8af5899e8ccc503d2` |
| Capability | `c476cccfd164b9c401fa7abaf36f426d34f83a6dfe40bba48f1b02e4d93553f3` | `62a7768b2cba08f958b1e41939e5393c716a9422b0630b4770345d7966768022` |

The reversal restores the 13 exact Brokerage diagnostics and one cash-growth diagnostic. All three EST-RESTORE-8 files matched the entry copies byte for byte. The permanent test also passed all earlier protected reconstructions through the estimator checkpoints, G2B/G2A, Medicare, G1H-3, B2-E, B2-D and B1. The original register, financial rules, dependencies and build settings are unchanged.

## Verification

**729 distinct focused JUnit invocations passed**, plus the permanent comparison. The final 629-case regression includes the four bounded desktop PDF cases, 29 succession tests and the retained-growth recovery case. Add 65 strict and bounded domain cases, 27 other estimator desktop cases and eight strict and T03 history/PDF controls. Repeated runs and a temporary focused 14-ID probe are excluded. No remaining failures or skips in these selections.

The initial domain selector was `StrictEstimatorTest,EstimatorSuccessionTest`. The history run used `EstimatorSuccessionTest#combinedProductsAndOriginalPriority,EstimatorDesktopTest,ProjectionPdfExportTest#boundedEstimatorHistoryAndResultsPdf+strictEstimatorHistoryAndResultsPdf+estimatorSuccessionHistoryAndResultsPdf`. The 93-case focused run included StrictEstimatorTest, EstimatorDesktopTest and the one temporary probe. The 629-case run used the related classes below plus the new retained-growth recovery case and bounded PDF cases. The commands below reproduce the final non-overlapping selections.

The first mixed comparison tested reference equality of independently instantiated successor authorizations. The corrected assertion compares the existing financial facts, including authorized treatments, plus destinations. The initial six bounded desktop cases found the incorrect state OFF label. After the display fix all combinations passed. The temporary probe used the controller and capability observer for just the 14 candidates and combined their results with the verified entry files to predict the three live pins. It checked the T02/T03 intersection and historical reversal before removal. The full comparison independently produced the predicted hashes.

Production paths exercised Save, Save As, Close/Open, Baseline and both saved Swap directions. The tests compare selected IDs, annual data, frozen replay, ledger and both Results PDF commands. The codec rejects missing or injected scope and changes to each annual exclusion flag, including later retained growth. Absent, Basic and Advanced raw values crossed with both preference states preserve the explicit calculation.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'StrictEstimatorTest,EstimatorDesktopTest,ProjectionPdfExportTest#strictEstimatorHistoryAndResultsPdf+estimatorSuccessionHistoryAndResultsPdf+boundedEstimatorHistoryAndResultsPdf'
$related = 'BoundedNiitHistoryTest,EstimatorSuccessionTest,BoundedNiitProjectionTest,BoundedNiitSourceTest,MixedFederalRestorationTest,BasicEstimatedTaxFundingCoverTest,BasicEstimatedReplayContractTest,MedicareSettlementTest,EstimatorRothTest,EstimatorAccountsTest,EstimatorConditionalTest,MedicareSettlementHistoryTest,RothConversionBracketFillCalculatorTest,NetInvestmentIncomeTaxCalculatorTest,IndependentTaxPolicyPersistenceTest,FederalRothAuthoringTest,FederalSuccessionCapabilityTest,TaxableCashSurvivorshipTest,IndependentTaxProjectionTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,EstimatorRestorationTest'
& $maven $repo "-Dtest=$focused,$related" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

To regenerate the five synthetic Windows samples alone, use `& $maven $repo '-Dtest=ProjectionPdfExportTest#boundedEstimatorHistoryAndResultsPdf,EstimatorDesktopTest#retainedGrowthCannotTriggerABoundedRetry' test`. The samples are in `target\est-restore-9`.

**Regression decision.** Reused G2D and EST-RESTORE-8 evidence for untouched formulas, resources, legacy routes, detailed pricing and shared workers at the verified entry commit. This change selects existing pricing, checks receipt scope and corrects reporting. It changes no shared formula, authority or serialized meaning. Focused and compatibility checks cover the changed paths. The full bounded suite remains deferred to EST-RESTORE-10. The 35 inherited skips and two excluded StateTaxPerformanceAuditTest failures documented in G2D were neither rerun nor cleared.

## Independent NIIT selector R1

**28 December 2026 · Certified with EST-RESTORE-9.** See the [native guide](TAX-CONFIG-B2-EST-RESTORE-9-NATIVE-WINDOWS-ACCEPTANCE.md). The earlier sections and original file list record EST-RESTORE-9.

Planning Mode & State Taxes reads Federal NIIT from the saved independent policy. The selector is available for State Taxes OFF (T01 ↔ T02) and State Tax Estimator (T03 ↔ T04). Detailed State Calculations (T05/T06) stays read-only for NIIT. Legacy plans retain explicit opt-in and their existing mode behavior. The application preference controls legacy plans separately. No new state method selection or B3 migration is included.

Only Apply Configuration submits pending NIIT through shared Assumptions validation. File Save reloads the accepted choice and Cancel discards edits. A changed policy keeps its version and state method and uses the existing configuration change callback to mark the plan modified and invalidate readiness without running a projection. Results requires explicit recalculation. A refusal retains the selected policy and earlier evidence. A calculated zero, limited scope and unmodeled NIIT retain distinct result disclosures. Reference guidance changes only at display time.

### R1 evidence and limits

The JavaFX tests exercise the editor, actual File Save handler, controller Save As, new plan/open, both History Swap directions and Results. Scenarios include a strict $218.88 state-off calculation, bounded $218.88 estimator calculation, single-person calculated zero and married generic pension refusal. Checks include cancellation, reversal before Apply, repeated switches, raw mode, global preference, reviewed inputs, residence and retained Current/Baseline identities. Two calculation fixtures needed mortality categories for Household validation during Save. The fixtures now supply those fields. A legacy accessibility test caught missing conversion guidance, which was restored.

R1 adds no financial service. It reuses independent policy persistence, controlled projection admission, snapshot reporting and history. The preceding EST-RESTORE-9 evidence covers both death directions, primary, spouse and joint holdings, all 18 products, ordinary and survivor RMDs, owner and beneficiary succession, Roth succession and conversions, conditional and survivor income, Brokerage and cash funding. Those paths, source classification, rates, rules, schemas and PDF authorities are unchanged. The focused UI cases do not retest every financial combination. Analyzer association tests exercise existing retention mechanisms separately. No new analyzer execution support or full regression is claimed.

### R1 verification

57 distinct focused cases passed with no outstanding failures or skips. IntelliJ Maven used the repository-local cache. The counts exclude retries.

| JUnit selection | Passed |
| --- | ---: |
| PlanningModeViewTest | 9 |
| EstimatorDesktopTest including independentNiitSelection | 32 |
| EstimatorHistoryRepairTest | 5 |
| BasicStateTaxEstimatorPaneTest | 2 |
| MonteCarloProjectionAssociationTest | 8 |
| Phase12EAssociationTest#recalculationAndBaselineClearingRetainOriginalPinsAndOriginalProjectionComponents | 1 |

One permanent `TaxCompatibilityTest` passed. Each output contained 3,095 lines. The SHA-256 values before and after R1 matched the EST-RESTORE-9 pins exactly.

| Stream | R1 SHA-256 |
| --- | --- |
| Financial | `65ad9229fc796f596c58776d1a0a70e9cb7709b2eb38977b6f29d49a51713f72` |
| Policy | `b2b11c5a5f07080b218d54d5c9cbb07ae93f2d3f15c553f8af5899e8ccc503d2` |
| Capability | `62a7768b2cba08f958b1e41939e5393c716a9422b0630b4770345d7966768022` |

Consolidated regression remains deferred to EST-RESTORE-10.

### R1 files

- Under `src/main/java/com/daviddunn/retirementplanner/ui/` the changes are `MainWindow.java`, `views/PlanningModeView.java`, `views/AssumptionsView.java` and `views/BasicStateTaxEstimatorPane.java`.
- Under `src/test/java/com/daviddunn/retirementplanner/ui/` the changes are `controller/EstimatorDesktopTest.java` and `views/PlanningModeViewTest.java`.
- Under `docs/` the changes are `Roadmap.md`, `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`, `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`, `TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md` and `TAX-CONFIG-B2-EST-RESTORE-9-NATIVE-WINDOWS-ACCEPTANCE.md`.

## Changed files

Under `src/main/java/com/daviddunn/retirementplanner/`

- `app/projection/CompleteProjectionSnapshot.java`
- `app/projection/FinancialCapabilityResolution.java`
- `domain/projection/FederalRetirementCapability.java`
- `domain/projection/IndependentTaxProjection.java`
- `domain/projection/ProjectionEngine.java`
- `domain/tax/BasicEstimatedStateTaxSettlement.java`
- `persistence/AnalysisSnapshotCodec.java`
- `ui/views/ResultsSummaryView.java`

Under `src/test/java/com/daviddunn/retirementplanner/`

- `domain/projection/EstimatorSuccessionTest.java`
- `domain/projection/StrictEstimatorTest.java`
- `persistence/BoundedNiitHistoryTest.java`
- `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/ApprovedAdmissions.java`
- `ui/controller/CapabilityComparison.java`
- `ui/controller/EstimatorDesktopTest.java`
- `ui/controller/TaxCompatibilityTest.java`

Under `docs/`

- `ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `Roadmap.md`
- `TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md`
- `TAX-CONFIG-B2-EST-RESTORE-9-NATIVE-WINDOWS-ACCEPTANCE.md`
- `TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`
- `TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`
