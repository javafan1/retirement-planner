package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration;
import com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.*;
import static org.junit.jupiter.api.Assertions.*;

/** G2D controls outside the original compatibility register. */
class FederalAdmissionRepairTest {
    private static final BigDecimal RESERVE = new BigDecimal("10000");
    @TempDir Path directory;

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void strictIraCashInventory(boolean primaryDies, boolean beneficiary) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var type : AccountType.values()) {
                if (type.getTaxTreatment() != TaxTreatment.CASH) continue;
                var plan = originalSurvivorConversion(primaryDies, beneficiary);
                plan.getAccountPortfolio().addAccount(AccountFactory.create(
                        type, "Synthetic joint reserve", JOINT, RESERVE));
                compare(session, plan, type.name(), false);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void mixedSuccessionWithoutInvestmentIncome(boolean primaryDies, boolean beneficiary) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            compare(session, sixFamilyPostRbdPlan(primaryDies, beneficiary), "six", true);
            compare(session, expandedEmployerPlan(primaryDies, beneficiary), "empty taxable positions", true);

            var pretax = sixFamilyPostRbdPlan(primaryDies, beneficiary);
            var accounts = pretax.getAccountPortfolio();
            accounts.getAccounts().stream().filter(a -> a.getType() == ROTH_401K)
                    .toList().forEach(accounts::removeAccount);
            compare(session, pretax, "two pretax families", true);
            accounts.getAccounts().stream().filter(a -> a.getType() == TRADITIONAL_403B)
                    .toList().forEach(accounts::removeAccount);
            replaceIraProduct(pretax, 0, SEP_IRA);
            compare(session, pretax, "SEP and employer", true);

            var rollover = originalSurvivorConversion(primaryDies, beneficiary);
            replaceIraProduct(rollover, 0, ROLLOVER_IRA);
            rollover.getAccountPortfolio().addAccount(AccountFactory.create(
                    ROTH_IRA, "Original Roth", primaryDies ? PRIMARY : SPOUSE, RESERVE));
            compare(session, rollover, "Rollover and Roth", true);

            var sep = originalSurvivorConversion(primaryDies, beneficiary);
            replaceIraProduct(sep, 0, SEP_IRA);
            sep.getAccountPortfolio().addAccount(AccountFactory.create(BROKERAGE, "Empty", PRIMARY, BigDecimal.ZERO));
            compare(session, sep, "SEP and empty Brokerage", true);
        }
    }

    @ParameterizedTest
    @CsvSource({"SEP_IRA,TRADITIONAL_401K", "SEP_IRA,BROKERAGE",
            "TRADITIONAL_GOVERNMENTAL_457B,ROTH_GOVERNMENTAL_457B", "ROTH_403B,ROTH_GOVERNMENTAL_457B"})
    void mixedSingleWithoutInvestmentIncome(AccountType original, AccountType companion) throws Exception {
        var plan = CompatibilityFixtures.planForResults(directory, "L03-MI-product-" + original.name() + "-PRIMARY");
        plan.getAccountPortfolio().addAccount(AccountFactory.create(companion, "Companion", PRIMARY,
                companion == BROKERAGE ? BigDecimal.ZERO : RESERVE));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            compare(session, plan, original.name() + "/" + companion.name(), true);
        }
    }

    private void compare(TaxCompatibilityTest.Session session, RetirementPlan plan, String id, boolean bounded)
            throws Exception {
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var expected = session.observe(id, new CompatibilityFixtures.Scenario(plan, false));
        assertEquals(bounded ? 9 : 5, expected.get("authority"), id);
        var legacy = session.controller.getAcceptedProjectionSnapshot();
        var fixtures = new CompatibilityFixtures(directory);
        for (var route : List.of("I02null", "I02bas", "I02adv")) {
            var policy = fixtures.create(route + "-MI-single").plan();
            var independent = legacy.restoreExecutionPlan();
            independent.copyFinancialCalculationModeFrom(policy);
            independent.setIndependentTaxPolicy(policy.getIndependentTaxPolicy());
            assertEquals(switch (route) {
                case "I02null" -> null;
                case "I02bas" -> FinancialCalculationMode.BASIC;
                default -> FinancialCalculationMode.ADVANCED;
            }, independent.getFinancialCalculationMode(), id);
            var before = CompleteProjectionSnapshot.freeze(independent);
            if (independent.getRothConversionRequest() != null && independent.getRothConversionRequest().isEnabled()) {
                assertTrue(RothConversionConfiguration.scheduling(independent, false).supported(), id);
                RothConversionConfiguration.validateTransition(independent, independent.getRothConversionRequest());
            }
            var observed = session.observe(id, new CompatibilityFixtures.Scenario(independent, false));
            assertEquals(bounded ? 10 : 4, observed.get("authority"), () -> id + " " + observed.get("msg"));
            var accepted = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(before, accepted.planDocument());
            assertEquals(before, CompleteProjectionSnapshot.freeze(independent));
            for (var field : List.of("schema", "rows", "ledgerDigest", "replay", "ownerAccessible")) {
                assertEquals(expected.get(field), observed.get(field), id + " " + field);
            }
            if (bounded) assertEquals(expected.get("evidence"), observed.get("evidence"), id);
            for (var year : accepted.annual().years()) {
                var sources = legacy.annual().years().get(year.index()).sources();
                assertEquals(year.sources(), sources.stream().filter(s -> s.calculationMode() == null).toList(), id);
                var niit = year.sources().stream().filter(s -> s.niit() != null).findFirst().orElseThrow().niit();
                assertEquals(0, niit.tax().signum());
                if (bounded) assertEquals(new BoundedNiitAuthority.Exclusions(false, false, false), niit.boundedExclusions());
                else assertNull(niit.boundedExclusions());
            }
        }
    }
}
