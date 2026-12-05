package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaxableCashSurvivorshipTest {
    @ParameterizedTest
    @CsvSource({"PRIMARY_DIES,FL,true", "SPOUSE_DIES,FL,true", "PRIMARY_DIES,AZ,false", "SPOUSE_DIES,AZ,false"})
    void openingDeathKeepsSurvivorCashInSpendingAndTaxFunding(DeathScenario scenario, StateTaxJurisdiction state,
            boolean federalOnly) {
        var assumptions = SpousalIraRmdExecutionTest.fixture(scenario, 2033, "0", "0", false)
                .getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(state));
        var household = new Household(new Person("Synthetic", "Primary", LocalDate.of(1970, 6, 1)),
                new Person("Synthetic", "Spouse", LocalDate.of(1972, 6, 1)));
        household.addExpense(new Expense("Synthetic spending", new BigDecimal("15000")));
        var survivor = scenario == DeathScenario.PRIMARY_DIES ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var decedent = survivor == AccountOwnership.SPOUSE ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var cash = AccountFactory.create(AccountType.TAXABLE_OTHER, "Synthetic cash", decedent, new BigDecimal("100000"));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(cash,
                new TraditionalIRA("Synthetic original IRA", survivor, new BigDecimal("200000")),
                new RothIRA("Synthetic Roth IRA", survivor, BigDecimal.ZERO))), assumptions);
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2033, new BigDecimal("50000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null));

        var engine = new ProjectionEngine();
        var legacyEngine = ProjectionEngine.forLegacyTaxableOwnership(false);
        var current = (federalOnly ? engine.projectFederalOnly(plan) : engine.projectWithOutcome(plan)).completedYears().getFirst();
        var legacy = (federalOnly ? legacyEngine.projectFederalOnly(plan) : legacyEngine.projectWithOutcome(plan))
                .completedYears().getFirst();
        var receipts = current.getIncomeSources().stream().filter(source -> source.taxableSuccession().isPresent()).toList();
        assertTrue(receipts.stream().anyMatch(source -> source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW));
        assertTrue(receipts.stream().anyMatch(source -> source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING));
        for (var receipt : receipts) {
            assertEquals(survivor, receipt.owner().orElseThrow());
            assertEquals(decedent, receipt.account().orElseThrow().owner());
            assertEquals(AccountType.TAXABLE_OTHER, receipt.account().orElseThrow().type());
            assertEquals(0, receipt.modeledTaxableAmount().orElseThrow().signum());
        }
        assertEquals(decedent, cash.getOwnership());
        assertSame(cash, current.getEndingAccountSnapshots().getFirst().getAccount());
        assertEquals(legacy.getEndingInvestableAssets(), current.getEndingInvestableAssets());
        assertEquals(legacy.getEndingAccountSnapshots().getFirst().getEndingBalance(),
                current.getEndingAccountSnapshots().getFirst().getEndingBalance());
        assertEquals(legacy.getFederalIncomeTax(), current.getFederalIncomeTax());
        assertEquals(legacy.getRothConversion(), current.getRothConversion());
        assertTrue(current.getRothConversion().signum() > 0);
        assertEquals(legacy.getStateIncomeTax(), current.getStateIncomeTax());
        assertEquals(federalOnly, current.getStateIncomeTax().signum() == 0);
    }

    @Test
    void lifetimeDeathFactsResolveAtOpeningAndNeverInventASecondSurvivor() {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.BOTH_SURVIVE, 2035, "0", "0", false);
        var deaths = plan.getPlanningAssumptions().getDeathScenarioAssumptions();
        var primary = Optional.of(Year.of(2032));
        var spouse = Optional.of(Year.of(2035));
        var view = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), deaths,
                Optional.of(new HouseholdLifetimeScenario(primary, spouse)));
        assertNull(TaxableAccountSuccession.resolve(view, 2031));
        assertEquals(new TaxableAccountSuccession(TaxableAccountSuccession.POLICY, 2032,
                AccountOwnership.PRIMARY, AccountOwnership.SPOUSE), TaxableAccountSuccession.resolve(view, 2033));
        assertNull(TaxableAccountSuccession.resolve(view, 2035));
        var simultaneous = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), deaths,
                Optional.of(new HouseholdLifetimeScenario(spouse, spouse)));
        assertNull(TaxableAccountSuccession.resolve(simultaneous, 2035));
        var single = EffectiveHouseholdDeathView.resolve(new Household(plan.getHousehold().getPrimaryPerson()),
                deaths, Optional.of(HouseholdLifetimeScenario.primaryOnly(primary)));
        assertNull(TaxableAccountSuccession.resolve(single, 2033));
        assertThrows(IllegalArgumentException.class, () -> EffectiveHouseholdDeathView.resolve(
                new Household(plan.getHousehold().getPrimaryPerson()), deaths,
                Optional.of(new HouseholdLifetimeScenario(primary, spouse))));
    }
}
