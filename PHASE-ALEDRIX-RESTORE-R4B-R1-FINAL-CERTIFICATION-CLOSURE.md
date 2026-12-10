# R4B-R1 final certification closure

## Baseline and scope

The starting branch was main with an empty index and no active Git operation. HEAD, origin/main, GitHub main and the peeled R4A tag resolved to `bdfb5817d00924a39299c13eb6cfa192eecbf665`. The annotated `aledrix-restore-r4a-certified` object was `72be419ff8c6ce67ab0e63587ad75bf3948fd044`. The R4B candidate remained unstaged. This phase exercises the conversion-specific V6 tamper coverage left open by R4B. The user confirmed all R4B native Windows acceptance tests passed.

## Persisted conversion authority

V6 retains discriminator `LEGACY_ADVANCED_FEDERAL_SEP_SIMPLE_IRA_FROZEN_RULES_V1` and federal annual schema 16. The codec verifies the canonical input digest, version and rule envelope before binding frozen NIIT to annual receipt decoding. In `RetainedProjectionSnapshot.Income`, a conversion has kind, purpose, payee, source and destination references, gross and taxable amounts, and tax year. A reference uses an occurrence index and participant facts, while the retained account registry supplies product and original owner.

`FederalRetirementIntegration` validates the frozen Advanced profile and rejects successor conversion authority under Beneficiary treatment. `SurvivorIraConversionSources` derives authority for an original non-inherited IRA occurrence from next-year Spouse-as-Owner membership. It applies the existing survivor age requirement. The engine uses the existing schedule, RMD and Roth destination eligibility rules. The complete snapshot reconstructs these decisions through the federal engine and compares the entire retained graph. The run-time successor conversion authority object and RMD cutoff decision have no independent persisted receipt fields. The recurrence and cutoff come from frozen inputs, and receipt timing and economic effects are covered by graph comparison. The year mutation checks authority timing and does not purport to mutate a standalone cutoff decision.

## Controls and semantic refusals

The SEP and SIMPLE cases each use the established Owner fixture with an original Primary-owned IRA, a Spouse recipient and a surviving spouse Roth IRA. Original source occurrence and product are verified in the retained registry. Both valid snapshots encode and decode through production `AnalysisSnapshotCodec`, preserve the UUID and exact annual graph, and replay with state/local tax bypass and genuine calculated-zero NIIT. The death-year RMD is $40,000 with zero conversion. The following year has a $36,100 taxable conversion and $20,000 of federal taxable income. An unmodified JSON rewrite through the same test helper is also accepted before any mutation.

| Independent mutation, applied to each product | Verified rejection boundary |
|---|---|
| Point the source at the existing receiving Roth occurrence | Complete V6 canonical annual graph comparison |
| Change the original source registry product from SEP to SIMPLE or SIMPLE to SEP | Complete V6 canonical annual graph comparison |
| Change the effective payee from Spouse to Primary | Complete V6 canonical annual graph comparison |
| Point the receiving reference at the existing pretax source occurrence | Complete V6 canonical annual graph comparison |
| Set the conversion receipt tax year to the death year | Complete V6 canonical annual graph comparison |
| Change frozen Owner election to Beneficiary and recompute the canonical input digest | Federal succession source admission, with the explicit Beneficiary-retained conversion refusal |

All 12 corrupt documents reached the stated semantic boundary, asserted using the production exception messages. Annual-only mutations leave the frozen input digest and rule payloads untouched. The election mutation updates the digest while retaining the original payloads and annual data.

## Test records

The first development invocation failed compilation before running tests because an import was missing. The second ran two controls, but its test-only JSON conversion lost the exact annual representation. Switching the positive control to the production encoder and parsing the raw gzip with exact decimal preservation resolved the issue. The final targeted run passed both product cases with zero failures, errors or skips. See `target/r4b-r1-codec.log`.

## Changed files

- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java`
- This report.

The bounded selector remains `target/r2a4-suite-selector.txt` with SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The verification uses IntelliJ Maven offline with the repository-local cache and no fork deadline override.

The focused regression returned Maven exit 0, BUILD SUCCESS, 384 passed, zero failures, errors or skips. It included FederalOnlyExecutionTest, FrozenAdvancedIraEnvelopeTest, ProjectionPdfExportTest, FederalOnlyDesktopHistoryTest, ProjectionSnapshotPersistenceTest, ProjectionSwapTest, SpousalIraRmdExecutionTest, SpousalBeneficiaryIraRmdExecutionTest, SpousalIraDeathYearExecutionTest, FederalRetirementFoundationTest, SpousalLiveAdmissionSafetyTest and FrozenNiitRulesTest. See `target/r4b-r1-focused.log`.

The first bounded run completed with 6,734 total, 6,698 passed, 35 skips, zero assertion failures, one error and Maven exit 1. The existing `ProjectionSnapshotPersistenceTest.federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps[2]` test reported Windows temporary settings-file cleanup failure while JUnit closed its extension context. The new conversion cases passed. See `target/r4b-r1-bounded.log`. The rerun retains identical code, selector and Maven settings.

The bounded rerun finished naturally with **Maven exit 0 and BUILD SUCCESS**. It recorded 6,734 total, 6,699 passed, 35 approved skips, zero failures and zero errors. Comparison with the original R4B log across 691 classes found one count change. FederalOnlyExecutionTest grew from 187 to 189 cases, accounting for the two added product cases. The skip inventory matched by class and count. See `target/r4b-r1-bounded-rerun.log` and `target/r4b-r1-bounded-rerun-exit.txt`.

## Final integrity and verdict

All 22 original protected-file hashes and all six R4B production-file byte hashes matched. The preexisting PDF test and all changed-path inventory entries remained in the expected scope. Both the approved selector hash and the R4A local and GitHub refs are unchanged. `git diff --check` passed and the index remains empty.

R4B-R1 is certified and ready for a separately authorized Git checkpoint. The conversion-authority gap is closed and the original user-confirmed Windows acceptance remains applicable because production behavior and bytes are unchanged. No remaining certification blocker was identified. Publication and R4C were left untouched.

## R4B production byte hashes at preflight

```text
4EE722515B778EB507C0AA0D01464BA6E55D783C6AA65B011445E7A3816E5A5C src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
E166FB3346B04CE8F54841209496855385074A0B8113DB121C4D271ADB31C07C src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
AA03FB0CFFA53A37224BE14C3C15307E8884AFBF45B80A1653146C920CB5A9F5 src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
758EEB97DC748DE808D324FBDFE86C065580B8653FD66EB26D6B0BFA06F435DD src/main/java/com/daviddunn/retirementplanner/persistence/AnalysisSnapshotCodec.java
0C20B25A5AC351CB4FA671404D76FD4BD0CC55CDD8795C279A5606E441A6DB05 src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java
078CE6B78A5EEBCD274C268EED1AE49E1867A630B9B43CC70D9EE97071EF5CC6 src/main/java/com/daviddunn/retirementplanner/ui/controls/PendingRothSchedulingView.java
```
