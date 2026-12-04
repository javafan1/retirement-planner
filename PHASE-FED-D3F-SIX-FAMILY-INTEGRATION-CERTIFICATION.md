# FED-D3F — Combined six-family integration certification

## Repository baseline and accepted predecessors

The working tree started on `main` at `1acc33c7f8ed9bc8e787bfcf229679e20aa57f26`, matching local `origin/main`. The index was empty. The preceding D3D, D3D Save Fix, D3E and D3E-A1 changes remained in the working tree. The user confirmed native Windows acceptance for all four. This report records automated FED-D3F evidence separately. No private plan was used.

## Reuse-first execution inventory

| Family | Canonical execution and boundary | Combination to verify |
|---|---|---|
| Traditional IRA | Original balance and pretax receipt. `SpousalIraRmdPolicy` and `SpousalIraRmdMembership` resolve decedent payment, Owner succession or separately retained Beneficiary obligation. Eligible original and explicitly authorized successor IRA conversion routes use the shared eligibility and annual cutoff. | Same-owner IRA aggregation with Rollover IRA and no employer cross-funding |
| Rollover IRA | Distinct original occurrence with existing IRA grouping under D3B. Ownership, receipts and spending retain the original account family. | Aggregation, source attribution and successor policy |
| Traditional 401(k) | D3C employer-plan obligation, simplified-plan authority and original-plan identity. Owner settlement uses the mandatory-first virtual IRA transition. Beneficiary retains a separate plan obligation. | Independent from IRA and 403(b) obligations, including January settlement |
| Traditional 403(b) | D3D separate-contract obligation and original attribution, including post-RBD successor and beneficiary receipts. | Two contracts plus 401(k) in the same execution |
| Roth IRA | Qualified Roth balance, no owner lifetime RMD. Existing or consented modeled receiving account is saved with its owner. Eligible conversions and rollovers use distinct evidence. | Preserve receiving principal and income classification |
| Roth 401(k) | D3E C5 source-bound rollover authority and following-January asset transfer. The linked survivor-owned Roth IRA receives the principal under either Traditional election. | No lifetime owner RMD, no taxable conversion, full graph and disk replay |

The shared engine already dispatches this inventory through Basic/OFF and Schema 19. Earlier D3E evidence included a pre-RBD six-family Owner case. This phase exercises post-RBD mandatory settlement in all four election/direction combinations using the production all-state comparison. Existing federal settlement, growth, tax-funding and reporting components are the starting point. Pre-1987 and annuitized 403(b) contracts, unsupported employer plan authority, unsupported Traditional conversion sources and third-party beneficiaries remain outside this profile.

## Git checkpoint readiness

The baseline tracked and untracked inventory follows. All entries other than `AGENTS.md` are accumulated D3D through D3E-A1 implementation, tests or reports. The user-owned AGENTS.md change should be reviewed separately. The three central documentation paths combine accepted predecessor edits with certification status and should be staged by scope after authorization. No files were staged for this phase.

```text
 M AGENTS.md
 M docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md
 M docs/DOC-1-POLICY-RECONCILIATION-REPORT.md
 M docs/backlog.md
 M src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
 M src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountPortfolio.java
 M src/main/java/com/daviddunn/retirementplanner/domain/financial/RothIRA.java
 M src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverAuthorization.java
 M src/main/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkage.java
 M src/main/java/com/daviddunn/retirementplanner/domain/income/IncomeSourceAttribution.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccession.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/RothSuccessionExecutionEvidence.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalRothOpeningTransfer.java
 M src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipDisposition.java
 M src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/RetirementOwnershipResolver.java
 M src/main/java/com/daviddunn/retirementplanner/domain/retirementownership/Spousal401kRollover.java
 M src/main/java/com/daviddunn/retirementplanner/domain/rmd/Beneficiary401kRmd.java
 M src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdMembership.java
 M src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdUnavailable.java
 M src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionDestinationService.java
 M src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java
 M src/main/java/com/daviddunn/retirementplanner/ui/dialogs/RothDestinationCreationDialog.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedger.java
 M src/test/java/com/daviddunn/retirementplanner/domain/financial/SpousalRothRolloverLinkageTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RothEmployerSuccessionExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraDeathYearExecutionTest.java
 M src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/CompleteWizardFixtures.java
 M src/test/java/com/daviddunn/retirementplanner/ui/wizard/SpousalProjectionDesktopProvenanceTest.java
?? PHASE-FED-D3D-SAVE-FAILURE-AUDIT.md
?? PHASE-FED-D3D-SAVE-FIX.md
?? PHASE-FED-D3D-TRADITIONAL-403B-FEDERAL-ONLY-INTEGRATION.md
?? PHASE-FED-D3E-A1-SCHEDULE-DIAGNOSTICS-AND-ROTH-ONLY-ADMISSION.md
?? PHASE-FED-D3E-ROTH-401K-FEDERAL-ONLY-MODELED-DESTINATION.md
?? PHASE-FED-D3E-SURVIVOR-RMD-ADMISSION-AUDIT.md
```

### Checkpoint boundaries and privacy

The accepted family changes share several production and test files. One checkpoint can capture the accepted D3D, Save Fix, D3E and A1 work with their reports. A second checkpoint can capture this certification's test hunks, documentation and report after native acceptance. Overlapping test and documentation paths require hunk-level review if those checkpoints are split. The unrelated AGENTS.md change should remain a separate user-controlled checkpoint. Verify the index and the actual diff before any separately authorized staging. The bounded selector, logs and synthetic scratch probes are ignored under `target`. No unexpected untracked build artifacts appeared. The reports contain synthetic financial inputs and repository-relative references. Whitespace verification passed.

## Independent six-family worksheet

Use zero return and inflation, January 1, 2040 opening and modeled death, and a horizon through 2041. The decedent is born in 1960 and survivor in 1966. Reverse who holds those dates and accounts to exercise the other death direction. These are fully synthetic balances in dollars.

| Original occurrence | Owner | Opening | 2040 minimum group |
|---|---|---:|---:|
| Traditional IRA | Decedent | 202,000 | 10,000 in shared IRA group |
| Rollover IRA | Decedent | 202,000 | 10,000 in shared IRA group |
| Traditional 401(k) | Decedent | 404,000 | 20,000 |
| Traditional 403(b) A | Decedent | 202,000 | 10,000 |
| Traditional 403(b) B | Decedent | 202,000 | 10,000 |
| Traditional IRA | Survivor | 246,000 | 0 in 2040 |
| Roth IRA | Survivor | 100,000 | 0 |
| Roth 401(k) | Decedent | 350,000 | 0 |

Provide prior December 31 evidence equal to the five original decedent Traditional balances, zero paid earlier in the year, and resolved prior obligations. The modeled age-80 factor is 20.2. The IRA group pays 20,000 in total from permitted occurrences. The 401(k) pays 20,000 and each 403(b) pays 10,000. Year-of-death AGI is 60,000. With the 32,200 joint deduction, taxable income is 27,800 and federal tax is 2,840. One survivor's 12 monthly basic Medicare premiums of 202.90 total 2,434.80. With no spending beyond these amounts, 54,725.20 remains as retained nonqualified cash and the household closes 2040 at 1,902,725.20.

In January 2041, the linked Roth IRA adds 350,000 and reaches 450,000 at zero growth. The original Roth employer occurrence falls to zero. There is no taxable receipt from this transfer. The age-75 survivor's Single Life factor of 14.8 gives separately rounded employer minimums of 25,945.95, 12,972.97 and 12,972.97. Owner also records residual employer rollovers of 358,054.05, 179,027.03 and 179,027.03 after that settlement. The virtual owner IRA rules then apply according to the existing timing policy. Owner's year-2041 total RMD is 77,501.65, including the age-75 Uniform Lifetime obligation on 630,000 of prior eligible IRA balances divided by 24.6. Beneficiary's 87,837.84 includes two separately rounded inherited IRA minima of 12,972.97 and the survivor's own 10,000 IRA minimum. The matched Single federal taxes are 8,220.363 and 10,494.3248 before presentation rounding. Survivor Medicare is 2,434.80 in both cases. Closing assets equal beginning assets less taxes and Medicare at displayed precision.

## Native Windows acceptance checklist

1. In Basic with state taxes off, build the worksheet above. Use the Accounts and death-scenario editors to apply each of Primary dies Owner, Primary dies Beneficiary, Spouse dies Owner and Spouse dies Beneficiary. Recheck source ownership when reversing death. Verify the 60,000 death-year minimum with both distinct 403(b) debits and the single IRA group. Compare the 2041 totals, attribution, tax, premiums and estate output.
2. Reuse the positive survivor Roth IRA first. In a fresh fixture put the original Roth IRA with the decedent so the survivor has no eligible destination. Verify the existing consent prompt, the correct zero-opening modeled account in Accounts, no repeated creation, and the 350,000 January credit. Confirm explicit mismatched linkage still refuses.
3. Apply a one-time v1 bracket-fill request in 2040, then try a 5,000 annual fixed request across 2040 and 2041. Exercise Continue, Skip and Permanent Stop with the same successor evidence. Confirm that the survivor's own positive 2041 RMD can trigger a cutoff, while the decedent's 2040 obligations and the Roth transfer are not survivor cutoff events.
4. Use the separate low-reserve fixture with a one-time 60,000 expense in 2040 and Tax Deferred First. Inspect spending, additional tax-funding debit, eligible source, taxable receipts and Medicare. Change Michigan to Florida and Arkansas with state taxes off and compare financial results and histories.
5. Save As, close and reopen, overwrite and inspect the adjacent backup. Reopen, select frozen History and swap in both directions. Export PDF and CSV. Verify stored original identities, succession, year-by-year balances, federal amounts and previous-result preservation on a refusal.
6. Run a supported known state-tax-enabled plan as a control. Keep FED-D4 deferred until native Windows acceptance.

## Modeling Policy Documentation Impact

The modeling guide, DOC-1 reconciliation and backlog record the accepted predecessors. The FED-D3F entry describes the combined bounded certification and its pending native status. Canonical account, tax and history policy remains the implementation authority. FED-D4 opening inherited accounts and the remaining roadmap entries retain their existing status.

## Additional numerical and history controls

- The fixed 5,000 conversion uses only the survivor's original Traditional IRA. During the decedent's 2040 RMD year it executes under Continue, Skip or Permanent Stop because the survivor has no RMD then. In 2041 the survivor's first 9,796.75 minimum on the remaining 241,000 triggers Skip and Permanent Stop. Continue still executes, following satisfaction of the applicable RMDs. The 350,000 Roth transfer has no bearing on the cutoff.
- For the death-year bracket-fill fixture the joint 12% ceiling of 100,800 plus the 32,200 deduction leaves 73,000 of conversion room after 60,000 mandatory income. Federal tax is 11,600 and the receiving Roth reaches 523,000 after elective conversion and the following January's separate rollover. MFJ brackets and deductions use zero indexing in this fixture.
- For the low-cash fixture, the 60,000 RMD funds the one-time 60,000 expense. Tax Deferred First supplies additional taxable cash. The independent equation is X = 2,434.80 + 2,840 + 0.12 X, which gives 5,994.09 at cents, AGI 65,994.09 and federal tax 3,559.29. Closing household assets are 1,842,005.91. The Roth transfer stays at 350,000.
- At 5% growth the Roth employer grows to 367,500 before transfer. The existing recipient grows to 105,000 in the first year, then receives the transfer and closes the next year at 496,125. With consented modeled creation, the survivor destination starts at zero and closes the next year at 385,875. The original decedent Roth IRA remains a distinct occurrence.
- The existing production persistence suite now includes a six-family profile. A calculated Owner result survives Save As and reopen. Changing to Beneficiary and overwriting preserves the owned adjacent backup and the frozen Owner baseline. Both swaps restore the expected full graph. PDF identifies source and destination, and CSV provides replayed annual financials. A forced serialization failure preserves both primary and backup bytes. Mutation controls reject changes to retained family, owner, source, destination, RMD, conversion, growth, receipt kind, rollover data, authority and policy stamp. An unmutated wire control uses the established exact-decimal JSON configuration so a failed mutation can be distinguished from a precision error in the test harness.

This phase uses the predecessor desktop, funding, early inheritance and schema controls for adjacent boundary cases. The post-RBD worksheet is the combined numerical fixture. The state matrix compares full retained graphs over the production catalog, including Florida, Michigan, Arkansas, Alabama and California. The state adapter test doubles refuse invocation. No production engine change was required.

### Supplemental combined boundaries

Six additional deterministic probes ran against the same compiled production classes. In a 2039 opening with 2040 death, the independently rounded minimum at the age-79 factor of 21.1 is 57,440.76. The probe records 5,000 as already paid and projects the remaining 52,440.76. Continue executes 5,000 in each year. Permanent Stop skips 2039 due to the living decedent's then-applicable RMD, resumes in 2040 when the survivor owns no active RMD, and stops in 2041 when the survivor reaches the applicable commencement year.

With a 1960-born survivor and a 1971-born decedent, both spouses own Traditional employer positions. The death-year age-80 survivor minima are 10,000 IRA, 10,000 401(k) and 5,000 403(b), with a separate nontaxable 350,000 Roth transfer under either election. In another pre-RBD fixture Taxable First spends exactly 10,000 checking, 15,000 joint taxable reserve and 5,000 qualified survivor Roth in that order, with zero AGI. A survivor-only original Roth 401(k) remains intact without a transfer or change to the 77,501.65 Traditional RMD. These probes are reproducible from `target/FedD3fSupplemental.java` and `target/fed-d3f-supplemental.log`. They are additional to the Maven counts.

The final focused Maven run passed 300 tests with zero skips, failures or errors. It covered FederalOnlyExecutionTest, ProjectionSnapshotPersistenceTest, SpousalProjectionDesktopProvenanceTest, RothEmployerSuccessionExecutionTest, RothSuccessionHistoryTest, RothSchedulingExecutionTest, SurvivorIraRothExecutionTest and TransactionalPlanPersistenceTest. Log `target/fed-d3f-final-focused.log`. Both Maven runs used Java 25, IntelliJ bundled Maven, offline mode and the project-local repository.

## Final verification and delivery status

The unchanged bounded run executed 6,245 tests. It passed 6,210, skipped 35, and had zero failures or errors. Maven exited 0. Selector SHA-256 before and after was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Log `target/fed-d3f-bounded.log`. The run includes the loaded prior state-enabled and historical compatibility controls.

FED-D3F is ready for native Windows acceptance. The phase added certification in `FederalOnlyExecutionTest.java` and `ProjectionSnapshotPersistenceTest.java` and updated the three policy documents. Production source was preserved. The Git index remains empty, HEAD and local upstream match the recorded baseline, and the final whitespace check passed. FED-D4 awaits native acceptance.
