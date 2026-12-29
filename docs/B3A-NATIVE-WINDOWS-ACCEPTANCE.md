# B3A — Native Windows acceptance

**29 December 2026 · B3A CERTIFIED · 12 of 12 categories passed**

The owner confirmed every category passed and reported no defects or additional observations.

| Category | Owner result |
|---|---|
| Workspace and legacy adoption | Passed |
| T01 · Off, NIIT Off | Passed |
| T02 · Off, NIIT On | Passed |
| T03 · Estimator, NIIT Off | Passed |
| T04 · Estimator, NIIT On | Passed |
| T05 · Detailed, NIIT Off | Passed |
| T06 · Detailed, NIIT On | Passed |
| Estimator validation | Passed |
| Unsupported configurations | Passed |
| Historical results and PDF | Passed |
| Legacy analyzer access | Passed |
| General UI usability | Passed |

The [implementation report](B3A-IMPLEMENTATION-REPORT.md) retains the automated evidence and regression qualifications. Acceptance covers editing and dispatch with zero financial admission changes. Independent detailed calculations remain Michigan-only within existing restrictions. STATE-RESTORE-2A awaits separate implementation and admission authorization.

## Original checklist

Use a fresh launch of the edited JavaFX application on Windows. Start with disposable copies of the [sample files](B3A-samples/) in an empty writable folder. Keep the original files and the application preference values for recovery. Use File → Save As to create variants so the application can preserve associated history. Keep generated companion directories with their plans. Never overwrite a personal plan.

## 1. Navigation and adoption

- Choose File → New and complete a small plan. Expect View → Tax Configuration between Assumptions and Roth Conversions. Review prefilled values before the first calculation. For a legacy plan, check **Use independent tax settings for this plan** to expose the independent choices. Leave it unchecked to keep the legacy route. Apply Configuration must leave Results waiting for explicit recalculation.
- Open [U01-MI-single.json](B3A-samples/U01-MI-single.json). Check the absent-mode explanation in Legacy settings and analyzer access. Try adoption, change the state, method and NIIT, then Cancel. Return to the editor. Expect the original legacy interpretation. Save and reopen without adoption. The raw mode and independent policy should still be absent.
- Save As a working copy. Adopt there, choose a method and NIIT, then Apply Configuration, Save and reopen. The copy should be independent. The original should still open as legacy. No global preference or raw mode should change. No reverse-adoption switch should appear.
- Repeat the navigation in Light and Dark at 125% and 200% scaling. Check Tab order, arrow keys, Space, typing a state name prefix, wrapping, scrolling and access to both footer buttons. Expect one editable independent NIIT selector and a single state-method group.

## 2. All six settings

Use [I03adv-MI-single.json](B3A-samples/I03adv-MI-single.json). Keep Michigan and its accepted 4.25% review. Start with Off so the first choice is a change. For **each row**, select the pair, apply, Save As under a unique name, close and reopen. Verify both selections and the residence. Choose Results Summary → Recalculate Projection. Save, reopen and check the accepted identity using View → Account Projection Ledger → Technical information.

| State Tax Method | Federal NIIT | Expected first-year evidence on this sample |
|---|---|---|
| Off | Off | State disabled, NIIT omitted |
| Off | On | State disabled, NIIT calculated |
| State Tax Estimator | Off | Michigan estimate, NIIT omitted |
| State Tax Estimator | On | Michigan estimate, NIIT calculated |
| Detailed State Calculations | Off | Michigan detailed calculation, NIIT omitted |
| Detailed State Calculations | On | Michigan detailed calculation, NIIT calculated |

A calculated zero is valid. Apply and file saving must leave any previous accepted identity intact. A material edit should mark its display outdated. Only successful recalculation should produce a fresh identity. When returning to Estimator the previous review should still be present. Check one change with the opposite legacy application preference, then restore the original preference.

## 3. Draft, review and refusal

- In Estimator, change Michigan to New York and edit the planning rate. Review and Apply inside the estimator stages the review. Use outer Cancel and verify the original state, rate and review return. Enter 21% and try to review. Expect a validation message and no commit. Revert the entry.
- Change the state again without reviewing. Apply Configuration and save. Expect a residence-specific review request at calculation. Try Save Draft followed by Apply Configuration. Execution should remain unavailable. Use Review and Apply followed by Apply Configuration, then explicitly recalculate. Reference suggestions alone never constitute review.
- With accepted Michigan history, change to Illinois and Detailed. Save once with the draft pending. Confirm that the applied settings were saved and the draft remains pending. Apply, save and reopen. Expect Illinois to persist, Michigan-only availability guidance and refusal on recalculation. The original accepted Michigan evidence must remain intact. [I06-IL-single.json](B3A-samples/I06-IL-single.json) exercises the same refusal without prior results. No result should appear.
- Choose Arkansas with Detailed, exercise the existing low-income policy, cancel once and then apply. Check persistence after Save and reopen. No independent Arkansas execution is expected.
- Open [I06-MI-indMI.json](B3A-samples/I06-MI-indMI.json) and recalculate. Expect a detailed refusal for the pension scenario. NIIT must remain On. If a longer run permits it, use Cancel during calculation. Confirm that the accepted identity survives and no late result replaces it. Record a run that finishes too quickly as unobserved.

## 4. Historical roles and reporting

1. On a fresh Michigan working copy calculate a reviewed estimator projection. Save, choose File → Save Current as Baseline and save again. Record its identity, state amount and NIIT treatment.
2. Apply Detailed with the opposite NIIT selection. Before recalculation verify the original results remain labeled with their original policy. Recalculate, save and reopen. Record the second identity. A comparison may be unavailable across incompatible inputs.
3. Inspect Results Summary, View Yearly Details, Account Projection Ledger, Export → View PDF and Save PDF. Check the selected year, tax method, state amount, NIIT treatment and projection ID wherever shown. Compare the viewed and saved reports. Select each ledger role explicitly.
4. Swap Current and Baseline, save and reopen. Repeat the checks against the other original identity. Swap back, save and reopen. Neither Swap should create a new projection. Confirm history remains accessible if the current editable settings subsequently become unsupported.

## 5. Legacy analyzer access

Use [L04-MI-single.json](B3A-samples/L04-MI-single.json) with the legacy state preference enabled and Advanced retained. Calculate, save and check the Analysis menu. Open the Social Security Strategy Analyzer and Monte Carlo Retirement Analysis. Use a disposable copy of a supported legacy plan with claiming inputs and saved analyses for actual runs and association checks. The supplied single-IRA sample has no Social Security elections or saved analyses. Comparison requires a compatible baseline.

Confirm original saved runs remain visible through Projection Analyzer History after Save As, reopening and explicit adoption of the copy. Fresh launches should be blocked for independent plans. Reopening the original legacy plan should preserve its supported launches. Restore any changed application preference.

Record pass, failure or unobserved for each section, the sample and settings, Windows scale and theme, and any unexpected status or changed identity. For a failure retain the disposable files and a screenshot. The checklist grants no financial transition.
