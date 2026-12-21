# G1H-4 native Windows acceptance

**G1H-4 certified · 21 December 2026.** The owner confirmed that all five native Windows checks passed on `aledrix-tax-config-b2-g1h-4-certified`. The [implementation report](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md) records the approved regression updates and cent reconciliation. The controller opened all 13 fixtures again against the corrected calculation.

To reproduce the checks, launch the certified build with Java 25. Use synthetic plans in `target\b2g1h4\windows` and keep the adjacent hidden projection folder. Use **Save As** for edits. Record the original legacy state-tax preference and restore it after testing.

1. Open **I01.json**, recalculate and double-click 2026 in **View Yearly Details**. For $93,000 spending, verify $112,504.10 AGI and Medicare income, monthly B $284.10 and D $14.50, annual $3,583.20, federal tax $15,920.90 and ending $387,495.90. The ledger should show $96,583.20 spending including Medicare and $15,920.90 tax funding. Check no second Medicare charge. This uses same-year AGI without a two-year lookback.
2. **Save Current as Baseline**. Change spending to $30,000 and recalculate. Expect $34,380.45 Medicare income, $2,434.80 premium and $465,619.55 ending. Save, close and reopen. **Swap Current and Baseline** twice, saving each time. Confirm the 2026 premium changes to $3,583.20 and back. Check Summary, Yearly Details and ledger. **View PDF** and **Save PDF** must show the selected result, with 2026 ending values 387K and 466K respectively.
3. Recalculate **I02**, **I03**, **I05** and **I06**. Each has a $3,583.20 first-year premium. I02 matches I01 with NIIT on and zero due. I03 uses the estimator with $4,711.20 state tax and $389,148.20 ending. I05 and I06 use Michigan with $1,579.87 state tax and $389,316.58 ending. I06 has zero NIIT. Estimator with NIIT on remains unavailable.
4. On a fresh I01 copy reduce the IRA to $112,000 without changing the $93,000 expense. Expect a 2026 funding shortage. No new successful result should appear.
5. For the eight **L** files use the legacy State and Local Income Tax Treatment preference in Assumptions. Set it **off** for L01 and L03 (three files each), **on** for L02 (two files). Open each and recalculate. Expect the named status, missing Medicare IRMAA support and the supported choices Single and Married Filing Jointly. No generic execution error, substitute filing status or new result should appear. The [eight IDs](TAX-CONFIG-B2-G1H-4-MEDICARE-SETTLEMENT-AND-FILING-STATUS-VALIDATION.md#x05--exact-validation-transitions) are the file stems.

Record any mismatch with file, year, action and displayed values. Keep personal plans out of this check.

## Fixture generation

The 13 synthetic files were generated during development. Use only in a workspace without those fixtures. The writer refuses to replace existing files.

```powershell
$maven = 'C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd'
$repo = '-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository'
& $maven -o $repo '-Dtest=MedicareSettlementHistoryTest' '-Daledrix.g1h4.fixtures=true' test
```
