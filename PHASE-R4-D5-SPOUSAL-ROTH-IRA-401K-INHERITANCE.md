# R4-D5 spousal Roth inheritance

## Status and checkpoint

**Blocked pending an eligibility and chronology decision.** No production, test, schema, account, or central policy changes were made. The user-approved Roth tax simplification remains in force. It does not establish who can inherit an original Roth account or whether and when employer assets may be distributed and rolled over.

Started with a clean worktree and empty index on `main`, matching local `origin/main` at `ae652e63a186a8a0091417c0c22d9166388ceda7`. That checkpoint contains DOC-1/DOC-1A and follows accepted R4-D4 at `856be76`. Only this report is new.

## Federal rule verification

- A sole surviving spouse can treat a qualifying inherited Roth IRA as their own. A Roth IRA owner has no lifetime minimum. Retaining beneficiary treatment can trigger post-death distribution rules. These are distinct legal treatments. The approved product scope models only the own-account option and assumes qualified tax-free withdrawals without reconstructing actual five-year history. [IRS Publication 590-B](https://www.irs.gov/publications/p590b) · [IRS Publication 559](https://www.irs.gov/publications/p559)
- A surviving spouse may roll an **eligible** distribution from a qualified plan to a Roth IRA under the applicable surviving-spouse rules. Publication 575 separately permits eligible designated Roth distributions into a Roth IRA. A qualifying direct designated Roth-to-Roth IRA rollover does not itself create taxable conversion income. A nonspouse beneficiary transfer has distinct receiving-account restrictions. A Roth tax label supplies neither beneficiary status nor proof that a distribution is eligible or available on a particular date. [IRS Publication 575](https://www.irs.gov/publications/p575) · [IRS Topic 413](https://www.irs.gov/taxtopics/tc413)
- Roth IRAs and designated Roth accounts have no lifetime owner RMD under the current rules. The designated Roth change applies beginning in 2024, subject to prior-year transition rules. Beneficiary obligations remain possible, and a required distribution cannot be rolled over. The new route should be limited to supported years and facts that establish what principal is available. [IRS RMD FAQs](https://www.irs.gov/retirement-plans/retirement-plan-and-ira-required-minimum-distributions-faqs) · [IRS designated Roth transition guidance](https://www.irs.gov/retirement-plans/employee-plans-news) · [IRS Publication 575](https://www.irs.gov/publications/p575)

## Material missing evidence

| Requirement | Existing input or behavior | Conclusion |
| --- | --- | --- |
| Original Roth IRA spouse entitlement and effective own-account treatment | `RothIRA` records original owner/balance. `AccountDialog` beneficiary-relationship input belongs to external inherited IRA metadata. The traditional household election expresses a different policy | No original source attestation establishes sole spouse rights. Applying an independent modeled assumption would need explicit approval |
| Roth 401(k) direct rollover eligibility, timing and mandatory exclusions | `Account.supportsRetirementParticipantFacts` permits participant facts on `ROTH_401K`, but separation and retirement dates describe employment. `confirmedPostRbdDirectRollover` expresses pretax post-RBD treatment | Facts do not establish this Roth transfer |
| User entry and round trip | `AccountDialog.updateForAccountTypeChange` exposes the confirmation only for `TRADITIONAL_401K`. `RetirementParticipantFactsEditor.value` emits null for hidden confirmation fields. Its help explicitly specifies the remaining pretax balance and an own traditional IRA | Reusing the wire field would silently change its meaning and is not durable through normal Roth editing |
| Original and receiving occurrence | `RothConversionDestinationService` establishes a destination for conversion requests. The existing traditional 401(k) rollover event records a source, survivor, effective date and amount for traditional IRA treatment | Neither proves a Roth receiving occurrence or a Roth transfer authorization. An existing Roth IRA in the portfolio alone is insufficient |

The input gap is material even if one assumes all later Roth cash distributions are qualified. Two synthetic plans with identical stored fields could represent different sole-beneficiary rights, different administrator-approved transaction dates, or different amounts eligible for direct transfer. The established traditional election cannot disambiguate those Roth cases.

## Current code boundaries

- Original Roth IRA and Roth 401(k) positions retain their original `Account.getOwnership` as source identity. `RetirementOwnershipResolver` and `SpousalIraRmdPolicy` currently authorize the certified traditional cases. `SpousalInheritanceAdmission.requireSafeLiveFallback` protects Florida Basic normal live fallback, and the traditional-policy completeness and membership checks can refuse an exposed unresolved deceased Roth occurrence. Versioned R3 admission also distinguishes a truly empty inventory from a source-bearing death. The generic compatibility/analysis arithmetic can carry original positions without certifying Roth succession.
- `ProjectedPortfolio` operates on projected occurrences and returns. A future rollover must debit the actual remaining projected source, credit a proved receiving position and enter exactly once relative to yearly growth. Simply excluding a deceased holding would lose value. Simply crediting a receiving Roth IRA while retaining the original available principal would double it.
- `ProjectedWithdrawalAllocator` and `IncomeSourceAttribution.withdrawal` already distinguish Roth cash from taxable pretax cash. Successor cash attribution requires valid ownership evidence. Relabeling an original owner or treating a transfer as a withdrawal or conversion would break this boundary.
- `ProjectedPortfolioRothConverter` and `RothConversionEligibilityPolicy` select ordinary Roth IRA destinations under owner rules and restrict pretax conversion sources. Roth succession authority must be separate from R3 scheduling and R4 traditional successor authorization. It cannot create conversion rights for employer-origin traditional rollover principal.
- `CompleteProjectionSnapshot`, `RetainedProjectionSnapshot` and the applied evidence reader distinguish the original IRA-family schema 12 and combined traditional schema 13. Their replay must stay unchanged. Existing employer events do not carry a Roth destination reference, so adding Roth facts to a traditional event would be ambiguous. Frozen PDF and Results Summary must show only the applied transaction and identity restored with the result.

## Approval requested

**Recommended: approve a narrow, optional per-source Roth succession confirmation.** Require the applicable survivor entitlement and separately confirm Roth employer direct transfer availability, supported effective date, absence or verified satisfaction/exclusion of mandatory amounts, and an existing same-survivor Roth IRA destination. Bind confirmation to that source occurrence and modeled event so changes to owner, death date or destination invalidate it. Missing or conflicting information continues to refuse. No automatic account creation, generalized beneficiary planner, or change to the traditional election is needed.

Approve or revise this proposed timing before coding: constrain the first revision to supported current-rule years and model Roth own treatment and a verified eligible direct rollover **at opening January 1 of the year following modeled death**. Restrict access before that effective date, require an admitted plan or custodian timing assertion, and refuse any obligation or restriction at that date that the model cannot settle. January 1 is a proposed projection convention, not a legal deadline. Confirm whether the initial route should require an existing survivor Roth IRA for employer transfers. An original spouse-owned Roth IRA can retain its own occurrence without such a destination.

If new inputs are undesirable, an alternative is to approve an explicitly labeled sole-spouse modeling assumption for **Roth IRA only**, select its effective date, and leave Roth 401(k) refused. Neither option repurposes the traditional plan confirmation.

For a future approved combined revision, apply Roth authority alongside the selected traditional calculation, not as a replacement for it. Freeze a separately versioned Roth policy and actual source/destination events, preserve both old dispatches, and require independent replay of amounts, balances, receipt and transfer identities. Choose a new retained schema only if necessary to distinguish those events and protect the old identities.

## Synthetic acceptance controls for the approved design

These are proposed oracles, not observed R4-D5 execution.

| Control | Expected result |
| --- | --- |
| Original Roth IRA of $100,000 and independently owned survivor Roth of $40,000 | With zero return and draws, both original occurrences remain traceable and total Roth principal remains $140,000 at succession. No taxable receipt, spending cash or lifetime Roth RMD. Repeat both death orders and both traditional elections |
| Two eligible Roth employer occurrences of $30,000 and $20,000, plus survivor Roth IRA of $40,000 | Debit each original source and credit the proved destination once. Destination $90,000, sources $0, no spending cash, conversion or taxable rollover income. Repeat with missing permission and verify last success remains |
| Same transfer at a uniform 5% annual return, zero draws | Closing combined value $94,500. Transfer cancels at household level, and growth applies once |
| Add Roth assets to the established mixed traditional fixture | Preserve the independent $10,000 decedent IRA, $20,000 employer plan and $10,000 survivor IRA minimums. Roth movement contributes zero to those minima and AGI. Fixed/bracket conversion receipts go to the right survivor Roth destination under Continue/Skip/Permanent and applicable R4 election |
| Funding and history | Use insufficient cash so actual Roth and pretax draws can be reconciled to closing balances and taxable receipts with Medicare and tax funding. Save/Open, Save As, two-way Swap and export frozen PDF. Reopen original schema 12 and 13 without reinterpretation. Reject altered source, destination, transfer amount or policy after rebuilt bindings |

Native Windows acceptance remains pending implementation. It should exercise these controls, compare prior traditional results and confirm a Roth refusal leaves the previous successful graph available.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither requires edits at this gate. Roth inheritance remains approved future scope and no new restriction or calculation was put into execution. After implementation and native acceptance, update the account/succession, Roth tax and history sections, and resolve only the entitlement/timing/provenance questions actually addressed. Record the new refusal criteria, source-level arithmetic and retained replay evidence at checkpoint review. The qualified-distribution assumption remains independent of the proposed evidence requirement.

## Verification and privacy

Only synthetic automated fixtures and repository evidence were used. No personal plan or settings were opened. No production or test file was edited. Nothing was staged, committed or pushed.

Focused existing tests selected `CombinedSpousalExecutionTest,RolloverIraSpousalExecutionTest,RolloverIraHistoricalBoundaryTest,SurvivorIraRothExecutionTest,SpousalLiveAdmissionSafetyTest`. IntelliJ bundled Maven ran offline with the project-local repository and exited 0. There were 87 passes, zero failures, zero errors and zero skips. These check existing behavior and history. No bounded run was started because the implementation gate stopped the phase before a financial change. Both Git whitespace checks and a separate untracked-report whitespace check passed.