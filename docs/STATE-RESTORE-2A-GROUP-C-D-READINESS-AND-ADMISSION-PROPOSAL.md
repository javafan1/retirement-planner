# STATE-RESTORE-2A — Group C-D readiness and admission proposal

**Recommendation — Approve C7–C9 as one financial restoration scope, delivered through two implementation checkpoints.** The existing financial workers are reusable. Historical representation of original Roth IRA succession is the principal unresolved dependency.

## 1. Entry verification — PASS

| Verification | Result |
|---|---|
| Group C-C certification | Certified, 30 December 2026 |
| Focused automated verification | 110/110 passed |
| Owner-confirmed Windows acceptance | 7/7 passed |
| Local HEAD and live remote `main` | `9d39534b6d1c53e872c6dbfa1cdf8ca59a2d301a` |
| Annotated certification tag | `aledrix-state-restore-2a-group-c-c-certified` |
| Financial, policy and capability hashes | All three matched |
| Permanent baseline | 3,095 attempts, 1,841 calculations, 1,254 expected refusals |
| T05 / T06 | 95/123 and 27/123 |

The existing 41 modified and untracked owner files remain outside this investigation. The index is empty.

Evidence comes from the [C-C certification report](STATE-RESTORE-2A-GROUP-C-C-IMPLEMENTATION-REPORT.md), [owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md) and the retained permanent comparison outputs.

## 2. Exact permanent candidates

All ten candidates have calculated T01 and T03 counterparts. I verified matching financial inputs across all 30 register records, including ownership, mortality, elections, accounts, income, conversion configuration and projection dates.

T01 uses **V4/16** and T03 uses **V4/21** throughout. Each prerequisite ID is obtained by replacing `I05` with `I01` or `I03`.

| Group | Exact T05 candidate | Final RMD T01 | Final RMD T03 |
|---|---|---:|---:|
| C7 | `I05-MI-scheduledOwner` | $0.00 | $0.00 |
| C7 | `I05-MI-scheduledBen` | $42,666.67 | $42,666.67 |
| C8 | `I05-MI-couplePrimaryDiesRmdConvertSched` | $36,740.44 | $36,407.95 |
| C8 | `I05-MI-couplePrimaryDiesRmdConvertSchedBen` | $49,769.68 | $49,519.92 |
| C8 | `I05-MI-coupleSpouseDiesRmdConvertSched` | $36,740.44 | $36,407.95 |
| C8 | `I05-MI-coupleSpouseDiesRmdConvertSchedBen` | $50,755.40 | $50,554.48 |
| C9 | `I05-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner` | $38,838.13 | $38,838.13 |
| C9 | `I05-MI-couplePrimaryDiesFullNoBenefitSchedOwner` | $38,838.13 | $38,838.13 |
| C9 | `I05-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen` | $52,853.09 | $52,853.09 |
| C9 | `I05-MI-coupleSpouseDiesFullNoBenefitSchedBen` | $52,853.09 | $52,853.09 |

The final years are 2041 for C7 and 2037 for C8/C9.

- **C7** models opening post-RBD death, two Traditional IRAs, survivor Roth IRA, joint Checking and permanent-stop scheduling. Both controls execute $20,000 in 2040 and 2041 despite the $40,000 decedent minimum. The separate Beneficiary minimum also leaves the survivor's conversion authority intact.
- **C8** models first-distribution-year death, both Traditional and Roth IRA owners, both elections and both death directions. Conversions continue at $25,000 annually during 2035–2037.
- **C9** adds joint Brokerage, Checking, positive Social Security and, where applicable, two pensions with survivor payments. Conditional benefits are absent.

All ten use original conversion sources. The T01/T03 RMD differences reflect legitimate funding and balance effects.

Existing numerical authorities include [G1F](../TAX-CONFIG-B2-G1F-FINAL-FEDERAL-SUCCESSION-RESTORATION.md) and [EST-RESTORE-7](TAX-CONFIG-B2-EST-RESTORE-7-SPOUSAL-RETIREMENT-SUCCESSION.md).

**Permanent cross-configuration prerequisite — PASS, 20/20.**

## 3. Remaining restrictions and minimal changes

| Area | Finding and proposed action |
|---|---|
| Admission | `DetailedRetirementProfile.select` rejects enabled conversions, deceased Roth holdings and the required mixed-income combinations. Extend its financial inventory for the approved scheduled profiles. |
| Residence and mode | Reuse the shared selector before the Michigan, Advanced-mode and blanket Brokerage fallback restrictions in `IndependentTaxProjection`. |
| Schedule authoring | `RothConversionConfiguration.independentOrFederalScheduling` excludes Detailed. `FederalRetirementCapability.requireSetup` permits only expanded Detailed succession. Admit approved schedules through the same independent assessment. |
| Execution | `ProjectionEngine.projectDetailedRetirement` passes `false` for versioned execution. Propagate the validated schedule using the established T03 pattern. |
| Cutoff | `ProjectionEngine` currently requires `stateLocalTaxesDisabled()` for attributable RMD scheduling. Bind that capability to supported independent succession while retaining Detailed taxation. |
| Funding | Extend canonical trial receipts to the scheduled profiles. The bracket-fill calculator currently passes a null withdrawal-attribution function during both initial and iterative pricing. Propagate the existing successor attribution where required. |
| Reporting | Extend frozen schedule and conversion disclosures to approved independent Detailed results. Prevent employer-transfer wording from appearing for original Roth IRA ownership events. |

The six C7/C8 permanent refusals currently report unavailable spousal IRA treatment. The four C9 refusals report unclassified Brokerage balances. These initial diagnostics conceal the additional execution and history restrictions.

### Financial workers to preserve

Reuse `FederalRetirementDecision`, `SpousalIraRmdPolicy`, `RothEmployerSuccession.federalOriginalRothIra`, `ScheduledRothConversionPolicy`, `ProjectedPortfolioRothConverter`, `RothConversionBracketFillCalculator`, `TaxFundingCalculator`, `AnnualStateTaxPolicy.Detailed` and `MedicareSettlement`.

Preserve the following safeguards.

- Opening evidence, prior projected balances, supported cohorts, explicit elections and death chronology.
- Mandatory distributions before conversions, ordinary withdrawal ordering and separate Beneficiary obligations.
- Living original-source priority, same-owner destinations and explicit eligible successor sourcing after the following-January transition and age test.
- Beneficiary conversion exclusion, actual conversion taxation and shortfall reporting.
- Continue, Skip and Permanent scheduling, including prior attributable obligations.
- Iterative bracket filling, actual transfer capacity, combined tax funding, final repricing and Medicare retries.

No new financial algorithm or named-state condition in shared workers is warranted.

## 4. Proposed cross-jurisdiction admission matrix

This is a **readiness assessment**, derived from certified C-A through C-C evidence, existing adapters and the candidate inputs. These new Detailed combinations have not been executed.

**P** indicates proposed ordinary or calculated-zero admission. **Q** requires existing source and recipient qualification. **R** preserves an expected qualification refusal.

| Jurisdictions | C7 (2) | C8 (4) | C9 no pension (2) | C9 pensions (2) |
|---|:---:|:---:|:---:|:---:|
| AK, FL, NV, NH, SD, TN, TX, WY | P | P | P | P |
| AZ, NC, VA | P | P | P | P |
| MI | Q | Q | Q | Q |
| IL | Q | Q | Q | Q |
| PA, IA | Q | Q | Q | R |
| KY, GA, OK, MS | Q | Q | Q | Q |
| AL | Q | Q | Q | R |

| Proposed population | Calculations | Refusals | Total |
|---|---:|---:|---:|
| Ten permanent Michigan profiles | 10 | 0 | 10 |
| Other 19 jurisdictions | 184 | 6 | 190 |
| **Reference matrix** | **194** | **6** | **200** |
| Additional mirrored directions and elections | 114 | 6 | 120 |
| **Combined proposed matrix** | **308** | **12** | **320** |

The supplemental population adds reverse C7 deaths and the missing C9 election/direction combinations. C8 already contains all four combinations.

### Qualification boundaries

- **Michigan** retains current original-IRA age qualification and shared deduction limit. Preserve zero deduction for unverified successor and pension receipts. Explicitly resolve successor conversion qualification before enabling that optional source. The deferred Michigan deduction-election enhancement remains outside scope.
- **Pennsylvania and Iowa** preserve pension qualification and unknown-basis refusals. The C9 controls retain their full Brokerage balances. The no-pension cases draw Checking instead. Brokerage presence alone should not force refusal.
- **Alabama** preserves material DB/DC ambiguity refusals and federal-liability deduction feedback. Include separately classified pension controls.
- **Remaining jurisdictions** preserve existing taxable-source reconciliation, conversion completion checks, recipient limits, age rules and affirmative calculated-zero evidence.

The matrix requires matched T01 and reviewed T03 controls for every supplemental financial profile. Unexpected results must be investigated before admission.

## 5. Historical evidence assessment

| Candidate | Existing evidence | Readiness |
|---|---|---|
| C7 | V4 annual 9 | **Strong reuse candidate.** Existing death-year IRA, opening minimum, beneficiary obligation, conversion and settlement fields appear sufficient. Prove complete replay. |
| C8 | V4 with original Roth ownership events | **Validation gap.** Annual 9 cannot retain the separate Roth succession graph. |
| C9 | Same ownership requirement as C8, plus income and joint-account evidence | **Same validation gap.** Existing receipt and balance records otherwise appear reusable. |

The current `RetainedProjectionSnapshot` contract establishes three important boundaries.

- Annual 14 identifies legacy Florida Basic Roth succession.
- Annual 16–20 exclude Detailed state evidence. Annual 21 requires Estimator evidence.
- Annual 22 requires employer obligations and designated Roth transfers, and its settlement validator rejects requested or actual conversions.

**No unchanged annual contract currently admits the complete C8/C9 graph.**

The smallest proposed solution is to assess a separately validated original-Roth-IRA branch within V4 annual 22 using existing `FEDERAL_IRA_POLICY`, ownership events, conversion receipts and settlement fields. Preserve every existing employer validation requirement for its original branch.

Proceed only if existing serialized meaning and historical rejection guarantees remain intact. Otherwise stop for a separate versioning decision. No omission of Roth ownership evidence, substitute authority or migration is proposed.

See [C-A annual evidence](STATE-RESTORE-2A-GROUP-C-A-ANNUAL-EVIDENCE.md) and [C-B annual evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md).

## 6. Owner decisions required

1. Approve the ten enumerated transitions and the proposed supplemental matrix, subject to qualification and prerequisite verification.
2. Approve independent version-1 scheduling for these financial profiles, retaining existing fixed, bracket-target, cutoff and survivor-source eligibility rules.
3. Approve Michigan scheduling under the existing bounded estimate and conservative qualification limitations, with explicit treatment of unverified successor conversions. Defer deduction-election enhancements.
4. Approve C7 annual 9 reuse verification and a bounded C8/C9 annual 22 reuse assessment. Any materially changed serialized meaning requires separate approval.
5. Approve the two-checkpoint delivery sequence below.

## 7. Focused verification and native acceptance

After authorization:

- Extend `DetailedRetirementTest`, `DetailedRetirementHistoryTest`, `DirectIraOracles` and `DetailedRetirementEvidenceTest`. Reuse `CompatibilityFixtures` and the established controller sessions.
- Verify all 320 proposed cells against T01/T03, crossing absent, Basic and Advanced stored modes with both application preferences. Explicitly clear the C7 fixture's inherited Advanced value for absent-mode controls.
- Exercise fixed amounts, funded 12%, 22%, 24% and custom targets, termination policies, prepaid minima, death-year restrictions, eligible successor sourcing, missing destinations, shortfalls and genuine refusal controls.
- Verify joint-account funding, retained surplus, pension succession, Social Security, Medicare, state qualification, frozen ownership and tamper rejection. Preserve Brokerage unknown-basis and investment-income limitations.
- Run the permanent comparison once after approved transitions are established. Reconstruct the three C-C reference hashes and account for every difference.
- Require representative native Windows checks covering C7 cutoff, C8 both death directions, C9 income and funding, calculated-zero and positive-tax states, qualification refusal and recovery, Save, Save As, Close/Open, both saved Swaps, Results Summary, Yearly Details, ledger, View PDF and Save PDF.

Defer consolidated bounded regression to STATE-RESTORE-4 unless implementation exposes material additional risk.

## 8. Recommended delivery

| Checkpoint | T05 | Calculations | Expected refusals |
|---|---:|---:|---:|
| Certified C-C | 95/123 | 1,841 | 1,254 |
| C-D1 — C7 | 97/123 | 1,843 | 1,252 |
| C-D2 — C8 and C9 | **105/123** | **1,851** | **1,244** |

C7 establishes independent scheduling and attributable cutoff behavior using the strongest existing history candidate. C8 and C9 can then share the original Roth succession evidence solution.

The final target remains **3,095 attempts, T06 unchanged at 27/123, zero unexplained differences and zero lost capabilities**.

Single-person and previously certified household capabilities remain protected regression controls. No additional account families, conditional-income admissions or changes to withdrawal access, investment-income modeling or early-penalty assumptions are proposed.

**Status — Awaiting owner review and approval.** The readiness investigation was read-only. No files were changed during the investigation, no Maven suites were run, and no implementation, certification, commit, tag or push occurred.
