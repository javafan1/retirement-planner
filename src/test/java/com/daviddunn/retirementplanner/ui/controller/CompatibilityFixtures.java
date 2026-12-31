package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.*;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.*;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.*;
import static java.math.BigDecimal.ZERO;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Preserves CALC-COMPAT-A's synthetic name grammar. The register supplies IDs, never plan data. */
public final class CompatibilityFixtures {
    public static RetirementPlan planForResults(Path scratch, String id) throws IOException {
        return new CompatibilityFixtures(scratch).create(id).plan();
    }

    private static final Pattern UUID_TOKEN = Pattern.compile("(?i)[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}");
    private final Map<String, String> rates = new HashMap<>();
    private final Path scratch;
    private int sequence;

    CompatibilityFixtures(Path scratch) throws IOException {
        this.scratch = scratch;
        try (var stream = getClass().getResourceAsStream("/tax/basic-state-estimator-defaults.json")) {
            for (var state : new ObjectMapper().readTree(stream).required("states")) {
                var value = state.path("rate").path("suggestedPercent");
                if (value.isValueNode() && !value.isNull()) {
                    rates.put(state.required("code").asText(), value.asText());
                }
            }
        }
    }

    record Scenario(RetirementPlan plan, boolean enabled) { }

    Scenario create(String id) throws IOException {
        var parts = id.split("-");
        String route = parts[0];
        var state = StateTaxJurisdiction.valueOf(parts[1]);
        String profile = parts[2];
        var plan = build(profile, parts.length == 5 ? AccountType.valueOf(parts[3]) : null,
                parts.length == 5 ? AccountOwnership.valueOf(parts[4]) : PRIMARY);
        if (route.endsWith("null") && (profile.startsWith("scheduled") || profile.equals("strictSavings") || profile.equals("sixFamily")
                || profile.startsWith("positive") || profile.startsWith("reported") || profile.startsWith("all18"))) {
            // These historical builders supply a mode. The independent absent-field control omits it.
            plan.copyFinancialCalculationModeFrom(build("single", null, PRIMARY));
        }
        if (profile.startsWith("all18") || profile.startsWith("positive") || profile.equals("annuity")) {
            plan = stabilize(plan);
        }
        String code = route.substring(0, 3);
        boolean enabled = route.endsWith("ON") || Set.of("L02", "L04", "U02").contains(code);
        var assumptions = plan.getPlanningAssumptions();
        if (assumptions.getStateTaxAssumptions().jurisdiction() != state) {
            plan.setPlanningAssumptions(assumptions.withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
        }
        if (profile.equals("singleRegular")) {
            ArkansasRegularTaxOnlyTest.selectPolicy(plan,
                    ArkansasLowIncomePolicy.REGULAR_TAX_ONLY_LOW_INCOME_RELIEF_NOT_MODELED);
        }
        if (!route.startsWith("U") && !route.endsWith("null")) {
            boolean basic = route.endsWith("bas") || !route.endsWith("adv")
                    && Set.of("L01", "L02", "I01", "I03", "I04").contains(code);
            plan.setFinancialCalculationMode(basic ? FinancialCalculationMode.BASIC : FinancialCalculationMode.ADVANCED);
        }
        if (Set.of("I03", "I04", "L02").contains(code) && !profile.equals("noReview")) {
            var existing = plan.getBasicStateTaxEstimatorAssumptions();
            if (existing == null || existing.jurisdiction() != state || profile.startsWith("review")) {
                plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1,
                        profile.equals("reviewMismatch") ? FL : state, amount(rates.getOrDefault(state.name(), "4")),
                        ZERO, amount("100"), amount("100"), amount("100"), ZERO, false,
                        profile.equals("reviewDraft") ? BasicStateTaxEstimatorAssumptions.Review.DRAFT
                                : BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
            }
        }
        if (route.startsWith("I")) {
            var method = switch (code) {
                case "I01", "I02" -> StateIncomeTaxMode.OFF;
                case "I03", "I04" -> StateIncomeTaxMode.ESTIMATOR;
                case "I05", "I06" -> StateIncomeTaxMode.FIFTY_STATES;
                default -> throw new IllegalArgumentException(id);
            };
            var niit = Set.of("I02", "I04", "I06").contains(code) ? NiitCalculationMode.ON : NiitCalculationMode.OFF;
            plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(method, niit)));
        }
        return new Scenario(plan, enabled);
    }

    // Exactly the original encounter-order substitution, before applying route overrides.
    private RetirementPlan stabilize(RetirementPlan plan) throws IOException {
        var repository = new JsonRetirementPlanRepository();
        var path = scratch.resolve("synthetic" + sequence++ + ".json");
        repository.save(plan, path);
        var tokens = new LinkedHashMap<String, String>();
        String fixed = UUID_TOKEN.matcher(Files.readString(path)).replaceAll(match ->
                tokens.computeIfAbsent(match.group(), key ->
                        UUID.nameUUIDFromBytes(("fixed" + tokens.size()).getBytes(UTF_8)).toString()));
        Files.writeString(path, fixed);
        return repository.load(path);
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    private static LocalDate january(int year) {
        return LocalDate.of(year, 1, 1);
    }

    private static void add(RetirementPlan p, AccountType t, AccountOwnership o, String balance) {
        String name = "A" + p.getAccountPortfolio().getAccounts().size() + " " + t;
        var a = t.name().startsWith("INHERITED") ? AccountFactory.createInherited(t, name, o, amount(balance),
                new InheritedAccountInformation(january(1940), january(2023), BeneficiaryRelationship.CHILD))
                : AccountFactory.create(t, name, o, amount(balance));
        p.getAccountPortfolio().addAccount(a);
    }

    private static void pension(Person who, AccountOwnership o, boolean survivor, boolean classified) {
        var p = new Pension("Pension " + who.getIncomeSources().size(), o, january(2026), null, amount("3000"),
                ZERO, survivor ? amount("1500") : ZERO);
        if (classified) {
            p.setPlanClassification(PensionPlanClassification.DEFINED_BENEFIT_414J);
            p.setSourceOrigin(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN);
        }
        who.addIncomeSource(p);
    }

    private static void benefit(RetirementPlan p, String name) {
        boolean life = name.contains("Life");
        boolean lump = life || name.contains("Lump");
        boolean death = life || name.contains("Death") || name.contains("Full");
        boolean age = name.contains("Age");
        boolean spouse = name.contains("SpouseDies");
        var recipient = death && !spouse || name.contains("ToSpouse") ? PersonReference.SPOUSE : PersonReference.PRIMARY;
        var tr = death ? new Trigger(TriggerType.DEATH, null, spouse ? PersonReference.SPOUSE
                : PersonReference.PRIMARY, null) : age ? new Trigger(TriggerType.AGE, null,
                PersonReference.PRIMARY, 65) : new Trigger(TriggerType.FIXED_DATE, january(2026), null, null);
        p.setConditionalBenefits(List.of(new ConditionalBenefitDefinition(
                UUID.nameUUIDFromBytes(name.getBytes(UTF_8)), "Benefit",
                death && lump ? Category.DEATH_BENEFIT : Category.CONDITIONAL_INCOME, tr, recipient,
                lump ? PaymentPattern.ONE_TIME_LUMP_SUM : PaymentPattern.MONTHLY_RECURRING,
                amount(lump ? "10000" : "500"), null, null, null, null, ZERO,
                EscalationOrigin.FIRST_ELIGIBLE_PAYMENT_YEAR,
                life ? TaxCharacter.QUALIFIED_LIFE_INSURANCE_DEATH_PRINCIPAL_EXCLUDED
                        : TaxCharacter.FULLY_TAXABLE_ORDINARY_NON_PENSION,
                ReceiptDestination.HOUSEHOLD_RETAINED_NON_QUALIFIED_CASH,
                life ? LifeInsuranceQualification.PERSONAL_LIFE_PRINCIPAL_ONLY_V1 : null)));
    }

    private static void convert(RetirementPlan p, int year, String requested) {
        p.setRothConversionRequest(new RothConversionRequest(true, year, amount(requested),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
    }

    private static RetirementPlan build(String profile, AccountType t, AccountOwnership owner) {
        if (profile.equals("sixFamily")) return FederalOnlyExecutionTest.sixFamilyPostRbdPlan(true, false);
        if (profile.equals("strictSavings")) {
            var plan = FederalOnlyExecutionTest.originalSurvivorConversion(true, false);
            plan.getAccountPortfolio().addAccount(AccountFactory.create(SAVINGS,
                    "Synthetic joint reserve", JOINT, amount("10000")));
            return plan;
        }
        if (profile.equals("annuity")) return NonqualifiedAnnuityFinancialTest.fixture(true);
        if (profile.equals("missingElection")) {
            var p = MixedFederalRestorationTest.reportedMichigan(false);
            p.setPlanningAssumptions(p.getPlanningAssumptions().withEconomicAssumptions(
                    new EconomicAssumptions(ZERO, ZERO, ZERO, ZERO)));
            return p;
        }
        if (profile.equals("scheduledCutoff")) {
            return MixedFederalRestorationTest.scheduledIra(true, true, false, 1965, "246000");
        }
        if (profile.equals("scheduledSuccessor")) {
            var plan = EstimatorSuccessionTest.fill(true, TRADITIONAL_IRA, RothConversionStrategy.FILL_22_PERCENT_BRACKET);
            var portfolio = plan.getAccountPortfolio();
            portfolio.getAccounts().stream().filter(a -> a.getType() == ROTH_IRA && a.getOwnership() == PRIMARY)
                    .toList().forEach(portfolio::removeAccount);
            plan.setBasicStateTaxEstimatorAssumptions(null);
            return plan;
        }
        if (profile.equals("scheduledMissingEvidence")) {
            var plan = MixedFederalRestorationTest.spousalIra(false, false);
            plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
            return plan;
        }
        if (profile.startsWith("scheduled")) return MixedFederalRestorationTest.scheduledIra(
                !profile.contains("SpouseDies"), profile.endsWith("Ben"), false, 1970, "100000");
        if (profile.startsWith("all18")) return MixedFederalRestorationTest.mixed(!profile.contains("SpouseDies"),
                profile.endsWith("Ben"));
        if (profile.equals("cutoff")) return MixedFederalRestorationTest.cutoff();
        if (profile.equals("funded")) return MixedFederalRestorationTest.fundedSurvivor();
        if (profile.startsWith("reportedPrimaryDies")) {
            var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2033, "123000", "246000", false);
            if (profile.endsWith("Ben")) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
            for (var entry : plan.getHousehold().peopleByOwner().entrySet()) {
                var person = entry.getValue();
                var birth = LocalDate.of(entry.getKey() == PRIMARY ? 1962 : 1960, 6, 15);
                person.setBirthDate(birth);
                person.replaceIncomeSource(person.getIncomeSources().getFirst(), new SocialSecurityIncome(
                        "Own benefit", entry.getKey(), birth.plusYears(70), null, ZERO, 70, ZERO, 2033));
            }
            plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getType() == ROTH_IRA)
                    .forEach(a -> a.setCurrentBalance(amount("10000")));
            return plan;
        }
        if (profile.startsWith("reported")) return MixedFederalRestorationTest.reportedMichigan(profile.endsWith("Ben"));
        if (profile.startsWith("preRbd")) return MixedFederalRestorationTest.preRbd(profile.endsWith("Ben"));
        if (profile.equals("estCA")) return BasicEstimatedLiveProjectionTest.plan();
        if (profile.equals("indMI")) return IndependentTaxProjectionTest.pensionPlan(true);
        if (profile.equals("arizona")) {
            return BoundedNiitProjectionTest.fixture(CHECKING, "0", "0", true);
        }
        if (profile.startsWith("positive")) {
            var p = BoundedNiitProjectionTest.positiveNiitFixture();
            if (profile.contains("Clean")) {
                p.getAccountPortfolio().getAccounts().stream()
                        .filter(account -> account.getType() == BROKERAGE)
                        .forEach(account -> account.setCurrentBalance(ZERO));
            }
            if (profile.endsWith("Pension")) pension(p.getHousehold().getPrimaryPerson(), PRIMARY, false, false);
            if (profile.endsWith("Below")) p.setRothConversionRequest(null);
            return p;
        }
        boolean family = profile.startsWith("couple") || profile.contains("Dies") || profile.startsWith("success")
                || owner == SPOUSE || owner == JOINT;
        boolean death = profile.contains("Dies") || profile.startsWith("success");
        boolean old = profile.contains("Rmd") || profile.contains("Full");
        boolean modern = old && death && !profile.contains("Old");
        int first = modern ? 2034 : 2026;
        int birth = modern ? 1960 : old || profile.contains("Surplus") ? 1954 : profile.contains("Young") ? 1978 : 1961;
        var primary = new Person("Primary", "Sample", january(birth));
        var spouse = family ? new Person("Spouse", "Sample", january(birth)) : null;
        var h = new Household(primary, spouse);
        var econ = new EconomicAssumptions(profile.contains("Grow") ? amount(".04") : ZERO, ZERO, ZERO, ZERO);
        if (death) econ = econ.withSpousalInheritance(new SpousalInheritanceAssumption(profile.endsWith("Ben")
                ? SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY
                : SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER));
        var mortal = death ? new DeathScenarioAssumptions(profile.contains("SpouseDies")
                ? DeathScenario.SPOUSE_DIES : DeathScenario.PRIMARY_DIES, first + (profile.contains("Late") ? 3
                : profile.contains("Post") ? 2 : 1)) : null;
        var filing = family ? FilingStatus.MARRIED_FILING_JOINTLY : FilingStatus.SINGLE;
        if (profile.contains("file")) filing = FilingStatus.valueOf(profile.split("file")[1]);
        var pa = new PlanningAssumptions(econ, new TaxAssumptions(ZERO, ZERO, ZERO, ZERO, filing, amount(".25")),
                new WithdrawalAssumptions(WithdrawalStrategyType.TAXABLE_FIRST), mortal, profile.contains("Late")
                ? 5 : death ? 4 : 2, january(first), StateTaxAssumptions.simplified(MI));
        var p = new RetirementPlan(h, new AccountPortfolio(), pa);
        if (!profile.contains("Retain") && !profile.contains("Surplus") && !profile.contains("Zero"))
                h.addExpense(new Expense("Spending", amount(profile.contains("High") ? "90000"
                : profile.contains("TaxFund") ? "60000" : "30000")));
        if (t != null) {
            add(p, t, owner, profile.contains("Zero") ? "0" : "500000");
            if (profile.contains("Zero")) add(p, CHECKING, PRIMARY, "400000");
        } else if (profile.contains("NoExposure")) add(p, TRADITIONAL_IRA, death
                && profile.contains("PrimaryDies") ? SPOUSE : PRIMARY, "500000");
        else if (profile.contains("Cash") || profile.contains("Retain")) add(p, CHECKING, PRIMARY, "500000");
        else {
            add(p, TRADITIONAL_IRA, PRIMARY, "500000");
            if (family) add(p, TRADITIONAL_IRA, SPOUSE, "500000");
        }
        if (profile.contains("Broker") || profile.contains("Full")) add(p, BROKERAGE, family ? JOINT : PRIMARY, "100000");
        if (profile.contains("Full")) add(p, CHECKING, JOINT, "100000");
        if (profile.contains("Reserve")) add(p, CHECKING, JOINT, "200000");
        if (profile.contains("Destination")) add(p, ROTH_IRA, owner == PRIMARY ? SPOUSE : PRIMARY, "50000");
        if (profile.contains("Combo")) add(p, TRADITIONAL_IRA, owner == PRIMARY ? SPOUSE : PRIMARY, "250000");
        if (profile.contains("SecondIRA")) add(p, ROLLOVER_IRA, PRIMARY, "150000");
        if (profile.contains("Employer")) {
            add(p, TRADITIONAL_401K, PRIMARY, "200000");
            add(p, TRADITIONAL_403B, PRIMARY, "150000");
        }
        if (profile.contains("FundingConvert")) add(p, TRADITIONAL_IRA, PRIMARY, "500000");
        if (profile.contains("Roth") || profile.contains("Convert") || profile.contains("Full")) {
            add(p, ROTH_IRA, PRIMARY, "50000");
            if (family) add(p, ROTH_IRA, SPOUSE, "50000");
        }
        if (profile.contains("Convert") || profile.contains("Full")) convert(p, profile.contains("Rmd") || death
                ? first + 1 : first, profile.contains("Both") ? "550000" : "25000");
        if (profile.contains("Sched")) p.setRothConversionRequest(new RothConversionRequest(true, first + 1,
                amount("25000"), null, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, first + 3, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        if (profile.contains("Closed") || profile.contains("Available")) {
            var availability = profile.contains("Closed")
                    ? new EmployerRothConversionAvailability(EmployerRothConversionAvailability.Status.NOT_YET_AVAILABLE, 2030)
                    : new EmployerRothConversionAvailability(EmployerRothConversionAvailability.Status.AVAILABLE, null);
            p.getAccountPortfolio().getAccounts().getFirst().setRothConversionAvailability(availability);
        }
        if (profile.contains("Pension") || profile.contains("Full") && !profile.contains("NoPen")
                || profile.contains("Retain") || profile.contains("TaxFund")) {
            if (!profile.contains("SpouseOnly")) pension(primary, PRIMARY, profile.contains("Surv")
                || profile.contains("Full"), profile.contains("Class"));
            if (profile.contains("Multi") || profile.contains("TaxFund")) pension(primary, PRIMARY, false, false);
            if (family && (profile.contains("Both") || profile.contains("Full") || profile.contains("SpouseOnly")))
                pension(spouse, SPOUSE, profile.contains("Surv") || profile.contains("Full"), false);
        }
        if (profile.contains("SS") || profile.contains("Full") || profile.contains("Surplus")) {
            primary.addIncomeSource(new SocialSecurityIncome("SS", PRIMARY, january(birth + 67), null,
                amount("1500"), 67, ZERO));
            if (family) spouse.addIncomeSource(new SocialSecurityIncome("SS2", SPOUSE, january(birth + 67), null,
                amount("1200"), 67, ZERO));
        }
        if (profile.contains("Cond") || profile.contains("Full") && !profile.contains("NoBenefit")) benefit(p, profile);
        return p;
    }
}
