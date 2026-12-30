# Group C-C native Windows acceptance

**CERTIFIED · 30 December 2026 · Owner confirmed 7/7 categories passed**
The following procedure and automated reference values document the accepted checks. Use copies of the linked synthetic plans in a separate writable folder. Keep any generated companion files with their working copies. Leave the repository originals and prior acceptance plans untouched.

## 1. Open and recalculate

Choose **File → Open**, then **View → Tax Configuration**. Confirm residence, **Detailed State Calculations** and Federal Net Investment Income Tax **Off**. Use **Apply Configuration** after edits. Select **Results Summary → Recalculate Projection**. Repeat one successful case with the opposite application-wide state-tax preference and restore the preference. The accepted values should agree.

Check the following 2029 values in Results Summary, View Yearly Details and the Account Projection Ledger. Amounts are dollars. The stored mode is included to identify the sample.

| Working copy | Mode | State tax | Ending investable |
|---|---|---:|---:|
| [MI pension stops](STATE-RESTORE-2A-samples/I05null-MI-couplePrimaryDiesPension.json) | Absent | 1,271.84 | 895,578.65 |
| [MI survivor pension](STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesPensionSurv.json) | Basic | 1,271.84 | 949,285.87 |
| [MI spouse dies with both pensions](STATE-RESTORE-2A-samples/I05-MI-coupleSpouseDiesBothPensionSurv.json) | Advanced | 2,044.25 | 1,078,325.50 |
| [MI life principal](STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesCondLife.json) | Advanced | 1,271.84 | 870,747.52 |
| [MI joint Brokerage](STATE-RESTORE-2A-samples/I05bas-MI-couplePrimaryDiesBroker.json) | Basic | 1,258.61 | 964,485.67 |
| [MI Brokerage tax funding](STATE-RESTORE-2A-samples/I05-MI-couplePrimaryDiesBrokerFunding.json) | Advanced | 0.00 | 65,357.86 |
| [TX reverse life, Beneficiary](STATE-RESTORE-2A-samples/I05null-TX-coupleSpouseDiesCondLifeBen.json) | Absent | 0.00 | 873,638.07 |
| [AL classified DB, Beneficiary](STATE-RESTORE-2A-samples/I05-AL-couplePrimaryDiesPensionSurvClassBen.json) | Advanced | 178.25 | 953,108.87 |

## 2. Check income, access and funding

- In the Michigan Owner cases, check the deceased IRA is restricted during 2027 and the successor is identified from 2028. Joint filing continues through 2027. Medicare drops from $4,869.60 to $2,434.80 in 2027. There are no RMDs or Roth conversions.
- Compare the first two pensions. Both start at $36,000. In 2027 one ends and the other pays the spouse $18,000. Michigan tax that year is $0 and $263.50 respectively. Unverified pension and successor receipts receive no deduction. In the reverse case the primary receives $36,000 plus $18,000 from 2027. Check $78,325.50 ending retained cash in 2029.
- In both life samples the surviving person receives $10,000 once in 2027. Check taxable principal of zero and a $22,434.80 IRA draw. Texas shows calculated zero and Spouse as Beneficiary.
- In the ordinary Brokerage sample check $260.80 remaining after 2028. In 2029 the successor IRA funds $32,174.00 spending and $3,340.33 taxes. Check the unknown-basis and unmodeled-gain disclosure.
- In the Tax Deferred First sample, inspect **2028**. The spouse receives tax-funding debits from the successor IRA ($398.98), original spouse IRA ($339.11) and joint Brokerage ($2,207.34). Check $97,792.66 ending Brokerage.
- The Alabama classified sample has an employer DB pension, with state tax of zero in 2026 and $178.25 in 2029. Check the surviving spouse payment and Beneficiary election. On another copy select defined contribution and recalculate. The first-year tax should be positive.

## 3. Save, reopen, Swap and report

Repeat this sequence for each of the first five Michigan cases. Include the tax-funding and classified examples when checking their distinctive receipts.

1. Save and record the projection ID under ledger **Technical information**. Choose **File → Save Current as Baseline**, name it and save again.
2. Change only residence to Florida. Apply, check that the old result is marked outdated, recalculate and record the new ID. Confirm calculated Florida zero.
3. Save, then **Save As** another file. Wait for copying. Exit, relaunch and open that file. Before recalculating, check both role IDs, states and elections.
4. Check Summary, Yearly Details and ledger. Use both Results **Export → View PDF** and **Save PDF**. Open the saved document. Compare the selected ID, state, NIIT Off, election, amounts and applicable disclosures with the displayed role.
5. **Swap Current and Baseline**, save, exit, reopen and compare the original ID and values above. Repeat both PDF actions. Swap back, save, exit and reopen again. Check Florida Current, original Baseline, both IDs and reports without recalculation.

## 4. Check refusal and recovery

| Fresh working copy | Expected refusal |
|---|---|
| [AL unknown pension](STATE-RESTORE-2A-samples/I05bas-AL-couplePrimaryDiesPensionSurv.json) | Material DB-versus-DC classification ambiguity in 2026 |
| [IA two pensions](STATE-RESTORE-2A-samples/I05bas-IA-coupleSpouseDiesBothPensionSurvBen.json) | Missing retirement qualification in 2026 |
| [PA joint Brokerage](STATE-RESTORE-2A-samples/I05null-PA-coupleSpouseDiesBrokerBen.json) | Missing distribution basis in 2026 |
| [IA life principal](STATE-RESTORE-2A-samples/I05-IA-couplePrimaryDiesCondLife.json) | Conditional income classification unavailable for Iowa |

No fresh refusal should publish a result. Also try these residence changes on corresponding accepted Michigan copies. Confirm the previous accepted ID and state remain identifiable as outdated. Save, reopen, restore Michigan and recalculate to recover. Record any unexpected state, substituted calculation, missing disclosure or role mismatch.

## Owner record

- [x] Open, independent settings and preference reversal
- [x] Pension cessation, both survivor directions, retained cash and Medicare
- [x] Life principal, living recipient and both elections
- [x] Joint Brokerage depletion, tax funding, ledger and limitations
- [x] Alabama classification, refusal preservation and recovery
- [x] Save, Save As, relaunch and both saved Swaps
- [x] Summary, Yearly Details, View PDF and Save PDF for restored roles

The owner confirmed all seven results on 30 December 2026.

[Annual evidence](STATE-RESTORE-2A-GROUP-C-C-ANNUAL-EVIDENCE.md) · [Admission matrix](STATE-RESTORE-2A-GROUP-C-C-ADMISSION-MATRIX.md)
