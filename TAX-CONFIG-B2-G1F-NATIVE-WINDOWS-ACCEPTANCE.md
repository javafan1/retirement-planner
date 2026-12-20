# B2-G1F Windows acceptance

**Certified December 20, 2026.** The owner confirmed that cases A through E passed on native Windows, including both Swap directions, saved history restoration, View PDF and Save PDF. Five synthetic OFF/OFF files exercise ten saved roles. Automated tests passed using the production controller and Results PDF actions with controlled preview and file selection. This walkthrough checks the real desktop, chooser, viewer and saved files. Use Java 25 and the G1F working tree.

## Prepare

The files and their history already exist in `C:\Users\david\IdeaProjects\retirement-planner\target\b2g1f\windows`. These PowerShell commands also generate them on a clean checkout. Preserve an incomplete folder for diagnosis.

```powershell
Set-Location -LiteralPath 'C:\Users\david\IdeaProjects\retirement-planner'
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$folder = Join-Path $PWD 'target\b2g1f\windows'
if (-not (Test-Path -LiteralPath $folder)) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1f.fixtures=true' '-Dtest=T01FederalDispatchTest#finalSuccessionHistory' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture generation failed' }
}
$files = @(Get-ChildItem -LiteralPath $folder -File -Filter 'I01*.json')
if ($files.Count -ne 5 -or -not (Test-Path -LiteralPath (Join-Path $folder '.retirement-planner-projections'))) {
    throw 'Incomplete fixture set'
}
$files | Select-Object FullName
$work = New-Item -ItemType Directory -Path (Join-Path $PWD ('target\b2g1f\acceptance-' + [guid]::NewGuid()))
$work.FullName
```

| Case | Filename | Raw mode | Death and traditional election |
|---|---|---|---|
| A | `I01adv-FL-cutoff.json` | ADVANCED | Primary 2040, Beneficiary |
| B | `I01-MI-scheduledBen.json` | BASIC | Primary 2040, Beneficiary |
| C | `I01null-MI-coupleSpouseDiesRmdConvertSched.json` | Absent | Spouse 2035, Owner |
| D | `I01adv-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY.json` | ADVANCED | Primary 2027, Owner |
| E | `I01null-MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY.json` | Absent | Primary 2037, Beneficiary |

## Run once per file

1. In IntelliJ run `com.daviddunn.retirementplanner.ui.MainApplication`. Leave preferences unchanged. Record build and preferences. Open the source with **File > Open**, wait for restoration, then **Save As** under the same name in the printed working directory. Allow the application to copy its history. Close and reopen the working copy. Use the saved projections without recalculating.
2. Check **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger** against the figures below. Account numbers start at zero. Original is the initial Baseline. Initial Current starts with $100 more in the last account. Check original owner, effective owner, withdrawals, RMDs, conversion debits and credits, tax and closing balances. Filing is joint through death and single afterward. Joint cash passes to the survivor at death.
3. In Results use **View PDF** and **Save PDF** for the active role. Save distinct files in the working folder, such as `A-current.pdf` and `A-original.pdf`. Open the saved PDF and compare it to the preview. Check active ID, `State income tax: OFF | NIIT: Not Modeled`, no calculation-mode label, household values and applicable inheritance text. In A–C check the annual amount, end year and **When RMDs Begin** setting in the PDF. Read actual execution in Details and the Ledger. The V4 summary has no separate Roth schedule banner.
4. **Swap Current and Baseline**, **Save**, close and reopen. Repeat the financial and both PDF checks for Original. Swap back, save, close and reopen. Verify the initial IDs and figures return. After each save check the working files below. Only C and E omit the mode property. Both options stay OFF. Fail on any lost role, recalculation, changed ownership, amount, ID or disclosure. Record pass or the first difference for each case.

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

## Expected ending investable assets

Dollar figures follow calendar order. Use display rounding where applicable. The [crosswalk](TAX-CONFIG-B2-G1F-T01-MODE-INDEPENDENCE-CROSSWALK.csv) contains full-precision original receipts. The local `target\b2g1f\isolated.log` contains both roles.

| Case | Years | Original | Initial Current |
|---|---|---|---|
| A | 2040–41 | 1,259,785.20 / 1,251,799.29 | 1,259,885.20 / 1,251,899.29 |
| B | 2040–41 | 1,012,725.20 / 1,004,950.40 | 1,012,825.20 / 1,005,050.40 |
| C | 2034–37 | 1,064,833.78 / 1,029,521.51 / 991,686.85 / 953,942.42 | 1,064,933.78 / 1,029,621.51 / 991,786.85 / 954,042.42 |
| D | 2026–29 | 670,000 / 640,000 / 610,000 / 580,000 | 670,100 / 640,100 / 610,100 / 580,100 |
| E | 2034–38 | 915,130.40 / 880,260.80 / 845,391.20 / 812,956.40 / 780,521.60 | 915,230.40 / 880,360.80 / 845,491.20 / 813,056.40 / 780,621.60 |

## Decisive checks

**A and B** both schedule $20,000 annually through 2041 with Permanently Stop at First RMD. A0 is the primary's Traditional IRA. It pays $40,000 to the spouse at death and remains beneficiary-held. It cannot supply conversions.

* **A** also has a $10,000 survivor minimum from A1 in 2040. Requested and executed conversions stay zero. In 2041 A0 pays $54,468.09 and A1 pays $9,957.81. Total $64,425.90. Federal tax is $1,780 then $5,551.108. A3 Roth stays $10,000. The Current increment is in A4 Brokerage.
* **B** has only the decedent and inherited minimums, $40,000 then $42,666.67. Neither stops conversion. A1 spouse Traditional pays $20,000 each year to A3 spouse Roth. A1 closes at $60,000 and A3 at $50,000 Original or $50,100 Current. AGI is $60,000 then $62,666.67. Federal tax is $2,840 then $5,340.0004. Ending retained cash is $69,617.0696.

**C** uses Continue Through End Year. The primary converts $25,000 from A0 to A2 each year in 2035–37. Final A2 is $125,000. A1 spouse Traditional and A3 spouse Roth are restricted at death and become primary-owned January 1, 2036. A3 retains $50,000 Original or $50,100 Current. This retirement-only portfolio has no taxable or cash account. Its V4 taxable survivorship label is `Legacy (not modeled)`. A, B, D and E show V1.

In 2035 A0 pays $18,895.68 minimum, $13,539.12 spending and $2,877.471696222224384 tax funding. AGI is $60,312.271696222224384, federal taxable income $28,112.271696222224384 and federal tax $2,877.47260354666692608. Later pooled minimums are $38,165.46 and $36,740.44. In 2037 retained cash $330.8048 and A0 $673.190667874435072 fund $1,003.995467874435072.

**D and E** retain the same $500,000 primary Roth IRA A0. It is restricted throughout death year, then shows spouse ownership from January 1, 2028 or January 1, 2038 respectively. Check the dates and qualified-withdrawal assumption in the PDF. No transfer, conversion, Roth minimum, taxable Roth income or tax funding.

* **D** spends $30,000 annually from joint Checking A1. It closes at $80,000 Original or $80,100 Current. Zero RMD and federal tax.
* **E** has a survivor-owned Traditional IRA A2. Its own 2035–38 minimums are $10,162.60 / $10,119.72 / $10,031.34 / $9,985.74 Original and $10,166.67 / $10,123.77 / $10,035.35 / $9,989.74 Current. Federal tax stays zero. Original ends with $70,821 Checking and $209,700.60 Traditional. Current ends with $70,837.13 and $209,784.47. The Traditional Beneficiary election does not change Roth own-account treatment.
