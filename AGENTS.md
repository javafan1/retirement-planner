
Windows / Codex Maven verification

Use IntelliJ's bundled Maven:

C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd

When running Maven inside Codex, always use:

-Dmaven.repo.local=C:\Users\david\IdeaProjects\retirement-planner\.codex-m2\repository

Do not use C:\Users\david\.m2\repository from the Codex sandbox.


# Project overview

Retirement Planner is a Java 25 Maven application for modeling multi-year retirement outcomes. Its primary desktop interface is JavaFX; Jackson provides JSON persistence; PDFBox supports PDF export.

- Maven coordinates: `com.daviddunn.retirementplanner:retirement-planner:1.0-SNAPSHOT`.
- Java: Maven compiler release 25; IntelliJ is configured for `temurin-25` / `JDK_25`.
- Main JavaFX class: `com.daviddunn.retirementplanner.ui.MainApplication`.
- Main dependencies: JavaFX Controls 25, Jackson 2.20.0 (including JSR-310), JUnit Jupiter 5.12.2, Ikonli 12.4.0, and PDFBox 3.0.8.
- The project uses Git and UTF-8 source/resource encoding.

# Architecture

The application is a layered, domain-oriented Java application.

- `ui`: JavaFX window, views, dialogs, charts, controls, and `ApplicationController`.
- `domain`: business model and financial logic. Important subpackages include `model`, `financial`, `income`, `projection`, `withdrawal`, `tax`, `rmd`, `medicare`, `roth`, `estate`, `baseline`, `rules`, and `noninvestable`.
- `persistence`: JSON plan/settings repositories and government-rule loading.
- `app`: console-oriented application path plus CSV/PDF exporters.
- `data`: demo-plan factories.
- `application.settings`: application-settings abstraction.
- `util`: money and presentation utilities.

Keep financial and projection rules in the domain layer. Keep persistence code in repositories. Keep UI classes focused on collecting input, invoking controller behavior, and rendering results.

# UI/domain interaction

`MainWindow` composes JavaFX views and coordinates through `ApplicationController`. The controller owns the current `RetirementPlan`, repositories, projection engine, summaries, baseline services, current file, and projection caches.

The usual update path is:

1. A view updates the current plan or related domain object.
2. The controller is marked modified.
3. Cached projection data is invalidated.
4. The projection and dependent views are refreshed.

Existing views can directly update domain objects before raising their plan-changed callback. Preserve that pattern unless a requested architectural change explicitly replaces it. Do not put financial calculations in JavaFX event handlers or views.

# Projection engine

`ProjectionEngine` is the core yearly simulation orchestrator.

It creates a separate `ProjectedPortfolio` from the actual account portfolio, then iterates through each projection year. It projects government rules, investment growth, income, expenses, RMDs, withdrawals, taxes, tax-funding withdrawals, Medicare premiums, Roth conversions, and estate values. It produces a `ProjectionYear` for each modeled calendar year.

The ending projected portfolio becomes the next year's opening portfolio. Its modeled December 31 balances are captured as an `RmdBalanceSnapshot` for the following year's RMD calculation.

Never mutate real `Account` balances while running a projection. Use `ProjectedPortfolio`, projected account balances, and snapshots to model changing financial state.

# Coding conventions

- Use the `com.daviddunn.retirementplanner...` package hierarchy.
- Prefer small, focused domain services with clear responsibilities.
- Use `BigDecimal` for financial calculations.
- Never use `double` or `float` for monetary calculations.
- Validate required inputs with `Objects.requireNonNull` and reject invalid financial values explicitly.
- Preserve the existing explicit, vertically formatted Java style.
- Prefer immutable/value-style domain objects where practical; do not expose mutable internal collections.
- Use constructor-based Jackson deserialization (`@JsonCreator`, `@JsonProperty`) where persisted types need it.
- Reuse existing domain services and value objects instead of adding special-case financial rules directly to UI classes or `ProjectionEngine`.

# Persistence rules

- `JsonRetirementPlanRepository` serializes and deserializes the complete `RetirementPlan` as formatted JSON, with Java time support.
- `JsonApplicationSettingsRepository` stores settings, including the last opened plan, under the user's home directory in `.retirement-planner/settings.json`.
- `GovernmentRulesRepository` loads versioned government rules from classpath JSON resources, currently `rules/government-rules-2026.json`.
- Do not hard-code tax, RMD, or Medicare rule values in projection logic.
- Preserve backward compatibility for persisted plans where reasonably possible, especially when adding optional fields.

# Financial-calculation rules

- Use `BigDecimal` for financial calculations; never use `double` or `float` for monetary calculations.
- Never change financial calculation behavior solely to make a test pass.
- If an existing test conflicts with the intended financial behavior, stop and explain the conflict rather than changing the financial behavior just to satisfy the test.
- Do not change financial behavior merely to satisfy UI requirements.
- Add or update domain tests before changing financial calculation behavior.

Projection-specific rules:

- The first projection year can be partial: investment growth and active recurring expenses are prorated from the projection start date. Later years use full-year calculations.
- Government rules are projected per calendar year using the plan's economic assumptions.
- Income and expenses must respect death-scenario behavior, including survivor income and recurring-expense adjustments.
- Non-investable assets are projected separately. Combine them with investable assets only when calculating net worth or comparisons.
- RMDs use prior December 31 *projected* balances, never current live account balances.
- Apply RMD withdrawals from eligible projected accounts first. An RMD can satisfy all or part of the household cash-flow need.
- Use the configured withdrawal strategy only for the remaining portfolio withdrawal after RMD allocation.
- Calculate tax-funding withdrawals after calculating taxes; include them in total portfolio withdrawals.
- Projection-generated retained non-qualified assets form one household-level,
  non-persisted balance. Annual excess RMD is source-attribution flow data, not
  a separate balance-sheet pool.
- No modeled household cash may disappear: guaranteed income and
  projection-period RMD cash fund ordinary expenses, Medicare, and taxes;
  genuinely unspent post-tax cash is deposited once as retained
  non-qualified assets.
- Retained non-qualified assets receive the configured investment return,
  enter investable assets/net worth/after-tax estate without a tax-deferred
  haircut, and fund later spending and taxes before persisted accounts. They
  are excluded from RMD calculations and Roth conversions.
- Use the filing status applicable to each projection year. The configured status applies through the death year; the surviving filer becomes `SINGLE` in later years.
- Medicare premiums depend on the federal tax result, filing status, projected rules, and number of covered individuals.
- Medicare coverage in a projection year requires both modeled alive status
  and the existing Medicare age eligibility. A configured death is effective
  January 1 of the death year, so the deceased person is excluded for that
  entire year and all later years; Medicare remains annual rather than partial-year.

# Roth conversions

Roth conversion behavior is implemented in `domain.roth` and invoked within the yearly projection flow.

- `RothConversionRequest` records enablement, start year, annual amount, frequency, stop rule, and strategy.
- `ScheduledRothConversionPolicy` controls whether the conversion runs in a year. It supports one-time and annual schedules and can stop at the first household RMD.
- Fixed conversions use the requested amount.
- Bracket-fill strategies target the 12%, 22%, or 24% federal bracket through `RothConversionTargetBracketResolver`.
- `RothConversionBracketFillCalculator` must account for tax-funding withdrawals because they can increase taxable income. Do not replace this with a one-pass bracket-room calculation.
- Include the conversion in tax calculations before funding taxes.
- Roth strategies determine a household-level requested conversion amount. Execution is owner-specific: `PRIMARY` sources are considered first, then `SPOUSE`; within each owner, persisted portfolio/account-list order determines source and destination priority.
- All otherwise-eligible primary- and spouse-owned sources may participate. Each conversion transfers only to a Roth account owned by the same owner as its source; cross-owner conversion is not allowed.
- Source exhaustion continues through additional eligible accounts and then to the other owner. Actual conversion is limited by valid same-owner source/destination capacity; shortfall is `max(requested - actual, 0)`.
- `ProjectionYear` records actual household, primary, and spouse conversions. Taxes use the actual executed household conversion, never an unexecuted requested amount.
- RMD processing occurs before Roth conversion. Annual statutory RMD, RMD distributed before projection, and RMD distributed during projection remain distinct. RMD dollars are not converted; a fully pre-satisfied opening RMD does not prevent conversion of remaining eligible assets.
- A conversion must not mutate persisted account balances.
- The projection year's `HouseholdSocialSecurityResult` is the authoritative
  gross Social Security input for guaranteed income, Roth bracket-fill tax
  calculations, and final annual tax calculations. When that result is
  available, bracket fill must not independently use a legacy Social Security
  calculation.
- Modeled Medicare premiums are annual household cash-flow expenses. The same
  authoritative annual `MedicarePremiumCalculation` total feeds reporting,
  lifetime Medicare metrics, and the established portfolio/RMD cash-funding
  mechanics; it must not be deducted separately from Social Security or ending
  assets.

# Baselines

Baselines are stored on the plan as `ProjectionBaseline` instances. `ProjectionBaselineFactory` creates a `RetirementPlanSnapshot`, and `BaselineProjectionService` rebuilds a plan from that snapshot and runs the same `ProjectionEngine` used for the current plan.

`ProjectionComparisonService` compares a requested year across baseline and current projections, including investable/non-investable assets, net worth, after-tax estate value, effective tax rate, and peak investable assets.

Important caveat: the current `RetirementPlanSnapshot` stores references to existing domain objects rather than making a deep copy. Do not assume it provides immutable historical isolation. Treat any work that changes baseline semantics as an explicit architectural/financial behavior change and test it carefully.

# Testing requirements

- Use JUnit 5 tests under `src/test/java`, mirroring the production package structure.
- Add or update focused domain tests for every financial or projection behavior change.
- Cover boundary ages and years, partial first years, RMD eligibility and prior-year snapshots, withdrawal ordering, tax-bracket boundaries, tax-funding feedback, Roth schedules/stop rules/bracket fill, persistence round trips, and baseline comparisons when applicable.
- Use the existing builders and `TestDataFactory` helpers where appropriate.
- Run focused Maven tests first. Apply the risk-based verification policy below when selecting additional suites.
- Do not consider a task complete if tests fail.

# Autonomy and command execution

Codex is authorized to work autonomously within this repository for normal software-development tasks that are within the scope of the user's requested task.

## Routine commands and actions

Codex should execute routine read-only, inspection, build, and test commands without asking the user for confirmation whenever the execution environment permits it.

This includes, but is not limited to:

- `Get-Content`, `Get-ChildItem`, `Select-String`, `Test-Path`, and `Resolve-Path`
- `rg` and `find`
- `git status`, `git diff`, `git log`, `git show`, `git branch`, `git ls-files`, `git check-ignore`, and `git grep`
- Java, JDK, and Maven version inspection
- Maven compile commands, targeted JUnit tests, and the complete Maven test suite
- IntelliJ bundled Maven commands
- Other non-destructive commands used to inspect the repository, compile the application, or verify behavior

Do not ask the user for permission merely to inspect source files, tests, resources, configuration files, Git status/diffs, or build output.

For requests to inspect, diagnose, review, or plan:

- Inspect all relevant project files and run read-only commands as needed.
- Do not modify files unless implementation or fixing was explicitly requested.

For requests to implement, change, or fix:

- Make in-scope local project changes without requesting approval for each file.
- Compile and run relevant non-destructive tests automatically.
- Fix ordinary in-scope compilation errors caused by the requested change.
- Inspect git diff and git status as needed.

## Implementation autonomy

Once the user has authorized a specific implementation task, Codex may autonomously:

- Inspect all files relevant to that task.
- Modify files necessary to implement that task.
- Add or modify focused tests.
- Run focused tests, applicable compatibility comparisons and any required bounded regression.
- Fix compilation errors directly caused by the requested implementation.
- Fix test failures directly caused by the requested implementation when the fix is clearly within the approved behavior.
- Make small supporting changes necessary to complete the requested task.
- Repeat the inspect/edit/compile/test cycle without requesting approval at each step.

Do not interrupt the user for routine intermediate approvals when the work remains within the scope of the task they already approved.

## IntelliJ bundled Maven

The project may use IntelliJ IDEA's bundled Maven when `mvn` is not available on PATH.

The known Maven executable is:

```text
C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.2\plugins\maven\lib\maven3\bin\mvn.cmd
```

Codex is authorized to use this executable for Maven inspection, compilation, targeted tests, and full test-suite execution without requesting additional user approval whenever the execution environment permits it.

## Actions that still require explicit user authorization

Stop and request approval before:

- materially changing financial calculation semantics
- performing a significant architectural refactor
- changing dependencies, Java version, or build configuration
- deleting significant files
- committing, resetting, reverting, rebasing, or otherwise changing Git history
- accessing or modifying files outside the project workspace
- expanding the task beyond the requested scope

Do not perform the following unless the user explicitly authorizes them:

- `git commit`
- `git push`
- `git reset --hard`
- `git clean`
- Force Git operations or rewriting Git history
- Deleting project files unless deletion is explicitly part of the requested task
- Modifying files outside this repository
- Installing or uninstalling system software
- Changing operating-system configuration
- Transmitting or exposing personal financial information
- Making broad architectural changes outside the requested task
- Intentionally changing financial-model behavior outside the requested task

## Financial-model safeguard

Codex may autonomously inspect financial calculations, identify defects, add tests, and implement financial behavior that the user has explicitly approved.

If fixing an approved task reveals that an additional financial rule must be changed outside the approved scope, stop before making that additional financial-model change and report:

1. The issue discovered.
2. Why the additional change appears necessary.
3. The financial behavior that would change.
4. The recommended implementation.

Ordinary compilation fixes, plumbing changes, parameter propagation, and test updates that do not independently change financial semantics do not require additional approval.

Never change financial behavior solely to make a test pass.

## Mandatory financial scope management

For each financial implementation phase, record the applicable scenarios, evidence and gaps before claiming completion. Evaluate every dimension below and explain any inapplicable case.

- Single and married households, both directions of spousal death, and primary, spouse and applicable joint ownership.
- Every applicable supported account product, ordinary and survivor RMDs, Roth conversions, Traditional Owner and Beneficiary succession, and Roth succession.
- Ordinary pensions, survivor pension benefits, existing conditional income, and Brokerage and cash funding.
- Applicable Basic and Advanced execution routes, state-tax treatments and NIIT configurations.
- Analyzer compatibility, persistence, reporting and historical replay.

For each material exclusion, document the reason, affected user scenarios, whether the functionality previously worked, architectural dependencies, planned restoration phase, and implications for completion and certification. Identify unknown history explicitly. Obtain explicit owner approval before materially narrowing scope.

Incremental delivery is permitted. Distinguish an implementation checkpoint, bounded certification of named scenarios, and full feature completion. A single-person implementation cannot be presented as complete household functionality without explicit owner approval. Never introduce permanent admission restrictions for development or testing convenience.

## Completion behavior

For an authorized implementation task, Codex should normally continue until:

1. The requested implementation is complete.
2. Relevant focused tests pass.
3. The additional verification required by the risk-based policy passes.
4. The results and files changed have been reported.

Do not commit changes unless the user separately requests a commit.

# Development workflow

- Make one logical change at a time.
- Do not refactor unrelated code while implementing a requested feature.
- Preserve existing behavior unless the requested change explicitly requires otherwise.
- Before making significant architectural changes, explain the proposed approach.
- Inspect the relevant domain code and tests before changing calculation behavior.
- After implementation, follow the incremental testing and risk-based verification policies below.
- Report exactly which files were changed and which tests were run.
- Do not consider a task complete if tests fail.
- If Maven is unavailable in the environment, report that clearly; do not claim Maven tests were run.

# Social Security projection architecture

The advanced monthly `SocialSecurityStrategyCalculator` is the authoritative
benefit engine for both the read-only Social Security Strategy Analyzer and
normal two-person, modern-cohort retirement projections. `ProjectionEngine`
uses `SocialSecurityProjectionIncomeProvider` to translate configured plan
elections once per projection run and index annual results for cash flow,
taxes, and reporting. Projection does not run claiming optimization or
mortality weighting. Its year-only death scenario maps death to January 1 of
the configured year, and its persisted survivor claiming age maps to the
survivor's exact birthday. Unsupported legacy plan shapes remain on an
explicit compatibility fallback pending broader single-person/legacy-cohort
support.

The headless Integrated Social Security Strategy Evaluator is distinct from
the Social Security-only analyzer. The analyzer uses mortality-weighted Social
Security values and does not invoke `ProjectionEngine`. Integrated evaluation
deep-copies the complete `RetirementPlan` and supplies one immutable,
projection-run-only strategy override containing exact independent retirement
and survivor dates. `ProjectionEngine.project(plan)` continues to use persisted
retirement elections and the persisted survivor policy; only the explicit
context overload uses the override. Integrated evaluation runs one
deterministic full-plan projection and does not search or rank strategies.

`IntegratedSocialSecurityStrategyComparisonService` consumes a small ordered
set of complete analyzer strategies. It evaluates the persisted current plan
once as a baseline, removes only exact duplicate strategy inputs, and then
performs independent sequential integrated evaluations in caller order.
Candidate-minus-baseline differences are reported without selecting an
integrated winner or objective. Candidate failures are retained structurally
without discarding successful evaluations. The service does not run claiming
searches, mortality-weighted full-plan projections, or JavaFX behavior.

The read-only JavaFX Social Security Strategy Analyzer presents two modes.
`Social Security Only` retains the mortality-weighted claiming analysis and
ranks complete strategies by expected Social Security present value.
`Integrated Retirement Plan` takes a small analyzer-ordered top-N set and runs
the headless comparison service on one background task. It displays the
persisted current-plan baseline and deterministic future-dollar full-plan
outcomes without choosing an integrated objective, applying a strategy, or
persisting analysis results. Analyzer mortality adjustments and discounting
affect SS-only strategy generation and expected-value columns, not the
deterministic full-plan projection metrics.

The headless `IntegratedRetirementClaimingGridCalculator` is separate from
both the mortality-weighted Social Security claiming grid and the top-N
integrated comparison. It evaluates every requested primary/spouse whole-year
retirement age pair (standard range 62 through 70, producing 81 cells) through
the deterministic full `RetirementPlan`. It calculates the persisted current
strategy baseline once and holds a single explicit survivor policy fixed across
all cells: the persisted shared survivor claiming age is converted to each
person's exact birthday at that age. The grid preserves row-major age order,
retains complete projections and candidate-minus-baseline metrics, continues
after structured cell failures, and does not select an integrated objective or
run mortality-weighted full-plan analysis.

The headless complete deterministic integrated Social Security search expands
both retirement and survivor elections without using Social Security-only rank
as a filter. Its standard universe is whole-year retirement ages 62 through 70
for both people crossed with both authoritative survivor candidate lists. Every
strategy is evaluated through an isolated deterministic full-plan projection.
All strategies retain compact integrated metrics and candidate-minus-baseline
differences; only the configured top detail count (default 20) retains complete
projections. `AFTER_TAX_ESTATE` supplies a named deterministic metric ranking
with exact ties and generation-order tie stability. This ranking is not a
recommendation and does not introduce mortality-weighted full-plan analysis.

The JavaFX `Integrated Retirement Plan` mode exposes that backend through two
read-only sub-tabs. `Quick Comparison` preserves the small analyzer-ordered
top-N comparison. `Exhaustive Search` evaluates the full tested complete
strategy universe independently of Social Security-only rank and presents a
deterministic After-Tax Estate Ranking, current-plan position/gap, and grouped
financially identical display rows. Grouping is presentation-only; the search
still evaluates and retains a compact result for every strategy, with bounded
full-projection retention.

Long-running Social Security work reports real computation progress through
neutral `domain.analysis` callbacks rather than JavaFX properties in financial
calculators. Social Security-only analysis reports Stage 1 retirement-grid
cells and Stage 2 complete survivor strategies. Quick Comparison reports its
baseline and unique candidates. Exhaustive Search reports its baseline and
every generated strategy. JavaFX adapts those counts to a phase, percent,
completed/total text, progress bar, and activity indicator. Exhaustive
cancellation is cooperative at strategy boundaries, publishes no partial
ranking, and preserves the previous successful UI result. These analysis paths
do not mutate or persist the active plan.

The analyzer's Integrated Retirement Plan tab separates Deterministic (Quick
Comparison and Deterministic Exhaustive Search) from Longevity-Weighted.
Weighted UI requests capture an isolated plan and immutable analyzer assumptions
before admission-controlled work, enumerate the complete claiming universe,
and use the existing weighted comparison service through Stage 5E Mode.WEIGHTED.
The weighted UI freezes an optional explicit Current Strategy baseline. Retirement
ages and dates come from each owner's Social Security record. PRIMARY_DIES supplies
only the spouse survivor age; SPOUSE_DIES supplies only the primary survivor age;
BOTH_SURVIVE supplies neither, including when a dormant age is stored. Missing
opposite-death survivor ages and overrides are dialog-session inputs, never plan
writes or candidate-universe constraints. Missing/invalid baseline inputs omit only
the comparison. Baseline edits invalidate WEIGHTED_SETTINGS alone; result-time
elections and sources remain frozen. A different plan resets these inputs.
Expected PV After-Tax Estate means after-tax investable estate at
second death in valuation-date dollars; it excludes non-investable assets.
Weighted tables preserve original occurrence identities and backend competition
ranks. Cross-analysis joins require compatible source revisions and complete
elections. UI formatting stays on FX. The weighted UI retains compact aggregates;
any future scenario-detail loading must remain bounded and reuse Stage 5E admission.

Longevity-weighted mortality runs use ProjectionEvaluationContext.withExactEndingYear
to end exactly at second-death year minus one (January 1 death / prior December 31
estate). An opening-date second death uses opening estate with consistency validation
and zero ProjectionEngine calls. Failures only after the required snapshot do not
invalidate weighted outcomes; failures through the snapshot still do. CONFIGURED and
existing extension-only withEndingYear behavior remain unchanged, as does the persisted
plan horizon. Financial continuation groups all supported non-opening positive scenarios,
proves finite Social Security prefix coverage, and falls back independently when a
carrier fails or coverage is unavailable. Strategy equivalence remains conservative;
do not assume one representative per retirement-age pair. Preserve original scenario
probabilities and aggregation order, and count actual engine calls rather than scenarios.

The analyzer's shared Analysis Inputs and Plan Assumptions section displays
current inputs through immutable presentation rows; completed result details
continue to use frozen result-time metadata. Mortality conditioning and PV
valuation are independent session-level dates, initialized from the old shared
default. SS remaining-benefit analysis starts at conditioning, not valuation;
financial projections retain the plan start. Either date invalidates SS, Quick
and Weighted, but not Deterministic Exhaustive. Configured end/length are
reference-only for weighted scenarios; preserve Stage 5G exact second-death
endings and SS precise-PV ranking. Non-table expandable sections use natural
content height in the outer analyzer scroller; ranking tables remain bounded.

## Mandatory Reuse-First Financial Architecture Policy

Before implementing any new financial calculation, account type,
tax rule, inheritance behavior, or projection feature:

1. Audit the existing repository for equivalent functionality.
2. Trace the relevant production execution paths.
3. Review existing tests, numerical oracles, historical contracts,
   and prior phase reports.
4. Classify functionality as:
    - Already implemented and reusable
    - Implemented but requiring extension
    - Genuinely missing
5. Reuse canonical financial calculations wherever possible.
6. Do not introduce competing financial algorithms or duplicate
   tax, RMD, conversion, inheritance, or funding logic.
7. Justify any new financial calculation or service in the phase report.
8. Preserve all previously certified financial behavior and
   historical replay contracts.
9. If equivalent implementations conflict, stop and report the
   architectural discrepancy before changing financial behavior.

The objective is one coherent financial execution architecture,
not separate implementations for individual account families,
states, tax modes, or analysis features.

Every new retained financial event, receipt treatment or historical schema must be tested through production Save, Save As, Close/Open, historical replay and both Swap directions. In-memory round-trip tests alone are insufficient.

Any new federal-only historical schema must be certified through the actual Results-screen View PDF and Save PDF workflows, not merely through direct PDF exporter tests.


### Financial Account Withdrawal Accessibility

Aledrix uses an Owner-Accessible Account Assumption.

- All supported financial accounts are assumed available for
  ordinary withdrawals by their authorized modeled owner,
  regardless of age, employment status, or employer-plan
  distribution restrictions.
- Do not introduce age-based or employer-plan access gates
  into ordinary spending, healthcare, Medicare, or tax funding.
- Preserve account-specific federal and state income-tax
  treatment, RMD obligations, Roth conversion eligibility,
  rollover rules, and spousal inheritance authority.
- Ordinary withdrawal accessibility does not establish
  eligibility for Roth conversions or retirement rollovers.
- Early-distribution penalties and actual plan-access
  restrictions are outside the modeled scope and must be
  disclosed as limitations.
- Do not treat the unrestricted-access assumption as
  evidence that an actual account is legally withdrawable
  or that distributions are penalty-free.
- Changes affecting financial semantics require targeted
  regression tests and modeling-policy documentation.



GIT OPERATIONS POLICY

Codex is authorized to perform ordinary Git
operations without requesting separate user
approval for each command when the current
task explicitly includes a Git checkpoint.

Authorized operations include:

- git status
- git diff
- git add (explicit approved paths only)
- git commit
- git tag -a
- git push origin main
- git push origin <approved-tag>

Before committing:

1. Verify the exact intended file scope.
2. Confirm required tests passed.
3. Exclude unrelated user modifications.
4. Verify the staged changes.
5. Confirm no unexpected repository state.

Codex must never perform:

- Force pushes.
- Destructive resets.
- Unrequested branch deletion.
- Existing tag replacement.
- Discarding unrelated user changes.

Stop if verification fails, remote history
diverges, or the task does not authorize
creating a checkpoint.

A task that explicitly prohibits commits
or pushes still overrides this permission.

After completing a checkpoint, report
the commit SHA, tag and remote verification.


## State Taxation Decoupling and Federal Retirement Calculation Independence

Select financial capabilities from household, ownership, account, income and policy facts. Resolve state tax, state qualification and rule provenance through state policies, adapters and existing capability interfaces. Do not add named jurisdiction conditions to ProjectionEngine or shared federal retirement, RMD, succession, conversion, income or funding workers.

For equivalent federal facts and reference balances, preserve federal ownership, eligibility, succession, conversion authority and statutory RMD methodology across residences. State liability can change funding, conversion capacity, balances and later distributions. Retain combined settlement and final repricing.

A historical reference jurisdiction supplies comparison evidence. Do not turn its name into a production prerequisite. Within each authorized scope, remove artificial coupling where evidence permits, verify equivalent profiles across the applicable capability and preserve each jurisdiction's qualifications, calculated result and history. Preserve the controlled Arkansas exception. This invariant grants no additional admissions, global removal of legacy safeguards or unrelated refactoring.

## Arkansas execution roadmap

**STATE-RESTORE-3A — Arkansas Execution Architecture Review.** Preserve controlled Arkansas execution pending an owner decision. Before further Arkansas implementation or NIIT integration, identify the specific provisions and numerical failures that prompted separate execution. Check equivalent federal, estimator and other detailed calculations. Distinguish mathematical requirements from historical isolation and stricter certification requirements. Compare enhancing the shared solver, generalizing Arkansas components and choosing standard or controlled strategies by mathematical requirements. Evaluate duplication, maintenance, regression exposure and Monte Carlo performance. Present evidence, alternatives and a recommendation for owner approval.

**STATE-RESTORE-3B — Arkansas implementation using the subsequently approved architecture.** Begin only after that decision and implementation authorization. Preserve existing safeguards, proof and reconciliation until then. Group C-A changes the roadmap only.

## Mandatory Cross-Configuration Financial Capability Independence

General financial capabilities must be independent of residence and state taxation method. This applies to remaining restoration, analyzers and future financial enhancements. For equivalent household, ownership, product, income, election and policy facts, T05 (Detailed, NIIT Off) may expand only when both T01 (Off) and T03 (Estimator) support the same financial capability. T06 (Detailed, NIIT On) requires equivalent T02 and T04 support with NIIT On.

If an artificial federal or estimator restriction blocks a prerequisite, identify its cause and propose a targeted shared repair before enabling detailed calculations. Obtain owner approval and restore the shared capability first or together across affected configurations. Never disable certified functionality to establish consistency. Preserve genuine state taxation, qualification, deduction and NIIT safeguards.

STATE-RESTORE-4 must verify cross-configuration consistency for both sets of three configurations. Compare equivalent inputs, document legitimate differences in tax, funding and resulting balances, and account for every capability gap and previously certified success. This policy grants no new admissions.

## Financial Calculation and Licensing Separation

This approved target governs new work. Legacy execution still depends on modes. Decoupling and support for all six state-tax and NIIT combinations remain incomplete. Implementation requires separate owner authorization.

Basic and Advanced are reserved for future product licensing and presentation-layer feature availability. They must not determine live financial calculation behavior.

The projection engine, tax calculators, financial admission policies, conditional income, pensions, account processing, succession logic, RMD calculations, Roth conversions, funding logic and analyzers shall operate using explicit financial inputs and calculation policies.

State income tax treatment shall be represented independently as:

- OFF
- ESTIMATOR
- INDIVIDUAL_STATE

Federal Net Investment Income Tax shall be represented independently as:

- OFF
- ON

Financial calculation logic shall not inspect product edition, license level or UI feature availability.

Licensing is entirely deferred. It may operate only at the UI glass level, where individual controls and menu options may remain visible but disabled. Licensing shall not silently change saved financial configurations, financial calculation semantics or historical projection results.

All applicable financial configuration options shall remain available during the current development and restoration effort.

Preserve existing financial safeguards, saved plan compatibility, persisted identifiers, historical calculation authorities, accepted projection evidence and replay semantics. Reuse canonical calculations wherever practical. After migration, confine legacy financial mode references to compatibility and history.

Do not introduce licensing infrastructure as part of the financial calculation decoupling initiative.

Treat single and married households as first-class requirements. Obtain explicit owner approval before materially narrowing scope.

## Mandatory Risk-Based Testing and Regression Verification Policy

### 1. Governing principle

Aledrix development shall use a risk-based testing strategy proportional to the actual implementation changes, affected financial capabilities, architectural dependencies and regression risk.

Testing must provide sufficient confidence in financial correctness, historical integrity and previously certified functionality without unnecessarily repeating expensive regression suites.

Do not automatically execute the complete regression suite for every incremental implementation phase, architectural audit, documentation change or Git checkpoint.

The objective is efficient development with appropriate financial verification, not reduced financial correctness standards.

### 2. Testing requirements by change category

| Change category | Required verification |
|---|---|
| Documentation-only changes | Documentation consistency and Git diff verification |
| Read-only architectural audits | Targeted diagnostic tests only when necessary |
| Isolated architectural additions with no active production callers | New focused tests and relevant existing tests |
| Financial policy or capability resolution | Focused tests and applicable compatibility characterization |
| Behavior-preserving financial routing refactoring | Focused financial tests and permanent financial compatibility regression |
| Financial admission changes | Focused admission, financial eligibility and compatibility regression |
| Financial formula changes | Focused numerical tests, compatibility regression and full bounded regression |
| Persistence schema or historical authority changes | Focused persistence, historical replay and full bounded regression |
| User interface changes without financial behavior changes | Focused UI, controller and applicable integration tests |
| Major financial integration milestones | Full bounded regression and applicable compatibility verification |
| Formal major-phase financial certification | Full bounded regression and applicable native desktop acceptance |
| Git checkpoint following successful verification | Reuse valid existing test evidence when the tested implementation remains unchanged |

These requirements represent minimum expectations. Additional testing may be necessary based on demonstrated regression risk.

### 3. Permanent financial compatibility regression infrastructure

Reuse the permanent financial compatibility characterization infrastructure established during TAX-CONFIG-B1.

This includes:

- CompatibilityFixtures.
- TaxCompatibilityTest.
- CompatibilityLedger.
- TaxPolicyResolutionTest.
- The permanent compatibility scenario register.
- Protected financial and policy fingerprints.
- Existing authoritative numerical regression fixtures.

The initial certified compatibility population contains 3,063 distinct financial scenarios and 3,095 attempts, including aliases.

This population is expected to evolve through separately authorized financial restoration and enhancement phases.

Use this infrastructure when changes could affect:

- Financial calculation routing.
- Financial policy interpretation.
- Financial capability selection.
- Financial admission.
- Federal taxation.
- State taxation.
- NIIT.
- Household succession.
- Account ownership.
- RMDs.
- Roth conversions.
- Pensions.
- Conditional income.
- Spending withdrawals.
- Tax funding.
- Historical calculation authority selection.

The compatibility harness is an efficient financial behavior regression mechanism. It does not replace authoritative numerical correctness tests or every specialized regression suite.

Do not routinely execute the full bounded regression suite in addition to the compatibility harness unless the actual implementation risk justifies it.

### 4. Incremental implementation phases

For incremental implementation slices within a larger development initiative:

1. Identify the actual source changes and affected dependencies.
2. Select focused automated tests appropriate to those changes.
3. Run the permanent compatibility harness when financial behavior or financial policy interpretation could be affected.
4. Verify relevant numerical regression anchors.
5. Verify existing historical evidence where applicable.
6. Record actual test results and outstanding limitations.

Do not require complete bounded regression testing at every intermediate implementation slice when the larger initiative includes a consolidated certification milestone.

Reserve full bounded regression testing for appropriate integration boundaries unless a specific intermediate change presents sufficient financial, historical or architectural risk.

For example, a multi-slice architectural refactoring may use focused tests and the permanent compatibility harness at intermediate slices, followed by the full bounded regression suite at consolidated certification.

### 5. Reuse of existing verification evidence

Previously completed successful test evidence may be reused when:

- The tested implementation remains unchanged.
- The relevant source and test files match the tested versions.
- Applicable financial rule resources remain unchanged.
- Relevant dependencies and build configuration remain unchanged.
- Test commands, selectors and results are documented.
- The evidence covers the proposed certification scope.
- No intervening change invalidates the evidence.

Verify source identity using applicable Git references, file hashes, change inventories or equivalent reproducible evidence.

Elapsed time alone does not invalidate successful test evidence.

Do not rerun tests solely because:

- A new Codex session was started.
- A Git checkpoint is requested.
- A commit has not yet been created.
- An annotated tag is being created.
- GitHub synchronization is being performed.
- A certification closure section is being added to a report.
- An immediately preceding implementation phase already performed the required verification against unchanged source.

If successful verification evidence is unavailable, incomplete, unverifiable or invalidated by subsequent changes, execute the necessary tests.

Never describe reused verification evidence as a newly executed test run.

### 6. Git checkpoint verification

A Git checkpoint is primarily a repository integrity and publication operation.

When the owner has accepted an implementation and its applicable automated or manual verification, do not automatically repeat those tests during the checkpoint.

Instead:

- Verify that the staged implementation matches the previously tested implementation.
- Verify the documented test results.
- Verify applicable protected financial fingerprints.
- Verify the exact staging inventory.
- Run Git whitespace and diff checks.
- Preserve unrelated owner files.
- Verify existing certification references.
- Create the authorized commit and tag.
- Verify local and remote references after publication.

If the checkpoint introduces only documentation changes, those changes do not ordinarily invalidate existing financial verification evidence.

If production source, test expectations, financial rules, dependencies or relevant configuration changed after testing, determine which verification must be repeated.

### 7. Full bounded regression requirements

Execute the complete applicable bounded regression suite when justified by:

- Major financial architecture integration.
- Changes to financial formulas.
- Material changes to shared financial calculation services.
- Persistence schema changes.
- Historical calculation authority changes.
- Material changes to historical replay.
- Significant cross-component integration.
- Broad changes with uncertain dependency impact.
- Consolidated major-phase certification.
- Unexplained focused regression failures.
- Unexplained financial compatibility differences.
- Explicit owner direction.

A full regression requirement already satisfied against the exact implementation being certified does not need to be repeated solely for Git publication.

Do not reduce, weaken or silently redefine the established bounded regression selector.

Existing approved skips and documented inherited failures must remain explicitly accounted for.

### 8. Native Windows desktop acceptance

Require owner-operated native Windows desktop acceptance when changes materially affect:

- User workflows.
- Desktop navigation.
- Financial configuration editing.
- Live calculation initiation.
- Results publication.
- Save/Open behavior.
- Current and Baseline handling.
- History Swap.
- Analyzer execution.
- Financial reporting.
- Other user-visible functionality.

Native desktop acceptance is not ordinarily required for isolated internal architectural additions that have no active production callers and do not alter user-visible behavior.

Use consolidated native desktop acceptance at appropriate integration milestones rather than repeating identical walkthroughs for every internal implementation slice.

### 9. Mandatory testing justification

Before executing a complete bounded regression suite, explain:

- Why the full suite is necessary for the current changes.
- Which risks are not adequately covered by focused tests and the compatibility harness.
- Whether equivalent verification has already been performed against unchanged implementation.
- Whether a later consolidated certification milestone would provide sufficient coverage.

Do not execute thousands of redundant tests merely because a previous implementation prompt required them.

When an earlier phase prompt conflicts with this policy by requiring unnecessary repeated testing, identify the conflict and propose an appropriately scoped verification strategy.

Do not silently omit an explicitly authorized mandatory certification requirement.

### 10. Financial correctness and historical integrity

Testing efficiency must never be achieved by:

- Weakening financial assertions.
- Changing expected results to accommodate unexplained differences.
- Removing previously certified tests.
- Introducing unexplained skips.
- Reducing required household coverage.
- Ignoring either direction of spousal death.
- Ignoring applicable inheritance elections.
- Omitting supported account products without authorization.
- Suppressing execution errors.
- Reclassifying execution errors as ordinary unsupported configurations.
- Regenerating protected financial fingerprints without explaining differences.
- Ignoring historical evidence differences.
- Declaring unverified functionality certified.

Any unexplained financial, ownership, admission, funding, historical or persistence difference remains a stop condition.

### 11. Verification reporting

Every implementation or certification report shall identify:

- Tests newly executed.
- Previously successful test evidence reused.
- Test populations and actual results.
- Applicable compatibility scenario counts.
- Financial and historical fingerprint comparisons.
- Known inherited failures and approved skips.
- Verification not performed and the reason.
- Remaining regression risks.
- Whether full bounded regression was necessary.
- The next planned consolidated verification milestone.

Distinguish newly measured results from previously established evidence.

Do not double-count overlapping test populations or repeated executions as additional unique financial scenarios.

### 12. Owner approval and scope management

Material reductions in required verification coverage require explicit owner approval.

Selecting focused tests instead of repeatedly executing an unchanged full regression suite does not constitute financial scope narrowing when the applicable risks are adequately covered and consolidated verification remains planned.

The Mandatory Financial Scope Management and Mandatory Reuse-First Financial Architecture policies remain fully applicable.

This policy governs future architectural audits, incremental implementation phases, financial restoration phases, certification checkpoints and GitHub synchronization activities.


## Pre-Production Historical Compatibility Policy

### 1. Product status

Aledrix Retirement Planning is currently a pre-production application.

Backward compatibility with saved plans, historical projections, saved analyzer results and persistence formats generated by earlier development releases is not a mandatory product requirement.

The owner accepts recreating development plans, projections and analysis results when doing so materially simplifies implementation or reduces architectural complexity.

Do not assume that backward compatibility with every previously implemented persistence format or projection authority must be maintained indefinitely.

### 2. Mandatory financial preservation

Relaxing historical compatibility requirements does not relax financial correctness requirements.

The following remain mandatory:

- Preservation of certified financial calculations.
- Preservation of existing supported financial capabilities.
- Preservation of genuine financial eligibility and admission safeguards.
- Preservation of certified federal and state-tax calculation behavior.
- Preservation of account ownership, succession, RMD, Roth conversion, spending and tax-funding semantics.
- Preservation of meaningful financial regression assertions and independently established financial oracles.
- Preservation of accurate financial reporting and modeling disclosures.

Distinguish changes to historical representation from changes to actual financial behavior.

No financial regression oracle may be regenerated merely to accommodate a representation change.

### 3. Current-version application functionality

The following current-version capabilities must remain functional and reliable:

- Save, Save As, Close and Open.
- Projection persistence and restoration.
- Current and Baseline projection management.
- Swap Current and Baseline.
- Deterministic projection replay.
- Financial evidence integrity and validation.
- Results Summary, Yearly Details and Account Projection Ledger.
- PDF reporting and export.
- Analyzer result persistence, association and reproducibility for supported analyzer capabilities.
- Cancellation and stale-result protection.

Historical compatibility retirement must not be confused with removal of current-version application functionality.

### 4. Historical authority and persistence architecture

Reuse existing projection authorities, financial workers, serialization mechanisms and replay infrastructure whenever they can truthfully and safely represent the required financial behavior.

Do not introduce a new projection authority, annual financial schema, saved-plan schema, migration mechanism or parallel execution path solely to preserve compatibility with obsolete development releases.

A new version or evidence contract is appropriate when existing contracts cannot truthfully represent newly supported financial behavior or preserve current-version evidence integrity.

A materially different serialized meaning requires a distinct version identifier.

Do not remove existing historical readers, writers or authorities merely because backward compatibility is optional. Retain them when their continued use is less expensive or less risky than their removal.

Historical infrastructure simplification or retirement requires a demonstrated benefit and explicit owner authorization.

### 5. Regression testing requirements

Preserve substantive financial regression coverage regardless of the historical formats used by existing tests.

When historical compatibility creates an implementation obstacle:

- Determine whether the affected tests protect financial correctness, current-version integrity or exclusively obsolete backward compatibility.
- Preserve substantive financial assertions and genuine safeguards.
- Prefer adapting test infrastructure over discarding valuable financial tests.
- Identify representation-specific assertions separately from financial assertions.
- Obtain owner approval before retiring historical compatibility tests or changing certified regression expectations.

Do not delete, disable, skip or weaken tests merely to accommodate implementation changes.

Do not treat a passing test suite obtained by weakening financial assertions as evidence of successful implementation.

### 6. Implementation efficiency

Prioritize restoration and expansion of supported financial capabilities over maintenance of obsolete development-release compatibility.

When multiple implementation approaches are available, prefer the approach that:

- Reuses the existing financial calculation architecture.
- Preserves completed and certified financial work.
- Minimizes unnecessary architectural complexity.
- Avoids duplicate financial workers and parallel execution paths.
- Preserves meaningful regression coverage.
- Maintains current-version application functionality.
- Minimizes unnecessary migration and backward-compatibility work.

Do not initiate a broad historical infrastructure redesign solely because backward compatibility is no longer mandatory.

Use bounded, incremental implementation whenever practical.

### 7. Independent financial configuration

This policy does not change the approved independent financial configuration architecture.

All six combinations of state-tax method and federal NIIT remain in scope:

- State OFF / NIIT OFF.
- State OFF / NIIT ON.
- State ESTIMATOR / NIIT OFF.
- State ESTIMATOR / NIIT ON.
- State INDIVIDUAL_STATE / NIIT OFF.
- State INDIVIDUAL_STATE / NIIT ON.

Basic and Advanced remain reserved for future product licensing and presentation-layer availability. They must not determine live independent financial calculation behavior.

### 8. Owner authorization boundaries

This policy supersedes earlier requirements that treated backward compatibility with obsolete development-release plans, projections and analyzer results as mandatory.

It does not independently authorize:

- Changes to certified financial calculations.
- Changes to financial modeling policies.
- Removal of genuine financial safeguards.
- Unapproved financial admission transitions.
- Retirement of existing projection authorities.
- Changes to certified financial regression expectations.
- Broad architectural redesign.
- Removal of current-version application functionality.

When historical compatibility is the primary obstacle to implementing a financial capability, identify the obstacle and recommend the smallest practical solution consistent with this policy.

Obtain owner authorization before making material destructive, financial policy or architectural changes.

### 9. Future production compatibility

This policy applies during the pre-production development period.

Before Aledrix enters active production, establish a formal production compatibility, persistence versioning, migration and data-retention policy appropriate for customer-owned financial plans and projection history.


## Incremental Testing and Verification Efficiency

- Prefer focused automated tests covering changed functionality and affected dependencies.
- Reuse certified evidence when relevant implementation, inputs, rules and dependencies remain unchanged.
- Run permanent compatibility comparisons when financial behavior, admission, shared funding or calculation logic materially changes.
- Reserve complete bounded regression for consolidated certification milestones or material shared-engine changes that invalidate prior evidence.
- For incremental estimator restoration, defer the complete 7,000+ bounded suite to consolidated estimator certification unless a material shared-engine change invalidates prior evidence.
- Limit native Windows acceptance to new or materially changed user workflows.
- Do not repeat successful tests solely for documentation, Git checkpointing or certification.
- Avoid redundant audits, overlapping test executions and repeated generation of existing evidence.
- Never delete, disable, weaken or regenerate protected financial assertions merely to reduce testing effort.
- Document reused evidence, verification coverage and remaining risks.
- Escalate to broader testing when targeted verification reveals unexplained differences or cross-feature risks.

The objective is efficient, risk-based verification without compromising financial correctness or previously certified functionality.
