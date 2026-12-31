# STATE-RESTORE-2A Group C-D2 implementation report

**31 December 2026 · C8 and C9 implemented · Owner Windows acceptance complete · See [certification](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md)**

The permanent comparison changed exactly the eight authorized T05 cases. **T05 rose from 97 to 105 of 123. T06 stayed at 27 of 123.** All 431 distinct focused JUnit cases passed after corrections. The single permanent run returned 1,851 calculations and 1,244 expected refusals in 3,095 attempts. No unexplained differences, execution errors or lost capabilities were found.

- [Admission matrix](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md) covers each profile, state, qualification and matched prerequisite.
- [Annual evidence](STATE-RESTORE-2A-GROUP-C-D2-ANNUAL-EVIDENCE.md) covers ownership, distributions, conversion, tax, funding, integrity and saved history.
- [Owner Windows acceptance](STATE-RESTORE-2A-GROUP-C-D2-NATIVE-WINDOWS-ACCEPTANCE.md) provides seven synthetic plans, expected values and the completed checklist.

## Entry and approved decision

Local main, origin/main, live remote main and both peeled C-D1 tags matched `21b4c9846c5e9a016442dfbab565fcd4e30ff03a`. The local and remote annotated tag objects for `aledrix-state-restore-2a-group-c-d1-certified` matched `85774f5d17759022e0faa250448f645644d2876e`. The index was empty. The three entry files matched the [C-D1 report](STATE-RESTORE-2A-GROUP-C-D1-IMPLEMENTATION-REPORT.md) and were preserved under `target/cd2-entry`. All 41 owner files and the additional untracked architecture assessment retained the same paths, Git status and SHA-256 values.

The owner approved [Option 1](STATE-RESTORE-2A-GROUP-C-D2-EVIDENCE-ARCHITECTURE-ASSESSMENT.md) and combined C8/C9 from the [readiness proposal](STATE-RESTORE-2A-GROUP-C-D-READINESS-AND-ADMISSION-PROPOSAL.md). C-D1's certified admission and cutoff analysis, native results and evidence inventory were reused. C8 passed all four death/election combinations before C9 was enabled. C7 remains V4 annual 9. C-D2 uses the existing V4 annual 22.

## Implementation and reuse

| Classification | Decision |
|---|---|
| Reused unchanged | The independent policy entry, federal decision, spousal IRA membership, original Roth succession, prior-year snapshots, elective successor sourcing, scheduled conversion, funded bracket iteration, attribution, combined settlement and Medicare retries already handle the required financial events. |
| Extended | Detailed inventory, setup, direct IRA state coverage and canonical trial receipt selection admit the scheduled financial profiles. Execution checks the first distribution year against the applicable government rules. Stored mode, application preference, residence name and fixture ID do not select federal authority. |
| Extended | The V4 capture switch now passes the completed Roth graph to annual 22 for these cases. The constructor recognizes two explicit policies, keeps the employer branch combined and applies death-year IRA checks to the original branch. It checks positive ownership evidence against the original occurrence and prior projected closing balance. |
| Previously missing | The Detailed disclosure needed to distinguish a change of owner from an employer rollover. The employer minimum statement now follows actual designated transfers. The existing ledger and PDF paths consume the accepted graph. |
| No new mechanism needed | The existing registry, codec, frozen recapture, storage binding and role swap already preserve all necessary facts. No new authority, annual number, serialized field, migration, obsolete compatibility path, financial algorithm, rule resource or dependency was introduced. |

## Financial scope and limits

- **Household and ownership.** Married joint filers, either death, both survivors, Owner and Beneficiary Traditional elections, original IRA and Roth ownership, ordinary and survivor RMDs, successor spending, conversions and joint survivorship are covered. Single filers have no spousal event and remain protected by their existing controls. The post-death filing status becomes Single after the death year. C8 uses four original IRAs. C9 adds joint Checking and Brokerage and both positive Social Security records, with and without ordinary and survivor pensions.
- **Other capabilities.** The employer, SEP, SIMPLE, rollover, inherited, other cash and conditional-income routes retain their existing requirements. They do not establish this specific admission. Existing conditional-income controls, the other account products, all tax/NIIT configurations, mode and preference variants are protected by the comparison and focused suites to their tested extent. Analyzer association and fingerprint boundaries were checked through existing policy tests. Analyzer calculations and licensed availability are unchanged.
- **Limits.** The eight profiles were refused at entry. No previously working capability was excluded. History outside the cited controls is unknown. The 12 qualification refusals preserve current state requirements. Unknown Brokerage basis and unmodeled investment income remain limitations. The Michigan deduction election remains deferred. Owner accessibility for ordinary withdrawals provides no additional conversion or rollover authority. Plan-specific access constraints and early-distribution penalties are unmodeled.
- **Further work.** Group D, T06 expansion, Arkansas changes, analyzer changes, cost basis and LEGACY-CLEANUP are outside this approval. This checkpoint does not establish support for other inventories or all state-by-schedule combinations. The current evidence format, authority, deterministic replay algorithm and shared financial formulas are unchanged. The bounded additive admission did not trigger consolidated regression. Full bounded verification remains scheduled for STATE-RESTORE-4.

## Automated evidence

**431 distinct focused cases** comprise 393 in the final focused run, 25 additional history cases in the worksheet run (12 matrix profiles, seven supplied plans and six Alabama-only classified pension controls) and 13 Results PDF cases. Repeated selectors, nested matrix observations, mutations and individual PDF actions are counted once within their respective cases. All final cases passed with zero skips. The permanent comparison is separate.

| Run | Result and correction |
|---|---|
| c8-red, c8, c8-live | Corrected a new test's calendar-year accessor and completed the state coverage diagnostic switch. Four C8 cases then passed with frozen replay and ledger checks. The C-D1 refusal records supplied the initial diagnostics. |
| both, matrix | Four C9 and eight controller histories passed. The initial 12-profile matrix passed. |
| evidence | 25 codec and five earlier PDF cases passed, as did six of eight new PDF cases. Two new assertions expected a standalone pension subtotal. The PDF shows total and Social Security income, which were checked separately. Annual receipts independently verify the pension split. |
| boundary | All eight corrected PDF cases and 15 controller cases passed. Three growth checks had used a zero-growth ledger identity. The growth cases now compare exact projected principal, rounded growth, ownership activity and replay. A 12% target was covered by excess RMD cash. An additional expense in the test forces tax funding for the bracket comparison. |
| worksheets | 32/32 passed including the corrected boundaries, all-state numerical checks, Alabama-only classified pensions and copies of all seven supplied plans. |
| cash | Successor Roth withdrawals passed. The supplemental joint-funding test initially overlooked a separate withdrawal in the split. The revised case verifies the spending and both funding receipts. Two new employer mutation tests addressed a nonexistent third year and now use the second year. |
| focused | 393/393 passed, including all revised cash, employer and persistence assertions, prior Detailed worksheets and applicable regression controls. |
| permanent | 1/1 passed in the only permanent execution. All reverse checks passed. |

<details>
<summary>Exact commands and selectors</summary>

Temurin Java 25.0.4.1, PowerShell, offline IntelliJ bundled Maven. Substitute each selector below for `$selector` and the run name for `$run`. Logs are under the local build directory.

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selector" test *> "target/cd2-$run.log"
```

```text
c8-red
DetailedRetirementTest#originalRothSuccession

c8
DetailedRetirementTest#originalRothSuccession

c8-live
DetailedRetirementTest#originalRothSuccession

both
DetailedRetirementTest#scheduledIncomeAndJointFunding,DetailedRetirementHistoryTest#originalRothHistory

matrix
DetailedRetirementHistoryTest#originalRothMatrix

evidence
DetailedRetirementEvidenceTest,ProjectionPdfExportTest#originalRothReportsFollowBothSavedSwaps+detailedRetirementReportsFollowBothSavedSwaps

boundary
DetailedRetirementTest#originalRothCutoffAndGrowth+originalRothFundedTargets+originalRothRestrictionsAndShortfall,DetailedRetirementHistoryTest#originalRothSamples+originalRothHistory,ProjectionPdfExportTest#originalRothReportsFollowBothSavedSwaps

worksheets
DetailedRetirementTest#originalRothCutoffAndGrowth+originalRothFundedTargets,DetailedRetirementHistoryTest#originalRothSamples+alabamaClassifiedPensions+originalRothMatrix

cash
DetailedRetirementTest#successorRothCashHasNoMinimumOrTax+jointCashThenUnknownBasisBrokerage,DetailedRetirementEvidenceTest

focused
DetailedRetirementTest,DetailedRetirementEvidenceTest,DetailedRetirementHistoryTest#scheduledMatrix+directIraMatrix+directIncomeMatrix+originalRothHistory,T01FederalDispatchTest#scheduledSurvivorConversion,TaxPolicyResolutionTest,IndependentTaxProjectionTest,RothSuccessionHistoryTest,RothSuccessionGrowthTest,RothEmployerSuccessionExecutionTest,SpousalIraDeathYearExecutionTest,SurvivorIraRothExecutionTest,RothSchedulingConfigurationTest,RothConversionBracketFillCalculatorTest,MichiganEligibilityBoundaryTest,MichiganAttributedGoldenTest,EstimatorSuccessionTest#fundedSuccessorTargetsMatchFixedExecution+successorOptInCannotOverrideEligibility

permanent
TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory
```

</details>

## Permanent comparison

| Population | Calculations | Expected refusals | Attempts |
|---|---:|---:|---:|
| Primary register | 1,811 | 1,240 | 3,051 |
| Aliases | 30 | 2 | 32 |
| Existing supplements | 10 | 2 | 12 |
| Total | 1,851 | 1,244 | 3,095 |

The primary register's Route ID supplies the T05/T06 denominators, including stored-mode variants. Of 3,063 non-alias observations, 1,821 had exact-family matches. The eight changes are keys A–H in the [matrix](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md). All eight retained the original probe fingerprint. Four original spousal IRA refusals and four unclassified Brokerage refusals became V4/22 calculations. Conditional-benefit variants remained outside the admission.

Isolated controller runs supplied input, annual, ledger and replay pins. Before the permanent run, applying only those eight changes to C-D1 established the expected streams under `target/cd2-expected`. All three live files matched. An independent, line-by-line comparison confirmed the same eight changed IDs in each file. The permanent reverse chain restored C-D1 by reversing only A–H and then checked earlier certified streams. SHA-256 values for the entry copies and reconstructed files were identical.

| Stream | C-D2 live | C-D1 entry and reconstructed |
|---|---|---|
| Financial | `2255d649ebe4127dbf04d8873998e0a11368ea59f1a0ebcde329ac92e4b99a5b` | `c5e296fa086013f1dd52adc27000d6d2028725258c46fa0afd94584d2adabf72` |
| Policy | `9bd851d8837c07b0590edbfefea914e625dbea4ac426b85a62b208ef69586e32` | `634f62d24fcb6f0d23678b6ea6aa008c67d53ad663e4b6ca11cd84b606eba48a` |
| Capability | `25acda8bba92d5436f15593f08eac02fae33ec9f28f8b5f4259fc59d8a20b231` | `203eb946a3cc5884a4103cfe8f9777b3f092bdfc9c90f54de057edaf17b71e22` |

## Changed files

<details>
<summary>Seven production files, eight tests and test helpers, eight documents and seven synthetic plans</summary>

### Production

- [app/projection/CompleteProjectionSnapshot.java](../src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java)
- [app/socialsecurity/results/RetainedProjectionSnapshot.java](../src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java)
- [domain/projection/DetailedRetirementProfile.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementProfile.java)
- [domain/projection/FederalRetirementCapability.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementCapability.java)
- [domain/projection/ProjectionEngine.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java)
- [domain/tax/state/ProductionStateTaxService.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/ProductionStateTaxService.java)
- [domain/tax/state/StateIncomeTaxCalculator.java](../src/main/java/com/daviddunn/retirementplanner/domain/tax/state/StateIncomeTaxCalculator.java)

### Tests and helpers

- [domain/projection/DetailedRetirementTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementTest.java)
- [persistence/DetailedRetirementEvidenceTest.java](../src/test/java/com/daviddunn/retirementplanner/persistence/DetailedRetirementEvidenceTest.java)
- [ui/charts/ProjectionPdfExportTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java)
- [ui/controller/ApprovedAdmissions.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java)
- [ui/controller/CapabilityComparison.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java)
- [ui/controller/DetailedRetirementHistoryTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java)
- [ui/controller/DirectIraOracles.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DirectIraOracles.java)
- [ui/controller/TaxCompatibilityTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java)

### Documentation

- [Roadmap.md](Roadmap.md)
- [TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md)
- [STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md)
- [ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md)
- [STATE-RESTORE-2A-GROUP-C-D2-IMPLEMENTATION-REPORT.md](STATE-RESTORE-2A-GROUP-C-D2-IMPLEMENTATION-REPORT.md)
- [STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md](STATE-RESTORE-2A-GROUP-C-D2-ADMISSION-MATRIX.md)
- [STATE-RESTORE-2A-GROUP-C-D2-ANNUAL-EVIDENCE.md](STATE-RESTORE-2A-GROUP-C-D2-ANNUAL-EVIDENCE.md)
- [STATE-RESTORE-2A-GROUP-C-D2-NATIVE-WINDOWS-ACCEPTANCE.md](STATE-RESTORE-2A-GROUP-C-D2-NATIVE-WINDOWS-ACCEPTANCE.md)

### Synthetic plans

- [I05null-MI-couplePrimaryDiesRmdConvertSched.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05null-MI-couplePrimaryDiesRmdConvertSched.json)
- [I05bas-TX-coupleSpouseDiesRmdConvertSchedBen.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05bas-TX-coupleSpouseDiesRmdConvertSchedBen.json)
- [I05-NC-couplePrimaryDiesRmdConvertSchedBen.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-NC-couplePrimaryDiesRmdConvertSchedBen.json)
- [I05-MI-coupleSpouseDiesRmdConvertSched.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-MI-coupleSpouseDiesRmdConvertSched.json)
- [I05bas-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05bas-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner.json)
- [I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen.json)
- [I05-PA-couplePrimaryDiesFullNoBenefitSchedOwner.json](STATE-RESTORE-2A-GROUP-C-D2-samples/I05-PA-couplePrimaryDiesFullNoBenefitSchedOwner.json)

</details>

**Closure.** See the [certification](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md) for the pension diagnostic correction and subsequent verification.
