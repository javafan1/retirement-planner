## Federal-first master backlog

Use the identifiers below for new phase reports. The earlier notes remain as product history. State-specific implementation stays deferred until the federal-only architecture and material federal gaps are certified. The sequence after federal work is generic Basic state taxation, Advanced NIIT expansion, then detailed state integrations. [FED-A reconciliation](../PHASE-FED-A-FEDERAL-ARCHITECTURE-AND-MASTER-BACKLOG-AUDIT.md) · [FED-B1 evidence](../PHASE-FED-B1-STATE-NEUTRAL-FEDERAL-EXECUTION-FOUNDATION.md) · [FED-B2 evidence](../PHASE-FED-B2-FEDERAL-ONLY-SETTINGS-DESKTOP-AND-HISTORY.md) · [FED-B3 evidence](../PHASE-FED-B3-50-STATE-FEDERAL-ONLY-CERTIFICATION.md) · [FED-B3A native admission investigation](../PHASE-FED-B3A-NATIVE-SPOUSAL-IRA-ADMISSION-INVESTIGATION.md)

| ID / priority | Implementation and evidence | Next phase or boundary |
| --- | --- | --- |
| FED-001 / P0 | B1 adds the 50-state residence identity catalog and a run-scoped OFF policy. Catalog round trips are automated. B2 adds persistent Application Settings and a 50-state OFF residence picker. Unset preferences default to ON | B2 native Windows acceptance passed. B3 automated catalog verification passed |
| FED-002 / P0 | B1 adds a shared federal settlement path. B3 instrumented all-state deterministic tests and enabled Arkansas regression passed | B2 dispatches OFF before state-specific admission, including Arkansas. B3 native Windows acceptance pending |
| FED-003 / P0 | F6 accepted Florida Basic original IRA. B1 internal ordinary and bounded Basic original IRA succession have focused controls; uncertified succession and versioned Roth profiles refuse | B2 uses those federal gates for desktop execution. B3 automated all-state financial certification passed for its declared deterministic profiles. B3A desktop controls passed for original Traditional IRAs. Native B3 acceptance pending |
| FED-004 / P0 | B2 adds Schema 16 for OFF with independent replay before publication. Existing ON schemas remain supported | B3 replay, tamper and representative lifecycle tests passed |
| FED-005 / P1 | F3 survivor funding and C5 Roth succession automated in their bounded scopes. Standalone native acceptance remains open | FED-D1 native Windows acceptance passed for bounded Basic/OFF original Traditional and Roth IRA succession. Neutral employer rollovers remain separate. [FED-D1 evidence](../PHASE-FED-D1-MIXED-TRADITIONAL-ROTH-SPOUSAL-INHERITANCE.md) |
| FED-006 / P1 | B1 ordinary fixed and target conversion controls; versioned R3/R4 and survivor source authorization remain separate | FED-D2 native Windows acceptance passed for the bounded Basic/OFF survivor-attributable RMD cutoff and conversion replay. [FED-D2 report](../PHASE-FED-D2-SURVIVOR-ROTH-CONVERSION-INTEGRATION.md) |
| FED-007 / P1 | Bounded IRA/employer RMD and spousal succession evidence retained | SEP/SIMPLE and the three expanded employer types are implemented for Basic/OFF. General inherited opening schedules remain deferred. |
| FED-008 / P1 | Ordinary federal taxes, Medicare and source attribution implemented within current bounds. B1 covers federal-only settlement | FED-D verifies federal tax-year assumptions, source qualification, filing, IRMAA and funding. Preserve genuine unsupported refusals |
| FED-009 / P1 | Contextual, analyzer, Monte Carlo and longevity routes have separate existing contracts. B2 defers fresh OFF execution on these surfaces | B4 per-surface versioned certification or explicit refusal |
| STATE-001 / P2 | Effective rate is unimplemented. Generic Basic direction approved | After federal closure approve base, validation, funding and retention |
| ADV-001 / P3 | Bounded existing Advanced NIIT retained with source refusal | After generic Basic revisit F9/F10 with separate approval |
| STATE-002 / P3 | Existing detailed calculators and Arkansas ON preserved. Michigan successor F8B blocked | Defer new state treatment. Extract shared-source and optional state-proof seams later |
| PROD-001 / P4 | Bounded conditional income, insurance death principal and premiums implemented | Broader term/whole-life, MYGA and rider work separately scoped |
| PROD-002 / P4 | Bounded nonqualified annuity and basis implemented. Comprehensive taxable-lot classification deferred | Separate source and contract expansion; federal admission issue belongs to FED-008 |
| PROD-003 / P4 | Bounded Social Security survivor claiming and generated stochastic expenses implemented | Preserve supported analysis and mortality gates. Expand by approval |
| PROD-004 / P4 | Settings, navigation, PDF View/Save and ledger implemented within reported scope | Follow FED-001/004/009 for OFF UI and freshness; preserve existing workflows |
| PROD-005 / P4 | Guided wizard, demo fixtures and productization evidence exist. Release-level licensing, entitlements and distribution not established | Separate product and installer acceptance |
| PROD-006 / P4 | Earlier collectible, vehicle, home-equity and long-term-care ideas remain below | Reassess against existing generic asset and expense modeling before implementation |

## Earlier backlog notes

7.28 

Phase 1 – Finish the MVP (our immediate goal)
✅ Projection engine
✅ Federal tax engine
✅ Withdrawal strategies
✅ JSON persistence
⏳ JavaFX UI
⏳ Reports
Phase 2 – Make it pleasant to use

Instead of editing JSON by hand, the user should be able to:

Add/edit accounts
Add pensions
Add Social Security
Add expenses
Configure assumptions
Press Run Projection

That alone makes it a real application.

Phase 3 – Rich reporting

This is the part I'm excited about because it will make the planner much more useful than most commercial tools.

For each projection year, I'd like to display:

Year	Age	Expenses	Income	Withdrawals	Federal Tax	RMD	Ending Portfolio

Then allow expanding a year to see:

Account-by-account balances
Withdrawal breakdown
Tax calculation
RMD calculation
Effective tax rate
Cash flow summary

Phase 4 – Features that distinguish your planner

This is where your planner becomes something unique.

Some ideas we've discussed over the months include:

IRMAA modeling
Roth conversion planning
Social Security claiming optimization
Pension survivor comparisons
Home equity and other net-worth assets
Long-term care scenarios
Monte Carlo analysis
Multiple retirement "what-if" plans
Tax-efficient withdrawal optimization

These build naturally on the engine you've already created.
7.21 plan for planning assumptions

Investment Assumptions
----------------------
Expected Return
Expected Inflation
Expected Dividend Yield
Cash Return

Longevity Assumptions
---------------------
Primary Life Expectancy
Spouse Life Expectancy
Primary Death Age Override
Spouse Death Age Override

Social Security
---------------
Primary PIA
Spouse PIA
COLA
Claiming Ages
Taxability Rules

Pensions
---------
COLA
Survivor Percentage
Start Ages

Tax Assumptions
---------------
Federal Filing Status
State
Marginal Tax Target
Roth Conversion Tax Bracket
Capital Gains Rate
NIIT
IRMAA Enabled

Healthcare
----------
Medicare Start Age
IRMAA Thresholds
Medicare Inflation
Long-Term Care

Required Minimum Distributions
------------------------------
Use Current IRS Table
Custom Table
RMD Enabled

Simulation
----------
Projection Years
Monte Carlo Trials
Success Threshold

organized into fields
PlanningAssumptions
│
├── InvestmentAssumptions
├── InflationAssumptions
├── TaxAssumptions
├── SocialSecurityAssumptions
├── HealthcareAssumptions
├── LongevityAssumptions
├── RmdAssumptions
└── SimulationAssumptions

7.13
Backlog

□ Collectible assets

□ Vehicle depreciation

□ Home equity analysis

□ Long-term care strategies

□ Insurance planning

## Federal integration sequence

| Phase | Status and remaining scope |
| --- | --- |
| FED-D3 | Audit prior functionality and certification first. Certify original Rollover IRA, Traditional 401(k), Traditional 403(b) and Roth 401(k) while preserving each family's RMD and distribution rules |
| FED-D3B | Original Rollover IRA Basic/OFF survivor integration. Native Windows acceptance passed. See the [phase report](../PHASE-FED-D3B-ROLLOVER-IRA-FEDERAL-ONLY-INTEGRATION.md) |
| FED-D3C | Traditional 401(k) Basic/OFF survivor integration with simplified employer-plan assumptions and no new inputs. Native Windows acceptance passed. See the [phase report](../PHASE-FED-D3C-TRADITIONAL-401K-FEDERAL-ONLY-INTEGRATION.md) |
| FED-D3D | Traditional 403(b) Basic/OFF survivor profile with separate contract RMD payments and no new inputs. Bounded automation and native Windows acceptance passed. The [Schema 18 Save Fix](../PHASE-FED-D3D-SAVE-FIX.md) also passed native retest. See the [phase report](../PHASE-FED-D3D-TRADITIONAL-403B-FEDERAL-ONLY-INTEGRATION.md) |
| FED-D3E | Roth 401(k) federal-only succession uses a user-confirmed persisted receiving Roth IRA and C5 linkage. Native Windows acceptance passed. [Phase report](../PHASE-FED-D3E-ROTH-401K-FEDERAL-ONLY-MODELED-DESTINATION.md) |
| FED-D3E-A1 | Dedicated elective Roth schedule refusal and covered Traditional RMD checks in federal Roth succession. Native Windows acceptance passed. [Phase report](../PHASE-FED-D3E-A1-SCHEDULE-DIAGNOSTICS-AND-ROTH-ONLY-ADMISSION.md) |
| FED-D3F | Combined Basic/OFF certification of the six supported original retirement families under either Traditional election. Native Windows acceptance pending. [Phase report](../PHASE-FED-D3F-SIX-FAMILY-INTEGRATION-CERTIFICATION.md) |
| FED-D3C–F | Traditional 401(k), Traditional 403(b), Roth 401(k), then mixed employer/IRA federal certification. Each retains its own authority and replay gate |
| FED-D4 | Opening inherited Traditional IRA |
| FED-D5 | Brokerage, checking and savings individual and joint ownership and taxation |
| FED-RET-B1 | Traditional SEP IRA and SIMPLE IRA implemented, predecessor automated certification passed, and native Windows acceptance reported by the user. |
| FED-RET-B2/B3 | Traditional Governmental 457(b), Roth 403(b) and Roth Governmental 457(b) implemented, predecessor automated certification passed, and native Windows acceptance reported by the user. |
| FED-RET-D | Combined deterministic federal integration and ordinary successor access passed automated certification. Targeted native acceptance for the successor correction remains pending. New state-enabled and Advanced/NIIT profiles, inherited opening accounts, retained Roth employer beneficiary schedules and third-party inheritance remain outside scope. |
| Account Distribution Order Aggregate Materiality Assessment | After retirement integration, the Basic state income-tax estimator and federal NIIT certification, measure how RMD, conversion and spending source order affect lifetime taxes, conversions, funding sustainability, ending category balances and estate. Schedule priority controls only if the aggregate benefit warrants the complexity. Existing taxable investment-income and aggregate basis dependencies remain in force. |
| FED-D7 | Combined deterministic cross-account federal integration is covered by FED-RET-D within the admitted profiles. The successor access change has its own targeted native retest. |
| FED-B4 | Analyzer, longevity and Monte Carlo execution surfaces |

After federal execution-surface certification, the sequence remains generic Basic effective-rate state tax, Advanced NIIT expansion, and detailed Advanced state-tax reintegration. Generic Other Account architecture and additional account families remain deferred.
