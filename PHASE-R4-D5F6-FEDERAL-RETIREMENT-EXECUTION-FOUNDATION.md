# R4-D5F6 — Federal retirement execution foundation

## Baseline and scope

`main` began at `ae652e63a186a8a0091417c0c22d9166388ceda7`, equal to local `origin/main`. R4-D4 checkpoint `856be76` is an ancestor. The index was empty with 20 tracked modifications and 33 untracked files. All predecessor work and both living policy documents were preserved. Implementation scope is Stage 1, limited to the existing Florida Basic original Traditional IRA family. [F5 architecture](PHASE-R4-D5F5-FEDERAL-RETIREMENT-POLICY-INDEPENDENCE-ARCHITECTURE.md) · [F4 native provenance](PHASE-R4-D5F4-NATIVE-ROUTING-AND-PROVENANCE-INVESTIGATION.md)

## Gate A — Federal decision, integration and replay

`FederalRetirementDecision` distinguishes no federal succession required, supported composition, unsupported composition, and missing evidence. It resolves the modeled owner death, retirement exposure, actual original account family, election and chronology. It validates the existing `SpousalIraRmdPolicy` through a jurisdiction-neutral Traditional IRA constructor. Federal checks do not read domicile, state method or calculation mode. A composite family outside this new profile does not thereby lose any capability already certified under its prior Florida route.

`FederalRetirementIntegration.requireFloridaBasic` consumes the federal decision and checks the simplified Florida estimate and resolved Basic mode. It distinguishes a missing federal fact from an unsupported federal composition, unavailable state or mode integration, and unsupported tax-source composition. An actual cash shortfall or mandatory-distribution problem retains its own existing structured or typed behavior. Ordinary taxable cash and brokerage holdings may coexist with original Traditional IRA occurrences. Enabled Roth conversions, conditional benefits requiring their own certification and other retirement families are outside this new profile. Their previously supported Florida routes remain available.

### Live fallback and execution surfaces

`ApplicationController.getCurrentProjection` freezes the inputs, dispatches the scoped route, and publishes only after independent snapshot validation and chart restoration. `ProjectionEngine.projectLiveNormalWithoutSpousalTreatment` is the in-scope desktop fallback. It now protects federally exposed deceased retirement accounts before generic execution regardless of domicile or mode. It also refuses exposed inherited opening accounts that require unsupported federal distribution treatment. Both Survive without such inherited exposure, no financially exposed deceased position, and deaths outside the horizon continue through normal behavior. Existing financial exposure includes positive current principal, prior-year opening basis for RMDs, or a recorded opening withdrawal. The existing versioned Roth request's separate no-account-presence condition is unchanged.

Controlled Arkansas uses a distinct controller operation, engine configuration and state/funding proof. Applying the normal guard there would change a separate, already characterized plan surface. The generic direct/contextual engine, baseline/comparison computations, longevity/Monte Carlo and analyzer routes retain their prior contracts. These boundaries need separate approval before extending the safeguard to them. Existing versioned scheduling still has its own refusal and historical rules. Saved-result open, role changes and replay do not consult the new normal live fallback. Refusal before publication preserves the prior accepted UUID.

### Historical contract

The retained constructor had occupied Schemas 1–14 and rejected unknown schemas. Schema 8 and 9 already imply specific Florida-era replay. An optional new stamp on those schemas could be misread by old readers. **Schema 15** uses the existing account and annual wire fields with a distinct, mandatory applied policy binding. Old readers reject the schema rather than replay it as an old variant. No old payload is migrated.

Applied identities:

- Federal execution and composition use `FEDERAL-SPOUSAL-RETIREMENT-V1` with original Traditional IRA scope.
- Integration uses `FL-BASIC-TRADITIONAL-IRA-DETERMINISTIC-V1`. The frozen assumptions carry jurisdiction, method and configured mode. The reader checks the same resolved integration and stabilized policy.
- Funding uses `FEDERAL-AUTHORIZED-SURVIVOR-FUNDING-V1`. Employer and applied Roth or R3/R4 evidence are excluded from this schema.
- The mandatory execution stamp binds election and ordinary successor versus death-year-minimum chronology. The existing spousal and tax evidence binds the frozen input digest and full retained annual graph.

`CompleteProjectionSnapshot` validates the exact revision and its placement, then independently computes the graph with `ProjectionEngine.projectFederalTraditionalIra`. It compares the retained occurrence balances, RMD and beneficiary obligations, fund flows, source/payee, tax, Medicare and closing evidence. Unknown, missing, duplicate and mismatched stamps are rejected. The prior logic for Schemas 1–14, R3/R4, exact Roth growth and marked or marker-absent F3 funding retains its old dispatch. The new policy shares the existing government-rule seed and cannot be silently changed by a subsequent integration rollout. Changing rule or execution semantics would require a separate applied revision.

Gate A ran before desktop activation. The first replay spike correctly identified that the wire guard needed to admit the new schema's Traditional IRA death-year receipt. After explicitly adding that bound while keeping replay validation, all four post-RBD direction/election tests passed. They compared the full financial graph against the prior Florida F3 engine. They also verified independent replay and removal, duplication and mutation of the new execution stamp. Florida, Michigan, Basic and Advanced produced the same federal decision on each input while integration remained limited to Florida Basic.

## Gate B — Florida parity and receipts

The new route runs the same annual household engine with the verified F3 authority filter and a revision-bound tax-funding calculator. It preserves configured source order among authorized accounts and separates mandatory RMD allocation. Spending and every tax pricing trial carry the same original occurrence, original owner, effective recipient, tax year, treatment, gross/taxable amounts and purpose. This uses the existing `IncomeSourceAttribution` and `TaxIncomeAttribution` seams. Final settlement rechecks the funding tolerance against attributed federal and state tax. Medicare retries reuse the same strategy and attribution. Existing converters and bracket pricing are untouched because the new profile does not admit an enabled Roth conversion or a Roth destination. The successor-receipt test uses a synthetic adapter that checks every 2034 pricing trial, including taxable successor distributions with the deceased original account and the survivor recipient.

| Control | Automated evidence |
| --- | --- |
| Pre-RBD, both death directions and elections, positive returns | Desktop Florida Basic compares the entire Schema 15 annual graph to the former F3 successor calculation, including opening/closing amounts and tax/Medicare. The existing no-death run remains Schema 1 |
| Post-RBD, both death directions and elections | Direct prior/new full-graph parity with mandatory death-year distributions, original-account authority, beneficiary treatment and survivor RMD evidence |
| Zero-return Medicare | Authorized survivor IRA funds 2,434.80, ends at 97,565.20 and produces 2,434.80 taxable receipts. Deceased IRA stays at 100,000 |
| Zero-return federal tax funding | 41,200 spending and 32,200 joint deduction at 10% give 1,000 tax funding, 42,200 taxable withdrawal and 57,800 ending principal within cent tolerance |
| Synthetic fixed state liability | Existing injected tax service returns 900 for 2033. Independent fixed point gives 2,000 total funding, 1,100 federal tax, 43,200 gross taxable withdrawal and 56,800 survivor principal. Deceased principal stays 100,000. Live Florida tax remains zero |
| Insufficient authority | Zero authorized funding returns a typed shortfall with the prior accepted graph |
| State or mode unavailable | Michigan Basic fresh desktop death refuses and keeps Schema 1's original UUID. Florida Advanced refuses and preserves a prior Schema 15 result. Michigan and Advanced receive no new execution profile |

The tests exercise fresh accepted UUIDs, real ledger navigation and frozen authority, Save/Open, Save As and both Swap directions. The prior Florida fixture tests cover frozen employer and Roth PDFs and older schemas. The supplementary test exports a frozen Schema 15 PDF after a refused run and confirms the applied federal identity and Florida Basic integration disclosure. Account ledger technical information supplies the federal applied policy, integration and funding IDs, mode, state, modeled death, schema and UUID. Original owner and beneficiary/successor distinctions remain occurrence-bound.

## Verification

Java 25, bundled IntelliJ Maven and the established project-local offline repository were used serially. The first Gate A spike had four structural validation errors. The corrected Gate A run had four passes and zero failures, errors or skips, exit 0. Focused tests and the unchanged `target/r2a4-suite-selector.txt` bounded suite run afterward.

| Run | Passed | Failed | Errors | Skipped | Maven exit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Gate A final | 4 | 0 | 0 | 0 | 0 |
| Final focused | 198 | 0 | 0 | 0 | 0 |
| Unchanged bounded | 5,962 | 0 | 0 | 35 | 0 |
| Supplementary frozen PDF and tampering | 5 | 0 | 0 | 0 | 0 |

The first focused run exited 1 with 193 passes and four errors out of 197. Its marker-absent fixture reused the new schema's conditional-evidence binding when constructing a historical Schema 8 control. Rebuilding that binding from the old annual graph restored the intended historical fixture and kept its frozen financial checks. The final focused run added the Advanced last-success and forensic graph checks and passed. Both Stage5D concurrency test classes passed in the bounded run. The selector SHA-256 remained `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`. The supplementary run verified the additional PDF, recipient and occurrence assertions added after bounded compilation. Production source was identical in both runs. Original logs remain under ignored `target/`.

Implementation files include `FederalRetirementDecision`, `FederalRetirementIntegration`, `SpousalIraRmdPolicy`, `ProjectionEngine`, `TaxFundingCalculator`, `SpousalIraRmdUnavailable`, `RetainedProjectionSnapshot`, `CompleteProjectionSnapshot`, `SpousalInheritancePlanningEvidence`, `ApplicationController` and `AccountProjectionLedgerView`. Tests are `FederalRetirementFoundationTest`, `SpousalAdmissionFreshnessTest` and `SpousalProjectionDesktopProvenanceTest`. Legacy fixture numerical values were preserved. Live schema assertions and the expected Michigan fresh-run outcome reflect the approved routing change.

## Modeling Policy Documentation Impact

Federal selection is state- and mode-neutral, while the only new integrated profile is Florida Basic original Traditional IRA succession. No national or cross-state certification follows from that separation. Historical Florida, mixed Roth and other accepted profiles retain their previous behavior. The approved pretax assumptions, excluded basis and after-tax employer money, qualified Roth assumptions and future SIMPLE two-year restriction remain unchanged. After native acceptance, document the exact desktop safeguard, Schema 15 and profile scope in both policy documents, including continued Michigan and Advanced refusal. Neither living document was edited during F6. [Modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) · [DOC-1 reconciliation](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md)

## Native checklist and remaining decisions

1. Verify the loaded build, then create matched synthetic original-Traditional-IRA plans with Florida Basic and both directions/elections. Apply the death and recalculate. Check Schema 15, frozen death, the two new policy markers and the full integration profile.
2. Inspect the death year and successive years, original versus effective authority, actual mandatory and spending receipts, Medicare and tax, and one insufficient-authority refusal. Verify the deceased account is preserved and the previous result survives refusal.
3. Change state to Michigan and then test Advanced separately. Verify typed state or mode refusal, with no new accepted graph. Verify Both Survive and no exposed deceased retirement position retain the expected normal behavior.
4. Save/Open, Save As, History, both Swap directions and frozen PDF. Reopen Schemas 1 and 8–14 under their old policies, then confirm the existing mixed Roth/employer Florida routes remain distinct.

Native F6 acceptance and separate checkpoint authorization remain pending. Do not enable Michigan, Advanced, additional states, new account families or contextual engines from this report. Michigan successor-receipt qualifications and deductions remain a separate approval. No private plan inputs were used. Tracked and untracked whitespace checks passed. Final Git status is 22 modified tracked paths and 37 untracked paths, with an empty index. HEAD and the local upstream reference remain at the starting commit. The R4-D4 checkpoint remains an ancestor. No files were staged, committed or pushed.
