# R4-D5B — Spousal Roth inheritance implementation gate

**Blocked pending approval of durable account identity.** The approved Roth financial policy is sufficiently specific to design the execution. The existing account model cannot bind an employer-plan authorization to the selected receiving occurrence across ordinary edits and reopen using the identifiers it already has. Production execution, UI, persistence and regression fixtures remain unchanged.

## Repository baseline

The branch is main tracking origin/main at ae652e63a186a8a0091417c0c22d9166388ceda7. The accepted R4-D4 checkpoint 856be76 is an ancestor. The index and tracked working tree started clean. Both DOC-1 documents exist. The preexisting untracked [R4-D5 blocker report](PHASE-R4-D5-SPOUSAL-ROTH-IRA-401K-INHERITANCE.md) and [R4-D5A audit](PHASE-R4-D5A-AUTOMATIC-ROTH-ACCOUNT-AUDIT.md) were used as evidence and preserved.

## Federal rules and approved assumptions

The IRS describes own-account treatment for a sole surviving spouse beneficiary of a Roth IRA. The product assumes that sole entitlement and own-account election on the bounded Roth IRA route. The January 1 following-death effective date is the approved projection convention. Death-year Roth IRA principal must remain invested and unavailable for spending or conversion until that date. [IRS Publication 590-B](https://www.irs.gov/publications/p590b)

An eligible designated Roth distribution can be directly rolled into a Roth IRA. The plan's permission and available distribution date must be established, and any required distribution must be excluded. The lifetime Roth RMD exemption does not eliminate possible post-death requirements. For an initial whole-remaining-balance route, require affirmative per-source confirmation that the surviving spouse qualifies, the plan permits the direct transfer at the modeled opening date and the full modeled remaining balance is eligible. Refuse a known or uncertain mandatory amount that affects that balance. The approved tax-free distribution simplification applies separately. [IRS Publication 575](https://www.irs.gov/publications/p575) · [IRS RMD FAQ](https://www.irs.gov/retirement-plans/retirement-plan-and-ira-required-minimum-distributions-faqs)

## Account identity blocker

- Account and the Roth constructors persist the display name, owner and opening balance with subtype information. They have no stable account identity. AccountDialog reconstructs an edited row and AccountsView commits it through AccountPortfolio.replaceAccount. The portfolio replaces the object at the existing index. Removal and additions also change which account occupies an index. JSON reopening reconstructs objects. [Account](src/main/java/com/daviddunn/retirementplanner/domain/financial/Account.java) · [Account portfolio](src/main/java/com/daviddunn/retirementplanner/domain/financial/AccountPortfolio.java) · [Accounts editor](src/main/java/com/daviddunn/retirementplanner/ui/dialogs/AccountDialog.java) · [JSON repository](src/main/java/com/daviddunn/retirementplanner/persistence/JsonRetirementPlanRepository.java)
- Attaching the new confirmation to the Roth 401(k) would associate it with that serialized source. It would still need to bind the actual survivor Roth IRA selected at confirmation. The existing conversion allocator scans for the first eligible same-owner Roth IRA and stores no durable destination in the conversion request. Frozen occurrence references are useful for proving historical attribution within an immutable account list. They supply no durable identity when the live list changes. [Conversion allocator](src/main/java/com/daviddunn/retirementplanner/domain/roth/ProjectedPortfolioRothConverter.java) · [Retained snapshot](src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java)

**Synthetic counterexample from the existing data model.** Put two ordinary survivor Roth IRAs at the tail of the portfolio with the same name, owner and zero opening balance. Confirm a rollover to the first, remove that first row and append an ordinary Roth IRA with the same saved fields. The second original account now occupies the selected slot, and the serialized Roth rows and source fields can be identical to what they were at confirmation. A comparison by index, display name, serialized row or whole-plan fingerprint can accept a different legal destination. An object reference cannot survive Save/Open. Adding a balance to the fingerprint also invalidates unrelated balance edits and fails to distinguish equal accounts. This is a representational counterexample. No new transaction was executed.

## Smallest proposed compatibility change for approval

Add optional, immutable linkage identifiers only on an original Roth 401(k) source and ordinary Roth IRA destination that participate in an explicit rollover confirmation. Mint them during confirmation, preserve them for ordinary name and balance edits, and clear them for type or owner changes. Removal followed by addition creates a new identity. Apply must bind both identifiers, owners, modeled death and effective dates and the plan and mandatory-exclusion attestations. Live admission recomputes the first eligible survivor destination and requires its identifier to match the confirmation. Duplicate linkage identities, missing identity, changed chronology or changed evidence require reconfirmation. Preserve omitted properties on legacy inputs and avoid assigning new identities while reopening or replaying historical plans. This adds scoped persistence and edit semantics without requiring global account UUIDs, account locks or generated-account classifications.

Alternatives are a user-approved flow that invalidates every affected attestation through all live portfolio mutation paths, with separate guarantees for Save/Open and Save As, or a revised attestation that authorizes any future first eligible survivor Roth IRA. The latter would change transaction authorization and needs explicit approval. A broad account UUID migration is disproportionate.

## Execution and provenance after approval

Keep original Roth IRA successor rights independent of the traditional election. Preserve the actual source occurrence while exposing its effective survivor ownership only from the following January. Carry that authority through ordinary withdrawals, tax funding, receipt attribution and reporting. Leave Roth balances outside lifetime RMD groups.

Use a distinct Roth employer opening transfer, independent of R3 scheduling, R4 conversion sources and traditional employer rollover accounting. Debit the original occurrence and credit the first eligible survivor-owned ordinary Roth IRA before annual growth. Retain the event's occurrence-level source, destination, original owner, recipient, date, amount and evidence. Apply existing annual growth once across the resulting portfolio. Emit neither spending cash nor a conversion or taxable receipt. Keep the ordinary Roth conversion selection path in place.

Give the Roth route its own applied identity and preserve schemas 12 and 13. The current retained traditional rollover evidence describes the distributing occurrence and survivor. It lacks the receiving Roth IRA occurrence and distinct Roth transfer authority. If the existing schema cannot validate a separate Roth event without weakening old dispatch, use a new version. Require independent replay of frozen account rows and evidence, then compare transfers, complete annual balances and taxable and cash receipts. A matching household total or hash cannot distinguish the wrong receiving account.

## Independent controls and refusal inventory

These are arithmetic expectations for later execution tests. No new automated tests ran at the implementation gate.

| Synthetic control | Independent expected result |
|---|---|
| Original Roth IRA 100,000 and survivor Roth IRA 40,000, zero return | Distinct closing balances 100,000 and 40,000. No death-year access to the deceased account. Following January survivor access. No income or RMD from succession |
| Employer Roth 50,000 and destination 40,000, 5% return during transfer year, no draws | Opening transfer leaves source 0 and destination 90,000. Year-end destination 94,500. Household principal only increases by 4,500 of growth |
| Mixed traditional obligations | 202,000 / 20.2 = 10,000 deceased IRA. 404,000 / 20.2 = 20,000 deceased employer plan. 246,000 / 24.6 = 10,000 independent survivor IRA. Roth succession adds zero to these obligations and to federal AGI |
| Shared rollover and conversion destination, zero growth | Opening 40,000 plus 50,000 direct rollover plus 20,000 eligible pretax conversion gives 110,000 before withdrawals. Only 20,000 enters conversion income. Neither transfer creates spending cash |

Keep unsupported cases on the existing refusal paths. The future route should explicitly refuse missing or stale confirmation, missing survivor Roth IRA, wrong owner or subtype, unresolved mandatory amounts, conflicting dates or entitlement, external inherited Roth IRAs, retained Roth beneficiary treatment, third-party succession, Roth 403(b) and uncertified multiple deaths. No new refusals were implemented here.

## Modeling Policy Documentation Impact

Reviewed the [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Both continue to describe spousal Roth succession as future scope. Neither needs an edit at this gate. After implementation and native acceptance, update account ownership and inheritance, Roth tax and history disclosures and reconcile the employer authorization, chronology, identity and refusal evidence. Preserve the certified traditional behavior and the approved Roth tax simplification.

## Native Windows acceptance pending implementation

1. Check both modeled death orders and traditional elections for Roth-only and mixed estates. Verify interim Roth IRA funding is unavailable and its principal survives to the following January.
2. Confirm a supported Roth 401(k) rollover. Check exact destination, single growth, separate RMDs and convergence of spending, tax and Medicare funding. Exercise all R3 policies, fixed and bracket-target requests and R4 traditional successor conversions.
3. Rename a participating account, change an owner, change the death year and remove or replace the destination. Verify material changes require reconfirmation and a refused calculation preserves the prior result and UUID.
4. Exercise Save/Open, Save As, both Swap directions, historical PDFs and independent replay. Reopen prior schema 12 and 13 results and reject tampered new transfer evidence.

## Verification and privacy

No production or test files changed. No focused or bounded Maven suite was run because execution stopped at the identity gate. No personal plans were accessed. Tracked and cached whitespace checks passed. The report was separately checked for links and trailing whitespace. No files were staged or committed.
