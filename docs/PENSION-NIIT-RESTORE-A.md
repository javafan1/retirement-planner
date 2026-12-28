# PENSION-NIIT-RESTORE-A · Legacy pension treatment audit

28 December 2026 · Audit only · Owner decision pending

**Legacy Advanced refuses ordinary and survivor pensions when modeling NIIT.** I found no certified calculation that included a generic pension in MAGI while excluding it from net investment income (NII). Preserving verified behavior means retaining that refusal. The alternative below would introduce a temporary independent modeling assumption and requires explicit approval.

## 1. Verified execution and evidence

Source references below are relative to [production Java](../src/main/java/com/daviddunn/retirementplanner) and [JUnit](../src/test/java/com/daviddunn/retirementplanner).

- `FinancialCalculationPolicy:13–21,35–40` selects NIIT for explicit Advanced. Missing mode defaults to Basic without a modeled annuity. Annual legacy pricing consults mode evidence or the annuity fallback. A state pension calculation, a Basic result or an absent NIIT receipt cannot establish an Advanced exclusion.
- Both pension guards date to `8c0ba00` (23D/23E). The plan guard remains in certified R4E `a7a9c80`, G2C `eaeefb1` and EST-RESTORE-8 `2d1830b`. See `CalculationModeFinancialTest:99–115`, `LiveFederalCapabilityTest:182–186` and `IndependentTaxProjectionTest:536–546`. The first test calculates $11,760 AGI in Basic and refuses Advanced. The last refuses pension-only NIIT and calculates $12,000 AGI with Michigan NIIT OFF.
- `HouseholdPensionIncomeCalculator:17–65` and `Pension:138–190` select the living owner's payment or the living spouse's survivor benefit using the existing calendar and COLA. `IncomeSourceAttribution:469–493` records recipient, original owner, year, origin and classification. The entire modeled payment is taxable. `ProjectionEngine:2019–2029,2185–2203,2703–2719` uses the same total once for cash and supplies the receipts for tax.
- `TaxIncomeCalculator:149–211`, `TaxIncomeAttribution:17–54`, `TaxIncome:108–116` and `SocialSecurityTaxCalculator:52` put pensions into ordinary income before taxable Social Security. `FederalTaxCalculator:75–85,117–126` adds taxable benefits to AGI and supplies AGI as modeled NIIT MAGI. Pension cash can reduce withdrawals while taxable pension income can increase taxable benefits and reduce bracket room. `RothConversionBracketFillCalculator:452,513` and `TaxFundingCalculator:598–705` carry the total through trials and final pricing. `MedicarePremiumCalculator:51–57` uses funded AGI for IRMAA, with retries at `ProjectionEngine:2405–2415`.

These interactions are observable on admitted **NIIT OFF** plans. In T03 `MI-couplePrimaryDiesPensionSurv`, income falls from $36,000 to $18,000 in 2027 and funded AGI/MAGI is $34,069.7360. In `MI-singleRmdPensionConvert`, $36,000 pension plus $18,863.20 RMD and $25,000 conversion gives $79,863.20 AGI. Neither observation establishes pension treatment inside NIIT.

## 2. Why NIIT refuses

`ProjectionEngine:95–105,1673–1676` and `ConditionalBenefitAdmission:51` reach `NonqualifiedAnnuityAdmission:32–65`. The NIIT guard scans **all configured Pension objects**, even future, inactive, employer-classified or survivor-only inputs, independently of actual annuity presence. Bounded scope relaxes other source checks only. Even bypassing admission, `NetInvestmentIncomeTaxCalculator:26–74` rejects both nonzero pension totals and positive PENSION rows. There is no computed pension NII amount, including zero.

Separately modeled NONQUALIFIED_ANNUITY receipts supply their taxable portion to ordinary income and NII. Basis recovery stays excluded. The existing worker prices taxable annuities plus supported interest against positive MAGI excess. `NonqualifiedAnnuityFinancialTest:65–76` verifies $218.88 NIIT at $300,000 MAGI with a $294,240 Roth conversion. Preserve all contract, basis and investment-source rules.

## 3. Conditional implementation proposal

If approved, bind one explicit pension assumption to deterministic independent T02/T04 execution and replay. Default all other callers to current refusal. Share the decision across capability checks, strict succession, bounded selection, final validation and federal pricing. Reuse `IndependentTaxProjection.niitScope`, `FederalRetirementCapability`, `TaxFundingCalculator` and the estimator's shared federal pricing in `ProjectionEngine:559–571`. Keep T06 disabled for this assumption pending separate detailed-state review.

Allow ordinary employer and owner-approved unknown-origin pensions and their survivor payments. Reject individually purchased and other/special arrangements recorded as Pension. Existing origin and DB/DC fields do not prove qualification. Reconcile attributed taxable receipts exactly to the pension total, including recipient, original owner and year. Reject unallocated remainders and mismatches. Preserve duplicate safeguards and test multiple legitimate pensions. Keep pension income in MAGI and outside NII. It can increase NIIT on genuine investment income. Never switch NIIT off or retry under a different scope after failure.

## 4. Permanent admission candidates

Joined the existing R1 capability and financial streams by primary register ID using `facts.sources` containing `/Pension/`, including IDs without “Pension” in their names. No alias or supplement counted. Current legacy L03 has 44 pension refusals (37 direct), L04 has 164 (147 direct). Neither calculated any. T06 has 26 refusals (15 direct), all outside this proposal.

| Primary requests | T02 | T04 |
| --- | ---: | ---: |
| Present calculated / refused | 59 / 44 | 59 / 44 |
| Pension present, all refused | 25 | 25 |
| Direct pension message | 15 | 20 |
| Additional plausible candidates behind succession message | 5 | 0 |
| Overlapping restrictions to retain | 5 | 5 |
| Maximum projected calculated / refused if all candidates pass | 79 / 24 | 79 / 24 |

The same 20 profiles per route have successful T01 and T03 counterparts. **Up to 40 transitions are candidates, not approved admissions.** Expect 16 strict and four bounded per route. The latter are `FL-positivePension` (real annuity and Brokerage), `MI-singleRetainGrow` (opening cash with return) and the two scheduled FullNoBenefit cases below. Scope must be recomputed before execution because today's pension refusal can suppress bounded selection (`IndependentTaxProjection:55–94`).

- The five additional T02 candidates are Michigan `couplePrimaryDiesPension`, `couplePrimaryDiesPensionSurv`, `coupleSpouseDiesBothPensionSurv`, `couplePrimaryDiesFullNoBenefitSchedOwner` and `coupleSpouseDiesFullNoBenefitSchedBen`. `FederalRetirementIntegration:40–68` converts failed source checks into a generic unavailable-profile message. T04 reaches the pension check directly.
- Keep both death directions of FullOwner/FullBen and FullSchedOwner/FullSchedBen refused for taxable conditional income with succession. The unscheduled pair also lacks supported scheduling. Keep `couplePrimaryDiesFullNoBenefitOwner` refused for its conversion schedule (`FederalRetirementIntegration:211–233`). Preserve all other product, inheritance, RMD, funding, review, residence and unclassified-growth restrictions. Verify actual worker outcomes before changing any expectations.

## 5. Frozen evidence and verification

Existing T02 V4/V10 federal authorities (annual schemas 16/20 as applicable) and T04 V4/schema 21 already carry inputs, pension facts, NIIT rules, scope and annual receipts. See `CompleteProjectionSnapshot` frozen independent inputs and capture checks, `RetainedProjectionSnapshot:1135–1167,1254–1286` and `BasicEstimatedStateTaxSettlement:55–66`. No new amount or plan field appears necessary. Existing receipts lack a separate assumption flag. Bind disclosure to frozen policy plus pension inputs, including inactive years. Prove deterministic replay and distinguish the assumption from future verified qualification. If that cannot be guaranteed, request a versioned authority before implementation.

Test both death directions, single and married, multiple pensions, strict and bounded positive/zero NIIT, threshold crossings, SS, RMD, fixed/bracket-fill, tax draws and Medicare retries. Include Basic/Advanced/absent raw modes, both preferences, specialist accounts, joint funding, Owner/Beneficiary and Roth succession. Preserve legacy and T06 refusals. Check production Save, Save As, Close/Open, replay, both Swaps, analyzer associations and selected Results/View PDF/Save PDF. Review R1's generic pension refusal fixture explicitly. Require per-ID approval and exact reconstruction of all three R1 fingerprints before accepting transitions.

Reused [EST-RESTORE-9/R1 evidence](TAX-CONFIG-B2-EST-RESTORE-9-BOUNDED-NIIT.md#r1-verification). All three existing file hashes match. No new Maven run, financial baseline generation or counterfactual execution was needed for this audit.

## 6. Decisions for the owner

1. Preserve the verified refusal, or authorize the new temporary assumption for T02/T04, explicitly deciding whether unknown-origin pensions are included. Most candidates require that choice.
2. Approve the candidate scope and disclosure. Suggested wording is “Ordinary pension and survivor payments are modeled as taxable income in MAGI and excluded from investment income. Pension qualification has not been verified.” For unsupported origins, identify the affected pension and explain that its arrangement lacks supported NIIT treatment. Avoid the current unconditional “annuity-enabled” prefix and misleading mode advice. Preserve actionable conditional-income and schedule errors.
3. Complete owner acceptance and certification of EST-RESTORE-9/R1 first. If approved, schedule PENSION-NIIT-RESTORE before EST-RESTORE-10. No implementation or certification is authorized by this audit.

**Subsequent owner decision (28 December 2026).** [PENSION-NIIT-RESTORE](PENSION-NIIT-RESTORE.md) is certified for T02 and T04, including unknown-origin pensions. PENSION-QUALIFICATION is in the low-priority deferred backlog with no scheduled phase. Analyzer restoration, PRE-BASIS, BASIS and INVEST-INCOME can proceed without explicit pension qualification. Keep the disclosed assumption until the owner explicitly revisits it. T06 pension integration remains in STATE-RESTORE.
