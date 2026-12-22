package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.financial.RothEmployerAccount;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class T01FederalDispatchTest {
    @TempDir Path directory;

    @Test
    void brokerageKeepsTheCertifiedOffOffWorkerAcrossRawInputs() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var reference = accepted(session, fixtures, "I01-MI-singleBroker",
                    "b3f0065d8807f437b6a45e7890573eee1d161f83dc0e459ff094ac5b47db9f08");
            assertEquals("f93ebbd8adec5372297b5c829cad9ae3c5e352cb1704a93f6d4482cd20f70bd2",
                    CompatibilityLedger.capture(reference).rowsDigest());
            var first = reference.restoreProjection().getFirstYear();
            assertEquals(0, new BigDecimal("32434.80").compareTo(first.getPortfolioWithdrawal()));
            assertEquals(0, new BigDecimal("567565.20").compareTo(first.getEndingInvestableAssets()));
            var absent = accepted(session, fixtures, "I01null-MI-singleBroker",
                    "ee9d9f2a8c12b9b7ff755db296ca702c7c6b803505c3fa4bfbd1ed7a021260ff");
            assertNull(absent.restoreInputs().getFinancialCalculationMode());
            assertFalse(absent.planDocument().contains("\"financialCalculationMode\""));
            var advanced = accepted(session, fixtures, "I01adv-MI-singleBroker",
                    "8a3953fb11ef83ebb49f87e6b1b73e78b44ec6354d65974c55abc587a3700cf5");
            assertEquals(FinancialCalculationMode.ADVANCED, advanced.restoreInputs().getFinancialCalculationMode());
            assertEquivalent(reference, absent);
            assertEquivalent(reference, advanced);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "MI-singleRmdPensionSS", "MI-singleRmdEmployerConvert", "MI-singleSurplusGrowBroker",
            "MI-coupleBothConvert", "MI-couplePrimaryDiesNoExposurePensionSurv",
            "MI-coupleSpouseDiesNoExposureCondDeath", "MI-product-TRADITIONAL_401K-SPOUSE",
            "MI-productConvert-ROLLOVER_IRA-PRIMARY", "FL-positive", "AZ-singleCondDate"
    })
    void ordinaryProfilesUseIdenticalAnnualEvidence(String profile) throws Exception {
        verifyProfile(profile, 16);
    }

    static Stream<String> specializedProfiles() {
        return Stream.of("SEP_IRA", "SIMPLE_IRA", "TRADITIONAL_GOVERNMENTAL_457B",
                "ROTH_403B", "ROTH_GOVERNMENTAL_457B").flatMap(type -> {
            var profiles = Stream.<String>builder();
            String primary = "-" + type + "-PRIMARY";
            profiles.add("MI-product" + primary).add("MI-productZero" + primary)
                    .add("MI-productGrow" + primary).add("MI-productTaxFund" + primary)
                    .add("MI-product-" + type + "-SPOUSE");
            if (!type.startsWith("ROTH_")) {
                profiles.add("MI-productRmd" + primary).add("MI-productConvert" + primary);
            }
            if (type.equals("TRADITIONAL_GOVERNMENTAL_457B")) {
                profiles.add("MI-productConvertAvailable" + primary).add("MI-productConvertClosed" + primary);
            }
            return profiles.build();
        });
    }

    @ParameterizedTest
    @MethodSource("specializedProfiles")
    void specializedProfilesUseIdenticalAnnualEvidence(String profile) throws Exception {
        verifyProfile(profile, profile.contains("_IRA-") ? 16 : 20);
    }

    @ParameterizedTest
    @ValueSource(strings = {"MI-couplePrimaryDiesYoung", "MI-couplePrimaryDiesRmd", "MI-coupleSpouseDiesRmdPost",
            "MI-couplePrimaryDiesPension", "MI-couplePrimaryDiesPensionSurv", "MI-coupleSpouseDiesBothPensionSurv",
            "MI-coupleSpouseDiesRmdBen", "MI-couplePrimaryDiesRmdBen", "MI-couplePrimaryDiesBroker",
            "MI-successPrimaryDiesRmdPostReserveOwner-TRADITIONAL_IRA-PRIMARY",
            "MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_IRA-PRIMARY",
            "MI-successPrimaryDiesRmdPostReserveBen-TRADITIONAL_IRA-PRIMARY",
            "MI-successSpouseDiesRmdPostReserveOwner-TRADITIONAL_IRA-SPOUSE",
            "MI-successSpouseDiesRmdPostReserveBen-TRADITIONAL_IRA-SPOUSE"})
    void traditionalSuccession(String profile) throws Exception {
        verifyProfile(profile, 16, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"FL-preRbdOwner", "FL-preRbdBen", "MI-reportedOwner", "MI-reportedBen"})
    void mixedIraSuccession(String profile) throws Exception {
        verifyProfile(profile, 16, true);
    }

    private void verifyProfile(String profile, int schema) throws Exception {
        verifyProfile(profile, schema, false);
    }

    private void verifyProfile(String profile, int schema, boolean succession) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var id = "I01-" + profile;
            var observed = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", observed.get("outcome"), profile);
            var reference = session.controller.getAcceptedProjectionSnapshot();
            assertOff(reference, schema);
            assertEquals(FinancialCalculationMode.BASIC, reference.restoreInputs().getFinancialCalculationMode());
            if (succession) assertSuccession(reference);
            else assertTrue(reference.provenance().endsWith("/NO_FEDERAL_SUCCESSION_REQUIRED"));
            for (var route : List.of("I01null", "I01adv")) {
                var variant = route + "-" + profile;
                var scenario = fixtures.create(variant);
                // Some fixture builders supply their own mode before route overrides.
                if (route.equals("I01null")) {
                    scenario.plan().copyFinancialCalculationModeFrom(fixtures.create("U01-MI-single").plan());
                    assertNull(scenario.plan().getFinancialCalculationMode());
                }
                var comparison = session.observe(variant, scenario);
                assertEquals("CALCULATED", comparison.get("outcome"), () -> variant + " " + comparison.get("msg"));
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertOff(snapshot, schema);
                assertEquals(scenario.plan().getFinancialCalculationMode(), snapshot.restoreInputs().getFinancialCalculationMode());
                assertEquals(CompleteProjectionSnapshot.freeze(scenario.plan()), snapshot.planDocument());
                assertTrue(snapshot.matches(scenario.plan()));
                assertFalse(snapshot.matches(reference.restoreExecutionPlan()));
                assertEquivalent(reference, snapshot);
                if (succession) assertSuccession(snapshot);
                for (var key : List.of("rows", "evidence", "ledgerDigest", "replay")) {
                    assertEquals(observed.get(key), comparison.get(key), key);
                }
            }
        }
    }

    private static void assertSuccession(CompleteProjectionSnapshot snapshot) {
        var accounts = snapshot.annual().accounts();
        if (com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(
                snapshot.restoreInputs().getRothConversionRequest())) {
            assertEquals("INDEPENDENT_STATE_OFF_NIIT_OFF_V1/" + ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY
                    + "/FEDERAL_COMPOSITION_SUPPORTED", snapshot.provenance());
            assertTrue(snapshot.usesFrozenFederalOwnershipForReporting());
            CompatibilityLedger.verifySuccession(snapshot);
            var survivor = snapshot.restoreInputs().getPlanningAssumptions().getDeathScenarioAssumptions()
                    .getDeathScenario() == DeathScenario.PRIMARY_DIES ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
            for (var year : snapshot.annual().years()) {
                var conversions = year.sources().stream().filter(s -> s.destination() != null).toList();
                assertEquals(year.roth().signum(), conversions.size());
                for (var receipt : conversions) {
                    var source = accounts.get(receipt.account().account());
                    var destination = accounts.get(receipt.destination().account());
                    assertEquals(AccountType.TRADITIONAL_IRA, source.type());
                    assertEquals(AccountType.ROTH_IRA, destination.type());
                    assertEquals(survivor, source.owner());
                    assertEquals(survivor, receipt.owner());
                    assertEquals(survivor, destination.owner());
                    assertEquals(year.roth(), receipt.taxable());
                    assertEquals(year.roth(), receipt.gross());
                }
            }
            return;
        }
        boolean mixed = accounts.stream().anyMatch(account -> account.type() == AccountType.ROTH_IRA);
        var product = accounts.getFirst().type();
        var policy = accounts.stream().anyMatch(a -> a.type().requiresExpandedEmployerFederalProfile())
                ? ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY : switch (product) {
            case TRADITIONAL_401K -> ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY;
            case TRADITIONAL_403B -> ProjectionEngine.FEDERAL_ONLY_403B_POLICY;
            case ROLLOVER_IRA -> ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY;
            default -> mixed ? ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY : ProjectionEngine.FEDERAL_ONLY_POLICY;
        };
        var prefix = snapshot.independentFederalNiit() ? "INDEPENDENT_STATE_OFF_NIIT_ON_V2/STRICT_SUCCESSOR/"
                : "INDEPENDENT_STATE_OFF_NIIT_OFF_V1/";
        assertEquals(prefix + policy + "/FEDERAL_COMPOSITION_SUPPORTED", snapshot.provenance());
        CompatibilityLedger.verifySuccession(snapshot);
        assertTrue(snapshot.usesFrozenFederalOwnershipForReporting());
        var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
        var plan = inputs.plan();
        var capability = FederalRetirementCapability.inspect(plan, inputs.governmentRules().rules(), snapshot.independentFederalNiit());
        assertNull(capability.restriction());
        var decision = capability.retirement();
        var assumptions = plan.getPlanningAssumptions();
        assertEquals(assumptions.getDeathScenarioAssumptions().getDeathYear(), decision.year());
        assertEquals(assumptions.getEconomicAssumptions().getSpousalInheritance().treatment(), decision.election());
        var years = snapshot.annual().years();
        var survivor = assumptions.getDeathScenarioAssumptions().getDeathScenario() == DeathScenario.PRIMARY_DIES
                ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var ownership = snapshot.annual().traditionalOwnershipForReporting(snapshot);
        boolean beneficiary = decision.election() == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY;
        var death = years.stream().filter(y -> y.year() == decision.year()).findFirst().orElseThrow();
        if (product == AccountType.ROTH_IRA) {
            var evidence = snapshot.annual().rothSuccession();
            assertEquals(1, evidence.ownAccounts().size());
            assertTrue(evidence.transfers().isEmpty());
            var event = evidence.ownAccounts().getFirst();
            assertEquals(0, event.source().account());
            assertEquals(accounts.getFirst().owner(), event.originalOwner());
            assertNotEquals(survivor, event.originalOwner());
            assertEquals(survivor, event.survivor());
            assertEquals(death.year(), event.modeledDeathYear());
            assertEquals(LocalDate.of(death.year() + 1, 1, 1), event.effectiveDate());
            assertEquals(0, event.openingPrincipal().compareTo(new BigDecimal("500000")));
            assertTrue(snapshot.inheritancePlanningDisclosure().contains(event.effectiveDate().toString()));
            return;
        }
        if (snapshot.annual().rothSuccession() != null && !snapshot.annual().rothSuccession().transfers().isEmpty()) {
            assertExpandedTransfers(snapshot, survivor, beneficiary);
            return;
        }
        if (decision.year() <= 2036) {
            // January 1 deaths through 2036 precede the April 2036 RBD, even for the Post fixtures.
            assertTrue(death.sources().stream().noneMatch(s -> s.successorRmdTreatment() != null
                    || s.successorOrdinaryTreatment() != null));
            boolean bothHaveIras = accounts.stream().allMatch(a -> a.type().requiresIndividualOwnership());
            assertEquals(decision.year() >= 2035 && bothHaveIras, death.rmdDuring().signum() > 0);
        }
        assertEquals(mixed || decision.year() >= 2035, years.getLast().rmdDuring().signum() > 0);
        assertEquals(snapshot.annual().accounts().stream().anyMatch(a -> a.owner() == AccountOwnership.JOINT),
                snapshot.appliesTaxableSurvivorship());
        for (var year : years) {
            assertEquals(0, year.rmdBefore().signum());
            assertEquals(0, year.federalDeduction().compareTo(new BigDecimal(year.year() <= decision.year() ? "32200" : "16100")));
            for (var balance : year.balances()) {
                var account = snapshot.annual().accounts().get(balance.account());
                if (account.owner() == AccountOwnership.JOINT) {
                    if (year.year() < decision.year()) assertNull(balance.taxableSuccession());
                    else assertEquals(survivor, balance.taxableSuccession().survivor());
                } else if (account.type() == AccountType.ROTH_IRA) {
                    assertEquals(survivor, account.owner());
                    assertEquals(0, account.currentBalance().compareTo(balance.endingBalance()));
                } else if (account.owner() != survivor && year.year() > decision.year()) {
                    var successor = ownership.apply(year.year()).get(balance.account());
                    assertEquals(survivor, successor.effectiveRmdRecipient().orElseThrow());
                    assertEquals(beneficiary ? RetirementOwnershipDisposition.Status.ELIGIBLE_SPOUSAL_BENEFICIARY
                            : RetirementOwnershipDisposition.Status.ELIGIBLE_SUCCESSOR_OWNERSHIP, successor.status());
                }
            }
        }
        if (product.isPretaxEmployerPlan()) {
            assertEmployerSuccession(snapshot, decision.year(), survivor, beneficiary);
            return;
        }
        if (mixed) {
            boolean florida = decision.year() == 2034;
            var last = years.getLast();
            assertEquals(new BigDecimal(beneficiary ? (florida ? "19607.59" : "19118.96")
                    : (florida ? "15000.00" : "14806.26")), last.rmdDuring());
            assertEquals(beneficiary ? List.of(0, 1) : List.of(0), last.sources().stream()
                    .filter(s -> s.account() != null).map(s -> s.account().account()).toList());
        }
        if (beneficiary) {
            var obligations = snapshot.annual().beneficiaryIraObligations();
            assertEquals(years.getLast().year() - decision.year(), obligations.size());
            for (var due : obligations) {
                assertEquals(survivor, due.beneficiary());
                assertEquals(decision.year() == 2033 ? 2037 : decision.year() + 1, due.firstDistributionYear());
                if (due.year() < due.firstDistributionYear()) {
                    assertNull(due.divisor());
                    assertEquals(0, due.requiredAmount().signum());
                } else {
                    var divisor = decision.year() == 2034 ? List.of("16.4", "15.6", "14.8").get(due.year() - 2035)
                            : due.year() == 2036 ? "14.1" : "13.3";
                    assertEquals(new BigDecimal(divisor), due.divisor());
                }
                var prior = years.get(due.year() - years.getFirst().year() - 1);
                var account = snapshot.annual().accounts().getFirst().owner() == due.decedent() ? 0 : 1;
                assertEquals(0, prior.balances().get(account).endingBalance().compareTo(due.priorBalance()));
            }
        } else {
            assertNull(snapshot.annual().beneficiaryIraObligations());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void traditionalEmployerSuccession(String product) throws Exception {
        int schema = switch (AccountType.valueOf(product)) {
            case TRADITIONAL_401K -> 17;
            case TRADITIONAL_403B -> 18;
            case TRADITIONAL_GOVERNMENTAL_457B -> 20;
            default -> throw new AssertionError(product);
        };
        for (var owner : List.of("PRIMARY", "SPOUSE")) {
            var prefix = owner.equals("PRIMARY") ? "MI-successPrimaryDies" : "MI-successSpouseDies";
            for (var selection : List.of("RmdLateReserveComboOwner", "RmdLateReserveComboBen", "YoungReserveOwner")) {
                verifyProfile(prefix + selection + "-" + product + "-" + owner, schema, true);
            }
        }
    }

    private static void assertEmployerSuccession(CompleteProjectionSnapshot snapshot, int deathYear,
            AccountOwnership survivor, boolean beneficiary) {
        var annual = snapshot.annual();
        var years = annual.years();
        var death = years.get(deathYear - years.getFirst().year());
        var source = annual.accounts().getFirst();
        assertNotEquals(survivor, source.owner());
        if (beneficiary) {
            assertNull(annual.spousal401kRollovers());
        } else {
            assertEquals(1, annual.spousal401kRollovers().size());
            var rollover = annual.spousal401kRollovers().getFirst();
            assertEquals(0, rollover.source().account());
            assertEquals(survivor, rollover.survivor());
            assertEquals(LocalDate.of(deathYear + 1, 1, 1), rollover.effectiveDate());
            assertEquals(0, new BigDecimal(deathYear == 2027 ? "500000" : "404501.83")
                    .compareTo(rollover.eligibleTransferredBalance()));
        }
        if (deathYear == 2027) {
            assertNull(annual.beneficiary401kObligations());
            return;
        }
        var family = switch (source.type()) {
            case TRADITIONAL_401K -> "401K";
            case TRADITIONAL_403B -> "403B";
            case TRADITIONAL_GOVERNMENTAL_457B -> "457B";
            default -> throw new AssertionError(source.type());
        };
        assertEquals(RetirementOwnershipDisposition.Status.DEATH_YEAR_RECIPIENT,
                annual.traditionalOwnershipForReporting(snapshot).apply(deathYear).getFirst().status());
        var payments = death.sources().stream().filter(s -> s.account() != null).toList();
        assertEquals(List.of(0, 2, 1), payments.stream().map(s -> s.account().account()).toList());
        assertEquals("MODELED_SPOUSAL_DEATH_YEAR_" + family + "_V1", payments.getFirst().successorRmdTreatment().name());
        assertEquals(0, new BigDecimal("20062.68").compareTo(payments.getFirst().gross()));
        assertEquals(0, new BigDecimal("10031.34").compareTo(payments.get(1).gross()));
        assertEquals(1, annual.beneficiary401kObligations().size());
        var due = annual.beneficiary401kObligations().getFirst();
        assertEquals(0, due.source().account());
        assertEquals(survivor, due.beneficiary());
        assertEquals(2038, due.year());
        assertEquals(due.year(), due.firstDistributionYear());
        assertEquals(death.balances().getFirst().endingBalance(), due.priorBalance());
        assertEquals(new BigDecimal("12.6"), due.divisor());
        assertEquals(new BigDecimal("34870.85"), due.requiredAmount());
        var post = years.getLast().sources().stream().filter(s -> s.account() != null).toList();
        assertEquals(List.of(0, beneficiary ? 2 : 0), post.stream().map(s -> s.account().account()).toList());
        assertEquals("MODELED_SPOUSAL_BENEFICIARY_" + family + "_SINGLE_LIFE_V1", post.getFirst().successorRmdTreatment().name());
        assertEquals(0, due.requiredAmount().compareTo(post.getFirst().gross()));
        assertEquals(0, new BigDecimal("9985.74").compareTo(post.getLast().gross()));
        if (beneficiary) assertNull(post.getLast().successorRmdTreatment());
        else assertEquals("MODELED_SPOUSAL_" + family + "_DIRECT_ROLLOVER_V1", post.getLast().successorRmdTreatment().name());
    }

    @ParameterizedTest
    @ValueSource(strings = {"FL-all18Owner", "FL-all18Ben", "FL-all18SpouseDiesOwner", "FL-all18SpouseDiesBen"})
    void expandedEmployerSuccession(String profile) throws Exception {
        verifyProfile(profile, 20, true);
    }

    private static void assertExpandedTransfers(CompleteProjectionSnapshot snapshot,
            AccountOwnership survivor, boolean beneficiary) {
        var annual = snapshot.annual();
        var death = annual.years().getFirst();
        var next = annual.years().getLast();
        assertEquals(18, annual.accounts().stream().map(a -> a.type()).distinct().count());
        assertEquals(2040, death.year());
        assertEquals(0, death.rmdBefore().signum());
        assertEquals(0, new BigDecimal("72000").compareTo(death.rmdDuring()));
        assertEquals(List.of(0, 2, 3, 4, 8), death.sources().stream().map(s -> s.account().account()).toList());
        assertEquals(0, new BigDecimal(beneficiary ? "103405.39" : "92035.59").compareTo(next.rmdDuring()));
        assertEquals(beneficiary ? List.of(0, 2, 3, 4, 5, 8) : List.of(2, 3, 4, 8, 0),
                next.sources().stream().map(s -> s.account().account()).toList());
        assertEquals(beneficiary ? 1 : 0, annual.beneficiaryIraObligations().size());
        var payers = List.of(2, 3, 4, 8);
        assertEquals(payers, annual.beneficiary401kObligations().stream().map(d -> d.source().account()).toList());
        if (beneficiary) assertNull(annual.spousal401kRollovers());
        else assertEquals(payers, annual.spousal401kRollovers().stream().map(r -> r.source().account()).toList());
        for (var due : annual.beneficiary401kObligations()) {
            int index = due.source().account();
            assertEquals(death.balances().get(index).endingBalance(), due.priorBalance());
            assertEquals(new BigDecimal("14.8"), due.divisor());
            assertEquals(survivor, due.beneficiary());
            var receipt = next.sources().stream().filter(s -> s.account().account() == index).findFirst().orElseThrow();
            assertEquals(survivor, receipt.owner());
            assertEquals(0, due.requiredAmount().compareTo(receipt.gross()));
            if (!beneficiary) {
                var event = annual.spousal401kRollovers().get(payers.indexOf(index));
                assertEquals(survivor, event.survivor());
                assertEquals(LocalDate.of(2041, 1, 1), event.effectiveDate());
                assertEquals(0, due.priorBalance().subtract(receipt.gross()).compareTo(event.eligibleTransferredBalance()));
            }
        }

        var positions = snapshot.restoreExecutionPlan().getAccountPortfolio().getAccounts();
        var ira = assertInstanceOf(RothIRA.class, positions.get(6));
        assertEquals(survivor, ira.getOwnership());
        var events = annual.rothSuccession().transfers();
        assertEquals(List.of(7, 11, 12), events.stream().map(r -> r.source().account()).toList());
        var balance = ira.getCurrentBalance();
        for (var event : events) {
            int index = event.source().account();
            var original = assertInstanceOf(RothEmployerAccount.class, positions.get(index));
            var authority = event.authorization();
            assertEquals(original.getSpousalRothRolloverAuthorization(), authority);
            assertEquals(original.getRothRolloverLinkageId(), authority.sourceId());
            assertEquals(ira.getRothRolloverLinkageId(), authority.destinationId());
            assertEquals(original.getOwnership(), authority.deceased());
            assertEquals(survivor, authority.survivor());
            assertEquals(2, authority.version());
            assertEquals(6, event.destination().account());
            assertEquals(LocalDate.of(2041, 1, 1), event.effectiveDate());
            assertEquals(0, death.balances().get(index).endingBalance().compareTo(event.amount()));
            assertEquals(0, next.balances().get(index).endingBalance().signum());
            assertEquals(0, balance.compareTo(event.destinationOpeningPrincipal()));
            balance = balance.add(event.amount());
            assertEquals(0, balance.compareTo(event.destinationAfterCredit()));
        }
        assertEquals(0, new BigDecimal("575000").compareTo(balance));
        assertEquals(0, balance.compareTo(next.balances().get(6).endingBalance()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"FL-cutoff", "MI-scheduledOwner", "MI-scheduledBen", "FL-funded",
            "MI-couplePrimaryDiesRmdConvertSched", "MI-couplePrimaryDiesRmdConvertSchedBen",
            "MI-coupleSpouseDiesRmdConvertSched", "MI-coupleSpouseDiesRmdConvertSchedBen",
            "MI-couplePrimaryDiesFullNoBenefitSchedOwner", "MI-coupleSpouseDiesFullNoBenefitSchedBen",
            "MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen"})
    void scheduledSurvivorConversion(String profile) throws Exception {
        verifyProfile(profile, 16, true);
    }

    static Stream<String> sepSimpleSuccessionProfiles() {
        return Stream.of("SEP_IRA", "SIMPLE_IRA").flatMap(T01FederalDispatchTest::reserveProfiles);
    }

    static Stream<String> rolloverProfiles() {
        return reserveProfiles("ROLLOVER_IRA");
    }

    static Stream<String> originalRothProfiles() {
        return Stream.concat(reserveProfiles("ROTH_IRA"), Stream.of(
                "MI-successPrimaryDiesRmdLateReserveComboOwner-ROTH_IRA-PRIMARY",
                "MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY"));
    }

    @ParameterizedTest
    @MethodSource("originalRothProfiles")
    void originalRothSuccession(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var young = profile.contains("Young");
        var combo = profile.contains("Combo");
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var legacy = "L01-" + profile;
            var observed = session.observe(legacy, fixtures.create(legacy));
            assertEquals("CALCULATED", observed.get("outcome"));
            var oracle = session.controller.getAcceptedProjectionSnapshot();
            var independent = "I01-" + profile;
            var actual = session.observe(independent, fixtures.create(independent));
            assertEquals("CALCULATED", actual.get("outcome"));
            for (var key : List.of("rows", "ledgerDigest", "replay")) {
                assertEquals(observed.get(key), actual.get(key), key);
            }
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(oracle.summary(), snapshot.summary());
            assertEquals(oracle.inheritancePlanningDisclosure(), snapshot.inheritancePlanningDisclosure());
            assertEquals(oracle.taxableSurvivorshipDisclosure(), snapshot.taxableSurvivorshipDisclosure());
            assertEquals(oracle.annual().rothSuccession(), snapshot.annual().rothSuccession());
            var cash = new BigDecimal("200000");
            var ira = new BigDecimal(combo ? "250000" : "0");
            var periods = List.of("24.6", "23.7", "22.9", "22.0");
            for (var year : snapshot.annual().years()) {
                var minimum = combo && year.year() >= 2035 ? ira.divide(new BigDecimal(periods.get(year.year() - 2035)),
                        2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
                var premiums = young ? BigDecimal.ZERO : new BigDecimal(year.year() < (combo ? 2037 : 2036)
                        ? "4869.60" : "2434.80");
                ira = ira.subtract(minimum);
                cash = cash.subtract(new BigDecimal("30000")).subtract(premiums).add(minimum);
                assertEquals(0, minimum.compareTo(year.rmdDuring()));
                assertEquals(0, minimum.compareTo(year.agi()));
                assertEquals(0, year.federalTax().signum());
                assertEquals(0, year.taxFunding().signum());
                assertEquals(0, new BigDecimal("500000").compareTo(year.balances().getFirst().endingBalance()));
                assertEquals(0, cash.compareTo(year.balances().get(1).endingBalance()));
                if (combo) assertEquals(0, ira.compareTo(year.balances().get(2).endingBalance()));
                assertEquals(0, cash.add(ira).add(new BigDecimal("500000")).compareTo(year.ending()));
            }
        }
        verifyProfile(profile, 16, true);
    }

    private static Stream<String> reserveProfiles(String type) {
        return Stream.of(
                "MI-successPrimaryDiesRmdPostReserveOwner-" + type + "-PRIMARY",
                "MI-successPrimaryDiesYoungReserveOwner-" + type + "-PRIMARY",
                "MI-successPrimaryDiesRmdPostReserveBen-" + type + "-PRIMARY",
                "MI-successSpouseDiesRmdPostReserveOwner-" + type + "-SPOUSE",
                "MI-successSpouseDiesRmdPostReserveBen-" + type + "-SPOUSE");
    }

    @ParameterizedTest
    @MethodSource("rolloverProfiles")
    void originalRolloverSuccession(String profile) throws Exception {
        verifyProfile(profile, 16, true);
    }

    @ParameterizedTest
    @MethodSource("sepSimpleSuccessionProfiles")
    void sepSimpleSuccession(String profile) throws Exception {
        verifyProfile(profile, 16, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void currentRoleRoundTripAndFalseEvidenceRejection(String route) throws Exception {
        verifyHistory(route + "-MI-singleRmdConvertBroker", 16, "g1a");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "I01null-MI-productRmd-SEP_IRA-PRIMARY",
            "I01-MI-productConvert-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-productConvertAvailable-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01null-MI-product-ROTH_403B-SPOUSE",
            "I01adv-MI-productGrow-ROTH_GOVERNMENTAL_457B-PRIMARY"
    })
    void specializedHistory(String id) throws Exception {
        verifyHistory(id, id.contains("_IRA-") ? 16 : 20, "g1b");
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null-MI-couplePrimaryDiesYoung",
            "I01adv-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "I01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY"})
    void successionHistory(String id) throws Exception {
        verifyHistory(id, 16, "g1c");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "I01adv-MI-reportedBen",
            "I01null-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY",
            "I01adv-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY",
            "I01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY"})
    void mixedAndEmployerHistory(String id) throws Exception {
        verifyHistory(id, id.contains("401K") ? 17 : id.contains("403B") ? 18 : 16, "g1d");
    }

    @Test
    void youngEmployerLegacyInput() throws Exception {
        verifyLegacyInputs("L01-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_403B-PRIMARY", "g1d", 2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv-MI-successPrimaryDiesYoungReserveOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01adv-FL-all18Owner", "I01-FL-all18SpouseDiesBen"})
    void expandedEmployerHistory(String id) throws Exception {
        verifyHistory(id, 20, "g1e");
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv-FL-cutoff", "I01-MI-scheduledBen", "I01null-MI-coupleSpouseDiesRmdConvertSched",
            "I01adv-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY"})
    void finalSuccessionHistory(String id) throws Exception {
        verifyHistory(id, 16, "g1f");
    }

    private void verifyHistory(String id, int schema, String phase) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var scenario = fixtures.create(id);
            if (phase.equals("g1e") && id.contains("Young")) {
                // Drive actual successor spending and tax funding after the death year.
                scenario.plan().getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("60000"));
            }
            var observation = session.observe(id, scenario);
            assertEquals("CALCULATED", observation.get("outcome"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertOff(snapshot, schema);
            assertTrue(session.controller.blocksFreshBasicAnalysis());
            if (phase.equals("g1d") || phase.equals("g1e") || phase.equals("g1f")) {
                assertSuccession(snapshot);
                if (id.startsWith("I01null")) assertNull(snapshot.restoreInputs().getFinancialCalculationMode());
            }

            var altered = snapshot.restoreExecutionPlan();
            var positions = altered.getAccountPortfolio().getAccounts();
            // Keep opening RMD evidence valid so replay reaches the annual comparison.
            (positions.getFirst().getOpeningRmdAccountData() == null ? positions.getFirst() : positions.getLast())
                    .deposit(BigDecimal.ONE);
            var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
            var forged = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    CompleteProjectionSnapshot.freeze(altered), inputs.governmentRules(), null).document();
            assertNotEquals(snapshot.inputsDocument(), forged);
            assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                    snapshot.version(), snapshot.id(), snapshot.owner(), snapshot.sourcePlanId(), snapshot.acceptedAt(),
                    forged, CompleteProjectionSnapshot.digest(forged), snapshot.provenance(), snapshot.annual(),
                    snapshot.nonInvestable(), snapshot.summary(), snapshot.people()));
            assertSame(snapshot, session.controller.getAcceptedProjectionSnapshot());
            StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
            if (phase.equals("g1c")) {
                assertSuccession(snapshot);
                assertSuccession(session.controller.getAcceptedProjectionSnapshot());
            } else if (phase.equals("g1d") || phase.equals("g1e") || phase.equals("g1f")) {
                var edited = session.controller.getAcceptedProjectionSnapshot();
                assertOff(edited, schema);
                assertTrue(edited.usesFrozenFederalOwnershipForReporting());
                CompatibilityLedger.verifySuccession(edited);
            }
            if (Boolean.getBoolean("aledrix." + phase + ".fixtures")) {
                var folder = Files.createDirectories(Path.of("target", "b2" + phase, "windows"));
                var file = folder.resolve(id + ".json");
                assertFalse(Files.exists(file), "Use a fresh fixture directory");
                session.controller.saveAs(file);
                session.controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                session.controller.newPlan();
                session.controller.open(file);
                session.controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(snapshot.id(), session.controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
                assertOff(session.controller.getAcceptedProjectionSnapshot(), schema);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"L01-MI-productRmd-SEP_IRA-PRIMARY", "L03-MI-product-SIMPLE_IRA-PRIMARY",
            "L03-MI-product-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY", "L01-MI-product-ROTH_403B-SPOUSE",
            "L03-MI-product-ROTH_GOVERNMENTAL_457B-PRIMARY"})
    void specializedLegacyInputs(String id) throws Exception {
        verifyLegacyInputs(id, "g1b", id.startsWith("L01") ? 2 : id.contains("SIMPLE") ? 6 : id.contains("TRADITIONAL") ? 7 : 8);
    }

    @ParameterizedTest
    @ValueSource(strings = {"L01-MI-couplePrimaryDiesYoung",
            "L03-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "L01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY"})
    void successionLegacyInputs(String id) throws Exception {
        verifyLegacyInputs(id, "g1c", id.startsWith("L01") ? 2 : 6);
    }

    private void verifyLegacyInputs(String id, String phase, int version) throws Exception {
        var fixture = new CompatibilityFixtures(directory).create(id);
        var folder = Boolean.getBoolean("aledrix." + phase + ".fixtures")
                ? Files.createDirectories(Path.of("target", "b2" + phase, "windows")) : directory;
        var file = folder.resolve(id + ".json");
        assertFalse(Files.exists(file), "Use a fresh fixture directory");
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        repository.save(fixture.plan(), file);
        var reopened = repository.load(file);
        assertEquals(CompleteProjectionSnapshot.freeze(fixture.plan()), CompleteProjectionSnapshot.freeze(reopened));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, new CompatibilityFixtures.Scenario(reopened, false));
            assertEquals("CALCULATED", result.get("outcome"), id);
            var role = session.controller.getAcceptedProjectionSnapshot();
            assertFalse(role.independentTaxPolicy());
            assertEquals(version, role.version());
            if (phase.equals("g1c") || phase.equals("g1d")) CompatibilityLedger.verifySuccession(role);
            for (var year : role.restoreProjection().getYears()) {
                assertEquals(id.startsWith("L03"), year.getIncomeSources().stream().anyMatch(s -> s.niit().isPresent()));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02null-MI-successSpouseDiesRmdPostReserveBen-SIMPLE_IRA-SPOUSE",
            "I02-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY",
            "I02bas-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY",
            "I02-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY",
            "I02null-MI-successSpouseDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-SPOUSE"})
    void strictSuccessorRetainsPayersMinimaAndHistory(String id) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var scenario = new CompatibilityFixtures(directory).create(id);
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(10, snapshot.version());
            assertTrue(snapshot.independentFederalNiit());
            var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
            assertEquals(IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR, inputs.scope());
            assertNotNull(inputs.beneficiaryRules());
            assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    inputs.planDocument(), inputs.governmentRules(), inputs.niitRules(), null, inputs.scope(), null));
            assertSuccession(snapshot);
            StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas", "I02null"})
    void strictNiitSepMatchesTheApprovedFederalOracle(String route) throws Exception {
        var id = route + "-MI-product-SEP_IRA-PRIMARY";
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var fixtures = new CompatibilityFixtures(directory);
            var scenario = fixtures.create(id);
            if (route.endsWith("null")) {
                scenario.plan().copyFinancialCalculationModeFrom(fixtures.create("U01-MI-single").plan());
            }
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            assertEquals(4, result.get("authority"));
            assertEquals(16, result.get("schema"));
            assertEquals("fbafa0a141b2c7a55ab7a440de1bdd958347ef98782fd9ea79aa8cc34f7e1a47", result.get("ledgerDigest"));
            assertEquals("c2285d3f838978313cae56436b81ca13a41fbbde47a44db0b086c7a17f449bb5", result.get("replay"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(scenario.plan().getFinancialCalculationMode(), snapshot.restoreInputs().getFinancialCalculationMode());
            for (var year : snapshot.restoreProjection().getYears()) {
                assertTrue(year.stateLocalTaxesDisabled());
                var receipts = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).toList();
                assertEquals(1, receipts.size());
                assertNull(receipts.getFirst().boundedExclusions());
                assertEquals(0, receipts.getFirst().tax().signum());
                assertEquals(0, new BigDecimal("1945.654461794961326080").compareTo(year.getFederalIncomeTax()));
                assertEquals(0, new BigDecimal("1945.6538482913443840").compareTo(year.getTaxFundingWithdrawal()));
                assertEquals(0, new BigDecimal("2434.80").compareTo(year.getAnnualMedicarePremium()));
            }
            if (route.equals("I02")) StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01-MI-singleBroker", "I01null-MI-singleBroker", "I01adv-MI-singleBroker",
            "I01null-MI-product-SEP_IRA-PRIMARY", "I01adv-MI-product-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-product-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY"})
    void ordinaryFundingAndOpeningEvidenceRemainMandatory(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var shortage = fixtures.create(id);
            shortage.plan().getAccountPortfolio().getAccounts().forEach(a -> a.setCurrentBalance(BigDecimal.ZERO));
            session.controller.newPlan(shortage.plan());
            var run = session.controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.INSUFFICIENT_FUNDS,
                    session.controller.finishControlledArkansasProjection(run));
            assertEquals(2026, session.controller.getCurrentFundingFailure().orElseThrow().calendarYear());
            assertNull(session.controller.getAcceptedProjectionSnapshot());
        }

        var plan = fixtures.create(id).plan();
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1945, 1, 1));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var missing = assertThrows(IllegalStateException.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(missing.getMessage().startsWith("Opening RMD information is required"));
        plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2025, new BigDecimal("500000"), BigDecimal.ZERO));
        var wrongYear = assertThrows(IllegalStateException.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(wrongYear.getMessage().contains("is for 2025, but the projection starts in 2026"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"})
    void expandedEmployerDoesNotAuthorizeOpeningInheritedObligations(String type) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        for (var route : List.of("I01", "I01null", "I01adv")) {
            var plan = fixtures.create(route + "-MI-product-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY").plan();
            var other = fixtures.create(route + "-MI-product-" + type + "-PRIMARY").plan();
            plan.getAccountPortfolio().addAccount(other.getAccountPortfolio().getAccounts().getFirst());
            var worker = new ProjectionEngine();
            assertEquals(FederalRetirementDecision.Status.FEDERAL_COMPOSITION_UNSUPPORTED,
                    worker.federalOnlyRetirementDecision(plan).status());
            var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                    () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
            assertEquals(SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, refusal.reason());
            assertTrue(refusal.detail().contains("inherited opening account"));
        }
    }

    @Test
    void authenticBrokerageControlsKeepTheirOriginalReceiptPolicies() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var route : List.of("U01", "L01", "L03")) {
                var id = route + "-MI-singleBroker";
                var observed = session.observe(id, fixtures.create(id));
                assertEquals("CALCULATED", observed.get("outcome"));
                var role = session.controller.getAcceptedProjectionSnapshot();
                boolean advanced = route.equals("L03");
                assertFalse(role.independentTaxPolicy());
                assertEquals(advanced ? 9 : 2, role.version());
                assertEquals(switch (route) {
                    case "U01" -> "ed72271c6486aaa4eb592f51ae3dc527f411fbc9c33738e70d47264bb21d7ecf";
                    case "L01" -> "d5656338b4e3ab69f0848dd50784e272446d29155bd22c03548ab05d871ecbe4";
                    default -> "932d795fb426745357bacd05dfe46d8e03a447fe6b2ce9e5f2e9aee21336dcdf";
                }, observed.get("evidence"));
                for (var year : role.restoreProjection().getYears()) {
                    var receipts = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
                    assertEquals(advanced ? 1 : 0, receipts.size());
                    if (advanced) assertTrue(receipts.getFirst().boundedExclusions().brokerage());
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void rawProvenanceCannotAuthorizeJointCashOrUnprovenSuccession(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var single = fixtures.create(route + "-MI-singleBroker").plan();
        single.getAccountPortfolio().addAccount(new CheckingAccount("Joint", AccountOwnership.JOINT, BigDecimal.ONE));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var invalid = assertThrows(IllegalArgumentException.class,
                () -> IndependentTaxProjection.executeFrozen(single, rules, null));
        assertTrue(invalid.getMessage().contains("Joint accounts require a spouse"));

        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var profile : List.of("missingElection", "coupleSpouseDiesRmdConvertBen", "couplePrimaryDiesOldRmd")) {
                var id = route + "-MI-" + profile;
                var observed = session.observe(id, fixtures.create(id));
                assertEquals("EXPECTED_REFUSAL", observed.get("outcome"), id);
                assertNull(session.controller.getAcceptedProjectionSnapshot());
                if (route.equals("I01")) {
                    var reason = switch (profile) {
                        case "missingElection" -> "Review the spousal inheritance election";
                        case "coupleSpouseDiesRmdConvertBen" -> "supported version-1 schedule";
                        case "couplePrimaryDiesOldRmd" -> "1960-or-later cohort";
                        default -> throw new AssertionError(profile);
                    };
                    assertTrue(observed.get("msg").toString().contains(reason), id);
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null-MI-couplePrimaryDiesYoung",
            "I01adv-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "I01-MI-successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY",
            "I01null-MI-coupleSpouseDiesRmdConvertSched", "I01adv-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I01adv-MI-singleBroker", "I01null-MI-productRmd-SEP_IRA-PRIMARY",
            "I01adv-MI-product-ROTH_403B-SPOUSE"})
    void cancellationAndLateCompletionCannotReplaceTheAcceptedResult(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            assertEquals("CALCULATED", session.observe(id, fixtures.create(id)).get("outcome"));
            var controller = session.controller;
            var accepted = controller.getAcceptedProjectionSnapshot();
            var cancelled = controller.beginIndependentTaxProjection();
            cancelled.cancel();
            cancelled.completion().handle((work, failure) -> null).toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(cancelled));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            var stale = controller.beginIndependentTaxProjection();
            stale.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            controller.getCurrentPlan().getAccountPortfolio().getAccounts().getLast().deposit(BigDecimal.ONE);
            controller.markModified();
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(stale));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        }
    }

    private static void assertEquivalent(CompleteProjectionSnapshot reference, CompleteProjectionSnapshot actual) {
        assertNotEquals(reference.inputDigest(), actual.inputDigest());
        assertEquals(reference.annual(), actual.annual());
        assertEquals(reference.nonInvestable(), actual.nonInvestable());
        assertEquals(reference.summary(), actual.summary());
        assertEquals(reference.people(), actual.people());
        assertEquals(reference.provenance(), actual.provenance());
        assertEquals(reference.inheritancePlanningDisclosure(), actual.inheritancePlanningDisclosure());
        assertEquals(reference.taxableSurvivorshipDisclosure(), actual.taxableSurvivorshipDisclosure());
        assertEquals(reference.rothSchedulingDisclosure(), actual.rothSchedulingDisclosure());
        assertEquals(CompatibilityLedger.capture(reference), CompatibilityLedger.capture(actual));
    }

    private static CompleteProjectionSnapshot accepted(TaxCompatibilityTest.Session session,
            CompatibilityFixtures fixtures, String id, String fingerprint) throws Exception {
        var scenario = fixtures.create(id);
        var plan = scenario.plan();
        var document = CompleteProjectionSnapshot.freeze(plan);
        var observed = session.observe(id, scenario);
        assertEquals(fingerprint, observed.get("fingerprint"), id);
        assertEquals("CALCULATED", observed.get("outcome"), () -> id + " " + observed.get("msg"));
        assertEquals("033c71d758e33372613fc74bcddc98a939fdf4ea51d073305fddb3112c9e5bac", observed.get("replay"));
        var snapshot = session.controller.getAcceptedProjectionSnapshot();
        assertOff(snapshot);
        assertEquals(document, snapshot.planDocument());
        assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
        var history = TaxPolicyResolution.historical(snapshot);
        var intent = TaxPolicyResolution.fresh(plan, false);
        assertEquals(intent.rawMode(), history.rawMode());
        assertEquals(intent.independent(), history.independent());
        var options = history.independent().orElseThrow().options();
        assertEquals(StateIncomeTaxMode.OFF, options.stateMode());
        assertEquals(NiitCalculationMode.OFF, options.niitMode());
        return snapshot;
    }

    private static void assertOff(CompleteProjectionSnapshot snapshot) {
        assertOff(snapshot, 16);
    }

    private static void assertOff(CompleteProjectionSnapshot snapshot, int schema) {
        assertEquals(4, snapshot.version());
        assertEquals(schema, snapshot.annual().schemaVersion());
        var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
        assertEquals(snapshot.inputsDocument(), inputs.document());
        assertEquals(BasicEstimatedGovernmentRules.captureBundled().sha256(), inputs.governmentRules().sha256());
        assertNull(inputs.niitRules());
        assertNull(inputs.scope());
        assertEquals("State income tax: OFF | NIIT: Not Modeled", snapshot.independentTaxDisclosure());
        for (var year : snapshot.restoreProjection().getYears()) {
            assertTrue(year.stateLocalTaxesDisabled());
            assertTrue(year.stateTaxCalculation().isEmpty());
            assertTrue(year.basicEstimatedStateTax().isEmpty());
            assertTrue(year.arkansasValidationTax().isEmpty());
            assertEquals(0, year.getStateIncomeTax().signum());
            assertTrue(year.getIncomeSources().stream().noneMatch(s ->
                    s.niit().isPresent() || s.calculationMode().isPresent()));
        }
    }
}
