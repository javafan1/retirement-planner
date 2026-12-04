# FED-D3F-PDF1 — Federal-only Results PDF export

## Repository baseline

Started on `main` at `1acc33c7f8ed9bc8e787bfcf229679e20aa57f26`, matching the local upstream. The index was empty. The existing D3D through D3F work, reports and unrelated AGENTS.md edit remained present. This phase changes the Results view and its existing PDF integration tests. The FED-D3F checkpoint remains pending native acceptance.

## Root cause and reuse-first correction

Results **Export → PDF** calls `ResultsSummaryView.exportProjectionPdf`, which sends a capture callback to `PdfExportWorkflowCoordinator.start`. View and Save share that callback. The old callback used the accepted snapshot for Arkansas and for `spousalIraRmdApplied()`. The latter checks specific pre-federal-only inheritance schemas and excludes Schemas 16–19. A completed Basic/OFF result therefore reached `RetainedProjectionSnapshot.capture(Projection)` without its federal policy evidence and hit the intended dedicated-contract guard. The controller had already attached the correct immutable snapshot. Save/Save As, reopen and Swap used that snapshot correctly.

Predecessor PDF tests invoked `ProjectionPdfExporter` directly with a snapshot they had already restored. Those tests covered rendering and frozen financial data while skipping the Results-screen snapshot selection, which was the failing step. The new regression calls the actual Results PDF handler and uses the existing coordinator and PDF renderer, with injected View/Save choices, save destination and viewer opener for deterministic execution.

The Results view now binds the accepted snapshot when the displayed object is the controller's selected projection for the same plan. It carries that binding through modal selection and capture. A retained result displayed after a live-cache invalidation continues using its own snapshot. The callback restores inputs, annual projection and noninvestable values from the bound snapshot. Federal-only restoration goes through `CompleteProjectionSnapshot.restoreProjection`, which independently replays the immutable inputs and verifies the applied policy and retained graph. The callback retains the existing Arkansas writer and the existing state-enabled fallback when a legacy display has no snapshot. A federal-only display lacking a matching accepted snapshot refuses with an actionable PDF dialog. The standalone Projection Analyzer History window retains its own binding and export path. The Results handler does not attach or manufacture history.

## Reproduction and certification

- Before the fix, the Results handler failed for all six federal-only fixture profiles with the original dedicated replay-contract exception. The state-enabled control passed. Log `target/fed-d3f-pdf1-before.log`.
- After the fix, both View and Save rendered the same PDF content for the live no-death profile, Schema 16 IRA, Schema 17 401(k), Schema 18 403(b), Schema 19 modeled Roth employer, six-family Schema 19 and state-enabled fixtures. The matrix covers both death directions and both global Traditional elections. View invokes the existing opener with the generated preview; Save writes to the coordinator's chosen destination. The native viewer and configured-directory picker are part of manual acceptance. The initial 24-test PDF run passed. Log `target/fed-d3f-pdf1-after.log`.
- The production disk test calculated Owner and Beneficiary six-family results and verified Save As, overwrite, adjacent backup and reopening. It exported after reopen and after each Swap. The PDFs showed their selected 2041 federal tax values of 8,220 and 10,494 to display precision, and retained the Roth transfer source. Export preserved the selected UUID, annual financial graph, plan state and saved file bytes. The new negative control refuses a detached federal result rather than using the controller's unrelated accepted snapshot. Existing persistence tests still exercise invalid historical policy and mutation refusals.
- The accepted snapshot guards, history versions, financial calculations and export destination workflow retain their existing contracts. Both paths reuse the same rendering inputs after selection.

## Modeling Policy Documentation Impact

The modeling policy and DOC-1 already describe exporting frozen inputs and receipts from accepted history. That behavior and its certification boundaries remain applicable. The correction repairs the Results routing and leaves FED-D3F native acceptance pending, so no central policy entry changes are required.

## Native Windows acceptance checklist

1. Open or create the synthetic Basic/OFF six-family post-RBD fixture in the FED-D3F report. Calculate, record the selected UUID and confirm the current financial rows in Results.
2. Under Results **Export → PDF**, choose **View PDF**. Verify the system viewer opens the matching annual tax, Medicare and rollover details. Repeat with **Save PDF** and verify the configured destination and matching financial content.
3. Save the plan as a new file, close and reopen. Save over it and verify the adjacent backup. Export the restored result, then Swap to the other election and back. Verify each PDF follows the displayed result and that exporting adds no History entries.
4. Repeat View and Save for a known state-enabled result. Use synthetic inputs and confirm the viewer and configured PDF directory behave as before.

No private plans were opened. Tests use temporary repositories and preview folders. Logs are ignored under `target`. The index remains empty. No staging, commits, pushes, resets, stashing or cleanup occurred.

The final focused run passed 243 tests with zero skips, failures or errors. It covered the Results handler, workflow and directory adapters, federal-only execution and history, production persistence and Swap, Roth succession replay and Arkansas controls. Maven ran under Java 25 with IntelliJ's bundled distribution, offline mode and the project-local repository. Final focused log `target/fed-d3f-pdf1-focused.log`. The dedicated reopen and Swap test log is `target/fed-d3f-pdf1-history.log`.

The final unchanged bounded suite executed 6,254 tests. It passed 6,219, skipped 35 and had zero failures or errors. Maven exited 0. Selector SHA-256 matched `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9` before and after. Log `target/fed-d3f-pdf1-bounded.log`.

Ready for native Windows acceptance. The final whitespace check passed. HEAD and local upstream matched the recorded baseline and the index remained empty. FED-D4 awaits native acceptance.
