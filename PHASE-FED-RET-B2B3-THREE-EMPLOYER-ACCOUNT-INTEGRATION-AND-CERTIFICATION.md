# FED-RET-B2/B3 — Three employer-account integration and certification

## Executive summary and Git preflight

The new products are Traditional Governmental 457(b), Roth 403(b), and Roth Governmental 457(b), in bounded deterministic Basic execution with state/local income taxes OFF. They use the existing portfolio, tax and funding paths. The Traditional plan has a distinct, per-plan RMD block. Both Roth types share the designated Roth transfer mechanism with Roth 401(k). Their registered subtype, original owner, debit and transfer identity are retained in plan files, history, the account ledger and Results PDF.

Preflight found `main` and local `origin/main` at `8ac7d28697ae9770433ce3aa4ada86bbb37eeb58`, also the peeled `tax-surv-v1-certified` tag. The index was empty. The existing unstaged AGENTS.md and FED-RET-B1 source and test edits were preserved, along with the untracked SEP/SIMPLE sources and FED-RET-A, B1 and RMD-order audit reports. The user reported B1 native acceptance. Native acceptance of this phase is pending. All tests use synthetic data.

## Federal rule verification and reuse

Governmental plans are distinct from tax-exempt nongovernmental plans. They can make eligible rollovers, but mandatory distributions and other excluded amounts cannot be rolled. §457(d)(2) and the RMD regulations apply §401(a)(9) to governmental plans. The model assumes the existing compatible account-balance and commencement profile. Actual plan terms can differ. IRC §72(t)(9) can subject taxable early withdrawals attributable to roll-ins from certain other plans or IRAs to an additional tax. The Owner-Accessible Account Assumption supersedes the FED-RET-A proposed early-access restriction as a modeling choice. It does not change the legal rule. Additional taxes, actual access restrictions, and plan administration are outside scope. [IRS governmental plan comparison](https://www.irs.gov/retirement-plans/comparison-of-tax-exempt-457b-plans-and-governmental-457b-plans) · [IRS RMD FAQs](https://www.irs.gov/retirement-plans/retirement-plan-and-ira-required-minimum-distributions-faqs) · [2024 final RMD regulations](https://www.irs.gov/irb/2024-33_IRB) · [2026 rollover guidance](https://www.irs.gov/irb/2026-06_IRB)

Designated Roth contributions and withdrawals have distinct statutory character. Under current law there is no employee lifetime RMD for designated Roth starting in 2024, subject to legacy transition requirements. A beneficiary can have obligations. The model requires an eligible direct transfer to the survivor Roth IRA and excludes unresolved mandatory amounts and retained inherited employer Roth schedules. Each modeled plan position must fit the supported separate account-balance assumptions. A plan that requires coordinated post-death minimums across linked pretax/Roth subaccounts, or supplies an incompatible payout schedule, is outside the profile. The application does not infer institution or legal plan linkage from labels. Qualified-only withdrawals are a planning simplification, including before age 59½ and from the receiving Roth IRA. An actual rollover does not itself qualify a subsequent withdrawal. The designated Roth topic page contains legacy RMD language. Current IRS RMD FAQs and T.D. 10001 control the lifetime exemption here. [IRS designated Roth overview](https://www.irs.gov/retirement-plans/plan-participant-employee/retirement-topics-designated-roth-account) · [IRS designated Roth FAQs](https://www.irs.gov/retirement-plans/retirement-plans-faqs-on-designated-roth-accounts) · [IRS RMD FAQs](https://www.irs.gov/retirement-plans/retirement-plan-and-ira-required-minimum-distributions-faqs) · [2024 RMD regulations](https://www.irs.gov/irb/2024-33_IRB)

The reuse review followed the [FED-RET-A audit](PHASE-FED-RET-A-RETIREMENT-ACCOUNT-EXPANSION-AND-FEDERAL-CERTIFICATION-ARCHITECTURE.md), [B1 report](PHASE-FED-RET-B1-SEP-SIMPLE-IRA-IMPLEMENTATION-AND-CERTIFICATION.md), [RMD order audit](PHASE-FED-RET-B1-RMD-WITHDRAWAL-ORDER-AUDIT.md), [FED-D3D](PHASE-FED-D3D-TRADITIONAL-403B-FEDERAL-ONLY-INTEGRATION.md), [FED-D3E](PHASE-FED-D3E-ROTH-401K-FEDERAL-ONLY-MODELED-DESTINATION.md) and [R4 combined architecture](PHASE-R4-D4-COMBINED-IRA-401K-SPOUSAL-INHERITANCE.md). Shared current code carries growth, account balances, withdrawals, Medicare cash settlement, ordinary federal tax, bracket-fill and after-tax estate. Separate new type tags, employer obligations and frozen treatment evidence are required. No new financial formula was introduced.

## Stage 1 — Traditional Governmental 457(b)

- `TRADITIONAL_GOVERNMENTAL_457B` and `traditionalGovernmental457b` identify a fully pretax individual plan occurrence. The same account dialog, wizard and opening RMD workflow are used. Use this only for eligible governmental state/local 457(b), excluding nongovernmental, §457(f), unfunded, mixed basis and specialized administration cases.
- The owner RMD service uses the same account-balance formula and prior December 31 snapshot. The allocator settles the separate 457(b) block after IRA, 401(k) and 403(b) for each original owner. Within the block each plan pays its own obligation in portfolio encounter order. Setup, opening paid-to-date amounts and failure constraints remain per occurrence. A shortfall cannot be covered by another account. The saved order of other families and the underlying portfolio is preserved.
- The elective source is explicitly allowed under the bounded eligible outbound direct rollover assumption. The converter takes only available pretax residual after mandatory distribution and spending, with the same-owner Roth IRA and standard trial/final execution. Explicit contrary availability, if present, is honored. Ordinary withdrawals never use that conversion permission as an access prerequisite. In-plan Roth and indirect processing are outside scope.
- Owner succession uses the existing mandatory-first following-January virtual IRA transition with the original 457(b) occurrence and distinct treatment. Where required, the inherited plan minimum is paid before the transfer. Following the transition, the occurrence can fund eligible survivor expenses or taxes and participate under the own-IRA RMD rules. The existing restrictions on elective conversion from employer-origin successor positions are preserved.
- Beneficiary succession keeps its own named plan and inherited RMD, with receipts going to the survivor while retaining the decedent and plan. It does not participate in elective conversion. Existing restrictions on unresolved evidence, special tables, unsupported RBD chronology, opening inherited cases and multiple deaths still apply. No new age restriction is used for ordinary debits from admitted 457(b) successor occurrences.

## Stage 2 — Shared designated Roth employer mechanism

`ROTH_403B` and `ROTH_GOVERNMENTAL_457B` use Jackson IDs `roth403b` and `rothGovernmental457b`. The common typed `RothEmployerAccount` stores the rollover linkage and authorization used by the former concrete Roth 401(k) contract. It is shared by all three classes, retaining existing Roth 401(k) JSON field names and the same receiving mechanism. Product-specific names and original ownership survive transfer. The separate Roth policy is applied with either traditional election.

The new accounts have no lifetime owner RMD under the post-2023 profile and do not pay pretax minimums. Pre-2024 new designated Roth projections and inherited situations with unresolved mandatory evidence are refused. Living owners can fund ordinary spending or tax without age gates, with gross cash and explicit zero taxable amount. The designated Roth position is neither a pretax elective source nor the destination for taxable Roth IRA conversions.

On the following January under the admitted death chronology, the original Roth employer position transfers to the linked survivor Roth IRA before growth. The source debit equals the destination credit. The event creates neither household cash nor taxable conversion. Eligibility attestation or the existing federal-only modeled linkage is required. Where destination choice is ambiguous the existing confirmation flow is available. Retained employer Roth beneficiary schedules, clocks, nonqualified earnings and recapture remain excluded.

## Stage 3 — Mixed financial integration and history

The new products join the existing spending strategies, same-year RMD cash, retained surplus and settled tax-funding sequence. Pretax distributions and executed conversion affect AGI, taxable Social Security and Medicare calculations through the ordinary tax inputs. Qualified Roth cash contributes zero taxable income. Existing estate classification applies the configured pretax adjustment to the traditional position and Roth treatment to the new designated Roth balances. No NIIT formula or state rule changed.

The synthetic mixed 50-state matrix uses both death directions and both traditional elections, including existing Traditional/Rollover/SEP/SIMPLE IRAs, Traditional 401(k)/403(b), Roth IRA/401(k) and the seven TAX-SURV types. Its death-year minimum oracle is $60,000 from the predecessor reference, $10,000 from governmental 457(b) and $1,000 each from the two added IRAs. In the same worksheet AGI is $72,000 and tax $4,280. Three Roth employer transfers total $475,000 and produce no transfer cash. Throwing state collaborators in the federal-only harness prove these paths do not call the state calculator. New types refuse state ON and Advanced. Existing state-enabled and analyzer regression fixtures retain their admitted predecessor inventories. Fresh federal-only full-plan analyzers and stochastic execution do not gain admission.

Annual Schema 20 and the `FEDERAL-ONLY-EXPANDED-EMPLOYER-ACCOUNTS-V1` provenance identify the new contracts and authoritative history. Existing federal schemas cannot admit the new product/receipt identity. Schema 20 reuses account occurrences, receipt/obligation wire structures and linked Roth transfer evidence with separate 457(b) treatment values. Complete retirement history independently replays frozen inputs and compares the retained graph. The complete envelope version remains 2 for taxable/cash policy V1. Existing readers remain in place. Results View and Save PDF use the same selected frozen result, its original product labels and transfer/receipt evidence. The lifecycle test exercises Save As, overwrite, reopen, history swaps in both directions and both Results PDF actions, with receipt/transfer/schema verification. Actual desktop Close and the system PDF viewer remain native acceptance items.

## Verification

Use IntelliJ bundled Maven 3.9.9, Eclipse Temurin 25.0.4.1, offline with `.codex-m2/repository` in the workspace. The established bounded selector is the literal contents of `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Its benchmark, performance, capacity and selected longevity, distribution and measurement exclusions are preserved.

| Internal gate | Focused selection | Result |
|---|---|---|
| 1, governmental 457(b) | FederalOnlyExecutionTest, RothConversionEligibilityPolicyTest, RothEligibilityExecutionTest, EmployerRothAvailabilityTest, AccountsWizardStepTest, ProjectionPdfExportTest | 289 passed, 0 skipped, 0 failures, 0 errors. Exit 0 |
| 2, shared Roth employer | FederalOnlyExecutionTest, RothEmployerSuccessionExecutionTest, ProjectionSnapshotPersistenceTest, AccountsWizardStepTest, RothConversionEligibilityPolicyTest, RothEligibilityExecutionTest | 312 passed, 0 skipped, 0 failures, 0 errors. Exit 0 |
| 3, mixed | FederalOnlyExecutionTest, RothEmployerSuccessionExecutionTest, ProjectionSnapshotPersistenceTest, ProjectionPdfExportTest, AccountsWizardStepTest, RetainedProjectionCodecTest, ProductionExhaustiveInterningTest, RothConversionEligibilityPolicyTest, RothEligibilityExecutionTest, EmployerRothAvailabilityTest | 506 passed, 0 skipped, 0 failures, 0 errors. Exit 0 |
| Bounded regression | Unchanged selector above | 6,321 passed, 35 skipped, 0 failures, 0 errors (6,356 total). Exit 0 |

Stage 1 initially exposed an unnecessary conversion availability input in the wizard. The bounded assumption now avoids prompting for it for the new product. Stage 2 initially exposed an unfunded death-year Medicare charge in the Roth-only test fixture. The synthetic fixture now provides a cash reserve. The death-year restriction and medical funding behavior remain in force. The first Stage 3 run exited 1 due to Windows temporary-directory cleanup in an existing Roth history test. The same focused classes passed on retry, including the added pre-RBD governmental beneficiary oracle. Predecessor B1's 6,288 passes are historical evidence.

## Limitations and documentation impact

The model assumes compatible plan commencement, eligible spouse direct transfers, sole spouse beneficiary and independently modeled employer positions. Actual administrator terms, 457(b) roll-in tracing, penalties, special tables or plan obligations, third-party beneficiaries, unsupported second-death continuation, and linked subaccount RMD administration remain outside this certification. The preexisting ordinary successor age restriction on other retirement products remains a separate controlled policy item. No universal priority or new employment, basis or plan-document questions were added. The test matrix emphasizes deterministic Basic/OFF; certification of the new types in Advanced, state ON or full-plan analytics requires a separate gate.

The canonical modeling guide, DOC-1 and backlog were not edited in this phase. After native acceptance, the guide should describe the three account types, no-age ordinary access, existing RMD payer policy, eligibility bounds, and Roth simplification. DOC-1 should link the verification with the Schema 20 dispatch and known exclusions. Update only the relevant backlog entries for accepted FED-RET-B1 and this combined phase, leaving priority controls deferred until after NIIT.

## Native Windows acceptance checklist

1. In both themes, create all three products, inspect their exact labels and help, assign both spouses and confirm Joint is unavailable. Save, Close and Reopen, and verify names and ownership with two equal display names.
2. In Basic/OFF, verify under-59½ taxable Traditional 457(b) withdrawals and zero taxable qualified Roth cash. Switch both spending strategies and inspect spending, healthcare, Medicare and tax funding, including account depletion.
3. Place an original Traditional 457(b) beside a 401(k), 403(b) and IRA. Verify prior balance inputs, distinct minimums, actual debits and a same-owner taxable direct Roth IRA conversion after mandatory settlement. Confirm neither designated Roth produces a lifetime minimum.
4. Compare Primary-first and Spouse-first deaths and both traditional elections. Verify virtual pretax owner rollover and separate beneficiary obligations. For Roth, verify the independent following-January source debit and receiving Roth IRA credit. Check the absence of duplicate transfer cash.
5. Inspect the Projection Ledger and run both Results View PDF and Save PDF. Save a second projection, Save As, Close/Reopen and swap both ways. Confirm the selected frozen product label, original owner, recipient and payment amounts after each swap.
6. Once with a different residence, compare Basic/OFF values including balances, tax and RMDs. Verify explicit refusal in state ON and Advanced. Confirm SEP/SIMPLE results on the accepted B1 worksheet.

Stop after this checkpoint for user native acceptance. Further certification or NIIT requires separate authorization.

## Changed-file inventory

Paths relative to `src/main/java/com/daviddunn/retirementplanner/`.

- `app/export/ProjectionPdfExporter.java`, `app/projection/CompleteProjectionSnapshot.java`, `app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `domain/financial/Account.java`, `AccountFactory.java`, `AccountPortfolio.java`, `Roth401K.java`, `SpousalRothRolloverAuthorization.java`, `SpousalRothRolloverLinkage.java`, new `TraditionalGovernmental457B.java`, `RothEmployerAccount.java`, `Roth403B.java`, `RothGovernmental457B.java`
- `domain/income/IncomeSourceAttribution.java`, `domain/model/AccountType.java`
- `domain/projection/FederalRetirementDecision.java`, `ProjectedWithdrawalAllocator.java`, `ProjectionEngine.java`, `RothEmployerSuccession.java`, `SpousalIraRmdPolicy.java`, `SpousalRothOpeningTransfer.java`
- `domain/retirementownership/RetirementOwnershipDisposition.java`, `RetirementOwnershipResolver.java`, `Spousal401kRollover.java`
- `domain/rmd/Beneficiary401kRmd.java`, `EmployerPlanRmdService.java`, `OpeningRmdCalculator.java`, `OwnerRmdCalculator.java`, `OwnerRmdResult.java`, `RmdAccountCategory.java`, `SpousalIraRmdMembership.java`
- `domain/roth/RothConversionDestinationService.java`, `RothConversionEligibilityPolicy.java`
- `ui/dialogs/AccountDialog.java`, `OpeningRmdDialog.java`, `ui/views/AccountProjectionLedger.java`, `AccountsView.java`

Paths relative to `src/test/java/com/daviddunn/retirementplanner/`.

- `domain/projection/FederalOnlyExecutionTest.java`, `ProductionExhaustiveInterningTest.java`, `RetainedProjectionCodecTest.java`
- `domain/roth/EmployerRothAvailabilityTest.java`, `RothConversionEligibilityPolicyTest.java`, `RothEligibilityExecutionTest.java`
- `ui/charts/ProjectionPdfExportTest.java`

This report is the only new documentation path. Final `git diff --check` and standalone whitespace checks for the four new Java files and this report passed. Git emitted routine LF-to-CRLF notices. At closeout `main`, local upstream and the peeled checkpoint tag still matched preflight. The index was empty. Nothing was staged, committed or pushed.
