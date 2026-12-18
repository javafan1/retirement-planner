# B2-E2 native Windows acceptance

**Passed.** The owner confirmed completion of the entire procedure below. Rows 1–2 exercise fresh legacy calculations. Rows 3–13 exercise reopening and reporting of controlled independent results, including both Swap directions. Fresh independent desktop initiation remains deferred.

When repeating the procedure, record the build, settings, row, result and first discrepancy for each of the 13 files below. The seven target inputs are the original Baselines in rows 3–9. Independent calculation is controlled until B3. Opening a result does not exercise a new independent calculation.

## Setup and generation

Use the B2-E2 working tree on Windows with Java 25. From the repository root the following command recreates all fixtures with synthetic inputs, the production repositories and fresh history components. It also checks the controlled calculations and reopens the histories. The files are already generated locally. Regenerate after cleaning, changing checkout paths or moving to another computer. Keep manual test copies separate from the generated directory.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
& $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Dtest=IndependentFederalRestorationTest' test
```

Record initial preferences. Use **View > Planning Mode & State Taxes** to set state/local income taxes OFF for the two fresh controls. Keep the supplied plan modes and residence. Set the new-plan default to Basic for the replay checks. Keep the state preference OFF for those checks too. The independent election stored in each file is state OFF and NIIT ON, regardless of the old mode field. Do not Apply any plan edits. Restore preferences when done.

## Desktop calculations

Copy each input-only JSON to a separate working name. **File > Open**, then **View > Results Summary > Recalculate Projection**. Check **View Yearly Details** and **View > Account Projection Ledger** against the named checks below. Use Results **View PDF** and **Save PDF**. Compare the plan, years, tax disclosure and displayed amounts. Use **Save As**, close and reopen. The same current results and original ownership must return.

| Row | Exact path | Settings and expectation |
|---|---|---|
| 1 | `target/b2e2/windows/L03-MI-couplePrimaryDiesYoung.json` | Advanced, MI, OFF. Legacy V5, young primary death, A0 first. Use Y below. |
| 2 | `target/b2e2/windows/L03-FL-all18SpouseDiesBen.json` | Advanced, FL, OFF. Legacy V9, spouse dies, primary Beneficiary. Use B below. |

## Independent history

For rows 3–13 open the **exact** path in place. Each file uses its own path-bound `.retirement-planner-projections/<owner>/` directory beside the plan. Copying just the JSON breaks history. Wait for restoration, then use **File > Save As** to make a working copy within the app. Reopen that copy. Leave Recalculate untouched. A missing or stale role is a failure.

1. Verify Results Summary, original dates, NIIT, state OFF and Current ending investable assets. Compare to the right-hand amount below. Both roles are V10. Current has a $100 higher initial last account than the original Baseline.
2. Select **Swap Current and Baseline** in Results, save, close and reopen. Verify the left-hand amount, original account order and owner changes in the ledger. Apply the named financial checks below. Compare View PDF with Save PDF for the selected result. Expect state OFF and calculated NIIT. Check the limited-scope disclosure and annual exclusions for M, B and P. Check Owner-Accessible V1 for Y. Use yearly details for cents omitted from compact PDF totals.
3. Swap back, save and reopen. Expect the right-hand amount again and the original Baseline intact. Record each role's result identity before and after the exchange. No new projection should be needed.

| Row | Exact path | Stored field, residence and treatment | Original → Current ending assets |
|---|---|---|---:|
| 3 | `target/b2e2/windows/I02-MI-couplePrimaryDiesYoung.json` | Advanced, MI, Y, primary dies, spouse owns A0 | $876,772.73 → $876,872.73 |
| 4 | `target/b2e2/windows/I02-MI-all18Owner.json` | Advanced, MI, M, primary dies, spouse Owner | $2,324,832.57 → $2,324,932.57 |
| 5 | `target/b2e2/windows/I02-MI-all18Ben.json` | Advanced, MI, B, primary dies, spouse Beneficiary | $2,322,331.21 → $2,322,431.21 |
| 6 | `target/b2e2/windows/I02-FL-all18Owner.json` | Advanced, FL, M, primary dies, spouse Owner | $2,324,832.57 → $2,324,932.57 |
| 7 | `target/b2e2/windows/I02-FL-all18Ben.json` | Advanced, FL, B, primary dies, spouse Beneficiary | $2,322,331.21 → $2,322,431.21 |
| 8 | `target/b2e2/windows/I02-FL-all18SpouseDiesOwner.json` | Advanced, FL, M, spouse dies, primary Owner | $2,324,832.57 → $2,324,932.57 |
| 9 | `target/b2e2/windows/I02-FL-all18SpouseDiesBen.json` | Advanced, FL, B, spouse dies, primary Beneficiary | $2,322,331.21 → $2,322,431.21 |
| 10 | `target/b2e2/windows/I02bas-MI-coupleSpouseDiesYoung.json` | Basic, MI, Y, spouse dies, primary owns A1, deliberately first in list | $876,772.73 → $876,872.73 |
| 11 | `target/b2e2/windows/I02bas-MI-all18SpouseDiesBen.json` | Basic, MI, B, spouse dies, primary Beneficiary | $2,322,331.21 → $2,322,431.21 |
| 12 | `target/b2e2/windows/I02-FL-positive-with401k.json` | Advanced, FL, P, primary Brokerage, both alive | $1,099,573.92 → $1,099,678.92 |
| 13 | `target/b2e2/windows/I02bas-FL-positive-with401k.json` | Basic, FL, P, same ownership and results | $1,099,573.92 → $1,099,678.92 |

## Financial checks on original inputs

- **Y** Both born 1978. In 2027 the deceased IRA is restricted, the other IRA supplies $30,000 and both end at $470,000. In 2028 the first original account funds $30,000 and $1,613.64 of tax for the survivor, ending at $438,386.36. The other stays at $470,000. No RMD, conversion or NIIT due. Strict NIIT has no bounded exclusions.
- **M and B** In 2040 RMD and AGI are $72,000, tax $4,280, ending assets $2,338,685.20. Three designated Roth transfers totaling $475,000 reach the survivor Roth on January 1, 2041. Check original account names and survivor payee. Bounded NIIT is zero with Brokerage exclusions. **M** uses Owner IRA treatment, 2041 RMD $92,035.59 and tax $11,417.83. **B** keeps Beneficiary IRA treatment, 2041 RMD $103,405.39 and tax $13,919.19. Beneficiary assets cannot be converted.
- **P** The additional Traditional 401(k) starts at $10,000 and grows 5%. In 2030 the $294,240 conversion plus $5,760 recognized annuity income gives $300,000 MAGI and $218.88 NIIT. Brokerage funds $16,239.20 spending and $49,686.88 tax, closing at $39,073.92. Unmodeled gains stay excluded. No survivor transfer.

## Automated-only evidence

The fixture command invokes the existing controlled independent worker. It does not add an editor or a launch button. Use the automated checks in the [implementation report](TAX-CONFIG-B2-E2-INDEPENDENT-FEDERAL-RESTORATION.md) for strict versus bounded selection, frozen payload and digest validation, tamper rejection, refusal diagnostics, exact unrounded debits and full compatibility. The desktop can inspect accepted independent results and swap them. Fresh independent entry through a future UI remains a separate acceptance requirement.
