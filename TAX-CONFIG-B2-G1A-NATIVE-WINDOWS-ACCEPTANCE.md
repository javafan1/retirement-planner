# B2-G1A Windows acceptance for ordinary T01

**B2-G1A native Windows acceptance passed.** The owner confirmed the result for ordinary T01.

## Reproduction instructions

Run on Windows with Java 25 and this working tree. Record build, file, initial preferences, role, expected and observed values, and the first discrepancy. Use synthetic files only. Keep manual copies outside the fixture directories and restore preferences afterwards.

## Controlled calculation and file setup

The three inputs below have already been calculated and reopened locally by the production controller through the test entry point. On a new checkout, run in PowerShell from the repository root with an unused `target/b2g1a/windows` directory. The writer refuses to overwrite fixtures. Use the existing files here.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
& $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1a.fixtures=true' '-Dtest=T01FederalDispatchTest#currentRoleRoundTripAndFalseEvidenceRejection' test
if ($LASTEXITCODE -ne 0) { throw 'Fixture creation failed' }
Get-ChildItem -File target/b2g1a/windows/*.json
```

Expect three passes and all three files. The test starts a fresh explicit OFF/OFF calculation, saves the accepted projection as Original, adds $100 to A2, calculates again, saves, reopens and tests both Swap directions before exporting. This is the controlled initiation check. Launch `com.daviddunn.retirementplanner.ui.MainApplication` in IntelliJ for the desktop checks.

| File under `target/b2g1a/windows/` | Original financialCalculationMode |
|---|---|
| `I01null-MI-singleRmdConvertBroker.json` | Absent |
| `I01-MI-singleRmdConvertBroker.json` | BASIC |
| `I01adv-MI-singleRmdConvertBroker.json` | ADVANCED |

## Desktop history on each file

1. Use **File > Open** on the exact generated path. Keep the adjacent path-bound `.retirement-planner-projections` directory intact. Wait for restoration. Use **File > Save As** to create a unique working copy, wait for copying to finish, close and reopen the copy. Never copy a history JSON alone. Leave plan settings and Recalculate untouched.
2. Check **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger**. Expect the Current column below. All three plans are single, MI, primary-owned, 2026–27. Check the tax disclosure `State income tax: OFF | NIIT: Not Modeled`, no detailed/estimated state liability and no calculated NIIT receipt. Compare Results **View PDF** and **Save PDF** with the selected result. Check cents in yearly details when the PDF uses rounded amounts.
3. Select **Swap Current and Baseline** in Results, save, close and reopen. Check the Original column, with the edited role now Baseline. Repeat ledger and PDF checks. Swap back, save, close and reopen. Check Current again and Original as Baseline.

| Check | Current | Original |
|---|---:|---:|
| Opening A0 Traditional IRA / A1 Brokerage | $500,000 / $100,000 | $500,000 / $100,000 |
| Opening A2 Roth IRA | $50,100 | $50,000 |
| 2026 withdrawal | $32,434.80 | $32,434.80 |
| 2026 ending investable | $617,665.20 | $617,565.20 |
| 2027 A0 RMD / A0 to A2 conversion | $18,867.92 / $25,000 | $18,867.92 / $25,000 |
| 2027 AGI / federal tax | $43,867.92 / $3,084.15 | $43,867.92 / $3,084.15 |
| 2027 A1 spending / tax funding | $13,566.88 / $3,084.15 | $13,566.88 / $3,084.15 |
| Final A0 / A1 | $456,132.08 / $50,914.17 | $456,132.08 / $50,914.17 |
| Final A2 / ending investable | $75,100 / $582,146.25 | $75,000 / $582,046.25 |

After each save, read the working copy with PowerShell, substituting its actual path. Verify raw absence or the original value, independent OFF/OFF and two distinct role IDs. The first Swap exchanges the IDs and the second restores them. A stale or missing role, altered input, wrong disclosure, unsolicited recalculation or changed amount fails acceptance.

```powershell
$p = Get-Content -LiteralPath 'C:\path\to\working-copy.json' -Raw | ConvertFrom-Json
$p.PSObject.Properties.Name -contains 'financialCalculationMode'
$p.financialCalculationMode
$p.independentTaxPolicy.options
$p.projectionState.current.id
$p.projectionState.baseline.id
```

## Fresh desktop legacy controls

Use **View > Planning Mode & State Taxes** to set state/local taxes OFF. Use separate working copies of these existing input-only controls, retaining the supplied modes. Open each and use **View > Results Summary > Recalculate Projection**. Check yearly details and ledger, save and reopen.

- Basic `target/b2c/windows/L01-MI-single.json` ends 2026 at $465,619.55 and 2027 at $431,239.09.
- Advanced `target/b2e2/windows/L03-MI-couplePrimaryDiesYoung.json` follows [E2 check Y](TAX-CONFIG-B2-E2-NATIVE-WINDOWS-ACCEPTANCE.md). In 2028 A0 funds $30,000 spending and about $1,613.64 tax, ending at $438,386.36. A1 remains $470,000.

Only these legacy controls use normal desktop initiation. The independent rows test native history and reporting. B3 authoring, independent analyzer launches and specialized succession restoration are outside this increment.
