# R4-D5L1B — Traditional IRA effective authority in the ledger

## Baseline

Main and origin/main were at ae652e63a186a8a0091417c0c22d9166388ceda7. R4-D4 checkpoint 856be76 remains an ancestor. The index was empty. Existing unstaged R4-D5C through C5 and ledger changes, untracked phase reports, and new source and test files were preserved. Only synthetic plans were used.

## Reproduction and cause

The synthetic Florida Basic fixture opens in 2032, models the spouse's death in 2033, and produces a schema 14 projection with an original traditional IRA and a separate original Roth IRA. The new test covers both death directions and elections. It includes duplicate deceased traditional IRA display names and a zero-balance occurrence with no attributed activity.

The old AccountProjectionLedger.successor method checked Roth own-treatment events, Roth opening transfers and traditional employer rollover events. It could then look only for a successor income receipt on the same occurrence in the selected year. A pre-RBD beneficiary has no immediately due distribution in the synthetic 2034 control. An owner or beneficiary may also have no spending debit. The zero occurrence has neither. A missing receipt caused Unavailable even though the certified policy had already established successor authority. This is a reporting defect independent of file age. The financial engine does not derive ownership from the presence of a cash receipt.

## Frozen evidence and reporting correction

Schema 14 retains the validated traditional execution identity in RothSuccession.traditionalPolicy. Frozen inputs hold the household, original account types and ownership, modeled death, election, and facts used by the admitted policy. The annual graph and traditional employer rollover evidence bind the actual occurrences. The authoritative strong source of annual authority is RetirementOwnershipResolver. SpousalIraRmdPolicy configures and clears its exact account references using the accepted eligibility rules. The Roth own-account date is a separate source of authority and is not used to infer a traditional IRA transition.

RetainedProjectionSnapshot.traditionalOwnershipForReporting reopens the frozen input accounts, checks the retained opening occurrence sequence and account evidence, and reconstructs the applicable traditional ownership policy. References attach to the frozen account objects by occurrence order. The policy resolves the ownership disposition alone, without building annual financial rows, calling projection replay or reading editable inputs. The reporting path checks that reconstructed schema 14 policy matches the stored composition. Schemas 12 and 13 use their own established traditional policies. The original retirement ownership checks in financial execution remain in place, with the shared resolver call extracted for the reporting path.

The ledger shows original owner before death. In the synthetic pre-RBD death year it displays a restriction until authority takes effect. A certified post-RBD death-year minimum may instead identify the survivor as death-year RMD recipient. From the resolved successor year it displays PRIMARY or SPOUSE with Spouse as Owner or Spouse as Beneficiary as appropriate. Beneficiary status does not imply own-account ownership or new conversion permission. Depleted and zero holdings stay in the original order. Traditional-only and mixed results with sufficient evidence use the same reporting path for the relevant schema. Older planning-only results retain receipt-based evidence where available and otherwise show Unavailable. Frozen schemas, policy identities, receipt values and financial calculations were unchanged.

## Regression coverage

LedgerTraditionalAuthorityTest exercises the actual ledger adapter in six mixed schema 14 cases across both death directions, both elections and original rollover IRA composition. It checks 2032 original ownership, the 2033 restriction, 2034 and 2035 authority, separate occurrences despite matching names, a zero account and missing receipts, and a frozen reopening and both Swap directions. The test compares retained closing balances and checks that reading the ledger leaves the plan and accepted snapshot unchanged. A planning-only legacy case has no applied occurrence authority and remains Unavailable.

The existing ledger schema 12 and 13 fixtures now assert the post-RBD death-year recipient and following-year beneficiary labels in addition to the 10,000 RMD withdrawal. Existing single-person, combined traditional and Roth history tests remain in the focused selector.

## Modeling Policy Documentation Impact

Reviewed both [central modeling policies](docs/ALEDRIX-MODELING-POLICIES-AND-LIMITATIONS.md) and the [DOC-1 reconciliation report](docs/DOC-1-POLICY-RECONCILIATION-REPORT.md). Neither needs an implementation-status edit for this reporting fix. The ledger can display annual traditional authority without a withdrawal where certified frozen inputs and an applicable policy establish the original occurrence. Insufficient evidence remains unavailable. R4-D5C5 native acceptance and reconciliation remain separate.

The approved fully pretax assumption for supported traditional retirement balances continues, with nondeductible IRA basis and non-Roth after-tax employer funds unsupported. The approved SIMPLE IRA participation assumption is beyond the initial two-year restriction. This phase introduces no enforcement and makes no SEP or SIMPLE implementation claim.

## Native Windows acceptance checklist

1. Create a new synthetic Florida Basic couple. Model SPOUSE dying in 2033 with an original traditional IRA and a separate original Roth IRA to exercise schema 14.
2. Select Spouse as Owner and run the projection. Check SPOUSE before death, the appropriate death-year restriction or recipient, and PRIMARY - Spouse as Owner in 2034 and later. Check a traditional IRA with no attributed withdrawal.
3. Repeat under Spouse as Beneficiary. Verify that PRIMARY is shown as beneficiary and the original owner remains SPOUSE. Repeat with the other death direction and a rollover IRA.
4. Verify the ledger against frozen annual balances. Save and reopen, inspect Current and Baseline and swap both ways. Check schema 12 or 13 history remains correct and old planning-only rows still report unavailable where evidence is missing.

## Changes and privacy

Modified AccountProjectionLedger, RetainedProjectionSnapshot, ProjectionEngine and SpousalIraRmdPolicy to expose the read-only ownership resolution. Extended AccountProjectionLedgerTest and added LedgerTraditionalAuthorityTest. No financial golden, private input, central policy document or predecessor report was modified. No staging, commit or R4-D6 work occurred.

## Automated verification

| Run | Passed | Failed | Errors | Skipped | Maven exit |
|---|---:|---:|---:|---:|---:|
| Ledger, single-person, combined and historical replay focused tests | 43 | 0 | 0 | 0 | 0 |
| Established bounded selector | 5,933 | 0 | 0 | 35 | 0 |

Focused and bounded Maven commands ran serially with Java 25, IntelliJ bundled Maven and the project-local repository. The bounded selector came unchanged from target/r2a4-suite-selector.txt. Both earlier intermittent Stage5D groups passed. Tracked and cached whitespace checks passed. Untracked ledger changes, the new test and this report were checked separately for trailing whitespace and private data. The report links resolved. Main and origin/main remain at ae652e6 with an empty index. Native acceptance is pending.
