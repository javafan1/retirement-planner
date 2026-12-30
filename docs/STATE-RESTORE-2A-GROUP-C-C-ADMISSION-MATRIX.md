# Group C-C admission matrix

**30 December 2026 · Group C-C CERTIFIED · Native Windows acceptance passed 7/7**

The proposed 100 cells returned **87 calculations and 13 expected refusals**, exactly as proposed. They comprise 55 general or calculated-zero results (P), 32 qualification-dependent calculations (Q) and 13 retained refusals (R). A Q result can include a denied deduction. Zero means the named jurisdiction calculated a liability of zero.

## Reference profiles

The first five result columns give total Detailed state tax in dollars for 2026–2029, summed at stored precision and rounded once. Each column uses Spouse as Owner and January 1, 2027 death. Only the Michigan row changes permanent admissions.

| Column | Permanent ID | Income or additional account |
|---|---|---|
| Ends | `I05-MI-couplePrimaryDiesPension` | Primary pension ends at death |
| Survivor | `I05-MI-couplePrimaryDiesPensionSurv` | Primary pension changes to spouse survivor benefit |
| Both | `I05-MI-coupleSpouseDiesBothPensionSurv` | Primary continues own pension and receives spouse survivor benefit |
| Life | `I05-MI-couplePrimaryDiesCondLife` | Spouse receives qualified personal death principal once |
| Broker | `I05-MI-couplePrimaryDiesBroker` | Joint Brokerage supplies household cash before the two IRAs |

| State | Ends | Survivor | Both | Life | Broker | Additional calculations |
|---|---:|---:|---:|---:|---:|---:|
| AK | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| FL | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| NV | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| NH | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| SD | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| TN | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| TX | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| WY | P 0.00 | P 0.00 | P 0.00 | P 0.00 | P 0.00 | 15/15 |
| AZ | P 678.29 | P 678.29 | P 2370.00 | P 678.29 | P 408.71 | 15/15 |
| NC | P 2230.47 | P 2230.47 | P 5729.26 | P 1975.73 | P 775.31 | 15/15 |
| VA | P 927.76 | P 927.76 | P 5080.86 | P 927.76 | P 448.17 | 15/15 |
| MI | Q 3572.19 | Q 3835.69 | Q 8440.50 | Q 2543.69 | Q 1258.61 | 15/15 |
| IL | Q 1393.43 | Q 3289.28 | Q 10417.28 | Q 0.00 | Q 0.00 | 15/15 |
| KY | Q 0.00 | Q 0.00 | Q 2023.80 | Q 0.00 | Q 0.00 | 15/15 |
| GA | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 | 15/15 |
| OK | Q 1272.70 | Q 1272.70 | Q 5007.00 | Q 1246.79 | Q 567.29 | 15/15 |
| MS | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 | Q 0.00 | 15/15 |
| AL | R | R | R | Q 3427.99 | Q 1121.10 | 6/15 |
| PA | R | R | R | R | R | 0/15 |
| IA | R | R | R | R | R | 0/15 |

## Equivalent households and controls

For each column, the additional cases reverse the election, the death direction, or both. The pension that stops or pays a survivor benefit follows the deceased. Life principal follows the death trigger and other living payee. Joint Brokerage retains its original ownership. The three supplemental variants per column returned the same admission pattern as the reference. State tax amounts can differ with the actual account debited.

| Population | Calculated | Refused | Total |
|---|---:|---:|---:|
| Reference | 87 | 13 | 100 |
| Supplemental | 261 | 39 | 300 |
| All distinct Detailed cases | 348 | 52 | 400 |
| T01 Off controls | 400 | 0 | 400 |
| T03 reviewed Estimator controls | 400 | 0 | 400 |

Each Detailed cell ran six times through the controller, crossing absent, Basic and Advanced stored modes with both application preferences. All six versions agreed on annual evidence or the expected refusal. The 2,400 runs represent 400 distinct financial cases. The eight zero-tax jurisdictions also matched T01 ledger and financial rows after accounting for the enabled state calculation. See [annual checks](STATE-RESTORE-2A-GROUP-C-C-ANNUAL-EVIDENCE.md).

## Qualification boundaries

- Michigan assessed each original IRA independently and allowed no deduction for unverified pension or successor receipts. Illinois taxed unverified pensions conservatively. Kentucky, Georgia, Oklahoma, Mississippi and Alabama kept their existing recipient, age and classification checks.
- Alabama refused all 12 unclassified pension cells in 2026 because DB versus DC materially changed tax. Separate controls with explicit defined benefit and defined contribution classifications calculated for the primary-death survivor and spouse-death dual-pension cases under both elections. All eight calculated under each of T01, T03 and T05. The first year had zero Alabama tax for DB and positive tax for DC. These controls are outside the matrix.
- Pennsylvania and Iowa each refused 12 pension cases for missing retirement qualification and four Brokerage cases for missing distribution basis, beginning in 2026. Each also refused four life cases at source admission because the conditional classification is unavailable. No substitute tax, assumed basis or general conditional-income authority was introduced.

[Implementation report](STATE-RESTORE-2A-GROUP-C-C-IMPLEMENTATION-REPORT.md) · [Owner checklist](STATE-RESTORE-2A-GROUP-C-C-NATIVE-WINDOWS-ACCEPTANCE.md)
