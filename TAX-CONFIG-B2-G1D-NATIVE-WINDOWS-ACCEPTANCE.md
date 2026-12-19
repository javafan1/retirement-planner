# B2-G1D native Windows acceptance

**Passed.** On December 19, 2026, the owner confirmed that all five native Windows cases passed. These covered four independent histories and one fresh legacy 403(b) Owner control.

## Reproduction instructions

Use Java 25 and IntelliJ's Run action for `com.daviddunn.retirementplanner.ui.MainApplication`. Record the build, original preferences, file, active result ID, expected and actual values, and any first difference. The four I01 files contain production controller histories. Only the L01 control needs fresh desktop calculation. Independent authoring remains deferred to B3.

## Prepare the five synthetic files

The set exists at `C:\Users\david\IdeaProjects\retirement-planner\target\b2g1d\windows\`. Run from PowerShell. On a clean checkout the five tests create the set. Preserve any incomplete set for diagnosis.

```powershell
Set-Location -LiteralPath 'C:\Users\david\IdeaProjects\retirement-planner'
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$folder = Join-Path $PWD 'target\b2g1d\windows'
if (-not (Test-Path -LiteralPath $folder)) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1d.fixtures=true' '-Dtest=T01FederalDispatchTest#mixedAndEmployerHistory+youngEmployerLegacyInput' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture generation failed' }
}
$files = @(Get-ChildItem -LiteralPath $folder -File -Filter '*.json')
if ($files.Count -ne 5 -or -not (Test-Path -LiteralPath (Join-Path $folder '.retirement-planner-projections'))) {
    throw 'Incomplete set. Preserve the directory and inspect the test log.'
}
$files | Select-Object FullName
$work = New-Item -ItemType Directory -Path (Join-Path $PWD ('target\b2g1d\acceptance-' + [guid]::NewGuid()))
$work.FullName
Copy-Item -LiteralPath (Join-Path $folder 'L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_403B-PRIMARY.json') -Destination $work.FullName
```

Use **Save As** inside Aledrix for I01 files so the application copies both roles and the associated history. Keep the source directory intact.

## Check each independent history

Dollar amounts below are displayed to cents. Original is the starting Baseline. Current adds $100 to the final account at opening. A0, A1 and so on refer to original list order starting at zero.

| File in `target\b2g1d\windows\` | Raw mode | Years | Current ending investable assets | Original ending investable assets |
|---|---|---|---|---|
| `I01adv-MI-reportedBen.json` | ADVANCED | 2033–37 | 476,665.20 / 474,230.40 / 471,795.60 / 469,360.80 / 466,624.10 | 476,565.20 / 474,130.40 / 471,695.60 / 469,260.80 / 466,524.10 |
| `I01null-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY.json` | Absent | 2034–37 | 665,230.40 / 630,360.80 / 597,926.00 / 565,006.55 | 665,130.40 / 630,260.80 / 597,826.00 / 564,906.55 |
| `I01adv-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY.json` | ADVANCED | 2034–38 | 915,230.40 / 880,360.80 / 845,491.20 / 813,056.40 / 777,418.33 | 915,130.40 / 880,260.80 / 845,391.20 / 812,956.40 / 777,318.81 |
| `I01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY.json` | BASIC | 2034–38 | Same as 401(k) Current | Same as 401(k) Original |

1. **File > Open** the source. Wait for restoration. **Save As** under the same name in the printed working directory. Wait for copying, close and reopen the working copy. Leave Recalculate and preferences untouched.
2. Inspect **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger**. Compare the annual figures, receipt sources and ownership below. Check joint filing through death and single thereafter, with deductions of $32,200 and $16,100 respectively. Joint cash becomes survivor owned in the death year.
3. Use Results **View PDF** and **Save PDF** to distinct working filenames. Compare both with the active ID, `State income tax: OFF | NIIT: Not Modeled`, taxable survivorship, any applicable employer assumptions and the successor receipts below. Expect no legacy financial mode label, state tax, calculated NIIT or conversion. The PDF itemizes successor receipts. Yearly Details gives the household RMD.
4. **Swap Current and Baseline**, save, close and reopen. Verify Original is active and repeat the checks. Swap back, save, close and reopen. Confirm the initial IDs, values and reports return. Any missing role, recalculation or financial discrepancy fails acceptance.

Run after each save in the same PowerShell session. IDs must exchange and return. Only the rollover IRA omits the mode field. Both options must stay OFF.

```powershell
Get-ChildItem -LiteralPath $work.FullName -File -Filter 'I01*.json' | ForEach-Object {
    $plan = Get-Content -LiteralPath $_.FullName -Raw | ConvertFrom-Json
    [pscustomobject]@{
        File = $_.Name
        HasMode = $plan.PSObject.Properties.Name -contains 'financialCalculationMode'
        Mode = $plan.financialCalculationMode
        State = $plan.independentTaxPolicy.options.stateMode
        NIIT = $plan.independentTaxPolicy.options.niitMode
        Current = $plan.projectionState.current.id
        Baseline = $plan.projectionState.baseline.id
    } | Format-List
    $plan.accountPortfolio.accounts | Format-Table name, accountType, ownership, currentBalance
}
```

### Mixed IRA and rollover IRA

* **Mixed Beneficiary.** Spouse dies at opening in 2033. The $123,000 spouse IRA A0 is Restricted that year. From 2034 check PRIMARY (beneficiary), Spouse as Beneficiary. Checking A2 pays $2,434.80 in both 2033 and 2034. Primary IRA A1 pays $10,000 in 2035 and $9,957.81 in 2036. In 2037 A0 first pays $9,248.12 on divisor 13.3, also shown in the PDF. A1 pays $9,870.84 for a total of $19,118.96. Federal tax is $301.90. The primary Roth IRA A3 remains $10,100 Current or $10,000 Original throughout.
* **Rollover Owner.** Primary A0 starts at $500,000. Checking A1 pays $34,869.60 in 2034. A0 pays $20,325.20 in 2035 and A1 pays $14,544.40. Primary dies January 1, 2036 before the April required beginning date. A0 is Restricted at $479,674.80 and A1 pays $32,434.80. In 2037 check SPOUSE, Spouse as Owner. A0 pays $20,946.50, also in the PDF, and closes at $458,728.30. A1 pays $11,488.30 plus $484.65 tax funding and closes at $106,278.25 Current or $106,178.25 Original.

### Employer histories

Both start with primary plan or contract A0 at $500,000, joint Checking A1 at $200,000 and spouse Traditional IRA A2 at $250,100 Current or $250,000 Original. Primary dies January 1, 2037. A0 remains identifiable throughout.

| Year | A0 minimum | A2 minimum or pooled requirement, Current / Original | A1 spending, Current / Original |
|---|---:|---:|---:|
| 2034 | 0 | 0 / 0 | 34,869.60 / 34,869.60 |
| 2035 | 20,325.20 | 10,166.67 / 10,162.60 | 4,377.73 / 4,381.80 |
| 2036 | 20,239.44 | 10,123.77 / 10,119.72 | 4,506.39 / 4,510.44 |
| 2037 | 20,062.68 | 10,035.35 / 10,031.34 | 2,336.77 / 2,340.78 |
| 2038 | 34,870.85 | 9,989.74 / 9,985.74 | 0 / 0 |

In 2037 check **SPOUSE (RMD recipient)** and **Death-year RMD** on A0. In 2038 the prior $439,372.68 and divisor 12.6 give the $34,870.85 beneficiary payment under both elections. Both PDFs show the 2037 and 2038 A0 payments. Household RMD in 2038 is $44,860.59 Current or $44,856.59 Original. Federal tax is $3,203.27 or $3,202.79, with no separate tax withdrawal. Retained cash is $9,222.52 or $9,219.00.

* **401(k) Owner.** Check SPOUSE, Spouse as Owner. The $404,501.83 eligible balance rolls to virtual IRA treatment within A0 on January 1, 2038. A0 also pays the pooled requirement, ending at $394,512.09 Current or $394,516.09 Original. A2 stays at $219,774.21 or $219,686.34. Verify the rollover and second receipt in both PDFs.
* **403(b) Beneficiary.** Check SPOUSE (beneficiary), Spouse as Beneficiary. A0 remains a separate contract at $404,501.83. A2 pays its own minimum, ending at $209,784.47 Current or $209,700.60 Original. Neither a rollover nor a second successor receipt should appear.

## Fresh desktop control

Set state/local taxes OFF under **View > Planning Mode & State Taxes**. Open `L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_403B-PRIMARY.json` from the working directory in Basic. Run **View > Results Summary > Recalculate Projection**. Check Details, ledger, both PDF actions, save and reopen. Restore the original preferences afterward.

Expect $670,000 / $640,000 / $610,000 / $580,000 ending assets in 2026–29. Checking pays $30,000 annually. A0 remains $500,000, Restricted at primary death in 2027 and SPOUSE as Owner with virtual rollover effective January 1, 2028. No RMD, federal tax or conversion. The legacy result retains its Basic disclosure. Record pass or failure for each of the five files before approval.
