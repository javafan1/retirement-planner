# Group C-A admission matrix

29 December 2026 · Detailed State Calculations with federal NIIT Off (T05). Certified scope confirmed on 30 December 2026. [Report](STATE-RESTORE-2A-GROUP-C-A-IMPLEMENTATION-REPORT.md) · [Readiness decisions](STATE-RESTORE-2A-GROUP-C-A-READINESS-AND-ADMISSION-PROPOSAL.md)

**79 calculations and 21 retained refusals.** P means proposed admission verified. Q means qualified within the facts below and verified, including the approved conservative treatment where applicable. R means refused before calculation. These are outcomes for the stated synthetic facts. The applicable adapter must still qualify each actual annual payment. Neither a residence nor an election alone establishes eligibility.

Columns use the suffixes of `I05-<state>-<suffix>`. SEP means `product-SEP_IRA-PRIMARY`. The reported plans model spouse death in 2033 before the required beginning date. The mixed plans model primary death in 2040 after that date. The same outcomes hold for the 80 mirrored election and death cases. The SEP plan has one living filer.

| State | reportedOwner | reportedBen | all18Owner | all18Ben | SEP | Principal constraint or evidence |
|---|:---:|:---:|:---:|:---:|:---:|---|
| MI | Q | Q | Q | Q | P | Unverified successor deduction excluded |
| IL | Q | Q | Q | Q | P | Assessed receipts only |
| AZ | P | P | P | P | P | Federal base and adjustments |
| NC | P | P | P | P | P | Taxable source and basis |
| VA | P | P | P | P | P | Age and phaseout |
| AK | P | P | P | P | P | Calculated zero |
| FL | P | P | P | P | P | Calculated zero |
| NV | P | P | P | P | P | Calculated zero |
| NH | P | P | P | P | P | Calculated zero |
| SD | P | P | P | P | P | Calculated zero |
| TN | P | P | P | P | P | Calculated zero |
| TX | P | P | P | P | P | Calculated zero |
| WY | P | P | P | P | P | Calculated zero |
| PA | Q | Q | R | R | R | Plan evidence and SEP classification missing |
| IA | Q | Q | R | R | R | Plan evidence and SEP classification missing |
| KY | Q | Q | R | R | R | Unclassified mixed products and SEP |
| GA | Q | Q | R | R | R | Unclassified mixed products and SEP |
| OK | Q | Q | R | R | R | Unclassified mixed products and SEP |
| MS | Q | Q | R | R | R | Unclassified mixed products and SEP |
| AL | Q | Q | R | R | R | Unclassified mixed products and SEP |

| Set | P | Q | R | Calculations |
|---|---:|---:|---:|---:|
| Permanent Michigan transitions | 1 | 4 | 0 | 5 |
| Supplemental candidates | 56 | 18 | 21 | 74 |
| Total | 57 | 22 | 21 | 79 |

Only the first row affects permanent counts. The mirror controls add 66 calculations and 14 refusals outside the 100 cells. The [focused test](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementHistoryTest.java) uses the same facts with T01, T03, then absent, Basic and Advanced raw modes under both preference values for T05. Each of the 180 scenarios has eight observations. All 360 prerequisite observations calculated. The 1,080 T05 observations produced 870 calculations and 210 controlled refusals. Every successful raw-mode and preference variant matched its reference annual graph.

## What qualifies a receipt

The tests keep the original account occurrence and check the actual active payee, purpose, gross amount, taxable inclusion and successor treatment. The pre-RBD cases start with the spouses' own Traditional IRAs. A real spouse succeeds to the modeled account during the run. Neither standalone inherited accounts, nonspouse beneficiaries, tax basis recovery nor undocumented alternative treatments are inferred. The links below describe qualification evidence for the modeling decision. State calculations continue to use the project's existing simplified rules and assumptions. This is a planning model, not a prediction of tax law in 2033–2041.

- **Michigan** follows the approved conservative policy. For a successor RMD, ordinary distribution or tax-funding receipt, the adapter records `UNKNOWN`, `SUCCESSOR_RETIREMENT_QUALIFICATION_UNAVAILABLE` and zero eligible dollars. A survivor's qualifying original IRA continues through its own age and limit test. In reported Beneficiary 2037, $9,870.84 of $19,118.96 is attributable to the qualifying original. Mixed Beneficiary 2041 preserves $10,000. The calculations make no new legal claim of entitlement.
- **Illinois** treats the federally included portion of a qualifying IRA distribution as retirement income, including IRAs that retain their federal character after inheritance. The existing adapter assesses Traditional and rollover IRA, 401(k) and 403(b) payments. It conservatively leaves unassessed SEP, SIMPLE and governmental 457(b) amounts in the base with a warning. A tax-free Roth transfer contributes no taxable receipt. See [IDOR letter IT 25-0006-GIL, p. 3](https://tax.illinois.gov/content/dam/soi/en/web/taxarchive/research/legal/letter-rulings/income-tax/2025/it25-0006-gil.pdf#page=3) and [Publication 120](https://tax.illinois.gov/research/publications/pubs/retirement-income.html).
- **Pennsylvania** uses an identifiable IRA, taxable-source and basis evidence, and the recipient's age at the applicable receipt. The reported controls qualify through the ordinary age route. No unsupported early-receipt exception is inferred from death. See [Revenue, Gross Compensation](https://www.pa.gov/agencies/revenue/forms-and-publications/pa-personal-income-tax-guide/gross-compensation).
- **Iowa** uses the surviving recipient's own age of at least 55 and fully attributable pretax IRA receipts reconciled to the signed base. No separate survivor waiver is needed. Early spending without the required evidence failed in both Iowa and Pennsylvania. See [Iowa Code §422.7(19)](https://www.legis.iowa.gov/docs/ico/section/422.7.pdf#page=6).
- **Kentucky** attributes taxable IRA receipts to the recipient's retirement pool. The reported amounts fit the $31,110 cap for that person. See [KRS 141.019](https://apps.legislature.ky.gov/law/statutes/statute.aspx/k.pdf?id=57914).
- **Georgia** checks the actual recipient's retirement age and taxable IRA income against that recipient's exclusion. These senior cases stay below the applicable limit. See [DOR retiree guidance](https://dor.georgia.gov/retirees-faq) and [IT-511, Schedule 1](https://dor.georgia.gov/document/document/2025-it-511-individual-income-tax-booklet/download#page=48).
- **Oklahoma** applies one $10,000 qualifying retirement limit to the actual recipient. There is no transferred unused spouse limit. In 2037 the Beneficiary payment leaves $9,118.96 before further allowances. See the [Tax Commission guidance](https://oklahoma.gov/tax/helpcenter/income-tax.html) and [illustrative death-benefit letter LR-11-051](https://oklahoma.gov/content/dam/ok/en/tax/documents/resources/rules-and-policies/letter-rulings/2011/LR-11-051.pdf). The letter is fact-specific.
- **Mississippi** checks the dated retirement conditions and actual recipient. These direct spousal IRA receipts occur after age 59½ throughout the relevant interval. No early-distribution exemption is inferred. See [Title 35, Part III, chapter 07](https://www.dor.ms.gov/sites/default/files/Individual/Part%20III%20Income%20and%20Franchise.pdf#page=18) and [DOR guidance](https://www.dor.ms.gov/individual/individual-income-tax-frequently-asked-questions).
- **Alabama** uses the active senior's taxable IRA pool with the $6,000 limit. The separate eligible federal liability deduction for reported Beneficiary 2037 is $91.896 before rounding. The cash federal tax is $301.896. See [Schedule RS instructions](https://www.revenue.alabama.gov/wp-content/uploads/2025/01/24schrsinstr.pdf) and [Schedule RS](https://www.revenue.alabama.gov/wp-content/uploads/2026/01/25f40.pdf#page=37).

## Ordinary coverage and refusal boundaries

Arizona, North Carolina and Virginia retain federal reconciliation, source checks, existing adjustments, basis restrictions, filer ages and phaseouts as applicable. Each of the eight zero-tax jurisdictions supplies an affirmative calculation with its own residence and applicable provenance. Florida keeps its existing presentation. The ledger digest and annual financial observations match the T01 control with state calculation enabled. The [independent worksheets](../src/test/java/com/daviddunn/retirementplanner/ui/controller/DetailedRetirementOracles.java) check annual liabilities, taxable inclusion, Medicare and tax funding without calling production calculators.

Pennsylvania and Iowa lack the required mixed employer legal-plan evidence and SEP classification. The other five R jurisdictions lack the necessary coverage for SEP, SIMPLE and governmental 457(b) receipts. All seven refuse both expanded elections and ordinary SEP. Preflight and the controller report the same qualification gap. There is no fallback to a zero result, federal-only execution or Estimator. A future state-specific decision would need source classification, qualification evidence, annual reconciliation and replay tests. No restoration phase is approved for these gaps. T01 and T03 remain available for the tested facts. Earlier equivalent detailed success beyond the [readiness evidence](STATE-RESTORE-2A-GROUP-C-A-READINESS-AND-ADMISSION-PROPOSAL.md) is unknown.
