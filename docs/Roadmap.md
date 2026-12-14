# Aledrix restoration and development roadmap

## Current checkpoint

[R4E-D](../R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md) certifies bounded federal restoration. R4E-B restored recognized-source NIIT and representative taxable-account execution with state/local taxes OFF. R4E-C composed that authority with supported federal retirement and survivor treatment across the 18 original products. The owner accepted the Planning Mode & State Taxes workspace and the 22 native checks. [CALC-COMPAT-A](../ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.md) records execution coverage and gaps. A successful projection alone does not establish financial correctness.

## Dependency order after R4E-D

TAX-CONFIG-A completed the [audit](../TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md) and [inventory](../TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv). The [migration plan](../TAX-CONFIG-A-TARGET-ARCHITECTURE-AND-MIGRATION-PLAN.md) proposes Alternative A as the destination and C for incremental migration. TAX-CONFIG-B1 and later implementation require separate owner approval.

The [approved policy](../AGENTS.md#financial-calculation-and-licensing-separation) targets all six combinations of state tax (`OFF`, `ESTIMATOR`, `INDIVIDUAL_STATE`) and federal NIIT (`OFF`, `ON`) for single and married households. Legacy mode dependencies and coverage gaps remain. Reuse canonical calculations, preserve financial safeguards and historical evidence, and obtain owner approval for material scope reductions. Basic and Advanced are reserved for future UI-only licensing, entirely deferred. Individual controls and menu options may remain visible but disabled.

**Independent user control of NIIT ON/OFF is a high priority.** The sequence below sets development priorities. After the relevant design audits, the owner must approve the architecture and internal phase boundaries. R4E-D selects no new tax architecture and authorizes no implementation.

| Order | Phase | Objective |
| --- | --- | --- |
| 1 | TAX-CONFIG-A | Audit independent NIIT and tax configuration and design options for owner review. |
| 2 | TAX-CONFIG-B | Implement the approved independently configurable tax policy and integrate fresh desktop projection execution. |
| 3 | FED-COMPAT | Complete ordinary federal retirement compatibility. |
| 4 | NIIT-RESTORE | Complete functional integration of bounded NIIT. |
| 5 | EST-RESTORE | Complete state estimator integration. |
| 6 | STATE-RESTORE | Restore applicable existing detailed state calculators. |
| 7 | ANALYZER-CORE | Restore shared analyzer infrastructure. |
| 8 | SS-RESTORE | Restore the Social Security analyzer. |
| 9 | MC-RESTORE | Restore the Monte Carlo analyzer and complete integrated analyzer certification before financial enhancements. |
| 10 | BASIS | Model aggregate cost basis as the foundation for later gain recognition and pricing. |
| 11 | INVEST-INCOME | Model annual taxable investment distributions and configurable reinvestment. |
| 12 | NIIT-COMPLETE | Expand investment income and NIIT source classification. |
| 13 | EXPANSION | Add further states and future financial capabilities. |

Current restoration gaps remain open for review. Comprehensive insurance product modeling remains outside approved product scope. Follow the [mandatory scope policy](../AGENTS.md#mandatory-financial-scope-management) for each implementation phase.

The entries below are retained development notes. The current financial policies and limitations are documented in [Aledrix modeling policies and limitations](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md).

## Earlier work notes

8.6 roadmap

Here's the roadmap I have in mind for today
Phase 1 – Domain
✅ Create RothConversionStrategy enum
✅ Add it to WithdrawalAssumptions
✅ Update JSON serialization/deserialization
✅ Update RetirementPlanFactory and any sample/demo data
Phase 2 – UI
✅ Add a "Roth Conversion Strategy" control to the Assumptions view
✅ Add help text explaining what "Fill 22% Bracket" means (using the help icon infrastructure we built)
Phase 3 – Planning Engine
✅ Create TaxBracketCapacityCalculator
✅ Create RothConversionPlanner
✅ Unit test both thoroughly
Phase 4 – Projection Engine
Integrate the planner into the annual projection
Update account balances
Recalculate taxes after the conversion
Store the conversion amount in ProjectionYear

8.3


Version 1.1 — Economic Growth Engine
✅ CompoundGrowthService
✅ Healthcare Inflation assumption
✅ Expense Growth Models
✅ Medicare Premium Growth
✅ Remove duplicated compound-growth calculations

Version 1.2 — Roth Conversion Simulation
Strategy framework
Traditional → Roth transfers
Results View enhancements
Projection Year details

Version 1.3 — Strategy Comparison
Baseline vs. strategy
Lifetime tax comparison
Lifetime Medicare comparison
Lifetime RMD comparison
After-tax estate comparison

If I were writing Version 1.0 today, it would be:

-Core Projection ✅
Assets
Income
Expenses
Taxes
RMDs
Medicare
-Roth Conversion Simulation (next)
Strategy selection
Asset migration
Tax impact
Results view
Details dialog
-Strategy Comparison
Baseline vs. strategy
Lifetime summaries
RMD reduction
Medicare savings
After-tax estate
-Additional Decision Modules
Social Security claiming
Pension start dates
Withdrawal strategies

8.2 




That gives us room to use the same assumption later for:

Medicare Part B
Medicare Part D
Medigap premiums
Medicare Advantage premiums
Long-term care insurance
Out-of-pocket medical expenses

In other words, we'd have four major economic assumptions in your planner:

Assumption	Suggested Default
General Inflation	2.5%
Investment Return	7.0%
Healthcare Cost Growth	5.5%
Social Security COLA	2.5–3.0%

7.29

Phase 1 – Cash Flow Engine
Annual income
Annual expenses
Investment growth
Portfolio withdrawals
End-of-year balances

Status: ✅ Complete (MVP)

Phase 2 – Tax Engine
Federal tax brackets
Standard deduction
Filing status
Michigan income tax
Effective & marginal tax rates

This is where we'll start today.

Phase 3 – Withdrawal Engine
Taxable accounts first
Traditional IRA/401(k)
Roth IRA
Cash reserves
Configurable withdrawal strategies
Phase 4 – RMD Engine
Calculate annual RMDs
Apply IRS life expectancy tables
Force minimum withdrawals
Feed taxable income into the Tax Engine
Phase 5 – Social Security
Benefit timing
Taxability of benefits
Survivor benefits
COLA
Phase 6 – Medicare
IRMAA
Medicare premiums
Net retirement income
Phase 7 – Advanced Planning
Roth conversions
Multi-year tax optimization
Legacy projections
Monte Carlo simulation

7.24

v0.1    MVP

v0.2.1  Tax-Aware Domain Foundation
v0.2.2  Account-Level Projection
v0.2.3  Tax Engine
v0.2.4  RMD Engine
v0.2.5  Medicare / IRMAA
v0.2.6  Survivor Scenarios
v0.2.7  Roth Strategy & Reporting

7.21 roadmap

Planning Assumptions

[ Investment ]

Expected Return
Inflation
Cash Return

[ Taxes ]

Federal Tax Model
State
Roth Conversion Target
Capital Gains

[ Social Security ]

COLA
Taxability
Claiming Strategy

[ Healthcare ]

IRMAA
Medicare Inflation

[ Longevity ]

Life Expectancy
Override Ages

[ Simulation ]

Projection Years
Monte Carlo Trials

Retirement Planner
├── Household
├── Accounts
├── Income Sources
│     ├── Social Security
│     ├── Pensions
│     └── Other Income
├── Planning Assumptions
├── Projection
│     ├── Summary
│     ├── Yearly Table
│     ├── Charts
│     └── Scenario Comparison
└── Reports
├── PDF
├── Excel
└── Print

Projection Summary
================================================================

Household
Planning Assumptions
Projection Results

---------------------------------------------------------------
Year | Begin | Growth | Income | Expenses | Taxes | End Assets
---------------------------------------------------------------
2027
2028
2029
...

---------------------------------------------------------------

Summary Statistics

Ending Portfolio Value
Total Investment Growth
Total Withdrawals
Total Taxes Paid
Total Social Security
Total Pension Income
Highest Tax Bracket
First RMD Year
Age Assets Reach Peak
Age Assets Reach Minimum


7.14 MVP classes

RetirementPlan
│
├── Household
│     ├── Person (David)
│     ├── Person (Lisa)
│     ├── Expense*
│     └── getAllAccounts()
│
├── PlanningAssumptions
│
Person
│
├── Account*
├── IncomeSource*
│
Account
│
├── TraditionalIRA
└── RothIRA

IncomeSource
│
├── Pension
└── SocialSecurity

7.12

Retirement Timeline Events object

2026
---------
Retire

Begin Pension

2028
---------
Lisa begins Medicare

2030
---------
David claims Social Security

2033
---------
Lisa claims Social Security

2035
---------
Roth conversions complete

2036
---------
First IRMAA surcharge

2038
---------
David begins RMDs

2040
---------
Mortgage paid off

2051
---------
Estimated portfolio peak

2064
---------
Portfolio becomes 80% Roth
