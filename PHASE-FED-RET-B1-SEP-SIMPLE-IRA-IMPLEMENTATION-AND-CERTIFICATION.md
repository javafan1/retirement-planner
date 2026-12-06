# FED-RET-B1 — SEP and SIMPLE IRA implementation and certification

## Scope and Git preflight

Implemented distinct pretax SEP IRA and SIMPLE IRA account types for deterministic Basic execution with state/local income taxes OFF. Both reuse the existing IRA and portfolio infrastructure. The starting branch was `main` at `8ac7d28697ae9770433ce3aa4ada86bbb37eeb58`, also the local upstream and the target of `tax-surv-v1-certified`. The preexisting `AGENTS.md` edit and untracked [FED-RET-A audit](PHASE-FED-RET-A-RETIREMENT-ACCOUNT-EXPANSION-AND-FEDERAL-CERTIFICATION-ARCHITECTURE.md) were preserved. All fixtures are synthetic.

## Account choices and ordinary access

`SEP_IRA` and `SIMPLE_IRA` have distinct concrete classes and Jackson IDs `sepIra` and `simpleIra`. Both permit Primary and Spouse, with joint ownership rejected by normal account validation. Existing editor and wizard behavior supplies ownership, balance and growth. Type help states the fully pretax assumption, the SIMPLE two-year completion assumption, ordinary taxation, applicable RMD and conversion treatment, and modeled penalty exclusions. There are no new questions, fields or style rules.

Portfolio growth and ordinary debit allocation use the existing tax-deferred category. Spending and tax-funding debits count once as ordinary taxable retirement receipts. The same shared path covers recurring and discretionary spending, healthcare and Medicare. Taxable-first and tax-deferred-first strategies retain their existing order. The federal funding loop includes tax-funding receipts in AGI. Tax formulas, Medicare funding and after-tax estate valuation continue to consume the established classification. There is no new NIIT behavior.

Living owners can draw their SEP or SIMPLE balances before age 59½. An authorized successor under Owner can also draw the original SEP or SIMPLE occurrence after succession becomes effective without an age-based ordinary access gate. Mandatory obligations, inherited authority, and elective Roth eligibility remain separate. The existing ordinary successor age gate for other retirement products in `SpousalIraRmdMembership` conflicts with the new global Owner-Accessible Account Assumption and is a separate reconciliation item. Changing it here would alter accepted calculations and replay. The age guard in `SurvivorIraConversionSources` governs elective conversions and is preserved.

## RMD, conversion and succession

The two new members enter `RmdAccountCategory.IRA`. The existing owner group uses prior December 31 evidence, the existing age cohorts and rounding, and allocates the grouped payment from eligible occurrences in established order. The paying occurrence is attributed separately from statutory group membership. Separate employer and inherited obligations retain their existing rules. Opening paid-to-date evidence and annual, projected and prior-paid distinctions are unchanged.

Both accounts are ordinary pretax conversion sources. Fixed and bracket-fill both use the same Roth IRA destination, owner check and projected-balance cap. RMDs are processed before conversion. Only executed conversion moves principal and counts as taxable income. A survivor under the Owner election can convert the eligible own-IRA occurrence under the existing survivor source and scheduling rules. Inherited Beneficiary authority supports distributions and minimums but excludes conversion of those balances. The survivor's own RMD trigger excludes the decedent and inherited beneficiary obligation.

Owner succession binds the existing account occurrence to the survivor beginning on the existing approved chronology. Beneficiary succession retains a separate inherited group and survivor payee. Source type, original owner and legal capacity remain distinguishable. The change creates no balance duplication, taxable rollover, new distribution formula or taxable/cash succession event. Both first-death directions use the existing supported single-first-death schedule. Existing unsupported RBD, special divisor, unresolved history, terminal-year and multiple-death cases retain their boundaries.

## Federal-only admission and history

New types require Basic/OFF. The federal path bypasses state gates, state tax calculations and state funding through the existing disabled policy. New types under state ON or Advanced are explicitly refused, with no new state support or fresh federal-only analyzer admission. Existing admitted surfaces for predecessor types remain subject to their current gates. Integrated or sampled second-death execution of the new types is outside this deterministic profile.

Frozen account type and the existing federal provenance distinguish new-family inputs. SEP and SIMPLE use existing retained IRA receipt and authority shapes. No annual schema number or complete envelope version changes. New types are rejected in non-federal retained graphs. Complete history still independently replays its frozen inputs and verifies receipt amounts, role and ownership. Existing annual and complete history readers, analyzer associations and taxable/cash version 2 semantics are preserved. The ledger uses the existing IRA authority group and original product labels. Results PDF includes the original products and actual successor receipts from the selected frozen projection, including accounts that did not pay the group's minimum.

## Changed files

Production paths below are relative to `src/main/java/com/daviddunn/retirementplanner/`.

- `domain/financial/Account.java`, `AccountFactory.java`, new `SepIRA.java` and `SimpleIRA.java`
- `domain/model/AccountType.java`
- `domain/projection/FederalRetirementDecision.java`, `ProjectionEngine.java`, `RothEmployerSuccession.java` and `SpousalIraRmdPolicy.java`
- `domain/retirementownership/RetirementOwnershipResolver.java`
- `domain/rmd/SpousalIraRmdMembership.java`
- `domain/roth/RothConversionEligibilityPolicy.java`
- `app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `app/export/ProjectionPdfExporter.java`
- `ui/dialogs/AccountDialog.java` and `ui/views/AccountProjectionLedger.java`

Test paths are relative to `src/test/java/com/daviddunn/retirementplanner/`.

- `domain/projection/FederalOnlyExecutionTest.java`
- `domain/projection/RetainedProjectionCodecTest.java` and `ProductionExhaustiveInterningTest.java` retain the predecessor inventory within their state-enabled fixtures. The new federal-only types are covered in the federal projection and Results lifecycle fixtures.
- `domain/roth/RothConversionEligibilityPolicyTest.java` and `RothEligibilityExecutionTest.java`
- `ui/charts/ProjectionPdfExportTest.java`

## Verification

Focused selection: `FederalOnlyExecutionTest,AccountFactoryTest,ProjectionSnapshotPersistenceTest,ProjectionPdfExportTest,RothConversionEligibilityPolicyTest,RothEligibilityExecutionTest,AccountsWizardStepTest`. It exercises 50-state equality with failing state collaborators, independent tax and RMD controls, both types as conversion sources, successor authority, distinct saved types, and both Results PDF workflows on reopened and swapped history. Existing 403(b), employer, IRA and TAX-SURV fixtures provide regression controls.

The synthetic death-year worksheet uses a $808,000 decedent SEP and a $246,000 survivor SIMPLE. With divisors of 20.2 and 24.6, the two separate owner minimums are $40,000 and $10,000. With zero other taxable income and a $32,200 joint deduction, federal tax is $1,780. In the following year the adopted Owner and Beneficiary profiles produce household minimums of $42,362.87 and $64,425.90 respectively. The Beneficiary total includes a $54,468.09 inherited minimum on the decedent occurrence. A separate same-owner mixed IRA fixture adds three $246,000 positions and confirms a $40,000 survivor group paid from the first eligible occurrence. The early-access fixture uses a younger survivor and $10,000 one-time spending with no other available cash, and verifies taxable cash attributed to the survivor.

Bounded selection uses the unchanged literal contents of `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its benchmark, performance, capacity and selected longevity, distribution and measurement exclusions remain in effect. Java is Eclipse Temurin 25.0.4.1. Use IntelliJ bundled Maven 3.9.9 offline with the repository-local `.codex-m2/repository`.

The final focused run passed 311 tests with zero skipped, failures or errors, and Maven exited 0. An earlier run of the same focused selection reached the expected financial and PDF results but exited 1 during cleanup of a Windows settings temp file in an existing Roth history test. The unchanged focused selection passed on retry. Earlier development probes exposed mistakes in new fixture expectations and were corrected without changing the predecessor calculation oracles.

The bounded suite completed in 10:39 with 6,288 passed, 35 skipped, zero failures and zero errors (6,323 total). Maven exited 0. The final tracked `git diff --check` and standalone whitespace checks for new files passed. Git reported its usual LF-to-CRLF notices. The index is empty, and HEAD, local `origin/main` and the peeled checkpoint tag still match the preflight commit. The existing `AGENTS.md` and FED-RET-A report remain local. No staging, commit or push occurred.

## Modeling Policy Documentation Impact and DOC-1

The two central documents were left unchanged pending native acceptance. After acceptance, update the account coverage and pretax/two-year sections in the modeling guide. Describe Basic/OFF admission, grouping, supported Owner and Beneficiary treatments, and the ordinary Owner-Accessible Account Assumption with its penalty and real-world plan-access limitations. Record the predecessor ordinary successor age-gate discrepancy as a separate reconciliation item. DOC-1 should replace the deferred SEP/SIMPLE entry with precise automated and native scope, record use of existing wire schema shapes plus the two distinct type identities, and retain existing 403(b), taxable/cash, state and analyzer caveats.

## Native Windows acceptance checklist

1. Create a SEP IRA owned by Primary and a SIMPLE IRA owned by Spouse. Check both type labels, help, individual ownership validation and Light/Dark presentation.
2. Save, close and reopen. Confirm types, balances and ownership. Build a Basic/OFF plan with both IRAs, ordinary spending and a same-owner Roth IRA destination.
3. Inspect ordinary withdrawals, including a synthetic owner under age 59½. Verify ordinary taxable cash, ending balances, expense and tax funding, and no modeled penalty.
4. Compare a mixed IRA household before and at RMD age. Verify the prior December 31 evidence and grouped minimum, actual payer and no employer or cross-owner offset. Verify fixed and bracket-fill conversions leave the minimum out of the converted amount.
5. Run Primary-first and Spouse-first deaths. Compare Owner and Beneficiary elections, original account and survivor payee, death-year and following-year RMDs. Confirm conversion of inherited Beneficiary balances is unavailable.
6. Inspect the Projection Ledger and use Results View PDF and Results Save PDF. Confirm the frozen product labels and retirement attribution, and that exporting does not create history.
7. Save a second projection, Save As, close and reopen, and swap in both directions. Recheck frozen identity, receipt payee and exported values after each swap.
8. Change the selected residence with state/local taxes OFF and reconcile federal results. Verify that Advanced and state-enabled SEP/SIMPLE scenarios explicitly refuse.

Native acceptance requires user confirmation. After acceptance, review the next atomic FED-RET slice under separate authorization.
