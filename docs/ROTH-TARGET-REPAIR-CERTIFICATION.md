# ROTH-TARGET-REPAIR certification

**Certified January 1, 2027.** The two demonstrated funded bracket-fill requests now reach their taxable-income targets within one cent.

## A. Scope

The repair keeps the shared numerical architecture and existing admission boundaries. No new evidence authority, annual schema, persistence migration or historical route.

## B. Certified entry

On main, HEAD, local main, origin/main, live main and both peeled copies of `aledrix-state-restore-2b-certified` matched `3d46c5d9dc965e24190b4e093c3cdcda22241329`. Both annotated objects matched `d74fffa6c58baef33715a770dbd301f6fc71a5b5`. See [2B certification](STATE-RESTORE-2B-CERTIFICATION.md).

## C. Correction

In RothConversionBracketFillCalculator.iterate, the first positive ordinary trial could overshoot so far that the next unbracketed proposal fell to zero or below. The method now saves the initial funded room before capacity clamping. Only in that case with no previous difference does it reuse the funded zero-conversion observation. Existing sign-change interpolation and the funded pricing callback continue without an extra anchor evaluation. The limit stays at 100 iterations and the absolute taxable-income tolerance at $0.01. Estimator already supplies a previous difference.

## D. Financial evidence

Both ordinary conversions previously returned zero. T01/T02 and Michigan T05/T06 now give these [modeled results](ROTH-TARGET-REPAIR-FINANCIAL-EVIDENCE.md), rounded for display.

| Target | Independent conversion | Conversion | Taxable income | Federal tax | Funding draw | Ending assets |
|---:|---:|---:|---:|---:|---:|---:|
| 13,400 | 7,640 | 7,639.997942 | 13,399.994179 | 1,359.999301 | 1,359.998177 | 482,640.00 |
| 18,000 | 9,574.486486… | 9,574.486952 | 17,999.996474 | 1,911.999577 | 1,911.997629 | 482,088.00 |

Solving the taxable benefit segments gives pretax withdrawals plus conversion of 25,000 and 25,000 + 4,600 / 1.85. Subtract 16,000 spending and federal tax of 1,360 or 1,912 to obtain the independent conversions. Taxable-income misses are 0.005821 and 0.003526. Michigan tax and enabled NIIT calculate to zero. Medicare is 2,434.80.

| Unchanged T03/T04 target | Conversion | Taxable income | State tax | Ending assets |
|---:|---:|---:|---:|---:|
| 13,400 | 6,386.244608 | 13,399.991912 | 1,253.75 | 481,386.25 |
| 18,000 | 8,125.233639 | 17,999.994732 | 1,449.25 | 480,638.75 |

Funded income of 10,470.587833 already exceeds the 1,000 control target. Both that case and exact equality legitimately convert zero.

## E. Automated verification

Reused the [implementation runs](ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md#verification-record) in `target/rtr`. The source tree, Maven descriptor and four samples matched the isolated copies byte for byte. Certification changed documentation only. No Maven rerun or permanent regeneration.

| Evidence | Distinct passes |
|---|---:|
| green.log — RothTargetRepairTest after 12 failures and 18 passes in red2.log | 30 |
| cross.log — cross-configuration controls | 147 |
| workflow.log — persistence, association and workflow | 21 |
| workflow2.log — four PDF cases after correcting the new header assertion | 4 |
| permanent.log — permanent comparison | 1 |
| Total | 203 |

Controls include capacity, fixed transfers, Social Security thresholds, standard and custom targets, Medicare settlement, both spousal death orders, survivor sources, bounded Brokerage, positive NIIT of 218.88 outside the Michigan claim and controlled Arkansas funding and target proofs. Workflow coverage includes Save, Save As, reopen, both Swap directions, ledger and Results View/Save PDF with injected destinations.

## F. Permanent comparison

Each certified stream in `target/` matched its candidate in `target/rtr/target/` byte for byte. The 3,095 attempts comprise 1,925 calculations and 1,170 expected refusals. Zero changed financial scenarios, policy observations, capability observations or diagnostics. Zero unauthorized admissions, lost capabilities or unexplained differences.

| Stream | SHA-256 for both copies |
|---|---|
| tax-compatibility.jsonl | `7dee7d84d97bfbab24e19716350d785ab29bd1c0487b4657217d549e9490148f` |
| tax-policy.jsonl | `1c8d29d19dba341c02126568dab83616f52d5754c7a6adcc58bade4eec8da2d9` |
| tax-capability.jsonl | `68d7ce9cf4954c0a2abc6f146c655cb1412da71503dd91dd343b7ae1d6f4969a` |

Joining the 3,051 register IDs excludes 32 aliases and 12 supplements. Calculated counts remain T01 93/103, T02 79/103, T03 94/107, T04 79/103, T05 110/123 and T06 96/123, including Michigan T06 74/100. These are bounded inventories. Disabled and fixed conversions exhaust register coverage. The targeted witnesses establish the actual bracket-fill change. Preserve their unique assertions during LEGACY-CLEANUP.

## G. Historical disposition

All 187 examined component files restored, including 119 archived 2B snapshots, 64 lifecycle files and four protected 2A files. Repeated role copies count separately. No affected accepted history surfaced in that inventory. Exact replay rejected two disposable pre-repair false-zero histories while preserving originals and references. Unchanged controls restored and corrected histories passed lifecycle checks.

The owner accepts this limited incompatibility. Preserve original files and saved references. Never silently rewrite or reinterpret them. Explicitly recalculate fresh working copies. If a baseline or pin blocks saving, preserve it and evaluate that dependency. A detached plan may be appropriate under pre-production policy and loses prior associations. Do not reproduce the defect through a new version. Unexamined development histories remain unknown. Preserve any material active historical or analyzer dependency and seek separate owner review.

## H. Owner acceptance

On January 1 the owner reported [native Windows groups A–G](ROTH-TARGET-REPAIR-NATIVE-WINDOWS-ACCEPTANCE.md) **7/7 PASS**, approved the zero-difference comparison, retention of certified evidence and targeted tests, and the limited incompatibility in G.

## I. Preserved financial invariants

All six configurations retain qualification, account access, succession, RMD priority, same-owner capacity and eligibility, actual transfer pricing, funding and Medicare settlement. Basic and Advanced remain licensing and presentation concerns. Existing [modeling policies](ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) apply, including owner-accessible withdrawals with actual restrictions and early penalties outside the model.

The [3A decisions](STATE-RESTORE-3A-OWNER-DECISIONS.md) retain Option D, controlled Arkansas qualification, minimum sufficient funding, retained surplus, target proof, reconciliation, historical evidence and analyzer safeguards. Consider Option C only for demonstrated mathematical requirements. No independent Arkansas admissions.

## J. Repository integrity

Planned annotated tag `aledrix-roth-target-repair-certified`. The [16 implementation paths](ROTH-TARGET-REPAIR-IMPLEMENTATION-REPORT.md#exact-task-file-inventory), including the unchanged implementation edit to AGENTS.md, plus the three original 3A assessments and this record comprise 20 files.

Using the [3A method](STATE-RESTORE-3A-NUMERICAL-AND-SOURCE-EVIDENCE.md#1-checkpoint-and-custody), the 41 owner entries, three assessment inputs, 78 samples including 20 from 2B, three readiness files, 736 cache files and 144,580 original target files excluding rtr matched. The separate 42 ignored files differed from the earlier aggregate. Only .idea/workspace.xml had a later timestamp. The old aggregate cannot isolate the change. The owner accepted the current custody baseline `f3aa3353d83ede7076669e7dfc3b9d74e096f4da226bcb49429d6f3d21ffbb87`. Owner work, ignored files and all generated evidence stay outside the commit.

## K. Remaining limitations

Positive Michigan NIIT remains unproven. Brokerage exclusions remain. The admitted Detailed witnesses use one-time NEVER without scheduling metadata. Unsupported version 1 variants remain refused. No universal convergence, exhaustive plan coverage or universal replay guarantee. Both analyzers await restoration. Independent Arkansas restoration stays deferred.

## L. Next phase

STATE-RESTORE-4 — bounded consolidated state restoration certification is next and has not started. Preserve the [approved sequence](STATE-RESTORE-3A-OWNER-DECISIONS.md), including MC-PERF-BASELINE immediately after MC-RESTORE and then Arkansas reconsideration without automatic implementation or delay to cleanup.
