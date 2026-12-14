# Aledrix calculation compatibility · CALC-COMPAT-A

**Owner reference · 13 December 2026 · working tree over R4D.** [Filter the scenario CSV](ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv) or [inspect admission evidence](ALEDRIX-CALCULATION-ADMISSION-AUDIT.md). The audit reflects the 13 December build. [R4E-D](./R4E-D-COMBINED-RESTORATION-CERTIFICATION-AND-CHECKPOINT.md) records subsequent owner acceptance and the bounded certification scope. Pending labels in the original register refer to audit time.

## Where to start

**L01 has the widest ordinary and survivor coverage in this sample.** L03 adds recognized-source federal NIIT and handles the all-18 portfolio, including Brokerage funding. An ordinary pension or taxable conditional receipt can stop L03 even when income is low. Turning on state tax changes admission substantially. L02 works for the narrow reviewed single-person case in every residence. L04 accepts ordinary profiles in 20 states plus a qualifying Arkansas case. A registered state by itself does not establish compatibility with a particular household.

**Independent policies require special care.** All six survive storage. Five calculated at least one case through the controller. The desktop can display them but the fresh Results action produced no new independent snapshot in the Michigan probe. Do not substitute a legacy route for an independent choice. I05 can tax Michigan pension income with federal NIIT OFF.

| ID | Mode if legacy · state · federal NIIT | Inputs | Calculated | Refused | Errors |
| --- | --- | --- | --- | --- | --- |
| L01 | Basic · OFF · unmodeled | 564 | 451 | 110 | 3 |
| L02 | Basic · estimator · unmodeled | 278 | 74 | 202 | 2 |
| L03 | Advanced · OFF · modeled | 564 | 356 | 205 | 3 |
| L04 | Advanced · detailed · modeled | 851 | 292 | 559 | 0 |
| I01 | OFF · OFF | 103 | 85 | 18 | 0 |
| I02 | OFF · ON | 103 | 28 | 75 | 0 |
| I03 | Estimator · OFF | 107 | 17 | 90 | 0 |
| I04 | Estimator · ON | 103 | 0 | 103 | 0 |
| I05 | FIFTY_STATES · OFF | 123 | 50 | 73 | 0 |
| I06 | FIFTY_STATES · ON | 123 | 25 | 98 | 0 |
| U01 | Implicit · OFF · unmodeled | 4 | 4 | 0 | 0 |
| U02 | Implicit · ordinary detailed · unmodeled | 128 | 107 | 21 | 0 |

These are workload counts. Different routes received different stress tests. The independent counts include deliberate mismatches. U01/U02 are legacy inputs with no stored mode. Each P below means **PASS** for execution of that input only. R means **REFUSE**, ? means **UNVERIFIED**, – means **N/A**. A mixture is **CONDITIONAL**. ERR means an execution error. No **REGRESSION** was established in the paired runs. A refusal can be a restoration gap. The CSV separates intent, observed admission, financial evidence and restriction. Unless stated otherwise the state is Michigan. Use route-state-profile as the lookup key, including the CSV alias column.

## Master matrix

| Profile | L01 | L02 | L03 | L04 | I01 | I02 | I03 | I04 | I05 | I06 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| single | P | P | P | P | P | P | P | R | P | P |
| singleRoth | P | R | P | P | P | P | R | R | P | P |
| singleSS | P | R | P | P | P | P | R | R | P | P |
| singlePension | P | P | R | R | P | R | P | R | P | R |
| singlePensionSS | P | R | R | R | P | R | R | R | P | R |
| singleRmd | P | P | P | P | P | P | P | R | P | P |
| singleRmdPension | P | P | R | R | P | R | P | R | P | R |
| singleConvert | P | R | P | P | P | P | R | R | P | P |
| singleRmdConvert | P | R | P | P | P | P | R | R | P | P |
| singleRmdSecondIRA | P | R | P | P | P | P | R | R | P | P |
| singleRmdEmployerConvert | P | R | P | P | P | P | R | R | P | P |
| couple | P | R | P | P | P | P | R | R | P | P |
| coupleBothPension | P | R | R | R | P | R | R | R | P | R |
| coupleBothConvert | P | R | P | P | P | P | R | R | P | P |
| singleBroker | P | R | P | R | P | R | R | R | R | R |
| singleCash | P | P | P | P | P | P | P | R | P | P |
| singleCashGrow | P | P | P | R | P | R | P | R | P | R |
| singleSurplusGrow | P | R | R | R | P | R | R | R | P | R |
| singleSurplusGrowBroker | P | R | P | R | P | R | R | R | R | R |
| singleCondDate | P | R | R | R | P | R | R | R | P | R |
| positiveClean | P | R | P | R | P | P | R | R | R | R |
| couplePrimaryDiesNoExposure | P | R | P | P | P | P | R | R | P | P |
| couplePrimaryDiesRmd | P | R | P | R | P | R | R | R | R | R |
| reportedOwner | P | R | P | R | P | R | R | R | R | R |
| all18Owner | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesFullOwner | R | R | R | R | R | R | R | R | R | R |
| couplePrimaryDiesFullNoBenefitNoPenSchedOwner | P | R | P | R | P | R | R | R | R | R |

The first row has one $500,000 Traditional IRA and $30,000 annual expenses. Adding a pension, a positive Brokerage position, a real benefit payment or deceased-owned exposure tests different gates. The final two profiles are stress cases with Social Security, two owners, Roth and pretax accounts, cash, Brokerage, a death and conversion. The last removes pensions and conditional income and uses versioned scheduling. Several changes separate those rows. Use the incremental cases below to isolate the trigger.

## Legacy decisions

### L01 · Basic · OFF · unmodeled

Best starting point for ordinary pension plus federal retirement. Income classification and survivor-source limits still apply. No modeled NIIT.

| MI profile | Status | First binding result or authority |
| --- | --- | --- |
| single | P | V2 / schema 16 |
| singlePension | P | V2 / schema 16 |
| singleRmdSS | P | V2 / schema 16 |
| singleConvert | P | V2 / schema 16 |
| singleBroker | P | V2 / schema 16 |
| couplePrimaryDiesNoExposure | P | V2 / schema 16 |
| reportedBen | P | V2 / schema 16 |
| all18Owner | P | V2 / schema 20 |

### L02 · Basic · estimator · unmodeled

Use an accepted estimate for this residence. A valid rate alone cannot admit marriage, positive Social Security, conversions, conditional benefits or an unsupported account.

| MI profile | Status | First binding result or authority |
| --- | --- | --- |
| single | P | V3 / schema 21 |
| singlePension | P | V3 / schema 21 |
| singleRmdSS | R | Basic funding requires matching annual rules and income before tax funding, with Social Security and NIIT outside this proof. |
| singleConvert | R | Basic estimated state tax does not yet support Roth conversions or bracket fill. |
| singleBroker | R | Basic estimated state tax does not yet support account type Brokerage or its ownership. |
| couplePrimaryDiesNoExposure | R | Basic estimated state tax currently supports single-person plans only. |
| reportedBen | R | Basic estimated state tax currently supports single-person plans only. |
| all18Owner | R | Basic estimated state tax currently supports single-person plans only. |

### L03 · Advanced · OFF · modeled

Use for the restored mixed federal case. The federal receipt can be zero or positive. Bounded exclusions leave unknown Brokerage gains and certain growth outside the recognized base.

| MI profile | Status | First binding result or authority |
| --- | --- | --- |
| single | P | V2 / schema 16 |
| singlePension | R | This annuity-enabled calculation cannot establish complete NIIT treatment: Generic pension inputs cannot establish federal qualified-plan exclusion from NIIT. Original inputs and previous results are preserved. |
| singleRmdSS | P | V2 / schema 16 |
| singleConvert | P | V2 / schema 16 |
| singleBroker | P | V9 / schema 16 |
| couplePrimaryDiesNoExposure | P | V2 / schema 16 |
| reportedBen | P | V5 / schema 16 |
| all18Owner | P | V9 / schema 20 |

### L04 · Advanced · detailed · modeled

Check the state table and income qualifications first. Shared NIIT and succession gates can refuse before any state annual tax is settled. A zero-tax detailed state still uses this path.

| MI profile | Status | First binding result or authority |
| --- | --- | --- |
| single | P | V2 / schema 1 |
| singlePension | R | This annuity-enabled calculation cannot establish complete NIIT treatment: Generic pension inputs cannot establish federal qualified-plan exclusion from NIIT. Original inputs and previous results are preserved. |
| singleRmdSS | P | V2 / schema 1 |
| singleConvert | P | V2 / schema 1 |
| singleBroker | R | This annuity-enabled calculation cannot establish complete NIIT treatment: Brokerage assets have no supported realized-gain/basis attribution in this annuity release. Original inputs and previous results are preserved. |
| couplePrimaryDiesNoExposure | P | V2 / schema 1 |
| reportedBen | R | Spousal IRA RMD treatment unavailable (2033). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family. |
| all18Owner | R | Spousal IRA RMD treatment unavailable (2040). A deceased-owned Traditional IRA requires certified retirement treatment. The selected inheritance route does not support this account family. |

**Implicit legacy mode.** On the same single Michigan household U02 shows Basic, enters ordinary state calculation with no NIIT and produces $0 state tax in year one (V2, schema 1). L02 uses V3, schema 21 and produces $1,535.32. U01 accepts the four sampled OFF profiles. Explicit Basic is a material choice. The global preference applies across legacy plans. A plan-level residence remains stored even when OFF.

## Independent policy · persisted options and controller access

| ID | Save/Open | Required profile in test | MI single | Global ON | Implicit | Opposite explicit | Pension | MI all 18 | Fresh desktop |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| I01 | PASS | Basic | P | P | R | R | P | P | no snapshot |
| I02 | PASS | Advanced | P | P | R | R | R | R | no snapshot |
| I03 | PASS | any tested | P | P | P | P | P | R | no snapshot |
| I04 | PASS | unavailable | R | R | R | R | R | R | no snapshot |
| I05 | PASS | Advanced | P | P | R | R | P | R | no snapshot |
| I06 | PASS | Advanced | P | P | R | R | R | R | no snapshot |

I01 uses Basic federal capability. I02 requires Advanced but cannot inherit the whole L03 bounded route. I03 retains estimator admission even with an Advanced or absent legacy field. I04 explicitly refuses. I05 and I06 require Michigan and Advanced, and block positive Brokerage. Other sampled production states refused both detailed independent requests. A new independent policy cannot be authored from the compatibility display. The shared preference remains editable for legacy plans. Repeating the MI single and pension cases across both preference positions left each independent outcome unchanged.

## Account registry and ledger

Each cell below reads **L01 L02 L03 L04** in order. Positive, zero, growth and tax cases are primary-owned. Zero adds separate checking. Spouse and joint add a second person. Minimum uses an older owner. Convert includes a same-owner Roth destination. Tax uses two pensions, so a refusal there can be an income issue. Fund uses a separate conversion to generate taxes for liquid accounts. Succession uses the cited probe key below. All accepted probes queried the production ledger. Exact activity, funding and annual outcomes are in the CSV.

| AccountType | Positive | Zero | Spouse | Joint | 4% growth | Tax | Fund | Minimum | Convert | Succession |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TRADITIONAL_IRA | P P P P | P P P P | P R P P | – | P P P P | P P R R | – | P P P P | P R P P | P ? P R |
| SEP_IRA | P R P R | P R P R | P R P R | – | P R P R | P R R R | – | P R P R | P R P R | P ? P R |
| SIMPLE_IRA | P R P R | P R P R | P R P R | – | P R P R | P R R R | – | P R P R | P R P R | P ? P R |
| ROLLOVER_IRA | P R P P | P R P P | P R P P | – | P R P P | P R R R | – | P R P P | P R P P | P ? P R |
| TRADITIONAL_401K | P R P P | P R P P | P R P P | – | P R P P | P R R R | – | P R P P | P R P P | P ? P R |
| TRADITIONAL_403B | P R P P | P R P P | P R P P | – | P R P P | P R R R | – | P R P P | P R P P | P ? P R |
| TRADITIONAL_GOVERNMENTAL_457B | P R P R | P R P R | P R P R | – | P R P R | P R R R | – | P R P R | P R P R | P ? P R |
| ROTH_IRA | P R P P | P R P P | P R P P | – | P R P P | P R R R | – | – | – | R ? R R |
| ROTH_401K | P R P P | P R P P | P R P P | – | P R P P | P R R R | – | – | – | R ? R R |
| ROTH_403B | P R P R | P R P R | P R P R | – | P R P R | P R R R | – | – | – | R ? R R |
| ROTH_GOVERNMENTAL_457B | P R P R | P R P R | P R P R | – | P R P R | P R R R | – | – | – | R ? R R |
| BROKERAGE | P R P R | P R P P | P R P R | P R P R | P R P R | P R R R | P R P R | – | – | P ? P R |
| CHECKING | P P P P | P P P P | P R P P | P R P P | P P P R | P P R R | P R P P | – | – | P ? P P |
| SAVINGS | P P P P | P P P P | P R P P | P R P P | P P P R | P P R R | P R P P | – | – | P ? P P |
| CERTIFICATE_OF_DEPOSIT | P R P P | P R P P | P R P P | P R P P | P R P R | P R R R | P R P P | – | – | P ? P P |
| MONEY_MARKET | P R P P | P R P P | P R P P | P R P P | P R P R | P R R R | P R P P | – | – | P ? P P |
| TREASURY_BILLS | P R P P | P R P P | P R P P | P R P P | P R P R | P R R R | P R P P | – | – | P ? P P |
| TAXABLE_OTHER | P P P P | P P P P | P R P P | P R P P | P P P R | P P R R | P R P P | – | – | P ? P P |
| INHERITED_TRADITIONAL_IRA | R R R R | P R P P | R R R R | – | R R R R | R R R R | – | – | – | R ? R R |
| INHERITED_ROTH_IRA | R R R R | P R P P | R R R R | – | R R R R | R R R R | – | – | – | R ? R R |

The first 18 are the original inventory. The last two are separate inherited-opening probes. Positive exposure refused, even though an empty record can pass. L02 succession cells marked ? were not individually repeated after the marriage gate. IRA succession here includes a reserve, employer pretax uses a later death and survivor IRA, designated Roth uses a destination without confirmation, others use commencement-year death. A failed standalone Roth case can coexist with a passing fully configured mixed plan. Joint survivorship on the seven liquid products is separate from a Traditional election.

- All seven pretax types in L03 produced positive ordinary minima. For employer conversions AVAILABLE executed and NOT_YET_AVAILABLE until 2030 admitted with $0 converted. A closed conversion does not block ordinary spending. No lifetime owner minimum applies to the modeled Roth group. Qualified Roth distributions and cash principal are separate from ordinary pretax withdrawals.
- The all-18 case has 20 occurrences, including two Traditional 403(b) accounts. The ledger distinguishes death-year RMD, restriction, survivor treatment and Roth transfers. Neither inherited-opening product belongs in the 18.
- Funding is observable separately from total withdrawals. In the funded survivor control Brokerage paid $12,434.80 spending and $2,840 federal tax in 2040. The positive NIIT case separately exercises Brokerage funding with $218.88 NIIT. No sale basis is inferred.

## Pension, annuity and conditional income

| Profile | L01 | L02 | L03 | L04 | I01 | I02 | I03 | I04 | I05 | I06 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| singlePension | P | P | R | R | P | R | P | R | P | R |
| singlePensionClass | P | P | R | R | P | R | P | R | P | R |
| singleMultiPension | P | P | R | R | P | R | P | R | P | R |
| coupleSpouseOnlyPension | P | R | R | R | P | R | R | R | P | R |
| coupleBothPension | P | R | R | R | P | R | R | R | P | R |
| couplePrimaryDiesPension | P | R | R | R | P | R | R | R | R | R |
| couplePrimaryDiesPensionSurv | P | R | R | R | P | R | R | R | R | R |
| coupleSpouseDiesBothPensionSurv | P | R | R | R | P | R | R | R | R | R |
| couplePrimaryDiesNoExposurePensionSurv | P | R | R | R | P | R | R | R | P | R |
| singleRmdPensionConvert | P | R | R | R | P | R | R | R | P | R |
| singleCondAge | P | R | R | R | P | R | R | R | P | R |
| singleCondDate | P | R | R | R | P | R | R | R | P | R |
| singleCondLump | P | R | R | R | P | R | R | R | P | R |
| coupleCondToSpouse | P | R | R | R | P | R | R | R | P | R |
| couplePrimaryDiesCondDeath | R | R | R | R | R | R | R | R | R | R |
| coupleSpouseDiesCondDeathLump | R | R | R | R | R | R | R | R | R | R |
| couplePrimaryDiesNoExposureCondDeath | P | R | R | R | P | R | R | R | P | R |
| coupleSpouseDiesNoExposureCondDeath | P | R | R | R | P | R | R | R | P | R |
| couplePrimaryDiesCondLife | R | R | R | R | R | R | R | R | R | R |
| couplePrimaryDiesNoExposureCondLife | P | R | P | P | P | P | R | R | P | P |
| positiveClean | P | R | P | R | P | P | R | R | R | R |
| positiveCleanBelow | P | R | P | R | P | P | R | R | R | R |

Ordinary pension starts at $3,000/month. L01 primary death changed annual receipts from $36,000 to zero for single life and to $18,000 under the survivor amount. Class adds an employer 414(j) defined-benefit fact. It does not prove the federal NIIT exclusion. Pension origin and legal classification are separate. No general public-pension classification was inferred from a name.

Fixed date, age and death are the actual benefit triggers. Monthly recurring and one-time lump sum are payment patterns. Date at opening approximates unconditional recurrence. Death can direct payment to the other spouse. Life is specifically qualified personal death principal. The fixed-exclusion commercial annuity is a different source (positiveClean). No unrestricted nontaxable toggle, additional generic conditional pension type or comprehensive insurance model was assumed. See the audit for evidence gaps.

## Succession and conversion timing

| Profile | L01 | L02 | L03 | L04 | I01 | I02 | I03 | I04 | I05 | I06 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| couple | P | R | P | P | P | P | R | R | P | P |
| coupleRmd | P | R | P | P | P | P | R | R | P | P |
| couplePrimaryDiesYoung | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesNoExposure | P | R | P | P | P | P | R | R | P | P |
| coupleSpouseDiesNoExposure | P | R | P | P | P | P | R | R | P | P |
| couplePrimaryDiesOldRmd | R | R | R | R | R | R | R | R | R | R |
| couplePrimaryDiesRmd | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesRmdBen | P | R | P | R | P | R | R | R | R | R |
| coupleSpouseDiesRmdBen | P | R | P | R | P | R | R | R | R | R |
| coupleSpouseDiesRmdPost | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesRmdConvert | R | R | R | R | R | R | R | R | R | R |
| couplePrimaryDiesRmdConvertSched | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesRmdConvertSchedBen | P | R | P | R | P | R | R | R | R | R |
| coupleSpouseDiesRmdConvertSched | P | R | P | R | P | R | R | R | R | R |
| coupleSpouseDiesRmdConvertSchedBen | P | R | P | R | P | R | R | R | R | R |
| couplePrimaryDiesFullNoBenefitSchedOwner | P | R | R | R | P | R | R | R | R | R |
| coupleSpouseDiesFullNoBenefitNoPenSchedBen | P | R | P | R | P | R | R | R | R | R |
| coupleSpouseDiesFullSchedBen | R | R | R | R | R | R | R | R | R | R |
| all18Ben | P | R | P | R | P | R | R | R | R | R |

Young is a death at 49. Modern Rmd death is January 2035 at first distribution age. Post is January 2036, after that year but before the April required beginning date. Late is January 2037. Death timing, eligible survivor balance, funding authorization and election must be considered together. An exposed account and a death with only survivor assets produce different results.

| Florida control | L01 | L03 | First-year RMD / conversion (L03) |
| --- | --- | --- | --- |
| all18Owner | P | P | 72000 / 0 |
| all18Ben | P | P | 72000 / 0 |
| all18SpouseDiesOwner | P | P | 72000 / 0 |
| all18SpouseDiesBen | P | P | 72000 / 0 |
| preRbdOwner | P | P | 0 / 0 |
| preRbdBen | P | P | 0 / 0 |
| cutoff | P | P | 50000 / 0 |
| funded | P | P | 40000 / 20000 |
| positive | P | P | 0 / 294240 |
| positiveBelow | P | P | 0 / 0 |
| positivePension | P | R | – |

Pre-RBD survivor minimum first reaches $15,000 in 2037 for Owner and 2035 for Beneficiary. The permanent-stop control executes zero conversion at the minimum cutoff. A survivor may still convert eligible own funds when a beneficiary asset is ineligible. In the L03 scheduled mixed case without benefits or pensions, the survivor converts $25,000 in the death year, the filing status remains joint then switches to single the following year.

## Residence and state coverage

Each OFF pair is L01 then L03. Every state received all four OFF probes. The age-independent fixed-date taxable receipt refused on L03 in every state. The annual vectors or refusal were identical within each OFF column across all 50 residences. No state-tax prerequisite or nonzero state tax appeared on an admitted OFF run. Residence remains part of the plan and evidence.

The estimator column is actual L02 execution for one reviewed single profile. Percentages use catalog flat or zero values, or **4% test input** where a rate must be supplied. The final review column lists catalog fields only. All estimates require plan review. A zero estimate differs from OFF. The detailed column is L04 at $30,000 spending. A dash under implementation means no production route here.

| Residence | OFF IRA | OFF cash growth | OFF mixed | OFF receipt | L02 | Rate % | Catalog review fields | Detailed implementation | L04 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| AK Alaska | P P | P P | P P | P R | P | 0 | none | zero | P |
| AL Alabama | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| AR Arkansas | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | controlled | R |
| AZ Arizona | P P | P P | P P | P R | P | 2.5 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| CA California | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| CO Colorado | P P | P P | P P | P R | P | 4.4 | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| CT Connecticut | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| DE Delaware | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| FL Florida | P P | P P | P P | P R | P | 0 | none | zero | P |
| GA Georgia | P P | P P | P P | P R | P | 5.19 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| HI Hawaii | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| IA Iowa | P P | P P | P P | P R | P | 3.8 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| ID Idaho | P P | P P | P P | P R | P | 5.3 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| IL Illinois | P P | P P | P P | P R | P | 4.95 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| IN Indiana | P P | P P | P P | P R | P | 3 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| KS Kansas | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| KY Kentucky | P P | P P | P P | P R | P | 4 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| LA Louisiana | P P | P P | P P | P R | P | 3 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| MA Massachusetts | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| MD Maryland | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| ME Maine | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| MI Michigan | P P | P P | P P | P R | P | 4.25 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| MN Minnesota | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| MO Missouri | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| MS Mississippi | P P | P P | P P | P R | P | 4.4 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| MT Montana | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| NC North Carolina | P P | P P | P P | P R | P | 4.25 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| ND North Dakota | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| NE Nebraska | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| NH New Hampshire | P P | P P | P P | P R | P | 0 | none | zero | P |
| NJ New Jersey | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| NM New Mexico | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| NV Nevada | P P | P P | P P | P R | P | 0 | none | zero | P |
| NY New York | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| OH Ohio | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| OK Oklahoma | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| OR Oregon | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| PA Pennsylvania | P P | P P | P P | P R | P | 3.07 | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| RI Rhode Island | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| SC South Carolina | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| SD South Dakota | P P | P P | P P | P R | P | 0 | none | zero | P |
| TN Tennessee | P P | P P | P P | P R | P | 0 | none | zero | P |
| TX Texas | P P | P P | P P | P R | P | 0 | none | zero | P |
| UT Utah | P P | P P | P P | P R | P | 4.5 | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| VA Virginia | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | ordinary | P |
| VT Vermont | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| WA Washington | P P | P P | P P | P R | P | 0 | none | – | R |
| WI Wisconsin | P P | P P | P P | P R | P | 4 test | RATE, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| WV West Virginia | P P | P P | P P | P R | P | 4 test | RATE, SOCIAL_SECURITY, PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS, DEDUCTION | – | R |
| WY Wyoming | P P | P P | P P | P R | P | 0 | none | zero | P |

The catalog has 14 flat defaults, 9 zero assumptions and 27 user rates. Test inclusions were 100% pretax, pension and conversion, 0% Social Security, zero deduction without indexing. These inputs test routing. They are not suggested tax rates. Promotion to a detailed state requires a production path. Washington demonstrates that a zero estimator reference alone is insufficient.

### Detailed profiles by production state

Left to right within each group, P or R refers to the following probes.

- **Ordinary** covers IRA, high spending, Social Security, RMD, RMD with Social Security, conversion and married both alive.
- **Sources** covers pension, pension plus RMD and conversion, Brokerage, cash growth and taxable fixed-date income under L04.
- **Death** covers survivor pension without deceased IRA, primary IRA death at first minimum, spouse IRA death the next year, mixed succession and qualified life principal without retirement exposure.
- **Implicit** covers U02 pension, employer DB pension, survivor pension, taxable fixed-date benefit and Brokerage. This diagnostic isolates some shared NIIT gates. It is not an independent policy.
- **NIIT+** uses the fixed-exclusion annuity and conversion with zero opening Brokerage. Each P yielded $218.88. **Independent** uses I05 then I06 ordinary IRA.

| State | Ordinary | Sources | Death | Implicit | NIIT+ | Independent | Scope or qualification to check |
| --- | --- | --- | --- | --- | --- | --- | --- |
| AK | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| AL | P P P P P P P | R R R R R | R R R R P | R P R P P | P | R R | Unknown defined benefit vs contribution fails. Employer DB passed U02. |
| AR | R P R R R R R | R R R R R | R R R R R | R R R R P | R | R R | Controlled regular-tax funding, low-income qualification and pension origin |
| AZ | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Filing deduction and distribution character. AZ conversion control passed. |
| FL | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| GA | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Age, retirement income and source attribution |
| IA | P P P P P P P | R R R R R | R R R R R | R R R R R | R | R R | Retirement qualification and basis. Generic and 414(j) pension failed. |
| IL | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Federally taxable qualifying retirement income and exemptions |
| KY | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Retirement exclusion limit and pension source |
| MI | P P P P P P P | R R R R R | R R R R P | P P P P P | R | P P | Michigan adapter, filing status and retirement subtraction. Independent detailed allowed here only. |
| MS | P P P P P P P | R R R R R | R R R R P | P P P P P | R | R R | Distribution qualification. Fixed annuity example refused. |
| NC | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Federal starting income and supported retirement sources |
| NH | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| NV | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| OK | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Retirement source and exclusion eligibility |
| PA | P P P P P P P | R R R R R | R R R R R | R R R R R | R | R R | Participant qualification and distribution basis. Generic and 414(j) pension failed. |
| SD | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| TN | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| TX | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |
| VA | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Age and income deduction inputs |
| WY | P P P P P P P | R R R R R | R R R R P | P P P P P | P | R R | Shared no-general-tax calculator. Shared guards still apply. |

Every registered state passed the $90,000 ordinary and older RMD profiles. Arkansas refused the lower baseline on unresolved low-income qualification. All 21 refused the tested L04 exposed IRA and mixed cases. Diagnostics differ by path. Generic pension, taxable conditional income, Brokerage and cash growth encounter shared federal source or Arkansas gates, so those refusals do not establish missing state formulas. Per-state direct product permutations beyond the all-18 test are unverified outside Michigan. Use CSV refusal source and message for the first blocker in each profile.

## What to retain and what to revisit

**Keep the safeguards.** Require valid reviewed matching assumptions, an election where needed, authorization for the modeled transfer, an eligible receiver, known source treatment and adequate accessible funding. Do not convert a beneficiary asset, infer a Brokerage gain or treat a missing state computation as zero. Unsupported inherited openings require distinct distribution treatment.

**Restoration work.** First review the federal retained-growth selection gap, restricted survivor combinations, supported schedules and pension-source evidence. Then review the estimator household, receipt and funding gates, followed by state integration and independent desktop dispatch. The audit found no P0 loss against R4D. Additional statutory accuracy, other cohorts, every public pension, every conditional end rule, source-by-source survivor conversions, all pair combinations, replay of every new synthetic case and native behavior remain unverified.

## Short owner-operated Windows check

Use disposable copies in [the existing acceptance directory](target/r4ec/acceptance/). Record and restore the global preference. File → Open the named input.json, View → Planning Mode & State Taxes, verify residence and mode, Apply if edited, then Results Summary → Recalculate Projection. Check that a new result belongs to that run. Keep the prior historical result separate.

1. **all18-owner** in Florida, Basic OFF then Advanced OFF. Expect both to calculate with $72,000 RMD and $4,280 federal tax in 2040. Repeat Advanced OFF with **all18-beneficiary** and inspect survivor ledger differences.
2. **basic-estimator** in California, Basic estimator, retain accepted 4%. Expect $1,800.95 state tax. On a separate mixed married copy expect the estimator to refuse after review.
3. **advanced-arizona** with detailed calculations. Expect federal $5,020 and state $1,097.50.
4. **positive-niit** Advanced OFF. Expect $218.88 NIIT and $49,686.88 total federal tax. **funded-owner** Advanced OFF should show the Brokerage withdrawals described above.
5. **michigan-reported-owner** and **michigan-reported-beneficiary** Advanced detailed. Expect 2033 refusal without fallback. Deliberately choose Advanced OFF, retain Michigan and expect a completed projection.
6. Open [independent Michigan](target/ui-mode-a/independent-michigan-niit-off.json). Expect detailed Michigan and NIIT OFF, locked legacy controls and preserved policy after changing the global preference. Watch for the observed fresh calculation gap. A saved result alone does not prove fresh execution. Reopen a legacy copy to verify the preference and restore its original value.

These are proposed checks. No owner acceptance or certification is recorded by this audit.
