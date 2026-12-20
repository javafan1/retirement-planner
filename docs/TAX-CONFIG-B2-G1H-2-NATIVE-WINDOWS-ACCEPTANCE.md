# G1H-2 native Windows acceptance

**Certified on 20 December 2026** · [Implementation and evidence](TAX-CONFIG-B2-G1H-2-FEDERAL-COMBINATIONS-AND-SCHEDULING.md)

Launch Aledrix from this working tree with Java 25. Open the synthetic files under `target\b2g1h2\windows`. Keep their history files together and use **Save As** to work on copies. All five have raw Advanced with explicit state tax OFF and NIIT OFF. Confirm those tax settings in Results after **Recalculate Projection**. Leave the raw mode unchanged.

| File | Action and expected result |
|---|---|
| `BothAlive.json` | Both spouses survive. Check $25,000 converted each year in 2035–2037. In Roth Conversions change the end to 2036 and Apply. Expect $25,000 in 2035 and 2036, zero in 2037. Survivor sourcing stays unavailable. Use the Results Summary editor to restore 2037. |
| `SixOwner.json` | With conversions off, check 2040 RMD $60,000 and federal tax $2,840. In 2041 check RMD $77,501.65, three pretax rollovers and a separate $350,000 tax-free Roth transfer. The receiving Roth ends at $450,000. |
| `SixBeneficiary.json` | Check 2041 RMD $87,837.84, three separate employer minima, no pretax rollover and the same Roth transfer. Apply a $5,000 annual original-only schedule for 2040–2041 with Skip Years With RMDs. Expect $5,000 in 2040 and zero in 2041. Survivor sourcing stays unavailable. |
| `Rollover.json` | The spouse dies in 2035. Check the original Rollover IRA in the ledger. The primary becomes its effective owner in 2036. Check $25,000 converted in 2037. The survivor still has original funds. |
| `RolloverLong.json` | Check a $25,000 conversion from the spouse's original Rollover IRA to the primary Roth in 2042. Save Current as Baseline. Clear **Include eligible survivor-owned inherited traditional IRAs** and Apply. The 2042 conversion becomes zero. |

On the last copy, Save, close and reopen. Swap Current and Baseline, save and swap back. Check the 2042 amounts ($25,000 then zero), source checkbox, Yearly Details and Account Projection Ledger after each swap. Verify the applied window in the editor. The separate V4 schedule banner remains pending in G1H-3.

The owner confirmed that all five native Windows cases passed, including Save, reopen and both Swap directions. The certification tag is `aledrix-tax-config-b2-g1h-2-certified`.

## Regenerate only if the fixture directory is absent

Run in PowerShell from the repository root.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
if (-not (Test-Path -LiteralPath 'target\b2g1h2\windows')) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1h2.fixtures=true' '-Dtest=FederalCombinationHistoryTest' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture generation failed' }
}
```
