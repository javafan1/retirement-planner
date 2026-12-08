# STATE-EST-B5-B2B · Immutable government rules and replay evidence

## Scope and preflight

The Basic-specific frozen input document embeds the exact government rules once. Its digest covers the rules binding, accepted Basic assumptions, executable policy and canonical plan. A detached deterministic evidence path uses the bound rules for federal tax, Medicare and RMDs. The existing complete-snapshot acceptance gate still refuses estimated schema 21.

Local `main`, HEAD, `origin/main` and the peeled B1–B4 tag resolved to `23a3c6eea1866b65139be558b1711817adc2b2dd`. The B0 tag resolves to `4a80b46ded1cb56042776ad164b809498421076d`. The index was empty and B5-A through B5-B2A were present in the worktree. The installed government rules file was 10,960 bytes and its SHA-256 matched the prior audit, `CA8F1EFA664ADE989AD5C706AD54B340ABCFB73C09348476F1D9E8244B8E0CE2`.

Initial worktree:

```text
 M AGENTS.md
 M src/main/java/com/daviddunn/retirementplanner/app/export/ProjectionPdfExporter.java
 M src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/app/socialsecurity/results/RetainedProjectionSnapshot.java
 M src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionYear.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicStateTaxEstimator.java
 M src/main/java/com/daviddunn/retirementplanner/domain/tax/TaxFundingCalculator.java
 M src/main/java/com/daviddunn/retirementplanner/persistence/ProjectionSnapshotComponents.java
 M src/main/java/com/daviddunn/retirementplanner/ui/summary/ProjectionYearDetailsPane.java
 M src/main/java/com/daviddunn/retirementplanner/ui/views/ResultsSummaryView.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/AdvancedStatePreservationBaselineTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/BasicStateTaxEstimatorConfigurationTest.java
 M src/test/java/com/daviddunn/retirementplanner/domain/projection/RetainedProjectionCodecTest.java
?? PHASE-STATE-EST-A-BASIC-STATE-TAX-CATALOG-ADVANCED-PRESERVATION-ARCHITECTURE.md
?? PHASE-STATE-EST-B5-BASIC-STATE-TAX-LIVE-INTEGRATION-CERTIFICATION.md
?? PHASE-STATE-EST-B5A-BASIC-STATE-TAX-IMMUTABLE-RESULT-AND-REPLAY-CONTRACT.md
?? PHASE-STATE-EST-B5B-BASIC-STATE-TAX-LIVE-DETERMINISTIC-INTEGRATION.md
?? PHASE-STATE-EST-B5B1-BASIC-STATE-TAX-COVERING-DEBIT-AND-LEGACY-HISTORY.md
?? PHASE-STATE-EST-B5B2-BASIC-STATE-TAX-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2-RESUMED-BASIC-STATE-LIVE-ACTIVATION-AND-REPLAY.md
?? PHASE-STATE-EST-B5B2A-FRACTIONAL-BALANCE-FUNDING-AND-LEDGER-CERTIFICATION.md
?? src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedStateTaxSettlement.java
?? src/main/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCover.java
?? src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedReplayContractTest.java
?? src/test/java/com/daviddunn/retirementplanner/domain/projection/LegacyDetailedStateHistoryFixture.java
?? src/test/java/com/daviddunn/retirementplanner/domain/tax/BasicEstimatedTaxFundingCoverTest.java
```

## Payload and execution contract

Existing `ProjectionEngine` constructors load through `GovernmentRulesRepository`. During execution `GovernmentRuleProjectionService` derives federal brackets and deductions, Medicare thresholds and premiums, and passes through RMD inputs from that engine's rules. The owner RMD and opening-year calculators use that same dependency. Historically a same-name, same-version government bundle changed Medicare boundaries in commit `8f8072e`. The B5-A Basic input document held a plan and assumptions but omitted this dependency.

`BasicEstimatedGovernmentRules` retains format `government-rules-utf8-json-v1`, exact payload text and lower-case SHA-256 over the original UTF-8 bytes. Byte capture defensively clones the input, and strict UTF-8 decoding and re-encoding preserve whitespace, line endings and exact bytes. The current bundle is read with a bounded stream. Payload limit is 64 KiB, nearly six times the bundled content. The binding exposes a validated immutable `GovernmentRules` graph and derives the rules version, tax year and effective date from that single source. No annual row duplicates it.

The binding uses the existing Jackson constructors and Java time support. It refuses unknown properties, duplicate keys, trailing content, malformed encodings, invalid enumerations, unsupported release dates, invalid numeric limits and incomplete financial coverage. It bounds nesting to 16 and numeric token length to 64, and checks numeric precision and scale before binding. Supported rules are the 2026.1 schema and its current filing-status and RMD coverage. Federal brackets must be contiguous and terminate with an open-ended bracket. Medicare ranges use the existing domain validation. RMD cohorts and factors must cover their supported domain without overlap or duplicates.

`BasicEstimatedProjectionInputs.document` serializes the envelope containing the canonical plan, accepted assumptions, the Basic policy and the embedded rules binding. `restore` verifies the supplied outer financial digest and canonical bytes before any execution. The nested constructor verifies the embedded payload SHA-256 separately. A payload changed together with its own hash still fails against the original outer identity. Existing `RetirementPlanSnapshot`, annual schema 21 and legacy complete snapshot wire shapes keep their existing contents and digests.

`BasicEstimatedProjectionInputs.executeRulesEvidence` reconstructs a detached plan and calls the Basic-only evidence entry point on `ProjectionEngine`. That path injects the already validated dependency at construction and runs ordinary deterministic federal evidence with state pricing disabled. There is no shared override, mutable rules selector or installed-default read on the bound path. The test harness is limited to Basic single-person owner scenarios with compatible rule years and no enabled Roth conversion. It does not publish a result or exercise Basic estimated state pricing. The existing controller, analyzer, default-loading paths and policy routing have no new caller.

## Numerical and identity tests

At first-year MAGI $109,000.50, the installed Medicare bundle prices $284.10 Part B and $14.50 Part D per month, or $3,583.20 annually. A controlled original-like payload moves the adjoining single-filer boundary to $109,001 while leaving the shared boundary contiguous under the current schema. It prices $202.90 Part B and $0 Part D per month, or $2,434.80 annually. Both retain rulesVersion 2026.1. The controlled fixture models the lower-tier outcome without reviving the historical fractional-dollar gap.

The federal-only differential changes the single standard deduction from $16,100 to $17,100. At $109,000.50 AGI, liability is $1,240 plus $4,560 plus 22% of taxable income above $50,400. Expected federal tax is $15,150.11 under the installed rules and $14,930.11 under the variant. The RMD differential uses the same $265,000 prior-year IRA at age 73. Factors 26.5 and 25 yield $10,000 and $10,600 respectively.

Separate fixture variants isolate each difference. A combined variant uses all three selected inputs in the same deterministic two-year engine execution. The test writes the complete detached input envelope to disk, selects and runs installed defaults between original runs, reopens the saved envelope and reproduces the original outputs. Both contexts execute repeatedly in alternating order and their hashes differ. The live accepted Save/Open/Swap workflow remains a B5-B2 task because the publication gate is still closed.

Tampering tests cover changed payload, changed digest, wrong encoding version, missing required content, malformed JSON, duplicate keys, unknown values, invalid or excessive numbers, unsupported effective metadata, malformed RMD coverage, oversized text and incorrect outer identity or policy. The original B4, B5-A and B5-B1/B5-B2A tax and settlement paths are exercised by the focused selector.

## Verification

The initial direct run executed 89 cases with two assertion failures and Maven exit 1. The engine used the plan's default joint federal filing status while the test worksheet specified Single. The fixture now explicitly selects Single and keeps federal bracket/deduction growth at zero. The test also compares canonical numeric strings without a redundant trailing zero. The implementation did not change federal or Medicare formulas.

The final focused run passed **1,026** cases with **0 failures, 0 errors and 0 skips**, Maven exit **0**. This includes nine immutable-rule cases, 80 B5-A replay-contract cases, 34 covering-debit cases and all 31 B0 cases. Both suites use IntelliJ Maven offline and the workspace-local Maven repository. The bounded selector is `target/r2a4-suite-selector.txt`, SHA-256 `57773544BAF77622609B4D2700D64E4DA8E3252B4637DD27CA50C616D05EAAD9`, with the established exclusions.

The bounded run passed **6,579** cases, with **0 failures, 0 errors and 35 skips**, Maven exit **0**. It executed 6,614 cases in 10 minutes 29 seconds.

The installed rules payload and both B0 golden fixture hashes matched the predecessor. Tracked and untracked whitespace checks passed and the index was empty.

## Exact changed files

- `src/main/java/com/daviddunn/retirementplanner/domain/rules/BasicEstimatedGovernmentRules.java`
- `src/main/java/com/daviddunn/retirementplanner/domain/projection/ProjectionEngine.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedProjectionInputs.java`
- `src/main/java/com/daviddunn/retirementplanner/app/projection/CompleteProjectionSnapshot.java`
- `src/test/java/com/daviddunn/retirementplanner/app/projection/BasicEstimatedGovernmentRulesTest.java`
- `PHASE-STATE-EST-B5B2B-IMMUTABLE-GOVERNMENT-RULES-REPLAY-CERTIFICATION.md`

## Next gate

Resume B5-B2 only with explicit approval. The live path must price Basic estimated state tax with the bound rules, certify the disjoint funding partition and actual fractional debits, keep annual schema 21 exact, independently re-execute complete estimated history, and pass canonical publication, Save/Open/Swap and native Windows financial acceptance. This phase changes no visible UI or PDF behavior and requires no separate native acceptance.
