package com.daviddunn.retirementplanner.ui.charts;

import com.daviddunn.retirementplanner.app.export.*;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.noninvestable.*;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.MortalityCategory;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType;
import com.daviddunn.retirementplanner.domain.model.EconomicAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import javafx.scene.control.ComboBox;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ProjectionPdfExportTest {
    @BeforeAll static void startFx() throws Exception { ProjectionChartViewTest.startFx(); }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"Contract", "Premium", "Access", "Sources", "Medicare"})
    void federalIncomeReportsFollowSavedRoles(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, true);
        var plan = example.equals("Medicare")
                ? com.daviddunn.retirementplanner.ui.controller.MedicareSettlementHistoryTest.crossing(folder, "I01")
                : com.daviddunn.retirementplanner.ui.controller.FederalIncomeHistoryTest.example(folder, example);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var baseline = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(folder.resolve("original.json"));
        controller.saveCurrentAsBaseline("Before edit");
        if (example.equals("Medicare")) {
            var household = plan.getHousehold();
            household.removeExpense(household.getExpenses().getFirst());
            household.addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                    "Living", new BigDecimal("30000")));
        } else if (example.equals("Sources")) {
            var request = plan.getRothConversionRequest();
            plan.setRothConversionRequest(new RothConversionRequest(true, 2035, request.getAnnualAmount(), null,
                    request.getStrategy(), request.getFrequency(), null,
                    new RothConversionRequest.Scheduling(1, 2037, request.getScheduling().rmdSchedulingPolicy())));
        } else {
            plan.getAccountPortfolio().getAccounts().getLast().deposit(BigDecimal.ONE);
        }
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var edited = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(baseline.inputDigest(), edited.inputDigest());
        controller.save();
        var fork = folder.resolve("fork.json");
        controller.saveAs(fork);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(fork);
        awaitProjectionRestoration(controller);
        for (var expected : List.of(edited, baseline, edited)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                        .get(30, java.util.concurrent.TimeUnit.SECONDS)));
                controller.save();
            }
            var current = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), current.id());
            assertEquals(expected.annual(), current.annual());
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(controller);
                var projection = controller.peekCurrentProjection();
                summary.load(controller.getCurrentPlan(), projection, current.restoreNonInvestable());
                var banner = (javafx.scene.control.Label) summary.lookup("#summary-applied-roth");
                assertEquals(expected.rothConversionDisclosure(), banner.getText());
                var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                yearly.load(projection, current.restoreNonInvestable(), current);
                var header = ((javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy")).getText();
                assertTrue(header.contains("NIIT: Not Modeled"));
                assertTrue(header.contains(banner.getText()));
                var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                ledger.refreshProjections();
                var policy = ((javafx.scene.control.Label) ((javafx.scene.control.TitledPane)
                        ledger.lookup("#ledger-technical")).getContent()).getText();
                assertTrue(policy.contains("NIIT: Not Modeled"));
                assertTrue(policy.contains(banner.getText()));
                var pdf = runResultsPdf(summary, folder, true);
                assertEquals(pdf, runResultsPdf(summary, folder, false));
                assertTrue(pdf.contains(expected.id().toString()));
                assertTrue(pdf.contains("NIIT: Not Modeled"));
                assertFalse(pdf.contains("Federal calculation mode"));
                switch (example) {
                    case "Medicare" -> {
                        boolean crossing = expected == baseline;
                        var first = projection.getFirstYear();
                        assertF1Money(crossing ? "3583.20" : "2434.80", first.getAnnualMedicarePremium());
                        assertEquals(first.getAdjustedGrossIncome(), first.getModifiedAdjustedGrossIncome());
                        assertTrue(pdf.contains(crossing ? "387K" : "466K"));
                        assertFalse(pdf.contains(crossing ? "466K" : "387K"));
                    }
                    case "Contract" -> {
                        assertFalse(banner.isVisible());
                        assertTrue(pdf.contains("closing recoverable investment"));
                        assertFalse(pdf.contains("Domestic standard-deduction NIIT subset"));
                    }
                    case "Premium" -> {
                        assertTrue(pdf.contains("Applied Roth schedule"));
                        assertTrue(pdf.contains("Original source"));
                        assertTrue(pdf.contains("excluded") && pdf.contains("10,000"));
                        assertTrue(header.contains("SPOUSE AS BENEFICIARY"), header);
                    }
                    case "Access" -> {
                        assertTrue(header.contains("Owner-Accessible V1"));
                        assertTrue(policy.contains("Owner-Accessible V1"));
                        assertTrue(pdf.contains("Owner-Accessible V1"));
                        assertTrue(pdf.contains("1,613.64"));
                    }
                    case "Sources" -> {
                        boolean successor = expected == baseline;
                        assertTrue(banner.getText().contains(successor ? "2035–2060" : "2035–2037"));
                        assertTrue(pdf.contains(successor ? "$200,000.00" : "$75,000.00"));
                        assertTrue(pdf.contains("Original source"));
                        assertEquals(successor, pdf.contains("Successor source"));
                        var selector = (ComboBox<?>) ledger.lookup("#ledger-year");
                        selector.getSelectionModel().select(selector.getItems().indexOf(2042));
                        var table = (javafx.scene.control.TableView<?>) ledger.lookup("#ledger-accounts");
                        table.getSelectionModel().select(1);
                        var text = ((javafx.scene.control.TextArea) ledger.lookup("#ledger-account-detail")).getText();
                        assertEquals("PRIMARY", table.getColumns().get(4).getCellData(1));
                        var owner = "original SPOUSE, effective PRIMARY";
                        assertEquals(successor, text.contains(owner), text);
                        assertEquals(successor, pdf.contains(owner));
                        var pane = new com.daviddunn.retirementplanner.ui.summary.ProjectionYearDetailsPane(
                                projection.getYearAt(8), null, BigDecimal.ZERO, null);
                        var content = ((javafx.scene.control.ScrollPane) pane.getCenter()).getContent();
                        assertEquals(successor, content.lookupAll(".label").stream().anyMatch(node ->
                                node instanceof javafx.scene.control.Label label && label.getText().contains(owner)));
                    }
                }
            });
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            "I01null-MI-single", "I02bas-MI-single", "I05null-MI-single", "I06bas-MI-single",
            "I02null-MI-product-SEP_IRA-PRIMARY", "I02-MI-productGrow-ROTH_403B-PRIMARY",
            "I02null-MI-successSpouseDiesRmdPostReserveBen-SIMPLE_IRA-SPOUSE",
            "I02bas-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY",
            "I02-FL-positive", "I02null-MI-singleCashGrow", "I02bas-MI-coupleSpouseDiesRmdConvertSchedBen",
            "I02null-FL-strictSavings", "I02bas-FL-sixFamily",
            "I02null-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I01null-MI-productRmd-SEP_IRA-PRIMARY", "I01-MI-productConvert-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-productConvertAvailable-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01null-MI-product-ROTH_403B-SPOUSE", "I01adv-MI-productGrow-ROTH_GOVERNMENTAL_457B-PRIMARY",
            "I01null-MI-couplePrimaryDiesYoung",
            "I01adv-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "I01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-reportedBen",
            "I01null-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY",
            "I01adv-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY",
            "I01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY",
            "I01adv-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01adv-FL-all18Owner", "I01-FL-all18SpouseDiesBen",
            "I01adv-FL-cutoff", "I01-MI-scheduledBen", "I01null-MI-coupleSpouseDiesRmdConvertSched",
            "I01adv-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY",
            "I05-MI-singleRmdConvertBroker", "I03-MI-singleRmdEmployer",
            "L02-MI-productTaxFund-MONEY_MARKET-PRIMARY", "L02-MI-singleRmdEmployer"})
    void restoredStateAdmissionsUseBothResultsPdfActions(String id, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, id.startsWith("L02"));
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder, id);
        if (id.contains("YoungReserveOwner-TRADITIONAL_GOVERNMENTAL_457B")) {
            plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("60000"));
        }
        controller.newPlan(plan);
        if (plan.getIndependentTaxPolicy() != null) {
            assertNull(controller.getCurrentProjection());
            runIndependentNiit(controller);
        } else {
            var run = controller.beginBasicProjection();
            run.completion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, controller.finishControlledArkansasProjection(run));
        }
        var accepted = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("accepted.json");
        controller.saveAs(file);
        controller.newPlan();
        controller.open(file);
        awaitProjectionRestoration(controller);
        if (id.startsWith("I02") && (id.contains("LateReserveComboOwner") || id.contains("-ROTH_IRA-")
                || id.endsWith("sixFamily"))) {
            assertTamperedIndependentInputsRefused(accepted);
            assertReplayWithoutInstalledRules(file, false);
        }
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), accepted.restoreNonInvestable());
            String pdf = runResultsPdf(results, folder, true);
            assertEquals(pdf, runResultsPdf(results, folder, false));
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            if (accepted.independentTaxPolicy()) {
                assertTrue(pdf.contains(accepted.id().toString()));
                assertTrue(pdf.contains(id.startsWith("I02") || id.startsWith("I06") ? "NIIT: CALCULATED" : "NIIT: Not Modeled"));
            }
            if (id.startsWith("I01") || id.startsWith("I02")) {
                assertTrue(pdf.contains("State income tax: OFF"));
                assertFalse(pdf.contains("Federal calculation mode"));
                assertFederalDetailsAndLedger(controller);
                if (id.startsWith("I02")) {
                    boolean bounded = accepted.provenance().contains("/BOUNDED/");
                    assertEquals(bounded, pdf.contains("Limited-scope NIIT"), id);
                    if (id.endsWith("sixFamily")) {
                        assertTrue(bounded);
                        var transfer = accepted.annual().rothSuccession().transfers().getFirst();
                        assertEquals("2041-01-01", transfer.effectiveDate().toString());
                        assertEquals("Survivor Roth IRA",
                                accepted.annual().accounts().get(transfer.destination().account()).name());
                        assertF1Money("350000", transfer.amount());
                        for (var value : java.util.List.of("No activity in the excluded categories", "Decedent 401(k)",
                                "Decedent 403(b) A", "Decedent 403(b) B", "60,000", "77,501.65")) {
                            assertTrue(pdf.contains(value), () -> value + " missing from " + pdf);
                        }
                    } else if (id.endsWith("strictSavings")) {
                        assertFalse(bounded);
                        assertTrue(pdf.contains("20,000") && pdf.contains("40,000"));
                    }
                    if (id.endsWith("positive")) {
                        assertTrue(pdf.contains("218.88") && pdf.contains("Brokerage income and gains"));
                    } else if (id.endsWith("CashGrow")) {
                        assertTrue(pdf.contains("taxable cash growth"));
                    } else if (id.contains("-ROTH_IRA-")) {
                        assertTrue(pdf.contains("No activity in the excluded categories"));
                    }
                }
                // Details show the household total. The PDF lists successor receipts separately.
                if (id.contains("-ROTH_IRA-")) {
                    assertTrue(pdf.contains(id.contains("Young") ? "2028-01-01" : "2038-01-01"));
                    assertTrue(pdf.contains(id.contains("Young") ? "580,000" : "780,522"));
                } else if (accepted.provenance().contains("SURVIVOR-CONVERSION")) {
                    var request = accepted.restoreInputs().getRothConversionRequest();
                    assertTrue(pdf.contains("Roth End Year") && pdf.contains("When RMDs Begin"));
                    assertTrue(pdf.contains(request.getScheduling().rmdSchedulingPolicy().label()));
                    assertTrue(pdf.contains(id.contains("ConvertSched") ? "25,000" : "20,000"));
                } else if (id.contains("all18")) {
                    for (var value : java.util.List.of("22,000", "25,945.95", "12,972.97",
                            id.endsWith("Ben") ? "28,540.53" : "27,170.73", "Survivor Roth IRA", "2041-01-01",
                            "$350000", "$50000", "$75000")) {
                        assertTrue(pdf.contains(value), () -> value + " missing from " + pdf);
                    }
                } else if (id.contains("LateReserveCombo")) {
                    assertEquals(0, new BigDecimal("30094.02").compareTo(accepted.annual().years().get(3).rmdDuring()));
                    assertEquals(0, new BigDecimal("44856.59").compareTo(accepted.annual().years().getLast().rmdDuring()));
                    assertTrue(pdf.contains("20,062.68") && pdf.contains("34,870.85"), id);
                    assertEquals(id.contains("Owner"), pdf.contains("404,501.83"), id);
                    assertEquals(id.contains("Owner"), pdf.contains("9,985.74"), id);
                } else if (id.contains("reportedBen")) {
                    assertEquals(0, new BigDecimal("19118.96").compareTo(accepted.annual().years().getLast().rmdDuring()));
                    assertTrue(pdf.contains("9,248.12"), id);
                } else if (id.contains("Dies")) {
                    assertTrue(pdf.contains(id.contains("Young") ? "1,613.64"
                            : id.contains("Ben") ? "36,065.77" : "20,946.50"), id);
                }
            }
            if (id.endsWith("Broker")) {
                assertTrue(pdf.contains("Brokerage basis is unknown"));
                assertTrue(pdf.contains("NIIT may apply"));
                assertTrue(pdf.contains("Michigan"));
            }
            if (id.contains("Employer") || id.contains("MONEY_MARKET")) {
                assertTrue(pdf.contains("ESTIMATED STATE INCOME TAX (BASIC)"));
                assertTrue(pdf.contains(id.contains("Employer") ? "1,535.32" : "3,060.00"));
                assertF1Money("4.25", controller.getCurrentProjection().getFirstYear()
                        .basicEstimatedStateTax().orElseThrow().estimate().assumptions().planningRate());
            }
        });
    }

    private static void assertFederalDetailsAndLedger(ApplicationController controller) {
        var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
        ledger.refreshProjections();
        var selector = (ComboBox<?>) ledger.lookup("#ledger-year");
        var table = (javafx.scene.control.TableView<?>) ledger.lookup("#ledger-accounts");
        var accounts = controller.getCurrentPlan().getAccountPortfolio().getAccounts();
        for (var year : controller.peekCurrentProjection().getYears()) {
            int index = selector.getItems().indexOf(year.getCalendarYear());
            assertTrue(index >= 0);
            selector.getSelectionModel().select(index);
            for (int i = 0; i < accounts.size(); i++) {
                assertEquals(accounts.get(i).getType().toString(), table.getColumns().get(2).getCellData(i));
                assertEquals(accounts.get(i).getOwnership().toString(), table.getColumns().get(3).getCellData(i));
                var death = controller.getCurrentPlan().getPlanningAssumptions().getDeathScenarioAssumptions();
                if (accounts.get(i).getType().isRothEmployerPlan() && death.getDeathYear() != null) {
                    boolean transferred = year.getCalendarYear() > death.getDeathYear();
                    var survivor = death.getDeathScenario() == DeathScenario.PRIMARY_DIES ? "SPOUSE" : "PRIMARY";
                    assertEquals(transferred ? survivor + " (recipient)" : "Unavailable", table.getColumns().get(4).getCellData(i));
                    assertEquals(transferred ? "Transferred out" : "Restricted", table.getColumns().get(5).getCellData(i));
                }
                var account = accounts.get(i);
                var deceased = death.getDeathScenario() == DeathScenario.PRIMARY_DIES ? "PRIMARY" : "SPOUSE";
                if (death.getDeathYear() != null && year.getCalendarYear() >= death.getDeathYear()
                        && account.getOwnership().name().equals(deceased)
                        && (i == 0 || account.getType() == AccountType.ROTH_IRA
                                || account.getType() == AccountType.TRADITIONAL_IRA)) {
                    boolean roth = account.getType() == AccountType.ROTH_IRA;
                    boolean beneficiary = !roth && controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions()
                            .getSpousalInheritance().treatment() == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY;
                    var survivor = death.getDeathScenario() == DeathScenario.PRIMARY_DIES ? "SPOUSE" : "PRIMARY";
                    boolean atDeath = year.getCalendarYear() == death.getDeathYear();
                    boolean minimumDue = !roth && atDeath && (death.getDeathYear() == 2037 || death.getDeathYear() == 2040);
                    assertEquals(minimumDue ? survivor + " (RMD recipient)"
                            : atDeath ? "Unavailable" : survivor + (beneficiary ? " (beneficiary)" : ""),
                            table.getColumns().get(4).getCellData(i));
                    assertEquals(minimumDue ? "Death-year RMD"
                            : atDeath ? "Restricted" : beneficiary ? "Spouse as Beneficiary" : "Spouse as Owner",
                            table.getColumns().get(5).getCellData(i));
                }
            }
            var details = new com.daviddunn.retirementplanner.ui.summary.ProjectionYearDetailsPane(
                    year, null, BigDecimal.ZERO, null);
            var content = ((javafx.scene.control.ScrollPane) details.getCenter()).getContent();
            var modeLabel = content.lookup("#year-financial-calculation-mode");
            if (controller.getAcceptedProjectionSnapshot().version() == 2) {
                var mode = controller.getAcceptedProjectionSnapshot().restoreInputs().getFinancialCalculationMode();
                assertTrue(((javafx.scene.control.Label) modeLabel).getText().contains(mode.label()));
            } else {
                assertNull(modeLabel);
            }
            var converted = com.daviddunn.retirementplanner.ui.util.UIFormatters.money(year.getRothConversion());
            assertTrue(content.lookupAll(".label").stream().anyMatch(node ->
                    node instanceof javafx.scene.control.Label label && converted.equals(label.getText())), converted);
            var minimum = com.daviddunn.retirementplanner.ui.util.UIFormatters.money(year.getRequiredMinimumDistribution());
            assertTrue(content.lookupAll(".label").stream().anyMatch(node ->
                    node instanceof javafx.scene.control.Label label && minimum.equals(label.getText())), minimum);
            var ending = com.daviddunn.retirementplanner.ui.util.UIFormatters.money(year.getEndingInvestableAssets());
            assertTrue(content.lookupAll(".label").stream().anyMatch(node ->
                    node instanceof javafx.scene.control.Label label && ending.equals(label.getText())), ending);
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            "I02-MI-couplePrimaryDiesYoung", "I02-MI-all18Ben", "I02bas-FL-all18SpouseDiesOwner",
            "I02-MI-scheduledBen", "I01-MI-coupleSpouseDiesFullSchedBen",
            "L01-MI-couplePrimaryDiesFullSchedOwner", "L03-MI-couplePrimaryDiesCondLife",
            "L01-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "L03-MI-successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE"})
    void restoredSuccessionUsesBothResultsPdfActions(String id, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder, id);
        controller.newPlan(plan);
        if (plan.getIndependentTaxPolicy() != null) {
            assertNull(controller.getCurrentProjection());
            runIndependentNiit(controller);
        } else assertNotNull(controller.getCurrentProjection());
        var accepted = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("succession.json");
        controller.saveAs(file);
        controller.newPlan();
        controller.open(file);
        awaitProjectionRestoration(controller);
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), accepted.restoreNonInvestable());
            String pdf = runResultsPdf(results, folder, true);
            assertEquals(pdf, runResultsPdf(results, folder, false));
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            if (accepted.independentTaxPolicy()) {
                assertTrue(pdf.contains(accepted.id().toString()));
                assertTrue(pdf.contains(id.startsWith("I02") ? "NIIT: CALCULATED" : "NIIT: Not Modeled"));
            }
            if (id.equals("I02-MI-couplePrimaryDiesYoung")) {
                assertTrue(pdf.contains("Owner-Accessible V1"));
                assertTrue(pdf.contains("1,613.64"));
            }
            if (id.contains("all18")) {
                assertTrue(pdf.contains("Limited-scope NIIT"));
                assertTrue(pdf.contains("NIIT scope"));
                assertTrue(pdf.contains("embedded gains"));
                assertTrue(pdf.contains(id.endsWith("Ben") ? "103,405" : "92,035"));
            }
            var expected = id.contains("all18") ? "72,000" : id.equals("I02-MI-couplePrimaryDiesYoung") ? "908K"
                    : id.contains("Full") ? "78,360" : id.contains("scheduled") ? "40,000"
                    : id.contains("Life") ? "10,000" : id.contains("Young") ? "580,000" : "565,391";
            assertTrue(pdf.contains(expected), () -> expected + " missing from " + id);
        });
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"L01-FL-singleConvertSched",
            "L03-FL-singleConvertSched", "L03-FL-singleConvertBrokerSched",
            "I02null-MI-singleConvertSched", "I02bas-MI-singleConvertBrokerSched"})
    void ordinaryFederalSchedulingUsesBothResultsPdfActions(String id, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder, id);
        controller.newPlan(plan);
        if (plan.getIndependentTaxPolicy() != null) runIndependentNiit(controller);
        else assertNotNull(controller.getCurrentProjection());
        var accepted = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("ordinary.json");
        controller.saveAs(file);
        controller.newPlan();
        controller.open(file);
        awaitProjectionRestoration(controller);
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), accepted.restoreNonInvestable());
            String pdf = runResultsPdf(results, folder, true);
            assertEquals(pdf, runResultsPdf(results, folder, false));
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            assertTrue(pdf.contains("Applied Roth schedule") && pdf.contains("25,000"), id);
            assertTrue(pdf.contains("Original sources only") && pdf.contains("household RMDs"), id);
            assertFalse(pdf.contains("only the survivor's own RMDs"));
            assertFederalDetailsAndLedger(controller);
        });
    }

    @Test void stagedBasicRefusalAndCanceledWorkPreserveResultsViewAndSavePdf(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var store = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analyses")));
        var controller = new ApplicationController(
                new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository(),
                new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings.json")), store);
        var release = new java.util.concurrent.CountDownLatch(1);
        store.background(() -> {
            assertTrue(release.await(15, java.util.concurrent.TimeUnit.SECONDS));
            return null;
        });
        try {
            ProjectionChartViewTest.fx(() -> {
                var plan = ArkansasProjectionIntegrationTest.surplusPlan("1000000", 1);
                plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
                controller.newPlan(plan);
                var projection = controller.getCurrentProjection();
                var accepted = controller.getAcceptedProjectionSnapshot();
                var chart = controller.getAcceptedProjectionChart(projection);
                var summary = new ResultsSummaryView(controller);
                summary.load(plan, projection, accepted.restoreNonInvestable());
                var report = summary.prepareProjectionPdfReport();
                String viewed = runResultsPdf(summary, folder, true);
                plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC);
                ArkansasProjectionIntegrationTest.selectArkansas(plan);
                plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("999999"));
                controller.markModified();
                controller.invalidateProjection();
                assertThrows(ApplicationController.BasicProjectionUnavailable.class, controller::beginBasicProjection);
                assertEquals(viewed, runResultsPdf(summary, folder, false));
                var zero = BigDecimal.ZERO;
                plan.setBasicStateTaxEstimatorAssumptions(new com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions(
                        1, com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AR,
                        new BigDecimal("4"), zero, zero, new BigDecimal("100"), zero, zero, false,
                        com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
                var ticket = controller.beginBasicProjection();
                controller.cancelControlledProjection();
                assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                        controller.finishControlledArkansasProjection(ticket));
                assertSame(accepted, controller.getAcceptedProjectionSnapshot());
                assertSame(chart, controller.getAcceptedProjectionChart(projection));
                assertEquals(report, summary.prepareProjectionPdfReport());
                assertEquals(viewed, runResultsPdf(summary, folder, false));
                assertFalse(viewed.contains("Estimated State Income Tax (Basic)"));
            });
        } finally {
            release.countDown();
            assertTrue(store.drain(java.time.Duration.ofSeconds(10)).safeToExit());
            store.shutdownAfterSuccessfulDrain();
            controller.getAnalysisParameters().shutdown();
            controller.getSettingsService().close();
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"live", "ira", "401k", "403b", "457b", "roth", "mixed", "state-on"})
    void resultsHandlerExportsSelectedAcceptedProjection(String profile, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, profile.equals("state-on"));
        ProjectionChartViewTest.fx(() -> {
            var plan = switch (profile) {
                case "live", "state-on" -> SpousalIraRmdExecutionTest.fixture(DeathScenario.BOTH_SURVIVE, 2034,
                        "100000", "100000", false);
                case "ira", "457b" -> SpousalIraDeathYearExecutionTest.opening(false, true, 2040, "808000", "246000");
                case "401k", "403b" -> SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1965, "808000", "0");
                case "mixed" -> FederalOnlyExecutionTest.sixFamilyPostRbdPlan(false, false);
                default -> SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0", 1980, 1981);
            };
            var portfolio = plan.getAccountPortfolio();
            if (profile.equals("457b")) {
                FederalOnlyExecutionTest.replaceIraProduct(plan, 0, AccountType.TRADITIONAL_GOVERNMENTAL_457B);
            } else if (profile.equals("403b")) {
                var original = portfolio.getAccounts().getFirst();
                var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                        "Original contract", original.getOwnership(), original.getCurrentBalance());
                contract.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
                portfolio.replaceAccount(original, contract);
            } else if (profile.equals("roth")) {
                portfolio.getAccounts().forEach(portfolio::removeAccount);
                portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                        "Original Roth employer", AccountOwnership.PRIMARY, new BigDecimal("350000")));
                assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
            }

            controller.newPlan(plan);
            var projection = acceptedFixture(controller, folder);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var state = controller.getCurrentPlan().getProjectionState();
            if (profile.equals("live")) {
                assertTrue(accepted.appliesTaxableSurvivorship());
                assertTrue(accepted.annual().years().stream().flatMap(year -> year.balances().stream())
                        .noneMatch(balance -> balance.taxableSuccession() != null));
                var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                ledger.refreshProjections();
                assertTrue(((javafx.scene.control.Label) ledger.lookup("#ledger-scope")).getText()
                        .contains("Taxable/cash survivorship: V1"));
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                        .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                        .disable(com.fasterxml.jackson.databind.MapperFeature.ALLOW_COERCION_OF_SCALARS);
                var tree = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.valueToTree(accepted);
                for (var marker : List.of("missing", "unknown", "malformed")) {
                    var invalid = tree.deepCopy();
                    switch (marker) {
                        case "missing" -> invalid.remove("version");
                        case "unknown" -> invalid.put("version", 99);
                        default -> invalid.put("version", "V1");
                    }
                    assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                            () -> mapper.treeToValue(invalid, accepted.getClass()));
                }
            }
            if (!profile.equals("state-on")) {
                assertEquals(switch (profile) {
                    case "401k" -> 17;
                    case "403b" -> 18;
                    case "457b" -> 20;
                    case "roth", "mixed" -> 19;
                    default -> 16;
                }, accepted.annual().schemaVersion());
            }
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, accepted.restoreNonInvestable());
            String viewed = runResultsPdf(summary, folder, true);
            String saved = runResultsPdf(summary, folder, false);
            assertEquals(viewed, saved);
            if (profile.equals("live")) assertTrue(saved.replaceAll("\\s+", " ").contains("Taxable/cash survivorship: V1"));
            assertTrue(saved.contains(Integer.toString(projection.getFirstYear().getCalendarYear())));
            if (profile.equals("457b")) assertTrue(saved.contains("Traditional Governmental 457(b)"));
            if (profile.equals("roth")) assertTrue(saved.contains("Original Roth employer"));
            if (profile.equals("mixed")) assertTrue(saved.contains("Decedent Roth 401(k)"));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertSame(state, controller.getCurrentPlan().getProjectionState());
            assertSame(projection, controller.peekCurrentProjection());
        });
        if (profile.equals("live")) {
            var file = folder.resolve("no-transition.json");
            var accepted = controller.getAcceptedProjectionSnapshot();
            controller.saveAs(file);
            var reopened = pdfTestController(folder.resolve("reopened-live"), false);
            reopened.open(file);
            reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(accepted, reopened.getAcceptedProjectionSnapshot());
            assertTrue(reopened.getAcceptedProjectionSnapshot().appliesTaxableSurvivorship());
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"existing", "cash", "sep-simple", "expanded-employer", "owner-access", "owner-access-state"})
    void resultsHandlerExportsReopenedAndSwappedFederalHistory(String profile, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        boolean cashProducts = profile.equals("cash");
        boolean iraProducts = profile.equals("sep-simple");
        boolean expandedEmployer = profile.equals("expanded-employer");
        boolean ownerAccess = profile.startsWith("owner-access");
        boolean stateOn = profile.equals("owner-access-state");
        var controller = pdfTestController(folder, stateOn);
        var plan = ownerAccess ? FederalOnlyExecutionTest.youngSuccessorPlan(AccountType.TRADITIONAL_IRA, true, "40000")
                : expandedEmployer ? FederalOnlyExecutionTest.expandedEmployerPlan(true, false)
                : FederalOnlyExecutionTest.sixFamilyPostRbdPlan(true, false);
        if (iraProducts) {
            FederalOnlyExecutionTest.replaceIraProduct(plan, 0, AccountType.SEP_IRA);
            FederalOnlyExecutionTest.replaceIraProduct(plan, 1, AccountType.SIMPLE_IRA);
        }
        if (cashProducts) {
            var portfolio = plan.getAccountPortfolio();
            portfolio.addAccount(AccountFactory.create(AccountType.CERTIFICATE_OF_DEPOSIT,
                    "Synthetic cash", AccountOwnership.PRIMARY, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.MONEY_MARKET,
                    "Synthetic cash", AccountOwnership.SPOUSE, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.TREASURY_BILLS,
                    "Synthetic cash", AccountOwnership.JOINT, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.TAXABLE_OTHER,
                    "Synthetic cash", AccountOwnership.SPOUSE, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.BROKERAGE,
                    "Synthetic brokerage", AccountOwnership.JOINT, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.CHECKING,
                    "Synthetic checking", AccountOwnership.PRIMARY, BigDecimal.ZERO));
            portfolio.addAccount(AccountFactory.create(AccountType.SAVINGS,
                    "Synthetic savings", AccountOwnership.SPOUSE, BigDecimal.ZERO));
        }
        controller.newPlan(plan);
        acceptedFixture(controller, folder);
        var owner = controller.getAcceptedProjectionSnapshot();
        if (ownerAccess) {
            assertTrue(owner.hasOwnerAccessibleSuccessors());
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                    .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
            for (String suffix : List.of("", "; owner-accessible-successors=V999")) {
                var invalid = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.valueToTree(owner);
                invalid.put("provenance", owner.provenance().replace(
                        com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.OWNER_ACCESSIBLE_SUCCESSOR_STAMP, suffix));
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> mapper.treeToValue(invalid, owner.getClass()));
            }
        }
        controller.saveCurrentAsBaseline("Original owner result");
        var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
        controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                        com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
        controller.invalidateProjection();
        acceptedFixture(controller, folder);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("history.json");
        controller.finishPlanSave(controller.preparePlanSave(file, true).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        byte[] previous = Files.readAllBytes(file);
        controller.finishPlanSave(controller.preparePlanSave(file, false).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        assertArrayEquals(previous, Files.readAllBytes(new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository()
                .backupPath(file)));

        var reopened = pdfTestController(folder.resolve("reopened"), stateOn);
        reopened.finishPlanOpen(reopened.preparePlanOpen(file).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(beneficiary.id(), reopened.getAcceptedProjectionSnapshot().id());
        if (expandedEmployer) {
            assertEquals(20, beneficiary.annual().schemaVersion());
            var persisted = Files.readString(file);
            for (var subtype : List.of("traditionalGovernmental457b", "roth403b", "rothGovernmental457b")) {
                assertTrue(persisted.contains("\"" + subtype + "\""));
            }
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                    .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
            var tampered = mapper.readTree(mapper.writeValueAsString(beneficiary));
            var transfer = (com.fasterxml.jackson.databind.node.ObjectNode) tampered.path("annual")
                    .path("rothSuccession").path("transfers").get(0);
            transfer.put("amount", 1);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(tampered, beneficiary.getClass()));
            var wrongSchema = mapper.readTree(mapper.writeValueAsString(beneficiary));
            ((com.fasterxml.jackson.databind.node.ObjectNode) wrongSchema.path("annual")).put("schemaVersion", 19);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(wrongSchema, beneficiary.getClass()));
        }
        if (iraProducts) {
            assertTrue(Files.readString(file).contains("\"sepIra\""));
            assertTrue(Files.readString(file).contains("\"simpleIra\""));
            assertEquals(AccountType.SEP_IRA, reopened.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().getType());
        }
        if (cashProducts) {
            var expectedTypes = List.of(AccountType.CERTIFICATE_OF_DEPOSIT, AccountType.MONEY_MARKET,
                    AccountType.TREASURY_BILLS, AccountType.TAXABLE_OTHER);
            var restored = reopened.getCurrentPlan().getAccountPortfolio().getAccounts().stream()
                    .filter(account -> "Synthetic cash".equals(account.getName())).toList();
            assertEquals(expectedTypes, restored.stream().map(account -> account.getType()).toList());
            assertEquals(List.of(AccountOwnership.PRIMARY, AccountOwnership.SPOUSE,
                    AccountOwnership.JOINT, AccountOwnership.SPOUSE),
                    restored.stream().map(account -> account.getOwnership()).toList());
            var originals = Files.readString(file);
            var inherited = beneficiary.annual().years().stream()
                    .flatMap(year -> year.balances().stream())
                    .filter(balance -> balance.taxableSuccession() != null).toList();
            assertFalse(inherited.isEmpty());
            assertTrue(inherited.stream().allMatch(balance -> balance.taxableSuccession().policy().equals(TaxableAccountSuccession.POLICY)));
            assertTrue(inherited.stream().allMatch(balance -> balance.taxableSuccession().survivor() == AccountOwnership.SPOUSE));
            assertEquals(AccountOwnership.JOINT, restored.get(2).getOwnership());
            var json = new com.fasterxml.jackson.databind.ObjectMapper()
                    .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
            for (var field : List.of("deathYear", "survivor", "policy")) {
                var tampered = json.readTree(json.writeValueAsString(beneficiary));
                var authority = (com.fasterxml.jackson.databind.node.ObjectNode) tampered.findValue("taxableSuccession");
                assertNotNull(authority);
                switch (field) {
                    case "deathYear" -> authority.put(field, 2039);
                    case "survivor" -> authority.put(field, "JOINT");
                    default -> authority.put(field, "unknown-policy");
                }
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class, () -> json.treeToValue(tampered,
                        com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.class));
            }
            var duplicate = json.readTree(json.writeValueAsString(beneficiary));
            var balances = (com.fasterxml.jackson.databind.node.ArrayNode) duplicate.path("annual")
                    .path("years").get(0).path("balances");
            balances.add(balances.get(0).deepCopy());
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class, () -> json.treeToValue(duplicate,
                    com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.class));

            var legacy = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    ProjectionEngine.forLegacyTaxableOwnership(false).projectFederalOnly(beneficiary.restoreExecutionPlan()));
            var legacyAnnual = com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot
                    .captureFederalOnly(legacy);
            var archived = new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                    1, UUID.randomUUID(), beneficiary.owner(), beneficiary.sourcePlanId(),
                    beneficiary.acceptedAt(), beneficiary.inputsDocument(), beneficiary.inputDigest(), beneficiary.provenance(),
                    legacyAnnual, beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people());
            var archivedAgain = json.readValue(json.writeValueAsString(archived), archived.getClass());
            assertEquals(legacyAnnual, archivedAgain.annual());
            assertTrue(archivedAgain.restoreProjection().getYears().stream()
                    .flatMap(year -> year.getEndingAccountSnapshots().stream()).noneMatch(balance -> balance.taxableSuccession() != null));
            for (var wire : List.of("certificateOfDeposit", "moneyMarket", "treasuryBills", "taxableOther")) {
                assertTrue(originals.contains("\"" + wire + "\""));
            }
            var invalid = folder.resolve("unknown-cash-type.json");
            Files.writeString(invalid, originals.replace("\"taxableOther\"", "\"unknownCashProduct\""));
            assertThrows(java.io.IOException.class, () ->
                    new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().load(invalid));
        }
        var priorTax = new ArrayList<String>();
        for (var expected : List.of(beneficiary, owner, beneficiary)) {
            if (!reopened.getAcceptedProjectionSnapshot().id().equals(expected.id())) {
                assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS)));
                reopened.finishPlanSave(reopened.preparePlanSave(file, false).toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS));
            }
            var beforeExport = Files.readAllBytes(file);
            ProjectionChartViewTest.fx(() -> {
                var accepted = reopened.getAcceptedProjectionSnapshot();
                assertEquals(expected.id(), accepted.id());
                assertEquals(expected.annual(), accepted.annual());
                var state = reopened.getCurrentPlan().getProjectionState();
                var summary = new ResultsSummaryView(reopened);
                summary.load(reopened.getCurrentPlan(), reopened.peekCurrentProjection(), accepted.restoreNonInvestable());
                var viewed = runResultsPdf(summary, folder, true);
                assertEquals(viewed, runResultsPdf(summary, folder, false));
                if (!ownerAccess) assertTrue(viewed.contains("Decedent Roth 401(k)"));
                if (ownerAccess) {
                    assertEquals(expected == owner, accepted.hasOwnerAccessibleSuccessors());
                    assertEquals(expected == owner, viewed.replaceAll("\\s+", " ").contains("Ordinary successor withdrawals use Owner-Accessible V1"));
                    var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(reopened);
                    ledger.refreshProjections();
                    assertEquals(expected == owner, ((javafx.scene.control.Label) ledger.lookup("#ledger-scope"))
                            .getText().contains("Ordinary successor access: V1"));
                }
                if (iraProducts) {
                    assertTrue(viewed.contains("SEP IRA"));
                    assertTrue(viewed.contains("SIMPLE IRA"));
                }
                if (cashProducts) {
                    assertTrue(viewed.contains("TAXABLE AND CASH ACCOUNT OWNERSHIP"));
                    assertTrue(viewed.replaceAll("\\s+", " ").contains("Original owner: JOINT. Effective owner: SPOUSE"));
                }
                if (expandedEmployer) {
                    assertTrue(viewed.contains("Traditional Governmental 457(b)"));
                    assertTrue(viewed.contains("Roth Governmental 457(b)"));
                    assertTrue(viewed.contains("Roth 403(b)"));
                    assertTrue(viewed.contains("Synthetic governmental Roth"));
                } else if (!ownerAccess) {
                    assertTrue(viewed.contains(expected == owner ? "8,220" : "10,494"));
                }
                priorTax.add(viewed);
                assertSame(state, reopened.getCurrentPlan().getProjectionState());
                assertSame(accepted, reopened.getAcceptedProjectionSnapshot());
            });
            assertArrayEquals(beforeExport, Files.readAllBytes(file));
        }
        assertEquals(priorTax.getFirst(), priorTax.getLast());
        assertNotEquals(priorTax.get(0), priorTax.get(1));
        if (ownerAccess) return;

        ProjectionChartViewTest.fx(() -> {
            var accepted = reopened.getAcceptedProjectionSnapshot();
            var summary = new ResultsSummaryView(reopened);
            summary.load(reopened.getCurrentPlan(), reopened.peekCurrentProjection(), accepted.restoreNonInvestable());
            // A failed replacement calculation can clear the live cache while the Summary retains its displayed result.
            reopened.getCurrentPlan().setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("5000"),
                    RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null));
            reopened.invalidateProjection();
            assertNull(reopened.peekCurrentProjection());
            assertEquals(priorTax.getLast(), runResultsPdf(summary, folder, true));
            assertSame(accepted, reopened.getAcceptedProjectionSnapshot());
        });
    }

    @Test
    void resultsHandlerRefusesDetachedFederalProjectionWithoutBorrowingCurrentHistory(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, false);
        ProjectionChartViewTest.fx(() -> {
            var plan = FederalOnlyExecutionTest.sixFamilyPostRbdPlan(false, false);
            controller.newPlan(plan);
            var current = assertNotNullProjection(controller);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var detached = accepted.restoreProjection();
            assertNotSame(current, detached);
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, detached, accepted.restoreNonInvestable());

            assertNull(invokeResultsPdf(summary, folder, true));
            var pane = javafx.stage.Window.getWindows().stream()
                    .filter(javafx.stage.Window::isShowing)
                    .map(window -> window.getScene().getRoot())
                    .filter(javafx.scene.control.DialogPane.class::isInstance)
                    .map(javafx.scene.control.DialogPane.class::cast)
                    .filter(dialog -> dialog.getContentText() != null
                            && dialog.getContentText().contains("no matching accepted projection record"))
                    .findFirst().orElseThrow();
            ((javafx.scene.control.Button) pane.lookupButton(pane.getButtonTypes().getFirst())).fire();
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertSame(current, controller.peekCurrentProjection());
        });
    }

    @Test
    void spouseFirstSchema19LedgerDistinguishesFreshAndArchivedOwners(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = SpousalIraDeathYearExecutionTest.opening(false, false, 2033, "0", "0", 1970, 1971);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new com.daviddunn.retirementplanner.domain.model.PlanningAssumptions(
                assumptions.getEconomicAssumptions(), assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 3, assumptions.getProjectionStartDate(), assumptions.getStateTaxAssumptions()));
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        portfolio.addAccount(AccountFactory.create(AccountType.ROTH_401K, "Synthetic Roth plan",
                AccountOwnership.SPOUSE, new BigDecimal("350000")));
        assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
        var originalOwners = Map.of("Synthetic Savings", AccountOwnership.SPOUSE,
                "Synthetic Treasury", AccountOwnership.SPOUSE, "Synthetic Brokerage", AccountOwnership.JOINT,
                "Synthetic Checking", AccountOwnership.JOINT, "Synthetic Money Market", AccountOwnership.PRIMARY);
        for (var type : List.of(AccountType.SAVINGS, AccountType.TREASURY_BILLS, AccountType.BROKERAGE,
                AccountType.CHECKING, AccountType.MONEY_MARKET)) {
            String name = "Synthetic " + (type == AccountType.TREASURY_BILLS ? "Treasury" : type);
            portfolio.addAccount(AccountFactory.create(type, name, originalOwners.get(name), new BigDecimal("50000")));
        }
        plan.getHousehold().addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                "Synthetic spending", new BigDecimal("1000")));
        controller.newPlan(plan);
        assertNotNullProjection(controller);
        var fresh = controller.getAcceptedProjectionSnapshot();
        var old = assertInstanceOf(ProjectionExecutionResult.Completed.class, ProjectionEngine
                .forLegacyTaxableOwnership(false).projectFederalOnly(fresh.restoreExecutionPlan()));
        var archived = new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                1, UUID.randomUUID(), fresh.owner(), fresh.sourcePlanId(), fresh.acceptedAt(),
                fresh.inputsDocument(), fresh.inputDigest(), fresh.provenance(),
                com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureFederalOnly(old),
                fresh.nonInvestable(), fresh.summary(), fresh.people());
        assertThrows(IllegalArgumentException.class, () ->
                new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                        fresh.version(), archived.id(), archived.owner(), archived.sourcePlanId(), archived.acceptedAt(),
                        archived.inputsDocument(), archived.inputDigest(), archived.provenance(),
                        archived.annual(), archived.nonInvestable(), archived.summary(), archived.people()));
        assertEquals(19, fresh.annual().schemaVersion());
        assertEquals(19, archived.annual().schemaVersion());
        assertEquals(3, fresh.annual().years().size());
        for (int i = 0; i < 3; i++) {
            var live = fresh.annual().years().get(i);
            var legacy = archived.annual().years().get(i);
            assertEquals(2033 + i, live.year());
            assertEquals(legacy.ending(), live.ending());
            assertEquals(legacy.withdrawal(), live.withdrawal());
            assertEquals(legacy.federalTax(), live.federalTax());
            assertEquals(legacy.sources().stream().map(source -> Arrays.asList(source.kind(), source.purpose(),
                    source.account(), source.gross(), source.taxable())).toList(),
                    live.sources().stream().map(source -> Arrays.asList(source.kind(), source.purpose(),
                            source.account(), source.gross(), source.taxable())).toList());
            assertEquals(4, live.balances().stream().filter(balance -> balance.taxableSuccession() != null
                    && balance.taxableSuccession().policy().equals(TaxableAccountSuccession.POLICY)
                    && balance.taxableSuccession().deathYear() == 2033
                    && balance.taxableSuccession().survivor() == AccountOwnership.PRIMARY).count());
            assertTrue(legacy.balances().stream().noneMatch(balance -> balance.taxableSuccession() != null));
            assertEquals(legacy.balances().stream().map(b -> b.endingBalance()).toList(),
                    live.balances().stream().map(b -> b.endingBalance()).toList());
        }
        assertSchema19Ledger(controller, originalOwners, true);
        var components = new HashMap<>(plan.getProjectionComponents());
        components.put(archived.id(), archived);
        plan.installProjectionComponents(components);
        plan.setBaseline(new com.daviddunn.retirementplanner.domain.baseline.ProjectionBaseline(
                archived.restoreInputs(), java.time.LocalDateTime.now(), "Synthetic pre-policy history", archived.id()));
        var state = plan.getProjectionState();
        plan.setProjectionState(state.withRoles(state.owner(), state.current(),
                new com.daviddunn.retirementplanner.app.projection.ProjectionRoleManifest.Reference(archived.id(), "0".repeat(64))));
        var file = folder.resolve("synthetic-schema19.json");
        controller.saveAs(file);
        controller.save();
        var reopened = pdfTestController(folder.resolve("reopened"), false);
        reopened.open(file);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        for (var expected : List.of(fresh, archived, fresh)) {
            if (!reopened.getAcceptedProjectionSnapshot().id().equals(expected.id())) {
                assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS)));
                reopened.save();
            }
            assertEquals(expected.id(), reopened.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.annual(), reopened.getAcceptedProjectionSnapshot().annual());
            assertSchema19Ledger(reopened, originalOwners, expected == fresh);
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(reopened);
                summary.load(reopened.getCurrentPlan(), reopened.peekCurrentProjection(), expected.restoreNonInvestable());
                var viewed = runResultsPdf(summary, folder, true);
                assertEquals(viewed, runResultsPdf(summary, folder, false));
                assertEquals(expected == fresh, viewed.contains("TAXABLE AND CASH ACCOUNT OWNERSHIP"));
            });
        }
    }

    private static void assertSchema19Ledger(ApplicationController controller,
            Map<String, AccountOwnership> originalOwners, boolean fresh) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var view = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
            view.refreshProjections();
            var scope = (javafx.scene.control.Label) view.lookup("#ledger-scope");
            var selector = (ComboBox<Integer>) view.lookup("#ledger-year");
            var table = (javafx.scene.control.TableView<?>) view.lookup("#ledger-accounts");
            for (int year : List.of(2033, 2034, 2035)) {
                selector.getSelectionModel().select(Integer.valueOf(year));
                assertEquals(year, selector.getValue());
                assertTrue(scope.getText().contains(fresh ? "Taxable/cash survivorship: V1" : "Taxable/cash survivorship: Legacy (not modeled)"));
                int checked = 0;
                for (int row = 0; row < table.getItems().size(); row++) {
                    String label = table.getColumns().get(1).getCellData(row).toString();
                    String name = label.substring(0, label.lastIndexOf(" (#"));
                    var owner = originalOwners.get(name);
                    if (owner == null) continue;
                    checked++;
                    assertEquals(owner.toString(), table.getColumns().get(3).getCellData(row));
                    assertEquals((fresh ? AccountOwnership.PRIMARY : owner).toString(),
                            table.getColumns().get(4).getCellData(row));
                }
                assertEquals(5, checked);
            }
        });
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"ADVANCED", "BASIC", "absent"})
    void independentNiitSurvivesProductionHistoryAndBothPdfActions(
            String mode, @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, true);
        var plan = com.daviddunn.retirementplanner.domain.projection.NonqualifiedAnnuityFinancialTest.fixture(true);
        if (mode.equals("absent")) {
            plan.copyFinancialCalculationModeFrom(
                    com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder, "U01-MI-single"));
            assertNull(plan.getFinancialCalculationMode());
        } else {
            plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.valueOf(mode));
        }
        var policy = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.OFF,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON));
        plan.setIndependentTaxPolicy(policy);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var zero = controller.getAcceptedProjectionSnapshot();
        assertF1Money("0", zero.restoreProjection().getFirstYear().getIncomeSources().stream()
                .flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
        controller.saveCurrentAsBaseline("Calculated zero");
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, new BigDecimal("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT,
                com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME));
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var positive = controller.getAcceptedProjectionSnapshot();
        assertFederalNiitPositive(positive);
        var stale = controller.beginIndependentTaxProjection();
        controller.cancelControlledProjection();
        assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE, controller.finishControlledArkansasProjection(stale));
        assertEquals(positive.id(), controller.getAcceptedProjectionSnapshot().id());

        plan.setIndependentTaxPolicy(new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.ESTIMATOR,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON)));
        var refusal = assertThrows(ApplicationController.BasicProjectionUnavailable.class,
                controller::beginIndependentTaxProjection);
        assertEquals("Review and Apply the Basic state-tax assumptions before recalculating.", refusal.getMessage());
        assertEquals(positive.id(), controller.getAcceptedProjectionSnapshot().id());
        plan.setIndependentTaxPolicy(policy);

        var file = folder.resolve("f1.json");
        controller.saveAs(file);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        controller.open(file);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(positive.id(), controller.getAcceptedProjectionSnapshot().id());
        assertFederalNiitPositive(controller.getAcceptedProjectionSnapshot());
        assertReplayWithoutInstalledRules(file, false);
        assertTamperedIndependentInputsRefused(positive);

        for (var expected : List.of(zero.id(), positive.id())) {
            var prepared = controller.prepareProjectionSwap().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(controller.commitProjectionSwap(prepared));
            assertEquals(expected, controller.getAcceptedProjectionSnapshot().id());
            assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
            controller.save();
        }
        assertFederalNiitPositive(controller.getAcceptedProjectionSnapshot());
        var fork = folder.resolve("f1-copy.json");
        controller.saveAs(fork);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        assertNull(controller.getAcceptedProjectionSnapshot());
        controller.open(fork);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(positive.id(), controller.getAcceptedProjectionSnapshot().id());
        assertFederalNiitPositive(controller.getAcceptedProjectionSnapshot());
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), positive.restoreNonInvestable());
            for (boolean view : List.of(true, false)) {
                var pdf = runResultsPdf(results, folder, view);
                assertTrue(pdf.contains("State income tax: OFF"), pdf);
                assertTrue(pdf.contains("NIIT: CALCULATED"), pdf);
                assertTrue(pdf.contains(positive.id().toString()), pdf);
                assertTrue(pdf.contains("218.88"), pdf);
                assertFalse(pdf.contains("Original mode"), pdf);
                assertFalse(pdf.contains("Federal calculation mode"), pdf);
            }
        });
        runIndependentNiit(controller);
        var recalculated = controller.getAcceptedProjectionSnapshot();
        assertFederalNiitPositive(recalculated);
        assertEquals(plan.getFinancialCalculationMode(), recalculated.restoreInputs().getFinancialCalculationMode());
        assertEquals(positive.inputsDocument(), recalculated.inputsDocument());
        assertEquals(positive.annual(), recalculated.annual());
    }

    static java.util.stream.Stream<StateTaxJurisdiction> ordinaryDetailedResidences() {
        return StateTaxJurisdiction.productionChoices().stream()
                .filter(state -> state != StateTaxJurisdiction.MI && state != StateTaxJurisdiction.AR);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource("ordinaryDetailedResidences")
    void ordinaryDetailedResultsReportTheirFrozenState(StateTaxJurisdiction state,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, true);
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures
                .planForResults(folder, "I05bas-" + state.name() + "-single");
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var original = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("detailed.json");
        controller.saveAs(file);
        controller.newPlan();
        controller.open(file);
        awaitProjectionRestoration(controller);
        assertEquals(original.id(), controller.getAcceptedProjectionSnapshot().id());
        ProjectionChartViewTest.fx(() -> {
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), original.restoreNonInvestable());
            var pdf = runResultsPdf(summary, folder, true);
            assertEquals(pdf, runResultsPdf(summary, folder, false));
            assertTrue(pdf.contains(original.id().toString()), pdf);
            assertTrue(pdf.contains("Detailed State Calculations | " + state.displayName() + " | NIIT: Not Modeled"), pdf);
            assertFalse(pdf.contains("State income tax: OFF"), pdf);
            assertFalse(pdf.contains("Federal calculation mode"), pdf);
        });
        controller.getSettingsService().close();
    }

    @Test
    void detailedZeroAndPositiveReportsFollowBothSavedSwaps(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        checkDetailedSwaps(folder, "I05null-AZ-single", "261.95", "1,945.65");
    }

    @Test
    void sharedZeroPensionAndAnnuityFollowBothSavedSwaps(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        checkDetailedSwaps(folder, "I05null-TX-positivePension", "Total Taxes $58,108.00", "Total Taxes $58,108.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "reportedOwner,386.75", "reportedBen,142.30", "all18Owner,'2,558.50'",
            "all18Ben,'2,558.50'", "product-SEP_IRA-PRIMARY,'1,271.84'"})
    void detailedRetirementReportsFollowBothSavedSwaps(String profile, String tax,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, tax, "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "couplePrimaryDiesYoung,807.83", "couplePrimaryDiesRmd,'1,421.23'",
            "couplePrimaryDiesRmdBen,'1,150.34'", "coupleSpouseDiesRmdBen,'1,256.34'",
            "coupleSpouseDiesRmdPost,0.00"})
    void directIraReportsFollowBothSavedSwaps(String profile, String tax,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, tax, "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "couplePrimaryDiesPension,'1,271.84'", "couplePrimaryDiesPensionSurv,'1,271.84'",
            "coupleSpouseDiesBothPensionSurv,'2,044.25'", "couplePrimaryDiesCondLife,'1,271.84'",
            "couplePrimaryDiesBroker,'1,258.61'"})
    void directIncomeReportsFollowBothSavedSwaps(String profile, String tax,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, tax, "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            "scheduledOwner", "scheduledBen", "scheduledSpouseDiesOwner", "scheduledSpouseDiesBen", "scheduledSuccessor"})
    void scheduledReportsFollowBothSavedSwaps(String profile,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, "1,198.50", "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "couplePrimaryDiesRmdConvertSched,'1,424.08'", "couplePrimaryDiesRmdConvertSchedBen,'1,150.34'",
            "coupleSpouseDiesRmdConvertSched,0.00", "coupleSpouseDiesRmdConvertSchedBen,'1,256.34'",
            "couplePrimaryDiesFullNoBenefitNoPenSchedOwner,'1,461.22'", "couplePrimaryDiesFullNoBenefitSchedOwner,'2,558.50'",
            "coupleSpouseDiesFullNoBenefitNoPenSchedBen,'1,256.34'", "coupleSpouseDiesFullNoBenefitSchedBen,'2,558.50'"})
    void originalRothReportsFollowBothSavedSwaps(String profile, String tax,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, tax, "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "couplePrimaryDiesCondDate,'1,271.84'", "couplePrimaryDiesCondDeath,'1,271.84'",
            "coupleSpouseDiesCondDeathLump,0.00", "couplePrimaryDiesFullSchedOwner,'2,048.50'",
            "coupleSpouseDiesFullSchedBen,'2,048.50'"})
    void taxableBenefitReportsFollowBothSavedSwaps(String profile, String tax,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        checkDetailedSwaps(folder, "I05null-MI-" + profile, tax, "0.00");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            "product-SEP_IRA-PRIMARY", "couplePrimaryDiesPensionSurv", "couplePrimaryDiesBroker",
            "scheduledOwner", "couplePrimaryDiesRmdConvertSched", "coupleSpouseDiesFullNoBenefitSchedBen",
            "all18Owner", "positivePension"})
    void detailedNiitReportsFollowBothSavedSwaps(String profile, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        String id = "I06null-" + (profile.equals("positivePension") ? "TX-" : "MI-") + profile;
        checkDetailedSwaps(folder, id, "NIIT: CALCULATED", "NIIT: CALCULATED");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "A-13400,7640", "B-18000,9574.486486", "C-1000,0", "D-married,550000"
    })
    void rothTargetHistory(String sample, BigDecimal expectedConversion,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var source = Path.of("docs", "ROTH-TARGET-REPAIR-samples", sample + ".json");
        var controller = pdfTestController(folder, false);
        controller.open(Files.copy(source, folder.resolve("input.json")));
        awaitProjectionRestoration(controller);
        runIndependentNiit(controller);
        var baseline = controller.getAcceptedProjectionSnapshot();
        var conversion = baseline.annual().years().getLast().roth();
        assertTrue(conversion.subtract(expectedConversion).abs().compareTo(new BigDecimal("0.01")) <= 0);
        assertEquals(expectedConversion.signum(), conversion.signum());
        assertEquals(4, baseline.version());
        assertEquals(1, baseline.annual().schemaVersion());
        controller.save();
        controller.saveCurrentAsBaseline(sample);
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().deposit(new BigDecimal("100"));
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var edited = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(baseline.inputDigest(), edited.inputDigest());
        assertNotEquals(baseline.annual(), edited.annual());
        var fork = folder.resolve("fork.json");
        controller.saveAs(fork);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        for (var expected : List.of(edited, baseline, edited)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                        .get(30, java.util.concurrent.TimeUnit.SECONDS)));
                controller.save();
            }
            controller.newPlan();
            controller.open(fork);
            awaitProjectionRestoration(controller);
            var current = controller.getAcceptedProjectionSnapshot();
            var other = expected == edited ? baseline : edited;
            assertEquals(expected.id(), current.id());
            assertEquals(expected.inputsDocument(), current.inputsDocument());
            assertEquals(expected.annual(), current.annual());
            assertTrue(current.matches(controller.getCurrentPlan()));
            assertEquals(other.id(), controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
            assertEquals(other.annual(), controller.getCurrentPlan().getProjectionComponents().get(other.id()).annual());
            var ledger = com.daviddunn.retirementplanner.ui.views.CompatibilityLedger.capture(current);
            assertEquals(conversion.signum() > 0, ledger.observation().contains("Roth conversion out"));
            assertEquals(conversion.signum() > 0, ledger.observation().contains("Roth conversion in"));
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(controller);
                var projection = controller.peekCurrentProjection();
                summary.load(controller.getCurrentPlan(), projection, current.restoreNonInvestable());
                var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                yearly.load(projection, current.restoreNonInvestable(), current);
                var header = (javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy");
                assertEquals(current.independentTaxDisclosure(), header.getText());
                var view = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                view.refreshProjections();
                var pdf = runResultsPdf(summary, folder, true);
                assertEquals(pdf, runResultsPdf(summary, folder, false));
                assertTrue(pdf.contains(current.id().toString()));
                assertTrue(pdf.contains("Michigan"));
                assertTrue(pdf.contains("NIIT: CALCULATED (strict)"));
            });
        }
        runIndependentNiit(controller);
        assertEquals(edited.annual(), controller.getAcceptedProjectionSnapshot().annual());
    }

    private void checkDetailedSwaps(Path folder, String id, String initialAmount, String floridaAmount) throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures
                .planForResults(folder, id);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var original = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(folder.resolve("original.json"));
        controller.saveCurrentAsBaseline(original.annual().years().getFirst().state().jurisdiction().displayName());
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var florida = controller.getAcceptedProjectionSnapshot();
        controller.save();
        var fork = folder.resolve("roles.json");
        controller.saveAs(fork);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        for (var expected : List.of(florida, original, florida)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                        .get(30, java.util.concurrent.TimeUnit.SECONDS)));
                controller.save();
            }
            controller.newPlan();
            controller.open(fork);
            awaitProjectionRestoration(controller);
            var current = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), current.id());
            assertEquals(expected.annual(), current.annual());
            var other = expected == florida ? original : florida;
            assertEquals(other.id(), controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
            assertEquals(other.annual(), controller.getCurrentPlan().getProjectionComponents().get(other.id()).annual());
            assertTrue(current.matches(controller.getCurrentPlan()));
            assertNull(controller.getCurrentPlan().getFinancialCalculationMode());
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(controller);
                summary.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), current.restoreNonInvestable());
                var pdf = runResultsPdf(summary, folder, true);
                assertEquals(pdf, runResultsPdf(summary, folder, false));
                assertTrue(pdf.contains(expected.id().toString()), pdf);
                assertTrue(pdf.contains(expected.independentTaxDisclosure()), pdf);
                assertFalse(pdf.contains("State income tax: OFF"), pdf);
                assertTrue(pdf.contains(expected == original ? initialAmount : floridaAmount), pdf);
                if (id.startsWith("I06")) {
                    var first = current.annual().years().getFirst();
                    var receipt = first.sources().stream().filter(s -> s.niit() != null).findFirst().orElseThrow().niit();
                    assertTrue(pdf.contains(first.state().jurisdiction().displayName()), pdf);
                    assertTrue(pdf.contains(receipt.boundedExclusions() == null ? "(strict)" : "(limited scope)"), pdf);
                    assertTrue(pdf.contains(receipt.tax().toPlainString()), pdf);
                }
                if (expected.federalSuccessionApplied()) {
                    var treatment = expected.restoreInputs().getPlanningAssumptions()
                            .getEconomicAssumptions().getSpousalInheritance().treatment();
                    assertTrue(pdf.contains(treatment.label()), pdf);
                    assertFalse(pdf.contains("Florida Basic"), pdf);
                    if (id.contains("-scheduled")) {
                        var normalized = pdf.replaceAll("\\s+", " ");
                        assertTrue(normalized.contains("Applied Roth schedule 2040"), pdf);
                        assertTrue(normalized.contains("only the survivor's own RMDs"), pdf);
                        if (id.endsWith("Successor")) {
                            assertTrue(normalized.contains("Successor source "), pdf);
                            assertTrue(normalized.contains("original PRIMARY, effective SPOUSE"), pdf);
                            if (expected == original) assertTrue(normalized.contains("successor sources $70,911.75"), pdf);
                        } else {
                            assertTrue(normalized.contains("original sources $40,000.00"), pdf);
                            assertTrue(normalized.contains("Original source "), pdf);
                        }
                        assertFalse(normalized.contains("Tax-free Roth rollover"), pdf);
                        com.daviddunn.retirementplanner.ui.views.CompatibilityLedger.verifySuccession(current);
                    }
                    if (id.contains("-couple")) {
                        var normalized = pdf.replaceAll("\\s+", " ");
                        assertEquals(id.endsWith("Young"), normalized.contains("Ordinary successor withdrawals use Owner-Accessible V1"));
                        assertTrue(normalized.contains("ordinary access to eligible successor accounts from January 1, "
                                + (expected.restoreInputs().getPlanningAssumptions().getDeathScenarioAssumptions().getDeathYear() + 1)), pdf);
                        com.daviddunn.retirementplanner.ui.views.CompatibilityLedger.verifySuccession(current);
                    }
                    if (id.contains("Sched")) {
                        var normalized = pdf.replaceAll("\\s+", " ");
                        var survivor = id.contains("PrimaryDies") ? "SPOUSE" : "PRIMARY";
                        assertTrue(normalized.contains("became owned by " + survivor + " on 2036-01-01"), pdf);
                        assertTrue(normalized.contains("Applied Roth schedule 2035"), pdf);
                        assertTrue(normalized.contains("original sources $75,000.00"), pdf);
                        assertTrue(normalized.contains("Original source "), pdf);
                        assertFalse(normalized.contains("Each employer position"), pdf);
                        assertFalse(normalized.contains("Tax-free Roth rollover"), pdf);
                        if (id.contains("Full")) {
                            assertTrue(normalized.contains("Brokerage basis is unknown"), pdf);
                            assertTrue(normalized.contains("Ending Social Security Benefits: $18,360"), pdf);
                            assertTrue(normalized.contains("Ending Total Income: $" + (id.contains("NoPen") ? "18,360"
                                    : id.contains("FullSched") ? "78,360" : "72,360")), pdf);
                            assertTrue(normalized.contains("Original owner: JOINT. Effective owner: " + survivor
                                    + " from January 1, 2035"), pdf);
                        }
                        var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                        yearly.load(controller.peekCurrentProjection(), current.restoreNonInvestable(), current);
                        var header = (javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy");
                        assertEquals(expected.yearlyFederalDisclosure(), header.getText());
                        assertTrue(header.getText().contains(expected.rothSchedulingDisclosure()));
                        assertTrue(header.getText().contains("became owned by " + survivor));
                        assertEquals(expected.rothConversionDisclosure(), summary.prepareProjectionPdfReport().rothConversionDisclosure());
                    } else if (expected.annual().rothSuccession() != null) {
                        assertTrue(pdf.contains("Each employer position"), pdf);
                        assertTrue(pdf.contains("Tax-free Roth rollover"), pdf);
                        assertTrue(pdf.contains("2041-01-01"), pdf);
                    }
                }
                if (id.endsWith("Broker")) assertTrue(pdf.contains("Brokerage basis is unknown"), pdf);
                if (id.contains("CondDeath") || id.contains("CondDate") || id.contains("FullSched")) {
                    var normalized = pdf.replaceAll("\\s+", " ");
                    var recipient = id.contains("PrimaryDies") && !id.endsWith("CondDate") ? "SPOUSE" : "PRIMARY";
                    var amount = id.endsWith("Lump") ? "$10,000.00" : "$6,000.00";
                    var payment = "recipient " + recipient + "; gross " + amount + "; taxable " + amount;
                    assertEquals(id.endsWith("Lump") || id.endsWith("CondDate") ? 1 : 3,
                            normalized.split(java.util.regex.Pattern.quote(payment), -1).length - 1, normalized);
                    if (!id.contains("Sched")) {
                        var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                        yearly.load(controller.peekCurrentProjection(), current.restoreNonInvestable(), current);
                        var header = (javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy");
                        assertEquals(expected.yearlyFederalDisclosure(), header.getText());
                    }
                }
                if (id.endsWith("CondLife")) assertTrue(pdf.contains("10,000"), pdf);
                if (id.endsWith("PensionSurv")) {
                    assertTrue(pdf.contains(id.contains("Both") ? "54,000" : "18,000"), pdf);
                }
                if (id.endsWith("positivePension")) {
                    assertTrue(pdf.contains("Brokerage basis is unknown"), pdf);
                    assertTrue(pdf.contains("Ending Actual Roth Conversions: $294,240"), pdf);
                    assertTrue(pdf.contains("Total Income $50,400.00"), pdf);
                    boolean modeled = id.startsWith("I06");
                    assertTrue(pdf.contains("Gross Portfolio Withdrawals: $" + (modeled ? "38,566" : "38,347")), pdf);
                    assertEquals(0, new BigDecimal(modeled ? "38566.08" : "38347.20")
                            .compareTo(current.annual().years().getFirst().taxFunding()));
                    assertTrue(pdf.contains("recipient PRIMARY; gross $14,400.00; taxable $5,760.00; "
                            + "investment recovery $8,640.00; closing recoverable investment $1,360.00"), pdf);
                }
                var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                ledger.refreshProjections();
                var technical = (javafx.scene.control.TitledPane) ledger.lookup("#ledger-technical");
                var details = ((javafx.scene.control.Label) technical.getContent()).getText();
                assertTrue(details.contains(expected.independentTaxDisclosure()), details);
                if (id.contains("-scheduled") || id.contains("Sched")) {
                    assertTrue(details.contains(expected.rothConversionDisclosure()), details);
                    assertTrue(details.contains(expected.inheritancePlanningDisclosure()), details);
                }
                assertTrue(details.contains(expected.id().toString()), details);
            });
        }
        controller.getSettingsService().close();
    }

    @org.junit.jupiter.api.Test
    void independentMichiganSurvivesProductionHistoryAndBothPdfActions(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjectionTest.pensionPlan(true);
        var policy = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.FIFTY_STATES,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF));
        plan.setIndependentTaxPolicy(policy);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertIndependentMichigan(accepted);
        controller.saveCurrentAsBaseline("Michigan with NIIT off");
        assertMichiganRuleTamperingRefused(accepted);
        assertThrows(IllegalStateException.class, () -> plan.setFinancialCalculationMode(
                com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC));

        var originalAssumptions = plan.getPlanningAssumptions();
        for (var state : List.of(StateTaxJurisdiction.AR, StateTaxJurisdiction.CA)) {
            plan.setPlanningAssumptions(originalAssumptions.withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
            var refusal = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> runIndependentNiit(controller));
            assertInstanceOf(UnsupportedOperationException.class, refusal.getCause());
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
        }
        plan.setPlanningAssumptions(originalAssumptions);
        var method = ApplicationController.class.getDeclaredMethod("beginIndependentTaxProjection");
        method.setAccessible(true);
        var canceled = (ApplicationController.ControlledProjectionRun) method.invoke(controller);
        controller.cancelControlledProjection();
        assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE, controller.finishControlledArkansasProjection(canceled));
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());

        var stale = (ApplicationController.ControlledProjectionRun) method.invoke(controller);
        stale.completion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("10001"));
        assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE, controller.finishControlledArkansasProjection(stale));
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());

        var growthPlan = com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjectionTest.pensionPlan(false);
        var assumptions = growthPlan.getPlanningAssumptions();
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(BigDecimal.ZERO);
        for (var expense : List.copyOf(plan.getHousehold().getExpenses())) plan.getHousehold().removeExpense(expense);
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                new EconomicAssumptions(new BigDecimal(".10"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));
        runIndependentNiit(controller);
        var growth = controller.getAcceptedProjectionSnapshot();
        assertF1Money("11740.75", growth.restoreProjection().getFirstYear().getEndingRetainedNonQualifiedAssets());
        var second = growth.restoreProjection().getYearAt(1);
        assertF1Money("1174.08", second.getRetainedNonQualifiedAssetGrowth());
        assertF1Money("24655.58", second.getEndingRetainedNonQualifiedAssets());

        var file = folder.resolve("michigan.json");
        controller.saveAs(file);
        controller.newPlan();
        controller.open(file);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(growth.id(), controller.getAcceptedProjectionSnapshot().id());
        assertEquals(growth.annual(), controller.getAcceptedProjectionSnapshot().annual());
        assertReplayWithoutInstalledRules(file, true);
        for (var expected : List.of(accepted, growth, accepted)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            assertEquals(expected.id(), controller.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
            assertEquals(expected.annual(), controller.getAcceptedProjectionSnapshot().annual());
            assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
            controller.save();
        }
        var fork = folder.resolve("michigan-copy.json");
        controller.saveAs(fork);
        controller.newPlan();
        controller.open(fork);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
        assertIndependentMichigan(controller.getAcceptedProjectionSnapshot());
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), accepted.restoreNonInvestable());
            for (boolean view : List.of(true, false)) {
                var pdf = runResultsPdf(results, folder, view);
                assertTrue(pdf.contains("Detailed State Calculations"), pdf);
                assertTrue(pdf.contains("Michigan"), pdf);
                assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                assertTrue(pdf.contains(accepted.id().toString()), pdf);
                assertTrue(pdf.contains("259.25"), pdf);
                assertFalse(pdf.contains("Federal calculation mode"), pdf);
                assertFalse(pdf.contains("Original mode"), pdf);
            }
        });
        runIndependentNiit(controller);
        assertIndependentMichigan(controller.getAcceptedProjectionSnapshot());
        assertEquals(accepted.inputsDocument(), controller.getAcceptedProjectionSnapshot().inputsDocument());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void independentMichiganSwapsWithOriginalFederalHistory(boolean independentFederal,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjectionTest.pensionPlan(true);
        var person = plan.getHousehold().getPrimaryPerson();
        var pension = person.getIncomeSources().getFirst();
        person.removeIncomeSource(pension);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("100000"));
        var federal = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.OFF,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON));
        if (independentFederal) plan.setIndependentTaxPolicy(federal);
        controller.newPlan(plan);
        if (independentFederal) runIndependentNiit(controller);
        else assertNotNull(controller.getCurrentProjection());
        var original = controller.getAcceptedProjectionSnapshot();
        assertNotNull(original);
        assertEquals(independentFederal, original.independentTaxPolicy());
        controller.saveCurrentAsBaseline("Original federal history");

        person.addIncomeSource(pension);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("10000"));
        var michigan = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.FIFTY_STATES,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF));
        plan.setIndependentTaxPolicy(michigan);
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var current = controller.getAcceptedProjectionSnapshot();
        assertIndependentMichigan(current);
        if (independentFederal) {
            assertRejectedIndependentMichiganHistory(current, original);
            assertRejectedIndependentMichiganHistory(original, current);
            assertMichiganAnnualTamperingRefused(current, original);
        }
        controller.saveAs(folder.resolve("mixed.json"));
        for (var expected : List.of(original, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            var restored = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), restored.id());
            assertEquals(expected.inputDigest(), restored.inputDigest());
            assertEquals(expected.annual(), restored.annual());
            assertEquals(expected.restoreInputs().getIndependentTaxPolicy(),
                    controller.getCurrentPlan().getIndependentTaxPolicy());
            controller.save();
        }
    }

    private static void assertIndependentGovernmentDigestRejected(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot source) throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var envelope = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(source.inputsDocument());
        ((com.fasterxml.jackson.databind.node.ObjectNode) envelope.path("governmentRules")).put("sha256", "0".repeat(64));
        var altered = mapper.writeValueAsString(envelope);
        assertThrows(IllegalArgumentException.class, () -> new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                source.version(), source.id(), source.owner(), source.sourcePlanId(), source.acceptedAt(),
                altered, com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(altered),
                source.provenance(), source.annual(), source.nonInvestable(), source.summary(), source.people()));
    }

    private static void assertMichiganRuleTamperingRefused(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot source) throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        for (String fault : List.of("altered", "digest", "version", "residence", "mode", "corrupt")) {
            var envelope = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(source.inputsDocument());
            var rules = (com.fasterxml.jackson.databind.node.ObjectNode) envelope.path("governmentRules");
            var payload = rules.path("payload").textValue();
            switch (fault) {
                case "altered" -> {
                    var changed = payload.replace("0.0425", "0.0426");
                    assertNotEquals(payload, changed);
                    rules.put("payload", changed);
                    rules.put("sha256", com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(changed));
                }
                case "digest" -> rules.put("sha256", "0".repeat(64));
                case "version" -> rules.put("format", "government-rules-utf8-json-v2");
                case "residence" -> envelope.put("planDocument",
                        envelope.path("planDocument").textValue().replace("\"MI\"", "\"AR\""));
                case "mode" -> envelope.put("planDocument",
                        envelope.path("planDocument").textValue().replace("\"50_STATES\"", "\"ESTIMATOR\""));
                case "corrupt" -> envelope.put("planDocument", "{");
            }
            var altered = mapper.writeValueAsString(envelope);
            assertNotEquals(source.inputsDocument(), altered);
            assertThrows(RuntimeException.class, () -> new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                    source.version(), source.id(), source.owner(), source.sourcePlanId(), source.acceptedAt(),
                    altered, com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(altered),
                    source.provenance(), source.annual(), source.nonInvestable(), source.summary(), source.people()), fault);
        }
    }

    private static void assertMichiganAnnualTamperingRefused(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot michigan,
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot federal) throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        var decode = com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.class
                .getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        decode.setAccessible(true);
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var receipts = (com.fasterxml.jackson.databind.node.ArrayNode) mapper.valueToTree(federal.annual().years().getFirst().sources());
        var niit = java.util.stream.StreamSupport.stream(receipts.spliterator(), false)
                .filter(receipt -> receipt.hasNonNull("niit")).findFirst().orElseThrow();
        for (String fault : List.of("positive", "zero", "state")) {
            var document = mapper.valueToTree(michigan);
            var year = (com.fasterxml.jackson.databind.node.ObjectNode) document.path("annual").path("years").path(0);
            if (fault.equals("state")) {
                year.put("stateTax", new BigDecimal("259.26"));
            } else {
                var invented = niit.deepCopy();
                if (fault.equals("positive")) {
                    ((com.fasterxml.jackson.databind.node.ObjectNode) invented.path("niit")).put("tax", new BigDecimal("218.88"));
                }
                ((com.fasterxml.jackson.databind.node.ArrayNode) year.path("sources")).add(invented);
            }
            var buffer = new java.io.ByteArrayOutputStream();
            try (var gzip = new java.util.zip.GZIPOutputStream(buffer)) {
                gzip.write(mapper.writeValueAsBytes(document));
            }
            var refusal = assertThrows(java.lang.reflect.InvocationTargetException.class, () ->
                    decode.invoke(codec, buffer.toByteArray(), michigan.getClass()));
            if (!fault.equals("state")) assertTrue(refusal.getCause().getMessage().contains("cannot contain NIIT evidence"),
                    refusal.getCause()::getMessage);
        }
    }

    private static void assertRejectedIndependentMichiganHistory(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot source,
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot contradictory) {
        assertThrows(IllegalArgumentException.class, () -> new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                source.version(), source.id(), source.owner(), source.sourcePlanId(), source.acceptedAt(),
                source.inputsDocument(), source.inputDigest(), contradictory.provenance(), contradictory.annual(),
                source.nonInvestable(), source.summary(), source.people()));
    }

    @Test
    void independentFederalWithoutNiitUsesCertifiedLegacyFundingAndProductionHistory(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = FederalOnlyExecutionTest.jointTaxFundingFixture();
        controller.newPlan(plan);
        var legacy = assertNotNullProjection(controller);
        FederalOnlyExecutionTest.assertJointTaxFunding(legacy.getFirstYear());
        var baseline = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Certified legacy federal only");
        var policy = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.OFF,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF));
        plan.setIndependentTaxPolicy(policy);
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var current = controller.getAcceptedProjectionSnapshot();
        assertTrue(current.independentTaxPolicy());
        assertTrue(current.federalOnly());
        assertFalse(current.independentFederalNiit());
        assertIndependentGovernmentDigestRejected(current);
        var year = current.restoreProjection().getFirstYear();
        FederalOnlyExecutionTest.assertJointTaxFunding(year);
        assertTrue(year.getIncomeSources().stream().noneMatch(source -> source.niit().isPresent() || source.calculationMode().isPresent()));
        var originalFile = folder.resolve("original.json");
        controller.saveAs(originalFile);
        controller.newPlan();
        controller.open(originalFile);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        for (var expected : List.of(baseline, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            var restored = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), restored.id());
            assertEquals(expected.inputDigest(), restored.inputDigest());
            assertEquals(expected.annual(), restored.annual());
            FederalOnlyExecutionTest.assertJointTaxFunding(restored.restoreProjection().getFirstYear());
            controller.save();
        }
        var copy = folder.resolve("copy.json");
        controller.saveAs(copy);
        controller.newPlan();
        controller.open(copy);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), current.restoreNonInvestable());
            for (boolean view : List.of(true, false)) {
                var pdf = runResultsPdf(results, folder, view);
                assertTrue(pdf.contains("State income tax: OFF"), pdf);
                assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                assertTrue(pdf.contains(current.id().toString()), pdf);
                assertFalse(pdf.contains("Federal calculation mode"), pdf);
            }
        });
        runIndependentNiit(controller);
        assertEquals(current.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(current.annual(), controller.getAcceptedProjectionSnapshot().annual());
    }

    @Test
    void independentMichiganWithNiitMatchesAdvancedAndSurvivesProductionHistory(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, true);
        var household = new com.daviddunn.retirementplanner.domain.model.Household(
                new com.daviddunn.retirementplanner.domain.model.Person("Synthetic", "Owner", LocalDate.of(1966, 8, 1)));
        var template = IndependentTaxProjectionTest.pensionPlan(true);
        var plan = new com.daviddunn.retirementplanner.domain.model.RetirementPlan(household,
                template.getAccountPortfolio(), template.getPlanningAssumptions());
        plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.TRADITIONAL_IRA, "IRA",
                AccountOwnership.PRIMARY, new BigDecimal("20000")));
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.ROTH_IRA, "Roth IRA",
                AccountOwnership.PRIMARY, BigDecimal.ZERO));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, new BigDecimal("10000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        controller.newPlan(plan);
        var legacy = assertNotNullProjection(controller);
        assertMichiganConversionWithNiit(legacy.getFirstYear());
        var baseline = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Certified legacy Advanced Michigan");
        var policy = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.FIFTY_STATES,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON));
        plan.setIndependentTaxPolicy(policy);
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var current = controller.getAcceptedProjectionSnapshot();
        assertTrue(current.independentTaxPolicy());
        assertFalse(current.federalOnly());
        assertEquals("INDEPENDENT_MICHIGAN_DETAILED_NIIT_ON_V1", current.provenance());
        assertMichiganRuleTamperingRefused(current);
        assertTamperedIndependentInputsRefused(current);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.AR)));
        var refusal = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> runIndependentNiit(controller));
        assertInstanceOf(UnsupportedOperationException.class, refusal.getCause());
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        plan.setPlanningAssumptions(assumptions);
        var year = current.restoreProjection().getFirstYear();
        assertMichiganConversionWithNiit(year);
        assertTrue(year.getIncomeSources().stream().noneMatch(source -> source.calculationMode().isPresent()));
        var originalFile = folder.resolve("original.json");
        controller.saveAs(originalFile);
        controller.newPlan();
        controller.open(originalFile);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        for (var expected : List.of(baseline, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            var restored = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), restored.id());
            assertEquals(expected.inputDigest(), restored.inputDigest());
            assertEquals(expected.annual(), restored.annual());
            assertMichiganConversionWithNiit(restored.restoreProjection().getFirstYear());
            controller.save();
        }
        var copy = folder.resolve("copy.json");
        controller.saveAs(copy);
        controller.newPlan();
        controller.open(copy);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), current.restoreNonInvestable());
            for (boolean view : List.of(true, false)) {
                var pdf = runResultsPdf(results, folder, view);
                assertTrue(pdf.contains("State income tax: Detailed State Calculations"), pdf);
                assertTrue(pdf.contains("NIIT: CALCULATED"), pdf);
                assertTrue(pdf.contains("Michigan"), pdf);
                assertTrue(pdf.contains("174.25"), pdf);
                assertTrue(pdf.contains(current.id().toString()), pdf);
                assertFalse(pdf.contains("Federal calculation mode"), pdf);
            }
        });
        runIndependentNiit(controller);
        assertEquals(current.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(current.annual(), controller.getAcceptedProjectionSnapshot().annual());
    }

    private static void assertMichiganConversionWithNiit(ProjectionYear year) {
        // Michigan worksheet S19 birth date, before age 59.5. Half its conversion leaves $4,100 after the exemption.
        assertF1Money("4100", year.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow().taxableIncome());
        assertF1Money("174.25", year.getStateIncomeTax());
        assertF1Money("174.25", year.getTaxFundingWithdrawal());
        assertF1Money("0", year.getFederalIncomeTax());
        assertF1Money("0", year.getIncomeSources().stream()
                .flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
        assertF1Money("9825.75", year.getEndingInvestableAssets().subtract(new BigDecimal("20000")));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "I03null, BothPension, both",
            "I03bas, PrimaryDiesNoExposurePensionSurv, primary",
            "I03adv, SpouseDiesNoExposureSpouseOnlyPensionSurv, spouse",
            "I03adv, PrimaryDiesNoExposurePensionSurv, joint"})
    void marriedEstimatorHistoryAndResultsPdf(String route, String profile, String example,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, route.equals("I03adv"));
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures
                .planForResults(folder, route + "-MI-couple" + profile);
        if (example.equals("joint")) {
            plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.CHECKING,
                    "Shared cash", AccountOwnership.JOINT, new BigDecimal("100000")));
        }
        verifyEstimatorHistory(controller, plan, example, folder, "est-restore-2");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"mixed", "opening"})
    void estimatorAccountHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = example.equals("mixed") ? EstimatorAccountsTest.mixed(folder, WithdrawalStrategyType.TAX_DEFERRED_FIRST)
                : EstimatorAccountsTest.opening(folder);
        verifyEstimatorHistory(pdfTestController(folder, true), plan, example, folder, "est-restore-3");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"single", "Primary", "Spouse"})
    void estimatorBenefitHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = example.equals("single") ? EstimatorAccountsTest.benefits(folder, example, "40565.20", "100")
                : EstimatorAccountsTest.benefits(folder, example, "44000", "50");
        verifyEstimatorHistory(pdfTestController(folder, true), plan, example, folder, "est-restore-4");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"single", "Primary", "Spouse"})
    void estimatorConditionalHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = example.equals("single") ? EstimatorConditionalTest.partial(folder, "I03null")
                : EstimatorConditionalTest.combined(folder, example);
        verifyEstimatorHistory(pdfTestController(folder, true), plan, example, folder, "est-restore-5");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"fixed", "custom", "Primary", "Spouse"})
    void estimatorConversionHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = switch (example) {
            case "fixed" -> EstimatorRothTest.openingConversion(folder);
            case "custom" -> EstimatorRothTest.benefitTarget(folder, "18000");
            default -> EstimatorRothTest.survivorFill(folder, example);
        };
        verifyEstimatorHistory(pdfTestController(folder, true), plan, example, folder, "est-restore-6");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"Owner", "Beneficiary", "Successor", "Young"})
    void estimatorSuccessionHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = switch (example) {
            case "Young" -> EstimatorSuccessionTest.estimate(FederalOnlyExecutionTest.youngSuccessorPlan(
                    com.daviddunn.retirementplanner.domain.model.AccountType.TRADITIONAL_IRA, true, "40000"));
            case "Successor" -> EstimatorSuccessionTest.fill(false,
                    com.daviddunn.retirementplanner.domain.model.AccountType.SEP_IRA,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET);
            default -> EstimatorSuccessionTest.estimate(
                    MixedFederalRestorationTest.mixed(example.equals("Owner"), example.equals("Beneficiary")));
        };
        verifyEstimatorHistory(pdfTestController(folder, true), plan, example, folder, "est-restore-7");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"Positive", "Beneficiary", "Young", "Successor"})
    void strictEstimatorHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = switch (example) {
            case "Young" -> EstimatorSuccessionTest.estimate(
                    FederalOnlyExecutionTest.youngSuccessorPlan(AccountType.TRADITIONAL_IRA, true, "40000"));
            case "Successor" -> StrictEstimatorTest.strictSuccessor(false, AccountType.SEP_IRA,
                    RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET);
            default -> com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder,
                    example.equals("Beneficiary") ? "I04-MI-coupleSpouseDiesRmdConvertSchedBen" : "I04-MI-positiveClean");
        };
        plan.setIndependentTaxPolicy(new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.ESTIMATOR,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON)));
        verifyEstimatorHistory(pdfTestController(folder, !example.equals("Positive")), plan, example, folder, "est-restore-8");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"Positive", "Owner", "Beneficiary", "Successor"})
    void boundedEstimatorHistoryAndResultsPdf(String example, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = switch (example) {
            case "Positive" -> com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures
                    .planForResults(folder, "I04-MI-positive");
            case "Successor" -> EstimatorSuccessionTest.fill(false, AccountType.SEP_IRA,
                    RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET);
            default -> EstimatorSuccessionTest.estimate(
                    MixedFederalRestorationTest.mixed(example.equals("Owner"), example.equals("Beneficiary")));
        };
        StrictEstimatorTest.strict(plan);
        verifyEstimatorHistory(pdfTestController(folder, !example.equals("Positive")), plan, example, folder, "est-restore-9");
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "I02null-MI-couplePrimaryDiesPensionSurv,true", "I02bas-FL-positivePension,false",
            "I04adv-MI-coupleSpouseDiesBothPensionSurv,false", "I04-FL-positivePension,true"})
    void pensionNiitHistoryAndResultsPdf(String id, boolean preference, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(folder, id);
        // Native File Save validates mortality categories even in deterministic plans.
        plan.getHousehold().getPrimaryPerson().setMortalityCategory(MortalityCategory.MALE);
        plan.getHousehold().getSpouse().setMortalityCategory(MortalityCategory.FEMALE);
        var samples = Files.createDirectories(Path.of("target", "pension-niit", "samples"));
        new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().save(plan, samples.resolve(id + ".json"));
        var controller = pdfTestController(folder, preference);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var on = controller.getAcceptedProjectionSnapshot();
        boolean positive = id.endsWith("positivePension");
        assertEquals(positive && id.startsWith("I02") ? 10 : 4, on.version());
        assertTamperedIndependentInputsRefused(on);
        controller.saveAs(folder.resolve("original.json"));
        controller.saveCurrentAsBaseline("Pension with NIIT");
        var mode = plan.getIndependentTaxPolicy().options().stateMode();
        plan.setIndependentTaxPolicy(new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(mode,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF)));
        controller.markModified();
        runIndependentNiit(controller);
        var off = controller.getAcceptedProjectionSnapshot();
        controller.save();
        var copy = folder.resolve("copy.json");
        controller.saveAs(copy);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        String disclosure = "Ordinary pension and survivor payments are modeled as taxable income in MAGI "
                + "and excluded from investment income. Pension qualification has not been verified.";
        for (var expected : List.of(off, on, off)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap()
                        .toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS)));
                controller.save();
            }
            controller.newPlan();
            controller.open(copy);
            awaitProjectionRestoration(controller);
            var current = controller.getAcceptedProjectionSnapshot();
            var baseline = expected == on ? off : on;
            assertEquals(expected.id(), current.id());
            assertEquals(baseline.id(), controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
            assertNotNull(controller.getBaselineProjection());
            assertEquals(expected.annual(), current.annual());
            assertEquals(expected.inputDigest(), current.inputDigest());
            assertTrue(current.matches(controller.getCurrentPlan()));
            var projection = controller.peekCurrentProjection();
            var y = projection.getYearAt(positive ? 0 : 1);
            if (positive) {
                assertF1Money("336000", y.getAdjustedGrossIncome());
                assertF1Money(expected == on ? "58326.88" : "58108", y.getFederalIncomeTax());
                assertF1Money(expected == on ? "38566.08" : "38347.20", y.getTaxFundingWithdrawal());
            } else {
                assertF1Money(id.startsWith("I02") ? "18000" : "54000", y.getGuaranteedIncome());
            }
            assertEquals(expected == on, current.independentTaxDisclosure().contains(disclosure));
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(controller);
                summary.load(controller.getCurrentPlan(), projection, current.restoreNonInvestable());
                var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                yearly.load(projection, current.restoreNonInvestable(), current);
                var header = ((javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy")).getText();
                assertEquals(expected == on, header.contains(disclosure), header);
                var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                ledger.refreshProjections();
                var technical = (javafx.scene.control.TitledPane) ledger.lookup("#ledger-technical");
                assertEquals(expected == on, ((javafx.scene.control.Label) technical.getContent()).getText().contains(disclosure));
                var pdf = runResultsPdf(summary, folder, true);
                assertEquals(pdf, runResultsPdf(summary, folder, false));
                assertTrue(pdf.contains(expected.id().toString()));
                assertEquals(expected == on, pdf.contains(disclosure), pdf);
                assertEquals(positive && expected == on, pdf.contains("Federal NIIT $218.88"));
            });
        }
    }

    private static void verifyEstimatorHistory(ApplicationController controller,
            com.daviddunn.retirementplanner.domain.model.RetirementPlan plan, String example, Path folder,
            String phase) throws Exception {
        var sample = Files.createDirectories(Path.of("target", phase)).resolve(example + ".json");
        new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().save(plan, sample);
        controller.newPlan(plan);
        runIndependentNiit(controller);
        var original = controller.getAcceptedProjectionSnapshot();
        assertTrue(original.independentEstimator());
        boolean strict = phase.equals("est-restore-8");
        boolean bounded = phase.equals("est-restore-9");
        boolean modeled = strict || bounded;
        boolean succession = phase.equals("est-restore-7") || modeled && !example.equals("Positive");
        if (modeled) {
            assertTamperedIndependentInputsRefused(original);
            assertThrows(IllegalArgumentException.class, original.annual()::restoreProjection);
            assertEquals(succession, original.federalSuccessionApplied());
        } else {
            assertEquals(example.equals("joint") || succession, original.appliesTaxableSurvivorship());
        }
        controller.saveAs(folder.resolve("original.json"));
        boolean benefits = phase.equals("est-restore-4");
        boolean conditional = phase.equals("est-restore-5");
        boolean conversions = phase.equals("est-restore-6");
        boolean changeInclusion = benefits || conditional || conversions;
        controller.saveCurrentAsBaseline(changeInclusion ? "Original inclusion" : "Without deduction");
        var review = plan.getBasicStateTaxEstimatorAssumptions();
        controller.applyBasicStateTaxEstimatorAssumptions(plan,
                new com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions(
                        1, review.jurisdiction(), review.planningRate(),
                        benefits ? BigDecimal.ZERO : review.socialSecurityInclusion(),
                        conditional ? BigDecimal.ZERO : review.pensionAnnuityInclusion(), review.pretaxDistributionInclusion(),
                        conversions ? BigDecimal.ZERO : review.rothConversionInclusion(),
                        changeInclusion ? BigDecimal.ZERO : new BigDecimal("10000"), !changeInclusion, review.review()));
        assertFalse(controller.currentProjectionDeterministicallyApplicable());
        runIndependentNiit(controller);
        var edited = controller.getAcceptedProjectionSnapshot();
        assertEquals(original.planDocument(), edited.planDocument());
        assertNotEquals(original.inputDigest(), edited.inputDigest());
        int changedYear = succession && (example.equals("Young") || strict && example.equals("Beneficiary")) ? 1 : 0;
        assertTrue(edited.annual().years().get(changedYear).stateTax()
                .compareTo(original.annual().years().get(changedYear).stateTax()) < 0);
        controller.save();
        var copy = folder.resolve("household.json");
        controller.saveAs(copy);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        for (var expected : List.of(edited, original, edited)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap()
                        .toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS)));
                controller.save();
            }
            controller.newPlan();
            controller.open(copy);
            awaitProjectionRestoration(controller);
            var current = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), current.id());
            assertEquals(expected.inputDigest(), current.inputDigest());
            assertEquals(expected.annual(), current.annual());
            assertTrue(current.matches(controller.getCurrentPlan()));
            assertEquals(expected.restoreProjection().getYears().stream().map(ProjectionYear::getHouseholdCashSettlement).toList(),
                    controller.peekCurrentProjection().getYears().stream().map(ProjectionYear::getHouseholdCashSettlement).toList());
            ProjectionChartViewTest.fx(() -> {
                var summary = new ResultsSummaryView(controller);
                var projection = controller.peekCurrentProjection();
                summary.load(controller.getCurrentPlan(), projection, current.restoreNonInvestable());
                var yearly = new com.daviddunn.retirementplanner.ui.views.ResultsView();
                yearly.load(projection, current.restoreNonInvestable(), current);
                var header = ((javafx.scene.control.Label) yearly.lookup("#yearly-applied-policy")).getText();
                if (plan.getHousehold().hasSpouse()) assertTrue(header.contains("continue after first death"), header);
                var pdf = runResultsPdf(summary, folder, true);
                assertEquals(pdf, runResultsPdf(summary, folder, false));
                assertTrue(pdf.contains(expected.id().toString()), pdf);
                if (modeled) {
                    assertTrue(header.contains("NIIT: CALCULATED"), header);
                    assertEquals(bounded, header.contains("limited scope"), header);
                    assertEquals(bounded, pdf.contains("Limited-scope NIIT"), pdf);
                    if (bounded && !example.equals("Successor")) {
                        assertTrue(pdf.contains("Brokerage income and gains"), pdf);
                    }
                    assertTrue(pdf.contains("NIIT: CALCULATED") && !pdf.contains("NIIT: Not Modeled"), pdf);
                    var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                    ledger.refreshProjections();
                    var technical = (javafx.scene.control.TitledPane) ledger.lookup("#ledger-technical");
                    assertTrue(((javafx.scene.control.Label) technical.getContent()).getText()
                            .contains(current.independentTaxDisclosure()));
                    var first = projection.getFirstYear();
                    assertTrue(pdf.contains(String.format(Locale.US, "%,.2f", first.getStateIncomeTax())), pdf);
                    if (!succession) {
                        assertTrue(pdf.contains("Federal NIIT $218.88"), pdf);
                        assertF1Money("218.88", first.getIncomeSources().stream().flatMap(s -> s.niit().stream())
                                .findFirst().orElseThrow().tax());
                        return;
                    }
                    assertTrue(pdf.contains("Federal NIIT $0.00"), pdf);
                    if (strict && example.equals("Beneficiary")) {
                        assertTrue(header.contains("SPOUSE AS BENEFICIARY") && pdf.contains("SPOUSE AS BENEFICIARY"), pdf);
                        assertNotNull(projection.getYears().getLast().beneficiaryIraRmd());
                        return;
                    }
                }
                if (succession) {
                    String election = example.equals("Beneficiary") ? "SPOUSE AS BENEFICIARY" : "SPOUSE AS OWNER";
                    assertTrue(header.contains(election), header);
                    assertTrue(pdf.contains(election) && pdf.contains(modeled ? "NIIT: CALCULATED" : "NIIT: Not Modeled"), pdf);
                    var banner = (javafx.scene.control.Label) summary.lookup("#summary-spousal-inheritance-planning");
                    assertTrue(banner.getText().contains(election), banner::getText);
                    var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                    ledger.refreshProjections();
                    var selector = (ComboBox<?>) ledger.lookup("#ledger-year");
                    selector.getSelectionModel().selectLast();
                    var table = (javafx.scene.control.TableView<?>) ledger.lookup("#ledger-accounts");
                    table.getSelectionModel().select(0);
                    var detail = ((javafx.scene.control.TextArea) ledger.lookup("#ledger-account-detail")).getText();
                    String survivor = example.equals("Owner") || example.equals("Young") ? "SPOUSE" : "PRIMARY";
                    assertTrue(detail.contains("Effective owner / recipient: " + survivor), detail);
                    var last = projection.getYears().getLast();
                    if (example.equals("Successor")) {
                        assertTrue(header.contains("only the survivor's own RMDs"), header);
                        assertTrue(detail.contains("Successor source") && pdf.contains("Successor source"), detail);
                        assertTrue(last.getFederalTaxableIncome().subtract(new BigDecimal("120000")).abs()
                                .compareTo(new BigDecimal(".01")) <= 0);
                    } else if (example.equals("Young")) {
                        assertTrue(header.contains("Owner-Accessible V1"), header);
                        assertTrue(detail.contains("Tax funding") && pdf.contains("Owner-Accessible V1"), detail);
                    } else {
                        assertEquals(3, current.annual().rothSuccession().transfers().size());
                        assertEquals(4, last.beneficiary401kRmds().size());
                        assertEquals(example.equals("Owner") ? 4 : 0, last.spousal401kRollovers().size());
                        assertEquals(example.equals("Owner"), pdf.contains("Pretax direct rollover"), pdf);
                        assertTrue(pdf.contains("Tax-free Roth rollover"), pdf);
                        assertF1Money(expected == original ? "3600" : "3100", projection.getFirstYear().getStateIncomeTax());
                    }
                    return;
                }
                if (conversions) {
                    var first = projection.getFirstYear();
                    var estimate = first.basicEstimatedStateTax().orElseThrow().estimate();
                    assertTrue(header.contains("Applied Roth schedule"), header);
                    var ledger = new com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView(controller);
                    ledger.refreshProjections();
                    var technical = (javafx.scene.control.TitledPane) ledger.lookup("#ledger-technical");
                    assertTrue(((javafx.scene.control.Label) technical.getContent()).getText()
                            .contains(current.rothConversionDisclosure()));
                    var table = (javafx.scene.control.TableView<?>) ledger.lookup("#ledger-accounts");
                    table.getSelectionModel().select(0);
                    var detail = (javafx.scene.control.TextArea) ledger.lookup("#ledger-account-detail");
                    assertTrue(detail.getText().contains("Original source"), detail::getText);
                    assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                    assertTrue(pdf.contains("Applied Roth schedule") && pdf.contains("Roth End Year"), pdf);
                    assertTrue(pdf.contains("Original source") && pdf.contains("Roth conversion"), pdf);
                    assertTrue(pdf.contains(String.format(Locale.US, "%,.2f", first.getStateIncomeTax())), pdf);
                    assertTrue(first.getRothConversion().signum() > 0);
                    assertF1Money(expected == original ? first.getRothConversion().toPlainString() : "0",
                            estimate.includedRothConversions());
                    if (example.equals("fixed")) {
                        assertF1Money("1382000", first.getRothConversion());
                        assertF1Money("118000", first.getRothConversionShortfall());
                        assertF1Money("924000", first.getPrimaryRothConversion());
                        assertF1Money("458000", first.getSpouseRothConversion());
                        assertF1Money(expected == original ? "61285" : "2550", first.getStateIncomeTax());
                        assertTrue(pdf.contains("1,382,000.00"), pdf);
                    } else {
                        if (example.equals("custom") && expected == original) {
                            assertF1Money("1449.25", first.getStateIncomeTax());
                        }
                        var target = new BigDecimal(example.equals("custom") ? "18000" : "100800");
                        assertTrue(first.getFederalTaxableIncome().subtract(target).abs()
                                .compareTo(new BigDecimal("0.01")) <= 0);
                    }
                    return;
                }
                if (conditional) {
                    assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                    assertTrue(pdf.contains("CONDITIONAL BENEFITS"), pdf);
                    if (example.equals("single")) {
                        var first = projection.getFirstYear();
                        assertF1Money("10200", first.getGuaranteedIncome());
                        assertF1Money(expected == original ? "188.70" : "127.50", first.getStateIncomeTax());
                        assertTrue(pdf.contains("investment recovery $4,320.00"), pdf);
                        assertTrue(pdf.contains("closing recoverable investment $5,680.00"), pdf);
                        return;
                    }
                    assertTrue(pdf.contains("CONTRACTUAL INSURANCE PREMIUMS"), pdf);
                    assertTrue(pdf.contains("excluded principal $10,000.00"), pdf);
                    assertTrue(pdf.contains("investment recovery $1,360.00"), pdf);
                    assertTrue(pdf.contains("recipient " + (example.equals("Primary") ? "SPOUSE" : "PRIMARY")), pdf);
                    var event = projection.getYears().get(1);
                    assertF1Money("58400", event.getGuaranteedIncome());
                    assertF1Money("44000", event.getHouseholdCashSettlement().ordinaryExpenses());
                    var estimate = event.basicEstimatedStateTax().orElseThrow().estimate();
                    assertF1Money("16000", estimate.includedOther());
                    assertF1Money("13040", estimate.federalIncome().pensionAnnuity());
                    assertF1Money(expected == original ? "13040" : "0", estimate.includedPensionAnnuity());
                    assertF1Money("3020", event.getTaxableSocialSecurity());
                    assertF1Money(expected == original ? "1298.38" : "744.18", event.getStateIncomeTax());
                    assertTrue(pdf.contains(String.format(java.util.Locale.US, "%,.2f", event.getStateIncomeTax())), pdf);
                    return;
                }
                if (benefits) {
                    assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                    assertTrue(pdf.contains("Social Security Claiming Age"), pdf);
                    var first = projection.getFirstYear();
                    var estimate = first.basicEstimatedStateTax().orElseThrow().estimate();
                    assertEquals(expected == original, estimate.includedSocialSecurity().signum() > 0);
                    assertTrue(first.getTaxableSocialSecurity().signum() > 0);
                    assertTrue(pdf.contains(String.format(java.util.Locale.US, "%,.2f", first.getStateIncomeTax())), pdf);
                    if (example.equals("single")) {
                        assertF1Money(expected == original ? "7676.6795" : "7299.628", first.getTaxableSocialSecurity());
                        assertF1Money(expected == original ? "1547.59" : "1202.48", first.getStateIncomeTax());
                        assertF1Money(expected == original ? "3737.27" : "3293.68", first.getTaxFundingWithdrawal());
                    } else {
                        assertF1Money(expected == original ? "1019.42" : "970.71", first.getStateIncomeTax());
                        var survivor = projection.getYears().getLast();
                        assertF1Money("18000", survivor.getSocialSecurityResult().householdBenefit());
                        assertF1Money(expected == original ? "1660.64" : "1400.96", survivor.getStateIncomeTax());
                        assertF1Money(expected == original ? "4862.68" : "4528.90", survivor.getTaxFundingWithdrawal());
                    }
                    return;
                }
                if (example.equals("mixed") || example.equals("opening")) {
                    assertTrue(header.contains("Brokerage basis is unknown"), header);
                    assertTrue(pdf.contains("Brokerage basis is unknown"), pdf);
                    assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                    if (example.equals("mixed")) {
                        assertTrue(pdf.contains(expected == original ? "1,378.48" : "953.48"), pdf);
                        assertF1Money(expected == original ? "3090.66" : "2665.66",
                                projection.getFirstYear().getTaxFundingWithdrawal());
                        return;
                    }
                    assertTrue(pdf.contains(expected == original ? "2,550.00" : "2,125.00"), pdf);
                    assertF1Money("40000", projection.getFirstYear().getRmdDistributedInProjection());
                }
                assertTrue(pdf.contains("Household rate: 4.25%"), pdf);
                assertTrue(pdf.contains("ESTIMATED HOUSEHOLD STATE INCOME TAX"), pdf);
                if (example.equals("joint")) {
                    assertTrue(pdf.contains("Original owner: JOINT. Effective owner: SPOUSE from January 1, 2027."), pdf);
                }
                assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                assertTrue(pdf.contains("continue after first death"), pdf);
                assertTrue(pdf.contains("2026 / Household deduction $" + (expected == original ? "0.00" : "10,000.00")), pdf);
                if (example.equals("opening")) return;
                if (example.equals("both")) {
                    assertTrue(pdf.contains("PRIMARY to PRIMARY $36,000.00"), pdf);
                    assertTrue(pdf.contains("SPOUSE to SPOUSE $36,000.00"), pdf);
                } else {
                    var payment = example.equals("spouse") ? "SPOUSE to PRIMARY" : "PRIMARY to SPOUSE";
                    assertTrue(pdf.contains("2027 / Survivor pension " + payment + " $18,000.00"), pdf);
                }
            });
        }
    }

    @Test
    void independentEstimatorKeepsCertifiedFundingAcrossProductionHistoryAndPdf(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, true);
        var plan = com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest.plan();
        controller.newPlan(plan);
        var legacyTicket = controller.beginBasicProjection();
        legacyTicket.completion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, controller.finishControlledArkansasProjection(legacyTicket));
        var legacy = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Original Basic estimator");
        var policy = new com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy(1,
                new com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions(
                        com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.ESTIMATOR,
                        com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF));
        plan.setIndependentTaxPolicy(policy);
        controller.markModified();
        controller.invalidateProjection();
        runIndependentNiit(controller);
        var current = controller.getAcceptedProjectionSnapshot();
        assertTrue(current.independentEstimator());
        assertIndependentGovernmentDigestRejected(current);
        assertEquals(21, current.annual().schemaVersion());
        assertEstimatorOracle(current.restoreProjection());
        assertTrue(current.restoreProjection().getYears().stream().flatMap(year -> year.getIncomeSources().stream())
                .noneMatch(source -> source.niit().isPresent() || source.calculationMode().isPresent()));
        var originalPath = folder.resolve("estimator.json");
        controller.saveAs(originalPath);
        controller.newPlan();
        controller.open(originalPath);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        for (var expected : List.of(legacy, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            var restored = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), restored.id());
            assertEquals(expected.inputDigest(), restored.inputDigest());
            assertEquals(expected.annual(), restored.annual());
            assertEstimatorOracle(restored.restoreProjection());
            controller.save();
        }
        var copy = folder.resolve("estimator-copy.json");
        controller.saveAs(copy);
        controller.newPlan();
        controller.open(copy);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(policy, controller.getCurrentPlan().getIndependentTaxPolicy());
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        assertEquals(current.restoreExecutionPlan().getBasicStateTaxEstimatorAssumptions(),
                controller.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), current.restoreNonInvestable());
            for (boolean view : List.of(true, false)) {
                var pdf = runResultsPdf(results, folder, view);
                assertTrue(pdf.contains("State income tax: ESTIMATOR"), pdf);
                assertTrue(pdf.contains("NIIT: Not Modeled"), pdf);
                assertTrue(pdf.contains(current.id().toString()), pdf);
                assertTrue(pdf.contains("1,800.95"), pdf);
                assertFalse(pdf.contains("Original mode"), pdf);
            }
        });
        runIndependentNiit(controller);
        assertEquals(current.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(current.annual(), controller.getAcceptedProjectionSnapshot().annual());
    }

    private static void assertEstimatorOracle(Projection projection) {
        var expected = List.of(List.of("3222.8572", "54976.19", "0.0028", "45023.80"),
                List.of("3222.856864", "9952.3828", "0.003136", "45023.7972"));
        for (int i = 0; i < expected.size(); i++) {
            var values = expected.get(i);
            var year = projection.getYearAt(i);
            assertF1Money("5023.81", year.getTaxFundingWithdrawal());
            assertF1Money(values.get(0), year.getFederalIncomeTax());
            assertF1Money("1800.95", year.getStateIncomeTax());
            assertF1Money(values.get(1), year.getEndingAccountSnapshots().getFirst().getEndingBalance());
            assertF1Money(values.get(2), year.getRetainedFromTaxFundingSurplus());
            var lowerAgi = new BigDecimal(values.get(3));
            var federal = new BigDecimal("1240").add(lowerAgi.subtract(new BigDecimal("28500")).multiply(new BigDecimal(".12")));
            var state = lowerAgi.multiply(new BigDecimal(".04")).setScale(2, java.math.RoundingMode.HALF_UP);
            assertTrue(new BigDecimal("5023.80").compareTo(federal.add(state)) < 0);
        }
    }

    private static void assertIndependentMichigan(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot snapshot) {
        assertEquals(4, snapshot.version());
        assertFalse(snapshot.federalOnly());
        var first = snapshot.restoreProjection().getFirstYear();
        assertF1Money("12000", first.getAdjustedGrossIncome());
        assertF1Money("6100", first.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow().taxableIncome());
        assertF1Money("259.25", first.getStateIncomeTax());
        assertF1Money("9740.75", first.getEndingAccountSnapshots().getFirst().getEndingBalance());
        assertF1Money("0", first.getFederalIncomeTax());
        assertTrue(first.getIncomeSources().stream().noneMatch(source -> source.niit().isPresent()));
    }

    private static void assertTamperedIndependentInputsRefused(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot verified) throws Exception {
        var frozen = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot
                .FrozenIndependentTaxInputs.decode(verified.inputsDocument());
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        for (String key : List.of("niitRules", "planDocument")) {
            var altered = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(verified.inputsDocument());
            if (key.equals("niitRules")) {
                altered.remove(key);
            } else {
                var plan = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(frozen.planDocument());
                ((com.fasterxml.jackson.databind.node.ObjectNode) plan.path("independentTaxPolicy").path("options"))
                        .put("niitMode", "OFF");
                altered.put("planDocument", mapper.writeValueAsString(plan));
            }
            var document = mapper.writeValueAsString(altered);
            assertThrows(RuntimeException.class, () -> new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                    verified.version(), verified.id(), verified.owner(), verified.sourcePlanId(), verified.acceptedAt(),
                    document, com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(document),
                    verified.provenance(), verified.annual(), verified.nonInvestable(), verified.summary(), verified.people()));
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "true,true,TRADITIONAL_IRA,1960", "true,false,TRADITIONAL_IRA,1960", "false,true,TRADITIONAL_IRA,1960", "false,false,TRADITIONAL_IRA,1960",
            "true,true,ROLLOVER_IRA,1960", "false,false,ROLLOVER_IRA,1960", "true,true,TRADITIONAL_IRA,1975", "false,false,ROLLOVER_IRA,1975",
            "true,true,SEP_IRA,1960", "false,false,SEP_IRA,1960", "false,true,SEP_IRA,1975", "true,false,SEP_IRA,1975",
            "false,true,SIMPLE_IRA,1960", "true,false,SIMPLE_IRA,1960", "true,true,SIMPLE_IRA,1975", "false,false,SIMPLE_IRA,1975",
            "true,true,TRADITIONAL_401K,1960", "false,false,TRADITIONAL_401K,1960",
            "true,true,TRADITIONAL_403B,1960", "false,false,TRADITIONAL_403B,1975",
            "true,true,TRADITIONAL_GOVERNMENTAL_457B,1960", "false,false,TRADITIONAL_GOVERNMENTAL_457B,1960",
            "false,true,TRADITIONAL_401K,1975", "true,false,TRADITIONAL_403B,1960",
            "false,true,TRADITIONAL_GOVERNMENTAL_457B,1975"})
    void advancedIraSuccessionSurvivesProductionHistory(boolean primaryDies, boolean beneficiary,
            com.daviddunn.retirementplanner.domain.model.AccountType product, int decedentBirth,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = com.daviddunn.retirementplanner.domain.projection.SpousalIraDeathYearExecutionTest
                .opening(primaryDies, beneficiary, 2040, "808000", "246000", decedentBirth, 1965);
        if (product.isPretaxEmployerPlan()) {
            com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(plan, 0, product);
        }
        if (product.isSepOrSimpleIra()) {
            com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(plan, 0, product);
            var otherProduct = product == com.daviddunn.retirementplanner.domain.model.AccountType.SEP_IRA
                    ? com.daviddunn.retirementplanner.domain.model.AccountType.SIMPLE_IRA
                    : com.daviddunn.retirementplanner.domain.model.AccountType.SEP_IRA;
            com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(plan, 1, otherProduct);
        }
        if (product == com.daviddunn.retirementplanner.domain.model.AccountType.ROLLOVER_IRA) {
            var portfolio = plan.getAccountPortfolio();
            var original = portfolio.getAccounts().getFirst();
            var replacement = new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                    original.getName(), original.getOwnership(), original.getCurrentBalance());
            replacement.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
            portfolio.removeAccount(original);
            portfolio.addAccount(replacement);
        }
        var basic = assertInstanceOf(com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed.class,
                new com.daviddunn.retirementplanner.domain.projection.ProjectionEngine().projectFederalOnly(plan)).projection();
        plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(product.isPretaxEmployerPlan() ? 7 : product.isSepOrSimpleIra() ? 6 : 5, accepted.version());
        var replay = accepted.restoreProjection();
        for (int index = 0; index < 2; index++) {
            var control = basic.getYearAt(index);
            var row = replay.getYearAt(index);
            assertF1Money(control.getRequiredMinimumDistribution().toPlainString(), row.getRequiredMinimumDistribution());
            assertF1Money(control.getFederalIncomeTax().toPlainString(), row.getFederalIncomeTax());
            assertF1Money(control.getEndingInvestableAssets().toPlainString(), row.getEndingInvestableAssets());
            assertF1Money("0", row.getStateIncomeTax());
            var niit = row.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                    .findFirst().orElseThrow();
            assertF1Money("0", niit.tax());
            assertF1Money("0", niit.taxableAnnuities().add(niit.taxableInterest()));
            assertF1Money(index == 0 ? "250000" : "200000", niit.threshold());
            assertF1Money(control.getAdjustedGrossIncome().toPlainString(), niit.magi());
            assertF1Money("2434.80", row.getAnnualMedicarePremium());
        }
        if (decedentBirth == 1960) {
            assertF1Money("50000", replay.getFirstYear().getRequiredMinimumDistribution());
            assertF1Money("1780", replay.getFirstYear().getFederalIncomeTax());
            if (product.isPretaxEmployerPlan()) {
                if (beneficiary) {
                    assertF1Money("54468.09", replay.getYearAt(1).beneficiary401kRmds().getFirst().requiredAmount());
                } else {
                    var rollover = replay.getYearAt(1).spousal401kRollovers().getFirst();
                    assertF1Money("713531.91", rollover.eligibleTransferredBalance());
                    assertEquals(product, rollover.source().type());
                }
            } else {
                assertF1Money(beneficiary ? "64425.90" : "42362.87", replay.getYearAt(1).getRequiredMinimumDistribution());
            }
            var receipt = replay.getFirstYear().getIncomeSources().stream()
                    .filter(source -> source.successorRmd().isPresent()).findFirst().orElseThrow();
            assertF1Money("40000", receipt.grossAmount());
            assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, receipt.owner().orElseThrow());
            assertEquals(product, receipt.account().orElseThrow().type());
        }
        controller.saveCurrentAsBaseline("Original Advanced succession");
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        var current = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(accepted.id(), current.id());
        var file = folder.resolve("advanced-ira.json");
        controller.saveAs(file);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(file);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        assertEquals(current.annual(), controller.getAcceptedProjectionSnapshot().annual());
        for (var expected : List.of(accepted, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            assertEquals(expected.id(), controller.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.inputsDocument(), controller.getAcceptedProjectionSnapshot().inputsDocument());
            assertEquals(expected.annual(), controller.getAcceptedProjectionSnapshot().annual());
            assertAcceptedLedgerWorkspace(controller, product, primaryDies);
            controller.save();
        }
        var copy = folder.resolve("advanced-ira-copy.json");
        controller.saveAs(copy);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(copy);
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), controller.getAcceptedProjectionSnapshot().id());
        assertEquals(current.sourcePlanId(), controller.getAcceptedProjectionSnapshot().sourcePlanId());
        if (primaryDies && beneficiary && decedentBirth == 1960) {
            assertFrozenIraIgnoresInstalledRules(copy, current.id(), null, null, null);
            var modifiedNiit = folder.resolve("modified-niit.json");
            var modifiedOrdinary = folder.resolve("modified-government.json");
            var modifiedBeneficiary = folder.resolve("modified-beneficiary.txt");
            java.nio.file.Files.writeString(modifiedNiit, ruleText("/rules/niit-2013-v1.json").replace("0.038", "0.047"));
            java.nio.file.Files.writeString(modifiedOrdinary,
                    ruleText("/rules/government-rules-2026.json").replace("32200", "32500"));
            assertFrozenIraTamperingRefused(current);
            java.nio.file.Files.writeString(modifiedBeneficiary, "# replaced");
            assertFrozenIraIgnoresInstalledRules(copy, current.id(), modifiedNiit.toUri().toURL(),
                    modifiedOrdinary.toUri().toURL(), modifiedBeneficiary.toUri().toURL());
        }
        if (product.isPretaxEmployerPlan() && !beneficiary && decedentBirth == 1960) {
            assertFrozenIraIgnoresInstalledRules(copy, current.id(), null, null, null);
            assertFrozenEmployerRolloverTamperingRefused(current);
        }
        assertAcceptedLedgerWorkspace(controller, product, primaryDies);
        ProjectionChartViewTest.fx(() -> {
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), accepted.restoreNonInvestable());
            var viewed = runResultsPdf(summary, folder, true);
            assertEquals(viewed, runResultsPdf(summary, folder, false));
            assertTrue(viewed.contains(current.id().toString()), viewed);
            assertTrue(viewed.contains("Federal NIIT $0.00"), viewed);
            assertTrue(viewed.contains("Federal calculation mode Advanced"), viewed);
            if (product.isSepOrSimpleIra() || product.isPretaxEmployerPlan()) assertTrue(viewed.contains(product.toString()), viewed);
            if (product.isPretaxEmployerPlan() && !beneficiary && decedentBirth == 1960) {
                assertTrue(viewed.contains("Pretax direct rollover"), viewed);
                assertTrue(viewed.contains("virtual Traditional IRA"), viewed);
                assertTrue(viewed.contains("713,531.91"), viewed);
            }
        });
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "ROTH_401K,true,false,1960,true",
            "ROTH_403B,false,true,1960,true",
            "ROTH_GOVERNMENTAL_457B,true,true,1980,false"})
    void advancedDesignatedRothSurvivesProductionHistory(AccountType product, boolean primaryDies,
            boolean beneficiary, int decedentBirth, boolean cashReserve,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var plan = FederalOnlyExecutionTest.designatedRothSuccessor(product, primaryDies, beneficiary, decedentBirth, cashReserve);
        var input = folder.resolve("synthetic.json");
        Files.createDirectories(folder);
        new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().save(plan, input);
        var controller = pdfTestController(folder, false);
        controller.open(input);
        awaitProjectionRestoration(controller);
        recalculateDesignatedRothInWorkspace(controller, product, primaryDies);
        var baseline = controller.getAcceptedProjectionSnapshot();
        assertNotNull(baseline, controller::getProjectionSnapshotNotice);
        assertEquals(8, baseline.version());
        assertEquals(product == AccountType.ROTH_401K ? 19 : 20, baseline.annual().schemaVersion());
        assertTrue(baseline.federalOnly());
        FederalOnlyExecutionTest.assertDesignatedRothSuccessorOracle(baseline.restoreProjection(), cashReserve);
        controller.saveCurrentAsBaseline("Synthetic designated Roth baseline");
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        var current = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(baseline.id(), current.id());
        controller.save();
        var copy = folder.resolve("copy.json");
        controller.saveAs(copy);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(copy);
        awaitProjectionRestoration(controller);
        var copyOwner = controller.getAnalysisSessionId();
        assertNotEquals(current.owner(), copyOwner);
        assertEquals(current.ownedBy(copyOwner), controller.getAcceptedProjectionSnapshot());
        assertAcceptedLedgerWorkspace(controller, product, primaryDies);
        for (var expected : List.of(baseline, current)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                    .get(20, java.util.concurrent.TimeUnit.SECONDS)));
            assertEquals(expected.ownedBy(copyOwner), controller.getAcceptedProjectionSnapshot());
            assertAcceptedLedgerWorkspace(controller, product, primaryDies);
            controller.save();
        }
        ProjectionChartViewTest.fx(() -> {
            var results = new ResultsSummaryView(controller);
            results.load(controller.getCurrentPlan(), controller.peekCurrentProjection(), current.restoreNonInvestable());
            var viewed = runResultsPdf(results, folder, true);
            assertEquals(viewed, runResultsPdf(results, folder, false));
            for (String evidence : List.of(current.id().toString(), product.toString(), "Federal calculation mode Advanced",
                    "Federal NIIT $0.00", "Disabled ($0)", "No lifetime owner RMD", "qualified and tax-free",
                    "Tax-free direct rollover", "Roth IRA", cashReserve ? "350000" : "367500")) {
                assertTrue(viewed.contains(evidence), () -> evidence + " missing from " + viewed);
            }
        });
        if (product == AccountType.ROTH_403B) assertDesignatedRothRefusalPreservesHistory(controller);
        controller.getSettingsService().close();
    }

    private static void assertDesignatedRothRefusalPreservesHistory(ApplicationController controller) throws Exception {
        var accepted = controller.getAcceptedProjectionSnapshot();
        var baseline = controller.getCurrentPlan().getBaseline().getProjectionSnapshotId();
        var components = Map.copyOf(controller.getCurrentPlan().getProjectionComponents());
        var uncaught = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        ProjectionChartViewTest.fx(() -> {
            var thread = Thread.currentThread();
            var previous = thread.getUncaughtExceptionHandler();
            thread.setUncaughtExceptionHandler((ignored, failure) -> uncaught.compareAndSet(null, failure));
            var stage = new javafx.stage.Stage();
            try {
                var window = new com.daviddunn.retirementplanner.ui.MainWindow(controller);
                stage.setScene(window.createScene());
                window.setStage(stage);
                stage.show();
                var plan = controller.getCurrentPlan();
                var portfolio = plan.getAccountPortfolio();
                var receiver = portfolio.getAccounts().getLast();
                portfolio.removeAccount(receiver);
                portfolio.addAccount(AccountFactory.create(AccountType.ROTH_IRA, "Unlinked replacement",
                        receiver.getOwnership(), BigDecimal.ZERO));
                controller.markModified();
                ((javafx.scene.control.Button) stage.getScene().lookup("#recalculate-projection")).fire();
                var warning = javafx.stage.Window.getWindows().stream().filter(javafx.stage.Window::isShowing)
                        .map(w -> w.getScene().lookup("#projection-failure-message"))
                        .filter(java.util.Objects::nonNull).map(javafx.scene.control.Label.class::cast).findFirst().orElseThrow();
                assertTrue(warning.getText().contains("Confirm the Roth 403(b) rollover"), warning::getText);
                assertTrue(warning.getText().contains("previous successful projection is retained"), warning::getText);
                assertNull(controller.peekCurrentProjection());
                assertSame(accepted, controller.getAcceptedProjectionSnapshot());
                assertEquals(baseline, plan.getBaseline().getProjectionSnapshotId());
                assertEquals(components, plan.getProjectionComponents());
            } finally {
                stage.hide();
                javafx.application.Platform.runLater(() -> thread.setUncaughtExceptionHandler(previous));
            }
        });
        ProjectionChartViewTest.fx(() -> assertNull(uncaught.get(), () -> String.valueOf(uncaught.get())));
    }

    private static void awaitProjectionRestoration(ApplicationController controller) throws Exception {
        controller.getProjectionRestoration().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
    }

    private static void recalculateDesignatedRothInWorkspace(ApplicationController controller,
            AccountType product, boolean primaryDies) throws Exception {
        var uncaught = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        ProjectionChartViewTest.fx(() -> {
            var thread = Thread.currentThread();
            var previous = thread.getUncaughtExceptionHandler();
            thread.setUncaughtExceptionHandler((ignored, failure) -> uncaught.compareAndSet(null, failure));
            var stage = new javafx.stage.Stage();
            try {
                var window = new com.daviddunn.retirementplanner.ui.MainWindow(controller);
                stage.setScene(window.createScene());
                window.setStage(stage);
                stage.show();
                javafx.application.Platform.runLater(() -> {
                    for (var dialog : List.copyOf(javafx.stage.Window.getWindows())) {
                        var root = dialog.getScene().getRoot();
                        if (root instanceof javafx.scene.control.DialogPane pane
                                && pane.getStyleClass().contains("roth-destination-confirmation")) {
                            ((javafx.scene.control.Button) pane.lookupButton(pane.getButtonTypes().getFirst())).fire();
                            return;
                        }
                    }
                });
                var root = stage.getScene().getRoot();
                ((javafx.scene.control.Button) root.lookup("#recalculate-projection")).fire();
                assertNotNull(controller.peekCurrentProjection());
                var accepted = controller.getAcceptedProjectionSnapshot();
                root.applyCss();
                root.layout();
                var chart = (javafx.scene.chart.XYChart<?, ?>) root.lookup("#projection-chart");
                assertNotNull(chart);
                var roth = chart.getData().stream().filter(series -> "Roth".equals(series.getName())).findFirst().orElseThrow();
                assertEquals(2, roth.getData().size());
                assertF1Money(accepted.annual().years().getLast().ending().toPlainString(),
                        new BigDecimal(roth.getData().getLast().getYValue().toString()));
                assertLedgerNavigation(controller, root, product, primaryDies, accepted);
            } finally {
                stage.hide();
                // Run after queued rendering callbacks, with the exception observer still installed.
                javafx.application.Platform.runLater(() -> thread.setUncaughtExceptionHandler(previous));
            }
        });
        ProjectionChartViewTest.fx(() -> assertNull(uncaught.get(), () -> String.valueOf(uncaught.get())));
    }

    private static void assertAcceptedLedgerWorkspace(ApplicationController controller,
            com.daviddunn.retirementplanner.domain.model.AccountType product, boolean primaryDies) throws Exception {
        var accepted = controller.getAcceptedProjectionSnapshot();
        var uncaught = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        var previousHandler = new java.util.concurrent.atomic.AtomicReference<Thread.UncaughtExceptionHandler>();
        try {
            ProjectionChartViewTest.fx(() -> {
                var thread = Thread.currentThread();
                previousHandler.set(thread.getUncaughtExceptionHandler());
                thread.setUncaughtExceptionHandler((ignored, failure) -> uncaught.compareAndSet(null, failure));
                var root = new com.daviddunn.retirementplanner.ui.MainWindow(controller).createScene().getRoot();
                assertLedgerNavigation(controller, root, product, primaryDies, accepted);
            });
            ProjectionChartViewTest.fx(() -> assertNull(uncaught.get(), () -> String.valueOf(uncaught.get())));
        } finally {
            ProjectionChartViewTest.fx(() -> Thread.currentThread().setUncaughtExceptionHandler(previousHandler.get()));
        }
    }

    private static void assertLedgerNavigation(ApplicationController controller, javafx.scene.Parent root,
            AccountType product, boolean primaryDies,
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot accepted) {
        var projection = controller.peekCurrentProjection();
        long revision = controller.getSourcePlanRevision();
        var viewMenu = com.daviddunn.retirementplanner.ui.MainWindowTestSupport.menuBar(root).getMenus().get(1);
        var ledger = viewMenu.getItems().stream().filter(item -> "view-account-projection-ledger".equals(item.getId()))
                .findFirst().orElseThrow();
        var results = viewMenu.getItems().stream().filter(item -> "view-results-summary".equals(item.getId()))
                .findFirst().orElseThrow();
        ledger.fire();
        results.fire();
        ledger.fire();
        var table = (javafx.scene.control.TableView<?>) root.lookup("#ledger-accounts");
        var originalOwner = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        int row = java.util.stream.IntStream.range(0, table.getItems().size())
                .filter(index -> product.toString().equals(table.getColumns().get(2).getCellData(index))
                        && originalOwner.toString().equals(table.getColumns().get(3).getCellData(index)))
                .findFirst().orElseThrow();
        if (product.isRothEmployerPlan()) {
            assertEquals("Restricted", table.getColumns().get(5).getCellData(row));
        }
        ((javafx.scene.control.Button) root.lookup("#ledger-next-year")).fire();
        assertTrue(table.getColumns().get(4).getCellData(row).toString().contains(survivor.toString()),
                () -> product + " authority: " + table.getColumns().get(4).getCellData(row));
        var year = accepted.annual().years().get(1);
        var balance = year.balances().stream().filter(item -> item.account() == row).findFirst().orElseThrow();
        assertEquals(java.text.NumberFormat.getCurrencyInstance().format(balance.endingBalance()),
                table.getColumns().getLast().getCellData(row));
        if (product.isRothEmployerPlan()) {
            var transfer = accepted.annual().rothSuccession().transfers().getFirst();
            int destination = transfer.destination().account();
            assertEquals("Transferred out", table.getColumns().get(5).getCellData(row));
            assertEquals("Roth IRA", table.getColumns().get(2).getCellData(destination));
            assertEquals(survivor.toString(), table.getColumns().get(4).getCellData(destination));
            table.getSelectionModel().select(row);
            var detail = (javafx.scene.control.TextArea) root.lookup("#ledger-account-detail");
            assertTrue(detail.getText().contains("Tax-free rollover to"), detail::getText);
            table.getSelectionModel().select(destination);
            assertTrue(detail.getText().contains("Tax-free rollover from"), detail::getText);
            assertTrue(detail.getText().contains("Tax funding"), detail::getText);
            var history = (javafx.scene.control.CheckBox) root.lookup("#ledger-account-history");
            history.setSelected(true);
            assertEquals(2, table.getItems().size());
            if (controller.getCurrentPlan().getBaseline() != null) {
                var choices = (ComboBox<?>) root.lookup("#ledger-projection");
                assertTrue(choices.getItems().size() >= 2);
            }
        }
        assertSame(projection, controller.peekCurrentProjection());
        assertEquals(revision, controller.getSourcePlanRevision());
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
    }

    private static void assertFrozenEmployerRolloverTamperingRefused(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot snapshot) throws Exception {
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var encode = codec.getClass().getDeclaredMethod("encodeDocument", Object.class);
        var decode = codec.getClass().getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        encode.setAccessible(true);
        decode.setAccessible(true);
        var encoded = (com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.Encoded)
                encode.invoke(codec, snapshot);
        assertEquals(snapshot, decode.invoke(codec, encoded.bytes(), snapshot.getClass()));
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var original = mapper.readTree(new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(encoded.bytes())));
        for (String field : List.of("eligibleTransferredBalance", "effectiveDate")) {
            var altered = original.deepCopy();
            var rollover = (com.fasterxml.jackson.databind.node.ObjectNode) altered.path("annual").path("spousal401kRollovers").path(0);
            if (field.equals("effectiveDate")) rollover.put(field, "2041-01-02");
            else rollover.put(field, new BigDecimal("713531.92"));
            var corrupt = (com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.Encoded)
                    encode.invoke(codec, altered);
            var failure = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> decode.invoke(codec, corrupt.bytes(), snapshot.getClass()));
            var cause = assertInstanceOf(java.io.IOException.class, failure.getCause());
            String boundary = field.equals("effectiveDate") ? "Invalid retained direct rollover"
                    : "Frozen federal IRA history differs from Advanced replay";
            assertTrue(cause.getMessage().contains(boundary), cause::getMessage);
        }
    }

    private static String ruleText(String resource) throws java.io.IOException {
        try (var stream = ProjectionPdfExportTest.class.getResourceAsStream(resource)) {
            return new String(java.util.Objects.requireNonNull(stream).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static void assertFrozenIraTamperingRefused(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot source) throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var decode = codec.getClass().getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        decode.setAccessible(true);
        for (String fault : List.of("policy", "niitRules", "governmentRules", "beneficiaryRules", "digest", "missing", "annual",
                "niit", "mode", "version", "product", "owner", "payee", "election", "rmd")) {
            com.fasterxml.jackson.databind.node.ObjectNode root = mapper.valueToTree(source);
            var envelope = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(source.inputsDocument());
            switch (fault) {
                case "policy" -> envelope.put("policy", "UNKNOWN");
                case "niitRules", "governmentRules", "beneficiaryRules" -> {
                    var rules = (com.fasterxml.jackson.databind.node.ObjectNode) envelope.path(fault);
                    rules.put("payload", rules.path("payload").textValue() + " ");
                }
                case "missing" -> envelope.remove("niitRules");
                case "mode" -> envelope.put("planDocument", envelope.path("planDocument").textValue().replace("\"ADVANCED\"", "\"BASIC\""));
                case "annual" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").path("years").path(0))
                        .put("stateTax", BigDecimal.ONE);
                case "niit" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").findValue("niit"))
                        .put("tax", BigDecimal.ONE);
                case "digest" -> root.put("inputDigest", "0".repeat(64));
                case "version" -> root.put("version", source.version() == 5 ? 6 : 5);
                case "product" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").path("accounts").path(0))
                        .put("type", "ROLLOVER_IRA");
                case "owner" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").path("accounts").path(0))
                        .put("owner", "SPOUSE");
                case "payee" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").path("years").path(0)
                        .path("sources").path(0)).put("owner", "PRIMARY");
                case "election" -> envelope.put("planDocument", envelope.path("planDocument").textValue()
                        .replace("SPOUSE_AS_BENEFICIARY", "SPOUSE_AS_OWNER"));
                case "rmd" -> ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("annual").path("years").path(0))
                        .put("rmd", new BigDecimal("50001"));
            }
            if (List.of("policy", "niitRules", "governmentRules", "beneficiaryRules", "missing", "mode", "election").contains(fault)) {
                String document = mapper.writeValueAsString(envelope);
                assertNotEquals(source.inputsDocument(), document, fault);
                root.put("inputsDocument", document);
                root.put("inputDigest", com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(document));
            }
            var buffer = new java.io.ByteArrayOutputStream();
            try (var gzip = new java.util.zip.GZIPOutputStream(buffer)) {
                gzip.write(mapper.writeValueAsBytes(root));
            }
            var refusal = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> decode.invoke(codec, buffer.toByteArray(), source.getClass()), fault);
            assertInstanceOf(java.io.IOException.class, refusal.getCause(), fault);
        }
    }

    private static void assertFrozenIraIgnoresInstalledRules(Path file, java.util.UUID id,
            java.net.URL niit, java.net.URL government, java.net.URL beneficiary) throws Exception {
        var urls = java.util.Arrays.stream(System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"))
                .split(java.util.regex.Pattern.quote(java.io.File.pathSeparator)))
                .map(Path::of).map(Path::toUri).map(uri -> {
                    try { return uri.toURL(); }
                    catch (java.net.MalformedURLException invalid) { throw new AssertionError(invalid); }
                }).toArray(java.net.URL[]::new);
        try (var isolated = new java.net.URLClassLoader(urls, ClassLoader.getPlatformClassLoader()) {
            @Override public java.net.URL getResource(String name) {
                return switch (name) {
                    case "rules/niit-2013-v1.json" -> niit;
                    case "rules/government-rules-2026.json" -> government;
                    case "rules/rmd-single-life-v1.txt" -> beneficiary;
                    default -> super.getResource(name);
                };
            }
        }) {
            isolated.loadClass(FrozenReplayProbe.class.getName()).getMethod("replayAdvancedIra", Path.class, java.util.UUID.class)
                    .invoke(null, file, id);
        }
    }

    private static void assertReplayWithoutInstalledRules(Path file, boolean michigan) throws Exception {
        var urls = java.util.Arrays.stream(System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"))
                .split(java.util.regex.Pattern.quote(java.io.File.pathSeparator)))
                .map(Path::of).map(Path::toUri).map(uri -> {
                    try { return uri.toURL(); }
                    catch (java.net.MalformedURLException invalid) { throw new AssertionError(invalid); }
                }).toArray(java.net.URL[]::new);
        try (var isolated = new java.net.URLClassLoader(urls, ClassLoader.getPlatformClassLoader()) {
            @Override public java.net.URL getResource(String name) {
                return name.equals("rules/niit-2013-v1.json") || name.equals("rules/government-rules-2026.json")
                        || name.equals("rules/rmd-single-life-v1.txt")
                        ? null : super.getResource(name);
            }
        }) {
            var check = isolated.loadClass(FrozenReplayProbe.class.getName()).getMethod("replay", Path.class, boolean.class);
            check.invoke(null, file, michigan);
        }
    }

    public static final class FrozenReplayProbe {
        public static void replayAdvancedIra(Path file, java.util.UUID id) throws Exception {
            var plan = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().load(file);
            var state = plan.getProjectionState();
            var snapshot = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents()
                    .read(file, state.owner(), state.current());
            assertTrue(com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.isFrozenAdvancedIraVersion(snapshot.version()));
            assertEquals(id, snapshot.id());
            var replay = snapshot.restoreProjection();
            assertTrue(snapshot.annual().traditionalOwnershipForReporting(snapshot).apply(2041)
                    .stream().anyMatch(java.util.Objects::nonNull));
            assertF1Money("1780", replay.getFirstYear().getFederalIncomeTax());
            if (snapshot.version() == 7) {
                var next = replay.getYearAt(1);
                if (next.spousal401kRollovers().isEmpty()) {
                    assertF1Money("54468.09", next.beneficiary401kRmds().getFirst().requiredAmount());
                } else {
                    assertF1Money("713531.91", next.spousal401kRollovers().getFirst().eligibleTransferredBalance());
                }
            } else {
                assertF1Money("64425.90", replay.getYearAt(1).getRequiredMinimumDistribution());
            }
            assertF1Money("0", replay.getYearAt(1).getIncomeSources().stream()
                    .flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
        }


        public static void replay(Path file, boolean michigan) throws Exception {
            if (FrozenReplayProbe.class.getResource("/rules/niit-2013-v1.json") != null)
                throw new AssertionError("The isolated loader must hide the installed NIIT resource.");
            var plan = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().load(file);
            var state = plan.getProjectionState();
            var snapshot = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents()
                    .read(file, state.owner(), state.current());
            if (michigan) {
                assertTrue(snapshot.independentTaxPolicy());
                assertFalse(snapshot.federalOnly());
                var year = snapshot.restoreProjection().getYearAt(1);
                assertF1Money("24655.58", year.getEndingRetainedNonQualifiedAssets());
                assertTrue(year.getIncomeSources().stream().noneMatch(source -> source.niit().isPresent()));
            } else if (snapshot.version() == 10 && snapshot.provenance().contains("/BOUNDED/")) {
                assertNull(FrozenReplayProbe.class.getResource("/rules/rmd-single-life-v1.txt"));
                var last = snapshot.restoreProjection().getYears().getLast();
                if (snapshot.annual().schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA) {
                    assertF1Money("77501.65", last.getRequiredMinimumDistribution());
                    assertF1Money("350000", snapshot.annual().rothSuccession().transfers().getFirst().amount());
                    assertF1Money("1892070.04", last.getEndingInvestableAssets());
                } else {
                    assertTrue(snapshot.inheritancePlanningDisclosure().contains("became owned by SPOUSE on 2028-01-01"));
                    assertF1Money("580000", last.getEndingInvestableAssets());
                }
                var niit = last.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
                assertEquals(new com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions(
                        false, false, false), niit.boundedExclusions());
            } else if (snapshot.version() == 10) {
                assertNull(FrozenReplayProbe.class.getResource("/rules/rmd-single-life-v1.txt"));
                assertTrue(snapshot.provenance().contains("/STRICT_SUCCESSOR/"));
                var next = snapshot.restoreProjection().getYearAt(4);
                assertF1Money("34870.85", next.beneficiary401kRmds().getFirst().requiredAmount());
                assertF1Money("404501.83", next.spousal401kRollovers().getFirst().eligibleTransferredBalance());
                assertF1Money("44856.59", next.getRequiredMinimumDistribution());
                assertF1Money("0", next.getIncomeSources().stream().flatMap(s -> s.niit().stream()).findFirst().orElseThrow().tax());
            } else {
                assertFederalNiitPositive(snapshot);
            }
            assertThrows(ExceptionInInitializerError.class, () ->
                    com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxRules.rate());
        }
    }

    private static void runIndependentNiit(ApplicationController controller) throws Exception {
        var method = ApplicationController.class.getDeclaredMethod("beginIndependentTaxProjection");
        method.setAccessible(true);
        var run = (ApplicationController.ControlledProjectionRun) method.invoke(controller);
        run.completion().toCompletableFuture().get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, controller.finishControlledArkansasProjection(run));
    }

    private static void assertFederalNiitPositive(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot snapshot) {
        assertTrue(snapshot.independentFederalNiit());
        var year = snapshot.restoreProjection().getFirstYear();
        assertF1Money("300000", year.getAdjustedGrossIncome());
        assertF1Money("267800", year.getFederalTaxableIncome());
        assertF1Money("218.88", year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
        assertF1Money("49686.88", year.getFederalIncomeTax());
        assertF1Money("0", year.getStateIncomeTax());
        assertF1Money("0", year.getRequiredMinimumDistribution());
        assertF1Money("10639.20", year.getAnnualMedicarePremium());
        assertF1Money("45926.08", year.getTaxFundingWithdrawal());
        assertF1Money("1454073.92", year.getEndingInvestableAssets());
    }

    private static void assertF1Money(String expected, BigDecimal value) {
        assertEquals(0, new BigDecimal(expected).compareTo(value), value::toPlainString);
    }

    private static ApplicationController pdfTestController(Path folder, boolean taxesEnabled) throws Exception {
        Files.createDirectories(folder);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var settings = new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings"));
        var results = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analysis")));
        var controller = new ApplicationController(repository, settings, results);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC,
                taxesEnabled).toCompletableFuture().get();
        return controller;
    }

    private static Projection acceptedFixture(ApplicationController controller, Path scratch) {
        return controller.stateLocalIncomeTaxesEnabled()
                ? LegacyDetailedStateHistoryFixture.produceAndOpen(controller, scratch)
                : assertNotNullProjection(controller);
    }

    private static Projection assertNotNullProjection(ApplicationController controller) {
        var projection = controller.getCurrentProjection();
        assertNotNull(projection);
        return projection;
    }

    private static String runResultsPdf(ResultsSummaryView summary, Path folder, boolean view) {
        var output = invokeResultsPdf(summary, folder, view);
        assertNotNull(output, "Results View PDF must open its rendered preview");
        assertTrue(Files.isRegularFile(output));
        try (var pdf = Loader.loadPDF(output.toFile())) {
            return new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ").trim();
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    private static Path invokeResultsPdf(ResultsSummaryView summary, Path folder, boolean view) {
        var opened = new java.util.concurrent.atomic.AtomicReference<Path>();
        var destination = folder.resolve("saved.pdf");
        var workflow = new com.daviddunn.retirementplanner.ui.pdf.PdfExportWorkflowCoordinator<>(
                owner -> view ? com.daviddunn.retirementplanner.ui.pdf.PdfExportChoice.VIEW
                        : com.daviddunn.retirementplanner.ui.pdf.PdfExportChoice.SAVE,
                (owner, name) -> Optional.of(destination),
                new com.daviddunn.retirementplanner.ui.pdf.PdfPreviewStore(folder.resolve("preview")),
                opened::set, Runnable::run, Runnable::run);
        try {
            var field = ResultsSummaryView.class.getDeclaredField("projectionPdfWorkflow");
            field.setAccessible(true);
            field.set(summary, workflow);
            var method = ResultsSummaryView.class.getDeclaredMethod("exportProjectionPdf");
            method.setAccessible(true);
            javafx.application.Platform.runLater(() -> javafx.stage.Window.getWindows().stream()
                    .filter(javafx.stage.Window::isShowing)
                    .map(window -> window.getScene().getRoot())
                    .filter(javafx.scene.control.DialogPane.class::isInstance)
                    .map(javafx.scene.control.DialogPane.class::cast)
                    .findFirst().ifPresent(pane -> ((javafx.scene.control.Button) pane.lookupButton(
                            pane.getButtonTypes().getFirst())).fire()));
            method.invoke(summary);
            return view ? opened.get() : destination;
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(ints = {2034, 2037})
    void deathScenarioApplyRefreshesNormalVersionedProjection(int deathYear, @org.junit.jupiter.api.io.TempDir Path scratch) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.BOTH_SURVIVE, 2034, "0", "100000", false);
            var request = new RothConversionRequest(true, 2035, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2035, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR));
            plan.setRothConversionRequest(request);
            var controller = new ApplicationController();
            controller.newPlan(plan);
            var initial = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, scratch);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var editedPlan = controller.getCurrentPlan();
            var originalRequest = editedPlan.getRothConversionRequest();
            var view = new ResultsSummaryView(controller);
            view.load(controller.getCurrentPlan(), initial, List.of());
            new javafx.scene.Scene(view);
            view.applyCss();
            var failure = new java.util.concurrent.atomic.AtomicReference<RuntimeException>();
            view.setOnDeathScenarioApply(assumptions -> {
                controller.getCurrentPlan().setPlanningAssumptions(assumptions);
                controller.markModified();
                controller.invalidateProjection();
                try {
                    LegacyDetailedStateHistoryFixture.produceAndOpen(controller, scratch);
                } catch (RuntimeException refused) {
                    failure.set(refused);
                }
            });
            @SuppressWarnings("unchecked")
            ComboBox<String> scenario = (ComboBox<String>) deathControl(view, "deathScenarioComboBox");
            scenario.setValue("Spouse Dies");
            ((javafx.scene.control.TextField) deathControl(view, "deathYearField")).setText(Integer.toString(deathYear));
            var age = (ComboBox<?>) deathControl(view, "survivorAgeComboBox");
            age.getSelectionModel().selectFirst();
            assertEquals(DeathScenario.BOTH_SURVIVE, controller.getCurrentPlan().getPlanningAssumptions().getDeathScenarioAssumptions().getDeathScenario());
            ((javafx.scene.control.Button) view.lookup(".apply-death")).fire();
            assertEquals(DeathScenario.SPOUSE_DIES, controller.getCurrentPlan().getPlanningAssumptions().getDeathScenarioAssumptions().getDeathScenario());
            assertSame(originalRequest, editedPlan.getRothConversionRequest());
            if (deathYear == 2034) {
                assertNull(failure.get());
                assertNotEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            } else {
                var refused = assertInstanceOf(RothConversionRequest.SchedulingUnavailable.class, failure.get());
                assertTrue(refused.getMessage().contains("a projection year after death"));
                assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            }
        });
    }

    private static Object deathControl(ResultsSummaryView view, String name) {
        try {
            var field = ResultsSummaryView.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(view);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    @Test void survivorSourceScopeIsShownInBothEditorsAndFrozenPdf(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "100000", "0", false);
            var request = new RothConversionRequest(true, 2035, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2035, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                    RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
            plan.setRothConversionRequest(request);
            var controller = new ApplicationController();
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var originalRequest = controller.getCurrentPlan().getRothConversionRequest();
            var dedicated = new com.daviddunn.retirementplanner.ui.views.RothConversionView();
            dedicated.load(plan);
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            new javafx.scene.Scene(summary);
            summary.applyCss();
            for (var editor : List.of(dedicated, summary)) {
                var source = assertInstanceOf(javafx.scene.control.CheckBox.class, editor.lookup("#survivor-ira-roth-sources"));
                assertTrue(source.isSelected());
                source.setSelected(false);
                assertSame(originalRequest, controller.getCurrentPlan().getRothConversionRequest());
            }
            controller.getCurrentPlan().setRothConversionRequest(null);
            try {
                var file = folder.resolve("survivor-source.pdf");
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), summary.prepareProjectionPdfReport(), file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var contents = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(contents.contains("Includes eligible survivor-owned traditional IRAs"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void versionedPdfShowsFrozenWindowAfterEditingTheLiveRequest(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
            plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    true, 2043, new BigDecimal("20000"), null,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, null,
                    new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.Scheduling(1, 2043,
                            com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            controller.getCurrentPlan().setRothConversionRequest(null);
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            try {
                var file = folder.resolve("versioned-roth.pdf");
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), summary.prepareProjectionPdfReport(), file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("Roth End Year"));
                    assertTrue(text.contains("Continue Through End Year"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void legacyNullStopIsSafeInBothEditorsAndFrozenPdf(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
            plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    false, 2042, BigDecimal.ZERO, null,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME));
            controller.newUserPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            var view = new com.daviddunn.retirementplanner.ui.views.RothConversionView();
            view.load(plan);
            assertNotNull(view.lookup("#pending-roth-scheduling"));
            new javafx.scene.Scene(summary);
            summary.applyCss();
            assertNotNull(summary.lookup("#pending-roth-scheduling"));
            assertNull(frozen.restoreInputs().getRothConversionRequest().getStopRule());
            var file = folder.resolve("legacy-null-stop.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("Legacy unspecified (no RMD stop)"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerPostRbdOwnerPdfFreezesRolloverSequence(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kOwnerExecutionTest
                    .fixture(true, true);
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
            controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("employer-owner-post-rbd.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS OWNER applied in Florida Basic"));
                    assertTrue(text.contains("modeled January 1 post-RBD death"));
                    assertTrue(text.contains("beneficiary minimum before the eligible remainder rolls directly"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerPostRbdPdfRetainsAcceptedDisclosure(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kExecutionTest
                    .fixture(true, 2040, 1960, 1965, "808000", "246000");
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
            controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("employer-post-rbd.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS BENEFICIARY applied to traditional 401(k)s"));
                    assertTrue(text.contains("Death is modeled January 1"));
                    assertTrue(text.contains("Actual plans may require faster payouts"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void deathYearPdfRetainsAcceptedDisclosure(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "808000", "246000");
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
            controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("death-year.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS BENEFICIARY applied to traditional IRAs in Florida Basic"));
                    assertTrue(text.contains("The modeled death date is January 1"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerRolloverPdfRetainsFrozenScopeAfterLiveAssumptionEdits(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = Spousal401kRolloverExecutionTest.fixture(
                    com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES, 2034);
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
            controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(accepted.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("accepted-employer-rollover.pdf");
            try {
                new ProjectionPdfExporter().export(accepted.restoreExecutionPlan(), accepted.restoreProjection(),
                        accepted.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("traditional 401(k) direct rollover to own-IRA treatment"));
                    assertTrue(text.contains("employer-plan terms may restrict rollovers"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"owner", "ira beneficiary", "401(k) beneficiary"})
    void appliedIraPdfUsesAcceptedDisclosureAfterLiveChoiceChanges(String treatment,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            boolean beneficiary = !treatment.equals("owner");
            var plan = switch (treatment) {
                case "ira beneficiary" -> SpousalBeneficiaryIraRmdExecutionTest.fixture("246000");
                case "401(k) beneficiary" -> SpousalBeneficiary401kRmdExecutionTest.fixture("246000");
                default -> SpousalIraRmdExecutionTest.fixture(
                        com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
            };
            controller.newPlan(plan);
            var projection = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = controller.getCurrentPlan().getPlanningAssumptions();
            controller.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                    .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                            beneficiary ? com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                                    : com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
            var summary = new ResultsSummaryView(controller);
            summary.load(controller.getCurrentPlan(), projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var document = folder.resolve("applied-ira.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, document);
                try (var pdf = Loader.loadPDF(document.toFile())) {
                    String text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains(beneficiary ? "SPOUSE AS BENEFICIARY applied to qualifying"
                            : "SPOUSE AS OWNER applied to qualifying"));
                    assertTrue(text.contains("ordinary withdrawals for expenses and taxes in Florida Basic"));
                    assertFalse(text.contains(beneficiary ? "SPOUSE AS OWNER" : "SPOUSE AS BENEFICIARY"));
                    if (treatment.equals("401(k) beneficiary")) {
                        assertTrue(text.contains("Beneficiary 401(k) RMDs use recalculated Single Life expectancy"));
                        assertTrue(text.contains("assumes additional payouts are available"));
                        assertTrue(text.contains("employer-plan terms may restrict payout options"));
                    }
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void allChartsUsePreparedDataAndExportIgnoresMetricSelectionWithoutChangingCsv() throws Exception {
        ProjectionChartViewTest.fx(() -> {
            try {
                var plan = ProjectionChartReconciliationTest.roundingPlan();
                var primary = plan.getHousehold().getPrimaryPerson();
                var spouse = plan.getHousehold().getSpouse();
                primary.setFirstName("Alex"); spouse.setFirstName("Sam");
                primary.addIncomeSource(new SocialSecurityIncome("Alex SS", AccountOwnership.PRIMARY,
                        LocalDate.of(2033, 6, 4), null, new BigDecimal("3000"), 70, BigDecimal.ZERO, 2027));
                spouse.addIncomeSource(new SocialSecurityIncome("Sam SS", AccountOwnership.SPOUSE,
                        LocalDate.of(2027, 2, 28), null, new BigDecimal("2000"), 62, BigDecimal.ZERO, 2027));
                plan.addNonInvestableAsset(new NonInvestableAsset("Home equity", new BigDecimal("500000"), new BigDecimal("0.02")));
                plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(true, 2027,
                        new BigDecimal("75000"), com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ANNUAL));
                // Only fixture setup runs a projection. Both exports use these exact results.
                var projection = new ProjectionEngine().project(plan);
                var non = new NonInvestableAssetProjectionService().project(plan.getNonInvestableAssets(), 2027, 2056);
                var summary = new ResultsSummaryView(new ApplicationController());
                summary.load(plan, projection, non);
                new javafx.scene.Scene(summary, 1400, 900); summary.applyCss(); summary.layout();
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                String before = mapper.writeValueAsString(plan);
                Path folder = Path.of("target", "projection-pdf-preview"); Files.createDirectories(folder);
                var csv = new ProjectionCsvExporter();
                csv.export(projection, non, folder.resolve("before.csv"));
                var selector = (ComboBox<ProjectionChartMetric>) summary.lookup("#projection-chart-metric");
                selector.setValue(ProjectionChartMetric.INVESTABLE_ASSETS);
                var a = summary.prepareProjectionPdfReport();
                assertTrue(a.charts().years().stream().allMatch(ProjectionChartModel.Point::compositionComplete));
                assertEquals(2, a.charts().claims().size());
                assertFalse(a.charts().rothPeriods().isEmpty()); assertFalse(a.charts().rmdPeriods().isEmpty());
                assertTrue(a.charts().rothPeriods().getFirst().lastYear() >= a.charts().rmdPeriods().getFirst().firstYear());
                assertEquals(2027, a.charts().years().getFirst().year()); assertEquals(2056, a.charts().years().getLast().year());
                var direct = ProjectionChartModel.from(projection.getYears(), non,
                        com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()), plan.getAccountPortfolio().getAccounts());
                assertEquals(direct, a.charts());
                assertTrue(a.averageEffectiveTaxRate().signum() > 0);
                assertEquals(projection.getYears().getLast().getAfterTaxEstateValue().add(non.getLast().getTotalValue()), a.afterTaxEstateHeirValue());
                var exporter = new ProjectionPdfExporter();
                exporter.export(plan, projection, non, a, folder.resolve("retirement-projection.pdf"));
                selector.setValue(ProjectionChartMetric.SOCIAL_SECURITY);
                var b = summary.prepareProjectionPdfReport();
                assertEquals(a, b);
                exporter.export(plan, projection, non, b, folder.resolve("other-selection.pdf"));
                csv.export(projection, non, folder.resolve("after.csv"));
                assertArrayEquals(Files.readAllBytes(folder.resolve("before.csv")), Files.readAllBytes(folder.resolve("after.csv")));
                assertEquals(before, mapper.writeValueAsString(plan));
                try (var doc = Loader.loadPDF(folder.resolve("retirement-projection.pdf").toFile());
                     var second = Loader.loadPDF(folder.resolve("other-selection.pdf").toFile())) {
                    String text = new PDFTextStripper().getText(doc);
                    assertEquals(text, new PDFTextStripper().getText(second));
                    for (String heading : List.of("RETIREMENT PLAN PROJECTION REPORT", "EXECUTIVE RESULTS SUMMARY", "AVERAGE EFFECTIVE TAX RATE",
                            "PROJECTION SUMMARY", "KEY ASSUMPTIONS", "Social Security Claiming Age", "Roth Strategy", "Filing Status")) assertTrue(text.contains(heading), heading);
                    assertFalse(text.contains("Social Security benefit reduction"), "Zero keeps the prior PDF assumptions block uncluttered.");
                    for (var metric : ProjectionChartMetric.values()) assertTrue(text.contains(metric.toString()), metric.toString());
                    assertTrue(text.contains("Taxable / Cash")); assertTrue(text.contains("Total Investable Assets (orange)"));
                    assertTrue(text.contains("Sam claims at 62")); assertTrue(text.contains("Alex claims at 70"));
                    assertTrue(text.contains("Roth Conversions")); assertTrue(text.contains("RMDs"));
                    assertFalse(text.contains("Detailed asset composition is unavailable"));
                    assertEquals(13, text.split("PROJECTION CHARTS", -1).length - 1);
                    var renderer = new PDFRenderer(doc);
                    for (int page = 0; page < doc.getNumberOfPages(); page++) {
                        assertEquals(792, doc.getPage(page).getMediaBox().getWidth());
                        var extract = new PDFTextStripper(); extract.setStartPage(page + 1); extract.setEndPage(page + 1);
                        assertTrue(extract.getText(doc).length() > 80, "No blank page " + page);
                        var resources = doc.getPage(page).getResources();
                        for (var name : resources.getXObjectNames()) assertFalse(resources.getXObject(name) instanceof org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject);
                        javax.imageio.ImageIO.write(renderer.renderImageWithDPI(page, 110), "png", folder.resolve(String.format("page-%02d.png", page + 1)).toFile());
                    }
                    // Contact sheets facilitate inspection of every page, not only sample pages.
                    for (int start = 0; start < doc.getNumberOfPages(); start += 6) {
                        var sheet = new java.awt.image.BufferedImage(1584, 3 * 612, java.awt.image.BufferedImage.TYPE_INT_RGB);
                        var graphics = sheet.createGraphics(); graphics.setColor(java.awt.Color.WHITE); graphics.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
                        for (int index = start; index < Math.min(start + 6, doc.getNumberOfPages()); index++) {
                            var image = renderer.renderImageWithDPI(index, 72);
                            graphics.drawImage(image, ((index - start) % 2) * 792, ((index - start) / 2) * 612, null);
                        }
                        graphics.dispose(); javax.imageio.ImageIO.write(sheet, "png", folder.resolve("contact-" + start + ".png").toFile());
                    }
                }
            } catch (java.io.IOException exception) { throw new java.io.UncheckedIOException(exception); }
        });
    }

    @Test void projectionPdfDisclosesNonzeroReductionFromTheCapturedPlan() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var current = plan.getPlanningAssumptions();
        var old = current.getEconomicAssumptions();
        plan.setPlanningAssumptions(new com.daviddunn.retirementplanner.domain.model.PlanningAssumptions(
                new com.daviddunn.retirementplanner.domain.model.EconomicAssumptions(old.getExpectedAnnualInvestmentReturn(),
                        old.getGeneralInflationRate(), old.getHealthcareInflationRate(), old.getSocialSecurityColaRate(),
                        new BigDecimal("22"), 2032), current.getTaxAssumptions(), current.getWithdrawalAssumptions(),
                current.getDeathScenarioAssumptions(), current.getProjectionLengthYears(), current.getProjectionStartDate(),
                current.getStateTaxAssumptions()));
        var projection = new ProjectionEngine().project(plan);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts());
        var report = new ProjectionPdfReport("Reduction source", charts, BigDecimal.ZERO, BigDecimal.ZERO, null);
        Path file = Path.of("target", "projection-reduction-disclosure.pdf");
        Files.createDirectories(file.getParent());
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var document = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Social Security benefit reduction"));
            assertTrue(text.contains("22% beginning 2032"));
        }
    }

    @Test void projectionPdfLabelsFrozenInheritanceChoiceAsPlanningOnly() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var projection = new ProjectionEngine().project(plan);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts());
        var report = new ProjectionPdfReport("Synthetic planning disclosure", charts, BigDecimal.ZERO, BigDecimal.ZERO, null,
                "SPOUSE AS BENEFICIARY. Saved for future use. Current projections use legacy inheritance calculations.");
        Path file = Path.of("target", "projection-inheritance-planning-disclosure.pdf");
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var document = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("SPOUSE AS BENEFICIARY"));
            assertTrue(text.contains("Saved for future use"));
            assertTrue(text.replaceAll("\\s+", " ").contains("legacy inheritance calculations"));
        }
    }
    @Test void materialCompositionFailureKeepsTotalAndExistingBaselineValues() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var year = com.daviddunn.retirementplanner.testutil.ProjectionYearBuilder.aProjectionYear()
                .withCalendarYear(2027).withEndingInvestableAssets(100).build();
        var projection = new Projection(); projection.addYear(year);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(), null, plan.getAccountPortfolio().getAccounts());
        var value = new BigDecimal("1234.56");
        var comparison = new com.daviddunn.retirementplanner.domain.baseline.ProjectionComparison(2027,
                value, value, value, value, value, value, value, value, value, value, value, value, value, value);
        var report = new ProjectionPdfReport("Fallback and Baseline fixture", charts, BigDecimal.ZERO, value, comparison);
        Path file = Path.of("target", "projection-pdf-preview", "fallback-baseline.pdf");
        Files.createDirectories(file.getParent());
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var doc = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(doc);
            assertTrue(text.contains("Detailed asset composition is unavailable for this projection."));
            assertTrue(text.contains("BASELINE COMPARISON - 2027"));
            assertTrue(text.contains("$1,234.56"));
            assertTrue(text.contains("Investable After-Tax Estate"));
            assertEquals(13, text.split("PROJECTION CHARTS", -1).length - 1);
            javax.imageio.ImageIO.write(new PDFRenderer(doc).renderImageWithDPI(0, 110), "png",
                    file.resolveSibling("baseline-summary.png").toFile());
        }
    }
    @Test void detachedProjectionCaptureRendersTheSamePdfContentWithoutReprojecting() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var projection = new ProjectionEngine().project(plan);
        var assets = new NonInvestableAssetProjectionService().project(plan.getNonInvestableAssets(),
                projection.getStartYear(), projection.getEndYear());
        var report = new ProjectionPdfReport("Frozen identity", ProjectionChartModel.from(projection.getYears(),
                assets, com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts()), BigDecimal.ZERO, BigDecimal.ZERO, null);
        var isolatedPlan = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(plan);
        var isolatedProjection = com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot
                .capture(projection).restoreProjection();
        Path first = Path.of("target", "projection-pdf-preview", "direct-capture.pdf");
        Path second = Path.of("target", "projection-pdf-preview", "detached-capture.pdf");
        Files.createDirectories(first.getParent());
        new ProjectionPdfExporter().export(plan, projection, assets, report, first);
        new ProjectionPdfExporter().export(isolatedPlan, isolatedProjection, assets, report, second);
        try (var direct = Loader.loadPDF(first.toFile()); var detached = Loader.loadPDF(second.toFile())) {
            assertEquals(new PDFTextStripper().getText(direct), new PDFTextStripper().getText(detached));
            assertEquals(direct.getNumberOfPages(), detached.getNumberOfPages());
        }
    }
    }
