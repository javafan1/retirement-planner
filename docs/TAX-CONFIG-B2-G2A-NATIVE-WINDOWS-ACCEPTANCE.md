# G2A · Native Windows acceptance

**Certified 21 December 2026.** The owner confirmed that all G2A native Windows acceptance tests passed.

## Accepted procedure

Use the synthetic plans in `target\b2g2a\windows`. Work on Save As copies and leave the mode and state preference unchanged. Recalculate each plan. Both should show **State income tax: OFF** and **NIIT: CALCULATED**.

- [x] Open `I02null-MI-positiveClean.json` (absent mode). In 2030 verify $294,240 converted, $218.88 NIIT, $14,109.60 Medicare and $958,688.84 ending investable assets. Use **View PDF** and check the NIIT amount and policy.
- [x] Save Current as Baseline. Disable the conversion, recalculate and check calculated zero NIIT and $1,039,530.40 ending assets. Save, close and reopen. Swap Current and Baseline twice, saving each time. Confirm the positive and then zero results return. Use **Save PDF** and check that zero still shows NIIT calculated.
- [x] Open `I02bas-MI-positiveCleanBelow.json` (Basic). Recalculate and verify the same zero result and $4,869.60 Medicare. Check that the saved Basic field did not switch NIIT off.

The two fixture files contain only synthetic frozen plan inputs. To regenerate them from the local comparison, run `node target/b2g2a/check.cjs` at the repository root. [Evidence and boundaries](TAX-CONFIG-B2-G2A-ORDINARY-FEDERAL-NIIT-MODE-INDEPENDENCE.md)
