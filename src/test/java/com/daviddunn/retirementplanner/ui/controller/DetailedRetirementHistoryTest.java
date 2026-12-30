package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class DetailedRetirementHistoryTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());
    @TempDir Path directory;

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost"})
    void directIraHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            DirectIraOracles.verify(profile, saved);
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CB.get(id));
            var output = Files.createDirectories(Path.of("target", "2acb-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @Test
    void directIraSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-MI-couplePrimaryDiesYoung", "I05bas-MI-couplePrimaryDiesRmd",
                "I05-MI-couplePrimaryDiesRmdBen", "I05null-TX-coupleSpouseDiesRmdBen",
                "I05bas-MI-coupleSpouseDiesRmdPost", "I05-MS-coupleSpouseDiesYoungBen",
                "I05-PA-couplePrimaryDiesYoung", "I05bas-IA-coupleSpouseDiesYoung")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var copy = Files.copy(samples.resolve(id + ".json"), directory.resolve(id + ".json"));
            var loaded = repository.load(copy);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                if (id.contains("-IA-") || id.contains("-PA-")) {
                    assertEquals("StateTaxUnavailableException", result.get("result"), result::toString);
                } else {
                    assertEquals("CALCULATED", result.get("outcome"), result::toString);
                    CompatibilityLedger.verifySuccession(session.controller.getAcceptedProjectionSnapshot());
                }
                var output = Files.createDirectories(Path.of("target", "2acb-sample-verification"));
                Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY"})
    void michiganHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            verify(profile, StateTaxJurisdiction.MI, saved);
            var output = Files.createDirectories(Path.of("target", "2aca-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CA.get(id));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY",
            "reportedPrimaryDiesOwner", "reportedPrimaryDiesBen", "all18SpouseDiesOwner", "all18SpouseDiesBen"})
    void matrix(String profile) throws Exception {
        compareAcrossStates(profile, false);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost",
            "couplePrimaryDiesYoungBen", "coupleSpouseDiesYoung", "coupleSpouseDiesYoungBen",
            "coupleSpouseDiesRmd", "couplePrimaryDiesRmdPost", "couplePrimaryDiesRmdPostBen",
            "coupleSpouseDiesRmdPostBen"})
    void directIraMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    private void compareAcrossStates(String profile, boolean direct) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var on = new TaxCompatibilityTest.Session(directory, true);
             var off = new TaxCompatibilityTest.Session(directory, false)) {
            for (var code : "MI AZ NC VA IL FL AK NV NH SD TN TX WY PA IA KY GA OK MS AL".split(" ")) {
                var state = StateTaxJurisdiction.valueOf(code);
                var suffix = "-" + code + "-" + profile;
                var federal = off.observe("I01" + suffix, fixtures.create("I01" + suffix));
                assertEquals("CALCULATED", federal.get("outcome"), federal::toString);
                var control = off.controller.getAcceptedProjectionSnapshot();
                var estimate = off.observe("I03" + suffix, fixtures.create("I03" + suffix));
                assertEquals("CALCULATED", estimate.get("outcome"), estimate::toString);
                var estimated = off.controller.getAcceptedProjectionSnapshot();
                assertEquals(21, estimated.annual().schemaVersion());
                assertEquals(control.annual().accounts(), estimated.annual().accounts());
                if (direct) {
                    DirectIraOracles.verify(profile, control);
                    DirectIraOracles.verify(profile, estimated);
                }
                boolean refused = direct ? profile.contains("Young") && List.of("IA", "PA").contains(code)
                        : !profile.startsWith("reported")
                        && List.of("PA", "IA", "KY", "GA", "OK", "MS", "AL").contains(code);
                CompleteProjectionSnapshot reference = null;
                for (var route : List.of("I05null", "I05bas", "I05")) {
                    for (var session : List.of(off, on)) {
                        var id = route + suffix;
                        var plan = fixtures.create(id).plan();
                        assertEquals(switch (route) {
                            case "I05null" -> null;
                            case "I05bas" -> FinancialCalculationMode.BASIC;
                            default -> FinancialCalculationMode.ADVANCED;
                        }, plan.getFinancialCalculationMode(), id);
                        var input = FinancialCapabilityResolution.Inputs.capture(plan, session == on);
                        assertNull(input.preference());
                        var capability = input.resolve();
                        var result = session.observe(id, new CompatibilityFixtures.Scenario(plan, session == on));
                        assertEquals(input.document(), CompleteProjectionSnapshot.freeze(plan), id);
                        if (direct && refused) {
                            assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
                            assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                            assertEquals("StateTaxUnavailableException", result.get("result"), result::toString);
                            String message = result.get("msg").toString();
                            assertTrue(message.contains(state.displayName() + " in 2026"), message);
                            assertTrue(message.contains(code.equals("PA") ? "MISSING_DISTRIBUTION_BASIS"
                                    : "MISSING_RETIREMENT_QUALIFICATION"), message);
                            continue;
                        }
                        if (refused) {
                            assertEquals(FinancialCapabilityResolution.Boundary.CONFIGURATION, capability.boundary(), id);
                            assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                            assertEquals("UnsupportedOperationException", result.get("result"), id);
                            assertEquals(capability.detail(), result.get("msg"), id);
                            assertTrue(capability.detail().contains(profile.startsWith("product")
                                    ? "SEP IRA receipt classification" : "employer plan qualification"));
                            continue;
                        }
                        assertEquals("CALCULATED", result.get("outcome"), result::toString);
                        assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
                        var saved = session.controller.getAcceptedProjectionSnapshot();
                        assertEquals(plan.getFinancialCalculationMode(), saved.restoreInputs().getFinancialCalculationMode());
                        if (reference == null) {
                            if (direct) {
                                DirectIraOracles.verify(profile, saved);
                                var output = Files.createDirectories(Path.of("target", "2acb-matrix"));
                                Files.writeString(output.resolve(code + "-" + profile + ".json"),
                                        JSON.writeValueAsString(saved.annual()));
                            } else {
                                verify(profile, state, saved);
                            }
                            reference = saved;
                            var detail = saved.annual();
                            for (var other : List.of(control.annual(), estimated.annual())) {
                                assertEquals(other.accounts(), detail.accounts());
                                assertEquals(other.spousal401kRollovers(), detail.spousal401kRollovers());
                                // Each route funds its own taxes before the next December balance.
                                // Direct cases check each obligation against its own prior balance.
                                if (!direct) assertEquals(other.beneficiaryIraObligations(), detail.beneficiaryIraObligations());
                                assertEquals(other.beneficiary401kObligations(), detail.beneficiary401kObligations());
                                if (other.rothSuccession() != null) {
                                    assertEquals(other.rothSuccession().transfers(), detail.rothSuccession().transfers());
                                }
                            }
                            if (state.usesNoGeneralIndividualIncomeTaxModel()) {
                                assertEquals(federal.get("ledgerDigest"), result.get("ledgerDigest"));
                                var rows = JSON.valueToTree(federal.get("rows"));
                                rows.forEach(y -> ((com.fasterxml.jackson.databind.node.ObjectNode) y).put("off", false));
                                assertEquals(rows, JSON.valueToTree(result.get("rows")), id);
                            }
                        } else {
                            assertEquals(reference.annual(), saved.annual(), id);
                        }
                    }
                }
            }
        }
    }

    private static void verify(String profile, StateTaxJurisdiction state, CompleteProjectionSnapshot saved) {
        assertEquals(4, saved.version());
        var annual = saved.annual();
        boolean sep = profile.startsWith("product");
        boolean expanded = profile.startsWith("all18");
        boolean beneficiary = profile.endsWith("Ben");
        assertEquals(sep ? 1 : expanded ? 22 : 8, annual.schemaVersion());
        assertEquals(!sep, saved.federalSuccessionApplied());
        assertEquals(!sep, saved.usesFrozenFederalOwnershipForReporting());
        var years = saved.restoreProjection().getYears();
        for (var year : years) {
            var row = annual.years().get(year.getCalendarYear() - years.getFirst().getCalendarYear());
            boolean joint = !sep && year == years.getFirst();
            assertEquals(joint ? "MARRIED_FILING_JOINTLY" : "SINGLE", row.medicare().bracket().filingStatus().name());
            assertEquals(1, row.medicare().participants());
            assertEquals(0, row.agi().compareTo(row.medicare().magi()));
            assertEquals(0, row.medicare().total().compareTo(year.getAnnualMedicarePremium()));
            assertFalse(year.stateLocalTaxesDisabled());
            assertEquals(state, year.getStateTaxJurisdiction());
            assertEquals(StateTaxCalculationStatus.CALCULATED, year.stateTaxCalculation().orElseThrow().calculationStatus());
            assertTrue(year.getIncomeSources().stream().noneMatch(source -> source.niit().isPresent()));
            money("2434.80", year.getAnnualMedicarePremium());
            DetailedRetirementOracles.verify(state, profile, annual, row, joint);
            var balance = year.getEndingAccountSnapshots().stream().map(a -> a.getEndingBalance())
                    .reduce(year.getEndingRetainedNonQualifiedAssets(), BigDecimal::add);
            money(year.getEndingInvestableAssets().toPlainString(), balance.setScale(2, java.math.RoundingMode.HALF_UP));
        }
        if (sep) {
            assertTrue(years.getFirst().getTaxFundingWithdrawal().signum() > 0);
            return;
        }
        CompatibilityLedger.verifySuccession(saved);
        assertFalse(annual.traditionalOwnershipForReporting(saved).apply(years.getLast().getCalendarYear()).isEmpty());
        if (state == StateTaxJurisdiction.MI) {
            assertTrue(saved.independentTaxDisclosure().contains("successor"));
        }
        if (expanded) {
            money("72000", years.getFirst().getRequiredMinimumDistribution());
            money("4280", years.getFirst().getFederalIncomeTax());
            money(beneficiary ? "103405.39" : "92035.59", years.getLast().getRequiredMinimumDistribution());
            assertEquals(4, annual.beneficiary401kObligations().size());
            if (beneficiary) assertNull(annual.spousal401kRollovers());
            else assertEquals(4, annual.spousal401kRollovers().size());
            for (int i = 0; i < 4; i++) {
                var minimum = annual.beneficiary401kObligations().get(i);
                assertEquals(List.of(2, 3, 4, 8).get(i), minimum.source().account());
                money(i == 0 ? "384000" : "192000", minimum.priorBalance());
                money("14.8", minimum.divisor());
                money(i == 0 ? "25945.95" : "12972.97", minimum.requiredAmount());
                if (!beneficiary) {
                    var transfer = annual.spousal401kRollovers().get(i);
                    assertEquals(minimum.source(), transfer.source());
                    assertEquals(minimum.beneficiary(), transfer.survivor());
                    money(i == 0 ? "358054.05" : "179027.03", transfer.eligibleTransferredBalance());
                }
            }
            var roth = annual.rothSuccession();
            assertFalse(roth.policy().contains("ONLY") || roth.policy().contains("FL-BASIC"));
            assertEquals(3, roth.transfers().size());
            for (int i = 0; i < 3; i++) {
                var credit = roth.transfers().get(i);
                assertEquals(List.of(7, 11, 12).get(i), credit.source().account());
                assertEquals(6, credit.destination().account());
                money(List.of("350000", "50000", "75000").get(i), credit.amount());
                money("0", credit.sourceClosingPrincipal());
            }
            money("575000", roth.transfers().getLast().destinationAfterCredit());
            money("475000", roth.transfers().stream().map(t -> t.amount()).reduce(ZERO, BigDecimal::add));
        } else {
            money(beneficiary ? "10000" : "15000", years.get(2).getRequiredMinimumDistribution());
            money(beneficiary ? "19118.96" : "14806.26", years.getLast().getRequiredMinimumDistribution());
            assertEquals(beneficiary, years.getLast().beneficiaryIraRmd() != null);
        }
    }

    @Test
    void nativeSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-MI-reportedOwner", "I05bas-MI-reportedBen", "I05-TX-all18Owner",
                "I05null-MI-all18Ben", "I05bas-NC-product-SEP_IRA-PRIMARY", "I05-PA-product-SEP_IRA-PRIMARY")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var file = Files.copy(samples.resolve(id + ".json"), directory.resolve(id + ".json"));
            var loaded = repository.load(file);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                assertEquals(id.contains("-PA-") ? "EXPECTED_REFUSAL" : "CALCULATED", result.get("outcome"), result::toString);
            }
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }
}
