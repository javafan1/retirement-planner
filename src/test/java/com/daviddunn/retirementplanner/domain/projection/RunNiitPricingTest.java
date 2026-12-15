package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.persistence.GovernmentRulesRepository;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RunNiitPricingTest {
    @Test
    void implicitAnnuityUsesFrozenPricingInEveryBracketAndGrossUpTrial() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        assertNull(plan.getFinancialCalculationMode());
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(BigDecimal.ZERO);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, BigDecimal.ZERO,
                RothConversionStopRule.NEVER, RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                RothConversionFrequency.ONE_TIME, new BigDecimal("267800")));

        var trials = new ArrayList<StateTaxCalculationRequest>();
        var florida = new ProductionStateTaxService();
        var service = new ProductionStateTaxService(Map.of(StateTaxJurisdiction.FL, request -> {
            trials.add(request);
            return florida.calculate(request);
        }));
        var rules = FrozenNiitRules.captureBundled();
        var funding = new TaxFundingCalculator(service).withFrozenLegacyNiitRules(rules)
                .withCanonicalTrialReceipts();
        var year = new ProjectionEngine(funding).project(plan).getFirstYear();
        var first = trials.stream().filter(t -> t.taxYear() == 2030).toList();
        assertTrue(first.stream().map(t -> t.income().getRothConversion()).distinct().count() > 3);
        assertTrue(first.stream().anyMatch(t -> t.income().getRothConversion().signum() == 0));
        assertTrue(first.stream().anyMatch(t -> t.income().getTaxDeferredWithdrawals().signum() > 0));
        for (var trial : trials) {
            var receipt = trial.federal().niit().orElseThrow();
            assertSame(rules, receipt.frozenRules());
            assertEquals(trial.federal().getAdjustedGrossIncome(), receipt.magi());
            assertTrue(trial.income().getIncomeSources().stream().noneMatch(s -> s.calculationMode().isPresent()));
        }
        var last = first.getLast();
        assertEquals(last.federal().getFederalIncomeTax(), year.getFederalIncomeTax());
        assertEquals(last.income().getRothConversion(), year.getRothConversion());
        assertEquals(last.federal().niit().orElseThrow(), year.getIncomeSources().stream()
                .flatMap(s -> s.niit().stream()).findFirst().orElseThrow());
        // Existing joint worksheet. $300,000 AGI less $5,760 annuity and IRA tax funding.
        near("248313.92", year.getRothConversion());
        near("45926.08", year.getTaxFundingWithdrawal());
        near("49686.88", year.getFederalIncomeTax());
        near("218.88", last.federal().niit().orElseThrow().tax());
        near("10639.20", year.getAnnualMedicarePremium());
    }

    @Test
    void legacyOmissionAndExplicitOffKeepTheirOwnProvenanceAcrossCopies() {
        var plan = BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "0", true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var template = new TaxFundingCalculator();
        var omitted = template.forProjection(plan).withCanonicalTrialReceipts().withoutStateLocalTax();
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var modeled = template.forProjection(plan).withoutStateLocalTax().withCanonicalTrialReceipts();
        var off = template.withNiitMode(NiitCalculationMode.OFF).forProjection(plan)
                .withCanonicalTrialReceipts().withoutStateLocalTax();

        assertFalse(omitted.modelsNiit());
        assertTrue(omitted.explicitNiitMode().isEmpty());
        assertTrue(modeled.modelsNiit());
        assertTrue(modeled.explicitNiitMode().isEmpty());
        assertFalse(off.modelsNiit());
        assertEquals(NiitCalculationMode.OFF, off.explicitNiitMode().orElseThrow());
        assertTrue(template.explicitNiitMode().isEmpty());
    }

    @Test
    void strictFrozenAndExplicitOffPricesDoNotDependOnAnnualLegacyReceipts() throws Exception {
        var plan = BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "0", false);
        var government = new GovernmentRulesRepository().load("/rules/government-rules-2026.json");
        var rules = FrozenNiitRules.captureBundled();
        var interest = new BigDecimal("201000");
        var source = IncomeSourceAttribution.aggregate(IncomeSourceAttribution.Kind.INTEREST,
                IncomeSourceAttribution.Purpose.INCOME, "Personal interest", interest, Optional.of(interest));
        var zero = BigDecimal.ZERO;
        var income = new TaxIncome(zero, zero, zero, zero, interest, List.of(source));
        var strict = new TaxFundingCalculator().withFrozenNiitRules(rules).withNiitMode(NiitCalculationMode.ON)
                .withoutStateLocalTax().withCanonicalTrialReceipts().forProjection(plan);
        var off = new TaxFundingCalculator().withNiitMode(NiitCalculationMode.OFF)
                .withCanonicalTrialReceipts().withoutStateLocalTax().forProjection(plan);
        var modeled = strict.federalPricing().calculate(income, FilingStatus.SINGLE, government);
        var omitted = off.federalPricing().calculate(income, FilingStatus.SINGLE, government);
        var receipt = modeled.niit().orElseThrow();
        assertSame(rules, receipt.frozenRules());
        assertNull(receipt.boundedExclusions());
        assertEquals(new BigDecimal("38.00"), receipt.tax());
        assertTrue(omitted.niit().isEmpty());
        assertEquals(0, receipt.tax().compareTo(modeled.getFederalIncomeTax().subtract(omitted.getFederalIncomeTax())));
        assertThrows(IllegalArgumentException.class, () -> strict.withFrozenLegacyNiitRules(rules));
    }

    @Test
    void boundedAuthorityAndFrozenRulesSurviveDerivedCalculatorsAndActualBrokerageDebits() {
        var plan = BoundedNiitProjectionTest.positiveNiitFixture();
        var rules = FrozenNiitRules.captureBundled();
        var authority = new BoundedNiitAuthority(plan.getAccountPortfolio().getAccounts());
        var funding = new TaxFundingCalculator().forBoundedFederalNiit(rules, authority)
                .withNiitMode(NiitCalculationMode.ON).withCanonicalTrialReceipts().withoutStateLocalTax();
        assertTrue(funding.usesBoundedNiit());
        assertThrows(IllegalArgumentException.class, () -> funding.withNiitMode(NiitCalculationMode.OFF));
        var result = ProjectionEngine.forIndependentTaxPolicy(funding).projectFederalOnly(plan);
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class, result).projection().getFirstYear();
        var sources = year.getIncomeSources();
        var tax = sources.stream().flatMap(s -> s.niit().stream()).findFirst().orElseThrow();
        assertSame(rules, tax.frozenRules());
        assertTrue(tax.boundedExclusions().brokerage());
        assertTrue(sources.stream().noneMatch(s -> s.calculationMode().isPresent()));
        assertEquals(new BigDecimal("218.88"), tax.tax());
        near("49686.88", sources.stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .map(IncomeSourceAttribution::grossAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void controlledAnnualPricingPreservesImplicitAnnuityAndBasicOmissionAcrossRuns() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, new BigDecimal("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        var engine = ArkansasProjectionIntegrationTest.validationEngine();
        var modeled = engine.project(plan).getFirstYear();
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var omitted = engine.project(plan).getFirstYear();
        assertEquals(modeled.getAdjustedGrossIncome(), omitted.getAdjustedGrossIncome());
        assertTrue(omitted.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()));
        near("218.88", modeled.getFederalIncomeTax().subtract(omitted.getFederalIncomeTax()));
    }

    private static void near(String expected, BigDecimal amount) {
        assertTrue(amount.subtract(new BigDecimal(expected)).abs().compareTo(new BigDecimal(".02")) <= 0,
                () -> "Expected " + expected + " within two cents, got " + amount);
    }
}
