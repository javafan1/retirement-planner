# R4-D5C — Durable Roth rollover linkage and spousal inheritance execution

## Status

**Blocked pending a decision on growth allocation for the new execution policy.** The scoped linkage design approved after R4-D5B is accepted as the implementation baseline. The new issue is a reproducible difference between reported aggregate growth and growth applied to individual accounts. Opening Roth transfers change the weights that produce this difference. Preserving the existing allocator exactly and requiring exact occurrence-level annual conservation can produce different results.

## Repository baseline

Main tracks origin/main at ae652e6. The accepted R4-D4 checkpoint 856be76 is present. The tracked worktree and index started clean. The three untracked predecessor reports were preserved. Reviewed the R4-D4 execution and provenance findings, the D5 eligibility audit, D5A account lifecycle audit, D5B identity analysis and both DOC-1 documents. No personal plan was accessed.

## Reproduction and historical impact

[ProjectedPortfolio.withGrowth](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectedPortfolio.java) divides each account balance by total account principal, rounding every weight independently to 12 decimal places before multiplying by the projected account growth. The weights need not sum to one. [ProjectionEngine](src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java) calculates its annual reported ending assets separately and carries occurrence balances into the following year separately.

I invoked the existing Java 25 portfolio allocator against compiled repository classes using a synthetic post-transfer portfolio. The original Roth 401(k) occurrence had zero principal and the destination Roth IRA, separate Roth IRA, and survivor traditional IRA had equal positive balances. There were no withdrawals or retained cash. At 5%:

| Principal per positive occurrence | Ending balance from the actual allocator | Independent opening-plus-growth result |
|---:|---:|---:|
| 100,000 | 314,999.99999998500000 | 315,000.00 |
| 100,000,000,000 | 314,999,999,999.98500000000000 | 315,000,000,000.00 |

Each one-third weight becomes 0.333333333333. At ordinary balances the discrepancy is sub-cent. The larger stress case reaches 1.5 cents before presentation rounding. These are synthetic allocator controls, not completed R4-D5C projections. The normal two-account rollover example with 50,000 moved into a 40,000 destination has one positive closing occurrence and therefore no share-rounding residual. It cannot detect this problem.

Exact new replay can reproduce an inconsistent graph if it applies the same allocator and only checks that the reproduced values match. Conversely, enforcing exact account-to-household reconciliation would reject such a graph. Changing the shared allocator would also risk reinterpreting historical balances and carrying different prior December 31 values into subsequent RMD calculations. The present [frozen replay dispatch](src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java) distinguishes the schema 12 original rollover IRA route and schema 13 combined traditional route. Those dispatches must retain their original arithmetic.

## Approval decision

Approve **exact residual allocation for the new Roth succession revision only**. Keep the existing 12-place proportional calculations for the positive occurrences except one deterministic residual recipient. Use the last positive opening account in frozen portfolio order for the remainder, with a fail-closed check for a negative resulting balance. The remainder must be the difference between aggregate account growth and actual growth assigned to the other occurrences. This binds the allocation to replayable data. Exercise negative returns, depleted accounts, several equal balances, and cent-visible stress values under the new identity. Keep the existing growth policy for old or marker-absent projections.

The alternative is to approve a disclosed reconciliation tolerance on the new policy. That would preserve current share rounding but allow a difference between occurrence balances and reported totals. It would require explicit limits and a decision about which value is authoritative for future withdrawals and replay. Exact residual allocation is preferable for the requested conservation contract.

## Approved linkage and execution design

Persist optional durable identities only on an original Roth 401(k) and an ordinary Roth IRA that participate in an explicit confirmation. Bind separate source authorization to both IDs, owners, dates, plan and entitlement assertions and full remaining-balance eligibility. Keep compatible rename and balance edits stable. Owner or subtype changes clear incompatible linkage. Deletion and recreation must produce fresh identity. If reordering changes the first eligible destination, require reconfirmation. Existing plans with absent properties will keep their original account representation.

The account-level confirmation must name the source, selected survivor and destination and show the following-January effective date. It must require affirmative plan permission, availability, spouse entitlement and full-balance eligibility, and explain that mandatory distributions cannot be rolled over. The existing receiving Roth IRA is required. Ordinary conversion destination creation remains separate.

Original Roth IRA succession changes effective ownership at the approved following January and retains the original occurrence and balance. The source is unavailable for discretionary use in the death year. A confirmed employer Roth transfer debits the full eligible projected source once at opening and credits the existing survivor Roth IRA before growth. It creates no spending cash or taxable conversion receipt. Traditional account groups, mandatory distributions and R3/R4 conversion authority apply independently. Federal Roth tax and eligibility assumptions remain as approved in the predecessor research. [IRS Publication 590-B](https://www.irs.gov/publications/p590b) · [IRS Publication 575](https://www.irs.gov/publications/p575)

Use separate versioned Roth transfer and own-account event evidence. Historical replay should verify source, destination, timing, actual amount and account balances as well as all downstream cash and tax results. A retained schema revision is warranted if the current representation cannot distinguish these events without changing old dispatch. Keep missing or stale authorization, missing destinations, unresolved mandatory amounts, external inherited accounts, retained spouse beneficiaries, Roth 403(b), third-party succession and unsupported chronology refused.

Independent controls still required include the 50,000-to-40,000 opening transfer with a closing destination balance of 94,500 at 5%, Roth-only succession under both elections and death directions, and mixed inheritance retaining the three traditional minimums of 10,000, 20,000 and 10,000. Add fixed and bracket-target conversions into the same survivor destination, withdrawal and tax-funding settlement, and tamper tests against all retained Roth event fields.

## Modeling Policy Documentation Impact

Reviewed the [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Both retain spousal Roth succession as approved future work. Neither requires a status update because no execution was added. Pending implementation and native approval, document linkage and confirmation, death-year access restrictions, following-January chronology, unresolved-eligibility refusals and the applied historical revision. Reconcile the investment-growth disclosure if the exact residual policy is approved and implemented.

## Native verification after implementation

Check both death directions, both traditional elections, interim funding restrictions, transparent source and destination amounts, identical-looking destination accounts, rename and balance edits, delete/recreate and reordered destination refusal. Check mixed RMDs, R3/R4 conversion and funding, both Swap directions, Save/Open, Save As, frozen PDFs and older schema 12 and 13 results. Confirm a later refusal preserves the previous accepted UUID and graph.

## Verification and privacy

The standalone Java allocator probe exited 0. The focused and bounded Maven suites were not run because the financial implementation stopped at the reconciliation gate. No production or test files were edited. Tracked and cached whitespace checks passed, and the new report was checked separately. No private financial inputs were used, and no files were staged or committed.

## Approved growth decision and continuation

The growth allocation decision above was subsequently approved for the new Roth succession policy. The initial status above describes the earlier audit. The continuation has implemented and tested components, while end-to-end succession remains incomplete and unavailable for native acceptance.

- ProjectedPortfolio.withExactGrowth assigns the residual to the last positive opening occurrence and checks that its divergence from the exact proportional amount is within the accumulated half-unit share-rounding bound. The existing withGrowth entry point is unchanged. The new method currently has no live projection caller.
- RothIRA and Roth401K carry optional, omitted-when-absent linkage IDs. SpousalRothRolloverAuthorization holds the separate source and destination evidence. AccountPortfolio preserves the linkage when a Roth account is replaced with the same owner and type. SpousalRothRolloverLinkage selects the first ordinary same-owner destination, checks identities and validates affirmative dated authorizations. No JavaFX confirmation workflow is exposed yet.
- SpousalRothOpeningTransfer validates the authorization, January date and unique projected occurrences. It moves the full remaining balance between projected occurrences and leaves real balances alone. It is a component awaiting integration into the annual engine and retained graph.
- Synthetic controls verify 315,000,000,000 of exact aggregate closing value in the cent-visible growth stress case, positive and negative returns, frozen-order residual selection, zero and depleted accounts and fail-closed severe losses. The opening-transfer oracle verifies that 50,000 goes into a 40,000 receiving Roth and the resulting 90,000 grows to 94,500 at 5%. The linkage test covers JSON round-trip, compatible destination edits, stale death date and deletion/recreation.

The outstanding work includes the explicit confirmation UI, original Roth IRA effective ownership, mixed-family live admission, opening transfer and growth dispatch, survivor withdrawal attribution, R3/R4 interactions and accounting through funding and Medicare, plus applied policy persistence, independent replay and the full lifecycle and PDF tests. There is no additional approval decision identified in the continuation. The earlier checklist is a planned acceptance checklist, contingent on completing those integrations.

### Modeling Policy Documentation Impact

The approved exact-growth rule is implemented at the component level. The linkage and transfer components are under development. Both centralized documents still accurately describe live Roth succession as future scope. Neither was edited. After implementation and native acceptance, reconcile the investment-growth, Roth succession, confirmation, refusal and replay sections with the verified applied policy.

### Continuation file inventory

- Production edits in AccountPortfolio.java, RothIRA.java, Roth401K.java and ProjectedPortfolio.java.
- New production files SpousalRothRolloverAuthorization.java, SpousalRothRolloverLinkage.java and SpousalRothOpeningTransfer.java.
- New focused tests SpousalRothRolloverLinkageTest.java and RothSuccessionGrowthTest.java.
- This report was updated. Prior reports and the Git index were preserved. Only synthetic test inputs were used.

### Continuation verification results

- Focused Maven run on the final component code exited 0 with 27 passed, zero failures, zero errors and zero skips.
- Bounded Maven retry exited 0 using the unchanged target/r2a4-suite-selector.txt. Surefire reported 5,934 tests, including 5,899 passed, 35 skipped, zero failures and zero errors.
- The initial bounded invocation exited 1 in test discovery with a missing compiled analyzer class during overlapping Maven compilation. The retry ran on its own and completed. No selector, expected result, or build configuration was changed.
- Git tracked and cached whitespace checks passed. The untracked report was checked separately for trailing whitespace and valid relative links. No production or historical execution dispatch was changed by this continuation.
