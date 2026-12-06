package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.benefit.*;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.EffectiveHouseholdDeathView;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.persistence.GovernmentRulesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;

import static com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.*;
import static com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEvaluationException.Reason.*;
import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxEstimatorTest {
    private static final int START = 2026;
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final StateTaxJurisdiction MI = StateTaxJurisdiction.MI;

    @Test
    void independentFiveCategoryOracle() {
        var income = annual(START, "20000", "20000", "30000", "10000", "500");
        var result = estimate(settings(MI, "4", "0", "50", "75", "100", "3000", false),
                income, "70500", "10000", START, "0.025");
        money("0", result.includedSocialSecurity());
        money("10000", result.includedPensionAnnuity());
        money("22500", result.includedPretaxDistributions());
        money("10000", result.includedRothConversions());
        money("500", result.includedOther());
        money("43000", result.totalIncludedIncome());
        money("3000", result.annualDeduction());
        money("40000", result.estimatedTaxableIncome());
        assertEquals(n("1600.00"), result.estimatedTax());
        assertEquals(BasicStateTaxEstimator.POLICY, result.calculationPolicy());
        assertEquals(BasicStateTaxIncome.EVIDENCE_POLICY, result.incomeEvidencePolicy());
    }

    @Test
    void canonicalFederalInputsReconcileAllSevenPretaxFamilies() throws Exception {
        var date = LocalDate.of(START, 1, 1);
        var person = new Person("Synthetic", "Owner", LocalDate.of(1950, 1, 1));
        var input = new TaxIncomeCalculator().calculate(new Household(person, null), date,
                n("7000"), n("2000"), n("1000"), n("100"), ZERO, null);
        var receipts = new ArrayList<IncomeSourceAttribution>();
        for (var type : List.of(AccountType.TRADITIONAL_IRA, AccountType.ROLLOVER_IRA, AccountType.SEP_IRA,
                AccountType.SIMPLE_IRA, AccountType.TRADITIONAL_401K, AccountType.TRADITIONAL_403B,
                AccountType.TRADITIONAL_GOVERNMENTAL_457B)) {
            var account = AccountFactory.create(type, "Synthetic duplicate name", AccountOwnership.PRIMARY, n("10000"));
            receipts.add(IncomeSourceAttribution.withdrawal(account, n("1000"),
                    Kind.ORDINARY_RETIREMENT_WITHDRAWAL, Purpose.TAX_FUNDING));
        }
        input = TaxIncomeAttribution.attach(input, receipts, START);
        var rules = new GovernmentRulesRepository().load("/rules/government-rules-2026.json");
        var federallyPriced = new FederalTaxCalculator().calculate(input, FilingStatus.SINGLE, rules);
        var result = BasicStateTaxEstimator.evaluate(settings(MI, "4", "100", "100", "100", "100", null, true),
                MI, input, federallyPriced, new BasicStateTaxEstimator.AnnualContext(START, START, ZERO));
        money("10100", result.federalIncome().federalAgi());
        money("9000", result.includedPretaxDistributions());
        money("1000", result.includedRothConversions());
        money("100", result.includedOther());
        assertEquals(n("404.00"), result.estimatedTax());
    }

    @ParameterizedTest
    @CsvSource({
            "4,100,0,0,0.00", "0,100,100,0,0.00", "20,100,100,0,20.00",
            "20,0,100,0,0.00", "4,100,100,100,0.00", "4,100,100,101,0.00",
            "20,100,1.025,1,0.01", "20,100,1.024,1,0.00",
            "4,33.3333,300,0,4.00", "20,100,100000000000000000000,0,20000000000000000000.00"
    })
    void roundingRateAndTaxableBaseBoundaries(String rate, String percentage, String received,
            String deduction, String expected) {
        var result = estimate(settings(MI, rate, "100", "100", percentage, "100", deduction, false),
                annual(START, "0", "0", received, "0", "0"), received, "0", START, "0");
        assertEquals(n(expected), result.estimatedTax());
        assertTrue(result.estimatedTaxableIncome().signum() >= 0);
        assertTrue(result.annualDeduction().signum() >= 0);
    }

    @ParameterizedTest
    @CsvSource({
            "2026,true,0.025,20000", "2027,true,0.025,20500", "2028,true,0.025,21012.50",
            "2046,true,0.025,32772.32880580794326361316890412145", "2046,false,0.025,20000",
            "2046,true,0,20000", "2028,true,-0.025,19012.50"
    })
    void annualDeductionUsesCalendarYearsFromTheConfiguredBase(int year, boolean index,
            String inflation, String expected) {
        var result = estimate(settings(MI, "4", "100", "100", "100", "100", "20000", index),
                annual(year, "0", "0", "50000", "0", "0"), "50000", "0", year, inflation);
        money(expected, result.annualDeduction());
    }

    @ParameterizedTest
    @CsvSource({"PRIMARY,SPOUSE", "SPOUSE,PRIMARY"})
    void deathAndSurvivorIncomeUsesTheSuppliedReceipts(AccountOwnership decedent, AccountOwnership survivor) {
        var assumptions = settings(MI, "4", "50", "100", "100", "100", "20000", true);
        var source = new TraditionalIRA("Synthetic pretax", decedent, n("100000"));
        var roth = new RothIRA("Synthetic Roth", survivor, n("12000"));
        var death = new TaxIncome(n("20000"), n("15000"), n("18000"), n("5000"), ZERO, List.of(
                source(Kind.PENSION, "20000", START),
                source(Kind.SOCIAL_SECURITY, "15000", START),
                IncomeSourceAttribution.withdrawal(source, n("5000"), Kind.RMD, Purpose.CASH_FLOW).inYear(START),
                source(Kind.OPENING_RMD, "2000", START),
                source(Kind.ORDINARY_RETIREMENT_WITHDRAWAL, "11000", START),
                source(Kind.ROTH_CONVERSION, "5000", START),
                IncomeSourceAttribution.withdrawal(roth, n("1500"), Kind.ORDINARY_RETIREMENT_WITHDRAWAL,
                        Purpose.TAX_FUNDING).inYear(START)));
        var deathResult = estimate(assumptions, death, "51000", "8000", START, "0.025");
        money("18000", deathResult.federalIncome().pretaxDistributions());
        assertEquals(n("1080.00"), deathResult.estimatedTax());
        int next = START + 1;
        var successor = new TraditionalIRA("Synthetic successor IRA", survivor, n("95000"));
        var following = new TaxIncome(n("12000"), n("10000"), n("22000"), ZERO, ZERO, List.of(
                source(Kind.PENSION, "12000", next), source(Kind.SOCIAL_SECURITY, "10000", next),
                IncomeSourceAttribution.withdrawal(successor, n("9000"), Kind.RMD, Purpose.CASH_FLOW).inYear(next),
                IncomeSourceAttribution.withdrawal(successor, n("13000"), Kind.ORDINARY_RETIREMENT_WITHDRAWAL,
                        Purpose.TAX_FUNDING).inYear(next)));
        var after = estimate(assumptions, following, "38000", "4000", next, "0.025");
        money("20500", after.annualDeduction());
        money("0", after.federalIncome().rothConversions());
        assertEquals(n("620.00"), after.estimatedTax());
    }

    @ParameterizedTest
    @CsvSource({"2500,30000,620.00", "5000,0,20.00"})
    void onlyVerifiedAnnuityAndConditionalIncomeEnterTheirSeparateBuckets(String exclusionPerPayment,
            String taxableAnnuity, String expectedTax) {
        var date = LocalDate.of(START, 1, 1);
        var birth = LocalDate.of(1955, 1, 1);
        var annuity = com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityEvaluatorTest.annuity(
                PersonReference.PRIMARY, date, date, "5000", exclusionPerPayment, "60000");
        var household = new Household(new Person("Synthetic", "Owner", birth), null);
        var context = new BenefitEvaluationContext(birth, Optional.empty(), EffectiveHouseholdDeathView.resolve(
                household, new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null), Optional.empty()), date, START);
        var annuitySource = IncomeSourceAttribution.conditional(
                new ConditionalBenefitEvaluator().evaluate(List.of(annuity), context).receipts().getFirst());
        var payment = new ConditionalBenefitReceipt(new UUID(0, 7), "Other synthetic taxable income",
                Category.CONDITIONAL_INCOME, new Trigger(TriggerType.FIXED_DATE, date, null, null),
                PersonReference.PRIMARY, PaymentPattern.ONE_TIME_LUMP_SUM, date, date, date, date, 0, START,
                n("500.00"), n("500.00"), ZERO, TaxCharacter.FULLY_TAXABLE_ORDINARY_NON_PENSION,
                ReceiptDestination.HOUSEHOLD_RETAINED_NON_QUALIFIED_CASH);
        var income = TaxIncomeAttribution.attach(annual(START, "0", "20000", "0", "0", "0"),
                List.of(annuitySource, IncomeSourceAttribution.conditional(payment)), START);
        var result = estimate(settings(MI, "4", "0", "50", "0", "0", "0", false),
                income, n(taxableAnnuity).add(n("500")).toPlainString(), "0", START, "0");
        money(taxableAnnuity, result.federalIncome().pensionAnnuity());
        money("500", result.includedOther());
        assertEquals(n(expectedTax), result.estimatedTax());
    }

    @Test
    void independentTrialsAndFinalPassCanRunConcurrently() throws Exception {
        var assumptions = settings(MI, "4", "100", "100", "100", "100", "0", false);
        var initial = annual(START, "0", "0", "40000", "0", "0");
        var first = estimate(assumptions, initial, "40000", "0", START, "0");
        var principal = new ArrayList<>(initial.getIncomeSources());
        principal.add(source(Kind.ORDINARY_WITHDRAWAL, "12000", "0", START));
        assertEquals(first, estimate(assumptions, initial.withIncomeSources(principal), "40000", "0", START, "0"));
        try (var executor = Executors.newFixedThreadPool(3)) {
            var finalPass = executor.submit(() -> estimate(assumptions, annual(START, "0", "0", "52000", "0", "0"),
                    "52000", "0", START, "0"));
            var trial = executor.submit(() -> estimate(assumptions, annual(START, "0", "0", "50000", "0", "0"),
                    "50000", "0", START, "0"));
            var claiming = executor.submit(() -> estimate(settings(StateTaxJurisdiction.FL, "3", "50", "100", "100", "100", null, false),
                    annual(START, "0", "20000", "40000", "0", "0"), "50000", "10000", START, "0"));
            assertEquals(n("2080.00"), finalPass.get().estimatedTax());
            assertEquals(n("2000.00"), trial.get().estimatedTax());
            assertEquals(n("1350.00"), claiming.get().estimatedTax());
        }
        assertEquals(n("1600.00"), first.estimatedTax());
        assertEquals(first, estimate(assumptions, initial, "40000", "0", START, "0"));
        assertEquals(1, initial.getIncomeSources().size());
    }

    @Test
    void monotonicityAndJurisdictionIndependence() {
        var annual = annual(START, "0", "0", "10000", "0", "0");
        var first = estimate(settings(MI, "4", "0", "0", "50", "0", "1000", false), annual, "10000", "0", START, "0");
        var deduction = estimate(settings(MI, "4", "0", "0", "50", "0", "2000", false), annual, "10000", "0", START, "0");
        var inclusion = estimate(settings(MI, "4", "0", "0", "75", "0", "1000", false), annual, "10000", "0", START, "0");
        var rate = estimate(settings(StateTaxJurisdiction.FL, "5", "0", "0", "50", "0", "1000", false),
                annual, "10000", "0", START, "0");
        assertEquals(n("160.00"), first.estimatedTax());
        assertEquals(n("120.00"), deduction.estimatedTax());
        assertEquals(n("260.00"), inclusion.estimatedTax());
        assertEquals(n("200.00"), rate.estimatedTax());
    }

    @Test
    void unsupportedInputsRefuseEvenAtZeroRate() {
        var assumptions = settings(MI, "0", "0", "0", "0", "0", null, false);
        var annual = annual(START, "0", "0", "100", "0", "0");
        var federal = federal("100", "0");
        var context = new BasicStateTaxEstimator.AnnualContext(START, START, ZERO);
        reason(RESIDENCE_MISMATCH, () -> BasicStateTaxEstimator.evaluate(assumptions, StateTaxJurisdiction.FL, annual, federal, context));
        var draft = new BasicStateTaxEstimatorAssumptions(1, MI, ZERO, ZERO, ZERO, ZERO, ZERO,
                null, false, BasicStateTaxEstimatorAssumptions.Review.DRAFT);
        reason(UNACCEPTED_CONFIGURATION, () -> BasicStateTaxEstimator.evaluate(draft, MI, annual, federal, context));
        assertThrows(IllegalArgumentException.class, () -> new BasicStateTaxEstimatorAssumptions(2, MI,
                ZERO, ZERO, ZERO, ZERO, ZERO, null, false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        reason(MISSING_FEDERAL_EVIDENCE, () -> BasicStateTaxEstimator.evaluate(assumptions, MI, annual, null, context));
        reason(INVALID_YEAR, () -> estimate(assumptions, annual, "100", "0", START - 1, "0"));
        reason(INVALID_INFLATION, () -> estimate(assumptions, annual, "100", "0", START, "-1"));
        reason(UNRECONCILED_AGI, () -> estimate(assumptions, annual, "101", "0", START, "0"));
        reason(UNRECONCILED_AGI, () -> estimate(assumptions, annual, "99", "0", START, "0"));
        reason(INVALID_AMOUNT, () -> new BasicStateTaxIncome(ZERO, ZERO, ZERO, ZERO, n("-1"), ZERO));
        reason(PRECISION_LIMIT, () -> estimate(assumptions, annual, "100", "0", START, "1E-5000"));
        reason(INCONSISTENT_EVIDENCE, () -> estimate(assumptions, annual.withIncomeSources(List.of()),
                "100", "0", START, "0"));
        var duplicate = annual.getIncomeSources().getFirst();
        reason(DUPLICATE_RECEIPT, () -> estimate(assumptions, annual.withIncomeSources(List.of(duplicate, duplicate)),
                "100", "0", START, "0"));
        reason(INCONSISTENT_EVIDENCE, () -> estimate(assumptions, annual.withIncomeSources(List.of(
                source(Kind.ROTH_CONVERSION, "100", START))), "100", "0", START, "0"));
        reason(UNSUPPORTED_SOURCE, () -> estimate(assumptions, annual.withIncomeSources(List.of(
                duplicate, source(Kind.CAPITAL_GAIN, "12", START))), "100", "0", START, "0"));
        var brokerage = IncomeSourceAttribution.aggregate(Kind.ORDINARY_WITHDRAWAL, Purpose.CASH_FLOW,
                "Unclassified gross proceeds", n("12"), Optional.empty()).inYear(START);
        reason(UNSUPPORTED_SOURCE, () -> estimate(assumptions, annual.withIncomeSources(List.of(duplicate, brokerage)),
                "100", "0", START, "0"));
    }

    private static BasicStateTaxEstimator.Estimate estimate(BasicStateTaxEstimatorAssumptions assumptions,
            TaxIncome income, String agi, String ss, int year, String inflation) {
        return BasicStateTaxEstimator.evaluate(assumptions, assumptions.jurisdiction(), income, federal(agi, ss),
                new BasicStateTaxEstimator.AnnualContext(START, year, n(inflation)));
    }

    private static FederalTaxCalculation federal(String agi, String ss) {
        return new FederalTaxCalculation(n(agi), n(ss), ZERO, n(agi), ZERO);
    }

    private static BasicStateTaxEstimatorAssumptions settings(StateTaxJurisdiction state, String rate,
            String ss, String pension, String def, String conversion, String deduction, boolean indexed) {
        return new BasicStateTaxEstimatorAssumptions(1, state, n(rate), n(ss), n(pension), n(def),
                n(conversion), deduction == null ? null : n(deduction), indexed, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
    }

    private static TaxIncome annual(int year, String p, String ss, String d, String c, String i) {
        var sources = new ArrayList<IncomeSourceAttribution>();
        TaxIncomeAttribution.aggregate(sources, Kind.PENSION, n(p), true, year);
        TaxIncomeAttribution.aggregate(sources, Kind.SOCIAL_SECURITY, n(ss), false, year);
        TaxIncomeAttribution.aggregate(sources, Kind.ORDINARY_RETIREMENT_WITHDRAWAL, n(d), true, year);
        TaxIncomeAttribution.aggregate(sources, Kind.ROTH_CONVERSION, n(c), true, year);
        TaxIncomeAttribution.aggregate(sources, Kind.INTEREST, n(i), true, year);
        return new TaxIncome(n(p), n(ss), n(d), n(c), n(i), sources);
    }

    private static IncomeSourceAttribution source(Kind kind, String amount, int year) {
        return source(kind, amount, amount, year);
    }

    private static IncomeSourceAttribution source(Kind kind, String gross, String taxable, int year) {
        return IncomeSourceAttribution.aggregate(kind, kind == Kind.ROTH_CONVERSION ? Purpose.CONVERSION : Purpose.INCOME,
                kind.name(), n(gross), Optional.of(n(taxable))).inYear(year);
    }

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, n(expected).compareTo(actual), () -> "Expected " + expected + " but was " + actual);
    }

    private static void reason(BasicStateTaxEvaluationException.Reason expected, org.junit.jupiter.api.function.Executable action) {
        assertEquals(expected, assertThrows(BasicStateTaxEvaluationException.class, action).reason());
    }
}
