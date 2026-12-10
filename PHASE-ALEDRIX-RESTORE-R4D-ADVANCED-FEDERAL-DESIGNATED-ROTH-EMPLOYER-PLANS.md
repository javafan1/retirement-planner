# R4D Advanced federal designated Roth employer plans

## Certified predecessor

Preflight verified `main`, an empty index, and no active Git operation. Local HEAD, `origin/main`, GitHub main, and the local and remote peeled R4C tags resolved to `b34e7487a8bf2921372b8ea308eccfadfb69949e`. Its parent was `05dad7e6c39e82883de682bb0d6ba70f72e0244f`. The local and remote annotated `aledrix-restore-r4c-certified` objects matched at `f8a435ae1400d2b6c5c18d01aca36a720bf822c8`. The eleven-file checkpoint comprised the two R4C reports, the PDF exporter, complete and retained snapshots, federal integration, the engine, spousal IRA policy, the controller, and the two federal/PDF test classes. The tag records native acceptance, 25 Advanced V5–V7 ownership reporting profiles, and seven fresh-JVM navigation profiles. Predecessor logs record 591 focused passes and 6,714 bounded passes with 35 approved skips out of 6,749 tests.

The 22 pre-existing worktree files matched the predecessor SHA-256 inventory in `target/r4c-protected.txt`. The captured R4D starting inventory is `target/r4d-protected-hashes.txt`. The bounded selector matched SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`.

The governing source review included [Aledrix Modeling Policies and Limitations](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md), [DOC-1](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md), the [R1 audit](PHASE-ALEDRIX-RESTORE-R1-APPLICATION-RESTORATION-AUDIT.md), [R2 federal desktop restoration](PHASE-ALEDRIX-RESTORE-R2-FEDERAL-DESKTOP-RESTORATION.md), [R3 state desktop restoration](PHASE-ALEDRIX-RESTORE-R3-STATE-TAX-DESKTOP-RESTORATION.md), [R4A](PHASE-ALEDRIX-RESTORE-R4A-R4-FINAL-CERTIFICATION-AND-CHECKPOINT.md), [R4B](PHASE-ALEDRIX-RESTORE-R4B-ADVANCED-SEP-SIMPLE-IRA-INTEGRATION.md), [R4B-R1](PHASE-ALEDRIX-RESTORE-R4B-R1-FINAL-CERTIFICATION-CLOSURE.md), [R4C](PHASE-ALEDRIX-RESTORE-R4C-ADVANCED-FEDERAL-PRETAX-EMPLOYER-PLANS.md), and [R4C-R1](PHASE-ALEDRIX-RESTORE-R4C-R1-ADVANCED-OWNERSHIP-REPORTING-CORRECTION.md).

## Existing capability audit

| Capability before R4D | Roth IRA | Roth 401(k) | Roth 403(b) | Roth governmental 457(b) | Canonical source and evidence |
| --- | --- | --- | --- | --- | --- |
| Creation, editing, product, original owner | `RothIRA`, Jackson `roth` | `Roth401K`, `roth401k` | `Roth403B`, `roth403b` | `RothGovernmental457B`, `rothGovernmental457b` | `AccountType`, `AccountFactory`, `AccountDialog`, `AccountsView`, `AccountsWizardStepTest` |
| Growth, qualified spending and federal tax funding | Existing Roth treatment | Same | Same | Same | `ProjectedPortfolio`, `ProjectedWithdrawalAllocator`, `TaxFundingCalculator`, `FederalOnlyExecutionTest` |
| Lifetime RMD and original product isolation | Exempt | Exempt in admitted years | Exempt under expanded chronology | Exempt under expanded chronology | `AccountType.isSubjectToOwnerRmd`, `OpeningRmdCalculator`, `OwnerRmdCalculator`, `EmployerPlanRmdService`, `FederalOnlyExecutionTest` mixed minimum worksheet |
| Death year | Keeps original occurrence invested and barred from successor spending | Employer occurrence stays invested and restricted | Same | Same | `FederalRetirementDecision`, `SpousalInheritanceAdmission`, `RothEmployerSuccession`, `RothEmployerSuccessionExecutionTest` |
| Spousal ownership and rollover | Following-January own-account treatment, original occurrence retained. May receive an eligible employer rollover | Following-January direct transfer to survivor-owned Roth IRA | Same | Same | `SpousalRothRolloverLinkage`, `SpousalRothOpeningTransfer`, `RothSuccessionExecutionEvidence`, `FederalOnlyExecutionTest`, `ProjectionSnapshotPersistenceTest` |
| Post-transfer growth and withdrawals | Existing own-IRA Roth treatment | Receiving Roth IRA uses existing treatment | Same | Same | `ProjectedPortfolio`, `ProjectedWithdrawalAllocator`, `TaxFundingCalculator`, FED-RET-D |
| Federal taxable income, AGI/MAGI, Social Security, Medicare/IRMAA and NIIT | Qualified cash is explicitly tax-free. Applicable other sources drive Social Security taxation, MAGI and Medicare. Ordinary Advanced computes NIIT with admitted source facts | Same qualified receipt classification. Basic omits NIIT. Ordinary Advanced has the established genuine NIIT path | Same qualified receipts in Basic. Advanced previously blocked at product admission | Same as 403(b) | `FederalTaxCalculator`, `TaxFundingCalculator`, `NetInvestmentIncomeTaxCalculator`, `IncomeSourceAttribution`, `MedicarePremiumCalculator`, `FederalOnlyExecutionTest`, `FrozenNiitRulesTest` |
| Results, ledger, PDF and persistence | Original owner and eligible own-IRA successor. Frozen history follows the applied profile | Source and destination occurrence, owner, date and amount in annual schema 19 for Basic/OFF rollover | Same evidence in annual schema 20 | Same evidence in annual schema 20 | `RetainedProjectionSnapshot`, `CompleteProjectionSnapshot`, `AnalysisSnapshotCodec`, `AccountProjectionLedger`, `ResultsSummaryView`, `ProjectionPdfExporter`, `ProjectionPdfExportTest` |
| Basic admission | Ordinary plus bounded Basic succession | Ordinary and bounded Basic/OFF succession | Bounded Basic/OFF | Bounded Basic/OFF | `ProjectionEngine.projectFederalOnly`, `FederalRetirementIntegration`, FED-D1, FED-D3E, FED-RET-B2/B3 |
| Advanced admission | Ordinary and authorized pre-existing survivor role | Ordinary already available. Advanced succession was blocked by the Basic-only gate | Expanded product was restricted to Basic/OFF | Expanded product was restricted to Basic/OFF | `ApplicationController.getCurrentProjection`, `ProjectionEngine.validateProjectionInputs`, `FederalRetirementIntegration` |
| State-enabled admission | Existing certified profile-specific limits | Existing ordinary handling and bounded Florida Basic succession | Expanded employer gate refused | Expanded employer gate refused | State/local route and Florida Basic succession policy |
| Analyzer admission | Existing state-enabled profile-specific eligibility | Existing state-enabled profile-specific eligibility | Expanded employer restrictions | Expanded employer restrictions | `MainWindow` analyzer gates, `ApplicationController.prepareAnalyzerAssociation`, `AnalyzerIntroductionMenuTest`, `AnalysisFingerprintTest` |

FED-D1 covers original Roth IRA own-account treatment with a separate Traditional election. C5 establishes the named source and receiving Roth IRA, exact investment growth, authorization and historical reporting. FED-D3E and A1 certify the Roth 401(k) Basic/OFF route including an existing receiver, the consented persisted modeled receiver, a $350,000 transfer, and Roth-only decedent chronology. FED-RET-B2/B3 and FED-RET-D share that calculation for the other two products. The original mixed worksheet checks $475,000 of three Roth employer transfers, $72,000 AGI, $4,280 federal tax and separately allocated pretax minimums. Those earlier mixed Basic profiles remain in regression. [FED-D1](PHASE-FED-D1-MIXED-TRADITIONAL-ROTH-SPOUSAL-INHERITANCE.md) · [C5](PHASE-R4-D5C5-ROTH-HISTORICAL-PERSISTENCE-AND-CERTIFICATION.md) · [FED-D3E](PHASE-FED-D3E-ROTH-401K-FEDERAL-ONLY-MODELED-DESTINATION.md) · [FED-D3E-A1](PHASE-FED-D3E-A1-SCHEDULE-DIAGNOSTICS-AND-ROTH-ONLY-ADMISSION.md) · [FED-RET-B2/B3](PHASE-FED-RET-B2B3-THREE-EMPLOYER-ACCOUNT-INTEGRATION-AND-CERTIFICATION.md) · [FED-RET-D](PHASE-FED-RET-D-COMBINED-RETIREMENT-CERTIFICATION-AND-CLOSEOUT.md)

## Restored scope and execution

The legacy Advanced/state-OFF desktop route now accepts ordinary Roth 403(b) and Roth governmental 457(b) ownership and eligible succession for all three designated Roth employer products. The existing ordinary Roth 401(k) route remains in use. Each R4D portfolio contains one designated Roth employer product family, ordinary Roth IRAs and existing admitted cash products. Original Roth IRAs follow the existing Roth Owner treatment where applicable. The established federal decision handles chronology and eligible succession. The existing UI consent workflow can persist a zero-opening survivor Roth IRA and bind the source and destination. Existing compatible receiving accounts and valid saved authorization remain supported.

The Advanced gate accepts recognized source evidence under existing NIIT defaults. Positive brokerage without the required gain/basis attribution, unclassified growth on nonqualified cash/retained assets, generic unclassified pensions, conditional benefits, elective conversions in the new bounded route, mixed employer products, pretax or SEP/SIMPLE companions, inherited opening positions, ambiguous or invalid destinations, and unsupported death chronology remain excluded. The existing Advanced NIIT opening boundary is 2026 or later. A Traditional Beneficiary selection does not change Roth Owner succession. The existing mixed Traditional/Roth Basic profile still applies its distinct Traditional election.

The calculation calls the existing federal path with state/local tax disabled. No estimator catalog, detailed state calculator, Arkansas policy, analyzer gate, NIIT formula, account type, tax classification, withdrawal priority, rollover timing or RMD algorithm changes. The engine keeps Roth balances outside pretax IRA groups and employer plan minima. The owner-access assumption continues for qualified ordinary spending, Medicare and tax funding. A following-January internal transfer credits the survivor-owned Roth IRA once before growth, carries the original product and original owner, creates zero household cash, yields zero ordinary taxable income and creates neither a conversion nor an RMD. All three products keep distinct identities from their pretax counterparts.

## Frozen history and reporting

Complete V8 uses `LEGACY_ADVANCED_FEDERAL_DESIGNATED_ROTH_EMPLOYER_FROZEN_RULES_V1`. It reuses the reviewed government, NIIT and beneficiary rule envelope and the established production codec dispatch that installs frozen NIIT rules before decoding annual receipts. The existing annual schemas are 19 for the restored Roth 401(k) succession and 20 for Roth 403(b) and Roth governmental 457(b). Ordinary Roth 401(k) retains the earlier complete V2/annual 16 path. The frozen plan retains original occurrence identifiers and the eligible receiving Roth IRA. Full canonical replay checks provenance, the exact annual graph and reporting totals. V5, V6 and V7 retain their existing profiles and annual gates.

The ledger uses the existing R4C-R1 frozen dispatch through `CompleteProjectionSnapshot.frozenFederalOwnershipForReporting`, `ProjectionEngine.frozenFederalReportingOwnership`, and `RetainedProjectionSnapshot.traditionalOwnershipForReporting`. Roth rows use the accepted original-occurrence transfer evidence for the death year, survivor recipient, destination and withdrawals. The ledger shows V8’s policy in its technical details. Results and both PDF actions share frozen qualified-distribution, lifetime-RMD and rollover disclosure. Navigation uses the accepted UUID, controller revision and projection graph. The existing Results investable-assets chart shows Roth composition, and the ledger table and history show each account occurrence.

## Independent financial worksheet

| Fixture | Independent result |
| --- | --- |
| Ordinary, each product, original owner age 80 | $500,000 opening and $25,000 growth. $40,000 ordinary spending plus $2,434.80 base Medicare are funded by $42,434.80 qualified withdrawals. $482,565.20 ending balance. Zero RMD, AGI, ordinary federal tax, recognized investment income, NIIT and state/local tax. |
| Cash-reserve succession | $350,000 designated Roth stays invested and restricted in the 2040 death year. $4,000 cash less $3,434.80 spending deficit and Medicare leaves $565.20. The full $350,000 moves on January 1, 2041. Cash funds the first $565.20 of the 2041 deficit, the Roth IRA funds $2,869.60 for expenses and Medicare and $30 for ordinary tax, and the receiving Roth IRA closes at $347,100.40. |
| Five-percent growth succession | Exact 2040 guaranteed cash covers $93,565.20 expenses and $2,434.80 Medicare. $350,000 plus $17,500 growth transfers as $367,500 on January 1, 2041. The receiving Roth IRA grows $18,375, funds $3,434.80 for expenses and Medicare and $30 for tax, and closes at $382,410.20. |
| Exact exhaustion | Transfer $2,899.60 and apply $2,869.60 of qualified expense funding and $30 of qualified tax funding. Both the receiving balance and household investable balance close at zero. |
| Social Security and tax in succession | $96,000 synthetic annual Social Security creates $48,000 provisional income. The joint death-year amount taxable is $6,000 plus 85% of $4,000, or $9,400. The single survivor amount is $4,500 plus 85% of $14,000, or $16,400. Deduct $16,100 and apply 10% to $300 for $30 tax. The qualified Roth debits leave that liability unchanged. MAGI remains in the base Medicare/IRMAA tier and recognized net investment income stays zero. The synthetic Social Security input is a tax-threshold control. |
| Positive NIIT regression | The existing ordinary Advanced control with recognized investment income independently checks $218.88 of NIIT. This control uses its previously certified account and income composition. |

The six succession cases cover both modeled deaths per product, both Traditional elections, deaths before and after the otherwise applicable Traditional RMD age, persisted modeled receivers, cash exhaustion, later growth and tax funding. The stand-alone ordinary controls use a financially exposed age above the Traditional RMD age. Existing Basic mixed tests retain independent Traditional IRA and per-plan minima. The staged comparison of settlement receipts checks calculated federal tax, equal tax funding and explicitly zero taxable qualified withdrawals.

## Modeling Policy Documentation Impact

The restored admission is bounded and pending native acceptance. Existing qualified Roth, spouse-as-owner, owner-access, RMD, tax and NIIT policies apply. Account access depends on modeled owner authority. Actual plan access, administrator permission, vesting, rollover qualification, Roth five-year rules, contribution or conversion basis, nonqualified earnings, early-distribution penalties and nongovernmental 457(b) remain outside the model. Inherited Roth Beneficiary schedules, related RMDs and third-party beneficiaries remain unsupported. The canonical modeling guide retains its certified entries pending native review. This report documents the restored entry points, frozen contract and evidence without introducing a calculation.

## Persistence and tamper checks

Each product supplies a positive production-encoded V8 snapshot. The production reader accepts the original bytes and an equivalent JSON rewrite, verifies the UUID and policy, and reconstructs the complete annual graph. The 60 independently mutated documents then use the same production decoder. Digest metadata is updated only for deliberate changes to the frozen input envelope.

| Mutation in each product fixture | Rejecting boundary |
| --- | --- |
| Complete version and supported policy discriminator, each changed independently | Frozen envelope version and policy agreement |
| Input digest | Production codec input digest |
| Missing NIIT rules | Frozen envelope required resource |
| Government, NIIT and Single Life resource payloads, each altered separately | Respective frozen payload SHA-256 and verified identity checks |
| Original product replaced with another designated Roth product or its corresponding pretax product | Annual schema/product gate where the expanded inventory ceases to match, otherwise complete canonical annual replay |
| Original owner, source occurrence, rollover authorization survivor, and receiving account, each altered separately | Complete canonical annual replay from the frozen authority and occurrence inventory |
| Rollover date and amount | Complete canonical annual replay from the frozen following-January transfer |
| Qualified debit amount and taxable amount | Complete canonical annual replay |
| RMD amount | Complete canonical annual replay |
| State tax amount | Retained federal-only state-bypass validation |
| NIIT receipt tax | NIIT receipt validation with frozen NIIT rules |

The model does not store a separate Roth tax qualification clock or an inherited Roth payee decision. Receiver authority is reconstructed from the frozen plan, original occurrence, eligible owner, modeled death and bound rollover authorization. The retained graph stores the transfer, destination and zero-tax qualified debits. Unsupported pretax/Roth replacements fail at the applied annual schema or canonical graph boundary.

## Desktop verification and refusal scenarios

- The production Recalculate action runs in a JavaFX Stage per product. The automated adapter answers the existing modeled-destination confirmation and checks publication, the Results Roth composition chart, Ledger → Results → Ledger, death-year restriction, following-year original and receiving owners, original and receiving account balances, transfer activity, qualified tax funding and account history.
- Production controller Save, Save As, plan departure and Open persist Current and Baseline, then exercise both compatible swaps. The copied plan obtains its own plan owner identity while preserving the accepted projection UUID, source plan identity, full graph and policy. Navigation verifies no change to the accepted projection object, controller revision or accepted source.
- Both Results **View PDF** and **Save PDF** use the production handlers with the established automated chooser and viewer adapters. PDF text checks the accepted UUID, Advanced mode, state/local OFF, genuine calculated NIIT, original product, receiving Roth IRA, direct rollover amount and qualified/RMD limitations.
- Refusal tests cover inherited opening Roth Beneficiary treatment, final-year chronology, mixed Roth families, a pretax companion, positive brokerage, unclassified cash growth, missing rollover authorization, missing or ambiguous receiving IRAs and state-enabled refusal. The real Recalculate action with a stale 403(b) receiver shows the existing blocking warning, preserves the accepted UUID and Current/Baseline components, and publishes no partial result.
- JavaFX uncaught exception observation covers production Recalculate, navigation and the stale-linkage refusal. Fresh-process navigation uses an FX-thread handler and a synchronization barrier, following R4C-R1.

## Fresh JVM and isolated rule evidence

Each saved `copy.json` reopened in a separate Windows JVM with the current application preference set to Basic and state/local taxes ON. Accepted history continued to report Advanced and state/local OFF. Each process loaded through the production persistence component reader, verified its accepted UUID and the exact canonical annual graph, and visited Ledger → Results → Ledger. It checked the original product and ownership, successor, receiver and rollover, and reran the independent financial assertions. The three saved histories contained V8 with annual schemas 19, 20 and 20, respectively.

Six further fresh JVMs reopened the same three accepted copies with their installed government, NIIT and Single Life resources hidden or replaced in an isolated classloader. Production decoding, exact annual graph equality, accepted UUID, frozen ownership derivation and financial oracles passed in both resource conditions. This verifies historical replay with those resources absent from that replay classloader. The Windows JavaFX navigations used the normal installed resources and the frozen historical reporting path.

The supplemental state-isolation probe matched the complete retained annual graph and independent worksheet across all 50 residence selections for each designated Roth employer product. See `target/r4d-state-isolation-final.log`.

The existing-receiver probe used a survivor age 51 in 2041 for each product. The already-owned Roth IRA started at $100,000 and received $350,000. The $4,000 cash reserve plus $6,000 of qualified withdrawals met the $10,000 modeled expense, leaving $444,000 in the receiving Roth IRA with zero federal tax and RMD. No additional Roth IRA was created. See `target/r4d-existing-receiver.log`.

Synthetic inputs, current/baseline components, both PDF outputs and expected canonical graph digests are kept in `target/r4d-native-fixtures`. Production desktop results are in `target/r4d-desktop-*-final.log`. Fresh process results are in `target/r4d-fresh-jvm-*.log`.

## Test iterations

| Invocation | Outcome and resolution |
| --- | --- |
| `r4d-initial.log`, `r4d-financial.log` | Three initial ordinary and nine combined ordinary/succession tests passed, with zero failures, errors or skips. |
| `r4d-desktop-targeted.log` | Three errors. The test created a second MainWindow before capturing the initial baseline, which cleared the live cache. Navigation now uses the same production Stage that ran Recalculate for the initial acceptance. |
| `r4d-targeted-rerun.log` | 12 financial and tamper tests passed. Three desktop assertions compared the copied plan's owner UUID to the source plan's owner UUID. The assertions now verify the expected Save As owner rebind and exact preservation of the accepted source. |
| `r4d-targeted-final.log` | 24 passes, one failure and one error. Corrected the inherited-opening diagnostic expectation and replaced a fixture that could not construct Roth opening RMD evidence with a valid unclassified cash-growth refusal. |
| `r4d-focused.log` | 733 passes and three errors. The chart test queried a detached Scene during reopened ledger inspection. Chart rendering is now asserted on the shown Recalculate Stage and ledger navigation is separately asserted on reopen and swaps. |
| `r4d-focused-final.log` | 736 passes, zero failures, errors or skips. Maven BUILD SUCCESS, exit 0. Includes the 25 V5–V7 reporting profiles, all three new R4D production profiles, projected RMD/withdrawal/Roth controls, NIIT, frozen rules, both swap directions, state estimator, detailed-state/Arkansas controls and analyzer restrictions. |

The first ordinary adapter probe used passive Open followed by a cached accessor and found no live projection. The final adapter fires the normal Recalculate action for ordinary cases. The first 457(b) fresh navigation JVM and the first state-isolation source probe overlapped Maven test recompilation and reported missing test classes. Both probes passed when rerun against the completed test class tree. The original logs remain under `target`.

## Bounded regression and integrity

IntelliJ's bundled Maven ran the normal offline `test` lifecycle using `.codex-m2/repository` and the unchanged R2A4 selector. The focused run completed in 2 minutes 51 seconds. The bounded run completed in 15 minutes 26 seconds with Maven BUILD SUCCESS and exit 0.

| Suite | Total | Passed | Approved skips | Failures | Errors |
| --- | ---: | ---: | ---: | ---: | ---: |
| R4D focused | 736 | 736 | 0 | 0 | 0 |
| R4C-R1 bounded predecessor | 6,749 | 6,714 | 35 | 0 | 0 |
| R4D bounded candidate | 6,775 | 6,740 | 35 | 0 | 0 |

The bounded run selected the same 691 classes. `FederalOnlyExecutionTest` increased from 195 to 218 and `ProjectionPdfExportTest` from 66 to 69. Those 26 new tests explain the entire increase. The 35 approved skips match by class and count. Both changed test classes are part of the frozen selector. Separate desktop, fresh-process, existing-receiver and 50-residence probes are recorded independently of the Maven totals. See `target/r4d-bounded.log`, `target/r4d-bounded-exit.txt` and `target/r4d-bounded-class-reconciliation.log`.

The final Git checks verified the original R4C commit, parent, tracking and GitHub refs, annotated tag object and peeled commit. The index is empty. All 22 protected paths matched their starting SHA-256 hashes. `git diff --check` and the new report's whitespace check passed. See `target/r4d-final-integrity.log`, `target/r4d-tested-candidate-sha256.txt` for the exact ten versionable paths and hashes, and `target/r4d-native-fixture-sha256.txt` for the synthetic fixture hashes.

## Native Windows acceptance procedure

Set **State and local income taxes** to **OFF** in application preferences. Each synthetic file specifies **Advanced** in the plan. Open through the actual application chooser. Use disposable Save As copies for edits and refusals.

| Product | Ordinary fixture | Succession fixture | Expected 2041 successor result |
| --- | --- | --- | --- |
| Roth 401(k) | `target/r4d-native-fixtures/roth-401k/ordinary.json` | `target/r4d-native-fixtures/roth-401k/synthetic.json` | PRIMARY → SPOUSE. $350,000 rollover, $347,100.40 closing Roth IRA. |
| Roth 403(b) | `target/r4d-native-fixtures/roth-403b/ordinary.json` | `target/r4d-native-fixtures/roth-403b/synthetic.json` | SPOUSE → PRIMARY with the Traditional Beneficiary election. $350,000 rollover, $347,100.40 closing Roth IRA. |
| Roth governmental 457(b) | `target/r4d-native-fixtures/roth-governmental-457b/ordinary.json` | `target/r4d-native-fixtures/roth-governmental-457b/synthetic.json` | PRIMARY → SPOUSE with the Traditional Beneficiary election. $367,500 rollover, $382,410.20 closing Roth IRA. |

1. Open and recalculate each succession fixture. In the ordinary example of your choice, confirm $42,434.80 qualified withdrawals, $482,565.20 closing, zero ordinary federal tax and no lifetime RMD. All three ordinary files share this worksheet.
2. In the succession fixtures, check the frozen accepted ID, Advanced and state/local OFF, $0 NIIT, $0 RMDs and $30 survivor-year federal tax. Open **View → Account Projection Ledger**, check the death year and 2041, and select the original employer row and receiving Roth IRA. Confirm the original product, original owner and survivor in the table and transfer detail. Compare dates and balances with the worksheet.
3. Go to **Results Summary**, inspect the Roth balance series and return to the ledger. Save As, close and reopen a disposable copy and repeat the ledger check. Verify that the accepted ID and figures survive reopen.
4. In one disposable copy, use **Save Current as Baseline**, then recalculate to create a distinct compatible Current source. Swap twice and check that the Results and ledger follow the selected source and preserve both IDs. The fixture sibling `copy.json` also contains both compatible accepted sources.
5. Use **View PDF** in the installed viewer and **Save PDF** in the actual chooser. Check the frozen accepted ID, tax mode, rollover evidence and reporting. In a disposable 403(b) copy, add a different designated Roth employer product and recalculate. Confirm that the existing refusal preserves the accepted Current and Baseline. Check for any unhandled JavaFX Application Thread exception during the sequence.

## Exact versionable scope

- `PHASE-ALEDRIX-RESTORE-R4D-ADVANCED-FEDERAL-DESIGNATED-ROTH-EMPLOYER-PLANS.md`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/FederalRetirementIntegration.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/MainWindow.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/controller/ApplicationController.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/dialogs/RothDestinationCreationDialog.java`
- `src/main/java/com/daviddunn/retirementplanner/ui/views/AccountProjectionLedgerView.java`
- `src/test/java/com/daviddunn/retirementplanner/domain/projection/FederalOnlyExecutionTest.java`
- `src/test/java/com/daviddunn/retirementplanner/ui/charts/ProjectionPdfExportTest.java`

## Readiness

The local candidate passed automated verification and is ready for targeted native Windows acceptance. The automated desktop checks used JavaFX production entry points with chooser and viewer adapters. The actual Windows chooser and installed PDF viewer require manual acceptance. User confirmation remains pending. Git publication and R4E are outside this phase.
