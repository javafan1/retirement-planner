# FED-D3D Save Fix — Schema 18 Traditional 403(b) receipts

## Root cause and correction

The [save failure audit](PHASE-FED-D3D-SAVE-FAILURE-AUDIT.md) reproduced Save and Save As failure during projection component verification. Schema 18 capture and its retained receipt constructor already accepted the three Traditional 403(b) successor RMD treatments. The custom reader still rejected those wire values, so it could not decode the same history that the application had just accepted and encoded.

`RetainedProjectionSnapshot.IncomeReader` now matches the existing `MODELED_SPOUSAL_DEATH_YEAR_403B_V1`, `MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1` and `MODELED_SPOUSAL_403B_DIRECT_ROLLOVER_V1` constants by their exact text. The previous strict rejection branch still handles explicit null, non-text and unknown values. The enclosing retained projection still requires Schema 18 for these treatments and complete snapshot construction still independently replays the frozen graph. The [FED-D3D implementation](PHASE-FED-D3D-TRADITIONAL-403B-FEDERAL-ONLY-INTEGRATION.md) retains its existing financial and historical identities.

The fix changes only the retained receipt decoder. Financial calculations, plan inputs, state-tax behavior, atomic save and backup handling, and earlier Schema 16/17 replay retain their existing contracts. [Retained projection decoder](src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java)

## Regression coverage

`ProjectionSnapshotPersistenceTest.postRbd403bReceiptsSurviveSaveAsOverwriteAndBothSwaps` uses a synthetic original Traditional 403(b) with both inheritance elections. Positive controls cover the $40,000 death-year payment, $54,468.09 following-year inherited Single Life payment, and $31,158.60 subsequent owner successor IRA minimum, with the original 403(b) occurrence and owner and the survivor as the taxable payee. The test saves through the asynchronous controller to a fresh path, opens it through a second controller and the production repository, overwrites it, and swaps both ways. It compares immutable retained graphs and IDs for both roles. An injected primary replacement refusal verifies that the committed primary and its previous recognized backup survive byte-for-byte. Negative mutations exercise null, numeric, and unknown receipt treatments and attempted downgrades to Schemas 16 and 17. [Persistence regression](src/test/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotPersistenceTest.java)

## Modeling Policy Documentation Impact

The change makes the decoder read values already defined and admitted by Schema 18. It introduces no financial modeling policy, user input, UI change or historical schema version. The existing Traditional 403(b) modeling and acceptance documentation continues to apply.

## Automated verification

The focused run passed **243 tests**, zero skipped, failed or errored, Maven exit 0. It ran the projection persistence tests, federal execution and desktop history controls, transactional save and recovery, diagnostics, JavaFX provenance, combined employer execution and enabled-state admission regressions. It used IntelliJ bundled Maven with Java 25, offline and the project-local `.codex-m2/repository`. Log `target/fed-d3d-save-fix-focused.log`.

The unchanged bounded selector executed **6,209 tests, 6,174 passed, 35 skipped, zero failures and errors**, Maven exit 0. It includes the new regression case. The selector SHA-256 was `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9` before and after. Log `target/fed-d3d-save-fix-bounded.log`.

## Native Windows retest

1. Use a synthetic Basic/OFF plan with a supported post-RBD Traditional 403(b) spousal death. Under Beneficiary, calculate and inspect the death-year and following-year RMD and original contract provenance.
2. Save As to a fresh local writable folder. Close and reopen, verify the frozen History and ledger, and use Save to overwrite. Confirm the adjacent owned backup retains the prior plan version.
3. Apply Owner and project long enough to generate an RMD on the virtual successor IRA. Save, close, and reopen. Confirm the three receipt types preserve their original contract and survivor payee across the two elections. Save one election as baseline and verify History, both Swap directions and a subsequent overwrite.
4. If the dialog recurs, retain the existing files and share the sanitized diagnostic operation, stage, exception classes and application frames from the matched attempt.

## Git and privacy

The working tree started on `main` at `1acc33c7f8ed9bc8e787bfcf229679e20aa57f26`, matching local `origin/main`, with the prior FED-D3D edits, audit and unrelated reuse-first `AGENTS.md` edit already present. Those changes were preserved. Only synthetic plans were used. No staging, commits or pushes. Native Windows acceptance is pending before FED-D3E.
