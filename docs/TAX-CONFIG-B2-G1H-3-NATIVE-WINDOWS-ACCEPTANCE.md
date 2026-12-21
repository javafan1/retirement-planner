# G1H-3 native Windows acceptance

**Certified on 21 December 2026** · [Implementation and open decisions](TAX-CONFIG-B2-G1H-3-FEDERAL-INCOME-FUNDING-AND-REPORTING.md)

Launch Aledrix from the working tree with Java 25. Use the synthetic files in `target\b2g1h3\windows`. Keep their associated history files together. Use **Save As** for working copies. On each, check the reopened result and **Recalculate Projection**. State tax should be OFF and NIIT should read **Not Modeled**, even with a Michigan residence and the application preference for state taxes enabled.

| File | What to check |
|---|---|
| `Contract.json` | With no raw mode, edit the quoted annuity. A duplicate must require fresh contract confirmation without an NIIT assertion or Michigan execution warning. Cancel the duplicate. Rename the original and save. In 2030–32, gross is $14,400 each year and taxable amounts are $5,760, $13,040 and $14,400. Remaining investment after the first two years is $1,360 then $0. |
| `Premium.json` | Advanced raw field. The spouse dies in 2035. Annual expenses for 2034–36 are $31,200, $30,300 and $30,000. In 2035 check $82,360 gross, including $10,000 excluded principal, $20,325.20 RMD, $25,000 conversion and $2,434.80 Medicare. The primary receives the beneficiary IRA in 2036 and the deceased spouse's Roth follows its own ownership rule. |
| `Access.json` | Basic raw field. Check $10,000 excluded in 2027. The original primary IRA is restricted that year. In 2028 the ledger shows SPOUSE as effective owner, ordinary Owner-Accessible V1, $30,000 spending and $1,613.64 tax funding. No conversion is authorized by ordinary access. |
| `Sources.json` | Advanced raw field. Results should show 2035–2060 and original $175,000 plus successor $200,000. Double-click 2042 in **View Yearly Details**. Match the $25,000 receipt with the ledger and both **View PDF** and **Save PDF**. The source is a Rollover IRA originally owned by SPOUSE, effective owner PRIMARY, paid to the primary Roth. The synthetic account name still mentions Traditional IRA. Check the product column. |

On **Sources**, use **Save Current as Baseline**. In Roth Conversions clear the eligible survivor IRA source option, shorten the end year to 2037, Apply and recalculate. Expect $75,000 total, original only, and zero in 2042. Save, close and reopen. **Swap Current and Baseline** twice, saving after each swap. Check the 2042 conversion changes to $25,000 and back to zero. Check the banner, effective owner, receipt and both PDF actions each way. The owner stays PRIMARY even when conversion stops.

The owner confirmed that all four native Windows scenarios passed, including both swaps and both PDF actions. X05 (filing-status coverage) and X06 (Medicare settlement) remain unresolved owner decisions.

## Regeneration

Only if the synthetic files are absent, run from the repository root in PowerShell. The fixture writer refuses to overwrite a file.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
& $maven -o $repo '-Dtest=FederalIncomeHistoryTest' '-Daledrix.g1h3.fixtures=true' test
```
