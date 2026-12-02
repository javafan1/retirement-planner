# R4-D5C4 — Live Roth succession integration

## Execution status and desktop gate

The Florida Basic deterministic engine now executes Roth IRA own-account succession and confirmed Roth 401(k) opening transfers, including admitted traditional mixed-family cases. The entry point is internal. The desktop controller continues to use the previous accepted projection policies. No new successful Roth succession result can enter saved history before C5 independently replays and certifies the new evidence.

## Repository and scope

Main tracks origin/main at ae652e6. Accepted R4-D4 checkpoint 856be76 remains in history. The index started empty. Existing C/C2/C3 edits and predecessor reports were preserved. The continuation modifies ProjectionEngine, RothEmployerSuccession, SpousalIraRmdPolicy, RetirementOwnershipDisposition, IncomeSourceAttribution and ProjectionExecutionResult. It adds RothSuccessionExecutionEvidence, extends RothEmployerSuccessionExecutionTest and shares the existing CombinedSpousalExecutionTest fixture.

## Annual execution

- The existing Roth authorization and Accounts confirmation workflow remain the evidence source. The internal route requires one modeled death, Florida Basic, a following projection year and supported deceased holdings. A confirmed employer source must validate the selected survivor destination and full rollover eligibility. An original Roth IRA with unresolved opening minimum evidence is refused.
- During the death year neither original deceased Roth family is eligible for discretionary or tax funding. The original occurrences continue earning modeled growth. The following January the original Roth IRA stays on its existing occurrence with effective survivor authority and nontaxable withdrawals. The source reference still records the original owner.
- The following January employer transfer uses the existing transfer component, debits actual projected principal and credits the confirmed ordinary survivor Roth IRA once. The transferred principal enters that year's growth base exactly once and creates no receipt for tax, spending, conversion or RMD.
- The same withdrawal ordering scope feeds spending, bracket pricing and tax funding. Discretionary and tax-funding receipts use the Roth successor disposition before the traditional attribution path. The calculator reconciles trial and final funding debits and carries the post-transfer portfolio through Medicare settlement retries. Inadequate funding retains the structured failure mechanism.
- Traditional route selection uses existing accepted predicates. The traditional policy excludes only separately admitted original Roth occurrences from its completeness checks. The mixed traditional IRA/employer inventory must independently qualify for combined treatment. Roth accounts never enter its mandatory groups. R3 scheduling and R4 source eligibility continue through existing logic. Shared conversions use the established independently survivor-owned ordinary Roth destination. The existing conversion account-creation and destination selection rules are unchanged.
- Exact proportional residual growth activates only on this internal route. Other normal, analyzer and historical dispatch continues using the existing growth implementation.

## Evidence prepared for C5

Completed results carry a separate in-memory FL-BASIC-SPOUSAL-ROTH-SUCCESSION-EXACT-GROWTH-V1 evidence object for the new route. Each Roth IRA own-account event has the original occurrence reference, survivor, date and opening principal. Each employer transfer has source and destination occurrence references, date, amount, destination principal before credit and immutable authorization. Source principal equals the full transferred amount under this bounded policy. Annual account balances and receipt records remain in the completed annual graph.

C5 must map the runtime references to frozen portfolio occurrences, persist an unambiguous Roth policy and growth identity and validate all evidence against independent execution from frozen inputs. It must compare occurrence-level debits, credits, annual balances, withdrawals, conversion income and tax/Medicare results. It must retain schemas 12 and 13 under their original dispatch and exercise tampering, Save/Open, Save As, Swap and frozen PDF. This phase deliberately adds no retained schema or history reader changes.

## Independent synthetic controls

- Both death orders and elections preserve the 50,000 employer source and 40,000 receiving account through the death year. At zero return the following year closes with source zero and receiving account 90,000. The opening-transfer 5% component control closes at 94,500.
- The Roth IRA-only control preserves the separate 100,000 and 40,000 occurrences. A 1,000 death-year expense with only a deceased Roth source produces insufficient funds. The same expense in the following year closes the original occurrence at 99,000. Its receipt names the survivor with taxable amount zero.
- The mixed post-RBD household preserves the 40,000 combined mandatory total. The traditional inputs independently imply 202,000 / 20.2 = 10,000, 404,000 / 20.2 = 20,000, and 246,000 / 24.6 = 10,000. The employer Roth transfers 50,000 separately.
- The shared destination receives 50,000 Roth rollover and 20,000 pretax conversion in addition to its 40,000 opening principal. It closes at 110,000 with 20,000 AGI.
- Mixed scheduling and bracket-fill cases exercise traditional successor conversion authority, employer-origin exclusion and Medicare. Growth controls cover order, unequal/equal positions, zero and depleted principal, losses and cent-visible reconciliation.

## Refusals and limits

The route remains bounded to the approved modeled spousal assumption and affirmed Roth employer rights. External inherited accounts, unsupported deceased retirement families, missing or stale authorizations, unresolved opening minima, unsupported traditional combinations and chronology outside the supported window remain excluded. A Roth conversion still uses the established independently owned ordinary Roth destination. Native acceptance and user-facing history remain C5 gates.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and the [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither needs a certification update yet. After C5 and native acceptance, reconcile the assumed Roth IRA beneficiary entitlement, following-January scope, death-year funding limitation, Roth 401(k) confirmation and linkage, existing survivor destination requirement, exact-growth policy and retained replay/refusal evidence. Keep the approved Roth tax assumptions and original traditional calculation identities.

## Privacy and change control

Only synthetic fixtures were used. No private plan was accessed. No files were staged or committed.

## Automated verification

| Run | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Focused Roth, combined traditional and historical-boundary tests | 44 | 0 | 0 | 0 | 0 |
| Established bounded selector | 5,913 | 1 | 0 | 35 | 1 |
| Isolated retry of the bounded failure | 1 | 0 | 0 | 0 | 0 |

The bounded selector was read unchanged from target/r2a4-suite-selector.txt and Maven ran serially. Stage5DCoordinatorTest.reverseCompletionStillReturnsOriginalPositionsAndReleasesThreads failed at its worker-thread liveness assertion (line 68). It passed in isolation. The distinct previous Stage5DComparisonTest worker-cleanup failure did not recur. No selector, test expectation or unrelated worker code was changed. The bounded result remains failed.

Tracked and cached Git whitespace checks passed. The untracked report was checked for links and trailing whitespace. Native acceptance and C5 were not started.
