# STATE-RESTORE-2A Group C-D1 implementation report

**30 December 2026 · C7 CERTIFIED · [Owner-operated native Windows acceptance passed 7/7](STATE-RESTORE-2A-GROUP-C-D1-NATIVE-WINDOWS-ACCEPTANCE.md)**

The two approved T05 profiles calculate. The [80-case admission matrix](STATE-RESTORE-2A-GROUP-C-D1-ADMISSION-MATRIX.md) passed, including 160 matched T01/T03 controls and 480 Detailed observations. [Annual evidence](STATE-RESTORE-2A-GROUP-C-D1-ANNUAL-EVIDENCE.md) documents amounts, ownership, settlement, tamper rejection and saved desktop workflows. Certification covers the two C7 transitions, 279 focused tests, 80 cross-state cases and the permanent comparison. It reuses the completed runs without repeating tests or investigations. V4 annual 9 and annual 22 are unchanged. The annotated tag is `aledrix-state-restore-2a-group-c-d1-certified`.

## Entry and scope

Verified HEAD and the peeled local tag `aledrix-state-restore-2a-group-c-c-certified` at `9d39534b6d1c53e872c6dbfa1cdf8ca59a2d301a`. The three retained streams matched the [C-C report](STATE-RESTORE-2A-GROUP-C-C-IMPLEMENTATION-REPORT.md) before work. Entry copies are under `target/cd1-entry`. All 41 existing owner files and the [readiness proposal](STATE-RESTORE-2A-GROUP-C-D-READINESS-AND-ADMISSION-PROPOSAL.md) were inventoried individually and matched their entry SHA-256 hashes at handoff. The index remained empty.

The owner approved the five decisions and ten overall admissions in two checkpoints. Only these two C7 permanent changes were implemented. Both original 2040 refusals were reproduced before production changes.

| Profile | C-C | C-D1 | 2040 / 2041 conversions | 2041 minimum |
|---|---|---|---:|---:|
| `I05-MI-scheduledOwner` | SpousalIraRmdUnavailable | V4/9 | 20,000 / 20,000 | 0 |
| `I05-MI-scheduledBen` | SpousalIraRmdUnavailable | V4/9 | 20,000 / 20,000 | 42,666.67 |

## Implementation and safeguards

- **Admission and setup.** The shared inventory admits an enabled version-1 schedule on the post-RBD opening-death pair with joint Checking and one living Roth destination. It reuses the existing post-RBD predicate and direct IRA death-year profile. The independent setup path validates the proposed schedule through the same federal decision and state coverage checks as execution. Stored mode and application preference do not select this capability.
- **Annual execution.** The Detailed worker propagates versioned execution. The existing attributable-event logic now applies to independent succession with Detailed taxation active. Mandatory distributions precede conversion. The existing owner, election, chronology, prior projected balance, cutoff, original-source priority, destination, successor eligibility and age tests remain in force. Decedent and separate Beneficiary amounts alone cannot stop the survivor's schedule.
- **Pricing.** The direct profile already uses canonical trial receipts. The existing funded bracket calculator now calls Detailed annual settlement on zero and each executable transfer, using the same withdrawal attribution as final settlement. No second solver, state-specific engine condition, financial formula, tax table or new account worker was introduced. The state adapter in Michigan recognizes successor conversions as unverified, alongside successor distributions. Original receipts retain their own eligibility tests. The deferred Michigan deduction election is unchanged.
- **Evidence and reporting.** Existing V4 annual 9 capture and full frozen replay suffice. The summary, yearly policy, ledger and PDFs disclose the applied schedule and original versus successor totals. No authority, serialized field, annual meaning, migration, historical reader or annual 22 change was needed.

## Financial coverage and limits

Both spouses take each role in the married joint household. Survivor filing is Single after the death year. The two original Traditional IRAs, living Roth IRA and joint Checking retain separate identities. Owner and Beneficiary obligations, prepaid living minima, successor restrictions, funding, retained surplus, conversion shortfalls and Medicare are covered. The shared 59½ boundary test applies to successor conversion. An age gap requiring the unsupported Joint and Last Survivor Table is refused earlier in C7. Death-year funds beyond living resources and the mandatory debit produce insufficient funds.

The approved scope adds no permanent or temporary exclusion to a previously supported profile. Single households have no spousal election. Other cash products, inherited opening accounts, employer and designated Roth accounts, original Roth succession, pensions and survivor pensions, positive Social Security, conditional benefits and Brokerage combinations lie outside this four-account admission. Earlier families retain their existing routes and permanent controls. C8/C9 were refused at entry and depend on a separate original Roth ownership evidence assessment in C-D2. That work, Group D, T06 expansion, Arkansas changes, analyzer work, cost basis and legacy cleanup were excluded by direction. Earlier support outside the cited evidence is unknown. No investment-income, Brokerage basis, legal-access or early-penalty assumption changed. See [modeling limits](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md#group-c-d1-scheduled-survivor-conversions).

## Verification record

**279 distinct focused JUnit cases passed after corrections, plus one permanent comparison.** No skipped cases or unresolved failures. Nested observations, repeated runs, mutation checks and PDF actions are counted within their JUnit cases. Entry hashes, prior oracles and the readiness proposal were reused. The implementation team recorded these results with Java 25 and IntelliJ bundled Maven offline, using the required workspace `.codex-m2\repository`. Logs are under `target/cd1-<run>.log`.

| Run | Outcome |
|---|---|
| red / refusals | The preliminary selector found no tests before the new method was written. The actual pre-change run reproduced both expected 2040 refusals. |
| first / live | Corrected a Java lambda capture during compilation. Both live cases and both controller history cases passed, 4/4. |
| matrix | 4/4 parameterized profiles across 20 jurisdictions. |
| boundary / evidence | 4/8 initially passed. The new fixed-versus-fill assertion compared object identities from separate restored plans. Comparing the complete retained annual records preserves account occurrences and all receipts. All four corrected targets, 17 evidence cases and four PDF cases passed, 25/25. |
| samples | 4/4 passed, including the two pinned controller observations, sample generation and JavaFX configuration workflow. |
| focused | 207/209 passed initially, including all seven delivered plan copies and five PDF cases. The extended Virginia test worksheet allowed a negative age deduction above 62,000 Single AGI. At 62,666.67 it predicted 3,112.19 instead of 3,073.86. The existing Virginia boundary test and calculator establish a zero floor. Corrected only the test worksheet. |
| worksheets | 54/54 passed. All 38 Virginia cases and all four scheduled and twelve earlier direct-IRA profiles passed. No production financial change followed either test correction. |
| permanent | 1/1 passed in the single permanent execution. |

<details>
<summary>Exact Maven test selectors in order</summary>

```text
red, refusals
DetailedRetirementTest#scheduledSurvivor
first, live
DetailedRetirementTest#scheduledSurvivor,DetailedRetirementHistoryTest#scheduledHistory
matrix
DetailedRetirementHistoryTest#scheduledMatrix
boundary
DetailedRetirementTest#scheduledFundedTargets+survivorStatutoryCutoff+scheduledCapacityAndRefusals
evidence
DetailedRetirementTest#scheduledFundedTargets,DetailedRetirementEvidenceTest,ProjectionPdfExportTest#scheduledReportsFollowBothSavedSwaps
samples
DetailedRetirementHistoryTest#scheduledSamples+scheduledHistory,TaxConfigurationWorkspaceTest#scheduledDetailedChanges
focused
DetailedRetirementTest,DetailedRetirementHistoryTest#scheduledSamples+scheduledMatrix,ProjectionPdfExportTest#scheduledReportsFollowBothSavedSwaps,SurvivorIraRothExecutionTest#januaryAgeBoundaryIsExact+originalSourcePriorityAndExhaustion,RothSchedulingConfigurationTest,RothConversionBracketFillCalculatorTest,MichiganEligibilityBoundaryTest,MichiganAttributedGoldenTest,EstimatorSuccessionTest#fundedSuccessorTargetsMatchFixedExecution+successorOptInCannotOverrideEligibility,FederalOnlyExecutionTest#decedentAndBeneficiaryMinimumsDoNotBlockSurvivorConversion+permanentStopRemembersTheSurvivorButCanResumeAfterDecedentOnlyEvent,IndependentTaxProjectionTest
worksheets
DetailedRetirementHistoryTest#scheduledMatrix+directIraMatrix,VirginiaProductionTaxCalculatorTest
permanent
TaxCompatibilityTest#reproduceRegisterAndObserveAcceptedHistory
```

</details>

## Permanent comparison

| Population | Calculated | Expected refusal | Attempts |
|---|---:|---:|---:|
| Primary register | 1,803 | 1,248 | 3,051 |
| Aliases | 30 | 2 | 32 |
| Existing supplements | 10 | 2 | 12 |
| **C-D1** | **1,843** | **1,252** | **3,095** |
| C-C entry | 1,841 | 1,254 | 3,095 |

T05 moved from 95/123 to **97/123**. T06 stayed **27/123**. The primary register supplies these denominators. The capability comparison counted 1,813 exact-family results in 3,063 non-alias attempts. Zero unexplained differences, execution errors or lost capabilities.

The isolated controller observations supplied the frozen input, annual, ledger and replay pins before the permanent run. Applying just those two transitions to the entry files established the expected streams. All three actual files matched the expected files byte for byte. An independent line comparison found precisely the same two changed IDs in each stream. Reversing only those rows produced byte-identical C-C files and the earlier reverse chain passed.

| SHA-256 | Live C-D1 | Reconstructed and original C-C |
|---|---|---|
| Financial | `c5e296fa086013f1dd52adc27000d6d2028725258c46fa0afd94584d2adabf72` | `751a231764ae82e55509634ee45dcc7f5d60b9b08bf235eba133468ac84b48e7` |
| Policy | `634f62d24fcb6f0d23678b6ea6aa008c67d53ad663e4b6ca11cd84b606eba48a` | `ae3de742848c02de00672b7db74a9c8bcf70e3a524dd8c8ab86c8dad6ba4a873` |
| Capability | `203eb946a3cc5884a4103cfe8f9777b3f092bdfc9c90f54de057edaf17b71e22` | `f0f9aa93f89388daaa5268c8c8e8fcc24b725681c7cca081155f73387a59a50d` |

The bounded admission and reuse of established execution and history workers did not expose a material shared-engine discrepancy. Consolidated bounded regression remains deferred to STATE-RESTORE-4. The owner confirmed all seven native Windows categories passed. No claim is made about untested schedule-by-state combinations or full household restoration.

## Changed files

Java paths are relative to `com/daviddunn/retirementplanner/` in the indicated source root.

| Root | Files |
|---|---|
| Main | `app/projection/CompleteProjectionSnapshot.java`, `ui/views/AccountProjectionLedgerView.java` |
| Main domain/projection | `DetailedRetirementProfile.java`, `FederalRetirementCapability.java`, `ProjectionEngine.java` |
| Main domain | `roth/RothConversionConfiguration.java`, `tax/state/michigan/MichiganRetirementEligibility.java` |
| Tests domain/projection | `DetailedRetirementTest.java`, `EstimatorSuccessionTest.java`, `MixedFederalRestorationTest.java` |
| Tests | `persistence/DetailedRetirementEvidenceTest.java`, `ui/charts/ProjectionPdfExportTest.java` |
| Tests ui/controller | `ApprovedAdmissions.java`, `CapabilityComparison.java`, `CompatibilityFixtures.java`, `DetailedRetirementHistoryTest.java`, `DirectIraOracles.java`, `TaxCompatibilityTest.java`, `TaxConfigurationWorkspaceTest.java` |
| Updated docs | [Roadmap](Roadmap.md), [restoration roadmap](TAX-CONFIG-B2-G1G-PROPOSED-RESTORATION-ROADMAP.md), [owner decisions](STATE-RESTORE-1-RECOMMENDED-IMPLEMENTATION-ROADMAP-AND-OWNER-DECISIONS.md), [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) |
| Added docs and samples | The linked readiness proposal, this report, the admission matrix, annual evidence and native Windows checklist, and the seven individual JSON files linked in that checklist under `docs/STATE-RESTORE-2A-samples/`. |
