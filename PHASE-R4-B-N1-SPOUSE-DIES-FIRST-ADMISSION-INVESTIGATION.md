# R4-B-N1 · Spouse Dies First admission investigation

## Executive finding and baseline

**MISLEADING_REFUSAL_PROVENANCE.** The reported stack reaches the normal deterministic version-1 projection entry point. The observed exception originates at the outer R3 scheduling admission check, before R4-specific source checks, annual age/destination validation, RMD calculation or any conversion. Confirmed Florida and resolved Basic plus the normal controller dispatch reduce the failure to the modeled-death branch of that check. The observed configuration does not establish which underlying R2 request condition failed. The native plan was not inspected.

**IMPLEMENTED_AND_TESTED.** The engine now gives a specific modeled-death admission message for that Florida Basic branch. No admission permission, calculation, UI modal behavior, or persistence shape changed. Synthetic supported cases pass the same controller boundary, including with either source scope. A synthetic final-year death reproduces the legitimate outer refusal in both scopes. The exact user's native plan result remains subject to native retest.

The initial `main` HEAD and local `origin/main` tracking ref both resolved to `1980cf8105c49762aee5556c134d580c1c7e5593`. The preceding commits were `43f4dda` and `2bedb55`. The worktree contained the existing unstaged R4-B code and tests and untracked R4-A and R4-B reports and new source/test files. They were preserved. The index was empty, both initial whitespace checks passed, and the comparison baseline is 5,822 passes, zero failures/errors and 35 skips, plus the separately reported final replay controls.

## Exact branch and route

The original `ProjectionEngine.projectNormalWithRothScheduling` admission at the reported line 347 threw if any of these expressions was true.

| Predicate | Inputs and result for the reported path |
| --- | --- |
| `!RothConversionRequest.usesVersionedExecution(request)` | Requires a nonnull enabled request and nonnull R3 scheduling, with supported version enforced by request construction. The controller uses that same predicate on the same detached request to select this method. It cannot be false at dispatch and true at the engine check under the observed synchronous path. |
| `arkansasValidation != null \|\| arkansasProduction` | Guard against a controlled Arkansas engine. The normal controller field is the normal engine. Florida normal refresh bypasses the Arkansas controlled workflow. |
| `!supportsVersionedRothScheduling(plan)` | Checks Florida jurisdiction and resolved `FinancialCalculationMode.BASIC`. If both pass, an effective first death in or before the inclusive final year requires `requestsAppliedSpousalIraRmd(plan)`. That request test is an OR across Owner IRA, Owner 401(k) rollover, Beneficiary IRA and Beneficiary 401(k). |

`SpousalIraRmdPolicy.requested` requires a spouse, a matching nonnull plan-level inheritance election, a first death **strictly before** the final modeled year and a matching original account family belonging to the deceased. Owner employer also requires a positive current balance. The R3 outer check includes the final year, so a death exactly there can refuse despite a valid account and Owner election. An Owner selection with only living-survivor sources, no applicable election or no matching source family can also yield the same outer failure. This is a request predicate. It does not validate opening RMD evidence, basis, RBD, future participant facts or sole-spouse legal disposition. Those checks happen after route selection. The native report does not identify which request prerequisite was absent.

The financial mode is distinct from `StateTaxAssumptions.calculationMethod`. The outer check uses jurisdiction and `FinancialCalculationPolicy.resolved(plan)`, which uses an explicit plan mode when present and otherwise derives Basic except for the existing annuity case. The state method (simplified estimate versus effective-rate override) is preserved through Apply and is not an operand of the outer gate. If “Basic” described a UI tax setting rather than the actual resolved financial mode, the native resolved mode remains a fact to confirm.

`ResultsSummaryView.applyDeathScenario` maps the displayed `Spouse Dies` to `DeathScenario.SPOUSE_DIES`, validates year and survivor claiming age, and copies existing economic assumptions, including the inheritance election, tax, withdrawal, projection start, and state tax assumptions. Its callback installs the new assumptions, marks the plan modified and calls `MainWindow.refreshAllViews`. `refreshProjectionViews` invalidates the current cache before calling `ApplicationController.getCurrentProjection`. The controller freezes the newly applied input, reconstructs the request and financial mode from that document, and calls the same normal API before and after Apply when version-1 scheduling is active. No lifetime context, analyzer, or stochastic economic path is introduced by this edit. The captured stack supports this trace. The Apply callback does not alter the Roth request. The shared controller test checks its object identity, and the JavaFX control test verifies no plan mutation before Apply. There is no new Cancel control.

The R4 source field is not consulted by the original line-347 predicate. An absent source policy preserves original-only semantics. An explicit `VERSION_1_SURVIVOR_OWNED_IRA` that passes the R3 gate must additionally pass `supportsSurvivorIraConversionSources` or receive the separate `SurvivorIraConversionSources.Unavailable` refusal. Beneficiary and employer-only schedules cannot gain source rights under R4-B. Date, 59½, actual capacity and destination are checked later for any positive successor debit. No balance requirement was introduced to characterize the R3 failure.

## Native versus synthetic comparison

| Input or outcome | Passing R4-B reverse fixture | Reported native run | N1 controller and UI reproductions |
| --- | --- | --- | --- |
| Jurisdiction / mode / state method | FL / explicit BASIC / simplified | FL / Basic reported / state method UNKNOWN | FL / explicit BASIC / simplified |
| Execution | Direct `projectNormalWithRothScheduling` | Same API through current projection refresh | Same API selected by controller from frozen request, with separate JavaFX Apply test |
| Direction and year | `SPOUSE_DIES`, 2040 | `SPOUSE_DIES`; year UNKNOWN | Controller 2030 (accepted), 2032 (final-year refused). UI 2034 (accepted), 2037 (final-year refused) |
| Inheritance election | Explicit Owner | UNKNOWN | Explicit Owner. Employer-only and missing original decedent source also checked separately |
| Version and schedule | Enabled version 1, annual 2040–2041, Continue | Version 1 reported; enabled inferred from controller dispatch; window, frequency and policy UNKNOWN | Enabled version 1, Continue, 2031 or 2035 window |
| R4 value | `VERSION_1_SURVIVOR_OWNED_IRA` | UNKNOWN | Explicit and absent in controller controls. The UI Apply case preserves an existing absent R4 value |
| Original survivor IRA / successor IRA | No original Primary traditional IRA. Original Spouse IRA $808,000 | UNKNOWN | Controller Primary original balance zero, Spouse IRA $100,000. UI zero original Primary IRA, Spouse IRA $100,000 |
| Employer accounts | None | UNKNOWN | None in matching cases. Separate R2 employer Owner fixture passes R3 admission but refuses R4 |
| Destination | Primary survivor Roth; zero-balance original Spouse Roth | UNKNOWN | Controller has Primary survivor Roth. UI original-only case requires no successor destination |
| RBD, age and effective date | Decedent June 1960, first age-75 distribution year 2035, April 2036 RBD. Surviving Primary born July 1965, age over 59½ in 2041, owner effect January 2041 | UNKNOWN | Matching controller case is pre-RBD, decedent June 1968 and survivor July 1964, effective January 2031. Final-year refusal occurs before any such membership |
| Mandatory opening evidence | 2040 prior December 31 $808,000, same-year paid zero, preceding years affirmed | UNKNOWN | Opening pre-RBD control has no applicable decedent obligation. Tests preserve original history when the edited plan refuses |
| Result | $808,000 ÷ 20.2 gives $40,000 death-year RMD, zero successor conversion that year and $20,000 in following year | Outer failure before financial execution | Supported original-only $0 successor conversion. Explicit R4 $20,000 to the Primary Roth, taxable to Primary from original Spouse occurrence. Refused edits preserve the accepted snapshot |

The prior fixture is `SurvivorIraRothExecutionTest.postRbdDeathPaysDeathYearMinimumBeforeReverseDirectionSuccession`. The synthetic JavaFX test fires the real Results Summary Apply button and wires the production-style plan update and controller refresh. It records the propagated refusal instead of opening a blocking MainWindow modal. The separate controller tests check both frozen R4 source values and replay. Native presentation is still an acceptance step.

## Classification and repair scope

- **EXPECTED_UNSUPPORTED_REFUSAL** applies to demonstrated final-year and missing-decedent-source cases, and to separate excluded R4 beneficiary/employer-only routes. Later R2/R4 exceptions remain distinct.
- **MISLEADING_REFUSAL_PROVENANCE** applies to the generic Florida Basic message for the modeled-death gate. The diagnostic now explains which route prerequisites to check. The existing MainWindow generic projection-unavailable modal remains the same, including its concise content and developer-visible stack. No raw stack is shown in the modal.
- **INCORRECT_ADMISSION** was not reproduced. The passing supported fixtures use the same admission route, including a refresh after a death-scenario edit. No admission widening is justified by the available native facts.
- **EXISTING_BEHAVIOR_PRESERVED** covers original-only versus explicit R4 ownership, beneficiary exclusion, employer minimums and rollover, Michigan/Advanced gates, RMD-first timing, R3 policies, tax/funding/Medicare, frozen history and last success. There is no new financial algorithm or retained format. After failure the edited plan inputs remain committed, while the last accepted snapshot remains available as history.

Phase production diff is limited to the death-branch diagnostic in `domain/projection/ProjectionEngine.java` and a message constructor in `domain/roth/RothConversionRequest.java`. Tests extend `domain/roth/SurvivorIraRothExecutionTest.java` and `ui/charts/ProjectionPdfExportTest.java` under the existing source tree. The report is the only new phase document.

## Verification

| Java 25 Maven run | Passed | Failures | Errors | Skips | Exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Focused admission, R2/R3/R4, controller, UI Apply, replay and PDF | 257 | 0 | 0 | 0 | 0 |
| Established bounded selector | 5,831 | 0 | 0 | 35 | 0 |

The bounded suite includes eight N1 cases and the additional R4 mandatory-debit tamper case previously run outside the R4-B bounded build. The two late N1 domain cases were compiled for the bounded build after focused test compilation. Both Stage 5D cancellation tests passed. Skips match R4-B by class and count. Logs are `target/r4bn1-focused.log` and `target/r4bn1-broad.log`. Both Git whitespace checks exited 0 and the index remained empty.

## Native Windows retest

1. In a synthetic Florida Basic plan, retain a successful both-survive projection using an enabled R3 version-1 request and original-only sourcing. Verify the Spouse owns a traditional IRA and that the plan selects Spouse as Owner.
2. In Results Summary select Spouse Dies and a year with a following modeled year, choose valid survivor claiming age, then Apply. Verify refresh completes and the request remains original-only. Explicitly adopt R4 and use a valid Primary Roth; verify successor conversion begins no earlier than the following January and uses the original Spouse occurrence and Primary taxable receipt.
3. Move the death to the final modeled year. Apply and confirm the existing projection-unavailable modal and the retained successful snapshot. The domain diagnostic now identifies the supported spousal inheritance prerequisites. Leave drafts unapplied in a separate check.
4. For the reported run, record only non-sensitive facts: resolved mode, modeled first death and final calendar years, inheritance election, deceased account family, and whether R4 source scope was selected. Compare with the matrix before assigning a specific underlying cause.

**BLOCKED_PENDING_APPROVAL.** R4-B remains pending native retest. R4-C is outside this investigation.
