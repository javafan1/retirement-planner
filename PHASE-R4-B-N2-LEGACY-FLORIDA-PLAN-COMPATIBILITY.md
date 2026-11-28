# R4-B-N2 · Legacy Florida plan admission

## Summary and baseline

**DIAGNOSTIC_ONLY.** The reported stack reaches the Florida Basic modeled-death branch of the normal version-1 scheduling gate. This is before R4 source policy, Roth destination, early-age, opening RMD and other execution checks. The legacy-format synthetic plan with an actual original Spouse traditional IRA, an explicit election, and a 2033 death in a horizon through 2055 admits both Owner and Beneficiary. No persistence normalization or financial admission change is justified. The original native predicate failure remains unconfirmed because the frozen runtime facts were unavailable and no personal files were inspected.

**IMPLEMENTED_AND_TESTED.** The existing R2 request predicate now exposes its first failed prerequisite for each of the four routes. The same reason determines the existing boolean admission. The modeled-death `SchedulingUnavailable` carries an immutable diagnostic in memory. It displays no extra data in the modal, emits no additional logs, and persists no fields. A synthetic document differing only in the decedent's subtype reproduces the outer refusal under each election. This is a discriminator test, not a diagnosis of the private plan.

The starting HEAD and local `origin/main` tracking ref were both `1980cf8105c49762aee5556c134d580c1c7e5593`. The preceding commits were `43f4dda` and `2bedb55`. The index was empty. The R4-A/B/N1 files and R4 implementation/test changes were already unstaged or untracked. They were preserved. The comparison baseline was 5,831 passed, zero failures and errors, and 35 skips.

## Loading and projection trace

`JsonRetirementPlanRepository.readBytes` validates explicit state fields and deserializes the original JSON bytes, preserving numeric tokens. It validates household references and saved role ownership. Its validation-only tree removal of analyzer and projection metadata does not mutate the document passed to the mapper. There is no root financial plan version branch, account alias rewrite or automatic R4 adoption. `ApplicationController.open` installs the repository result and restores its historical associations. `getCurrentProjection` freezes and reconstructs a detached execution input, including the financial mode, account portfolio, nested spousal election and request. The version-1 request selects `ProjectionEngine.projectNormalWithRothScheduling` before and after Results Summary Apply. See the N1 report for the automated JavaFX Apply and failure preservation controls.

`AssumptionsView.readValidated` builds an explicit versioned inheritance election from the chosen toggle and saves it inside economic assumptions. The MainWindow callback installs the new assumptions. Results Summary death Apply copies the existing economic assumptions, preserving the already applied election. A Results Summary change cannot itself confirm a draft Owner or Beneficiary choice from another editor. Missing election remains null; it does not acquire a legal assumption on Open. Frozen input reconstruction retains the selected version and treatment.

The outer gate requires enabled validated R3 version 1, Florida, resolved Basic, and the normal context. If effective first death is at or before the final modeled year, it also requires at least one recognized R2 route. `SpousalIraRmdPolicy.requestFailure` checks the route election, state, resolved mode, represented spouse, effective death, a following modeled year, and matching original source type and owner. Only the Owner employer branch requires a positive balance at this request gate. R2 legal and funding checks still follow route request. The phase does not convert missing or unknown qualification into approval.

## Legacy and fresh field matrix

| Field | Older encoding and restoration | Fresh/control encoding and restoration | Admission relevance and native knowledge |
| --- | --- | --- | --- |
| Plan version and ID | No root version. Optional ID absent in synthetic legacy load | Current Save assigns an ID. Both reconstruct the same financial inputs | ID has no request effect. Native field UNKNOWN |
| Household | Primary and spouse remain represented | Same two people | Spouse presence is required. Native spouse is reported |
| Birth dates | Existing `birthDate` values preserved. Synthetic Primary June 1960 and Spouse June 1962 | Same dates | Used for later R2 timing. Native dates UNKNOWN and unnecessary to share |
| Start / length / final | Explicit 2033 start and 23 inclusive years survive round trip. An omitted or null start follows the existing `LocalDate.now()` compatibility path | Explicit 2033 / 23 / 2055 | Gate reads frozen start year + length − 1. Reported native final 2055 and death 2033; internal frozen values awaiting diagnostic |
| Death scenario / year | Present `SPOUSE_DIES` and 2033 restore unchanged. Omitted death assumptions retain their old default | Same explicit values | Effective death is used. No analyzer context is introduced by applying death |
| Inheritance version and election | Present versioned Owner or Beneficiary survives. Missing or explicit null remains no election | Explicit version 1, matched by case | Both elections independently admit in the synthetic fixture. Native both tried; exact frozen field UNKNOWN |
| Financial mode / state | Missing mode resolves Basic for this no-annuity fixture; explicit FL retained | Explicit BASIC and FL, same simplified method | The N1 modeled-death diagnostic implies resolved Florida Basic. No state-rate method test at this gate |
| Account subtype and owner | `accountType: traditional`, owner `PRIMARY` or `SPOUSE`; same class and owner after Open | Same exact discriminator and owner | Deceased original `TRADITIONAL_IRA` recognized. Native actual discriminator and owner slot UNKNOWN |
| Account occurrence and original owner | Portfolio order preserved; new runtime objects after loading | Same portfolio position. Retained references identify occurrences | Original owner, not name or destination, controls the request |
| Balances | Synthetic $50,000 Primary original plus $100,000 original Spouse IRA. Values retained | Same | No positive traditional IRA balance requirement at outer gate. Native balances not needed |
| Participant facts and inherited flags | Missing participant facts restore UNKNOWN. `TraditionalIRA` carries no inherited-account record | Same effective unused participant facts. Explicit inherited subtype is separate | No participant attestation inferred; native values UNKNOWN |
| R3 request, window and policy | Enabled version 1, 2035 single-year Continue survives unchanged | Same | Controller selects normal API. Native exact years and policy UNKNOWN |
| R4 source policy | Absent `sourcePolicy` stays absent | Source scope unset in matched controls; explicitly adopted R4 has its own later gate | Neither absence nor a disabled explicit preference changes R2 request recognition. Native value UNKNOWN |
| Roth destination | Primary Roth in synthetic comparison | Same | Not queried by the outer gate. Adding a spouse Roth cannot remedy it. Actual survivor destination is verified only at conversion |

## Subtype and refusal isolation

**SYNTHETIC_REPRODUCTION.** `Account` uses its explicit Jackson `accountType` discriminator. `traditional` creates `TraditionalIRA` and returns `TRADITIONAL_IRA`. `rollover` creates `RolloverIRA` and returns `ROLLOVER_IRA`. `inheritedTraditional` creates an explicitly inherited subtype, with separate facts and type. `traditional401k` can select a separate R2 employer route. `traditional403b` does not match these particular R2 routes. No alias mapping treats a rollover or an inherited IRA as the original traditional IRA. Ownership is restored from the separately stored `ownership` enum; display names have no standing. Unrecognized discriminator or invalid owner is a load problem, distinct from an otherwise successfully deserialized plan with a different valid subtype.

Both matched synthetic plans admit for 2033/2055 and convert $20,000 from the surviving Primary's original source in 2035. No successor conversion receipt is recorded under original-only sourcing. The legacy-format plan saves and opens with the same predicate facts and independently restored historical output. Changing the original Spouse token to `rollover` yields `NO_MATCHING_DECEASED_SOURCE` and identifies one deceased `ROLLOVER_IRA`. Restoring the token and omitting the election yields `MISSING_ELECTION`. Final-year controls yield `NO_FOLLOWING_PROJECTION_YEAR`. This isolates different causes behind N1's shared message without speculating about the native subtype or election.

**GENUINELY_UNSUPPORTED_PLAN** applies to the synthetic subtype mismatch and missing election. The reported case has no proven subtype mismatch, missing election, shorter horizon or time-normalization defect. Neither **CONFIRMED_LEGACY_DEFECT** nor **CONFIRMED_ADMISSION_DEFECT** is established. A discriminator correction would be justified only if a supported encoding is shown to restore to the wrong class or ownership.

## Diagnostic and compatibility

`SpousalInheritanceAdmission.inspect` records represented spouse, scenario, effective year, inclusive final year, election version and treatment, per-owner traditional IRA counts, deceased account types by count and per-route first failed prerequisite. A route with `NONE` is requested. The record contains no account names, amounts, birthdays, identifiers or paths. It is attached only to the modeled-death refusal. No extra logs, no modal changes and no plan mutation.

**EXISTING_BEHAVIOR_PRESERVED.** No legacy migration, tax, RMD, Social Security, R3 timing or R4 eligibility change. Existing history identities and replay retain their dispatch. A beneficiary-held position remains excluded, and a valid employer inheritance route does not imply R4 rights. A disabled R4 request retains its fields through the existing copy and persistence controls. N1's both-scope refresh, RMD-first, source identity and failed-edit last-success controls remain in verification.

Production edits are `SpousalInheritanceAdmission.java`, `SpousalIraRmdPolicy.java`, `ProjectionEngine.java` under `domain/projection`, and `domain/roth/RothConversionRequest.java`. Added tests extend `domain/roth/SurvivorIraRothExecutionTest.java`. No loader, serializer or UI implementation changes.

## Verification

| Java 25 Maven run | Passed | Failures | Errors | Skips | Exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Focused JSON, admission, R2/R3/R4, refresh, replay and UI | 294 | 0 | 0 | 0 | 0 |
| Established bounded selector | 5,833 | 0 | 0 | 35 | 0 |
| Final legacy Apply/refresh and disabled-scope persistence controls, with the full R4 fixture class | 26 | 0 | 0 | 0 | 0 |

The bounded run adds the two matched Owner/Beneficiary cases. The 35 skips match N1 by class and count, and both Stage 5D cancellation cases passed. The last test-only assertions exercised another Apply/refresh on the reopened legacy graph and a save/load of disabled explicit R4 metadata. They ran separately on unchanged production. An initial fixture called the projection getter in restore-only mode without triggering a fresh run. The corrected test uses explicit invalidation, as in Results Summary refresh. The initial diagnostic iteration also treated a Joint cash account as a person when gathering counts. The final diagnostic counts only represented individual owners in the deceased-account breakdown. Logs are `target/r4bn2-focused-verified.log`, `target/r4bn2-broad.log` and `target/r4bn2-legacy-final.log`. Both Git whitespace checks exited 0. The index remains empty and HEAD is unchanged.

## Native retest and stop gate

1. Open a synthetic legacy-format sample with Spouse Dies 2033, a horizon through 2055, and an actual Spouse-owned traditional IRA. Apply Owner and Beneficiary in turn, refresh Results Summary and verify original-only behavior.
2. Change only the synthetic deceased source to Rollover IRA, then separately remove the election or move death to the last year. Verify the existing modal and last accepted result. Inspect the thrown `SchedulingUnavailable.inheritanceAdmission()` in the debugger and confirm the corresponding reason.
3. On the reported native scenario, inspect only that identifier-free diagnostic at the exception boundary. The useful fields are `spousePresent`, `effectiveDeathYear`, `finalProjectionYear`, `inheritanceVersion`, `inheritanceTreatment`, `spouseTraditionalIras`, `deceasedAccountTypes`, and the reason for the chosen route. Leave names, dates of birth, balances, paths and raw documents out of any exchange.

**BLOCKED_PENDING_APPROVAL.** R4-B native acceptance is pending evidence from that retest. R4-C remains outside N2.
