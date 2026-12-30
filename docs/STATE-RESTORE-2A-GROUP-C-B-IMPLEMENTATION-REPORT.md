# STATE-RESTORE-2A Group C-B implementation report

**30 December 2026 · CERTIFIED · Combined C3/C4 · 116/116 focused tests and 7/7 owner native Windows categories passed.** [Final admission matrix](STATE-RESTORE-2A-GROUP-C-B-ADMISSION-MATRIX.md) · [Annual evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md) · [Windows checklist and eight plans](STATE-RESTORE-2A-GROUP-C-B-NATIVE-WINDOWS-ACCEPTANCE.md)

The single permanent comparison changed exactly the five approved Michigan refusals to calculations. T05 rose from **85/123 to 90/123**. T06 stayed at **27/123**. All three certified Group C-A streams were reconstructed exactly. There were **zero unexplained differences, execution errors or lost capabilities**. The owner confirmed all seven categories on 30 December 2026. Certification reuses the verified implementation results without rerunning suites or regenerating baselines.

## Entry and prerequisites

Local HEAD, main, origin/main, remote main and the locally and remotely peeled `aledrix-state-restore-2a-group-c-a-certified` tag all resolved to `c5cf4ec03eaf80bba6a9b2a4fb3850545a0e46f5` at entry. The annotated tag object was `710028eda0398ecfe27bfbf6acae2cad14a5c742`. The [C-A report](STATE-RESTORE-2A-GROUP-C-A-IMPLEMENTATION-REPORT.md) records 7/7 owner checks and 8,087/8,087 non-skipped tests in aggregate after rechecks. Those are prior results. The entry streams were retained separately before changing expectations. All 28 pre-existing owner files, including the edited `I05null-MI-reportedOwner.json` and its companions, matched their entry SHA-256 values after verification.

Each row below already calculated with the same suffix under `I01-MI-` (T01, V4/16) and `I03-MI-` (T03, V4/21). Those ten permanent controls still calculate. T05 previously reported `SpousalIraRmdUnavailable` after recognizing federal succession and finding no applicable state integration.

| Restored permanent ID | Death and survivor | V4 annual | Last RMD | Last MI tax | Last investable assets |
|---|---|---:|---:|---:|---:|
| `I05-MI-couplePrimaryDiesYoung` | 2027, spouse Owner | 8 | $0.00 | $1,148.29 | $872,547.32 |
| `I05-MI-couplePrimaryDiesRmd` | 2035, spouse Owner | 9 | $38,997.04 | $1,406.62 | $859,634.92 |
| `I05-MI-couplePrimaryDiesRmdBen` | 2035, spouse Beneficiary | 9 | $52,026.29 | $1,129.28 | $857,017.20 |
| `I05-MI-coupleSpouseDiesRmdBen` | 2035, primary Beneficiary | 9 | $53,012.00 | $1,233.68 | $856,567.28 |
| `I05-MI-coupleSpouseDiesRmdPost` | 2036, primary Owner | 9 | $39,162.76 | $0.00 | $861,872.96 |

The last calendar year is 2029 for Young and 2037 for the RMD profiles. The first distribution year is 2035 for both older spouses. The 2036 death follows a payment and precedes the April required beginning date.

## Approved decisions in effect

1. Admit by household, original account ownership, qualifying death and election under Detailed with NIIT Off. Remove unrelated Roth, Checking, employer, named-state, legacy-mode and state-disabled prerequisites for the direct pair.
2. Keep the death-year ordinary withdrawal restriction. From the following January use existing authorized access, including younger Owner spending and tax funding. Early penalties and real-world account access are unmodeled.
3. Preserve the federal first distribution year, required beginning date, prior payments, living owner's minimum and separate Owner and Beneficiary rules. Never repeat an already satisfied decedent obligation.
4. Apply Michigan qualification per receipt. Leave unverified successor eligibility unknown at zero deductible amount and retain qualifying original-account deductions.
5. Preserve other state evidence requirements, including Pennsylvania basis and Iowa qualification refusals. State charges can change funding and future reference balances.
6. Keep employer obligations, rollover consent and Roth conversion eligibility separate from ordinary access. These IRA-only cases create no employer, Roth or conversion event.
7. Retain independent V4 and existing annual 8 and 9. Keep annual 22 and prior readers intact. Stop for owner review before any additional authority, migration, schema or financial policy.

## Implementation and scope

- **Admission.** The C-A inventory now recognizes one original Traditional IRA for each spouse without requiring other products. It reuses the existing 1960-or-later cohort check, joint filing, exposed death, source guard and independent tax policy. The federal worker still requires valid chronology, election and evidence. Missing evidence, unsupported opening metadata, enabled conversions and insufficient death-year liquidity were exercised separately.
- **Execution.** The existing federal decision, succession binding, Single Life factors, prior projected balances, minimum allocation, withdrawal ordering, retained cash, tax funding and Medicare settlement remain authoritative. The two direct profiles select the existing canonical trial-receipt option. Testing exposed two Kentucky younger primary-death cases where a trial tax debit used the deceased account owner as recipient. The adapter correctly refused. Passing the active recipient during trials as well as final debits resolved both elections without changing the solver or a state formula.
- **State and history.** Both direct profiles use existing direct spousal IRA or mixed retirement coverage. No named state was added to a shared financial worker. Independent capture selects 8 or 9. Frozen reporting now recognizes independent annual 9. The reader contract, annual 22, ledger, PDF exporter, government data and federal calculations are unchanged.
- **Limits.** The verified direct households have no joint retirement ownership, other products, opening RMD metadata, positive outside income, pensions, survivor pensions, conditional income or enabled conversion. Existing single SEP, mixed products, joint Brokerage and cash, employer, inherited and Roth controls retain their prior scope. A younger Beneficiary calculation does not establish a debit from every inherited account. No new post-RBD, general inherited-opening, unverified state exception or analyzer admission is claimed. Earlier independent T05 history outside the register and these measured cases is unknown. C5–C9, D, T06, Arkansas, analyzers, cost basis and legacy cleanup were left outside this change.

## Verification

The IntelliJ bundled Maven ran offline with the workspace `.codex-m2\repository`. Logs are under `target/2acb-<run>.log`. The final focused invocations passed **116/116**, with no errors, failures or skips. Matrix observations, nested assertions and exploratory runs are counted separately from JUnit test cases.

| Run | Population and result |
|---|---|
| red, first | Five new domain cases first reproduced the integration refusal. The first successful run passed those five, five Michigan histories and one sample test, 11/11. |
| matrix, matrix2, matrix3 | Initial checks failed on disclosure text and estimator precision. The tests now check the actual labels and full estimator precision. The next run exposed the two Kentucky attribution failures described above. No refusal was reclassified. |
| matrix4 | 40/40 passed. 22 domain tests plus 12 parameterized cross-state tests, five Michigan history workflows and one eight-file sample check. |
| focused | 76/76 passed. One additional direct safeguard, five estimator, five Medicare, 21 IRA death-year, ten codec, five Results PDF, 14 C-A history and matrix, 14 T01 succession and one workspace refusal test. |
| permanent | 1/1 passed. `TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory` ran once after the focused checks. |

<details>
<summary>Final focused Maven test selectors</summary>

```text
DetailedRetirementTest,DetailedRetirementHistoryTest#directIraMatrix+directIraHistory+directIraSamples
DetailedRetirementTest#directIrasRequireEvidenceAndDoNotAuthorizeConversionsOrDeathYearSpending,DetailedRetirementEvidenceTest,TaxConfigurationWorkspaceTest#youngIraStateRefusalRetainsThePriorDetailedRole,ProjectionPdfExportTest#directIraReportsFollowBothSavedSwaps,SpousalIraDeathYearExecutionTest,MedicareSettlementTest#survivorReceiptsUseTheEffectiveStatus+grossUpCrossesFirstTierAndFundsTheNewPremiumOnce,EstimatorSuccessionTest#januaryDeathBeforeAprilRbdDoesNotRepeatTheOpeningPayment+preRbdYoungerSurvivorFundsBothDebits,T01FederalDispatchTest#traditionalSuccession,DetailedRetirementHistoryTest#michiganHistory+matrix
```

</details>

The 100-cell matrix returned 98 calculations and two expected refusals. The additional 140 controls returned 134 and six. The 232 successful cases and eight state refusals were stable across six stored-mode and preference combinations. All 480 paired T01/T03 controls calculated. The eight sample files produced six calculations and two expected refusals. The [annual evidence](STATE-RESTORE-2A-GROUP-C-B-ANNUAL-EVIDENCE.md) records independent replay, 67 new tamper checks, persistence, both saved Swaps, ledger and both Results PDF actions. The owner separately confirmed all seven native Windows categories passed.

### Permanent comparison and fingerprints

| Population | Calculations | Expected refusals | Attempts |
|---|---:|---:|---:|
| Primary register | 1,796 | 1,255 | 3,051 |
| Aliases | 30 | 2 | 32 |
| Existing supplements | 10 | 2 | 12 |
| **C-B total** | **1,836** | **1,259** | **3,095** |
| C-A reference | 1,831 | 1,264 | 3,095 |

The expected streams were built before the permanent run from the protected entry files and five isolated controller observations. The transition register pins each input, former refusal, annual evidence, ledger and replay. All live hashes matched those expectations. A separate count of the emitted records confirmed the route totals and five differences per stream. Reversing just these five changes reproduced C-A byte for byte before the existing earlier comparison chain. The capability check recorded 1,806 exact-family observations across 3,063 non-alias attempts.

| SHA-256 stream | Live C-B | Reconstructed and original C-A |
|---|---|---|
| Financial | `df2a9accbfaf4e1fd261261418ba61645ecdfbf8766bc95358a6d4f0f3b3d8ef` | `ec653d41e48f60d18072858e81053b00dbf1d1cc9669499451a33b83d7d76fe9` |
| Policy | `351217793f086d12a7e7dcef4279681cbceca69b609310ec765715d65f216ac4` | `1e4f3c1b8266f0bce7c68f8375bbc507db84027f175127f7b71d514763ffe7d7` |
| Capability | `fedb8e122d07b5102ac2440c5ff71e434b88a617563e9e1e21380d51eecf0a59` | `7d6e9002d2477954576628c18cb5ae47b874cfc9cb34c9ea4c78f036dbb941c3` |

**Regression decision.** Full bounded regression is deferred to STATE-RESTORE-4 as directed. This change routes two new profiles into existing workers and existing validated annual graphs. No shared calculation algorithm or historical reader contract changed. The direct tests, certified C-A controls and full permanent comparison cover the affected dispatch, selection, settlement and replay risks. The earlier 35 inherited skips and two performance audit exclusions remain outstanding. No new skips or unresolved test failures were observed. The Windows result covers the checklist workflows only. Combinations beyond the measured matrix remain unverified.

## File inventory

Production paths are relative to `src/main/java/com/daviddunn/retirementplanner/`. Test paths use the corresponding `src/test/java/` package root.

| Area | Files |
|---|---|
| Production | `domain/projection/DetailedRetirementProfile.java`, `domain/projection/ProjectionEngine.java`, `domain/projection/SpousalIraRmdPolicy.java`, `domain/tax/state/ProductionStateTaxService.java`, `domain/tax/state/StateIncomeTaxCalculator.java`, `app/projection/CompleteProjectionSnapshot.java` |
| Domain, codec and Results tests | `domain/projection/DetailedRetirementTest.java`, `persistence/DetailedRetirementEvidenceTest.java`, `ui/charts/ProjectionPdfExportTest.java` |
| Controller tests under `ui/controller/` | `DetailedRetirementHistoryTest.java`, `DirectIraOracles.java`, `TaxConfigurationWorkspaceTest.java`, `ApprovedAdmissions.java`, `CapabilityComparison.java`, `TaxCompatibilityTest.java` |
| Updated guidance in `docs/` | [Roadmap](Roadmap.md), [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md), [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) |
| New evidence | This report and the three documents linked above, plus the eight individual JSON files linked in the [Windows checklist](STATE-RESTORE-2A-GROUP-C-B-NATIVE-WINDOWS-ACCEPTANCE.md). |

**Next gate.** Group C-C is ready for separate owner review. This certification grants no further admissions. T05 requires equivalent T01 and T03 support, and T06 requires T02 and T04. Controlled Arkansas execution remains in place through the 3A architecture review and owner decision. 3B requires separate implementation approval.
