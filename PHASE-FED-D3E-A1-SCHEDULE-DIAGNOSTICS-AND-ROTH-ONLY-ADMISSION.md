# FED-D3E-A1 — Schedule diagnostics and Roth-only admission

## Scope and repository baseline

Started on `main` at `1acc33c7f8ed9bc8e787bfcf229679e20aa57f26`, matching local `origin/main`, with an empty Git index. The existing tracked FED-D3D and FED-D3E implementation, tests, documentation and unrelated AGENTS.md change were present. The untracked files were the D3D integration, Save Fix and save failure audit reports, the D3E implementation report and the D3E survivor RMD audit. The approved D3D Save Fix and D3E financial implementation were preserved. Only synthetic plans were used. The initial bounded selector SHA-256 matched `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`.

The predecessor audit reproduced the native warning “Spousal IRA RMD treatment unavailable (2033). Apply an explicit version-1 Roth conversion schedule for federal-only survivor execution.” It also reproduced a different Joint and Last Survivor Table refusal with no Traditional decedent account. [Admission audit](PHASE-FED-D3E-SURVIVOR-RMD-ADMISSION-AUDIT.md) · [FED-D2](PHASE-FED-D2-SURVIVOR-ROTH-CONVERSION-INTEGRATION.md) · [FED-D3E](PHASE-FED-D3E-ROTH-401K-FEDERAL-ONLY-MODELED-DESTINATION.md) · [D3D Save Fix](PHASE-FED-D3D-SAVE-FIX.md)

## Reuse-first implementation

- `FederalRetirementIntegration.requireFederalOnlySuccession` retains the guard `request != null && request.isEnabled() && !RothConversionRequest.usesVersionedExecution(request)`. The editor continues committing drafts through Apply. Supported scheduling, source eligibility and RMD cutoff policies use the existing FED-D2 execution. Neither absent nor disabled requests trigger the guard.
- The guard returns `SpousalIraRmdUnavailable` with dedicated reason `ROTH_CONVERSION_SCHEDULE_REQUIRED`. Its message identifies the applied conversion and directs the user to apply a disabled request or apply a start/end-year schedule. `MainWindow` uses the existing centered refusal dialog with title **Roth Conversion Schedule Required**. The modeled death year remains available through `year()` and is omitted from this message. Other RMD and linkage refusals retain their existing titles and messages.
- The federal Roth succession path in `SpousalIraRmdPolicy` conditions decedent Traditional chronology and table admission on actual covered decedent Traditional IRA, original Rollover IRA, or applicable Traditional employer exposure. It uses the canonical financial-exposure predicate, which includes prior-year and previously paid RMD evidence. This preserves refusal for a zero current balance with a positive prior-year minimum base, while permitting a dormant zero-balance account with no obligation.
- The age-based death-year policy stamp and annual dispatch are preserved for historical replay. Survivor obligations, opening evidence validation, employer/IRA grouping and all existing calculations remain in the existing paths. The correction applies within the already supported federal Roth succession composition. It does not add new account compositions or change C5 opening transfer, funding, tax or receipt logic. Schemas 16–19 retain their contracts, and state-enabled admission retains its existing conditions.

## Modeling Policy Documentation Impact

The modeling policy, DOC-1 reconciliation and backlog record the version-1 guard, Apply requirement, separate direct rollover, exposure-based decedent admission checks and genuine Traditional table refusal. This correction introduces no new financial policy or schema. Native Windows acceptance remains pending and FED-D3F remains deferred.

## Native Windows acceptance checklist

1. Use a synthetic Basic/OFF household with the modeled Roth 401(k) owner dying in 2033, a linked survivor Roth IRA and an active legacy elective conversion. Recalculate. Verify the schedule dialog title, its Apply instructions, and retention of the previous result.
2. Uncheck conversions without Apply and verify the saved legacy request still refuses. Apply the disabled draft and verify a 2034 nontaxable rollover. Re-enable the legacy request and apply to reproduce the dedicated refusal. Apply valid fixed and bracket-fill v1 schedules as appropriate. Verify only eligible Traditional conversions enter taxable income.
3. Repeat under both inheritance elections and death directions. Verify the 1960/1971 birth-year gap and 2040 death with sufficient cash for survivor Medicare. A Roth-only decedent should project. Add a covered decedent Traditional IRA requiring the unsupported Joint and Last Survivor Table and verify the existing RMD refusal.
4. Save As, close and reopen a successful older-age result, verify Schema 19 history, overwrite and confirm the adjacent backup. Verify both Swap directions and PDF and CSV exports using frozen results.

## Financial and persistence verification

The $350,000 zero-return Roth-only fixture conserves principal and produces zero conversion income, AGI and owner RMD under null, disabled legacy, disabled v1, fixed v1 and bracket-fill v1 requests. An enabled legacy request still refuses with the dedicated reason. The mixed fixture independently targets $5,000 under the fixed schedule and $66,500 under the 12% bracket-fill schedule. The latter combines the $50,400 Single taxable-income ceiling and $16,100 deduction with zero indexing and no other income, for $5,800 federal tax. Skip and Permanent Stop do not treat the Roth rollover as an RMD. Each fixture uses original source authority.

The funded 1960/1971 age-gap case transfers the $350,000 balance and accounts separately for survivor Medicare. A positive decedent Traditional balance and a zero current balance with positive opening RMD evidence both restore the existing unsupported-table refusal. Full account and financial graph comparisons exercise the production 50-state catalog, including Florida, Michigan, Arkansas, Alabama and California, with state tax disabled and guarded state adapters.

The desktop path verifies that a conversion draft is separate from the applied request, that Apply commits a disable, and that applying enabled legacy settings retains the previous successful UUID. The existing centered modal tests verify the new title and that other refusals retain the generic title. Disk tests exercise both ordinary and older-age Schema 19 scenarios with an applied disabled request through Save As, fresh controller reopen, overwrite and adjacent backup, both Swap directions, and frozen PDF/CSV export. The focused fixture refinement passed all seven targeted age-gap, desktop and disk cases. The initial scratch run used an unfunded older-survivor fixture and did not answer the existing account-creation prompt on re-enable. The final fixture funds Medicare separately and responds to the prompt.

The final focused run completed with 290 passed, zero skipped, failures or errors. It covered FED-D2 scheduling, C5 and D3E execution, federal-only RMD grouping and funding, JavaFX, frozen replay and transactional persistence. The final log is `target/fed-d3e-a1-final-focused.log`. The seven-case refinement log is `target/fed-d3e-a1-refined.log`. Maven ran offline under Java 25 using IntelliJ's bundled distribution and the project-local repository.

The final unchanged bounded run passed 6,198 tests with 35 skipped, zero failures and zero errors (6,233 total), Maven exit 0. It passed the prior state-enabled, Schema 16–19 and RMD-first controls. The selector SHA-256 matched `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9` before and after execution. Log `target/fed-d3e-a1-bounded.log`.

## Delivery status

Ready for native Windows acceptance. Only synthetic plans and temporary test repositories were used. No private plans were opened. The whitespace check passed, the Git index is empty, and branch and upstream still point to the baseline commit. No staging, commits, pushes or cleanup occurred. FED-D3F awaits native acceptance.
