# R4-D5C3 — Roth succession execution and replay

## Status and baseline

Partial financial execution. The projection engine has an internal Florida Basic employer-only Roth succession entry point. Desktop admission, Roth IRA own-account treatment, combined traditional execution and retained replay remain incomplete. There is no applied retained Roth execution identity or schema. Native acceptance is premature.

Main started at ae652e6 with the accepted R4-D4 checkpoint 856be76. The index was empty. All prior C/C2 modifications, tests and reports were preserved.

## Financial execution

- ProjectionEngine.projectSpousalRothEmployerSuccession uses the existing annual calculation after the new RothEmployerSuccession validates an eligible Florida Basic household with one modeled death, an in-horizon following January, and a fully authorized employer Roth source. It refuses additional financially exposed deceased retirement families and the traditional successor conversion scope in this internal route.
- RothEmployerSuccession applies SpousalRothOpeningTransfer once at the following January opening. The transfer uses currently projected account balances and existing same-owner destination binding. The annual engine receives the post-transfer portfolio before growth.
- The withdrawal strategy excludes deceased individual retirement accounts from death onward for this scope. It is used for spending and funding. The calculation uses the alive owner set and activates exact growth on the internal route. Medicare recalculation reuses the post-transfer portfolio and the same growth mode.
- Earlier projection callers use the old overload and legacy growth. No controller dispatch, existing policy marker or snapshot reader was changed. The opening transfer creates no income, spending cash or conversion receipt. The internal result currently reflects the transfer through source and destination balances without independent persisted transfer evidence.

## Independent oracles

The engine-level synthetic test covers both death directions and both traditional election selections. With no growth, spending or Medicare eligibility, the death-year occurrence balances remain 50,000 and 40,000. The following year closes at 0 and 90,000, with zero withdrawals, AGI, Roth conversion and RMD. The predecessor component control independently expects 94,500 closing destination value at 5% growth. The tested cent-visible growth control still reconciles 315,000,000,000 exactly.

The first engine test fixture used Medicare-eligible ages and incurred an actual 2,434.80 premium debit in the death year. The zero-withdrawal control was corrected to use under-65 ages. No existing financial golden changed.

## Remaining scope

Pending work includes original Roth IRA effective-owner and withdrawal attribution, full traditional/Roth composition, event-level transfer data, independently dispatched frozen replay, normal live admission and historical PDF disclosure. Employer-only results are internal and cannot currently be accepted or saved as the new policy. The mixed mandatory-distribution oracle and shared rollover/conversion destination oracle still need execution tests. No new policy approval issue was identified.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and the [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). They retain the correct future-scope disclosures for live Roth succession. Neither needs a change at this stage. After full execution and replay verification and native acceptance, reconcile employer confirmation, Roth IRA effective ownership, withdrawal restrictions, exact growth, mixed-family support and historical replay identity.

## Native acceptance gates

After full integration, confirm both death directions and both elections, funding restrictions during the death year, opening transfer and destination selection, independent account growth, traditional RMD group separation, R3/R4 conversion and tax/Medicare settlement. Exercise Save/Open, Save As, Swap, history and PDF, protected schema 12/13 replay, tamper rejection and retention of the last accepted result after refusal.

## Change control and privacy

This continuation modified ProjectionEngine, added RothEmployerSuccession and RothEmployerSuccessionExecutionTest, and added this report. It used synthetic inputs only. No files were staged or committed.

## Verification results

The final focused Maven run exited 0 with 33 passed, zero failures, zero errors and zero skips. It covered linkage, growth, the new annual employer execution and existing combined and original rollover historical boundary tests. The unchanged bounded selector in target/r2a4-suite-selector.txt completed serially with exit 0. Of 5,938 tests, 5,903 passed and 35 skipped, with zero failures and zero errors. The previously failing Stage5DComparisonTest worker-cleanup assertion did not recur. These results do not establish the outstanding live and historical Roth behavior listed above.

Tracked and cached Git whitespace checks passed. The report was separately checked for links and trailing whitespace.
