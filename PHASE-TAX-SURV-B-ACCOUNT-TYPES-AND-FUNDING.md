# TAX-SURV-B — Account types and funding certification

## Executive summary

TAX-SURV-B adds four ordinary account-balance types using the same CASH classification, investment return, funding strategies and receipt logic as Checking and Savings. The original account and input owner are carried through execution and history. Effective taxable/cash survivor ownership is reserved for TAX-SURV-C.

The TAX-SURV-A-R1 report and approved implementation taxonomy agree. At preflight, main and its local upstream pointed to `926d922228e4fe95ad1e6b7138bd07c498720749`. The index was empty. The `AGENTS.md` and canonical modeling guide edits and the untracked TAX-SURV-A report predated this phase.

| Accounts label | Canonical type | Plan JSON subtype | Financial class |
|---|---|---|---|
| Certificate of Deposit (CD) | `CERTIFICATE_OF_DEPOSIT` | `certificateOfDeposit` | CASH |
| Money Market | `MONEY_MARKET` | `moneyMarket` | CASH |
| Treasury Bills | `TREASURY_BILLS` | `treasuryBills` | CASH |
| Taxable Other | `TAXABLE_OTHER` | `taxableOther` | CASH |
| Checking and Savings | `CHECKING`, `SAVINGS` | `checking`, `savings` | CASH |
| Brokerage | `BROKERAGE` | `brokerage` | TAXABLE |

## Production changes and reuse

- `AccountType.java` appends the four stable enum values. All four use CASH for financial decisions and the established taxable chart grouping shared with Checking and Savings. They permit joint ownership and have neither retirement ownership restrictions nor owner RMDs.
- `CertificateOfDepositAccount.java`, `MoneyMarketAccount.java`, `TreasuryBillsAccount.java` and `TaxableOtherAccount.java` are the explicit constructor-based Jackson subclasses. Each reuses the account balance and ownership rules in `Account.java`.
- `AccountFactory.java` supplies constructors and editor choices. `AccountDialog.java` adds selection-specific help using the existing tooltip and accessibility path. The existing Accounts and wizard add, edit, validation and removal paths consume the shared factory. Ownership is Primary, Spouse or Joint for a married household and Primary for a single-person household.
- `Account.java` registers the plan subtypes. `RetainedProjectionSnapshot.java` admits the corresponding concrete account classes. The retained format already records enum type, original owner, opening balance and occurrence identity. This adds values to the inventory without a new schema, field, replay policy, repository or migration. Older snapshots retain their existing interpretation.

## Financial execution and boundaries

The withdrawal strategies continue to read tax class. Taxable First orders CASH before TAXABLE, TAX_DEFERRED and ROTH. Tax Deferred First orders TAX_DEFERRED, CASH, TAXABLE and ROTH. Within a category, existing portfolio order governs. The current allocator debits the required amount up to available balance and moves to the next eligible occurrence as needed. Spending and tax funding use the canonical settlement and explicit zero taxable principal evidence. No change was made to the allocator, growth allocation, tax solver, NIIT checks, state adapters, RMDs, Roth conversions, retirement succession or Social Security.

The modeled annual return applies through existing balance-weighted allocation. Account growth creates no separately classified interest, dividends, gains or NIIT receipts. Brokerage retains its unknown taxable gain treatment and applicable Advanced refusal. An otherwise admitted Advanced CASH principal draw uses the same zero taxable evidence as Checking. Other mode, state and analyzer admission restrictions still govern supported execution.

CDs are liquid in the model, with maturity, renewal, contract yields and penalties outside scope. Money Market represents deposits. Mutual funds already included in Brokerage stay there. Treasury Bills use liquid modeled value, with discount accrual, maturities, reinvestment ladders, separate interest taxation and state exemptions outside scope. Taxable Other is a generic cash equivalent. The model uses no gain realization, investment cost basis or inherited basis adjustment. Actual product liquidity and taxes can differ materially.

## Modeling Policy Documentation Impact

The preexisting **Taxable Account Growth, Taxation, and Survivorship** section describes first-death ownership transfers as current behavior. After native acceptance, replace that claim with: “Eligible taxable and cash accounts retain their configured original owner through household projections. Effective first-death ownership transitions remain planned for TAX-SURV-C.” Describe the four implemented products as CASH, state that Taxable Other follows Checking for growth, spending and tax funding, and document the simplified product and tax treatment above. Preserve unrelated edits in the canonical guide. Reconcile DOC-1 with the new registrations, ordinary withdrawal and historical evidence, and keep actual survivor ownership listed as pending. Relate the sequencing to FED-D5. The living documents were left in their preexisting state pending native acceptance.

## Native Windows acceptance checklist

Use a synthetic married household. Verify the exact four editor labels in Accounts and the wizard. Enter distinct names and a mix of Primary, Spouse and Joint ownership. Edit names and balances, delete a disposable account, and verify one visible occurrence per entry. Repeat account creation with a single person and verify Primary is the available owner.

1. In Basic/OFF, use zero return and set $15,000 annual spending. With $100,000 in Taxable Other and no other income or expenses, verify the $15,000 debit and $85,000 balance. Set the first CASH account to $6,000 and the next to $9,000. Verify the ordered debits and depletion. Reduce the second to $4,000 and verify the structured $5,000 shortfall. Add a positive plan return and confirm growth follows proportional opening balances.
2. With a synthetic $500,000 original Traditional IRA, eligible Roth IRA, $1,000 of the new CASH product and $10,000 of Savings, run a $50,000 fixed conversion in 2026. With the fixture’s joint filing status, zero growth and no other taxable income, check $1,780 federal tax funded in CASH order through $1,000 and $780. Use a supported state-enabled plan with positive state tax and confirm the same cash funding and source evidence. Exercise Medicare and healthcare expenses with an age-eligible plan.
3. Switch residence among supported and unsupported state-tax jurisdictions with taxes OFF. Federal balances and cash flows should match. Run a supported Advanced CASH-only spending case. Replace the CASH source with Brokerage and verify the existing unsupported-source refusal where applicable.
4. Save As, close, reopen, and overwrite the synthetic plan. Check retained account types, owners and balances, adjacent backup, both History Swap directions, and both Results PDF choices. Verify exported values match the selected result and exporting leaves History intact. Check that repeated projections and reopens retain one occurrence per account.

Native Windows acceptance is pending. No survivor transition, inherited basis change or TAX-SURV-C work is included.

## Automated funding and persistence evidence

- Each product covers $10,000 of recurring and $5,000 of one-time spending from $100,000, leaving $85,000 and zero taxable principal. A second pass uses Tax Deferred First with $6,000 and $9,000 CASH balances to verify ordered depletion. Reducing the second balance to $4,000 produces a structured $5,000 shortfall without a fabricated completed year.
- Each product and the Checking control fund the federal liability on a $50,000 IRA-to-Roth conversion. With the default $32,200 joint standard deduction, $17,800 at 10% yields $1,780. Two CASH receipts debit $1,000 and $780, each with zero taxable amount. Assets close at $509,220. A supported Arizona joint-filer case also verifies positive state tax, same CASH ordering, unchanged conversion AGI and asset conservation.
- A Medicare-eligible age-80 fixture combines an $808,000 IRA and $100,000 in the product at 2% growth. An independently pinned 20.2 divisor produces a $40,000 RMD. Growth totals $18,160. The RMD and CASH funds cover the healthcare and Medicare obligations, and CASH pays the separately verified $780 federal tax. Per-account balances and the household settlement reconcile to cents.
- Full retained federal graphs for each product match across 50 selected states in Basic and Advanced for the spending fixture. The state adapter spy, zero state tax and absent Arkansas proof establish OFF routing. Existing Advanced Brokerage refusal and federal retirement succession tests remain in the same focused class.
- The production Results test saves all four new types with duplicate display names and distinct occurrences in a retained six-family plan. It checks all four wire subtypes and the restored owners, rejects an unknown discriminator, verifies the overwrite backup and exercises both Swap directions and Results PDF View/Save on the selected immutable graphs. The historical fixture uses zero opening balances for the new products to retain its existing independent tax expectations.
- The existing seeded fixed-horizon Monte Carlo comparison path produces the same results for the four products as for Checking, with $9,000 remaining after $1,000 spending. Analyzer serializers still use the shared retained account representation. Existing analysis repository coverage runs independently. No new analyzer admission, federal-only analyzer dispatch or longevity profile is certified here.

Earlier focused iterations exposed fixture assumptions about joint filing, the lack of a completed year on shortfall, Arizona's annual filer context and cent normalization in cash reconciliation. The corrected fixtures use the existing financial and admission rules.

## Verification and change inventory

Java was Eclipse Temurin 25.0.4.1+1. Both runs used IntelliJ IDEA Community Edition 2025.2.6.2 bundled Maven, offline mode, and `-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository`.

- Focused invocation used `-Dtest=FederalOnlyExecutionTest,AccountTypeTest,AccountsWizardStepTest,JsonRetirementPlanRepositoryTest,ProjectionPdfExportTest,ProjectionSnapshotPersistenceTest,AnalysisSnapshotRepositoryTest,MonteCarloStrategyComparisonTest test`. It ran 269 tests, all passed, zero failures, errors or skips, exit 0. Log `target/tax-surv-b-verified-focused.log`. The four product-specific editor edit/removal cases were added to the final bounded run after this focused compile.
- The full bounded invocation uses the literal trimmed selector from `target/r2a4-suite-selector.txt` as `-Dtest`, followed by `test`. Its starting SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The selector contains the repository's existing exclusions for expensive benchmark, capacity, longevity and Monte Carlo cases. This phase makes no claims for those excluded cases.

Production paths changed are listed above. The test changes are in `FederalOnlyExecutionTest.java`, `ProjectionPdfExportTest.java`, `AccountsWizardStepTest.java` and `MonteCarloStrategyComparisonTest.java`. This report is the only new phase documentation. Tests use synthetic inputs and temporary test repositories. No private plan, canonical policy, DOC-1, settings file, product schema, Git index or Git history was changed. Logs are in the ignored build directory. Git whitespace check and direct whitespace inspection of the added files found no problems.

The unchanged bounded suite ran **6,288 tests**, with **6,253 passed**, **35 skipped**, **zero failures**, **zero errors** and Maven exit **0** in 10 minutes 50 seconds. The wizard class passed all 24 cases, including the four product edit/removal cases. The ending selector SHA-256 matched the starting hash. Log: `target/tax-surv-b-bounded.log`. No test timeout occurred. Automated verification is complete and native Windows acceptance is pending.
