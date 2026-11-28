# R4-B · Survivor-owned traditional IRA Roth conversion

## Scope and baseline

**IMPLEMENTED_AND_TESTED.** An explicitly adopted R4 source policy lets eligible R2 own-IRA successor occurrences fund an existing R3 conversion. The transaction moves principal from the original traditional investment occurrence into the survivor's own Roth IRA and records a single taxable conversion to the survivor. It generates zero spending cash. The original account's legal lineage and owner RMD treatment are preserved.

Local `main` and `origin/main` both resolved to `1980cf8105c49762aee5556c134d580c1c7e5593`. The R4-A audit was already untracked and was preserved. The index had been empty. The accepted bounded baseline was 5,804 passes, no failures or errors and 35 skips.

## Federal rule and admission

**IMPLEMENTED_AND_TESTED.** A valid §1.408-8(c) own-IRA election establishes the surviving spouse as owner. It requires a sole spouse beneficiary with unlimited withdrawal rights under the ordinary modeled election. Eligible fully pretax own-IRA amounts may be converted after satisfaction of applicable RMDs. Retaining beneficiary treatment confers no modeled ordinary own-IRA conversion authority. The law may permit separate spouse rollover alternatives. The January 1 following death is the R2 model boundary, and the actual conversion year must be within the R3 schedule. R4-B applies only through Florida Basic normal deterministic execution of an admitted R2 owner traditional IRA path and a version-1 schedule. A rollover represented by an original employer occurrence has no new source authority. [IRC §401](https://uscode.house.gov/us/usc/119-124/t26/s401/) · [IRC §402](https://uscode.house.gov/us/usc/119-124/t26/s402/) · [IRC §408](https://uscode.house.gov/us/usc/119-124/t26/s408/) · [IRC §408A](https://uscode.house.gov/us/usc/119-124/t26/s408A/) · [T.D. 10001, including §1.408-8(c)](https://www.irs.gov/irb/2024-33_IRB) · [26 CFR §1.408A-4](https://www.govinfo.gov/content/pkg/CFR-2025-title26-vol6/xhtml/CFR-2025-title26-vol6-sec1-408A-4.html) · [IRS Publication 590-A](https://www.irs.gov/publications/p590a) · [IRS Publication 590-B](https://www.irs.gov/publications/p590b)

**UNSUPPORTED_OR_REFUSED.** A positive successor debit requires age 59½ on January 1 measured by birth date. This conservative limit addresses unmodeled early cash, withholding and Roth penalty cases. A qualifying conversion itself generally escapes the 10% additional tax. A cash withdrawal after taking own-IRA treatment has different rules from a qualifying death-beneficiary payment. R2 ordinary and tax-funding restrictions are still used in final settlement. No withholding is modeled as part of the conversion. Missing survivor Roth, age, missing/contradictory R2 evidence, unsupported basis or unsupported route fails closed before publishing a result. Selecting the source policy on a Beneficiary or employer-only plan is refused; an original-only schedule can still execute under its existing R2/R3 route. [IRC §72(t)](https://uscode.house.gov/us/usc/119-124/t26/s72/) · [26 CFR §1.408A-4, Q&A-7](https://www.govinfo.gov/content/pkg/CFR-2025-title26-vol6/xhtml/CFR-2025-title26-vol6-sec1-408A-4.html)

## Versioned input and allocation

**IMPLEMENTED_AND_TESTED.** `RothConversionRequest.sourcePolicy` is optional and immutable. Its explicit value is `VERSION_1_SURVIVOR_OWNED_IRA`, which requires version-1 scheduling. Absence is the accepted original-only behavior and leaves old JSON and digests intact. The strict local reader rejects null, unknown or duplicated explicit policy tokens. Disabled copies retain the configured scope. Both Roth editors use the shared scheduling panel's new source checkbox. It is off by default, including new plan drafts. Adoption therefore always requires selection and Apply. Draft changes are local and an explicitly disabled request retains its preference for reenablement.

`SurvivorIraConversionSources` derives a run-local binding from admitted membership and filters the original account family and effective disposition. It retains neither duplicate balances nor a second election. It uses the original occurrence, R2 disposition year/date and effective survivor. RMD allocation and spending occur before the conversion stage, which still observes the R3 current and remembered RMD-event rules. Original eligible positions run first in existing order. Eligible own-IRA successor occurrences are visited in persisted portfolio order using their remaining balances. Only the first appropriate Roth IRA of the effective survivor receives the credit. A needed destination can be proposed through the existing confirmation; the projection creates no accounts. An insufficient eligible balance results in a capped transfer with the original request available for shortfall reporting.

The original-owner checks remain in place for every original-source path. A separately authorized `RothConversionAllocation` names the effective owner, and `IncomeSourceAttribution` validates the cross-original-owner exception only for positive fully taxable own-IRA conversions with a matching survivor Roth and effective disposition. Tax funding consumes the same single taxable receipt. The bracket solver uses the same successor binding for candidate capacity, trial transfers and final allocation. Trial capacity can reach a successor only after original sources; actual transfer validates age and destination at that debit. Florida trial tax treatment remains the existing fully pretax path and final funding still enforces the source-specific R2 receipt guards. No extra annual tax iteration was introduced. A Medicare retry starts from the same pre-attempt projected portfolio and ownership proof.

## Frozen source and replay

**IMPLEMENTED_AND_TESTED.** The applied marker `FL-BASIC-SURVIVOR-ROTH-SOURCES-V1` is distinct from R2 inheritance/RMD and R3 schedule. The existing R3 digest binds frozen inputs, including the new scope, and the annual graph. The additional marker must agree exactly with the enabled scope at replay admission and is required even for a zero-conversion result. Existing schemas 1–11 remain unchanged. Existing retained receipt fields carry original occurrence, recipient, date/year, amount and Roth destination. R2 and frozen inputs establish ownership timing. Independent replay reconstructs authorization and verifies the entire retained annual graph. For R4 restoration it returns the verified replay graph so the live disposition evidence is reconstructed rather than manufacturing cross-owner authority from a receipt. This incurs an additional replay on restore compared with restoring old rows directly. Frozen Results Summary and PDF disclose the scope from accepted inputs.

Tamper controls rebuild the inheritance and execution bindings after changing frozen ownership timing, request amount, schedule or source scope, or a retained conversion owner, source occurrence, destination occurrence, conversion amount or mandatory debit. The final tests assert rejection from financial replay, including when the outer bindings have been rebuilt. Other controls remove or alter the R4 marker. Save, Save As, Open and two-way Swap retain source-policy identity and the original-only baseline. A legacy result does not gain a source marker.

## Independent controls

Zero growth and sufficient unrelated tax cash unless specified.

| Case | Expected and tested |
| --- | --- |
| Effective year and recipient | 2030 modeled death, 2031 effective treatment. No conversion in 2030. Convert $40,000 of $500,000 in 2031. Close source at $460,000, credit survivor Roth $40,000 and report $40,000 AGI. Original lineage is Primary and payee/destination are Spouse. Conversion creates no spending cash. |
| RMD and three R3 policies | $246,000 divided by 24.6 gives $10,000 RMD. Continue takes a separate $20,000 conversion, leaving $216,000 and $30,000 AGI. Skip and Permanent leave $236,000 and $10,000 AGI. |
| Reverse direction post-RBD | $808,000 divided by 20.2 gives a $40,000 death-year minimum. No successor conversion that year. In the following year the original Spouse occurrence converts $20,000 to the Primary survivor Roth. |
| Priority and exhaustion | A request for $40,000 takes $15,000 original first and $25,000 successor second although the successor comes first in portfolio order. A $30,000 request against $15,000 total capacity takes $15,000 with $15,000 shortfall. |
| Bracket trial | $16,100 Single deduction indexed five years at 2.5% rounds to $18,216. A $30,000 custom taxable target executes $48,216 and leaves $51,784 of a $100,000 heir source. |
| Age and missing destination | Exact January 1 age 59½ accepts a $20,000 transfer. A younger survivor and a missing Roth needed for positive conversion refuse. |
| Tax and Medicare funding | $150,000 conversion credits the Roth once. Separate actual taxable R2a4 cash debits fund tax and Medicare. Traditional closing value equals $350,000 less the actual cash debits. AGI equals $150,000 plus those taxable debits. |
| Original-only and beneficiary | Identical own-IRA source without the scope executes $0 from it. A retained beneficiary source executes $0 under original-only and fails explicit R4 adoption. |

The proposed positive deceased-Roth destination control is outside existing R2 admission because it treats a positive deceased-owned Roth occurrence as an unresolved obligation. The admitted routing test retains a zero-balance deceased Roth and proves it receives no credit. The existing exclusions are preserved.

## Changed files

Production paths below are relative to `src/main/java/com/daviddunn/retirementplanner`.

- `app/export/ProjectionPdfExporter.java`
- `app/projection/CompleteProjectionSnapshot.java`
- `domain/income/IncomeSourceAttribution.java`
- `domain/projection/ProjectionEngine.java`
- `domain/rmd/SpousalIraRmdMembership.java`
- `domain/roth/ProjectedPortfolioRothConverter.java`
- `domain/roth/ProjectedRothConversionResult.java`
- `domain/roth/RothConversionAllocation.java`
- `domain/roth/RothConversionBracketFillCalculator.java`
- `domain/roth/RothConversionConfiguration.java`
- `domain/roth/RothConversionDestinationService.java`
- `domain/roth/RothConversionRequest.java`
- `domain/roth/SurvivorIraConversionSources.java`
- `ui/controls/PendingRothSchedulingView.java`
- `ui/views/ResultsSummaryView.java`
- `ui/views/RothConversionView.java`

Tests under `src/test/java/com/daviddunn/retirementplanner` are `domain/roth/SurvivorIraRothExecutionTest.java` and `ui/charts/ProjectionPdfExportTest.java`.

## Verification

| Java 25 Maven run | Passed | Failures | Errors | Skips | Exit |
| --- | ---: | ---: | ---: | ---: |
| Focused ownership, scheduling, R2 execution, funding, Medicare, history, UI and PDF | 521 | 0 | 0 | 1 | 0 |
| Bounded regression with established selector | 5,822 | 0 | 0 | 35 | 0 |
| Final successor execution, rebuilt-provenance replay, editor and frozen PDF | 19 | 0 | 0 | 0 | 0 |

The bounded run adds 18 passes to R4-A and matches the 35 established skips by class and count. Both Stage 5D cancellation tests passed. The earlier focused run preceded the final exact-marker change and additional admission test; the bounded run includes all production changes. The strengthened tamper fixtures and one additional mandatory-debit tamper case were compiled and run separately after the bounded build. An intermediate replay test helper omitted the existing deterministic execution binding, and produced an earlier structural refusal. The final helper rebuilds all required outer bindings and verifies independent financial replay rejects the forged graph. Development fixture corrections also retained the R2 opening-RMD and positive decedent Roth rules, the indexed federal deduction, and the required Save between swaps. No financial goldens were rewritten. Logs are `target/r4b-focused-certified.log`, `target/r4b-broad.log`, and `target/r4b-replay-certified.log`.

Both Git whitespace checks exited 0. The index was empty and HEAD remained at the starting checkpoint.

## Native acceptance

1. Open a synthetic admitted Florida Basic plan with a modeled first death, original traditional IRA, and Spouse as Owner. With a supported R3 request, apply original-only and retain a baseline. Select the survivor source control in each editor in turn, cancel one draft, and apply the other. Verify existing financial inputs and accepted history on Cancel, and conditional survivor Roth confirmation on Apply.
2. Run the effective-year and age-75 controls above with zero growth and adequate tax cash. Check Continue, Skip and Permanent and both death directions. Verify original and successor debits, the surviving Roth credit, original account lineage, the actual taxable receipt and no spendable conversion cash.
3. Save, Save As, Open, swap both ways with Save between swaps, then export the accepted PDF after editing the live source scope. Inspect the frozen R2, R3 and R4 results. Disable and reenable and confirm the selected scope is retained. Verify keyboard operation and Light/Dark rendering.
4. Exercise the exact-age and missing-destination refusals and a beneficiary or employer-only plan. Verify last successful result survives refusal. Exercise a tax-funding run and a Medicare recalculation with the same supported source.

**EXISTING_BEHAVIOR_PRESERVED.** Original-only, beneficiary and employer routes retain their existing R2/R3 semantics. Michigan and other state models, Advanced/NIIT, analyzers, federal RMD and Social Security rules are unchanged by this source policy.

**BLOCKED_PENDING_APPROVAL.** R4-C remains a separate employer rollover conversion phase. It awaits native acceptance of this delivery and explicit approval.
