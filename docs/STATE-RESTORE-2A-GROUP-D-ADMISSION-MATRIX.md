# STATE-RESTORE-2A Group D · Admission matrix

**100 observed Detailed cases · 88 calculated · 12 expected refusals.** [Group D certification](STATE-RESTORE-2A-GROUP-D-CERTIFICATION.md) · Owner Windows acceptance 8/8 PASS. [Implementation](STATE-RESTORE-2A-GROUP-D-IMPLEMENTATION-REPORT.md) · [Annual evidence](STATE-RESTORE-2A-GROUP-D-ANNUAL-EVIDENCE.md) · [Windows checklist](STATE-RESTORE-2A-GROUP-D-NATIVE-WINDOWS-ACCEPTANCE.md)

## Five permanent T05 transitions

| Key | Michigan input | Former barrier | Independent V4 annual |
|---|---|---|---:|
| A | [I05-MI-couplePrimaryDiesCondDate](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDate.json) | State integration unavailable in 2027 | 8 |
| B | [I05-MI-couplePrimaryDiesCondDeath](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesCondDeath.json) | State integration unavailable in 2027 | 8 |
| C | [I05-MI-coupleSpouseDiesCondDeathLump](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesCondDeathLump.json) | State integration unavailable in 2027 | 8 |
| D | [I05-MI-couplePrimaryDiesFullSchedOwner](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-couplePrimaryDiesFullSchedOwner.json) | Unclassified Brokerage | 22 |
| E | [I05-MI-coupleSpouseDiesFullSchedBen](STATE-RESTORE-2A-GROUP-D-samples/I05-MI-coupleSpouseDiesFullSchedBen.json) | Unclassified Brokerage | 22 |

Each input had a calculated Off/NIIT Off control (I01, annual 16) and reviewed Estimator/NIIT Off control (I03, annual 21). Matching I02, I04 and I06 outcomes remain refusals. No admission in another register row follows from these five. The permanent register and state matrix have different denominators.

## Shared state observations

Each number is closing investable dollars in 2029 for A–C or 2037 for D–E. The 60 direct cells yielded 54 calculations. The 40 mixed cells yielded 34. Refusal cells have no accepted amount.

| State | A · date | B · death monthly | C · lump | D · Owner | E · Beneficiary |
|---|---:|---:|---:|---:|---:|
| MI | 866,721.43 | 878,721.43 | 873,611.98 | 1,427,066.04 | 1,420,626.18 |
| AK | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| FL | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| NH | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| NV | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| SD | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| TN | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| TX | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| WY | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| AZ | 868,841.20 | 880,841.20 | 872,841.20 | 1,431,703.02 | 1,424,182.60 |
| NC | 867,096.20 | 879,096.20 | 871,096.20 | 1,429,170.78 | 1,421,511.32 |
| VA | 868,557.71 | 880,557.71 | 872,557.71 | 1,419,155.40 | 1,410,712.67 |
| IL | 869,611.98 | 881,378.55 | 873,493.73 | 1,428,325.86 | 1,421,514.92 |
| KY | 869,598.20 | 881,492.14 | 873,446.93 | 1,430,878.62 | 1,423,074.41 |
| GA | 869,611.98 | 881,611.98 | 873,611.98 | 1,435,420.34 | 1,427,193.29 |
| OK | 868,189.84 | 880,189.84 | 872,189.84 | 1,425,967.12 | 1,417,879.13 |
| MS | 869,611.98 | 881,611.98 | 873,611.98 | 1,439,634.14 | 1,432,823.20 |
| AL | 865,133.29 | 877,133.29 | 869,133.29 | Pension | Pension |
| PA | Source | Source | Source | Source | Source |
| IA | Source | Source | Source | Source | Source |

- **Source** means the existing PA/IA conditional non-pension classification guard blocked execution, including before a first receipt. Other PA/IA controls retain pension qualification and basis checks. Editing pension dates or type cannot establish missing state eligibility.
- **Pension** means unresolved Alabama DB versus DC classification in 2034. Both scheduled profiles passed separate Alabama-only controls with both pensions classified as DB and with both classified as DC. The 100 cells keep the original inputs.
- AK, FL, NH, NV, SD, TN, TX and WY reported calculated zero. Federal rows matched after the state-enabled flag adjustment and ledger digests matched exactly. MS also reached zero for these amounts under its own recipient rules.
- MI assesses original retirement receipts separately. AZ, NC and VA apply the existing adjustments and rates. IL keeps the benefit taxable after retirement subtractions. KY, GA and OK apply recipient limits. AL accounts for eligible federal liability separately from federal cash tax. Unknown Brokerage basis stays unknown.
- Arkansas is governed by the separate 3A/3B work. Its qualified principal permission does not cover taxable payments.

## Controls

The controller ran all 100 financial inputs under I01 and I03, then each I05 cell with absent, Basic and Advanced stored mode crossed with both preferences. All 200 prerequisites calculated. All 600 Detailed observations reproduced the expected annual graph or boundary. Each calculation retained its own tax funding. The worksheets compare source and recipient amounts, minimums, ownership, cash, deductions and tax, allowing for different projected balances across configurations.

Additional Michigan I01/I03/I05 controls mirror the monthly and lump death directions with Beneficiary elections, and cross both scheduled elections with the opposite death. A separate spouse fixed-date case checks cessation. The matrix files are local build outputs under `target/group-d-matrix`. The [permanent comparison](STATE-RESTORE-2A-GROUP-D-IMPLEMENTATION-REPORT.md#permanent-comparison) covers legacy routes, independent NIIT refusals and unchanged inputs separately.
