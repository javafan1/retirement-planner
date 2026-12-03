# FED-B3A — Native spousal IRA admission investigation

## Baseline and status

Main and its local origin/main tracking reference were both at `8285d2ce2e61a191970c0e996bbd1ac5698b0c28`. The index was empty. The working tree had 41 modified tracked paths and ten untracked paths, matching FED-B3. FED-B2 native Windows acceptance is recorded. FED-B3 automated certification passed with 6,078 passes, 35 skips and zero failures or errors. FED-B3 native acceptance remains blocked pending review of these findings and native retest.

The reports and all existing work were preserved. [B1 foundation](PHASE-FED-B1-STATE-NEUTRAL-FEDERAL-EXECUTION-FOUNDATION.md) · [B2 implementation](PHASE-FED-B2-FEDERAL-ONLY-SETTINGS-DESKTOP-AND-HISTORY.md) · [B3 certification](PHASE-FED-B3-50-STATE-FEDERAL-ONLY-CERTIFICATION.md)

## Reported symptoms and diagnosis

The reported messages were **“Spousal IRA RMD treatment unavailable (2027). An inherited opening account requires separate federal distribution treatment.”** and **“Spousal IRA RMD treatment unavailable (2033). The original Traditional IRA foundation does not cover Roth IRA.”** The user also reported apparent refusal of a plan with Traditional IRAs and a modeled death. The private plan and original runtime were unavailable to this investigation. These messages cannot establish the complete composition or the exact cause of the broader Traditional IRA-only report.

| Synthetic control | Expected gate and result | Classification |
| --- | --- | --- |
| Two original Traditional IRAs, Basic OFF, both directions and elections, death in 2030 or 2043 on a 2027 start | `FederalRetirementDecision.assess` admits the modeled death and `FederalRetirementIntegration.requireFederalOnlySuccession` admits the source configuration. Apply and Recalculate accept Schema 16. Direct replay agrees. | Existing supported capability. No execution defect reproduced. |
| Add an already inherited account with a balance, 2027 opening and 2030 modeled death | `SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation` detects the actual inherited account type with financial exposure. Refusal year is 2027, the opening year. | B, intentional refusal. D for inherited opening policy expansion. |
| Add an original Roth IRA held by the surviving spouse | `FederalRetirementDecision.assess` finds an individually owned account outside original Traditional IRA. Refusal year is the modeled death year. Original Roth status is preserved. The current profile rejects the composition even when the Roth is held by the survivor. | B, intentional bounded composition. D for a broader federal profile. |
| Enable fixed or bracket-target annual conversion before or after death, testing Owner and Beneficiary and never-stop versus first-household-RMD stop | `FederalRetirementIntegration.requireBasicSuccessionSources` rejects an enabled request before the annual schedule or eligibility can be consulted. Refusal year is the modeled death year. | B, active conversion outside the profile. D for scheduling and eligibility expansion. |
| Typed refusal with last-success graph visible | Existing `MainWindow.handleProjectionFailure` sent the typed refusal to a narrow status strip. Results Summary continued to show the previous figures under its ordinary label. | C, presentation corrected. |

The unsupported variants retain their federal reason across the Michigan-to-Florida OFF change. Neither retirement decision nor OFF integration reads jurisdiction as an admission criterion. Opening account origin is separate from future effective authority. In both death directions the originally owned IRA remains original at the 2027 opening. The deceased occurrence may fund a statutory death-year obligation if admitted. The normal successor election starts applying to retained successor authority in the following year. No model change was made to infer authority, RMD timing, or a divisor. Existing pre-/post-RBD numerical tests run alongside the desktop controls, including the 14.1 beneficiary factor and the separate death-year mandatory distribution control.

## Desktop and replay trace

Application Settings stores the default-ON preference. The OFF preference exposes residence choices in the Assumptions editor and New Plan wizard. Assumptions Apply and the Results Summary death editor notify MainWindow and the controller of changed inputs. Normal refresh invalidates the calculation cache while retaining the accepted component. The controller freezes the plan and captures the run-scoped tax preference revision. OFF dispatch goes directly to `ProjectionEngine.projectFederalOnly`, bypassing controlled Arkansas and enabled state admission. The federal decision resolves opening origin, death and eligibility. The integration checks Basic and supported tax sources. `SpousalIraRmdPolicy` and `SpousalIraRmdMembership` establish chronology and authority. The existing funding engine settles permitted accounts, federal taxes and Medicare. Complete snapshot capture independently reconstructs the Schema 16 result, and publication replaces the prior UUID only upon acceptance. Restored reports use the accepted snapshot's applied policy.

The supported test follows the actual JavaFX New Plan wizard and Apply/Recalculate controls. It covers MI, FL and AR and all four direction/election pairs on either side of RBD. Checks compare the accepted retained graph against direct engine capture and reconstruct through the actual complete snapshot restoration. The test uses synthetic inputs and does not stand in for the user's native acceptance.

## Presentation correction

`MainWindow` uses the existing owner-centered, window-modal `ProjectionFailureWarning` for typed spousal retirement refusal under OFF. The title is **Projection Could Not Be Calculated**. The warning shows the federal detail and year, indicates that a prior accepted result keeps its original inputs and tax policy when applicable, and can be acknowledged with OK. Results Summary labels its still-displayed graph as retained. The frozen residence and policy text remain visible. Assumptions retain their editable residence, and the accepted component retains its UUID. Refusal continues to preserve the existing baseline role. ON handling retains its previous behavior, including the separate Arkansas workflow. Native visual alignment remains part of acceptance.

### Exact B3A changes

- `ui/MainWindow.java`
- `ui/ProjectionFailureWarning.java`
- `ui/views/ResultsSummaryView.java`
- `ui/wizard/SpousalProjectionDesktopProvenanceTest.java`
- `docs/backlog.md` and this investigation report.

## Verification

The original desktop reproduction passed 13 cases, including eight new qualifying OFF controls, exit 0. The subsequent focused suite passed 150 cases, exit 0 with zero failures, errors or skips. It included 19 JavaFX desktop workflow cases. Bounded verification: 6092 passed, 35 skipped, zero failures or errors, Maven exit 0 (6127 total).

Selector SHA-256 is `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Maven used Java 25 and IntelliJ bundled Maven with the project-local offline repository. The focused and bounded commands used `mvn.cmd -o -Dmaven.repo.local=<workspace>/.codex-m2/repository -Dtest=<selection> test`. Focused selection was `SpousalProjectionDesktopProvenanceTest,FederalOnlyExecutionTest,FederalOnlyDesktopHistoryTest,SpousalAdmissionFreshnessTest,ArkansasProjectionFailureUiTest,ArkansasControlledWorkflowTest,SpousalIraDeathYearExecutionTest,ProjectionSnapshotPersistenceTest`. Bounded selection was read from `target/r2a4-suite-selector.txt`. Logs are `target/fed-b3a-reproduction.log`, `target/fed-b3a-focused.log` and `target/fed-b3a-bounded.log`. No financial golden, state calculation, schema or selector changed.

## Modeling Policy Documentation Impact

Reviewed the living modeling policy, DOC-1 and canonical backlog. B3A changes presentation and adds execution coverage. The documented supported composition and financial policies remain accurate. FED-D remains the backlog for mixed original Traditional/Roth succession, inherited opening schedules, survivor conversion scheduling and employer-family extensions. Those capabilities require separate approval and certification. FED-B4 remains outside this investigation. FED-B3 native acceptance remains pending.

[Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) · [Backlog](docs/backlog.md)

## Native retest and checkpoint

1. With taxation OFF and Basic mode, create a synthetic married plan beginning in 2027 with one original Traditional IRA per spouse and no active conversion. Set a death in 2030 with at least one successor year. Apply and recalculate for both directions and elections. Verify Schema 16 and dated ledger authority.
2. Repeat after changing the editable residence from Michigan to Florida, then Arkansas. Confirm the same federal outcomes and no controlled Arkansas launch. Save and reopen a successful result.
3. Introduce one opening inherited IRA, one ordinary Roth IRA, or an enabled conversion in separate passes. Verify that each shows its federal reason and year, Florida remains selected in Assumptions, and the last ledger UUID and frozen policy remain intact. Remove the unsupported input and retry.
4. Check the modal and retained summary in Light and Dark themes.

Use synthetic fixtures only. No private plan was inspected. The index and Git history were preserved. Tracked and new-report whitespace and relative documentation links were checked. Final counts were 43 tracked modifications and 11 untracked paths including previous phases. Checkpoint review and native acceptance remain pending.
