# UI-MODE-A — Planning Mode & State Taxes

## Scope and preservation

Starting branch `main`, HEAD `125032f53fb610534dd4589a20d548fc5a7ed3d4`. The index was empty. The original 51 paths comprise 18 tracked modifications and 33 untracked files. They include the R4E-B bounded NIIT and taxable account changes, R4E-C federal mixed-account and succession work, controller, reports, tests, documentation, historical audits and patches. See the [initial inventory](target/ui-mode-a-a0f3b59c-8016-4d6c-a1fc-1fd7a161dd36/initial.txt) and [SHA-256 manifest](target/ui-mode-a-a0f3b59c-8016-4d6c-a1fc-1fd7a161dd36/hashes.csv). The pre-existing diffs in ProjectionEngine, FederalRetirementIntegration, ApplicationController, Results, PDFs, retained evidence and persistence belong to the starting tree. UI-MODE-A did not edit any of those files.

No staging, commit, tag, push or history change. R4E-C remains pending owner acceptance. R4E-D and analyzer restoration were not started.

## Workspace and configuration

**View → Planning Mode & State Taxes** is immediately after Assumptions. It uses the existing workspace frame, radio menu group, focus restoration, Close action and Results navigation. The scroller stacks the two columns below 940 logical pixels. The footer stays visible. A colored left edge marks the selected radio card and a dashed outline identifies focus. The summary describes the editor selection. Earlier Results and history retain their own calculation evidence.

| Original location and control | Binding and current presentation |
|---|---|
| Assumptions financial calculation mode and explicit legacy selection | The two radio cards edit the existing plan mode. The explicit selection action is retained for missing modes. Application Settings still holds the new-plan default. |
| Application Settings state/local checkbox | The treatment dropdown controls the same application preference through the existing settings service, worker, update operation and repository. Its initialization and default are unchanged. The settings dialog preserves this value when saving other preferences. |
| Assumptions State of Residence | Same plan jurisdiction, required validation, help, stored choice and existing alphabetical inventory. OFF uses the original broader inventory and keeps the selected state. Turning taxes back on keeps a stored choice even outside the normal list. |
| Assumptions Basic estimator | Existing collapsible editor with planning rate, Social Security, pension/annuity, traditional distribution and Roth conversion inclusion, starting deduction, indexing, reference suggestions, restore, review, draft and revert actions. |
| Assumptions detailed settings | Existing Arkansas low-income election, Alabama pension review, legacy state rate and local rate. The state rate does not override the production calculator. The stored local rate is not an extra projected local tax. StateTaxAssumptions rejects effective-rate overrides in this release. No new override was added. |

The Assumptions screen keeps filing status, federal growth and future rate adjustment, household, survivor, inheritance, Social Security, economic, timeline and estate inputs. The guided creation wizard retains its existing residence step.

### Legacy plans

| Explicit mode | Shared preference | Displayed state treatment | Federal NIIT |
|---|---|---|---|
| Basic | OFF | State Taxes OFF | Not modeled |
| Basic | ON | Basic State Estimator | Not modeled |
| Advanced | OFF | State Taxes OFF | Existing supported sources |
| Advanced | ON | Detailed State Calculations | Existing supported sources |

Mode switching keeps ON or OFF and uses the existing legacy compatibility interpretation. OFF hides calculation inputs without clearing the residence or stored settings. Only the applicable estimator or detailed controls appear when ON. For an old plan with no explicit mode, the editor identifies the implicit selection and retains the legacy ON route until a mode is explicitly chosen. A resolved Basic display alone does not establish estimator routing. No refusal changes the selection.

### Independent plans

The four legacy combinations cannot represent detailed Michigan with federal NIIT OFF. Under the approved compatibility approach the **Independent Tax Policy** section reads the version, state mode and NIIT setting directly from the saved policy. The residence is still editable. The legacy cards are hidden and disabled, and the independent policy cannot be replaced by a legacy edit. The separate application preference remains accessible as ON/OFF for legacy plans. It still controls the existing residence inventory and application features that consult that preference. It does not determine independent projection tax choices.

All six persisted combinations of OFF, ESTIMATOR and FIFTY_STATES with NIIT OFF or ON are retained. Persistence does not imply admission. Independent detailed execution is limited to Michigan, estimator with NIIT ON is unsupported, and existing source and scenario restrictions still apply. There was no independent-policy switch or dedicated NIIT editor to relocate. Existing estimator edit restrictions still apply, including the controller's resolved Basic requirement.

### Apply, cancel and lifecycle

The two screens share the original Assumptions edit session. Both footers disclose that Apply or Cancel covers both screens. Navigation alone keeps drafts. File Save and Save As collect pending edits through the existing validation sequence. Cancel restores the loaded plan and preference. The estimator keeps its own Review and Apply, Save Draft and Revert workflow. Apply mode or residence changes before reviewing an estimate for that saved residence.

A preference write waits for durable settings acknowledgement before modifying the plan. A failed write retains the draft. A preference-only change does not mark the plan modified or trigger a fresh projection. The existing mode-change path marks the plan modified and prompts for a new projection. Other plan edits retain the existing refresh path. Settings and plan files remain separate writes. Saving a plan does not embed the global switch in the plan.

The positive NIIT round trip exposed a UI issue. The shared form rebuilt unchanged Social Security dates from ages during Apply, moving two December 31 dates to January 1. Desktop Apply now reuses the original sources for unchanged claiming ages after validation. Edited ages still use the original date calculator. No projection rule changed.

## Changes in this phase

Java paths below are relative to `com/daviddunn/retirementplanner/` in their respective source roots.

| Production file | Responsibility |
|---|---|
| `application/settings/ApplicationSettingsService.java` | Save only the existing shared flag through the existing settings update path |
| `ui/MainWindow.java` | Navigation, preference acknowledgement, shared save and unsaved-edit messaging |
| `ui/settings/ApplicationSettingsDialog.java` | Remove the relocated checkbox and avoid overwriting the preference |
| `ui/views/AssumptionsView.java` | Reuse the draft, validation and fields, preserve untouched elections |
| `ui/views/PlanningModeView.java` (new) | Cards, dropdown, conditional settings, summary and compatibility display |
| `src/main/resources/css/assumptions.css` | Theme-aware radio card selection and focus |

Test files under `src/test/java/com/daviddunn/retirementplanner/ui/` are `ArkansasProjectionFailureUiTest.java`, `MainWindowViewNavigationTest.java`, `settings/ApplicationSettingsUiTest.java`, `views/AssumptionsLayoutTest.java`, `views/AssumptionsViewTest.java`, `views/BasicStateTaxEstimatorPaneTest.java`, `views/CalculationModeUiTest.java`, `wizard/SpousalProjectionDesktopProvenanceTest.java` and new `views/PlanningModeViewTest.java`. This report is the only additional repository document. Local logs, snapshots and disposable verification helpers are under ignored `target/`.

## Evidence

Maven 3.9.9 from IntelliJ IDEA Community Edition 2025.2.6.2 ran offline under Java 25 with `-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`. The preliminary 109 checks were separate. The [focused run](target/ui-mode-a/focused.log) passed **204 of 204**, zero skips, across 19 classes. Its selector was

```text
Assumptions*Test,CalculationModeUiTest,ApplicationSettingsUiTest,MainWindowViewNavigationTest,ArkansasProjectionFailureUiTest,BasicStateTax*PaneTest,IndependentTax*Test,BoundedNiit*Test,MixedFederal*Test,PlanningMode*Test,BasicEstimatedLiveProjectionTest,ApplicationSettingsServiceTest
```

The [additional production round trips](target/ui-mode-a/roundtrip.log) exercised JavaFX preference changes and Cancel/Apply, controller Save, Save As, new plan and Open with isolated settings. All 12 passed using copies of five R4E-C files, a Basic/OFF mixed plan and six independent variants. The helper reloaded the shared editor for each controller-opened plan. It compared frozen inputs, estimator and independent policy and checked that preference-only writes did not dirty the plan.

### Financial and historical equivalence

The financial oracle was a direct evaluation of each saved fixture before editing compared with a separately loaded copy after changing and restoring the mode through the editor, saving and reopening. The production financial code is unchanged. The comparison uses canonical frozen inputs, estimator values, annual snapshot equality, version and input digest for controller projections, and estimator digest and retained annual evidence for Basic estimates. Generated identifiers and timestamps are excluded. The original numerical assertions remain in the certified tests.

| Scenario | Evidence |
|---|---|
| Basic/OFF | Mixed plan retains the 2040 $72,000 RMD and $4,280 federal income tax with NIIT omitted. |
| Basic estimator | California accepted 4% estimate, $1,800.95 state tax and annual schema 21. |
| Advanced/OFF and mixed succession | The 18-product worksheet retains $72,000 RMD and AGI, $4,280 federal income tax and existing V9 composition. Both death directions and inheritance elections remain covered. |
| Advanced detailed | Arizona retains $5,020 federal and $1,097.50 state income tax. |
| Positive bounded NIIT | $218.88 NIIT remains on the supported federal path. |
| Michigan Advanced/ON succession | The original 2033 unsupported-policy-or-account refusal and detail are preserved. No automatic fallback. |
| Independent Michigan | Detailed pension calculations with NIIT OFF remain executable for the supported fixture. Policy persistence is checked separately for all six combinations. |

The annual and fixture checks cover income, MAGI, federal/state/local tax evidence, NIIT, RMDs, conversions, spending, tax funding, ownership, succession, balances, growth and ending asset and estate values where applicable. MixedFederalRestorationTest exercises production Save As, Save, another Save As, Open and both swaps. BasicEstimatedLiveProjectionTest covers saved estimates and swaps with detailed history. IndependentTaxPolicyPersistenceTest and BoundedNiitHistoryTest retain the independent and federal historical controls. CalculationModeUiTest checks the original annual mode descriptions. Results, ledger, charts, PDF paths and historical readers were left untouched.

### Certified bounded regression

The first [bounded run](target/ui-mode-a/bounded.log) recorded 33 errors in a single desktop class. Its fixture accessed the removed calculationMode field by reflection. The test now navigates to Planning Mode, selects the Basic radio card and uses the relocated residence and Apply controls. All original financial assertions remain. [SpousalProjectionDesktopProvenanceTest](target/ui-mode-a/spousal.log) then passed 33 of 33 in isolation. No production changes followed the 204-test focused run.

The [certified selector](target/r2a4-suite-selector.txt) SHA-256 remains `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Both bounded invocations used the original selector as the Maven test filter.

The [final bounded run](target/ui-mode-a/bounded-final.log) exited 0 with BUILD SUCCESS. [Class reconciliation](target/ui-mode-a/reconciliation.log) confirmed identical test, failure, error and skip counts for every one of the 696 predecessor classes. PlanningModeViewTest adds nine passing cases.

| Run | Total | Passed | Skipped | Failures | Errors |
|---|---:|---:|---:|---:|---:|
| R4E-C bounded | 6,805 | 6,770 | 35 | 0 | 0 |
| UI-MODE-A bounded | 6,814 | 6,779 | 35 | 0 | 0 |

All 51 initial file hashes match. The final scope contains six production files, nine test files and this report. `git diff --check` returned 0 and the index remains empty.

The unfiltered suite was not rerun in this phase. R4E-C documents two pre-existing StateTaxPerformanceAuditTest benchmark fingerprint failures reproduced on the R4D archive. That test and the certified selector are unchanged. The bounded result does not certify the unfiltered suite.

### Visual inspection

The [ten application previews](target/ui-mode-a/previews/) were captured from the JavaFX MainWindow scene after layout pulses with actual application themes. [Side-by-side sheet](target/ui-mode-a/contact.png) · [Six additional views](target/ui-mode-a/detail/) · [Additional contact sheet](target/ui-mode-a/detail.png)

| Workspace | Light | Dark |
|---|---|---|
| Basic + OFF | [Light](target/ui-mode-a/previews/LIGHT-basic-off.png) | [Dark](target/ui-mode-a/previews/DARK-basic-off.png) |
| Basic + estimator | [Light](target/ui-mode-a/previews/LIGHT-basic-on.png) | [Dark](target/ui-mode-a/previews/DARK-basic-on.png) |
| Advanced + OFF | [Light](target/ui-mode-a/previews/LIGHT-advanced-off.png) | [Dark](target/ui-mode-a/previews/DARK-advanced-off.png) |
| Advanced + detailed | [Light](target/ui-mode-a/previews/LIGHT-advanced-on.png) | [Dark](target/ui-mode-a/previews/DARK-advanced-on.png) |
| Assumptions | [Light](target/ui-mode-a/previews/LIGHT-assumptions.png) | [Dark](target/ui-mode-a/previews/DARK-assumptions.png) |
| Independent Michigan | [Light](target/ui-mode-a/detail/LIGHT-independent.png) | [Dark](target/ui-mode-a/detail/DARK-independent.png) |
| Estimator expanded and scrolled | [Light](target/ui-mode-a/detail/LIGHT-expanded.png) | [Dark](target/ui-mode-a/detail/DARK-expanded.png) |
| Compact layout | [Light](target/ui-mode-a/detail/LIGHT-compact.png) | [Dark](target/ui-mode-a/detail/DARK-compact.png) |

Initial captures exposed stale JavaFX frame contents and a residence selection issue during list refresh. The final checks wait for layout and assert actual mode, treatment index and residence. Both themes show the expected controls and readable labels. The compact 820 × 650 layout uses vertical scrolling. The expanded 1160 × 840 estimator uses the original panel and full-width fields. The [width check](target/ui-mode-a/detail.log) found no horizontal overflow at either size. The synthetic previews show pending selections, including a California detailed selection. They do not establish admission. Use Arizona for the supported detailed calculation check. Local preview artifacts are build output and may be removed by cleaning target.

### Boundaries

| Changed by UI-MODE-A? | Answer |
|---|---|
| Projection engine logic | NO |
| Financial calculations or modeling policies | NO |
| Calculation admission, refusal or precedence | NO |
| State calculators or Basic estimator formulas | NO |
| NIIT calculations or source coverage | NO |
| Calculation authorities or discriminators | NO |
| Persistence schemas or financial field interpretation | NO |
| Historical replay, frozen rules or canonical digests | NO |

## Owner-operated Windows acceptance

**Pending.** Use copies of the synthetic files below from [target/r4ec/acceptance/](target/r4ec/acceptance/). Record the initial application preference and restore it afterward. Use File → Open for each copy, then View → Planning Mode & State Taxes. Choose the mode first, select the treatment, check residence and choose Apply Configuration if there are edits. Return to Results Summary and choose Recalculate Projection for each check. An earlier saved result can remain visible until recalculation.

| Copy to open | Mode and treatment | Verify |
|---|---|---|
| `all18-owner/input.json` | Basic, State Taxes OFF, Florida | 2040 RMD $72,000, federal income tax $4,280 and no modeled NIIT. |
| `basic-estimator/input.json` | Basic, Basic State Estimator, California | Expand the estimator. Keep the accepted 4% inputs. If editing, use Review and Apply. Check $1,800.95 state tax. |
| `all18-owner/input.json` then `all18-beneficiary/input.json` | Advanced, State Taxes OFF, Florida | All 18 products across 20 account occurrences. Check the same 2040 RMD and federal tax and inspect the subsequent owner and beneficiary treatment. |
| `advanced-arizona/input.json` | Advanced, Detailed State Calculations, Arizona | Check $5,020 federal and $1,097.50 Arizona tax. |
| `positive-niit/input.json` | Advanced, State Taxes OFF | Check $218.88 federal NIIT and $49,686.88 federal tax. |
| `funded-owner/input.json` | Advanced, State Taxes OFF | In 2040 check Brokerage spending $12,434.80, tax funding $2,840 and ending balance $84,725.20. |
| `michigan-reported-owner/input.json` and `michigan-reported-beneficiary/input.json` | Advanced, Detailed State Calculations, Michigan | The existing 2033 Traditional IRA succession refusal must remain. Confirm there is no silent change to OFF. Then deliberately select OFF, confirm Michigan remains selected and recalculate the federal-only case. |

- [ ] Open the new View item, tab through controls, switch both directions with taxes ON and OFF, and check the dropdown and federal NIIT summary.
- [ ] Select Michigan, turn state taxes off, navigate away and back, then Cancel. Check that selections revert and no saved results change.
- [ ] Check that only the relevant settings appear. Confirm that switching modes retains the estimator and Arkansas election. Inspect the separate Review and Apply action.
- [ ] Confirm Assumptions contains no relocated editors. Exercise the timeline, economic, household, Social Security, federal and estate fields. Check both footers' shared draft behavior.
- [ ] Use Apply, Save, Save As, close and reopen. Check that residence and mode travel with the plan and the state switch follows the application. Verify that Application Settings retains the new-plan mode default with no duplicate state checkbox.
- [ ] Open a copy of the [independent Michigan detailed/NIIT OFF fixture](target/ui-mode-a/independent-michigan-niit-off.json). Confirm the active policy summary, absence of legacy mode editing, and unchanged policy after changing the separate application preference. Reopen a legacy plan and verify the preference.
- [ ] Compare Results and saved Current/Baseline history after an editor change and after recalculation. Exercise history Swap in both directions.
- [ ] Repeat the display checks in Light and Dark at a compact size and maximized. Check dropdown text, scrolling, focus indicators, footer visibility and Windows display scaling.

**Recommended next step** — complete this native checklist and record owner findings before any separate R4E-C certification decision.
