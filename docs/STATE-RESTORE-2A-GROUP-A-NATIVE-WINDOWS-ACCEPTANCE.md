# STATE-RESTORE-2A Group A — Native Windows acceptance

**29 December 2026 · STATE-RESTORE-2A Group A CERTIFIED.** The owner confirmed all seven categories passed with no defects or additional observations. The [implementation report](STATE-RESTORE-2A-GROUP-A-IMPLEMENTATION-REPORT.md) records the approved profile, financial safeguards, historical qualifications and regression limitations.

## Prepare disposable files

Use a fresh launch of the locally edited application based on `9b355d53d43418961cfae34ba5c163fbb24b2784`. Copy the [five synthetic plans](STATE-RESTORE-2A-samples/) to a new writable folder. Work on those copies. Use **File → Save As** for additional copies containing history and keep each plan with its companion files. Record your original legacy state-tax preference before changing it.

Each plan opens with **View → Tax Configuration → Detailed State Calculations** and **Federal Net Investment Income Tax → Off**. There is no saved projection. Verify the selected state. Apply Configuration changes the in-memory plan. **Results Summary → Recalculate Projection** runs the calculation. File saving is separate.

## 1. Confirm three newly supported results

Open each sample, check its settings and recalculate. In Results Summary, View Yearly Details and Account Projection Ledger, check the state, NIIT treatment and selected year. Use Technical information in the ledger to record the projection ID. Each result should say **Detailed State Calculations** and **NIIT: Not Modeled**.

| Sample and stored mode | 2026 federal | 2026 state | 2026 tax funding | 2026 ending investable | 2027 state | 2027 ending investable |
|---|---:|---:|---:|---:|---:|---:|
| [Arizona, absent](STATE-RESTORE-2A-samples/I05null-AZ-single.json) | $1,981.37 | $261.95 | $2,243.32 | $465,321.88 | $261.95 | $430,643.75 |
| [Florida, Basic](STATE-RESTORE-2A-samples/I05bas-FL-single.json) | $1,945.65 | $0.00 | $1,945.65 | $465,619.55 | $0.00 | $431,239.09 |
| [Alabama, Advanced](STATE-RESTORE-2A-samples/I05-AL-single.json) | $2,105.59 | $1,172.85 | $3,278.44 | $464,286.76 | $1,173.11 | $428,573.23 |

Use cents where the view shows them. Each year includes $30,000 of living expenses and $2,434.80 of Medicare. The primary Traditional IRA funds spending and taxes. Florida must show a calculated zero with Florida identified. Alabama's state amount changes in year two.

On a separate Florida copy, select **State Tax Method → Off**, apply and recalculate. Confirm the state is disabled. Restore Detailed and recalculate to see Florida's calculated zero again. Repeat a successful Detailed run with the opposite legacy state preference. Its financial results should match. Restore your preference.

## 2. Verify saved roles, both Swaps and reports

1. Start with the successful Arizona copy. Save, choose **File → Save Current as Baseline**, save again and record the Arizona identity.
2. In Tax Configuration, select Florida and Cancel. Confirm Arizona remains applied. Select Florida again, keep Detailed and NIIT Off, then Apply Configuration. The Arizona projection should remain available as outdated. Saving alone must preserve its identity.
3. Recalculate. Record the new Florida Current identity. Confirm Arizona remains Baseline. Save and use Save As for a new working file. Close the application, launch it again and open the new file. Wait for both roles to load.
4. With Florida Current, check the amount and method in Results Summary and View Yearly Details. Select each role in Account Projection Ledger. Verify both identities, owners, spending and tax funding. From Results use **Export → View PDF** and **Save PDF**. Open the saved PDF. Compare state, NIIT label, amounts and projection identity across the two reports.
5. Choose **Swap Current and Baseline**, save, close and reopen. Arizona should now be Current with its original ID, $261.95 state tax and Arizona inputs. Repeat both PDF actions and both ledger role checks.
6. Swap back, save, close and reopen. Expect the original Florida ID and calculated zero, with the original Arizona ID as Baseline. Repeat the report checks. Neither Swap should create a new projection.

## 3. Check financial refusals and boundaries

- Open [Pennsylvania, younger owner](STATE-RESTORE-2A-samples/I05-PA-singleYoung.json). Recalculate. Expect a refusal for missing early IRA basis or history. No calculated zero or accepted projection should appear. On a disposable Arizona copy from section 1, change residence to Pennsylvania, keep NIIT Off and recalculate. That older owner should receive the ordinary IRA treatment and $0.00 state liability.
- Open [Florida with a pension](STATE-RESTORE-2A-samples/I05-FL-singlePension.json). Review the profile restriction and try recalculating. The pension makes this plan ineligible for the newly shared calculation. Save and reopen to confirm the configuration persists without creating a result.
- On the saved Florida Current from section 2, change **only NIIT to On** and apply. Try recalculating. Expect a refusal and the accepted Florida result retained as outdated. Save, close and reopen. Confirm NIIT On is still selected and the old result reports NIIT omitted. The Arizona Baseline must survive.
- With NIIT Off, select Arkansas and apply. Independent detailed execution must remain unavailable. On a separate copy, select Michigan, Detailed and NIIT Off for the ordinary single IRA. Expect a Michigan calculation with the existing deductions.
- If a calculation lasts long enough, cancel it or apply a different residence before publication. Verify no late completion replaces the last accepted ID. Record a too-fast run as unobserved.

## Owner record

The owner confirmed the following results for the native Windows workflows.

| Check | Result | Evidence or observations |
|---|---|---|
| Positive Arizona and Alabama results, annual funding and Medicare | Passed | Owner confirmed |
| Florida calculated zero, Off distinction and preference independence | Passed | Owner confirmed |
| Save, Save As, Close/Open and original Current/Baseline identities | Passed | Owner confirmed |
| Both saved Swaps, ledger, Yearly Details and both PDF actions | Passed | Owner confirmed |
| Pennsylvania qualification and Florida income refusal | Passed | Owner confirmed |
| T06, Arkansas, Michigan and outdated history | Passed | Owner confirmed |
| Cancellation and obsolete completion | Passed | Owner confirmed |

Certification covers shared ordinary detailed execution with NIIT Off across 20 jurisdictions within the approved profile. Exactly 19 authorized admissions raised T05 coverage from 58/123 to 77/123. The 3,095 permanent attempts yielded 1,823 calculations and 1,272 expected refusals, with zero unexplained differences and zero lost capabilities. V4 and annual schema 1 remain in use. Financial safeguards and historical qualifications remain in force. Full bounded regression remains deferred to STATE-RESTORE-4. Group B is the next checkpoint and awaits separate owner authorization.
