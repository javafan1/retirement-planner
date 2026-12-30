# Group C-B annual evidence under V4

**30 December 2026 · CERTIFIED · Automated replay and reporting passed.** [Implementation report](STATE-RESTORE-2A-GROUP-C-B-IMPLEMENTATION-REPORT.md) · [Matrix](STATE-RESTORE-2A-GROUP-C-B-ADMISSION-MATRIX.md) · [Native checks](STATE-RESTORE-2A-GROUP-C-B-NATIVE-WINDOWS-ACCEPTANCE.md)

## Existing serialized contracts

| Direct Traditional IRA facts | Existing V4 capture | Evidence used |
|---|---|---|
| Death before the first distribution year, either spouse election | Annual 8, `captureSpousalSuccessorOrdinary` | Original account occurrence, actual recipient, successor treatment, death-year restriction, spending and funding sources, separate minimum information if applicable, state decisions, Medicare, settlement and balances. |
| Death in or after the first distribution year, either election | Annual 9, `captureSpousalIraDeathYear` | Death-year IRA treatment, original and successor sources, RMD components, beneficiary obligations when applicable, projected balances, state decisions, Medicare and settlement. Selection of this format does not establish a decedent minimum. |
| Previously admitted expanded employer and Roth succession | Annual 22, unchanged | Requires the expanded facts, including employer obligations and designated Roth transfers. Neither direct profile supplies them. Relabeling either graph as 22 failed decoding. |

The changes are confined to selecting existing captures and recognizing V4/9 for frozen ownership and reporting alongside V4/8 and V4/22. No annual record, field definition, validation rule, historical codec, version number, migration, provenance format or rule resource changed. The four RMD candidates use 9 even when the decedent owes zero. T01 and T03 comparisons retained their own annual 16 and 21 contracts.

`CompleteProjectionSnapshot.replayIndependentTaxPolicy` decodes the frozen inputs, checks version and canonical document, executes the stored independent policy, compares provenance and the entire recaptured annual graph, then checks assets, summary and people. Historical reports resolve ownership from this verified result. V4 derives Owner-Accessible V1 from frozen facts through `appliesOwnerAccessibleSuccessors()`. The legacy suffix flag remains false. The disclosure was present for the young Owner and absent for the RMD cases. No legacy Florida execution or new authority is needed.

## Numerical checks

The fixtures start with two fully pretax $500,000 Traditional IRAs, no growth and $30,000 annual expenses. These checks use the application's existing assumptions. Dollar displays round to cents. The estimator retains its native precision.

- **Young Owner.** In 2027 the surviving spouse uses the original spouse IRA. In 2028 the original primary occurrence pays $30,000 spending and $2,918.51 tax funding attributed to the spouse. Michigan gives neither successor debit a deduction. RMD and Medicare remain zero.
- **First distribution year.** In 2035 after primary death only the living spouse owes $20,325.20. In 2036 the Owner minimum is $39,340.63 from the pooled prior December balances. With the Beneficiary election the successor amount is $32,966.93 and the spouse's own amount is $19,727.39. Michigan qualifies $19,727.39. Reverse death gives $35,460.99 successor and $18,243.58 original, with $18,243.58 qualifying.
- **Prior payment.** Both people are alive in 2035 in the later-death cases. They pay $39,220.88 in total. After spouse death on January 1, 2036 the living primary pays $18,815.95. The April 1 required beginning date has yet to arrive. There is no second charge for the deceased spouse. The $3,649.19 retained at the prior close is spent before a further $9,969.66 original IRA debit.
- **Independent checks.** Each year uses the preceding projected December 31 balances. The worksheets use Uniform Lifetime divisors 24.6, 23.7 and 22.9 for 2035–37, with separate Single Life divisors 14.1 and 13.3 when applicable in 2036–37. Owner pooling begins after death. Beneficiary evidence includes the beneficiary, first distribution year, prior balance, divisor and required amount. Joint filing continues through death. Single filing begins the following year. These older cases pay annual Medicare of $4,869.60 before death and $2,434.80 from death.
- **Cash.** Statutory, pre-projection and in-projection RMDs are distinct. Pre-projection amounts are zero here. The checks reconcile gross receipts, spending, tax funding, taxes, projected RMD cash, participant counts, retained cash and ending account balances. With zero return and no external income, opening assets less expenses, Medicare and taxes equal closing assets within one cent. State tax can change later balances.

## Observed verification

1. The production codec accepted all five Michigan documents and rejected 67 individual alterations across them. Checks cover removed or changed state evidence, Medicare, spurious NIIT, balances, recipient, wrong schema (8/9, 20, 22), missing successor treatment, funding, Michigan qualification, RMD paid and removed or altered beneficiary obligations. All five earlier C-A codec cases also passed.
2. `DetailedRetirementHistoryTest.directIraHistory` used the production controller for the five permanent profiles. Save As, capture Baseline, edit the last account by $100, recalculate, Save, fork with Save As, close via a new plan and reopen, then both saved Swaps preserved the expected role IDs, frozen inputs, annual values, policy, ledger and reports checked by the existing history helper. The C-A history and state matrix controls also passed.
3. `ProjectionPdfExportTest.directIraReportsFollowBothSavedSwaps` exercised five Michigan and Florida pairs. Both Results actions, **View PDF** and **Save PDF**, ran at three restored role selections per pair. The test compared extracted text and checked the selected projection, state, election, access date and ledger. These automated JavaFX checks do not constitute a native owner pass.
4. All 232 calculated matrix cells were checked using restored projections and the succession ledger. The other five stored-mode and preference combinations per successful cell matched the reference annual graph. The matrix does not imply 232 separate file and PDF walkthroughs.

The unchanged [Group C-A annual evidence](STATE-RESTORE-2A-GROUP-C-A-ANNUAL-EVIDENCE.md) remains applicable to the earlier cases. Existing true post-RBD controls were retained. Opening inherited accounts, new conversion permissions, altered employer obligations and unsupported state qualification remain outside this evidence.
