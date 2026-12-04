# FED-D3E survivor RMD admission warning audit

## Finding

The exact 2033 warning is a valid refusal for an **enabled legacy Roth conversion request** in the supported Basic federal-only survivor route. A null request, a disabled legacy request and a disabled version-1 request all passed. The Roth 401(k) direct rollover did not enter taxable Roth conversion execution.

A separate admission defect was reproduced. A Roth-only survivor case can inherit Traditional decedent RMD table eligibility checks despite having no Traditional decedent balance. This raises a different warning and cannot explain the exact 2033 message. The reported native plan was not inspected, so the saved scheduling state of that plan is unverified.

## Guard and call path

- [FederalRetirementIntegration.java:29](src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java#L29) checks `request != null && request.isEnabled() && !RothConversionRequest.usesVersionedExecution(request)`. It throws `SpousalIraRmdUnavailable` with `TAX_SOURCE_ATTRIBUTION_UNSUPPORTED` and the exact scheduling instruction. [RothConversionRequest.java:177](src/main/java/com/daviddunn/retirementplanner/domain/roth/RothConversionRequest.java#L177) requires an enabled request and non-null scheduling. The scheduling constructor admits version 1 and checks the year and policy; one-time requests require the start and end year to match. Beneficiary execution has a separate guard against the survivor-owned IRA source policy.
- The desktop can encounter the guard before prompting for a receiving account. `MainWindow.refreshProjectionViews` calls `RothConversionDestinationService.ownersRequiringRolloverDestination`, which calls `ProjectionEngine.supportsFederalOnlyRothEmployerSetup` and the shared admission guard. The execution path also applies it through `ApplicationController.getCurrentProjection` → `ProjectionEngine.projectFederalOnly` → `FederalRetirementIntegration.requireFederalOnlySuccession`. Both paths reproduced identical wording. [MainWindow.java:1389](src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java#L1389) · [ProjectionEngine.java:425](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java#L425) · [ProjectionEngine.java:461](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java#L461)
- FED-D2 introduced this guard in checkpoint `60853d4`. FED-D3E did not modify the guard. It added Roth employer composition to `FederalRetirementDecision`, gave it separate federal history provenance, and uses the existing C5 opening-transfer path. FED-D3E consequently exposes the existing gate to newly admitted Roth employer households. [FederalRetirementDecision.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java) · [SpousalRothOpeningTransfer.java](src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalRothOpeningTransfer.java)
- The generic prefix comes from the shared exception class. The year comes from the earliest modeled death of an owner with an exposed individual account, before the conversion guard runs. It is neither the conversion year nor evidence of an RMD. In the reproduction a 1970-born participant died in 2033 at modeled year-end age 63. The ordinary starting-age calculation would reach 75 in 2045 for a Traditional account with that birth year. The original Roth 401(k) and the receiving Roth IRA have no owner RMD. The rollover occurred on January 1, 2034. [SpousalIraRmdUnavailable.java:25](src/main/java/com/daviddunn/retirementplanner/domain/rmd/SpousalIraRmdUnavailable.java#L25) · [FederalRetirementDecision.java:32](src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementDecision.java#L32)

## Synthetic reproduction and financial impact

Use a married Basic/OFF fixture with modeled death in 2033, projection through 2034, zero return, a $350,000 original Roth 401(k) owned by the modeled decedent and a linked $0 survivor Roth IRA. Leave the elective conversion request enabled with no scheduling object. A fixed legacy request for 2034 reproduces the exact message before any transfer or projection result. No Traditional account is needed. The result is refused as a unit, so a previously accepted result may remain displayed and no partial rollover is posted.

The Java 25 scratch harness used existing compiled production classes and a synthetic fixture factory. It tested both modeled death directions and both Traditional elections, with Roth-only and mixed inventories. The mixed variant added a survivor Traditional IRA with $100,000 and $30,000 in joint reserves. All fixed and bracket-fill requests targeted 2034 with one-time scheduling and original sources.

| Saved conversion request | Roth-only result | Mixed result |
|---|---|---|
| No request | $350,000 rollover; $0 conversion | Same |
| Disabled legacy | $350,000 rollover; $0 conversion | Same |
| Disabled version 1 | $350,000 rollover; $0 conversion | Same |
| Enabled legacy, no scheduling object | Exact 2033 refusal | Same |
| Enabled v1 fixed, $5,000 | $350,000 rollover; $0 eligible conversion | $350,000 rollover; $5,000 conversion and AGI |
| Enabled v1, fill 12% bracket | $350,000 rollover; $0 eligible conversion | $350,000 rollover; $66,500 conversion and AGI |

All 40 admitted combinations had a $0 RMD and conserved the rollover amount. The eight legacy combinations reproduced the warning in both setup preflight and direct execution. The bracket result is an observed engine output for the fixture. The tested AGI changes equaled the optional Traditional conversion only. No RMD-first calculation or cutoff setting was altered. Reproduction artifacts are `target/FedD3eAdmissionAudit.java` and `target/fed-d3e-survivor-rmd-admission-audit.log`.

## Separate Roth-only chronology defect

The federal policy constructor accepts a deceased Roth 401(k) as a qualifying source without a Traditional IRA. However, `modeledIraDeathYear` is age-based and the shared `SpousalIraRmdPolicy` applies decedent distribution-year and Joint and Last Survivor table checks to the household before filtering actual decedent holdings. With a Roth-only decedent born in 1960, survivor born in 1971 and death in 2040, the decision refused in all four direction/election combinations: “The original retirement account would require the Joint and Last Survivor Table in a modeled distribution year.” This is a false dependency for the Roth-only inventory. The probe isolates the admission decision and does not certify the rest of that older-age projection. [ProjectionEngine.java:722](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java#L722) · [SpousalIraRmdPolicy.java:233](src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java#L233) · [SpousalIraRmdPolicy.java:276](src/main/java/com/daviddunn/retirementplanner/domain/projection/SpousalIraRmdPolicy.java#L276)

## Minimal recommendations and regression tests

- Keep the FED-D2 schedule guard. If the user intended a rollover only, apply the disabled conversion setting. If the user intended a Traditional-to-Roth conversion, explicitly apply v1 with the intended dates, strategy and cutoff. Consider wording that names the *saved enabled Roth conversion* and points to both actions, without conflating the rollover with elective conversion. Avoid automatic scheduling migration, automatic disabling, or bypassing the guard when the current inventory appears to have no eligible conversion source.
- Address the independent Roth-only defect by conditioning decedent Traditional RMD chronology and divisor admission checks on actual covered decedent Traditional holdings and opening evidence. Preserve the survivor's own RMD checks, the C5 timing and identity checks, and all existing Traditional RMD-first and RMD-history cutoff behavior.
- Add a desktop saved-versus-draft control. An unapplied checkbox edit should leave the saved legacy request active; Apply should persist the disabled request, allow the following-January rollover and retain zero conversion income. Cover null, both disabled forms, legacy enabled and both v1 strategies under either election and death direction. Verify continued refusal and last-success preservation when legacy remains enabled.
- Add Roth-only older-age and age-gap admission controls and matched mixed-family negative controls where a Traditional position actually requires the unsupported table. Retain the FED-D2 Continue/Skip/Permanent Stop tests and the decedent-only resumption and survivor-owned stop cases. A financial or retained-event change must also repeat the production persistence, replay and both Swap controls.

## Native retest

1. On a synthetic copy, inspect the **applied** Roth conversion request. If the intended transaction is only the Roth 401(k) rollover, turn off elective Roth conversions and click Apply before recalculating. Keep the existing election and owner, and confirm the receiving Roth IRA linkage.
2. Confirm the 2033 modeled death and January 1, 2034 rollover in the ledger. Verify equal source debit and receiving credit and zero taxable conversion from the rollover.
3. Enable an elective conversion only if intended. Select **Use start and end year scheduling**, apply a valid v1 fixed or bracket-fill schedule, and recalculate. Check that only the eligible Traditional conversion enters taxable income.
4. If the same text appears after Apply with the saved request disabled, collect the exact saved enabled flag, scheduling presence, configured death and application build using a synthetic plan. If an older Roth-only case instead shows the Joint and Last Survivor Table refusal, track it separately.

Only this report was added outside ignored build output. No production code, repository tests, private plans or Git history were changed.
