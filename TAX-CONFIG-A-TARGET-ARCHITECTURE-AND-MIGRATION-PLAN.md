# TAX-CONFIG-A target architecture and migration plan

14 December 2026 · Recommendation for owner review · No implementation or change to modeling policy

Read with the [source audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), [dependency inventory](TAX-CONFIG-A-MODE-DEPENDENCY-INVENTORY.csv), [governing instructions](AGENTS.md), [roadmap](docs/Roadmap.md) and [existing financial assumptions](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md). The owner has approved the separation principle and six intended combinations. The design, migrations, release gates and phase boundaries below remain proposals.

## Recommended decision

**Use Alternative A as the destination and C as the migration technique.** Retain the existing two-choice value. Put the decision about how a specific household can execute in one shared place. Keep legacy import and historical decoding separate. Begin with a read-only resolution exercise that cannot change a projection, plan, UI or historical byte.

| Alternative | Affected areas and effort | Financial, history and storage risk | Integration, tests and maintenance |
| --- | --- | --- | --- |
| A. Consolidate independent policy | About seven groups across plan, settings, controller/UI, admission, engine/pricing, capture and analysis. Medium–large. | High financial risk if V4 replaces V9. Medium historical with pinned readers. Low–medium storage with existing tokens. | Reuse options in desktop and analyzers. Route states and NIIT separately. Require all six, detailed and estimate, legacy parity and replay tests. Removes competing live selectors and supports later restoration. |
| B. New consolidated financial policy | Same groups plus new value, conversions and possibly codecs. Large. | High migration, digest and comparison risk if persisted alongside existing truth. Equivalent financial proof burden. | Could isolate V1 restrictions if inseparable. All analyzer, state and NIIT consumers still change. Extra mapping tests and long-term ambiguity unless the old live mechanism retires. Prefer a transient execution binding if that is the only gap. |
| C. Replace predicates incrementally | Start with resolver and characterization tests. Progress through the same groups as A. Small initial increment, medium–large overall. | Low initial risk. Mixed implicit and explicit pricing becomes high risk if partial cutover escapes. Old readers can remain unchanged. | Compare selected paths in parallel before switching. Migrate state, NIIT and analyzer callers behind parity gates. Easy to review and bisect. Without one canonical end state it leaves dispersed checks. |
| D. Rebuild orchestration and settlement | All above plus annual processing, solver and reporting families. Very large. | Highest risk to rounding, ordering, annual receipts, old authority execution and persistence. | Would require comprehensive state, NIIT, analyzer, numerical and historical recertification. Little evidence for replacing reusable arithmetic. Reconsider only if controlled parity work proves incremental integration untenable. |

Counts are approximate subsystem groups, not estimates of classes to rewrite. The inventory includes downstream consumers and preserved history. Most of those need regression coverage even if their source never changes.

## Target contract

```text
New plan defaults -> plan policy + residence + method inputs
Existing live plan -> explicit policy or reviewed legacy interpretation
                                      |
         immutable plan facts + resolved pair + applicable rules
                                      |
         one capability decision for this scenario and evidence
                         /                       \
             actionable refusal             admitted execution
                                                     |
          deterministic Results / integrated SS / MC / comparison
                        same annual engine and source facts
                       /               |                    \
                 state OFF       estimator cover       detailed registry
                                                       or controlled AR
                       \               |                    /
                    same explicit federal NIIT choice in every trial
                                      |
                    accepted annual evidence and report identity

Historical role -> original canonical document + version -> original reader
                -> validated retained projection -> historical reports / Swap
```

1. **Plan truth.** Keep `IndependentPlanTaxPolicy` and `TaxCalculationOptions`. Reuse `StateIncomeTaxMode` and `NiitCalculationMode`. Store the pair with each plan. Residence, reviewed estimate settings, individual state assumptions, filing, household, income definitions and account elections remain independent facts. New plans should need no synthetic mode. Do not call the current `requireSupported` as a universal definition of the six valid choices.
2. **Resolve once per execution.** Prefer an existing immutable input carrier where it can be extended safely. Bind the selected pair, applicable rules and their identities, financial inputs, result provenance, and applicable scenario overrides. Treat legacy provenance as compatibility information. Evaluation returns the applicable existing execution and evidence requirements or a typed refusal with the affected input and reason. Use the same decision for preflight and actual work. Re-evaluate scenario-dependent facts after a mortality or financial override. Keep the chosen tax policies stable.
3. **Preserve financial constraints.** Derive real exposure, ownership, RBD and distribution duties, required elections, conversion eligibility, supported attribution and state coverage from facts. Preserve validation both before work and at domain boundaries without maintaining rival eligibility lists. Always distinguish unsupported treatment, invalid input, insufficient funding, cancellation and execution error. Do not infer user intent from an available calculator.
4. **Shared services.** Reuse projected balances, existing ownership and rollover policies, household and survivor RMDs, schedule and conversion services, pension and conditional evaluators, Social Security provider, withdrawal strategies, federal tax, Medicare and estate calculators identified in the audit. Pass the same NIIT pricing and source qualification through tax-funding, bracket-fill, controlled bounds, trial and final calculations. Keep estimation and individual state services distinct. Preserve state calculators, no-general-tax results, controlled Arkansas limits and distinct funding solvers. Use the same accepted facts for reports.
5. **Evidence.** An existing reader can be reused only if the actual input and executed semantics satisfy its complete contract. An independent mixed portfolio cannot be called V9 by inserting Advanced. Reuse a version when exact, otherwise obtain approval for the smallest additional versioned evidence contract that covers genuinely new facts. Avoid an authority per pair, product or menu option. An unsupported combination stays visible with a precise explanation.
6. **Boundary.** Basic and Advanced are reserved for future presentation and licensing. An eventual UI could disable editing a choice, Conditional Income creation or editing, SS, Monte Carlo or Break-Even actions independently. No entitlement data enters plans, validators, engines, analyzers, replay or reporting. Saved income and policy stay effective. All currently supported actions remain accessible during restoration subject to financial and technical checks. No licensing mechanism, simulation or package allocation is proposed.

### Are two choices enough?

Yes for the intended live tax selection. The same two choices cannot reconstruct all prior execution. Treat these differences explicitly without creating a new edition axis.

| Difference | Kind and required treatment |
| --- | --- |
| State residence, state assumptions, reviewed estimator inputs and Arkansas Regular Tax Only | Existing financial facts or user elections. They change state computation and may require review. Retain them beside the pair and preserve dormant inputs. |
| Strict NIIT versus bounded treatment, recognized sources and exclusions | Internal evidence and historically different admission. A pair alone cannot imply universal source coverage. Preserve current refusals and the R4E bounded disclosure. Owner approval required to extend any excluded source or harmonize paths with different support. No new third NIIT option. |
| Succession, rollover, pension rights, conditional character, conversion version and beneficiary source rules | Existing facts and real eligibility. Missing proof may require future data or clarification. No evidence supports inferring it from an edition. Owner review precedes any new financial assumption. |
| Government vintage, beneficiary factors, annual family and compatibility authorization | Derived or frozen run metadata. Never present an old authority as a user choice. Preserve exactly on replay. |
| Missing-mode provenance, applicable legacy setting and qualification fallback | Compatibility information needed when live resolution is ambiguous. Do not turn it into a new calculation mode. Owner to approve confirmation workflow and whether a migration record must persist. |
| Analyzer horizons, elections, mortality and economic paths | Existing scenario-specific inputs. Bind with the selected tax policy. Preserve benefit-only scope and full-plan distinctions. |

## Plan migration and historical preservation

| Existing input | Candidate live interpretation | Required safeguard |
| --- | --- | --- |
| Explicit Basic, flag OFF | T01 | Preserve federal-only retirement, no modeled NIIT and existing omissions. |
| Explicit Basic, flag enabled | T03 | Require residence-matched accepted estimate inputs and eligibility. Preserve refusal if unready. |
| Explicit Advanced, flag OFF | T02 | Retain applicable strict, V5–8 or bounded V9 behavior. Direct I02 substitution loses admissions. |
| Explicit Advanced, flag enabled | T06 | Preserve ordinary detailed or controlled state routing, including refusals. Direct I06 is Michigan-only. |
| Existing independent record, with or without raw mode | Preserve exact pair and policy version | Keep raw compatibility facts unchanged. Determine support separately. Do not synthesize Basic/Advanced or fallback to legacy when refused. |
| Absent mode, no annuity, flag OFF / enabled | Candidate T01 / T05 respectively | U02 can run detailed while displaying Basic. Keep the omission, special Arkansas checks, source inference and lack of explicit mode receipts until equivalent. |
| Absent mode with annuity, flag OFF / enabled | Candidate T02 / T06 subject to qualification | Guarded NIIT can apply, yet raw Advanced branches are absent. No general equivalence established by U01/U02. Require compatibility tests and review. |
| Absent flag evidence or uncertain origin | Unresolved original intent | Today's legacy setting can describe a fresh run. It cannot prove earlier intent. Present available evidence and require explicit confirmation before adopting a pair. |
| Explicit JSON null, unknown enum, unsupported version or conflicting invalid data | Preserve original rejection and file | Keep malformed distinct from missing. No silent default or repair. |
| Accepted Current or Baseline | Original recorded authority | No live migration on display, opening, save, copy or Swap. |

**Proposed workflow.** Load without stamping. Preserve source absence, independent options, dormant values and both historical roles. Explain the prospective route, actual last accepted configuration if present, and any mismatch. Use an isolated copy for a confirmed fresh calculation. Keep the original legacy route available through a compatibility boundary until equivalence is proved. If there is no faithful equivalent, retain the original and require review. Adopt explicit live inputs only with owner-approved consent and ordinary save semantics. Never turn opening, passive refresh, a settings change or Save As into automatic recalculation.

**Settings.** A global override is easy to change across plans but gives identical files different execution on two machines, complicates cache keys and obscures comparisons. Prefer new-plan defaults for both choices, applied once. During transition capture the effective old preference and revision for an unresolved legacy run. Never let that preference override explicit independent choices, a bound analyzer scenario or a retained role. Changes to defaults should affect future creation only. Preserve legacy settings validation and recovery separately. Owner must choose new-plan defaults and legacy confirmation wording.

**Names and bytes.** Use INDIVIDUAL_STATE as live semantic and display vocabulary. Retain `FIFTY_STATES` in source for now and `50_STATES` as the existing wire value. A Java rename with a stable explicit Jackson mapping might be possible later, but requires searching enum switches, `name()`, value parsing, mapper variants, test fixtures, provenance, string comparisons and fingerprints. Changing the emitted token breaks strict old readers and can change canonical documents and SHA-256 even with an alias on read. The safer option is no rename. Keep V1–9, annual 1–21, role manifests, analysis models and all old discriminator spellings intact. Validate old documents with original rules and ownership receipts before permitting historical reports. No automatic rewrite, renumbering or digest repair.

**Paired work.** Compare executed method, NIIT scope, applicable assumptions and rules on each side. Disclose differences. Keep historical results available independently. Require a deliberate new run for a normalized comparison, using isolated copies, a declared common policy and refreshed evidence for each side. Never overwrite original documents. Bind analyzer fingerprints to every material input, allow only documented scenario overrides and treat caches as incompatible when effective policy changes. Keep benefit-only evaluation free of unrelated full-plan taxes.

## Six-configuration target and current evidence

| ID | State method | NIIT | Current independent capability | Restoration focus |
| --- | --- | --- | --- | --- |
| T01 | OFF | OFF | Federal subset via I01 | Preserve widest household coverage and resolve exposed-source gaps |
| T02 | OFF | ON | Strict I02 subset | Bring forward certified legacy bounded and mixed-account behavior without relaxing evidence |
| T03 | ESTIMATOR | OFF | Narrow I03 subset | Household, income, account and solver integration |
| T04 | ESTIMATOR | ON | Stored, no I04 successes | Explicit NIIT propagation, proof and capture through estimate settlement |
| T05 | INDIVIDUAL_STATE | OFF | I05 Michigan subset | Detailed routing, qualification and replay for applicable states without NIIT |
| T06 | INDIVIDUAL_STATE | ON | I06 Michigan subset | Preserve existing detailed coverage and integrate bounded NIIT where approved |

**Reading the grids.** C means currently supported in the named probe or specific contract. B marks a blocked execution needing restoration review. G is a genuine financial prerequisite, L an intentional modeling limit, O an owner decision or separate authority and U unverified. T is the proposed support goal for applicable valid cases. Each original product and eligible household, income, funding and analysis capability has target T across **all six** columns, subject to G, L and O. Preserve each B during equivalence work. Some first blockers hide a second refusal. Never convert a G or a genuine funding shortfall to a success for matrix coverage.

### Household and financial probes

Each row is the exact suffix of `<route>-MI-<suffix>` in the CALC-COMPAT-A attempt data. T01–T06 show I01–I06 controlled execution. The last column supplies four **legacy** observations in order L01, L03, L02, L04 (analogous to T01, T02, T03, T06). U means the exact probe is missing, even where a broader gate is known. This separates admission from individual financial oracles.

| Michigan probe | T01 | T02 | T03 | T04 | T05 | T06 | Legacy |
| --- | --- | --- | --- | --- | --- | --- | --- |
| single | C | C | C | B | C | C | C C C C |
| couple | C | C | B | B | C | C | C C B C |
| singleRmd | C | C | C | B | C | C | C C C C |
| coupleRmd | C | C | B | B | C | C | C C B C |
| couplePrimaryDiesNoExposure | C | C | B | B | C | C | C C B C |
| coupleSpouseDiesNoExposure | C | C | B | B | C | C | C C B C |
| couplePrimaryDiesRmd | C | B | B | B | B | B | C C B B |
| coupleSpouseDiesRmdPost | C | B | B | B | B | B | C C B B |
| couplePrimaryDiesRmdBen | C | B | B | B | B | B | C C B B |
| coupleSpouseDiesRmdBen | C | B | B | B | B | B | C C B B |
| couplePrimaryDiesOldRmd | B | B | B | B | B | B | B B B B |
| all18Owner | C | B | B | B | B | B | C C B B |
| all18Ben | C | B | B | B | B | B | C C B B |
| singleConvert | C | C | B | B | C | C | C C B C |
| coupleBothConvert | C | C | B | B | C | C | C C B C |
| couplePrimaryDiesRmdConvert | B | B | B | B | B | B | B B B B |
| couplePrimaryDiesRmdConvertSched | C | B | B | B | B | B | C C B B |
| coupleSpouseDiesRmdConvertSchedBen | C | B | B | B | B | B | C C B B |
| singlePension | C | B | C | B | C | B | C B C B |
| singlePensionClass | C | B | C | B | C | B | C B C B |
| coupleSpouseOnlyPension | C | B | B | B | C | B | C B B B |
| coupleBothPension | C | B | B | B | C | B | C B B B |
| couplePrimaryDiesPensionSurv | C | B | B | B | B | B | C B B B |
| coupleSpouseDiesBothPensionSurv | C | B | B | B | B | B | C B B B |
| couplePrimaryDiesNoExposurePensionSurv | C | B | B | B | C | B | C B B B |
| singleSS | C | C | B | B | C | C | C C B C |
| singleCondAge | C | B | B | B | C | B | C B B B |
| singleCondDate | C | B | B | B | C | B | C B B B |
| singleCondLump | C | B | B | B | C | B | C B B B |
| coupleCondToSpouse | C | B | B | B | C | B | C B B B |
| couplePrimaryDiesNoExposureCondDeath | C | B | B | B | C | B | C B B B |
| coupleSpouseDiesNoExposureCondLife | C | C | B | B | C | C | C C B C |
| couplePrimaryDiesCondLife | B | B | B | B | B | B | B B B B |
| coupleSpouseDiesCondDeathLump | B | B | B | B | B | B | B B B B |
| positiveClean | C | C | B | B | B | B | C C B B |
| singleBroker | C | B | B | B | B | B | C C B B |
| singleCash | C | C | C | B | C | C | C C C C |
| singleCashGrow | C | B | C | B | C | B | C C C B |
| singleSurplusGrow | C | B | B | B | C | B | C B B B |
| singleSurplusGrowBroker | C | B | B | B | B | B | C C B B |
| productTaxFund-BROKERAGE-PRIMARY | U | U | U | U | U | U | C B B B |
| productTaxFund-CHECKING-PRIMARY | U | U | U | U | U | U | C B C B |
| successPrimaryDiesRmdOwner-BROKERAGE-JOINT | U | U | U | U | U | U | C C U B |
| successPrimaryDiesRmdOwner-ROTH_IRA-PRIMARY | U | U | U | U | U | U | B B U B |
| successSpouseDiesRmdBen-ROTH_401K-SPOUSE | U | U | U | U | U | U | G G U B |

The RMD death probes include Owner and Ben (Beneficiary) variants. `Sched` changes the conversion request. `NoExposure` avoids exposed retirement succession. The L03 productTaxFund pension refusal coexists with proven Brokerage tax funding in the R4E funded survivor case. The standalone Roth 401(k) spouse probe lacks an eligible receiving Roth IRA on the federal paths. Preserve that requirement. A standalone Roth IRA encountering Traditional prerequisites warrants separate review. A successful mixed Roth transfer cannot settle either question.

### Account products

Suffix `product-<type>-PRIMARY`. Apply the same target to spouse and legally applicable joint ownership, both death directions and surviving ownership. Independently test joint cash and Brokerage. Never treat a mixed holding as proof for every isolated opening. The last two rows are preserved separate opening cases outside the 18-product restoration.

| Product identifier | T01 | T02 | T03 | T04 | T05 | T06 | Legacy |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TRADITIONAL_IRA | C | C | C | B | C | C | C C C C |
| SEP_IRA | C | B | B | B | B | B | C C B B |
| SIMPLE_IRA | U | U | U | U | U | U | C C B B |
| ROLLOVER_IRA | U | U | U | U | U | U | C C B C |
| TRADITIONAL_401K | C | C | B | B | C | C | C C B C |
| TRADITIONAL_403B | U | U | U | U | U | U | C C B C |
| TRADITIONAL_GOVERNMENTAL_457B | U | U | U | U | U | U | C C B B |
| ROTH_IRA | C | C | B | B | C | C | C C B C |
| ROTH_401K | C | C | B | B | C | C | C C B C |
| ROTH_403B | U | U | U | U | U | U | C C B B |
| ROTH_GOVERNMENTAL_457B | U | U | U | U | U | U | C C B B |
| BROKERAGE | C | B | B | B | B | B | C C B B |
| CHECKING | C | C | C | B | C | C | C C C C |
| SAVINGS | U | U | U | U | U | U | C C C C |
| CERTIFICATE_OF_DEPOSIT | U | U | U | U | U | U | C C B C |
| MONEY_MARKET | U | U | U | U | U | U | C C B C |
| TREASURY_BILLS | U | U | U | U | U | U | C C B C |
| TAXABLE_OTHER | U | U | U | U | U | U | C C C C |
| INHERITED_TRADITIONAL_IRA | U | U | U | U | U | U | O O O O |
| INHERITED_ROTH_IRA | U | U | U | U | U | U | O O O O |

### Cross-cutting contracts

| Capability | T01 | T02 | T03 | T04 | T05 | T06 | Target or constraint |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Ordinary deterministic subset | C | C | C | B | C | C | T, with valid inputs and rules |
| Fresh independent desktop Results | B | B | B | B | B | B | T, explicit calculation only |
| Applicable Roth succession in all-18 probe | C | B | B | B | B | B | T, verify transfer receipts separately |
| Independent isolated Brokerage spending and tax debits | U | B | B | B | B | B | T, verify each debit directly |
| Independent isolated cash spending and tax debits | U | U | U | B | U | U | T, preserve ownership and shortfalls |
| SS analyzer fresh via independent plan | B | B | B | B | B | B | T, separate benefit and integrated proofs |
| Monte Carlo fresh via independent plan | B | B | B | B | B | B | T, deterministic and paired controls |
| New normalized Break-Even run | B | B | B | B | B | B | T, explicit common assumptions |
| Plan Save, Save As and Open | C | C | C | C | C | C | T, includes unsupported selections |
| Accepted independent replay subset | C | C | C | B | C | C | T, preserve old versions |
| End-to-end independent ledger, comparison and both PDF actions | U | U | U | B | U | U | T, require production verification |
| Absent required ownership, election or qualification facts | G | G | G | G | G | G | Preserve applicable refusals |
| Unmodeled gains, annual distributions and reinvestment | L | L | L | L | L | L | Later investment phases |
| New inherited-opening distribution treatment | O | O | O | O | O | O | No expansion here |

This matrix includes married and survivor targets from the first slice. It does not certify all cross-products. Older cohort, household, timing, recipient, funding and jurisdiction combinations outside the probes remain unverified. The audit's 3,051 distinct rows cover more routes than these selected comparisons.

## Blockers, history and disposition

Effects of architectural decoupling are A directly resolves with specified integration, B simplifies future work, C little direct effect, D adds integration or proof requirements. All sampled first refusals and errors also occurred in paired R4D evidence. Earlier success for those **exact** cases is unknown unless stated. Related working controls below establish narrower capability. All unresolved rows limit certification to named admitted cases. Do not convert any to permanent exclusions.

| Issue and affected scenarios | Effect | What remains, precedent and proposed owner review point |
| --- | --- | --- |
| Independent fresh desktop, all households | A | Wire accepted worker and publication under TAX-CONFIG-B. Controller cases already work. Configuration alone cannot make an unsupported run succeed. |
| Same pair, different federal families, both death directions | B/D | Carry L01 and L03 capability forward and prove raw-mode-free execution and evidence under TAX-CONFIG-B. Preserve I02 limits until approved. FED-COMPAT addresses further gaps. |
| Generic pension qualification, single-life and survivor | C | L01 and some I05 work. NIIT-RESTORE needs evidence for qualified exclusion or other approved treatment. Never classify from a display label. |
| Taxable conditional age/date/death/lump/recurring | C | L01 admits examples. NIIT-RESTORE reviews qualification, recipient and taxable attribution within bounds. Broader sources wait for NIIT-COMPLETE. |
| Conditional plus exposed retirement | B | Even L01 refuses. FED-COMPAT must reconcile attribution, transfer year, survivor and funding before NIIT and state composition. |
| Retained-only growth with NIIT | B/D | L03 with Brokerage can use V9. Without a selector trigger strict treatment can refuse. NIIT-RESTORE needs approved scope and equivalent evidence for retained balances. |
| Standalone Roth, both deaths | B | FED-COMPAT separates incidental Traditional prerequisites from necessary destination, election and rollover proof. Mixed successes are controls. |
| Older cohorts and death timing | C | FED-COMPAT reviews RBD chronology, available tables and joint factors. Preserve missing-evidence refusals. |
| Legacy conversion request with succession | C/D | Versioned controls pass where older forms fail. FED-COMPAT requires explicit schedule semantics and owner review. Never invent dates. |
| Married estimator | B/D | EST-RESTORE needs both owners, survivor filing, allocation and household settlement. Single-person controls alone cannot qualify. |
| Estimator Social Security | C/D | EST-RESTORE proves taxable benefits and repricing, including withdrawal feedback, using authoritative annual benefits. |
| Estimator additional accounts and conversions | D | EST-RESTORE proves source buckets, basis of estimate, Roth eligibility, conversion feedback and funding beyond current four-product admission. |
| Estimator with NIIT ON | D | No current accepted pair. EST-RESTORE after bounded NIIT must cover search, all tax trials, receipts and replay. |
| Detailed retirement succession | B/D | Michigan both elections refuse even where federal succeeds. STATE-RESTORE must bind state attribution and surviving owner deductions by jurisdiction. |
| Detailed Brokerage, cash growth and NIIT | D | I05 refuses positive taxable even OFF. STATE-RESTORE needs jurisdiction proof for source, funding and exclusions. Preserve AR solver, life-principal and Regular Tax Only restrictions until validated. |
| Independent detailed jurisdiction coverage | D | Michigan has V4 proof. STATE-RESTORE needs rule identity, annual checks and regression evidence for each applicable existing calculator. Unsupported new states wait for EXPANSION. |
| Eight missing IRMAA filing brackets | C | Separate FED-COMPAT triage of household validity and rule coverage. Keep known errors distinguishable from refusals. No speculative filing substitution. |
| Analyzer and comparison availability | B/D | Existing eligible detailed workflows are controls. ANALYZER-CORE must carry full inputs and identity, then SS-RESTORE and MC-RESTORE prove individual features. |
| Two inherited performance assertions | C | Retain unfiltered evidence and isolate benchmark investigation from policy work. No assertion, timing or skip change. |

## Desktop proposal

Replace **View → Planning Mode & State Taxes** with **View → Tax Configuration**. Retain one draft workspace with State income tax (Off, Estimator, Individual State Calculations), NIIT (Off, On), residence and applicable settings. Show estimator assumptions, source and review status only when relevant. Show jurisdiction-specific settings for individual calculations. Preserve inactive values without treating them as active. Keep a summary with actual choices and the reason for any refused combination. Never substitute an estimate for an unsupported state. Explicitly disclose NIIT not modeled, modeled zero, bounded positive or zero with exclusions, and unresolved qualification separately.

Apply validates and changes plan inputs atomically. Cancel leaves accepted inputs unchanged. Invalidate affected caches, comparisons and analyzer associations on material edits. Label retained results with actual run settings, timestamp and changed-input status. Require explicit Calculate for a new result. A cancelled, failed, unfunded or stale candidate never replaces accepted history. Check session, role, revision, immutable inputs, applicable rules and estimator identity at publication, including edits that return to the same displayed values. Use the existing controlled lifecycle and UI thread guards. An explicit refresh of rules versus reuse of a matching snapshot must be a visible, approved choice. Future UI availability can disable a control or menu independently without changing stored data or dispatch.

## Dependency order and certification gates

These are proposed review points within the [approved roadmap](docs/Roadmap.md). B1–B3 below are slices of TAX-CONFIG-B. Each requires prior owner approval. They do not add roadmap entries. Effort is relative to this repository. M means several cooperating components, L a cross-layer change, XL multiple financial families or jurisdictions. Reasoning level High applies to the first characterization and Extra High is recommended for financial, historical and concurrency integration if available.

**Shared scope for every row.** Exercise single and married, both alive, both directions of death before and after RBD, primary, spouse and applicable joint ownership, both Traditional elections, applicable Roth succession, all applicable original products, pensions, survivor income, benefits, RMDs, conversions, retained growth, Brokerage and cash, both legacy routes and all six pairs. Check analyzer consequences, Save/Open, reports and replay. When a cell is inapplicable or blocked, record reason, affected users, prior working evidence or unknown status, dependency, restoration stage and certification impact. Owner approval is required for material narrowing. A checkpoint covers its tested slice only.

| Stage, type, effort and reasoning | Objective, dependencies and simplification | Preserve, exclusions and reason | Financial and historical risks | Required regression and suggested checkpoint |
| --- | --- | --- | --- | --- |
| TAX-CONFIG-B1 · characterization/refactor · M · High | After design approval, compute a side-effect-free proposed interpretation beside existing behavior. Record raw presence, input origins, effective pair or unresolved, selected capability, refusal and authority. Start with the existing interpreter and options. | All routes, households, defaults and original readers unchanged. No switching, schema edits, preference migration or UI because equivalence is unknown. | Confusing display and intent, treating missing as explicit, assuming all NIIT ON authorities equivalent. | Resolve all route families, wrong/missing modes, annuity, Arkansas and V9 counterexamples. No write or output change. Review a zero-unexplained-difference characterization checkpoint. |
| TAX-CONFIG-B2 · behavior-preserving dispatch · L · Extra High | After B1, isolate exact historical readers and propagate a single binding through engine entry, funding copies, bracket trials, admission and capture. Replace mode-dependent live predicates incrementally. | Preserve every admitted path, original limitation, authority precedence and controlled solver. Exclude broader source/state admission and new formula or wire meanings pending separate proof. | Wrong owner, fallback, NIIT trial divergence, stale rule identity, old input checksum changes. | Paired register and annual equality, old fixture replay, tamper cases and matched solver trials. Internal parity checkpoint before any new route is exposed. |
| TAX-CONFIG-B3 · access and configuration integration · L · Extra High | After B2, connect the existing controlled worker to explicit Results. Bind new-plan defaults, consent-based legacy adoption, Tax Configuration UI and role-safe reporting. | Preserve all currently supported options, both household shapes and original history. No unproved new combination, commercial gate or analyzer activation. Changed execution evidence needs separate approval before exposure. | Previously unreachable execution, wrong settings, stale attach, lost baseline or misleading PDF. | Desktop parity with controlled results for every eligible pair and precise refusals elsewhere. Save, Save As, reopen, both swaps, ledger and both PDF actions. Owner-reviewed bounded TAX-CONFIG-B checkpoint. |
| FED-COMPAT · restoration · XL · Extra High | After B, complete shared ordinary federal composition, including both survivor directions, cohorts, standalone Roth, schedules, pensions, conditional and IRMAA triage. | Keep prior RMD, election and source proofs. Defer new NIIT, state and inherited-opening semantics because independent qualification is missing. | Death-year double count, wrong transfer, silent filing substitution, lost ownership history. | Mortality × product × election × funding, numerical RMD and conversion boundaries, prior V1–9 replay. Federal checkpoint with unresolved cells listed. |
| NIIT-RESTORE · restoration · L · Extra High | After federal parity, integrate bounded source admission, retention and verified qualification into consistent trial and final pricing. | Keep strict history, V9 disclosures and NIIT OFF. No new basis, distribution or insurance model. Unsupported qualification stays explicit. | False exemption, invented gain, wrong threshold or changed historical zero. | Positive $218.88, threshold, omitted, zero, unsupported, retained-only and mixed funding checks. Bounded NIIT checkpoint. |
| EST-RESTORE · restoration · XL · Extra High | After NIIT, extend estimator coverage to eligible married and survivor, Social Security, account, receipt and conversion combinations under T03/T04. | Preserve reviewed single runs and V3/V4. No edits to individual calculators because their rules are separate. | Gross-up discontinuity, wrong state bucket, unbound estimate, lost NIIT. | Reviewed residence sweep, household and feedback oracles, settlement replay, explicit T04 proof. Estimator checkpoint. |
| STATE-RESTORE · restoration · XL · Extra High | After estimate and federal proof, integrate T05/T06 per existing jurisdiction including succession, funding, exclusions and controlled Arkansas. | Keep each existing calculator, reviewed applicability and state evidence. No new state coverage or estimator substitution. | State-specific attribution, rule vintage, AR limits, cross-state leakage and replay. | Jurisdiction and household cross-product with state oracles, no-general-tax controls and AR cancellation/bounds. Per-jurisdiction acceptance within a detailed-state checkpoint. |
| ANALYZER-CORE · integration · L · Extra High | After deterministic routes, bind cloned scenarios, role identities, fingerprints, comparison and shared admission to executed configuration. | Preserve accepted analyses and benefit-only scope. Keep unverified menus gated until scenario proof. | Incomplete clones, stale equality, incompatible common assumptions or old payloads. | Deterministic identity runs, unequal policies, identical overrides, cancellation and replay. Shared infrastructure checkpoint. |
| SS-RESTORE · restoration · L · Extra High | After core, restore eligible single and couple SS, deterministic integrated and weighted paths using the common binding. | Preserve benefit ranking, exact horizons and mortality semantics. Exclude unproved optimization and MC until separate equivalence. | Unsafe prefix reuse, lost candidate or changed rank/fingerprint. | Compare full runs with optimized paths, opening death, survivor elections, failures and cancellation. SS checkpoint. |
| MC-RESTORE · restoration · XL · Extra High | After SS, restore single, couple and paired trials with shared execution, world and mortality inputs. | Preserve same-world isolation, prior algorithms, seed and shortfall evidence. No investment-model expansion before integrated certification. | Different trial pricing, world drift, historical pair corruption. | Fixed worlds and deterministic control, role flips, failure counts, cancellation and replay. Integrated analyzer certification before BASIS. |

After both analyzers, retain **BASIS → INVEST-INCOME → NIIT-COMPLETE → EXPANSION**. Aggregate cost basis precedes annual taxable distributions and configurable reinvestment. Expanded NIIT source classification follows, then additional states and future capabilities. These are separate design and modeling decisions. Comprehensive insurance products remain outside approved scope.

## Repeatable regression protocol

1. Use `a7a9c8013e68b191ed2650701b9b8148357f4421` as the immediate baseline and retain the R4D comparison. Start from the permanent [48-column register](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv), [admission audit](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md) and [R4E-D regeneration recipe](R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md). The old driver and raw JSONL under `target/compat-a` are disposable. After clean, regenerate the 11 native fixtures per R4E-D and reconstruct a driver for the full register before claiming paired coverage. The register alone is insufficient to recreate every byte. Do not overwrite the published evidence.
2. Run identical synthetic inputs on separate baseline and candidate builds. Pin rules, projection dates, generated IDs, preference/revision, residence, reviewed assumptions and scenario seeds. Preserve the original 3,083 attempt IDs, 32 aliases, original helper fingerprint and distinct 3,051 grouping. Compare source hashes before matching. Record original and candidate application digests separately. Flag missing, duplicate or unmatched inputs. Never normalize away a policy, owner, receipt, rule or annual difference.
3. Compare 1,489 prior successes, including all 135 V9 gains, 1,554 refusals and eight known errors by outcome, first gate, reason, capability, authority, schema, active choices and publication. Treat newly admitted cases as changes requiring approval too. Preserve exact legacy error contracts where consumed. Any restoration delta needs an explicit expected case list, rationale, new numerical oracle and owner-approved scope. Keep old reader behavior fixed.
4. For each year compare original occurrence and effective owner, opening and closing balances, growth, gross and taxable income, survivor receipts, basis recovery, RMD liability and payment, actual conversion and shortfall, transfers, filing, AGI, Social Security, Medicare, federal ordinary tax, state details or estimate, NIIT scope, source, basis of computation and amount. Compare spending, tax funding, retained cash, shortfall timing, estate, ledger and summary. Reconcile cash and balances exactly at the established rounding points. Add independent numerical controls beyond the old execution vectors. Preserve the named dollar and date anchors in the audit.
5. Exercise absent, explicit, malformed, dormant and wrong-profile cases. Cross all six choices with preference changes, jurisdiction and single/couple transitions. Compare T02 strict versus L03 bounded, I05 versus U02, T04 storage versus refusal, both Michigan expected refusals, no-tax detailed versus OFF, CA estimate, AZ detailed and controlled Arkansas. Test positive, zero and empty exposure separately. Verify no phantom acceptance on failure or cancellation.
6. Use original canonical documents as golden inputs. Validate V1–9 and annual 1–21 where applicable, tampered inputs and rules, old analysis payloads, role ownership and original digests. Exercise production Save, Save As, Close/Open, Current, Baseline, both History Swaps, ledger, summary, View PDF and Save PDF. Verify result-time disclosures and data after preference changes and edits. A direct exporter or in-memory test alone cannot qualify new federal history.
7. Replay deterministic reference scenarios against integrated SS and fixed MC paths with identical effective inputs. Vary only elections, horizons, mortality or economic overrides under test. Check no mutation, deterministic ties, exact stop year, original candidate probabilities, same-world pairs, failure classification, cancellation and stale completion. Require explicit fingerprint changes when material inputs change.
8. Run focused controls in the [audit](TAX-CONFIG-A-FINANCIAL-MODE-DEPENDENCY-AUDIT.md), then the unchanged R4E-D bounded selector and applicable full suite at implementation gates. Track inherited unfiltered benchmark failures separately. Do not weaken assertions, reclassify errors as refusals, or infer correctness from success counts. Stop for any unexplained regression or scope change.

## Owner acceptance questions

| # | Answer |
| --- | --- |
| 1. Eliminate modes? | Yes for new live behavior. Keep necessary legacy interpretation and replay. |
| 2. Other coupling? | Account and survivor admission, scheduling, qualification, growth, funding, defaults, comparisons, analyzer execution, evidence and disclosures. |
| 3. Conditional and pension dependency? | Mostly indirect via NIIT, state and exposure, with direct Arkansas and annuity checks. No general edition prerequisite established. |
| 4. Analyzers? | Both direct and indirect. Menus, comparison forcing, reuse, clone completeness and fingerprints all matter. |
| 5. Reuse independent policy? | Yes for the versioned value. Its V1 execution gates and V4 historical contracts cannot serve all live combinations unchanged. |
| 6. Two choices sufficient? | Yes for intended tax selection. Carry ordinary plan facts and execution evidence separately. |
| 7. More policies? | No additional user selector established. Source qualification and controlled state assumptions require real evidence. Future data needs are unverified. |
| 8. One architecture for six? | Technically feasible with shared services and distinct method strategies. Five controlled subsets execute today. T04 and full composition remain open. |
| 9. Reusable paths? | Annual engine, financial domain services, pricing and funding, individual calculators, estimate machinery, controlled lifecycle and historical readers, subject to parity. |
| 10. Retain what? | Raw absence, enum and wire tokens, legacy receipts, discriminators, frozen rules, schemas, fingerprints and originals for both roles. |
| 11. Replace global override? | Yes prospectively. Seed explicit plan defaults once. Retain legacy context for unresolved plans. |
| 12. Safest migration? | Read without changing, compare routes, explain unresolved intent, obtain confirmation, adopt only a proven equivalent and preserve accepted history. |
| 13. Smallest first slice? | TAX-CONFIG-B1 read-only resolution and characterization, before dispatch changes. |
| 14. Simpler restoration? | Yes. One binding and capability decision reduce repeated routing work across desktop, analysis and funding. |
| 15. Remaining debt? | Multiple historical contracts, special solvers, per-state source classification, cohort and product gaps, analyzer proof and incomplete sweep tooling. |
| 16. Highest risks? | Lost V9 admission, changed fallback, pricing divergence, silent switch of state method, ownership drift, stale results and digest failure. |
| 17. Decisions? | Approve A with C, boundaries and parity gates, new defaults and consent, matching-rule refresh, comparison semantics, qualification scope and any new evidence version. |
| 18. Effort? | Medium first review, large cross-layer decoupling overall. Financial restoration and analyzer coverage remain separate large to very large efforts. |

No architecture has been implemented. Approval of a design would not itself certify new financial combinations or authorize a licensing system.
