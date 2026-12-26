# G2D-R3 · Native Windows acceptance

**26 December 2026 · Owner confirmed PASS for both scenarios and all six checklist items.** The [corrected R3 build](TAX-CONFIG-B2-G2D-R3-ORDINARY-FEDERAL-ROTH-SCHEDULING.md) over G2C `eaeefb1` has source identity `31019a2d4f1b4e28218a860df9ca67ead3a435d0c7feb089a4b35e3814a10273`. No outstanding discrepancy was reported. The 12 earlier G1I and G2A–G2C confirmations stand. The [final certification](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md) closes the Federal Foundation Completion Gate within its documented scope.

## Accepted procedure

Use **Save As** copies. Files below are in `target\b2g2d\windows` unless otherwise indicated. Keep saved plans with their projection folders. Set state/local taxes OFF for the legacy Advanced references and restore the preference afterward. The independent inputs already specify state OFF and NIIT ON. Keep their policies unchanged.

## 1. Savings, succession and Both Survive

- [x] **Original two-year pair.** Use `savings-legacy.json` and `target\b2g2dr1\cash6959570327730316355\absent.json`. At primary death in 2040 verify the $40,000 minimum, $20,000 spouse conversion, $2,840 federal tax and $2,434.80 Medicare. In 2041 the spouse again converts $20,000 and ends with $1,019,900.40. Expect calculated zero NIIT. Check the schedule in View PDF. On an independent copy save Current as Baseline, apply $15,000 annually, recalculate, save, close and reopen. Swap twice. Confirm both amounts follow their roles with the spouse converting.
- [x] **New ordinary result.** On fresh copies of **both originals**, apply **Both Survive** in Results Summary. Expect a fresh projection with no scheduling warning. Confirm $40,000 and $39,587.63 minimums, $780 opening federal tax, $4,869.60 opening Medicare and $1,016,742.04 ending assets. The $20,000 schedule remains editable. The first household minimum permanently stops conversions, so both transfers are zero. Verify original sources and the household cutoff after reopening. No primary Roth account should be added automatically.
- [x] **Edited 20-year `savings-absent.json`.** Start from a successful first-death projection. With survivor IRA sourcing selected, Both Survive should explain the need for eligible Spouse-as-Owner succession and retain the previous result under its original inputs. Check the saved strategy and policy. No unexpected-error dialog. Restore the original mortality setting.
- [x] **R2 dates on the edited copy.** Keep primary death in 2040. A January 1, 2041 start should identify the earlier death. Restore 2040 and recalculate. For a 2035 start, open **Assumptions → Planning Timeline → Review Opening RMD Information**. Both 2040 records should appear unchecked. Cancel preserves both. On the disposable copy, explicitly remove only confirmed obsolete records and save. Expect recalculation for these younger owners. Never redate a 2039 balance. The original 1960 birth requires actual 2034 evidence.

## 2. Six-family succession without taxable exposure

- [x] Compare `six-legacy.json` and `six-absent.json`. A matching saved result shows “Original projection restored from saved results.” Select **Recalculate Projection**. In **Planning Mode & State Taxes**, verify `Independent tax projection updated. State income tax: OFF | NIIT: CALCULATED` on the independent copy. No Florida Basic prompt.
- [x] Confirm Spouse as Owner, $60,000 and $77,501.65 minimums and $1,892,070.04 ending assets. Check separate payers and the $350,000 Roth 401(k) transfer to the spouse's Roth IRA on January 1, 2041 in the ledger. Save, close, reopen and use Save PDF. Verify minimums, the 401(k) and both 403(b) payers, state OFF, calculated zero NIIT and “No activity in the excluded categories”.

If local artifacts are missing, see the [original fixture recipe](TAX-CONFIG-B2-G2D-CONSOLIDATED-FEDERAL-CERTIFICATION.md#additional-controller-evidence) and [edited input differences](TAX-CONFIG-B2-G2D-R2-PROJECTION-EDITING-AND-FEDERAL-SCHEDULING.md#reproduction).
