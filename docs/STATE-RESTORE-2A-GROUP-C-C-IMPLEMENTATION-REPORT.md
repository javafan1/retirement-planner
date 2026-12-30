# STATE-RESTORE-2A Group C-C implementation report

**30 December 2026 · Group C-C CERTIFIED · Combined C5/C6 · Native Windows acceptance passed 7/7**

The five approved admissions calculated. The [20-state matrix](STATE-RESTORE-2A-GROUP-C-C-ADMISSION-MATRIX.md) matched the proposed **87 calculations and 13 refusals** exactly. The permanent comparison changed only the five approved rows. Certification reuses the [annual evidence](STATE-RESTORE-2A-GROUP-C-C-ANNUAL-EVIDENCE.md), 110/110 focused JUnit cases and the [owner-confirmed Windows record with 12 synthetic plans](STATE-RESTORE-2A-GROUP-C-C-NATIVE-WINDOWS-ACCEPTANCE.md). No tests were repeated for certification.

## Entry and permanent cases

Verified HEAD at the [certified C-B checkpoint](STATE-RESTORE-2A-GROUP-C-B-IMPLEMENTATION-REPORT.md) `9ec971c80531e1a48f951cb4e3317e311b474e6d`. Preserved the three entry streams under `target/2acc-entry`. All 41 existing modified and untracked owner files, including the three edited samples and their companions, matched their entry SHA-256 values after verification.

| Group | Permanent T05 transition | Previous restriction | V4 annual |
|---|---|---|---:|
| C5 | `I05-MI-couplePrimaryDiesPension` | IRA state integration | 8 |
| C5 | `I05-MI-couplePrimaryDiesPensionSurv` | IRA state integration | 8 |
| C5 | `I05-MI-coupleSpouseDiesBothPensionSurv` | IRA state integration | 8 |
| C6 | `I05-MI-couplePrimaryDiesCondLife` | IRA state integration | 8 |
| C6 | `I05-MI-couplePrimaryDiesBroker` | Unclassified Brokerage | 8 |

Each suffix calculated under `I01-MI-` (V4/16) and `I03-MI-` (V4/21). The extended comparison also checked 400 Off and 400 reviewed Estimator calculations before comparing each Detailed case. Owner and Beneficiary elections, both death directions, three stored modes and both application preferences are covered. Supplemental Detailed results were 261 calculations and 39 expected refusals. No admission classification differed from the proposal.

## Approved decisions and implementation

1. **Independent admission.** `DetailedRetirementProfile` recognizes the three receipt families separately on the direct pre-distribution-year IRA pair. The existing shared selector runs before the former residence, raw-mode and taxable-balance restrictions. The younger Owner conditional source check in `FederalRetirementIntegration` now recognizes this direct profile. No named-state logic was added.
2. **Qualification.** Reuse the existing state adapters and annual source checks. The matrix documents Michigan deductions, Alabama DB/DC controls and Pennsylvania and Iowa refusals. No classification is inferred.
3. **Pensions.** `HouseholdPensionIncomeCalculator` remains authoritative for payment calendars, cessation, direct survivor payments and original pension identity. Cash and taxes use the actual living recipient.
4. **Life principal.** Existing benefit validation and evaluation require an explicitly qualified personal death lump sum to the other living member. Principal enters cash once with zero taxable amount.
5. **Brokerage.** Existing ownership, withdrawal, canonical trial receipt, combined funding, final repricing and Medicare workers handle joint funds. The supplemental funding case demonstrates an actual survivor Brokerage tax debit. Unknown gains remain absent. No basis, new investment-income category or insurance product was introduced.
6. **History.** The existing direct capture and independent replay reuse V4 annual 8 without changing its serialized meaning. No authority, schema, migration, provenance, codec, state formula, rule resource or parallel engine was added. Annual 9 and 22 retain their prior meanings.

## Scope and remaining limits

These profiles require a married joint household with modeled death, one original Traditional IRA per spouse, supported cohorts, no opening RMD data and no enabled conversion. They add ordinary employer or unknown-origin pensions, one qualified life definition, or one joint Brokerage separately. Qualifying original-account receipts and unverified successor receipts remain distinct. Owner-accessible funding preserves death-year restrictions. Actual access restrictions and early penalties remain unmodeled. See [modeling policy](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#group-c-c-direct-ira-income-and-joint-brokerage).

The five previously refused T05 profiles had no positive RMD or conversion in these years. Single households have no spouse election. Existing ordinary and survivor RMD, other cash products, employer, Roth, inheritance, conversion and conditional-income paths keep their prior coverage. Combinations outside the approved inventory confer no additional admission. Earlier support outside documented evidence is unknown. No expansion into C7–C9, Group D, T06, Arkansas, analyzers, cost basis or legacy cleanup. Certification covers only the approved C5/C6 profiles. Cross-configuration independence remains mandatory. Controlled Arkansas execution stays in place through the 3A architecture review. Phase 3B requires a subsequent owner decision and authorization.

## Verification

IntelliJ bundled Maven ran offline with the workspace `.codex-m2\repository`. Logs are under `target/2acc-<run>.log`. **110 distinct focused JUnit cases passed after rechecks**, plus one permanent comparison. There were no skipped cases. Nested matrix, tamper and PDF checks are included within the JUnit cases.

| Run | Evidence |
|---|---|
| red | Five initial domain cases reproduced four 2027 integration refusals and the Brokerage refusal before production edits. |
| first | 10/10 passed, including the five live domain cases and five isolated controller history observations. |
| matrix | 20/20 parameterized cases passed. 400 distinct cells, 2,400 Detailed observations and 800 controls. |
| focus | 35/36 initially passed. The added funding assertion subtracted only one 2028 debit from the initial $100,000. The estimator can use Brokerage earlier. The corrected test reconciles all actual debits in every year and pins the Michigan funding amount. No calculation was changed. |
| additional | 50/50 passed, including corrected funding, loading copies of all 12 delivered samples, employer origin replay and applicable regression controls. |
| gate | 5/5 passed for younger Owner cross-configuration access and extended desktop refusal and recovery checks. |
| permanent | 1/1 passed on the single permanent execution. |

The five history cases, two funding/sample cases and four workspace cases are counted once across runs. The [C-B evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md) and unchanged earlier workers remain applicable. No broad bounded regression ran. Consolidated verification remains scheduled for STATE-RESTORE-4.

<details>
<summary>Exact focused and permanent Maven test selectors in run order</summary>

```text
DetailedRetirementTest#directIncomeSuccession
DetailedRetirementTest#directIncomeSuccession,DetailedRetirementHistoryTest#directIncomeHistory
DetailedRetirementHistoryTest#directIncomeMatrix
DetailedRetirementTest#directIncomeSafeguards,DetailedRetirementHistoryTest#directIncomeHistory+jointBrokerageFundsSurvivorTaxes+alabamaClassifiedPensions+directIncomeSamples,TaxConfigurationWorkspaceTest#youngIraStateRefusalRetainsThePriorDetailedRole,DetailedRetirementEvidenceTest,ProjectionPdfExportTest#directIncomeReportsFollowBothSavedSwaps
DetailedRetirementHistoryTest#jointBrokerageFundsSurvivorTaxes+directIncomeSamples,DetailedRetirementTest#directIraSuccessionUsesIndependentAuthority+trialAndFinalTaxDrawsUseActiveRecipientForEachElection+directIrasRequireEvidenceAndDoNotAuthorizeConversionsOrDeathYearSpending+emptyEmployerPositionsDoNotEstablishExpandedExecution,TaxableCashSurvivorshipTest,ConditionalBenefitEvaluatorTest,AlabamaProductionTaxCalculatorTest,AlabamaPensionPersistenceTest,PensionAlgorithmCompatibilityTest
DetailedRetirementHistoryTest#youngOwnerReceivesLifePrincipalBeforeSuccessorAccess,TaxConfigurationWorkspaceTest#youngIraStateRefusalRetainsThePriorDetailedRole
TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory
```
</details>

## Permanent comparison

| Population | Calculations | Expected refusals | Attempts |
|---|---:|---:|---:|
| Primary register | 1,801 | 1,250 | 3,051 |
| Aliases | 30 | 2 | 32 |
| Existing supplements | 10 | 2 | 12 |
| **C-C total** | **1,841** | **1,254** | **3,095** |
| C-B reference | 1,836 | 1,259 | 3,095 |

T05 increased from **90/123 to 95/123**. T06 stayed **27/123**. The route denominators exclude aliases. The capability observer recorded 1,811 exact-family results across 3,063 non-alias attempts. Zero unexplained differences, execution errors or lost capabilities.

Before the permanent run, the five controller observations supplied the approved input, annual, ledger and replay pins. Applying only those transitions to the entry streams produced the expected C-C files. All three emitted files matched those expectations byte for byte. Independent file comparison found the same five changed IDs in each stream. Reversing only those transitions reconstructed the three entry files byte for byte and the existing earlier reverse chain passed.

| SHA-256 | Live C-C | Reconstructed and original C-B |
|---|---|---|
| Financial | `751a231764ae82e55509634ee45dcc7f5d60b9b08bf235eba133468ac84b48e7` | `df2a9accbfaf4e1fd261261418ba61645ecdfbf8766bc95358a6d4f0f3b3d8ef` |
| Policy | `ae3de742848c02de00672b7db74a9c8bcf70e3a524dd8c8ab86c8dad6ba4a873` | `351217793f086d12a7e7dcef4279681cbceca69b609310ec765715d65f216ac4` |
| Capability | `f0f9aa93f89388daaa5268c8c8e8fcc24b725681c7cca081155f73387a59a50d` | `fedb8e122d07b5102ac2440c5ff71e434b88a617563e9e1e21380d51eecf0a59` |

## Changed files

Java paths are relative to `com/daviddunn/retirementplanner/` under the indicated source root.

| Area | Files |
|---|---|
| Main, domain/projection | `DetailedRetirementProfile.java`, `FederalRetirementIntegration.java` |
| Tests | `domain/projection/DetailedRetirementTest.java`, `persistence/DetailedRetirementEvidenceTest.java`, `ui/charts/ProjectionPdfExportTest.java` |
| Tests, ui/controller | `ApprovedAdmissions.java`, `CapabilityComparison.java`, `DetailedRetirementHistoryTest.java`, `DirectIraOracles.java`, `TaxCompatibilityTest.java`, `TaxConfigurationWorkspaceTest.java` |
| Updated docs | [Roadmap](Roadmap.md), [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md), [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) |
| Added docs and samples | This report, the linked admission matrix, annual evidence and Windows checklist, plus the 12 individually linked JSON files in that checklist. |
