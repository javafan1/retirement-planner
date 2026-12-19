# B2-G1E native Windows acceptance

**Passed.** On December 19, 2026, the owner confirmed that all four native Windows acceptance cases (A through D) passed. Four synthetic independent OFF/OFF histories cover three raw modes and both elections and death directions. Automated checks used the real controller, JavaFX Results actions and controlled preview and file callbacks. The checks below exercise the native desktop, chooser and viewer.

## Prepare the set

Run in PowerShell. The four generated files and their associated history are already in `C:\Users\david\IdeaProjects\retirement-planner\target\b2g1e\windows\`. The command creates the set on a clean checkout. Keep any incomplete directory for diagnosis.

```powershell
Set-Location -LiteralPath 'C:\Users\david\IdeaProjects\retirement-planner'
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$folder = Join-Path $PWD 'target\b2g1e\windows'
if (-not (Test-Path -LiteralPath $folder)) {
    & $maven -o '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository' '-Daledrix.g1e.fixtures=true' '-Dtest=T01FederalDispatchTest#expandedEmployerHistory' test
    if ($LASTEXITCODE -ne 0) { throw 'Fixture generation failed' }
}
$files = @(Get-ChildItem -LiteralPath $folder -File -Filter 'I01*.json')
if ($files.Count -ne 4 -or -not (Test-Path -LiteralPath (Join-Path $folder '.retirement-planner-projections'))) {
    throw 'Incomplete fixture set. Preserve the folder and inspect the test log.'
}
$files | Select-Object FullName
$work = New-Item -ItemType Directory -Path (Join-Path $PWD ('target\b2g1e\acceptance-' + [guid]::NewGuid()))
$work.FullName
```

Use Java 25 and IntelliJ Run for `com.daviddunn.retirementplanner.ui.MainApplication`. Leave preferences unchanged. Independent authoring is deferred. Use the saved roles without recalculating. Record the build, preferences, file, two IDs, expected and observed figures and pass or first difference for each file.

| Case | File in the source folder | Raw mode | Years |
|---|---|---|---|
| A | `I01adv-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY.json` | ADVANCED | 2026–29 |
| B | `I01null-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY.json` | Absent | 2034–38 |
| C | `I01adv-FL-all18Owner.json` | ADVANCED | 2040–41 |
| D | `I01-FL-all18SpouseDiesBen.json` | BASIC | 2040–41 |

## Repeat for each file

1. **File > Open** the source and wait for restoration. **Save As** under the same filename in the printed working directory. Let the application copy history. Close and reopen the working copy.
2. Inspect **View > Results Summary**, **View Yearly Details** and **View > Account Projection Ledger**. Check ending investable assets, household RMDs, federal tax and account movements below. The first listed account is A0. Original is the starting Baseline. Current starts with $100 more in the last occurrence. Expect joint filing through death and single afterward, joint cash passing to the survivor at death, zero conversion and zero state tax.
3. Use Results **View PDF** and **Save PDF** with a separate output name for each role. Compare the preview and saved PDF with the active projection ID, `State income tax: OFF | NIIT: Not Modeled`, taxable survivorship and individual successor payments. Check the governmental plan assumptions and applicable rollover disclosures. No financial mode label. Read household RMD totals in Details.
4. **Swap Current and Baseline**, **Save**, close and reopen. Verify the original role and repeat the checks including both PDF actions. Swap back, save, close and reopen. Verify the initial IDs and figures return. Fail on lost history, unexpected recalculation or any amount, identity or disclosure discrepancy.

Run after each save in the same session. The IDs must exchange and return. Only B omits the mode field. Both tax options remain OFF.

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
    $plan.accountPortfolio.accounts | Format-Table name, accountType, ownership, currentBalance, rothRolloverLinkageId
}
```

## Ending investable assets by year

Amounts are dollars displayed to cents, in calendar order.

| Case | Current | Original |
|---|---|---|
| A | 530,100.00 / 500,100.00 / 468,500.00 / 436,886.36 | 530,000.00 / 500,000.00 / 468,386.36 / 436,772.73 |
| B | 915,230.40 / 880,360.80 / 845,491.20 / 813,056.40 / 777,418.33 | 915,130.40 / 880,260.80 / 845,391.20 / 812,956.40 / 777,318.81 |
| C | 2,338,785.20 / 2,324,932.57 | 2,338,685.20 / 2,324,832.57 |
| D | 2,338,785.20 / 2,322,431.21 | 2,338,685.20 / 2,322,331.21 |

### A · Young 457(b) Owner and actual successor funding

The acceptance fixture deliberately starts joint Checking A1 at $60,100 Current or $60,000 Original to exercise access. A1 pays $30,000 in each of 2026 and 2027. The $500,000 primary governmental plan A0 is Restricted at death in 2027. Check SPOUSE, Spouse as Owner and virtual rollover within A0 on January 1, 2028. No RMD. In 2028 Current, A1 pays its last $100 and A0 pays $29,900 spending plus $1,600 tax funding. In 2028 Original and both 2029 roles, A0 pays $30,000 plus $1,613.64. Check the tax payment in both PDFs.

### B · Post-RBD governmental plan and survivor IRA

Primary A0 opens at $500,000. Joint Checking A1 opens at $200,000 and spouse Traditional IRA A2 at $250,100 Current or $250,000 Original. A1 pays $34,869.60 in 2034. RMD totals for 2035–37 are $30,491.87 / $30,363.21 / $30,098.03 Current and $30,487.80 / $30,359.16 / $30,094.02 Original.

At primary death in 2037 check A0 **SPOUSE (RMD recipient)**, **Death-year RMD** of $20,062.68 and closing $439,372.68. A2 pays $10,035.35 Current or $10,031.34 Original. In 2038 A0 pays $34,870.85 at 12.6 before $404,501.83 rolls to virtual IRA treatment. Check these amounts in both PDFs. A0 also pays the pooled $9,989.74 Current or $9,985.74 Original, leaving $394,512.09 or $394,516.09. Total RMD is $44,860.59 or $44,856.59. Federal tax is $3,203.27 or $3,202.79. Retained cash is $9,222.52 or $9,219.00. No separate tax withdrawal.

### C and D · Mixed portfolios and three designated Roth transfers

C has primary death and a spouse Owner. D has spouse death and a primary Beneficiary. Both deaths occur January 1, 2040. A19 Taxable Other holds $10,100 Current or $10,000 Original. The election governs pretax succession. The Roth destination remains survivor owned in both cases.

* In 2040 check the IRA pool A0/A1/A9/A10 including Rollover, SEP and SIMPLE. A0 pays $22,000. A2 Traditional 401(k) pays $20,000. A3 and A4 separate 403(b) contracts and A8 governmental 457(b) each pay $10,000. Total $72,000, federal tax $4,280, retained $65,285.20. The three deceased designated Roth accounts are Restricted.
* On January 1, 2041 A7 Roth 401(k), A11 Roth 403(b) and A12 Roth governmental 457(b) transfer $350,000, $50,000 and $75,000 into A6 Survivor Roth IRA. Verify the original source labels, recipient, **Transferred out**, zero source balances and destination growth from $100,000 to $575,000 by credits alone. Check both PDFs for the three tax-free rollovers, date, receiving IRA and modeled permission. No Roth minimum or taxable conversion.
* In 2041 A2 pays $25,945.95 and A3, A4 and A8 each pay $12,972.97 at divisor 14.8. Check the itemized amounts in both PDFs. Each plan keeps its original occurrence.
* **C** rolls the remaining $358,054.05 and three amounts of $179,027.03 into virtual IRA treatment after those payments. A0 pays $27,170.73. A5 remains $246,000. RMD $92,035.59, tax $11,417.83, retained $143,468.16.
* **D** retains separate Beneficiary authority. No pretax rollover. A0 pays $28,540.53 on $422,400 and A5 pays $10,000, closing at $236,000. RMD $103,405.39, tax $13,919.19, retained $152,336.60.

The [implementation report](TAX-CONFIG-B2-G1E-EXPANDED-EMPLOYER-SUCCESSION.md) distinguishes the automated evidence from this owner decision.
