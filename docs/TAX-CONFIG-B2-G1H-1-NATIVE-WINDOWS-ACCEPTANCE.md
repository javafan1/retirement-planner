# G1H-1 native Windows acceptance

**Certified · 20 December 2026**  |  [Evidence and limits](TAX-CONFIG-B2-G1H-1-FEDERAL-AUTHORING-AND-ELIGIBILITY-INTEGRATION.md)

The owner confirmed that all three synthetic plans and all four follow-up checks passed on native Windows.

## Acceptance procedure

Run the local working tree with Java 25. The three synthetic plans in `target\b2g1h1\windows` include saved results. Keep the adjacent history directory. Open each original in Aledrix and **Save As** a disposable working copy before editing. Record the original state-tax preference and restore it afterwards.

| Open the file with this prefix | Action | Expected result |
|---|---|---|
| `I01adv-MI` | Set the legacy state-tax preference ON. Save Current as Baseline. In Roth Conversions, keep 2035–2060, $25,000 annual and Continue Through End Year. Select **Include eligible survivor-owned inherited traditional IRAs** and Apply. | State tax stays OFF, NIIT stays off. No Florida or mode warning. The 2035 RMD is $18,895.68. The first inherited-source conversion is $25,000 in 2042. |
| `I02null-FL` | Set the preference OFF. Repeat in the Results Summary conversion editor, then use **Recalculate Projection**. | State tax stays OFF, NIIT is calculated. Check the same 2042 receipt and $142,748.29 ending investable assets in 2060. |
| `I02bas-FL-all18Owner` | Recalculate with the preference first ON and then OFF. Leave conversions disabled. | No duplicate destination or mode warning. In 2040 verify $72,000 RMD and $4,280 federal tax. Verify three designated Roth transfers totaling $475,000 in the following year. |

1. In the first copy, inspect Yearly Details and Account Projection Ledger. The spouse dies in 2035. The surviving primary owns the successor IRA from 2036. The survivor's original IRA is exhausted before the first successor conversion. Verify $25,000 each year in 2042–2049, then zero through 2060.
2. Save, close and reopen. Swap Current and Baseline, save, then swap back. Original-only has $175,000 total conversions and zero in 2042. Opt-in has $375,000 total. Confirm the checkbox follows the restored inputs.
3. In a separate copy of the first file, remove the primary Roth IRA. Edit the schedule to opt in. Cancel the creation prompt and check that the applied request and account list did not change. Apply again and confirm. Expect one modeled primary Roth IRA with a $0 opening balance. The ending assets above apply to the original two $50,000 destinations.
4. In Add Account, select each standalone inherited IRA type. Check that the visible guidance explains the unsupported beneficiary distributions. Cancel without changing the test plan.

Report pass or failure by file, action and year. Include any unexpected message. Use synthetic data only.

## Regenerate only when the fixture folder is absent

```powershell
Set-Location -LiteralPath 'C:\Users\david\IdeaProjects\retirement-planner'
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
if (-not (Test-Path -LiteralPath 'target\b2g1h1\windows')) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1h1.fixtures=true' '-Dtest=FederalRothAuthoringTest#originalOnlyControlAndOptionalNativeFiles' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture generation failed' }
}
```
