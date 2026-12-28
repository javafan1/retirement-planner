# PENSION-NIIT-RESTORE

**28 December 2026. Certified for independent T02 and T04.** Independent T02 and T04 each gained all 20 authorized primary calculations. Every prior calculation and unrelated refusal matched R1. The owner confirmed all four native Windows checks passed. Certification reuses the 437 passing focused tests, 3,095 permanent comparison attempts, 40 approved transitions and three reconstructed R1 fingerprints below. No tests were rerun for this checkpoint. EST-RESTORE-10 is ready for owner direction and has not started.

## Native Windows acceptance

Use disposable copies of the four synthetic JSON plans in `target\pension-niit\samples`. Open each and select **Results → Recalculate Projection**. Leave the legacy application preference unchanged. Check the selected result, Yearly Details, ledger, View PDF and Save PDF. The frozen NIIT ON result should say

> Ordinary pension and survivor payments are modeled as taxable income in MAGI and excluded from investment income. Pension qualification has not been verified.

- [x] **Primary dies.** In `I02null-MI-couplePrimaryDiesPensionSurv.json` check State OFF. Pension falls from $36,000 to $18,000 paid to the spouse in 2027. Expect MAGI $31,684.40, Medicare $2,434.80 and calculated NIIT $0.
- [x] **Spouse dies.** In `I04adv-MI-coupleSpouseDiesBothPensionSurv.json` check ESTIMATOR. The primary keeps $36,000 and receives $18,000 survivor income in 2027. Expect MAGI $54,000, federal tax $2,180, state estimate $2,295 and calculated NIIT $0.
- [x] **Positive NIIT and history.** In both `I02bas-FL-positivePension.json` and `I04-FL-positivePension.json` expect limited scope, 2030 MAGI $336,000, federal $58,326.88 including NIIT $218.88, state $0, Medicare $10,639.20 and Brokerage tax funding $38,566.08. Use Save As and Save Current as Baseline. In Planning Mode & State Taxes switch Federal NIIT OFF, Apply Configuration, recalculate, Save, close and reopen. Expect $58,108 federal, $38,347.20 funding and no pension qualification notice. Swap twice, saving and reopening each time. Check ON then OFF, selected IDs and both PDF actions.
- [x] **Refusal.** On a fresh Michigan copy with NIIT ON, edit a pension's Original Retirement Income Source to Private Contract or Other / Special and recalculate. The refusal should name the pension, preserve ON and keep the previous accepted result. Restore Unknown and recalculate to recover.

## Scope and implementation

The [certified EST-RESTORE-9/R1 entry](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md) records all eight native checks accepted. HEAD, main, origin/main, live main and the peeled local and remote tag `aledrix-tax-config-b2-est-restore-9-certified` matched `146c08af9e74810c963f6515dfd2a2b732c443df`. Both annotated tag objects matched `6e778912c78724e2f348ce8a0e4409d4d548231a`. Reused the [completed audit](PENSION-NIIT-RESTORE-A.md), original register and three verified entry streams. The certified 729 and 57 focused selections overlap and are excluded from new counts.

The missing piece was source classification. `PensionNiitPolicy` admits ordinary employer and unknown-origin pensions for explicit State OFF or ESTIMATOR with NIIT ON. The existing source guard serves capability, strict succession, bounded selection and final validation. Unsupported origins refuse even when inactive. Private and special arrangements get pension-specific guidance. No new inputs, qualification inference, fallback calculation or change to legacy or detailed state routes.

The household calculator still selects the payment once for cash and ordinary taxable income. Annual pricing binds those immutable receipts to the existing federal worker used by bracket trials, funding, Medicare retries, final settlement and replay. Each trial must match the taxable total and complete receipt set, including recipient, original owner, year, origin and survivor terms. Duplicate, missing and unallocated evidence fails. Only recognized investment income enters the existing NIIT formula. No change to Social Security, tax, RMD, conversion, estimator or Medicare formulas.

## Exact primary transitions

Each suffix below follows **both** `I02` and `I04`, including the separate ON preference control. No alias or supplement changed.

| Route | R1 | Now | Strict positive / zero | Bounded positive / zero | Refused |
| --- | ---: | ---: | ---: | ---: | ---: |
| T02 | 59/103 | 79/103 | 1 / 60 | 2 / 16 | 24 |
| T04 | 59/103 | 79/103 | 1 / 60 | 2 / 16 | 24 |

```text
Strict (+16)                                Bounded (+4)
-MI-singlePension                           -FL-positivePension
ON-MI-singlePension                         -MI-singleRetainGrow
-MI-singlePensionClass                      -MI-couplePrimaryDiesFullNoBenefitSchedOwner
-MI-singlePensionSS                         -MI-coupleSpouseDiesFullNoBenefitSchedBen
-MI-singleMultiPension
-MI-singleRmdPension
-MI-singleRmdPensionConvert
-MI-singleRmdPensionSS
-MI-couplePension
-MI-coupleSpouseOnlyPension
-MI-coupleBothPension
-MI-couplePrimaryDiesPension
-MI-couplePrimaryDiesPensionSurv
-MI-coupleSpouseDiesBothPensionSurv
-MI-couplePrimaryDiesNoExposurePension
-MI-couplePrimaryDiesNoExposurePensionSurv
```

**Five overlapping restrictions per route** retain the `-MI-couple` prefix. `PrimaryDiesFullOwner`, `SpouseDiesFullBen`, `PrimaryDiesFullSchedOwner` and `SpouseDiesFullSchedBen` combine taxable conditional income with succession. The first two also lack supported scheduling. `PrimaryDiesFullNoBenefitOwner` lacks the required conversion schedule. Across all 24 refusals the first applicable underlying limits are eight taxable conditional sources, seven conditional succession combinations, six unsupported schedules, one cohort, one missing election and one unclassified retained-growth case. T02 keeps its existing combined succession diagnostic. The 44 L03, 164 L04 and 26 T06 primary pension refusals remain. No previously successful profile was excluded.

## Evidence and limits

- **Annual comparisons.** Each route adds 53 years, 42 strict and 11 bounded. The 52 calculated-zero years per route match the complete T01 or T03 rows numerically after removing NIIT fields. Both routes agree on yearly filing status, tax and exclusion flags. The positive year adds exactly $218.88 to federal tax, funding and withdrawals and reduces closing assets by $218.88. A $36,000 pension contributes to MAGI while only $5,760 of the annuity enters NII.
- **Boundaries.** A single $240,000 pension produces zero NIIT. Holding the annuity and conversion fixed, joint MAGI $249,988 / $250,000 / $250,012 produces $0 / $0 / $0.46. Strict and bounded funded targets reproduce fixed conversions and Medicare settlement. T04 $36,000 pension plus $18,863.20 RMD and $25,000 conversion gives $79,863.20 MAGI. The SS fixture pays $19,440 gross and $16,524 taxable. Tests cover both deaths, multiple pensions, primary, spouse and joint holdings, all 18 executable products, cash and Brokerage, both Traditional elections, Roth succession, raw Basic/Advanced/absent and both preferences. Mixed death-year RMD is $72,000, followed by $92,035.59 Owner or $103,405.39 Beneficiary.
- **Replay.** T02 reuses V4 and V10 with annual 16 and expanded-product 20. T04 uses V4 with annual 21. The frozen independent policy and original pension inputs identify the assumption, including inactive pensions. Complete replay recovers origin from the plan and compares annual evidence. The annual row alone does not certify origin or qualification. The codec rejected changed recipient, original owner, year, taxable amount, missing facts and duplicates. Four automated desktop cases exercised Save, Save As, close/open, Current/Baseline, both saved Swaps, replay, Results, ledger and both PDF actions. R1 retains its refusal test using an unsupported arrangement alongside ordinary success.
- **Limits.** This modeling assumption has no verified qualification status. PENSION-QUALIFICATION is in the low-priority deferred backlog with no scheduled phase. Analyzer restoration, PRE-BASIS, BASIS and INVEST-INCOME can proceed without explicit pension qualification. Keep the disclosed assumption until the owner explicitly revisits it. T06 integration awaits STATE-RESTORE. Investment gains without basis, special pension arrangements and actual employer access restrictions or early-distribution penalties remain outside this work. Modeled owner access does not establish legal access or penalty-free withdrawal. Analyzer association controls passed. No analyzer execution expansion or exhaustive cross-product certification is claimed. No new schema, migration, dependency or rule resource. Consolidated regression stays deferred to EST-RESTORE-10 under the incremental policy.

## Verification

**437 distinct focused JUnit cases passed** (170 plus 271 with four repeated PDF cases). No outstanding failures or skips. Initial new assertions used the wrong gross SS fixture and assumed exact federal convergence. Corrected them against the existing SS amounts and one-cent solver contract. Updated synthetic mortality fields for native Save. A 40-ID probe predicted the live hashes. The first permanent run matched them and R1 but applied the pension reversal again at EST-RESTORE-7. Restricting reversal to the specific transition fixed the test harness. The final run passed all earlier checkpoints through B1. No financial behavior changed for these test corrections.

| Permanent comparison | Calculated | Expected refusal | Errors |
| --- | ---: | ---: | ---: |
| 3,051 primaries | 1,764 | 1,287 | 0 |
| 3,063 distinct including 12 supplements | 1,774 | 1,289 | 0 |
| 3,095 attempts including 32 aliases | 1,804 | 1,291 | 0 |

Exactly the 40 approved rows changed in each stream. The other 3,055 lines matched. All three R1 reconstructions matched the saved entry files byte for byte.

| SHA-256 | Reconstructed R1 | Current |
| --- | --- | --- |
| Financial | `65ad9229fc796f596c58776d1a0a70e9cb7709b2eb38977b6f29d49a51713f72` | `607c44943d848ef652a3e246501c56fdc42fb88e3c9a2419ef64428b13d2ef34` |
| Policy | `b2b11c5a5f07080b218d54d5c9cbb07ae93f2d3f15c553f8af5899e8ccc503d2` | `c810d6958e9533ce0a83f2df77b22ef0629ff7192d7bb5791ea3b2378ac76813` |
| Capability | `62a7768b2cba08f958b1e41939e5393c716a9422b0630b4770345d7966768022` | `82ec338c99184d6c1f871f151cef15f154711685c770913c57c3eb088ddaeb37` |

<details>
<summary>Exact test selections and changed files</summary>

IntelliJ bundled Maven with Java 25 and the project cache. Reproduce the final selections without overlap. The PDF selector alone regenerates the four samples. Initial debugging used the same focused classes and methods.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
$focused = 'PensionNiitTest,PensionNiitPolicyTest,StrictEstimatorTest,IndependentTaxProjectionTest,IndependentTaxPolicyPersistenceTest,EstimatorDesktopTest#independentNiitSelection'
$pdf = 'ProjectionPdfExportTest#pensionNiitHistoryAndResultsPdf'
$related = 'BoundedNiitHistoryTest,BoundedNiitSourceTest,BoundedNiitProjectionTest,TaxPolicyResolutionTest,FinancialCapabilityResolutionTest,RunNiitPricingTest,NetInvestmentIncomeTaxCalculatorTest,MedicareSettlementTest,MedicareSettlementHistoryTest,NonqualifiedAnnuityDialogTest,NonqualifiedAnnuityFinancialTest,PensionCashTaxConsistencyTest,PensionProjectionReportingTest,PensionSourceOriginTest,PensionClassificationTest,CalculationModeFinancialTest,LiveFederalCapabilityTest,BasicEstimatedTaxFundingCoverTest,RothConversionBracketFillCalculatorTest,MonteCarloProjectionAssociationTest,Phase12EAssociationTest#recalculationAndBaselineClearingRetainOriginalPinsAndOriginalProjectionComponents'
& $maven $repo "-Dtest=$focused,$pdf,$related" test
& $maven $repo '-Dtest=TaxCompatibilityTest' test
```

Java paths under `src/main/java/com/daviddunn/retirementplanner/`

- `app/projection/CompleteProjectionSnapshot.java`
- `domain/benefit/NonqualifiedAnnuityAdmission.java`
- `domain/projection/{FederalRetirementIntegration,ProjectionEngine}.java`
- `domain/tax/{FederalTaxCalculator,NetInvestmentIncomeTaxCalculator,NiitUnsupportedInputException,PensionNiitPolicy,TaxFundingCalculator}.java`
- `ui/dialogs/NonqualifiedAnnuityDialog.java`

Java paths under `src/test/java/com/daviddunn/retirementplanner/`

- `domain/projection/{IndependentTaxProjectionTest,PensionNiitTest,StrictEstimatorTest}.java`
- `domain/tax/PensionNiitPolicyTest.java`
- `persistence/BoundedNiitHistoryTest.java`
- `ui/charts/ProjectionPdfExportTest.java`
- `ui/controller/{ApprovedAdmissions,CapabilityComparison,EstimatorDesktopTest,IndependentTaxPolicyPersistenceTest,TaxCompatibilityTest}.java`

Other files

- `TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv` (C04–C06 disposition only)
- `docs/TAX-CONFIG-B2-G1G-FEDERAL-CAPABILITY-MATRIX.csv`
- `docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md`
- `docs/Roadmap.md`
- `docs/TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md`
- `docs/PENSION-NIIT-RESTORE-A.md` (owner decision)
- `docs/PENSION-NIIT-RESTORE.md`

</details>
