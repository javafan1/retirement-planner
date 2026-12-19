# B2-G1B Windows acceptance for specialized federal accounts

**Passed.** The owner confirmed native Windows acceptance for the five independent histories and five legacy controls on December 19, 2026.

## Reproduction instructions

Use Java 25 on Windows. Record the build, original preferences, file, active role, expected and observed values and first discrepancy. These are synthetic Michigan plans for 2026–27. Only the legacy controls use normal desktop initiation. B3 independent authoring remains deferred.

## Controlled initiation

Ten files already exist locally under `target\b2g1b\windows\`. Run this from the repository root in PowerShell. It generates the set only on a fresh checkout with an unused directory. The two tests run five fresh independent calculations with a second edited calculation each, validate the histories and reopen five input-only legacy controls. Expect 10 passes when generating.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$folder = Join-Path $PWD 'target\b2g1b\windows'
if (-not (Test-Path -LiteralPath $folder)) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1b.fixtures=true' '-Dtest=T01FederalDispatchTest#specializedHistory+specializedLegacyInputs' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture creation failed' }
}
$files = @(Get-ChildItem -LiteralPath $folder -Filter '*.json' -File)
if ($files.Count -ne 10) { throw 'Incomplete set. Preserve this directory and inspect the test output.' }
$files | Select-Object FullName
$work = New-Item -ItemType Directory -Path (Join-Path $PWD ('target\b2g1b\acceptance-' + [guid]::NewGuid()))
$work.FullName
```

Launch `com.daviddunn.retirementplanner.ui.MainApplication` in IntelliJ. Keep the adjacent `.retirement-planner-projections` directory intact. Use the application's **Save As** for histories. Never edit history, copy an independent JSON alone or overwrite a fixture.

## Five independent histories

The controller saved Original as Baseline, added $100 to the last account and calculated Current. Endings below are total investable assets. Each pair shows **2026 / 2027** in dollars. Compare at displayed precision. Some screens round to whole dollars.

| File under the fixture directory | Raw mode | Current | Original |
|---|---|---:|---:|
| `I01null-MI-productRmd-SEP_IRA-PRIMARY.json` | Absent | 465,719.55 / 431,339.09 | 465,619.55 / 431,239.09 |
| `I01-MI-productConvert-SIMPLE_IRA-PRIMARY.json` | BASIC | 512,310.45 / 477,930.00 | 512,210.45 / 477,830.00 |
| `I01adv-MI-productConvertAvailable-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY.json` | ADVANCED | 512,310.45 / 477,930.00 | 512,210.45 / 477,830.00 |
| `I01null-MI-product-ROTH_403B-SPOUSE.json` | Absent | 465,230.40 / 430,360.80 | 465,130.40 / 430,260.80 |
| `I01adv-MI-productGrow-ROTH_GOVERNMENTAL_457B-PRIMARY.json` | ADVANCED | 487,669.20 / 474,741.17 | 487,565.20 / 474,633.01 |

1. **File > Open** each I01 file and wait for restoration. **Save As** in the printed working directory under the same filename. Wait for copying, close and reopen the working copy. Leave settings and Recalculate untouched.
2. Inspect **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger** for both years. Verify Current and Original against the table and checks below. Expect `State income tax: OFF | NIIT: Not Modeled`, no modeled state liability, no calculated NIIT receipt or financial mode receipt. Use Results **View PDF** and **Save PDF** with unique names. Compare plan, role ID, years, disclosure and displayed amounts to the active result.
3. **Swap Current and Baseline**, save, close and reopen. Repeat with Original active and the edited result as Baseline. Swap back, save, close, reopen and verify both roles and reports again. Missing history, unexpected recalculation or a change to policy, ownership, raw mode or amounts fails acceptance.

Run this after each save to inspect all working copies. The two IDs exchange positions and return to the starting order. Absent mode requires `HasMode = False`.

```powershell
Get-ChildItem -LiteralPath $work.FullName -File -Filter 'I01*.json' | ForEach-Object {
    $p = Get-Content -LiteralPath $_.FullName -Raw | ConvertFrom-Json
    [pscustomobject]@{
        File = $_.Name
        HasMode = $p.PSObject.Properties.Name -contains 'financialCalculationMode'
        Mode = $p.financialCalculationMode
        State = $p.independentTaxPolicy.options.stateMode
        NIIT = $p.independentTaxPolicy.options.niitMode
        Current = $p.projectionState.current.id
        Baseline = $p.projectionState.baseline.id
    } | Format-List
    $p.accountPortfolio.accounts | Format-Table name, accountType, ownership, currentBalance
}
```

### Ledger and annual checks

A0 opens at $500,000 in Original. Current opens at $500,100 for one-account files. Original and effective owners remain the same. Check yearly growth in Details where the ledger growth column reads Unavailable.

* **SEP IRA** is primary-owned. A0 funds $34,380.45 each year including $1,945.65 tax funding. In 2027 A0 pays $17,574.32 RMD in Current and $17,570.55 in Original. Remaining spending withdrawals are $14,860.48 and $14,864.25 respectively.
* **SIMPLE IRA and Traditional governmental 457(b)** each retain their own A0 type, primary ownership and $500,000 opening. Primary A1 Roth IRA opens at $50,100 / $50,000 (Current / Original). In 2026 verify $25,000 A0 to A1, $32,434.80 spending and $5,354.75 tax funding from A0, AGI $62,789.55 and federal tax $5,354.75. A0 ends at $437,210.45 then $402,830.00. A1 stays at $75,100 / $75,000 after conversion. No second conversion.
* **Roth 403(b)** belongs to the spouse in a two-person household. A0 pays $34,869.60 annually. **Roth governmental 457(b)** belongs to the primary, pays $32,434.80 annually and grows by $20,004.00 then $19,506.77 in Current ($20,000.00 then $19,502.61 in Original). Both Roth files show zero AGI, federal tax, RMD and conversion.

## Fresh desktop controls

Set state/local taxes OFF through **View > Planning Mode & State Taxes**. Use working copies of the input-only files below. Preserve supplied modes, open each and use **View > Results Summary > Recalculate Projection**. Verify account identity, Details, ledger, PDF, save and reopen. Basic omits NIIT. Advanced retains modeled NIIT with zero tax here. Restore original preferences afterward.

```powershell
Get-ChildItem -LiteralPath $folder -File -Filter 'L*.json' | ForEach-Object {
    [IO.File]::Copy($_.FullName, (Join-Path $work.FullName $_.Name), $false)
}
```

| Input file | 2026 / 2027 ending investable | Check |
|---|---:|---|
| `L01-MI-productRmd-SEP_IRA-PRIMARY.json` | 465,619.55 / 431,239.09 | Basic, $17,570.55 RMD in 2027 |
| `L03-MI-product-SIMPLE_IRA-PRIMARY.json` | 465,619.55 / 431,239.09 | Advanced, $34,380.45 annual withdrawal |
| `L03-MI-product-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY.json` | 465,619.55 / 431,239.09 | Advanced, $1,945.65 annual tax funding |
| `L01-MI-product-ROTH_403B-SPOUSE.json` | 465,130.40 / 430,260.80 | Basic, spouse A0 |
| `L03-MI-product-ROTH_GOVERNMENTAL_457B-PRIMARY.json` | 467,565.20 / 435,130.40 | Advanced, no growth or owner RMD |
