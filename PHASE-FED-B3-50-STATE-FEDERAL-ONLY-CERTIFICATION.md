# FED-B3 — 50-state federal-only certification

## Baseline and native acceptance

The user confirmed FED-B2 native Windows acceptance before FED-B3 began. FED-B3 native acceptance remains pending. Main and the local origin/main tracking reference both pointed to `8285d2ce2e61a191970c0e996bbd1ac5698b0c28`. The index was empty. The working tree contained 38 modified tracked files and nine untracked paths, matching the FED-B2 candidate inventory. This identifies the candidate by repository status and comparison to its report. The source was uncommitted and carries no independently signed native build identity.

The cumulative changes comprise the FED-B1 and FED-B2 engine, test, desktop, history and reporting work, plus the FED-A/B1/B2 and Michigan investigation reports. No unrelated change was identified. Reviewed the test assertion deltas for accepted state-code identity and the intentional File menu location. Existing monetary expectation literals and the bounded selector were preserved. The prior reports and synthetic fixtures remain in place. Logs, temporary plans and exports under ignored build/test output are outside a future checkpoint. The cumulative candidate remains uncommitted and should be reviewed before any separately authorized checkpoint.

[FED-A audit](PHASE-FED-A-FEDERAL-ARCHITECTURE-AND-MASTER-BACKLOG-AUDIT.md) · [FED-B1 foundation](PHASE-FED-B1-STATE-NEUTRAL-FEDERAL-EXECUTION-FOUNDATION.md) · [Native-accepted FED-B2 candidate](PHASE-FED-B2-FEDERAL-ONLY-SETTINGS-DESKTOP-AND-HISTORY.md)

## Financial equivalence contract

`FederalOnlyExecutionTest` enumerates the production residence enum, verifies exactly 50 distinct codes and labels, and round-trips each code through the JSON contract. DC, Puerto Rico and malformed codes are refused. A valid but unsupported ON residence still refuses; no enabled calculator was added.

Each supported fixture varies residence alone and compares the federal decision, applied federal execution evidence, the entire Schema 16 retained object including annual records and occurrence tables, and projected noninvestable rows. The financial comparison excludes no retained fields. Residence is separately asserted on every live annual row. Fresh UUID, acceptance time and residence-bearing input digests are outside this comparable financial graph. Account occurrence, payee, RMD and beneficiary evidence, withdrawal order and categories, conversions and destination references, Medicare and filing-status bracket, taxes, cash settlement, annual ending accounts, and estate are retained. Beginning account balances derive from the frozen opening occurrence data and prior year's closing values. Net worth combines annual investable and independently projected noninvestable assets. The retained contract records aggregate annual investment growth and account balances; it does not expose an independent per-account return attribution row.

| Matrix | Coverage |
| --- | --- |
| Ordinary Basic | Single and married multi-year pension/spending households with cash, IRA, positive federal tax funding, Medicare and noninvestable property |
| Traditional IRA succession | Both death directions and both elections after RBD, representative pre-RBD directions and elections, independently expected successor divisor and occurrence lineage |
| Ordinary conversions | Fixed and target conversions, executed amount, federal tax funding and closing balances |
| Ordinary Advanced | Computed NIIT evidence, nonzero NIIT with known annuity basis and conversion, identical refusal when brokerage evidence is incomplete |
| Conditional annuity | Supported federally taxable receipts under OFF and controlled Arkansas admission boundary under ON |
| Blocked federal composition | Equivalent typed paths across all states for unsupported mixed and Advanced succession, missing opening RMD evidence and inadequate authorized liquidity |

Throwing adapters cover every normally admitted registry entry except Arkansas, whose separate controlled path is exercised by the OFF Arkansas desktop case and enabled Arkansas regression. California and other residence-only entries have no calculator. Test instrumentation catches adapter invocation and missing-entry exceptions. Source review traces the production registry bypass in both tax funding and conversion bracket pricing and the desktop bypass before Alabama preflight and Arkansas dispatch. Existing Arkansas state-funding proof and recipient policy tests run under ON. The cross-state control does not assert that federally invalid recipients can execute.

## Independent numerical controls

The oracles reuse the existing versioned model assumptions and independently expected amounts. They do not calculate expectations through the production helpers under test.

- The age-80 and age-75 death-year owner obligations are 808,000 ÷ 20.2 and 246,000 ÷ 24.6. Combined distributions and AGI are 50,000. The beneficiary receipt preserves the original PRIMARY account and SPOUSE payee. Its next year divisor 14.1 produces 54,468.09 on 768,000.
- The Basic joint funding oracle uses 41,200 of expenses, 32,200 of deduction and a 10% bracket. Solving the cash/tax fixed point yields 1,000 tax and funding, 42,200 gross withdrawals and 57,800 closing principal.
- The Advanced oracle applies the 3.8% rate to 5,760 taxable annuity income after the conversion raises MAGI to 300,000. It expects 218.88 NIIT, 267,800 federal taxable income, 294,240 conversion, 10,639.20 annual Medicare and 1,454,073.92 ending investable assets.
- The existing Medicare cash-flow control covers the nonintegral AGI threshold gap at 218,000.04, the established 284.10 monthly Part B tier and exactly one covered participant. The OFF funding control independently reconciles annual Medicare and federal tax withdrawals with closing principal.
- Existing federal numerical goldens remain in the bounded regression. These tests certify the admitted modeled rules, including modeled current-year Medicare inputs. New federal tax-law assumptions are outside B3. The focused matrix does not separately enumerate all employer-distribution and inherited-opening rejection inputs. Those boundaries remain in the implemented federal admission policy and existing golden/refusal coverage.

Automated certification passed for these deterministic OFF fixtures across all 50 states under the V1 applied policy. Native acceptance remains pending. The broader unanalyzed federal profiles and execution surfaces retain their existing refusal or deferral boundaries.

## Replay, preference and reporting

Schema 16 acceptance and reopening use the complete snapshot replay path, which recomputes federal facts without mutable application preferences. Schema 16 provenance binds `FEDERAL-ONLY-STATE-LOCAL-OFF-V1`, residence, federal mode, NIIT behavior, election and chronology. The restored graph preserves UUID and original occurrence evidence. The tamper tests exercise revision, state, mode, NIIT, election, original owner, RMD, beneficiary divisor, Medicare, funding, conversion, balance, effective payee, summary, noninvestable total, year removal and reordering, federal and state tax, and retained-schema downgrade. Schemas 1–15 remain available.

Representative controller lifecycle coverage reopens Arkansas OFF under ON, exports frozen PDF and CSV, checks frozen successor authority and swaps Florida ON and OFF in both directions with Save-before-Swap. A second controller test swaps two OFF roles with different federal modes and residences under the opposite current preference. Existing bounded tests cover same-policy Swap, old history, ledger, Summary and PDF workflows. Settings tests exercise default, cancel, persistence, malformed value and reenable. The established controlled Arkansas latch test changes the setting mid-run and back before completion, which rejects the stale publication and retains the accepted UUID. The live mid-run evidence uses the controlled Arkansas worker. Normal desktop projection is synchronous and uses the same revision check. There is no separately gated normal-worker race test for each toggle permutation. The combined evidence for frozen display and export includes existing general History and View/Save workflow tests plus actual Schema 16 PDF and CSV output. B3 does not cross-product every desktop presentation, reporting surface, and residence. Other analyzer and contextual surfaces remain FED-B4 scope.

## Stage 5D regression hardening

The first bounded run exposed two existing assertions that require worker threads to exit before coordinator close returns. Executor termination can be published inside the final worker cleanup before the Java thread has exited. The coordinator now retains its worker references and joins them after terminating the executor, while preserving the existing interruption restoration. These are the same funded analyses, worker limits and cancellation boundaries. The existing test assertions and tolerances remain intact.

## Verification

First expanded smoke run passed 21. Final matrix and history focused run before the Stage 5D fix passed 154, Maven exit 0. The first complete bounded run executed 6,113 cases, with 6,076 passing, two Stage 5D failures and 35 skips, Maven exit 1. Its log remains at `target/fed-b3-bounded.log`. Final focused and bounded reruns: 187 focused tests passed and 6,078 bounded tests passed with 35 skips (6,113 total). Both exit codes were 0, with zero failures or errors.

Maven ran serially with Java 25 and IntelliJ bundled Maven. Commands use `mvn.cmd -o -Dmaven.repo.local=<workspace>/.codex-m2/repository -Dtest=<selection> test`. Bounded selection uses the trimmed contents of `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Focused selection: `FederalOnlyExecutionTest,FederalOnlyDesktopHistoryTest,ApplicationSettingsUiTest,ArkansasControlledWorkflowTest,ProjectionSnapshotPersistenceTest,AccountProjectionLedgerTest,OpeningRmdProjectionTest,MedicareCashFlowProjectionTest,NonqualifiedAnnuityFinancialTest,SpousalIraDeathYearExecutionTest`. Logs: `target/fed-b3-focused-certified.log`, `target/fed-b3-focused-release.log` and `target/fed-b3-bounded-final.log`. The release focused selection also includes `Stage5DCancellationTest,Stage5DComparisonTest,Stage5DCoordinatorTest`. Earlier attempted runs are retained separately.

## Modeling Policy Documentation Impact

Reconciled the native-accepted B1/B2 implementation in both living documents. The canonical backlog retains FED-001 through FED-009 and the state, Advanced and product identifiers. FED-B4 covers execution surfaces outside normal deterministic projection. FED-D covers unresolved federal RMD, inheritance, conversion, withdrawal and federal tax issues. Generic Basic state taxation, NIIT expansion and detailed state integrations remain deferred. Future detailed Arkansas or Michigan integration should consume shared federal retirement facts, with independent certification for state classification and unified funding. Experimental format retirement remains a separate justified transition.

[Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md) · [Canonical backlog](docs/backlog.md)

## Changed files and preservation

- `FederalOnlyExecutionTest.java` and `FederalOnlyDesktopHistoryTest.java`.
- `LongevityWeightedRepresentativeEvaluationCoordinator.java` for the existing Stage 5D shutdown contract.
- Both living policy documents, the canonical backlog, and this report.

Financial production code, historical fixtures, dependencies and the selector are unchanged by B3. Synthetic amounts and identities only. No saved private plan was inspected. Git index, branch and tracking reference are preserved. Tracked and new-file whitespace checks reported no errors. Relative report links resolve. Privacy review found no private plan payload or credential patterns in the B3 files. The final working tree contains 41 tracked modifications and ten untracked paths, including all prior work. Native B3 acceptance remains the checkpoint review gate.

## Native Windows checklist

1. In Light and Dark themes, disable state/local income taxation and restart. Confirm the preference and selected residence persisted.
2. Run one supported synthetic plan in FL, MI, AR, AL and CA. Compare tax, Medicare, RMDs, authorized withdrawals and closing account balances. Confirm zero state and local liability.
3. Use both Traditional IRA elections and inspect death-year and successor-year ledger authority and RMDs. Try an unsupported federal composition and confirm last-success preservation.
4. Save, reopen, Save As, select frozen History, and swap Current/Baseline both ways. Check Results Summary, Year Details, ledger, View PDF, Save PDF and CSV for frozen tax policy.
5. Reenable state taxation. Confirm enabled Arkansas/Florida workflow and unchanged frozen OFF results.
