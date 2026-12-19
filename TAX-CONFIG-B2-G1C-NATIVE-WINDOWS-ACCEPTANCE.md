# B2-G1C native Windows acceptance

**Passed.** The owner confirmed native Windows acceptance on December 19, 2026. The six cases cover three independent histories and three fresh legacy controls.

## Reproduction instructions

Use Java 25 and launch `com.daviddunn.retirementplanner.ui.MainApplication` from IntelliJ. Record the build, original preferences, file, active role, expected and observed values and any first difference. Use the six synthetic Michigan plans in `target\b2g1c\windows\`. The three I01 histories were calculated through the production controller's controlled entry. Only the three L files use fresh desktop initiation. Normal independent authoring remains deferred to B3.

## Prepare working files

Run from the project root in PowerShell. The set already exists locally. On a checkout without the directory, the two tests generate six files and should pass six cases. Preserve any partial set and investigate it before continuing.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$folder = Join-Path $PWD 'target\b2g1c\windows'
if (-not (Test-Path -LiteralPath $folder)) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1c.fixtures=true' '-Dtest=T01FederalDispatchTest#successionHistory+successionLegacyInputs' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture creation failed' }
}
$files = @(Get-ChildItem -LiteralPath $folder -Filter '*.json' -File)
if ($files.Count -ne 6 -or -not (Test-Path -LiteralPath (Join-Path $folder '.retirement-planner-projections'))) {
    throw 'Incomplete set. Preserve the directory and check the test log.'
}
$files | Select-Object FullName
$work = New-Item -ItemType Directory -Path (Join-Path $PWD ('target\b2g1c\acceptance-' + [guid]::NewGuid()))
$work.FullName
$files | Where-Object Name -like 'L*.json' | ForEach-Object {
    [IO.File]::Copy($_.FullName, (Join-Path $work.FullName $_.Name), $false)
}
```

## Restore the independent histories

The table shows year-end investable assets in dollars. Original is the initial Baseline. Current adds $100 to A1 at opening. The $100 difference persists every year. Compare at displayed precision.

| File under `target\b2g1c\windows\` | Raw mode | Years | Current | Original |
|---|---|---|---|---|
| `I01null-MI-couplePrimaryDiesYoung.json` | Absent | 2026–29 | 970,100.00 / 940,100.00 / 908,486.36 / 876,872.73 | 970,000.00 / 940,000.00 / 908,386.36 / 876,772.73 |
| `I01adv-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE.json` | ADVANCED | 2034–37 | 665,230.40 / 630,360.80 / 597,926.00 / 563,343.31 | 665,130.40 / 630,260.80 / 597,826.00 / 563,243.31 |
| `I01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY.json` | BASIC | 2034–37 | 665,230.40 / 630,360.80 / 597,926.00 / 565,006.55 | 665,130.40 / 630,260.80 / 597,826.00 / 564,906.55 |

1. **File > Open** each I01 file. Wait for restoration. **Save As** under its original name in the printed working directory. Wait for copying, close and reopen the working copy. Leave the adjacent history directory, settings and Recalculate untouched. Copy independent histories only with the application's Save As.
2. Check **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger** for all four years. Check the original owner, effective recipient, status and account movements below. Expect `State income tax: OFF | NIIT: Not Modeled`, no state liability, calculated NIIT or financial mode receipt. Use Results **View PDF** and **Save PDF** with unique filenames. Confirm both show the active result ID, policy and successor payments.
3. **Swap Current and Baseline**, save, close and reopen. Check Original as active and the edited result as Baseline. Repeat the reports. Swap back, save, close and reopen. Confirm both roles, values and reports return. Unexpected recalculation, missing history or any mismatch fails acceptance.

Run after each save. IDs should exchange and return. Expect `HasMode = False` for the young Owner file.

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

### Ownership, withdrawals and federal tax

All three have A0 opening at $500,000, no growth and $30,000 annual spending. Check the joint deduction of $32,200 through the death year and the single deduction of $16,100 thereafter. The original A0 identity remains visible. Expect **Restricted** and no A0 debit in the death year. The successor becomes eligible the following January.

* **Young Owner** has two Traditional IRAs. Primary A0 pays $30,000 in 2026. Primary dies in 2027 and spouse A1 pays $30,000. In 2028 and 2029 look for SPOUSE, Spouse as Owner, on A0, with $30,000 spending and $1,613.64 tax funding each year despite the survivor's age. A0 ends at $438,386.36 then $406,772.73. A1 stays at $470,100 Current or $470,000 Original. Federal tax is zero through 2027 and $1,613.64 each following year. No RMD. V4 derives access from frozen facts and has no separate legacy access badge.
* **Both reserve files** start with joint Checking A1 at $200,100 Current or $200,000 Original. A1 pays $34,869.60 in 2034. In 2035 A0 pays $20,325.20 RMD and A1 pays $14,544.40. Death is January 1, 2036, before the April required beginning date. A1 becomes survivor owned that January and pays $32,434.80. A0 remains at $479,674.80. No 2036 RMD or federal tax through 2036.
* **SEP Beneficiary** has spouse death. In 2037 verify PRIMARY (beneficiary), Spouse as Beneficiary. A0 pays $36,065.77 RMD on a 13.3 divisor and ends at $443,609.03. The RMD covers $32,434.80 spending including Medicare and $2,147.89 federal tax. No additional tax withdrawal. Retained cash is $1,483.08. A1 ends at $118,251.20 Current or $118,151.20 Original.
* **SIMPLE Owner** has primary death. In 2037 verify SPOUSE, Spouse as Owner. A0 pays $20,946.50 RMD and ends at $458,728.30. A1 pays $11,488.30 remaining spending and $484.65 federal tax, ending at $106,278.25 Current or $106,178.25 Original.

## Fresh desktop controls

Set state/local taxes OFF under **View > Planning Mode & State Taxes**. Open the L files from the working directory with supplied modes intact. Run **View > Results Summary > Recalculate Projection**. Compare to the corresponding Original column and account checks, verify Details, ledger and both PDF actions, save and reopen. Restore preferences afterward.

| Working copy | Expected legacy result |
|---|---|
| `L01-MI-couplePrimaryDiesYoung.json` | Basic, young Owner, 2029 ending $876,772.73 |
| `L03-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE.json` | Advanced, SEP Beneficiary, modeled NIIT $0, 2037 ending $563,243.31 |
| `L01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY.json` | Basic, SIMPLE Owner, 2037 ending $564,906.55 |

Basic keeps its legacy mode disclosure and omits NIIT. Record pass or failure for all six files before approval.
