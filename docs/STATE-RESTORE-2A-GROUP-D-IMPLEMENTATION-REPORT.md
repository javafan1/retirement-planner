# STATE-RESTORE-2A Group D · Implementation report

**31 December 2026 · [Group D certification](STATE-RESTORE-2A-GROUP-D-CERTIFICATION.md) · CERTIFIED after 8/8 passes in [owner native Windows acceptance](STATE-RESTORE-2A-GROUP-D-NATIVE-WINDOWS-ACCEPTANCE.md).**

Exactly five Michigan T05 refusals became calculations. T05 advanced from **105 to 110 of 123**. T06 stayed at **27 of 123**. The [state matrix](STATE-RESTORE-2A-GROUP-D-ADMISSION-MATRIX.md) yielded 88 calculations and 12 expected refusals. The [annual evidence](STATE-RESTORE-2A-GROUP-D-ANNUAL-EVIDENCE.md) records all five Michigan histories and comparisons with C-D2. Reversal recovered all three certified files byte for byte.

## Approved decisions

The owner approved [all four readiness decisions](STATE-RESTORE-2A-GROUP-D-READINESS-ASSESSMENT.md#owner-decisions-approved-on-31-december-2026).

1. Restore the direct IRA cases, verify them internally, then restore the mixed scheduled cases. Run one permanent comparison after both steps.
2. Limit the new permission to one fully taxable non-annuity definition. The direct pair permits fixed monthly, death monthly or a death lump sum. The two-pension C9 combination permits death monthly with a version-1 fixed amount annual conversion schedule. Existing no-benefit schedules and qualified personal principal keep their prior treatment.
3. Select by supported financial facts. Michigan leads acceptance. Preserve shared state and federal prerequisites, mirrored households, all six independent configurations and every other permanent outcome.
4. Reuse independent V4 annual 8 and 22 with production history, reporting and native checks. New evidence semantics or broader financial rules require another decision. Neither was needed.

## Reuse and scope

**Entry.** HEAD was 6868aa1f43ec32b8b01bb1c4e26aab7c3619801d. The [C-D2 certification](STATE-RESTORE-2A-GROUP-C-D2-CERTIFICATION.md), F/H results, qualified principal controls and [readiness analysis](STATE-RESTORE-2A-GROUP-D-READINESS-ASSESSMENT.md) established the comparison. The three entry hashes matched. Copies are under target/group-d-entry.

**Missing permission.** DetailedRetirementProfile.select formerly rejected every definition except qualified personal principal and prohibited benefits with scheduled portfolios. This selector is the only production change. It distinguishes absence, qualified principal and supported taxable payments. Only the existing mixed scheduled inventory can combine the monthly death payment with two pensions, two positive Social Security sources and both joint positions. Residence, fixture, amount, specific birth year, legacy mode and preference supply no new switches.

**Existing mechanisms reused.** IndependentTaxProjection and FinancialCapabilityResolution retain configuration and source checks. ProductionStateTaxService, ConditionalBenefitAdmission and federal setup retain separate jurisdiction, definition and retirement safeguards. ProjectionEngine uses its Detailed worker. ConditionalBenefitEvaluator, receipt attribution, projected ownership, RMD snapshots, conversion execution, canonical trial receipts, combined funding and Medicare repricing remain unchanged. CompleteProjectionSnapshot captures the ordinary successor or original Roth graph. No new financial rule, calculator, dependency, schema, annual form, authority, route, migration or persistence field was introduced.

| Dimension | Evidence and limits |
|---|---|
| Household | Joint filers, either death, both payees and both Traditional elections, survivor filing and Medicare transitions. Single, both-survive and no-exposure inputs lack this spousal event and keep their own admissions. |
| Accounts | Original Traditional and Roth IRAs, ordinary and Beneficiary minima, in-place Roth succession, survivor conversion, joint Checking and Brokerage. Rollover, employer, SEP/SIMPLE, separately inherited and other cash products require their own evidence. |
| Income and access | Ordinary and survivor pensions, Social Security, taxable monthly and lump income, qualified principal and both withdrawal orders. No insurance, annuity, age-trigger, basis, gains, pension qualification or deduction-election expansion. Ordinary availability is assumed. Actual restrictions and early penalties remain unmodeled. Conversion and rollover rights remain separate. |
| Policy and analysis | All six independent combinations were checked in the permanent rows. Absent, Basic and Advanced stored modes with both preferences gave identical Detailed outcomes. Legacy outcomes are preserved. Analyzer storage, fingerprints, cancellation and stale publication have focused controls. Analyzer execution scope is unchanged. |
| History | All five production histories passed saved role swaps, reporting, tamper checks and both Results PDF actions. The owner subsequently reported 8/8 native checks passed. |

No supported case was removed. Earlier support beyond the recorded controls is unknown. PA/IA conditional classification, unresolved AL pensions, further benefit or product combinations, NIIT expansion, basis and broader eligibility require separate evidence and approval. The roadmap retains 2B and Arkansas 3A/3B work. No restoration date is assumed for unapproved combinations. The isolated change and exact reversal support deferring comprehensive regression to STATE-RESTORE-4.

## Verification record

**463 distinct focused JUnit cases passed, plus one permanent test.** The focused run contributed 301. The other cases comprise 100 evaluator, federal and estimator controls, 5 state matrix profiles, 5 controller histories, 4 mirrors, 8 classified pension controls, 30 codec cases, 5 sample checks and 5 Results PDF cases. Repeated selectors count once by scenario. Individual state cells, modes and PDF actions are nested observations. No final failures, errors or skips.

| Local run | Outcome |
|---|---|
| direct-red | The three Michigan histories and TX safeguard reproduced the prior refusals. |
| direct | TX and all three annual-8 histories passed. Three matrix tests incorrectly assumed zero residual cash. The estimator retained 0.0040. The tests now reconcile exact settlement surplus within a sub-cent bound. No financial change. |
| direct-matrix, direct-boundary | 103/103 and 4/4 passed before Step 2, including 54/60 Detailed calculations, six source refusals, mirrored Beneficiary cases and partial opening. |
| scheduled-red, scheduled-before | Corrected a duplicate local variable in the new test. All five checks then reproduced the Brokerage barrier before extending selection. |
| scheduled | 24/24 passed including F/H comparisons, scheduled histories, 34/40 calculations, six refusals, mirrors and AL variants. The five fixture writes were replaced by checks of the delivered copies. |
| evidence | 40/40 passed across production sample loads, both Results PDF actions and mutation rejection. |
| funding | 11/11 passed including both supplemental draw orders, schedule boundaries, five pinned histories and direct state worksheets. |
| focused | 301/301 passed including C8/C9, prior direct, scheduled and pension controls, both conditional refusal/recovery cases, policy, storage and publication. |
| permanent | 1/1 passed in the only inventory execution. |

<details>
<summary>Commands and selectors</summary>

Temurin 25.0.4.1, offline IntelliJ bundled Maven. Each listed selector was passed to the following PowerShell command. The two scheduled history cases were consolidated into taxableBenefitHistory after Step 2.

~~~powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd' '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' -o "-Dtest=$selector" test *> "target/group-d-$run.log"
~~~

~~~text
direct-red
DetailedRetirementHistoryTest#taxableBenefitHistory,DetailedRetirementTest#directIncomeSafeguards
direct
DetailedRetirementHistoryTest#taxableBenefitHistory+taxableBenefitMatrix,DetailedRetirementTest#directIncomeSafeguards
direct-matrix
DetailedRetirementHistoryTest#taxableBenefitMatrix,ConditionalBenefitEvaluatorTest,FederalIncomeFundingTest,EstimatorConditionalTest,EstimatorSuccessionTest
direct-boundary
DetailedRetirementTest#directTaxableBoundaries,DetailedRetirementHistoryTest#mirroredBenefits
scheduled-red and scheduled-before
DetailedRetirementTest#scheduledBenefit+scheduledCapacityAndRefusals,DetailedRetirementHistoryTest#scheduledBenefitHistory
scheduled
DetailedRetirementTest#scheduledBenefit+scheduledCapacityAndRefusals,DetailedRetirementHistoryTest#scheduledBenefitHistory+scheduledBenefitMatrix+mirroredBenefits+taxableBenefitSamples+alabamaClassifiedPensions
evidence
DetailedRetirementHistoryTest#taxableBenefitSamples,DetailedRetirementEvidenceTest,ProjectionPdfExportTest#taxableBenefitReportsFollowBothSavedSwaps
funding
DetailedRetirementTest#scheduledBenefitRestrictions+scheduledBenefitFunding,DetailedRetirementHistoryTest#taxableBenefitHistory+taxableBenefitMatrix
focused
DetailedRetirementTest,DetailedRetirementHistoryTest#conditionalRefusalAndRecovery+directIraMatrix+directIncomeMatrix+originalRothHistory+scheduledMatrix+pensionRefusalRetainsAcceptedProjection,TaxPolicyResolutionTest,IndependentTaxProjectionTest,AnalyzerAssociationStorageTest,SharedDetailedStateTest#crossStateResultsFabricatedZerosAndStaleCompletionsAreRejected,T01FederalDispatchTest#cancellationAndLateCompletionCannotReplaceTheAcceptedResult+scheduledSurvivorConversion,MichiganEligibilityBoundaryTest,MichiganAttributedGoldenTest,RothSchedulingConfigurationTest
permanent
TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory
~~~

</details>

## Permanent comparison

| Population | Calculated | Expected refusal | Attempts |
|---|---:|---:|---:|
| Primary register | 1,816 | 1,235 | 3,051 |
| Aliases | 30 | 2 | 32 |
| Existing supplements | 10 | 2 | 12 |
| Total | **1,856** | **1,239** | **3,095** |

Primary register Route IDs I05 and I06 supply the T05 and T06 denominators. The other 13 T05 and 96 T06 refusals remain. All 15 matching NIIT On controls refused. There were 1,826 exact family matches among 3,063 non-alias observations. All five input fingerprints stayed fixed.

The five isolated controller results supplied the input, annual, ledger and replay pins. Applying only A–E to C-D2 established the expected streams in target/group-d-expected before the permanent run. Separate line comparisons confirmed the same five changed IDs in each file. Each live file matched its expected bytes. Reversing only Group D restored each C-D2 entry file exactly and the earlier reversal chain passed. No unexplained differences.

| SHA-256 | Group D | C-D2 entry and reconstructed |
|---|---|---|
| Financial | `4f29f57d5cd35fc1275b1e6f0aa8a2bff369ae2cc1202b006ce2f2a19b0e1810` | `2255d649ebe4127dbf04d8873998e0a11368ea59f1a0ebcde329ac92e4b99a5b` |
| Policy | `370cf3d96bb08691735057529bcd5c9a4cd5399fd82cb1520136a4ef33a2a790` | `9bd851d8837c07b0590edbfefea914e625dbea4ac426b85a62b208ef69586e32` |
| Capability | `94b0893c6f520c8019274b80a1fe8057c76ca86ebff84699d62b5ff3e952987d` | `25acda8bba92d5436f15593f08eac02fae33ec9f28f8b5f4259fc59d8a20b231` |

## Changed files

<details>
<summary>One production file, eight tests or helpers, nine documents and five writable plans</summary>

- [src/main/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementProfile.java](../src/main/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementProfile.java)
- [src/test/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementTest.java](../src/test/java/com/daviddunn/retirementplanner/domain/projection/DetailedRetirementTest.java)
- [src/test/java/com/daviddunn/retirementplanner/persistence/DetailedRetirementEvidenceTest.java](../src/test/java/com/daviddunn/retirementplanner/persistence/DetailedRetirementEvidenceTest.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/ApprovedAdmissions.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/CapabilityComparison.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/controller/DirectIraOracles.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DirectIraOracles.java)
- [src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java](../src/test/java/com/daviddunn/retirementplanner/ui/controller/TaxCompatibilityTest.java)
- [Roadmap.md](Roadmap.md)
- [TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md)
- [STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md)
- [ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md)
- [STATE-RESTORE-2A-GROUP-D-READINESS-ASSESSMENT.md](STATE-RESTORE-2A-GROUP-D-READINESS-ASSESSMENT.md)
- [STATE-RESTORE-2A-GROUP-D-IMPLEMENTATION-REPORT.md](STATE-RESTORE-2A-GROUP-D-IMPLEMENTATION-REPORT.md)
- [STATE-RESTORE-2A-GROUP-D-ANNUAL-EVIDENCE.md](STATE-RESTORE-2A-GROUP-D-ANNUAL-EVIDENCE.md)
- [STATE-RESTORE-2A-GROUP-D-ADMISSION-MATRIX.md](STATE-RESTORE-2A-GROUP-D-ADMISSION-MATRIX.md)
- [STATE-RESTORE-2A-GROUP-D-NATIVE-WINDOWS-ACCEPTANCE.md](STATE-RESTORE-2A-GROUP-D-NATIVE-WINDOWS-ACCEPTANCE.md)
- [STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDate.json](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDate.json)
- [STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDeath.json](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDeath.json)
- [STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesCondDeathLump.json](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesCondDeathLump.json)
- [STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesFullSchedOwner.json](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesFullSchedOwner.json)
- [STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesFullSchedBen.json](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesFullSchedBen.json)

</details>

The owner’s earlier sample edits and unrelated files remain outside this work. The [Group D certification](STATE-RESTORE-2A-GROUP-D-CERTIFICATION.md) completes the record and adds one document to the implementation manifest.
