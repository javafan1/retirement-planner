package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static com.daviddunn.retirementplanner.domain.rules.FilingStatus.*;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class MarriedEstimatorTest {
    @TempDir Path folder;
    private final BasicEstimatedGovernmentRules rules = BasicEstimatedGovernmentRules.captureBundled();

    private RetirementPlan fixture(String profile) throws Exception {
        return CompatibilityFixtures.planForResults(folder, "I03adv-MI-couple" + profile);
    }

    private List<ProjectionYear> project(RetirementPlan plan) {
        var result = ProjectionEngine.projectIndependentEstimated(plan, rules);
        assertEquals(ProjectionExecutionResult.Status.COMPLETED, result.status());
        return result.completedYears();
    }

    @ParameterizedTest
    @EnumSource(value = AccountOwnership.class, names = {"PRIMARY", "SPOUSE"})
    void oneIndexedDeductionAndActualPensionRecipientsThroughDeath(AccountOwnership decedent) throws Exception {
        var survivor = decedent == PRIMARY ? SPOUSE : PRIMARY;
        var plan = fixture((decedent == PRIMARY ? "Primary" : "Spouse") + "DiesNoExposureBothPensionSurv");
        var planning = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(planning.withEconomicAssumptions(
                new EconomicAssumptions(ZERO, new BigDecimal(".02"), ZERO, ZERO)));
        var review = new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.MI,
                new BigDecimal("4"), ZERO, new BigDecimal("50"), new BigDecimal("100"),
                ZERO, new BigDecimal("10000"), true, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        plan.setBasicStateTaxEstimatorAssumptions(review);
        var years = project(plan);
        assertEquals(4, years.size());
        for (int i = 0; i < years.size(); i++) {
            var year = years.get(i);
            assertEquals(i <= 1 ? MARRIED_FILING_JOINTLY : SINGLE, year.getIrmaaBracket().getFilingStatus());
            assertEquals(i == 0 ? 2 : 1, year.getMedicarePremiumCalculation().coveredMedicareParticipants());
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            assertEquals(review, estimate.assumptions());
            money(List.of("10000", "10200", "10404", "10612.08").get(i), estimate.annualDeduction());
            money(i == 0 ? "72000" : "54000", year.getGuaranteedIncome());
            money(i == 0 ? "72000" : "54000", estimate.federalIncome().pensionAnnuity());
            money(i == 0 ? "36000" : "27000", estimate.includedPensionAnnuity());
            money(List.of("1040", "672", "663.84", "655.52").get(i), year.getStateIncomeTax());
            var receipts = year.getIncomeSources().stream().filter(s -> s.pension().isPresent()).toList();
            assertEquals(2, receipts.size());
            for (var original : List.of(PRIMARY, SPOUSE)) {
                var source = receipts.stream().filter(s -> s.pension().orElseThrow().originalOwner() == original)
                        .findFirst().orElseThrow();
                assertEquals(i == 0 ? original : survivor, source.owner().orElseThrow());
                money(i > 0 && original == decedent ? "18000" : "36000", source.grossAmount());
            }
            money("0", year.getTaxFundingWithdrawal());
            assertTrue(year.getRetainedFromGuaranteedIncome().signum() > 0);
        }
        assertEquals(review, plan.getBasicStateTaxEstimatorAssumptions());
    }

    @ParameterizedTest
    @EnumSource(value = AccountOwnership.class, names = {"PRIMARY", "SPOUSE"})
    void cashAndTaxPayersFollowSurvivorAndOnlyT03AdmitsRetirementExposure(AccountOwnership deceased) throws Exception {
        var profile = (deceased == PRIMARY ? "Primary" : "Spouse") + "Dies";
        var survivor = deceased == PRIMARY ? SPOUSE : PRIMARY;
        for (var owner : AccountOwnership.values()) {
            var plan = fixture(profile + "NoExposure" + (survivor == SPOUSE ? "SpouseOnly" : "") + "Pension");
            plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("20000")));
            var portfolio = plan.getAccountPortfolio();
            portfolio.removeAccount(portfolio.getAccounts().getFirst());
            portfolio.addAccount(AccountFactory.create(CHECKING, "Family", owner, new BigDecimal("500000")));
            var years = project(plan);
            for (var year : years) {
                var sources = year.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
                for (var source : sources) {
                    assertEquals(owner, source.account().orElseThrow().owner());
                    assertEquals(year.getCalendarYear() == 2026 ? owner : survivor, source.owner().orElseThrow());
                }
                if (year.getCalendarYear() >= 2028) {
                    assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
                    assertTrue(sources.stream().anyMatch(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING));
                }
            }
        }
        var exposed = fixture(profile);
        var years = project(exposed);
        assertEquals(4, years.size());
        assertTrue(years.get(1).getIncomeSources().stream().filter(s -> s.account().isPresent())
                .allMatch(s -> s.account().orElseThrow().owner() == survivor));
        assertTrue(years.getLast().getIncomeSources().stream().anyMatch(s -> s.owner().orElse(null) == survivor
                && s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING));
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(exposed, rules));
    }

    @Test
    void bothOwnerMinimaPrecedeFundingAndRetainedCashReducesTheAccountDebit() throws Exception {
        var year = project(fixture("Rmd")).getLast();
        money("36343.05", year.getRequiredMinimumDistribution());
        money("36343.05", year.getRmdDistributedInProjection());
        money("1568.64", year.getStateIncomeTax());
        money("470.9156", year.getFederalIncomeTax());
        money("566.11", year.getTaxFundingWithdrawal());
        money("0.004", year.getBeginningRetainedNonQualifiedAssets());
        money("0.0044", year.getEndingRetainedNonQualifiedAssets());
        var debits = year.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(3, debits.size());
        assertEquals(List.of(PRIMARY, SPOUSE, PRIMARY), debits.stream().map(s -> s.owner().orElseThrow()).toList());
        assertEquals(IncomeSourceAttribution.Kind.RMD, debits.get(0).kind());
        assertEquals(IncomeSourceAttribution.Kind.RMD, debits.get(1).kind());
        assertEquals(IncomeSourceAttribution.Purpose.TAX_FUNDING, debits.get(2).purpose());
        money("17475.13", debits.get(0).grossAmount());
        money("18867.92", debits.get(1).grossAmount());
        money("566.106", debits.get(2).grossAmount());
    }

    @ParameterizedTest
    @EnumSource(value = AccountOwnership.class, names = {"PRIMARY", "SPOUSE"})
    void partialOpeningAndSurvivingOwnersOwnRmdRemainDistinctFromInheritance(AccountOwnership owner) throws Exception {
        var plan = fixture((owner == PRIMARY ? "Spouse" : "Primary") + "DiesNoExposure");
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                p.getWithdrawalAssumptions(), p.getDeathScenarioAssumptions(), 4, LocalDate.of(2026, 7, 1),
                p.getStateTaxAssumptions()));
        plan.getHousehold().peopleByOwner().get(owner).setBirthDate(LocalDate.of(1950, 1, 1));
        var opening = new OpeningRmdAccountData(2026, new BigDecimal("1000000"), new BigDecimal("15000"));
        var account = plan.getAccountPortfolio().getAccounts().getFirst();
        account.setOpeningRmdAccountData(opening);
        var years = project(plan);
        var first = years.getFirst();
        money("42194.09", first.getRequiredMinimumDistribution());
        money("15000", first.getRmdDistributedBeforeProjection());
        money("27194.09", first.getHouseholdCashSettlement().projectedPeriodRmdCash());
        money("42194.09", first.basicEstimatedStateTax().orElseThrow().estimate().federalIncome().pretaxDistributions());
        for (var year : years) {
            assertTrue(year.getRmdDistributedInProjection().signum() > 0);
            assertTrue(year.getIncomeSources().stream().filter(s -> s.account().isPresent())
                    .allMatch(s -> s.owner().orElseThrow() == owner && s.successorRmd().isEmpty()));
        }
        var decedent = AccountFactory.create(TRADITIONAL_IRA, "Opening only",
                owner == PRIMARY ? SPOUSE : PRIMARY, ZERO);
        decedent.setOpeningRmdAccountData(opening);
        plan.getAccountPortfolio().addAccount(decedent);
        assertThrows(SpousalIraRmdUnavailable.class, () -> project(plan));
    }

    @Test
    void existingRestrictionsDoNotDisappearForCouples() throws Exception {
        for (var profile : List.of("fileSINGLE", "fileMARRIED_FILING_SEPARATELY")) {
            var plan = fixture(profile);
            assertThrows(IllegalArgumentException.class, () -> project(plan), profile);
        }
    }

    @Test
    void bothOriginalOwnersExecuteThePreviouslyBlockedRequest() throws Exception {
        var year = project(fixture("BothConvert")).getFirst();
        money("550000", year.getRothConversion());
        assertTrue(year.getPrimaryRothConversion().signum() > 0);
        assertTrue(year.getSpouseRothConversion().signum() > 0);
        money("550000", year.basicEstimatedStateTax().orElseThrow().estimate().federalIncome().rothConversions());
    }

    @Test
    void conditionalPaymentsKeepTheSpouseRecipientAndLegacyBoundary() throws Exception {
        var plan = fixture("CondToSpouse");
        for (var year : project(plan)) {
            var payment = year.getIncomeSources().stream().filter(s -> s.conditionalBenefit().isPresent())
                    .findFirst().orElseThrow();
            assertEquals(SPOUSE, payment.owner().orElseThrow());
            money("6000", payment.grossAmount());
            money("6000", year.basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        }
        var legacy = CompatibilityFixtures.planForResults(folder, "L02-MI-singleCondDate");
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(legacy, rules));
    }

    @Test
    void positiveBenefitsAndBothOwnerMinimumsUseIndependentPricingOnly() throws Exception {
        var plan = fixture("RmdSS");
        var year = project(plan).getLast();
        assertTrue(year.getGuaranteedIncome().signum() > 0);
        money(year.getSocialSecurityResult().householdBenefit().toPlainString(), year.getGuaranteedIncome());
        var owners = year.getIncomeSources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.RMD)
                .map(s -> s.owner().orElseThrow()).collect(java.util.stream.Collectors.toSet());
        assertEquals(java.util.Set.of(PRIMARY, SPOUSE), owners);
        assertTrue(year.getTaxableSocialSecurity().signum() > 0);
        var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
        money("0", estimate.includedSocialSecurity());
        money(year.getTaxableSocialSecurity().toPlainString(), estimate.federalIncome().socialSecurity());
        money(year.getRmdDistributedInProjection().toPlainString(), estimate.federalIncome().pretaxDistributions());
        var legacy = CompatibilityFixtures.planForResults(folder, "L02-MI-coupleRmdSS");
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(legacy, rules));
    }

    @Test
    void mixedAccountsUseIndependentAuthorityOnly() throws Exception {
        for (var profile : List.of("EmployerReserve", "EmployerSecondIRA", "Broker", "Roth")) {
            var plan = fixture(profile);
            assertEquals(2, project(plan).size(), profile);
            assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(plan, rules));
        }
    }

    @Test
    void ordinaryOwnerMinimumsAndEligiblePayersAcrossExistingFamilies() throws Exception {
        for (var type : AccountType.values()) {
            if (type == INHERITED_TRADITIONAL_IRA || type == INHERITED_ROTH_IRA) continue;
            for (var owner : AccountOwnership.values()) {
                if (!type.allowsOwnership(owner)) continue;
                var plan = fixture("Rmd");
                var portfolio = plan.getAccountPortfolio();
                List.copyOf(portfolio.getAccounts()).forEach(portfolio::removeAccount);
                var account = AccountFactory.create(type, "Payer", owner, new BigDecimal("500000"));
                portfolio.addAccount(account);
                var years = project(plan);
                var second = years.getLast();
                assertEquals(type.isSubjectToOwnerRmd(), second.getRmdDistributedInProjection().signum() > 0,
                        type.name());
                for (var year : years) {
                    var sources = year.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
                    assertFalse(sources.isEmpty());
                    for (var source : sources) {
                        assertEquals(owner, source.owner().orElseThrow());
                        assertEquals(type, source.account().orElseThrow().type());
                        if (type == BROKERAGE) assertTrue(source.modeledTaxableAmount().isEmpty());
                        else money(type.isSubjectToOwnerRmd() ? source.grossAmount().toPlainString() : "0",
                                source.modeledTaxableAmount().orElseThrow());
                    }
                    if (!type.isSubjectToOwnerRmd()) money("0", year.getAdjustedGrossIncome());
                }
                money("500000", account.getCurrentBalance());
            }
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), expected + " vs " + actual);
    }
}
