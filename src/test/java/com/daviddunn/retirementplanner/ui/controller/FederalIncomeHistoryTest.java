package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityTerms;
import com.daviddunn.retirementplanner.domain.financial.ContractualPremiumPolicy;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.domain.financial.ContractualPremiumDomainTest.premium;
import static org.junit.jupiter.api.Assertions.*;

public class FederalIncomeHistoryTest {
    public static RetirementPlan example(Path folder, String example) throws Exception {
        String id = switch (example) {
            case "Contract" -> "I01null-MI-annuity";
            case "Premium" -> "I01adv-MI-coupleSpouseDiesFullLifeSchedBen";
            case "Access" -> "I01bas-MI-couplePrimaryDiesYoungCondLife";
            case "Sources" -> "I01adv-MI-coupleSpouseDiesRmdConvertSched";
            default -> throw new IllegalArgumentException(example);
        };
        var plan = CompatibilityFixtures.planForResults(folder, id);
        switch (example) {
            case "Contract" -> {
                assertNull(plan.getFinancialCalculationMode());
                var original = plan.getConditionalBenefits().getFirst();
                var a = original.annuityTerms();
                var terms = new NonqualifiedAnnuityTerms(a.acquisitionDate(), a.taxAnnuityStartingDate(),
                        a.excludedPerPayment(), a.originalInvestment(), a.openingInvestment(), a.basisAsOf(),
                        NonqualifiedAnnuityTerms.Qualification.PERSONAL_GENERAL_RULE_FIXED_SINGLE_LIFE_V2);
                plan.setConditionalBenefits(List.of(BenefitFixtures.change(original, "annuityTerms", terms)));
            }
            case "Premium" -> {
                for (var insured : ContractualPremiumPolicy.Insured.values()) {
                    plan.getHousehold().addExpense(premium("1200", insured,
                            LocalDate.of(2034, 7, 1), LocalDate.of(2035, 3, 31)));
                }
            }
            case "Sources" -> {
                FederalOnlyExecutionTest.replaceIraProduct(plan, 1, AccountType.ROLLOVER_IRA);
                assertTrue(new RothConversionDestinationService().apply(plan, FederalRothAuthoringTest.extend(plan, true)).changed());
            }
        }
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Contract", "Premium", "Access", "Sources"})
    void savedRoles(String example, @TempDir Path folder) throws Exception {
        var plan = example(folder, example);
        try (var session = new TaxCompatibilityTest.Session(folder, true)) {
            var outcome = session.observe(example, new CompatibilityFixtures.Scenario(plan, true));
            assertEquals("CALCULATED", outcome.get("outcome"), outcome::toString);
            var controller = session.controller;
            var result = controller.getAcceptedProjectionSnapshot();
            assertEquals(4, result.version());
            assertEquals(example.equals("Access"), result.appliesOwnerAccessibleSuccessors());
            if (example.equals("Sources")) FederalRothAuthoringTest.assertOwnerReport(result);
            if (Boolean.getBoolean("aledrix.g1h3.fixtures")) {
                var path = Files.createDirectories(Path.of("target", "b2g1h3", "windows")).resolve(example + ".json");
                assertFalse(Files.exists(path));
                controller.saveAs(path);
                controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                controller.newPlan();
                controller.open(path);
                controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(result.annual(), controller.getAcceptedProjectionSnapshot().annual());
            }
            StateAdmissionTest.verifyHistory(folder, controller, result);
        }
    }
}
