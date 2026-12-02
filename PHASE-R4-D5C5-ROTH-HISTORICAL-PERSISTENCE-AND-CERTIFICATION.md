# R4-D5C5 — Roth historical persistence and desktop certification

## Status and repository baseline

Automated implementation pending native Windows acceptance. The normal Florida Basic desktop controller now selects the scoped Roth succession route and accepts its result only after retained snapshot validation independently reconstructs the financial graph.

Main tracked origin/main at ae652e6. R4-D4 checkpoint 856be76 remained in history. The index started empty. The tracked R4-D5C through C4 source changes and all untracked predecessor reports, tests and components were preserved. The original roadmap report is PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md. No private saved plan was opened.

## Applied execution and retained schema

Retained schema 14 carries FL-BASIC-SPOUSAL-ROTH-SUCCESSION-EXACT-GROWTH-V1. The schema and the applied provenance marker must agree. Roth own-account records bind a frozen occurrence to its original owner, survivor, modeled death year, following-January effective date and actual opening principal. Employer transfer records bind both frozen occurrences, the full source-specific authorization including both durable linkage IDs, date, actual amount, source principal before and after debit, and destination principal before and after credit. The full eligible remaining source is moved under the approved mandatory-exclusion attestation. Frozen account order drives exact residual growth.

The separate traditional policy field identifies the independently selected family scope, treatment and death-year execution mode. Existing annual traditional employer, beneficiary and death-year evidence is carried alongside Roth evidence. R3 schedule and R4 successor source authority continue using their existing distinct stamps. The Roth exact-growth allocator applies under schema 14. Schemas 12 and 13 and earlier retained versions still use their existing replay dispatch and retain their original financial meanings.

## Independent replay and atomic desktop acceptance

CompleteProjectionSnapshot restores the input graph and runs the authoritative Roth succession engine using the frozen account inputs and authorization. It captures the replay into a fresh schema 14 graph and compares the whole retained value. That comparison checks actual transfer and ownership events, account-level annual balances, traditional distributions, receipts, conversion amounts, taxes, Medicare and funding. The replay derives the actual transfer from the projected source balance. Rebuilding a binding around a fabricated transfer does not make it valid.

ApplicationController dispatches to Roth succession for financially exposed original Roth sources belonging to a decedent in the Florida Basic modeled horizon. It publishes only after a successful calculation, certified snapshot construction and chart restoration. The connection uses the existing acceptance transaction and stale-run checks. Refusals do not fall through to generic execution. A stale destination test preserves the prior accepted UUID after removing and replacing the receiving Roth IRA.

## Results, History and PDF

The existing Results Summary and frozen PDF paths use the complete snapshot's inheritance disclosure. Schema 14 disclosure names the original Roth IRA and both owners, the effective owner date, actual employer source and receiving IRA, transfer date, transferred amount and tax-free classification. It also identifies the applied Roth and traditional scopes and the death-year access and growth assumptions. Retained data drives the description. Merely configured transfer intentions do not appear as executed events.

## Synthetic oracles and lifecycle

- Mixed engine and retained cases preserve the 40,000 death-year traditional distribution total. The pre-existing independent inputs imply 202,000 / 20.2 = 10,000, 404,000 / 20.2 = 20,000 and 246,000 / 24.6 = 10,000.
- The zero-growth shared destination component control verifies that 40,000 opening principal plus 50,000 Roth transfer plus 20,000 taxable conversion gives 110,000 closing value. Only the conversion contributes the 20,000 to AGI. The isolated transfer control closes at 94,500 after 5% growth on 90,000.
- Exact-growth tests cover rounding stress, asset order, zero and depleted occurrences, and severe loss refusal. The Roth IRA following-January spending test retains original lineage and shows a 1,000 tax-free receipt attributed to the survivor.
- Desktop mixed cases exercise both death directions and traditional elections, Save As, reopen, both Swap directions and PDF export. The owner case retains versioned R3 scheduling and R4 source authority and independently restores the executed 20,000 conversion.
- Retained event tampering alters amount or destination and chronology, with rebuilt existing policy bindings. Independent replay rejects the fabricated result. The policy-marker mismatch and invalid receiving occurrence after live edits are also covered. The focused tests exercise schema 12 and 13 historical compatibility. The equality check covers the entire annual graph, though there is no separate mutation test for every annual field.

## Source inventory

C5 changes ProjectionEngine and its RothSuccessionExecutionEvidence and SpousalIraRmdPolicy, RetainedProjectionSnapshot, CompleteProjectionSnapshot and ApplicationController. It adds RothSuccessionHistoryTest. Results Summary, the PDF exporter and file/Swap infrastructure reuse their existing frozen disclosure and snapshot interfaces. Earlier C through C4 source established the linkage, effective ownership, annual computation and confirmation workflow.

## Refusals and limits

The new applied route is bounded to normal deterministic Florida Basic, a supported modeled death and following year, original Roth IRA own treatment, and original Roth 401(k) transfers with valid source-specific full-eligibility evidence. It does not support retained or external beneficiary accounts, Roth 403(b), third-party arrangements, an unresolved mandatory amount, incompatible plan terms or chronology, stale or duplicate identity, or a missing survivor Roth IRA destination. Traditional combinations require independently supported traditional treatment. The existing tax-free Roth planning assumptions are retained.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and the [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither certified-capability entry was edited while native acceptance is pending. After acceptance, update the main sections for ownership and distributions, traditional and Roth succession, and historical compatibility. Reconcile approved versus implemented status, following-January access, confirmation and linkage, supported traditional composition, exact-growth scope and schema 14 in the companion report. Retain the approved Roth tax simplifications and distinguish frozen authorizations from legal verification.

## Native Windows acceptance checklist

1. Run both modeled death directions with original Roth IRAs and both traditional elections. Verify the death-year funding restriction and following-January survivor access without a new account.
2. Confirm a Roth 401(k) against an existing recipient-owned ordinary Roth IRA. Verify the displayed date, source and destination, actual transfer and zero taxable rollover. Rename a participating account and then separately change or replace the destination. Confirm compatible edits preserve eligibility and invalid ones require confirmation.
3. Compare the mixed RMD amounts and R3/R4 results, spending, tax funding and Medicare. Check exact allocation under positive return and verify the destination can receive taxable conversions separately.
4. Save, reopen, Save As, swap both ways, select prior history and export a frozen PDF. Compare old schema 12 and 13 results. Verify later edits do not change the old PDF or accepted balances.
5. Introduce stale authorization or an unsupported account. Confirm refusal preserves the prior accepted result and identifier.

## Privacy and change control

Verification used synthetic fixtures exclusively. Nothing was staged or committed. R4-D6 was not started.

## Automated verification

The first final focused run passed 47 tests and exited 0. The first bounded run used the unchanged selector, ran 5,952 tests and exited 1 with 5,916 passed, one failure, zero errors and 35 skips. ProjectionSnapshotPersistenceTest.rolloverCertificationRejectsForgedEconomicsAndKeepsLastAcceptedOnRefusal exposed a refusal type mismatch. The new route correctly refused an unconfirmed Roth 401(k) but returned a generic IllegalArgumentException. The engine now preserves the existing typed SpousalIraRmdUnavailable boundary, with the original message detail and cause, and retains cancellation checks for the new route. No test expectations or exclusions changed.

The corrected focused run exited 0 with 48 passed, zero failures, zero errors and zero skips. The bounded retry exited 0 with 5,952 total, 5,917 passed, zero failures, zero errors and 35 established skips. Both bounded runs used the unchanged target/r2a4-suite-selector.txt with IntelliJ bundled Maven, Java 25 and the project-local offline repository. Both previously intermittent Stage5D cases passed. The original failed run remains recorded in target/r4-d5c5-bounded.log and the retry in target/r4-d5c5-bounded-retry.log.

Tracked and cached Git whitespace checks passed. The untracked report's relative links resolved and its whitespace and privacy checks passed. Main and origin/main remain at ae652e6, with an empty index.
