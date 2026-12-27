package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.*;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.*;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class EstimatorConditionalTest {
    @TempDir Path folder;
    private final BasicEstimatedGovernmentRules rules = BasicEstimatedGovernmentRules.captureBundled();

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), expected + " vs " + actual);
    }

    private List<ProjectionYear> project(RetirementPlan plan) {
        var result = ProjectionEngine.projectIndependentEstimated(plan, rules);
        assertEquals(ProjectionExecutionResult.Status.COMPLETED, result.status());
        for (var year : result.completedYears()) {
            var cash = year.getHouseholdCashSettlement();
            money(year.getBeginningInvestableAssets().add(year.getInvestmentGrowth())
                    .add(year.getGuaranteedIncome()).subtract(cash.ordinaryExpenses())
                    .subtract(year.getAnnualMedicarePremium()).subtract(year.getTotalIncomeTax()).toPlainString(),
                    year.getEndingInvestableAssets());
            var sources = year.getIncomeSources();
            assertTrue(sources.stream().noneMatch(s -> s.niit().isPresent() || s.calculationMode().isPresent()));
            var receipts = receipts(year);
            assertEquals(receipts.size(), receipts.stream().map(ConditionalBenefitReceipt::benefitId).distinct().count());
            for (var receipt : receipts) {
                assertTrue(sources.contains(IncomeSourceAttribution.conditional(receipt)));
                money(receipt.gross().toPlainString(), receipt.taxable().add(receipt.excluded()));
            }
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            money(year.getTaxableSocialSecurity().toPlainString(), estimate.federalIncome().socialSecurity());
            money(year.getAdjustedGrossIncome().toPlainString(), estimate.federalIncome().federalAgi());
        }
        return result.completedYears();
    }

    private static List<ConditionalBenefitReceipt> receipts(ProjectionYear year) {
        return year.getIncomeSources().stream().flatMap(s -> s.conditionalBenefit().stream()).toList();
    }

    private static ConditionalBenefitDefinition benefit(Path folder, String profile) throws IOException {
        return CompatibilityFixtures.planForResults(folder, "I03-MI-" + profile).getConditionalBenefits().getFirst();
    }

    private static RetirementPlan survivor(Path folder, String death) throws IOException {
        var plan = EstimatorAccountsTest.benefits(folder, death, "44000", "50");
        var prefix = "couple" + death + "DiesNoExposureCondDeath";
        plan.setConditionalBenefits(List.of(benefit(folder, prefix), benefit(folder, prefix + "Lump")));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void taxableSurvivorStreamAndOneDeathPayment(String death) throws Exception {
        var plan = survivor(folder, death);
        var years = project(plan);
        assertTrue(receipts(years.getFirst()).isEmpty());
        var event = LocalDate.of(2029, 1, 1);
        var payments = receipts(years.get(1));
        assertEquals(2, payments.size());
        for (var payment : payments) {
            assertEquals(event, payment.eventDate());
            assertEquals(event, payment.paymentStart());
            assertEquals(death.equals("Primary") ? PersonReference.SPOUSE : PersonReference.PRIMARY, payment.recipient());
            assertEquals(death.equals("Primary") ? PersonReference.PRIMARY : PersonReference.SPOUSE, payment.trigger().person());
            money("0", payment.excluded());
        }
        money("6000", payments.getFirst().taxable());
        money("10000", payments.getLast().taxable());
        money("34000", years.get(1).getGuaranteedIncome());
        money("16000", years.get(1).basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        assertEquals(1, receipts(years.getLast()).size());
        money("24000", years.getLast().getGuaranteedIncome());
        money("6000", years.getLast().basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        var funded = years.getLast();
        assertTrue(funded.getTaxFundingWithdrawal().signum() > 0);
        assertTrue(funded.getTaxableSocialSecurity().signum() > 0);
        var control = project(EstimatorAccountsTest.benefits(folder, death, "44000", "50")).getLast();
        // A dollar of taxable cash displaces a dollar of taxable spending withdrawals.
        money(control.getTaxableSocialSecurity().toPlainString(), funded.getTaxableSocialSecurity());
        money(control.getTaxFundingWithdrawal().toPlainString(), funded.getTaxFundingWithdrawal());
    }

    @Test
    void taxableCashDisplacesSpendingBeforeMedicareAndMinimumFunding() throws Exception {
        var plan = EstimatorAccountsTest.benefits(folder, "single", "94000", "100");
        var control = project(plan).getFirst();
        plan.setConditionalBenefits(List.of(benefit(folder, "singleCondDate")));
        var year = project(plan).getFirst();
        money("24000", year.getGuaranteedIncome());
        money("6000", year.basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        money(control.getPortfolioWithdrawal().subtract(new BigDecimal("6000")).toPlainString(), year.getPortfolioWithdrawal());
        money(control.getTaxFundingWithdrawal().toPlainString(), year.getTaxFundingWithdrawal());
        money("15300", year.getTaxableSocialSecurity());
        assertTrue(year.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
        var ira = plan.getAccountPortfolio().getAccounts().getFirst();
        ira.setCurrentBalance(year.getPortfolioWithdrawal());
        money(year.getTaxFundingWithdrawal().toPlainString(), project(plan).getFirst().getTaxFundingWithdrawal());
        ira.setCurrentBalance(year.getPortfolioWithdrawal().subtract(new BigDecimal("0.01")));
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS,
                assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> project(plan)).reason());
        ira.setCurrentBalance(ZERO);
        assertEquals(FundingFailure.Stage.WITHDRAWAL_ALLOCATION, assertInstanceOf(
                ProjectionExecutionResult.InsufficientFunds.class, ProjectionEngine.projectIndependentEstimated(plan, rules))
                .fundingFailure().stage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void principalIsCashOnlyAndReducesTheTaxableDraw(String death) throws Exception {
        var plan = survivor(folder, death);
        var taxable = project(plan).get(1);
        var life = benefit(folder, "couple" + death + "DiesNoExposureCondLife");
        var monthly = plan.getConditionalBenefits().getFirst();
        plan.setConditionalBenefits(List.of(monthly, life));
        var years = project(plan);
        var event = years.get(1);
        var payment = receipts(event).getLast();
        assertEquals(life.id(), payment.benefitId());
        assertEquals(life.recipient(), payment.recipient());
        assertEquals(LocalDate.of(2029, 1, 1), payment.eventDate());
        money("10000", payment.excluded());
        money("0", payment.taxable());
        money("34000", event.getGuaranteedIncome());
        money("6000", event.basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        assertTrue(event.getTaxFundingWithdrawal().compareTo(taxable.getTaxFundingWithdrawal()) < 0);
        assertTrue(event.getTaxableSocialSecurity().compareTo(taxable.getTaxableSocialSecurity()) < 0);
        assertEquals(1, receipts(years.getLast()).size());
        assertTrue(receipts(years.getFirst()).isEmpty());
    }

    private static ConditionalBenefitDefinition annuity(PersonReference recipient, LocalDate opening) {
        return NonqualifiedAnnuityEvaluatorTest.annuity(recipient, opening, LocalDate.of(2025, 1, 1),
                "1200", "720", "10000");
    }

    public static RetirementPlan partial(Path folder, String route) throws IOException {
        var plan = CompatibilityFixtures.planForResults(folder, route + "-MI-singleZero");
        var opening = LocalDate.of(2026, 7, 1);
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                p.getWithdrawalAssumptions(), p.getDeathScenarioAssumptions(), 3, opening, p.getStateTaxAssumptions()));
        var quote = annuity(PersonReference.PRIMARY, opening);
        var terms = quote.annuityTerms();
        var contract = new ConditionalBenefitDefinition(quote.id(), quote.label(), quote.category(), quote.trigger(),
                quote.recipient(), quote.paymentPattern(), quote.grossAmount(), null, null, null, null, ZERO,
                quote.escalationOrigin(), quote.taxCharacter(), quote.destination(), null,
                new NonqualifiedAnnuityTerms(terms.acquisitionDate(), terms.taxAnnuityStartingDate(),
                        terms.excludedPerPayment(), terms.originalInvestment(), terms.openingInvestment(), opening,
                        NonqualifiedAnnuityTerms.Qualification.PERSONAL_GENERAL_RULE_FIXED_SINGLE_LIFE_V2));
        var recurring = benefit(folder, "singleCondDate");
        plan.setConditionalBenefits(List.of(contract, recurring, benefit(folder, "singleCondLump")));
        var review = plan.getBasicStateTaxEstimatorAssumptions();
        plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, review.jurisdiction(),
                review.planningRate(), ZERO, new BigDecimal("50"), review.pretaxDistributionInclusion(),
                review.rothConversionInclusion(), ZERO, false, review.review()));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"I03null", "I03bas", "I03adv"})
    void contractQualificationAndPartialYearBasisAreIndependentOfLegacyMode(String route) throws Exception {
        var plan = partial(folder, route);
        var contract = plan.getConditionalBenefits().getFirst();
        var opening = plan.getPlanningAssumptions().getProjectionStartDate();
        var years = project(plan);
        var first = years.getFirst();
        assertEquals(2, receipts(first).size()); // January lump sum predates opening.
        assertEquals(opening, receipts(first).getLast().paymentStart());
        assertEquals(6, receipts(first).getLast().months());
        money("10200", first.getGuaranteedIncome());
        money("5880", first.getAdjustedGrossIncome());
        money("3000", first.basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        money("1440", first.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
        money("188.70", first.getStateIncomeTax());
        money("0", first.getTaxFundingWithdrawal());
        var taxable = List.of("2880", "8720", "14400");
        var recovered = List.of("4320", "5680", "0");
        for (int index = 0; index < years.size(); index++) {
            var year = years.get(index);
            var receipt = receipts(year).getFirst();
            assertEquals(contract.id(), receipt.benefitId());
            money(taxable.get(index), receipt.taxable());
            money(recovered.get(index), receipt.excluded());
            money(index == 0 ? "5680" : "0", receipt.annuityBasis().closing());
            money(taxable.get(index), year.basicEstimatedStateTax().orElseThrow().estimate().federalIncome().pensionAnnuity());
        }
        plan.setConditionalBenefits(List.of(annuity(PersonReference.PRIMARY, opening.minusMonths(1))));
        assertThrows(com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException.class, () -> project(plan));
    }

    private static Expense premium(PersonReference insured) {
        return new Expense("Term premium", new BigDecimal("1200"), GrowthCategory.NONE,
                LocalDate.of(2028, 7, 15), null, ExpenseType.CONTRACTUAL_INSURANCE_PREMIUM, null,
                new ContractualPremiumPolicy(ContractualPremiumPolicy.Model.INSURED_ALIVE_FIXED_NOMINAL_MONTHS_V1,
                        ContractualPremiumPolicy.Insured.valueOf(insured.name())));
    }

    public static RetirementPlan combined(Path folder, String death) throws IOException {
        var plan = survivor(folder, death);
        var monthly = plan.getConditionalBenefits().getFirst();
        var lump = plan.getConditionalBenefits().getLast();
        var life = benefit(folder, "couple" + death + "DiesNoExposureCondLife");
        var opening = plan.getPlanningAssumptions().getProjectionStartDate();
        plan.setConditionalBenefits(List.of(monthly, lump, life, annuity(life.recipient(), opening)));
        plan.getHousehold().addExpense(premium(life.trigger().person()));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void combinedPremiumStopsBeforeBothLumpsAndSurvivorRecoversRemainingBasis(String death) throws Exception {
        var plan = combined(folder, death);
        var years = project(plan);
        var first = years.getFirst();
        money("44600", first.getHouseholdCashSettlement().ordinaryExpenses());
        money("41400", first.getGuaranteedIncome());
        money("5760", first.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
        money("1360", receipts(first).getFirst().annuityBasis().closing());
        var event = years.get(1);
        money("44000", event.getHouseholdCashSettlement().ordinaryExpenses());
        money("58400", event.getGuaranteedIncome());
        money("0", event.getPortfolioWithdrawal());
        money("16000", event.basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        money("13040", event.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
        money("1360", receipts(event).getLast().excluded());
        money("10000", receipts(event).get(2).excluded());
        var last = years.getLast();
        money("38400", last.getGuaranteedIncome());
        money("14400", last.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
        assertTrue(event.getEndingRetainedNonQualifiedAssets().signum() > 0);
        money(event.getEndingRetainedNonQualifiedAssets().toPlainString(), last.getBeginningRetainedNonQualifiedAssets());
        assertTrue(last.getEndingRetainedNonQualifiedAssets().compareTo(last.getBeginningRetainedNonQualifiedAssets()) < 0);
        assertEquals(2, receipts(last).size());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void deceasedAnnuityStopsAndSurvivorPensionAndPremiumContinue(String death) throws Exception {
        var plan = survivor(folder, death);
        var monthly = plan.getConditionalBenefits().getFirst();
        var decedent = monthly.trigger().person();
        var opening = plan.getPlanningAssumptions().getProjectionStartDate();
        plan.setConditionalBenefits(List.of(monthly, annuity(decedent, opening)));
        plan.getHousehold().addExpense(premium(monthly.recipient()));
        var owner = AccountOwnership.valueOf(decedent.name());
        plan.getHousehold().peopleByOwner().get(owner).addIncomeSource(
                new com.daviddunn.retirementplanner.domain.income.Pension("Pension", owner,
                        opening, null, new BigDecimal("3000"), ZERO, new BigDecimal("1500")));
        var years = project(plan);
        money("41760", years.getFirst().basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
        for (var year : years.subList(1, 3)) {
            money("45200", year.getHouseholdCashSettlement().ordinaryExpenses());
            money("42000", year.getGuaranteedIncome());
            var stopped = receipts(year).getLast();
            money("0", stopped.gross());
            money("0", stopped.excluded());
            money("1360", stopped.annuityBasis().closing());
            money("18000", year.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity());
            var pension = year.getIncomeSources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.PENSION)
                    .findFirst().orElseThrow();
            assertEquals(monthly.recipient().name(), pension.owner().orElseThrow().name());
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"})
    void eachProductFundsSpendingAndTaxesWithBothReceiptTypes(AccountType type) throws Exception {
        var plan = EstimatorAccountsTest.benefits(folder, "single", "64000", "50");
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getFirst());
        portfolio.addAccount(AccountFactory.create(type, "Funding", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        plan.setConditionalBenefits(List.of(benefit(folder, "singleCondDate"),
                annuity(PersonReference.PRIMARY, plan.getPlanningAssumptions().getProjectionStartDate())));
        plan.getHousehold().addExpense(premium(PersonReference.PRIMARY));
        var first = project(plan).getFirst();
        money("38400", first.getGuaranteedIncome());
        money("64600", first.getHouseholdCashSettlement().ordinaryExpenses());
        var estimate = first.basicEstimatedStateTax().orElseThrow().estimate();
        money("6000", estimate.includedOther());
        money("5760", estimate.includedPensionAnnuity());
        var draws = first.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(2, draws.size());
        money("28634.80", draws.getFirst().grossAmount());
        assertEquals(IncomeSourceAttribution.Purpose.TAX_FUNDING, draws.getLast().purpose());
        money(first.getTaxFundingWithdrawal().toPlainString(), draws.getLast().grossAmount());
        for (var draw : draws) {
            assertEquals(type, draw.account().orElseThrow().type());
            if (type == AccountType.BROKERAGE) assertTrue(draw.modeledTaxableAmount().isEmpty());
            else money(type.isSubjectToOwnerRmd() ? draw.grossAmount().toPlainString() : "0",
                    draw.modeledTaxableAmount().orElseThrow());
        }
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void openingAndOrdinaryRmdsCoexistWithAnnuityAndSpouseIncome(WithdrawalStrategyType strategy) throws Exception {
        var plan = EstimatorAccountsTest.opening(folder);
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                new WithdrawalAssumptions(strategy), p.getDeathScenarioAssumptions(), 2, p.getProjectionStartDate(),
                p.getStateTaxAssumptions()));
        plan.setConditionalBenefits(List.of(benefit(folder, "coupleCondToSpouse"),
                annuity(PersonReference.PRIMARY, p.getProjectionStartDate())));
        plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("110000")));
        var years = project(plan);
        var first = years.getFirst();
        money("20000", first.getRmdDistributedBeforeProjection());
        money("40000", first.getRmdDistributedInProjection());
        money("10200", first.getGuaranteedIncome());
        for (var year : years) {
            assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(year.getRmdDistributedInProjection().signum() > 0);
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            money(year == first ? "3000" : "6000", estimate.includedOther());
            money(year == first ? "2880" : "8720", estimate.includedPensionAnnuity());
            var tax = year.getIncomeSources().stream()
                    .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).findFirst().orElseThrow();
            if (strategy == WithdrawalStrategyType.TAXABLE_FIRST) {
                assertEquals(AccountType.BROKERAGE, tax.account().orElseThrow().type());
                assertTrue(tax.modeledTaxableAmount().isEmpty());
            } else {
                assertTrue(tax.modeledTaxableAmount().orElseThrow().signum() > 0);
            }
        }
    }
}
