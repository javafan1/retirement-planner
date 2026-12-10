# R4C-R1 Advanced ownership reporting correction

## Baseline and reproduction

Preflight found `main`, local HEAD, `origin/main`, GitHub main and the peeled R4B tag at `05dad7e6c39e82883de682bb0d6ba70f72e0244f`. The annotated `aledrix-restore-r4b-certified` object was `f6061477fc35fe11abe5b04f71607c1f592d04b1`. The index was empty and no Git operation was active. All 22 protected files and eight incoming R4C source and test files matched the inventories in `target/r4c-protected.txt` and `target/r4c-tested-candidate-hashes.txt`.

The reported native exception was `SpousalIraRmdUnavailable`, with the message that the selected calculation mode was unavailable. The new MainWindow regression reproduced that error in all 25 Advanced V5–V7 succession profiles after successful projection acceptance and reopening. See `target/r4c-r1-reproduction.log`. The original R4C production adapters covered Results, PDF and history without visiting the Account Projection Ledger. Their automated results remain valid for the workflows they exercised.

## Root cause and correction

`MainWindow.selectWorkspace` called `AccountProjectionLedgerView.refreshProjections` and `display`, then `AccountProjectionLedger` called `RetainedProjectionSnapshot.traditionalOwnershipForReporting`. The retained helper restored the frozen execution plan and rollover evidence but then used an installed-rules `ProjectionEngine` and the legacy `federalOnlyOwnership` entry. That entry calls `requireFederalOnlySuccession`, whose Basic-only gate rejects these Advanced plans. The mismatch was in reporting. The accepted history already had the original product, account occurrence, rollover and annual financial evidence.

The ledger now resolves V5–V7 ownership through `CompleteProjectionSnapshot.frozenFederalOwnershipForReporting` and `ProjectionEngine.frozenFederalReportingOwnership`. The complete snapshot validates the existing envelope and supplies frozen government rules. The engine derives reporting ownership with the existing federal retirement decision and spousal ownership policy. The retained helper passes the same restored plan instance used to identify annual account occurrences and rollover events, preserving occurrence identity. The legacy path and its admission guard continue to serve earlier histories. The ledger does not execute a projection or change financial admission, NIIT, RMDs, conversion policy, rollover treatment, rule resources or any snapshot or annual schema.

The call-site audit found the Account Projection Ledger to be the production consumer of `traditionalOwnershipForReporting`. The legacy federal ownership helper remains reachable from legacy and Florida Basic reporting. Results Summary, annual cash flow, RMD, withdrawal, conversion and tax presentation, accepted-history comparison and PDF use accepted results or their receipts. The ledger's account chart and table share its ownership model. Persistence and both swaps continue through accepted snapshots and their existing replay. No equivalent stale Basic admission call was found in those reporting paths.

## Automated evidence

- Focused run: 591 tests passed, zero failures, errors or skips, Maven exit 0. See `target/r4c-r1-focused.log`.
- The 25 existing production history/PDF profiles now navigate Ledger → Results Summary → Ledger, move to the successor year and verify original account product, owner, survivor authority and exact formatted closing balance. Navigation preserves accepted snapshot and annual projection objects and the controller revision. The check runs after both swaps and after Save As and reopen. The FX-thread handler and synchronization barrier observe unhandled JavaFX exceptions. Existing test assertions continue to check the financial and PDF evidence.
- The expanded profiles cover Traditional and Rollover IRA, SEP and SIMPLE IRA, and Traditional 401(k), 403(b) and governmental 457(b). The matrix includes both elections, both death directions, pre- and post-RBD cases and a frozen-rule drift probe. The shared legacy ledger and Basic federal tests ran in the focused scope. Existing nonregression tests cover state engines, Basic estimator, Arkansas, NIIT, and analyzer admission and fingerprints.
- Development evidence is retained in `target/r4c-r1-targeted.log` and `target/r4c-r1-targeted-rerun.log`. The first correction attempt exposed a duplicate restored plan occurrence graph and a test capture before MainWindow initialization. The second attempt identified a test that read net change instead of closing balance. The focused pass followed corrections for both findings.
- The bounded offline IntelliJ Maven run used `.codex-m2/repository` and the unchanged `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. Maven finished in 11:40 with BUILD SUCCESS and exit 0. Of 6,749 tests, 6,714 passed, 35 were approved skips, and zero failed or errored. Class counts and skip inventory match the R4C baseline. The added checks extend existing cases, so the bounded test count is unchanged. See `target/r4c-r1-bounded.log` and `target/r4c-r1-bounded-class-reconciliation.log`.
- A separate fresh JVM opened seven saved synthetic copies in a real Windows JavaFX Stage and exercised production MainWindow navigation. The controller started with a Basic preference and alternated the current state tax toggle. Four state-ON runs still displayed accepted Advanced federal-only snapshots. All seven preserved accepted identity with no observed uncaught FX exception. The classpath JavaFX startup warning did not prevent the run, which exited 0. See `target/r4c-r1-desktop.log`.

The fresh-JVM ledger showed the following closing balances after advancing one year. These are reporting observations for the saved copies. The independent RMD, tax and conversion controls are listed separately in the acceptance table.

| Saved copy profile | Effective owner or payee | Closing |
|---|---|---:|
| V5 Traditional IRA Owner, primary dies | SPOUSE | $725,637.13 |
| V5 Traditional IRA Beneficiary, spouse dies | PRIMARY (beneficiary) | $713,531.91 |
| V6 SEP IRA Owner, primary dies | SPOUSE | $725,637.13 |
| V6 SIMPLE IRA Beneficiary, spouse dies | PRIMARY (beneficiary) | $713,531.91 |
| V7 401(k) Owner and conversion, primary dies | SPOUSE | $338,706.89 |
| V7 403(b) Beneficiary, primary dies | SPOUSE (beneficiary) | $713,531.91 |
| V7 governmental 457(b) Owner, spouse dies | PRIMARY | $703,574.10 |

The separate Windows probe used Advanced accepted histories. Basic history under a current Advanced preference and a mixed SEP/SIMPLE ledger were not independently exercised in that probe. Legacy Basic ledger tests and the existing mixed financial cases ran in regression. History swaps used compatible accepted sources only.

## Native Windows reacceptance

Use the following isolated synthetic inputs. Leave the original files in place and use Save As for acceptance copies. All cases use Advanced mode and state/local taxes OFF. Genuine NIIT is calculated at zero.

| Plan | Expected evidence |
|---|---|
| `target/r4c-desktop-final/401k-owner-conversion/synthetic.json` | Original 401(k) remains identifiable. Owner direct rollover is separate from the following-year $20,806.89 survivor conversion. Mandatory cash is $45,293.11 and taxable income is $50,000 for that year. |
| `target/r4c-desktop-final/traditional_403b-beneficiary-primary-death-1960/synthetic.json` | PRIMARY original owner, SPOUSE Beneficiary payee. Death-year employer RMD $40,000, household RMD $50,000, federal ordinary tax $1,780. Following-year original contract minimum $54,468.09. |
| `target/r4c-desktop-final/traditional_governmental_457b-owner-spouse-death-1960/synthetic.json` | SPOUSE original owner, PRIMARY surviving Owner. Death-year employer RMD $40,000, household RMD $50,000, federal ordinary tax $1,780. Eligible Owner rollover $713,531.91. |
| `target/r4c-desktop-final/traditional_403b-owner-spouse-death-1975/synthetic.json` | Pre-RBD Owner case. No decedent employer minimum and zero ordinary federal tax in the death year. |
| `target/r4a-r3-desktop/traditional-owner-primary-death-1960/synthetic.json` | V5, PRIMARY original owner and SPOUSE surviving Owner. Death-year household RMD $50,000 and federal ordinary tax $1,780. Following-year household RMD $42,362.87. |
| `target/r4b-desktop/simple-beneficiary-spouse-death-1960/synthetic.json` | V6, SPOUSE original owner and PRIMARY Beneficiary payee. Death-year household RMD $50,000 and federal ordinary tax $1,780. Following-year household RMD $64,425.90. |

1. Open each plan and recalculate. Open **View → Account Projection Ledger**, examine the death and following years, and compare ownership, amounts and balance continuity with Results. For rollover and conversion cases, inspect the receiving account and distinguish the rollover from the conversion.
2. Navigate to Results Summary and back. Save As, close the copy, reopen it and check the same ledger rows. Check that reopening shows the same accepted run.
3. For representative V5, V6 and V7 copies, use **Save Current as Baseline**, retain a second compatible accepted run as Current, and swap twice. Check that the Ledger and Results follow the selected accepted source and that both identities are preserved.
4. Use **View PDF** in the installed viewer and **Save PDF** in the native chooser. Check the corresponding product, election and financial evidence. Report any JavaFX Application Thread exception and the fixture and action that triggered it.

## R4C-R1 versionable changes

- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`
- `PHASE-ALEDRIX-RESTORE-R4C-R1-ADVANCED-OWNERSHIP-REPORTING-CORRECTION.md`

## Integrity and verdict

All 22 protected files matched their original SHA-256 hashes. Five of the eight incoming R4C candidate files remain byte-for-byte identical. The three differing files are `CompleteProjectionSnapshot.java`, `ProjectionEngine.java` and `ProjectionPdfExportTest.java`, as expected from the corrective diff. `git diff --check` passed. HEAD, `origin/main`, GitHub main, the annotated R4B tag and its peeled commit still match the starting baseline. The index remains empty.

Automated verification passed. Targeted manual native Windows reacceptance is pending. R4C and the reporting correction remain local and unpublished.
