# R4-D5F4 — Native routing and accepted-result provenance

## Repository baseline

`main` and its local `origin/main` reference began at `ae652e63a186a8a0091417c0c22d9166388ceda7`. Accepted R4-D4 checkpoint `856be76` is an ancestor. The index was empty, with 20 modified tracked files and 30 untracked paths. Prior work and both living policy documents were preserved. [F2 report](PHASE-R4-D5F2-SPOUSAL-ADMISSION-AND-ROUTING-INVESTIGATION.md) · [F3 report](PHASE-R4-D5F3-SURVIVOR-FUNDING-AND-SCHEMA8-LEDGER.md)

## Findings and evidence limits

The supplied native observation shows a married two-Traditional-IRA plan, SPOUSE death reportedly configured in 2033, **Current (accepted)**, **Schema 1**, unavailable authority for the deceased IRA and the status **Original projection restored from saved results.** It does not identify the runtime class source, jurisdiction, tax mode, frozen death, accepted UUID or outcome of the last requested calculation.

| Question | Finding |
| --- | --- |
| A. Why can a new two-IRA plan show Schema 1? | The populated wizard automatically runs the default Both Survive inputs. The wizard's tested state default is Michigan. A fully applied Michigan Basic death control produced a fresh Schema 1 result, with unavailable deceased account authority. |
| B. Latest or earlier execution? | The reproduced Michigan result was newly calculated, then saved and restored under the same UUID. The supplied status indicates a restore operation occurred on the displayed window. The native UUID and last requested-run evidence are absent, so the exact earlier run remains unknown. |
| C. Was SPOUSE death in the request? | The Michigan reproduction included SPOUSE death in 2033 in both editable and frozen inputs; this cannot be established from the native screenshot alone. An unapplied death draft never changes the active model. |
| D. Actual route and reason? | Michigan fails the certified traditional admission predicate at `JURISDICTION` and uses the normal legacy route. Florida Basic under the same controlled facts succeeds with the ordinary certified route. The original runtime's actual inputs were not observed. |
| E. Is the running build F3? | The Maven class directory has both F3 features. The existing packaged JAR lacks the F3 marker/accessor. No Aledrix main process was identifiable in the captured JDK listing. The native application's loaded artifact remains unverified. |
| F. Does the ledger show the accepted UUID? | Schema, ownership and balances come from one selected snapshot. A separate reproduced selection defect followed a formerly Current UUID into Baseline after successful recalculation. Current now follows the Current role; explicit Baseline or History choices keep their chosen identity when available. |
| G. Why that status? | Successful saved-component restoration sets it for a matching deterministic input graph. It describes restoration, independent of schema or certified inheritance. Successful explicit recalculation replaces it with **Projection updated.** |
| H. Classification | A deliberate jurisdiction boundary reproduces every displayed financial observation. A separate ledger role-following defect was demonstrated. One stale local artifact was identified. Evidence does not establish a Florida Basic financial routing defect or prove which build produced the user's screenshot. |
| I. Smallest safe correction | Follow Current by role and expose the selected frozen ID, mode, jurisdiction and death scenario in existing Technical information. Both changes are reporting-only and within F4. Any change to financial admission or historical execution requires separate approval. |

## Desktop workflow and acceptance transaction

The JavaFX test fires the File → New action in a real `MainWindow` with a synthetic settings repository. It drives two independently owned original Traditional IRA entries through the wizard. While the wizard is open, account draft editing leaves the active plan and accepted state untouched. Create Plan activates the detached plan through `newUserPlan` and then `newPlan`. The former establishes the default calculation mode if missing. The latter changes the plan identity and revision and invalidates projection caches. Empty drafts defer calculation. Populated plans automatically use the normal desktop engine and initially have Both Survive. The new wizard plan has no installed original or baseline result from a prior session.

The test uses the real Assumptions election Apply and Results Summary Death Scenarios controls. Death editor Apply parses the selected owner, year, claiming age and horizon. It preserves the economic election, tax assumptions, state and start date, and sends the new immutable assumptions to the controller. Editing draft controls alone preserves the old accepted UUID and old model death. Apply then runs through the ordinary MainWindow projection refresh. The explicit **Recalculate Projection** button applies the displayed economic inputs while retaining the applied death and inheritance assumptions, invalidates the live cache and calls `ApplicationController.getCurrentProjection`.

The controller freezes inputs and captures revision and epoch, rebuilds detached inputs, checks ordered route predicates, and constructs a snapshot with applied provenance after financial success. Schema 8 and the F3 funding marker undergo independent frozen replay and whole retained graph comparison before acceptance. Publication rechecks the plan, revision, epoch and frozen input equality. Final-year Florida refusal keeps the old UUID and graph with a different editable fingerprint. Reopening the ledger reads that selected immutable result and labels Current as retained when the fingerprints differ.

## Florida Basic and Schema 1

The controlled planning horizon is 2032–2035 with death applied on January 1, 2033, original individually owned Traditional IRAs and birthdays in the admitted modern cohorts. The surviving person can fund Medicare. There are no Roth, employer or other inheritance-bearing accounts. Both death directions and both elections match the traditional ordinary request when Florida and Basic are explicitly selected. The traditional controller predicates also require a spouse, matching applied election, a modeled death and a following year, and a matching original decedent source. Actual financial policy checks remain separate. The final-year variant fails the following-year gate and the Florida Basic generic guard prevents fallback for the exposed deceased account.

Florida Basic requires the selected Florida jurisdiction and resolved Basic calculation policy. Explicit Advanced fails the financial-mode gate. Michigan fails jurisdiction even with an otherwise matching election and death. The stored state method in the test is the normal simplified state estimate. The projection horizon and financial plan are persisted with the modeled death. Save/Open reproduces the same UUID, schema and frozen inputs. Schema 1 supplies balances without certified successor authority. Its unavailable labels are therefore expected when a frozen death is present without a certified applied inheritance identity.

The controlled states distinguish a draft-only no-death Schema 1, a fresh supported Schema 8, a refusal retaining a prior Schema 8, and a fresh Michigan death Schema 1 that later restores. In the admitted Schema 8 cases, the JavaFX ledger shows the deceased occurrence restricted in 2033 and identifies the effective survivor or beneficiary in 2034 and 2035. F3 occurrence tests separately cover zero principal, duplicate names and absence of recorded withdrawals.

### Selected synthetic trace

The following prefixes are from the final focused Owner-election controls. Both use explicit Basic. Florida's applied ordinary and funding markers were `FL-BASIC-SPOUSAL-SUCCESSOR-ORDINARY-WITHDRAWALS-V1` and `FL-BASIC-AUTHORIZED-SURVIVOR-FUNDING-V1`. Michigan had neither. Full synthetic identifiers are in the ignored test log.

| Plan / stage | Revision | Editable → frozen input digest | Requested → frozen death | Accepted UUID before → after | Ledger UUID / schema |
| --- | ---: | --- | --- | --- | --- |
| Florida `05830f87`, wizard creation | 2 | `9647a5dc` → same | Both Survive → same | None → `82797c3b` | Not opened / snapshot 1 |
| Florida, draft entered | 2 | `9647a5dc` → same | No request → Both Survive | `82797c3b` → same | Not opened / snapshot 1 |
| Florida, Death Apply | 3 | `8248d7e7` → same | SPOUSE 2033 → same | `82797c3b` → `d29affdb` | Not opened / snapshot 8 |
| Florida, explicit Recalculate | 6 | `e8900339` → same | SPOUSE 2033 → same | `d29affdb` → `d41a4094` | `d41a4094` / 8 |
| Florida, final-year refusal | 7 | `1b9663d0` → `e8900339` | SPOUSE 2035 → SPOUSE 2033 | `d41a4094` → same | `d41a4094` / 8 retained |
| Florida, Open saved version | 2 | `e8900339` → same | No request → SPOUSE 2033 | None → `d41a4094` | `d41a4094` / 8 restored |
| Michigan `03b97bbb`, explicit Recalculate | 6 | `c8d8525c` → same | SPOUSE 2033 → same | `9e42e9c1` → `cdb03c70` | `cdb03c70` / 1 |
| Michigan, Open saved version | 2 | `c8d8525c` → same | No request → SPOUSE 2033 | None → `cdb03c70` | `cdb03c70` / 1 restored |

## Saved results and ledger correction

`ApplicationController.restoreProjectionSnapshots` reads Current and Baseline references from the saved manifest and validates and reconstructs the referenced immutable components. A verified Current that matches deterministic inputs yields **Original projection restored from saved results.** A mismatched input graph can instead report outdated results. `MainWindow.observeProjectionRestoration` refreshes asynchronously on the FX thread when the plan and restoration operation still match. The restore refresh uses accepted caches, without initiating a new financial calculation. Ordinary navigation to the ledger does not emit the restore message. Explicit successful recalculation clears restored mode and updates the status. The test uses the real JavaFX window around the controller file API so it does not automate the OS file picker.

Before F4, the ledger remembered the selected UUID for every role. After saving the displayed Current as Baseline and explicitly recalculating, the old UUID stayed available. On refresh the ledger selected the old object now labeled Baseline, although the controller had accepted a new result. The pre-fix test hit that mismatch. This does not explain an incorrect **Current (accepted)** label in the supplied screenshot, because the reproduced wrong selection was labeled **Baseline**. The correction recognizes a previous Current choice as a role subscription and uses the new Current UUID. Explicit historical choices still track the snapshot, and disappearance falls back to the first available choice. Technical information now reports the selected UUID, frozen jurisdiction and resolved mode, death scenario and year, schema and applicable policy strings. No financial routing, calculation, persistent schema or publication code changed.

## Local build and native verification

The Maven JavaFX goal names `com.daviddunn.retirementplanner.ui.MainApplication`. The project IntelliJ metadata selects Temurin 25 with `out` as the IDE project output root. Maven compiles into `target/classes`. Local IntelliJ metadata has two Maven configurations that specify `javafx:run` alone. Neither configuration lists an explicit compile goal, and the configuration used for the native observation remains unknown. No checked-in per-user launch configuration was identified. `javap` verifies the F3 funding string and `survivorFundingPolicy()` in Maven's compiled `CompleteProjectionSnapshot` and the `retainedOrdinarySpousalOwnership` call in its compiled `RetainedProjectionSnapshot`. The existing `target/retirement-planner-0.91.0.jar` dates to October 29 and lacks the F3 method, marker, resolver call and ledger classes. That JAR on its own could not have displayed the ledger in the screenshot. Verifying the class source of each affected class can distinguish stale or mixed class loading. The same HEAD can describe different uncommitted builds. Process inspection did not identify an Aledrix main JVM, and direct OS command-line inspection was unavailable.

1. Close the test app normally. In IntelliJ verify the configuration launches `MainApplication` from this project with Java 25. Build the project and launch a fresh process. For a Maven launch, build with the project's bundled Maven and project-local offline repository first, then use the configured JavaFX goal. Avoid reusing the identified older packaged JAR.
2. For deterministic runtime verification, pause on a breakpoint in the launched application. In Evaluate Expression, inspect `MainApplication.class.getProtectionDomain().getCodeSource().getLocation()`, `CompleteProjectionSnapshot.class.getProtectionDomain().getCodeSource().getLocation()` and `RetainedProjectionSnapshot.class.getProtectionDomain().getCodeSource().getLocation()` using fully qualified classes as needed. Verify the expected project output and Java 25. Evaluate `CompleteProjectionSnapshot.class.getMethod("survivorFundingPolicy")` to distinguish the older artifact. Use `javap` on the actual resolved artifact to check the Schema 8 resolver call. Keep local paths out of shared screenshots.
3. Create a synthetic two-IRA plan, explicitly select Florida and Basic, choose the election, apply the death scenario and press **Recalculate Projection**. Confirm **Projection updated.** Open Technical information and record the frozen jurisdiction/mode, death, applied policy, schema and UUID. Both death directions should select Schema 8 under the controlled inputs.
4. Save/Open and compare the restored UUID before explicitly recalculating again. Confirm the restoration message is replaced and the new accepted UUID is selected when reopening the ledger. Check a refused run preserves the prior UUID with the retained-input label. Verify an explicit Baseline selection remains deliberate.
5. If the native issue persists, provide only the synthetic trace tuple and the artifact type or a redacted class-source description. No private plan is needed. Completing this retest remains necessary for C5/F3 native acceptance.

## Verification

Java 25 and the project-local offline Maven repository were used serially. The focused desktop log `target/r4-d5f4-focused.log` records synthetic plan and accepted UUIDs, requested and frozen input digests, death, mode, state, election, route and ledger selection. The selector includes the new JavaFX workflow and existing spousal-admission, ledger, wizard, view-navigation and Roth historical lifecycle tests. Existing lifecycle tests cover both Swap directions. Early test attempts exposed a wizard control lookup issue, the role-selection defect and a test assumption that Save As preserves Java object identity. Save As preserves the result UUID. Final tests compare UUIDs.

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Final focused | 62 | 0 | 0 | 0 | 0 |
| Unchanged bounded | 5,955 | 0 | 0 | 35 | 0 |

The bounded log is `target/r4-d5f4-bounded.log`. The selector SHA-256 remained `57773544baf77622609b4d2700d64e4da8e3252b4637dd27ca50c616d05eaad9`. All 23 Stage5D comparison and seven Stage5D coordinator tests passed.

## Modeling Policy Documentation Impact

Reviewed both living reports. F4 clarifies provenance presentation and supplies a synthetic reproduction of legacy execution outside Florida Basic. It neither changes a modeling policy nor extends a certified admission boundary. The Schema 1 evidence limit and F3 exact funding-policy revision are preserved. The acceptance and approved future SEP/SIMPLE policy entries remain unchanged. [Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md)

## Checkpoint and privacy

The checkpoint remains gated on native confirmation using the actual loaded artifact and frozen diagnostic tuple. All test files and settings were synthetic. F4 changes `AccountProjectionLedgerView.java` and adds `SpousalProjectionDesktopProvenanceTest.java` and this report. Tracked and untracked whitespace, relative links and privacy checks passed. Final `main` and `origin/main` are at the baseline, with 20 modified tracked files, 32 untracked paths and an empty index. No private saved plan was opened.
