package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.EconomicAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class MixedFederalRestorationTest {
    @TempDir Path directory;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void certifiedSpousalIraStillSettlesWhenBrokerageIsPresent(boolean beneficiary) throws Exception {
        var plan = spousalIra(beneficiary, false);
        assertTrue(ProjectionEngine.supportsFederalOnlySurvivorScheduling(plan));
        try (var baseline = new ControllerScope(controller(directory.resolve("strict-settings.json"), false))) {
            baseline.controller().newPlan(plan);
            var strict = baseline.controller().getCurrentProjection();
            assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_VERSION,
                    baseline.controller().getAcceptedProjectionSnapshot().version());
            assertDeathYearIra(strict.getFirstYear());
        }

        try (var bounded = new ControllerScope(controller(directory.resolve("bounded-settings.json"), false))) {
            bounded.controller().newPlan(spousalIra(beneficiary, true));
            var projection = bounded.controller().getCurrentProjection();
            assertDeathYearIra(projection.getFirstYear());
            assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION,
                    bounded.controller().getAcceptedProjectionSnapshot().version());
        }
    }

    @ParameterizedTest
    @CsvSource({"true,false", "true,true", "false,false", "false,true"})
    void allEighteenProductsCoexistInTheCertifiedDeathYearWorksheet(boolean primaryDies, boolean beneficiary) throws Exception {
        var plan = mixed(primaryDies, beneficiary);
        var holdings = plan.getAccountPortfolio().getAccounts();
        var supported = AccountFactory.getSupportedTypes().stream()
                .filter(type -> type != AccountType.INHERITED_TRADITIONAL_IRA && type != AccountType.INHERITED_ROTH_IRA)
                .collect(Collectors.toSet());
        assertEquals(18, supported.size());
        assertEquals(supported, holdings.stream().filter(account -> account.getCurrentBalance().signum() > 0)
                .map(Account::getType).collect(Collectors.toSet()));
        try (var desktop = new ControllerScope(controller(directory.resolve("mixed-settings.json"), false))) {
            desktop.controller().newPlan(plan);
            var projection = desktop.controller().getCurrentProjection();
            assertNotNull(projection);
            var death = projection.getFirstYear();
            money("72000", death.getRequiredMinimumDistribution());
            money("72000", death.getAdjustedGrossIncome());
            money("4280", death.getFederalIncomeTax());
            assertTrue(death.stateLocalTaxesDisabled());
            money("1628400", closingByTaxTreatment(death, TaxTreatment.TAX_DEFERRED));
            money("575000", closingByTaxTreatment(death, TaxTreatment.ROTH));
            money("70000", closingByTaxTreatment(death, TaxTreatment.TAXABLE).add(closingByTaxTreatment(death, TaxTreatment.CASH)));
            var saved = desktop.controller().getAcceptedProjectionSnapshot();
            assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION, saved.version());
            assertEquals(18, saved.annual().accounts().stream().map(account -> account.type()).distinct().count());
            var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
            var rollovers = saved.annual().rothSuccession().transfers();
            assertEquals(3, rollovers.size());
            money("475000", rollovers.stream().map(rollover -> rollover.amount()).reduce(BigDecimal.ZERO, BigDecimal::add));
            assertTrue(rollovers.stream().allMatch(rollover -> rollover.authorization().survivor() == survivor));
            assertTrue(death.getIncomeSources().stream().anyMatch(source -> source.successorRmd().isPresent()
                    && source.account().orElseThrow().type() == AccountType.TRADITIONAL_GOVERNMENTAL_457B
                    && source.owner().orElseThrow() == survivor));
            for (var row : projection.getYears()) {
                var niit = BoundedNiitProjectionTest.niit(row);
                money("0", niit.tax());
                assertNotNull(niit.boundedExclusions());
                var ending = row.getEndingAccountSnapshots().stream().map(ProjectedAccountSnapshot::getEndingBalance)
                        .reduce(row.getEndingRetainedNonQualifiedAssets(), BigDecimal::add);
                money(row.getEndingInvestableAssets().toPlainString(), ending.setScale(2, java.math.RoundingMode.HALF_UP));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void preRbdDeathKeepsDistinctOwnerAndBeneficiaryCommencement(boolean beneficiary) {
        var projection = runFrozen(preRbd(beneficiary));
        money("0", projection.getYearAt(0).getRequiredMinimumDistribution()); // 2033, both alive
        money("0", projection.getYearAt(1).getRequiredMinimumDistribution()); // 2034, death before RBD
        if (beneficiary) {
            var next = projection.getYearAt(2);
            assertEquals(2035, next.beneficiaryIraRmd().firstDistributionYear());
            money("16.4", next.beneficiaryIraRmd().divisor());
            money("15000", next.getRequiredMinimumDistribution()); // $246,000 / 16.4
        } else {
            money("0", projection.getYearAt(2).getRequiredMinimumDistribution());
            money("0", projection.getYearAt(3).getRequiredMinimumDistribution());
            var next = projection.getYearAt(4);
            assertEquals(2037, next.getCalendarYear());
            money("15000", next.getRequiredMinimumDistribution()); // $369,000 / 24.6
            assertTrue(next.getIncomeSources().stream().anyMatch(source -> source.successorRmd().isPresent()
                    && source.owner().orElseThrow() == AccountOwnership.SPOUSE));
        }
    }

    @Test
    void survivorMinimaStopConversionAtTheCertifiedLifetimeCutoff() {
        var year = runFrozen(cutoff()).getFirstYear();
        money("50000", year.getRequiredMinimumDistribution());
        money("0", year.getRothConversion());
        money("1780", year.getFederalIncomeTax());
    }

    @Test
    void brokerageFundsActualSurvivorSpendingAndTaxWithoutRaisingMagi() {
        var year = runFrozen(fundedSurvivor()).getFirstYear();
        assertDeathYearIra(year);
        var debits = year.getIncomeSources().stream().filter(source -> source.account()
                .filter(account -> account.type() == AccountType.BROKERAGE).isPresent()).toList();
        assertEquals(List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING),
                debits.stream().map(IncomeSourceAttribution::purpose).toList());
        assertTrue(debits.stream().allMatch(source -> source.modeledTaxableAmount().isEmpty()
                && source.owner().orElseThrow() == AccountOwnership.SPOUSE
                && source.account().orElseThrow().owner() == AccountOwnership.JOINT));
        money("12434.80", debits.getFirst().grossAmount()); // $50,000 + $2,434.80 Medicare − $40,000 RMD
        money("2840", debits.getLast().grossAmount());
        money("84725.20", closingByTaxTreatment(year, TaxTreatment.TAXABLE));
        money("0", BoundedNiitProjectionTest.niit(year).tax());
    }

    @Test
    void combinedProductsDoNotRequireAnOpeningBrokeragePosition() {
        var plan = mixed(true, false);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.BROKERAGE).toList()
                .forEach(portfolio::removeAccount);
        assertTrue(new ProjectionEngine().requiresBoundedFederalNiit(plan));
        var year = runFrozen(plan).getFirstYear();
        money("72000", year.getRequiredMinimumDistribution());
        money("4280", year.getFederalIncomeTax());
        assertFalse(BoundedNiitProjectionTest.niit(year).boundedExclusions().brokerage());
    }

    @Test
    void mixedGrowthKeepsTheSingleRetainedCreditAndAllResidencesInert() {
        var plan = mixed(true, false);
        var opening = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(opening.withEconomicAssumptions(new EconomicAssumptions(new BigDecimal(".05"), BigDecimal.ZERO)
                .withSpousalInheritance(opening.getEconomicAssumptions().getSpousalInheritance())));
        var funding = new TaxFundingCalculator(new ProductionStateTaxService(Arrays.stream(StateTaxJurisdiction.values())
                .filter(state -> state.productionAdmitted() && state != StateTaxJurisdiction.AR)
                .collect(Collectors.toMap(state -> state, state -> request -> {
                    throw new AssertionError("Detailed state tax called in a federal-only run: " + state);
                }))));
        var inputs = CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(plan));
        BigDecimal referenceClosing = null;
        for (var residence : StateTaxJurisdiction.values()) {
            plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(residence)));
            var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, ProjectionEngine.projectFrozenAdvancedBoundedNiit(
                    plan, inputs.governmentRules().rules(), inputs.niitRules(), inputs.beneficiaryRules(), funding));
            var death = done.projection().getFirstYear();
            var next = done.projection().getYearAt(1);
            money("72000", death.getRequiredMinimumDistribution());
            money("4280", death.getFederalIncomeTax());
            money("65285.20", death.getEndingRetainedNonQualifiedAssets()); // $72,000 less federal tax and Medicare.
            money("3264.26", next.getRetainedNonQualifiedAssetGrowth()); // 5% of $65,285.20.
            assertTrue(death.stateLocalTaxesDisabled());
            assertTrue(next.stateLocalTaxesDisabled());
            money("0", death.getStateIncomeTax());
            money("0", next.getStateIncomeTax());
            var exits = BoundedNiitProjectionTest.niit(next).boundedExclusions();
            assertTrue(exits.brokerage() && exits.cashGrowth() && exits.retainedSurplusGrowth());
            if (referenceClosing == null) referenceClosing = next.getEndingInvestableAssets();
            else money(referenceClosing.toPlainString(), next.getEndingInvestableAssets());
        }
    }

    @Test
    void stateRoutesRetainExistingAdmissionAndTaxSemantics() throws Exception {
        var mixed = mixed(true, false);
        mixed.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var engine = new ProjectionEngine();
        var basic = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(mixed));
        money("72000", basic.projection().getFirstYear().getRequiredMinimumDistribution());
        money("4280", basic.projection().getFirstYear().getFederalIncomeTax());
        assertTrue(basic.projection().getFirstYear().getIncomeSources().stream().noneMatch(source -> source.niit().isPresent()));

        var estimator = com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest.plan();
        var estimate = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                com.daviddunn.retirementplanner.app.projection.BasicEstimatedProjectionInputs.freeze(estimator).execute());
        assertTrue(estimate.projection().getFirstYear().basicEstimatedStateTax().isPresent());
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(mixed,
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled()));

        var arizona = BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "0", true);
        arizona.setPlanningAssumptions(arizona.getPlanningAssumptions().withStateTaxAssumptions(
                StateTaxAssumptions.simplified(StateTaxJurisdiction.AZ)));
        try (var detailed = new ControllerScope(controller(directory.resolve("detailed-settings.json"), true))) {
            detailed.controller().newPlan(arizona);
            var year = detailed.controller().getCurrentProjection().getFirstYear();
            money("5020", year.getFederalIncomeTax());
            money("1097.50", year.getStateIncomeTax());
            assertFalse(year.stateLocalTaxesDisabled());
            assertNull(BoundedNiitProjectionTest.niit(year).boundedExclusions());
        }
        mixed.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        try (var refused = new ControllerScope(controller(directory.resolve("refused-settings.json"), true))) {
            refused.controller().newPlan(mixed);
            assertThrows(RuntimeException.class, refused.controller()::getCurrentProjection);
            assertNull(refused.controller().getAcceptedProjectionSnapshot());
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void reportedMichiganAdvancedSpouseDeathRetainsTheCertifiedStateBoundary(boolean beneficiary) throws Exception {
        var plan = reportedMichigan(beneficiary);
        try (var on = new ControllerScope(controller(directory.resolve("michigan-on.json"), true))) {
            on.controller().newPlan(plan);
            var refusal = assertThrows(SpousalIraRmdUnavailable.class, on.controller()::getCurrentProjection);
            assertEquals(SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, refusal.reason());
            assertEquals("A deceased-owned Traditional IRA requires certified retirement treatment. "
                    + "The selected inheritance route does not support this account family.", refusal.detail());
            assertTrue(refusal.getMessage().contains("2033"));
            assertNull(on.controller().getAcceptedProjectionSnapshot());
        }
        try (var off = new ControllerScope(controller(directory.resolve("michigan-off.json"), false))) {
            off.controller().newPlan(reportedMichigan(beneficiary));
            var projection = off.controller().getCurrentProjection();
            assertNotNull(projection);
            assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_VERSION,
                    off.controller().getAcceptedProjectionSnapshot().version());
            var opening = projection.getFirstYear();
            assertEquals(2033, opening.getCalendarYear());
            assertEquals(StateTaxJurisdiction.MI, opening.getStateTaxJurisdiction());
            assertTrue(opening.stateLocalTaxesDisabled());
            money("0", opening.getRequiredMinimumDistribution());
            money("0", BoundedNiitProjectionTest.niit(opening).tax());
        }
    }

    @Test
    void mixedHistoryPreservesAuthorityLedgerAndBothSwaps() throws Exception {
        var originalPath = directory.resolve("mixed-original.json");
        var copy = directory.resolve("mixed-copy.json");
        CompleteProjectionSnapshot owner;
        CompleteProjectionSnapshot beneficiary;
        try (var session = new ControllerScope(controller(directory.resolve("history-settings.json"), false))) {
            var controller = session.controller();
            controller.newPlan(mixed(true, false));
            assertNotNull(controller.getCurrentProjection());
            owner = controller.getAcceptedProjectionSnapshot();
            controller.saveCurrentAsBaseline("Owner history");
            var plan = controller.getCurrentPlan();
            SpousalBeneficiaryIraRmdExecutionTest.select(plan);
            controller.invalidateProjection();
            assertNotNull(controller.getCurrentProjection());
            beneficiary = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(owner.id(), beneficiary.id());
            controller.saveAs(originalPath);
            controller.save();
            controller.saveAs(copy);
        }
        try (var session = new ControllerScope(controller(directory.resolve("reopen-settings.json"), true))) {
            var reopened = session.controller();
            reopened.open(copy);
            reopened.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertSavedResult(beneficiary, reopened);
            for (var expected : List.of(owner, beneficiary)) {
                assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                        .get(20, TimeUnit.SECONDS)));
                var actual = assertSavedResult(expected, reopened);
                assertTrue(actual.annual().traditionalOwnershipForReporting(actual).apply(2041).stream()
                        .filter(java.util.Objects::nonNull).anyMatch(row ->
                                row.effectiveRmdRecipient().orElse(null) == AccountOwnership.SPOUSE));
                money("72000", actual.restoreProjection().getFirstYear().getRequiredMinimumDistribution());
                reopened.save();
            }
        }
    }

    private static CompleteProjectionSnapshot assertSavedResult(CompleteProjectionSnapshot expected, ApplicationController reopened) {
        var actual = reopened.getAcceptedProjectionSnapshot();
        assertEquals(expected.id(), actual.id());
        assertEquals(expected.sourcePlanId(), actual.sourcePlanId());
        assertEquals(reopened.getAnalysisSessionId(), actual.owner()); // Save As binds the component to the copy.
        assertEquals(expected.version(), actual.version());
        assertEquals(expected.inputsDocument(), actual.inputsDocument());
        assertEquals(expected.inputDigest(), actual.inputDigest());
        assertEquals(expected.provenance(), actual.provenance());
        assertTrue(expected.annual().equals(actual.annual()), "Retained financial graph changed");
        assertEquals(expected.summary(), actual.summary());
        return actual;
    }

    public static RetirementPlan spousalIra(boolean beneficiary, boolean brokerage) {
        return scheduledIra(true, beneficiary, brokerage, 1970, "100000");
    }

    public static RetirementPlan scheduledIra(boolean primaryDies, boolean beneficiary, boolean brokerage,
            int survivorBirth, String survivorBalance) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", survivorBalance, 1960, survivorBirth);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(a -> a.getType() == AccountType.ROTH_IRA).toList()
                .forEach(portfolio::removeAccount);
        portfolio.addAccount(AccountFactory.create(AccountType.ROTH_IRA,
                primaryDies ? "Surviving spouse Roth IRA" : "Surviving primary Roth IRA",
                primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, new BigDecimal("10000")));
        if (brokerage) portfolio.addAccount(AccountFactory.create(AccountType.BROKERAGE, "Synthetic joint Brokerage",
                AccountOwnership.JOINT, new BigDecimal("100000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2040, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD)));
        return plan;
    }

    public static RetirementPlan mixed(boolean primaryDies, boolean beneficiary) {
        var plan = FederalOnlyExecutionTest.expandedEmployerPlan(primaryDies, beneficiary);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getTaxTreatment() == TaxTreatment.CASH
                || a.getTaxTreatment() == TaxTreatment.TAXABLE).forEach(a -> a.setCurrentBalance(new BigDecimal("10000")));
        return plan;
    }

    public static RetirementPlan fundedSurvivor() {
        var plan = spousalIra(false, true);
        plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getType() == AccountType.CHECKING)
                .forEach(account -> account.setCurrentBalance(BigDecimal.ZERO));
        var date = LocalDate.of(2040, 1, 1);
        plan.getHousehold().addExpense(new Expense("Synthetic death year spending", new BigDecimal("50000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        return plan;
    }

    public static RetirementPlan cutoff() {
        return scheduledIra(true, true, true, 1965, "246000");
    }

    public static RetirementPlan reportedMichigan(boolean beneficiary) {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.SPOUSE_DIES, 2033, "246000", "123000", true);
        if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.michigan()));
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA).toList()
                .forEach(accounts::removeAccount);
        accounts.addAccount(AccountFactory.create(AccountType.ROTH_IRA, "Synthetic survivor Roth IRA",
                AccountOwnership.PRIMARY, new BigDecimal("10000")));
        return plan;
    }

    public static RetirementPlan preRbd(boolean beneficiary) {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.BROKERAGE, "Synthetic joint Brokerage",
                AccountOwnership.JOINT, new BigDecimal("100000")));
        return plan;
    }

    private static Projection runFrozen(RetirementPlan plan) {
        var inputs = CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(plan));
        var complete = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var frozen = CompleteProjectionSnapshot.captureFrozenAdvancedIra(UUID.randomUUID(), inputs, complete, java.time.Instant.now());
        return frozen.restoreProjection();
    }

    private static BigDecimal closingByTaxTreatment(ProjectionYear row, TaxTreatment treatment) {
        return row.getEndingAccountSnapshots().stream().filter(account -> account.getAccount().getTaxTreatment() == treatment)
                .map(ProjectedAccountSnapshot::getEndingBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void assertDeathYearIra(ProjectionYear row) {
        assertNotNull(row);
        money("40000", row.getRequiredMinimumDistribution());
        money("20000", row.getRothConversion());
        money("60000", row.getAdjustedGrossIncome());
        money("2840", row.getFederalIncomeTax());
    }

    private static ApplicationController controller(Path settings, boolean stateEnabled) throws Exception {
        var controller = new ApplicationController(new JsonRetirementPlanRepository(), new JsonApplicationSettingsRepository(settings));
        controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                FinancialCalculationMode.ADVANCED, stateEnabled).toCompletableFuture().get(15, TimeUnit.SECONDS);
        return controller;
    }

    private record ControllerScope(ApplicationController controller) implements AutoCloseable {
        @Override public void close() { controller.getSettingsService().close(); }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " differs from " + actual);
    }
}
