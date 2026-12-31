package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.Annual;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;

import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;
import static org.junit.jupiter.api.Assertions.*;

/** Independent worksheets for the paired, zero-growth, fully pretax IRA fixtures. */
final class DirectIraOracles {
    private DirectIraOracles() { }

    static void verifyScheduled(String profile, CompleteProjectionSnapshot saved) {
        boolean beneficiary = profile.endsWith("Ben");
        var survivor = profile.contains("SpouseDies") ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var history = saved.annual();
        var state = saved.restoreInputs().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        assertEquals(4, saved.version());
        assertEquals(saved.federalOnly() ? 16 : saved.independentEstimator() ? 21 : 9, history.schemaVersion());
        assertTrue(saved.federalSuccessionApplied());
        assertTrue(saved.rothSchedulingDisclosure().contains("only the survivor's own RMDs"));
        assertTrue(saved.rothConversionDisclosure().contains("original sources $40,000.00"));
        assertNull(history.rothSuccession());
        assertEquals(2, history.years().size());
        assertEquals(4, history.accounts().size());
        assertNotEquals(survivor, history.accounts().getFirst().owner());
        CompatibilityLedger.verifySuccession(saved);
        var replay = saved.restoreProjection().getYears();
        for (int i = 0; i < 2; i++) {
            var row = history.years().get(i);
            var year = replay.get(i);
            assertEquals(2040 + i, row.year());
            var rmd = n(i == 0 ? "40000" : beneficiary ? "42666.67" : "0");
            equal(rmd, row.rmd());
            equal(ZERO, row.rmdBefore());
            equal(rmd, row.rmdDuring());
            equal(rmd, row.settlement().projectedPeriodRmdCash());
            if (i == 1 && beneficiary) {
                var obligation = year.beneficiaryIraRmd();
                assertEquals(survivor, obligation.beneficiary());
                assertEquals(2041, obligation.firstDistributionYear());
                equal(n("768000"), obligation.priorBalance());
                equal(n("18"), obligation.divisor());
                equal(rmd, obligation.requiredAmount());
            } else assertNull(year.beneficiaryIraRmd());
            if (rmd.signum() > 0) {
                var receipt = row.sources().getFirst();
                assertEquals(IncomeSourceAttribution.Kind.RMD, receipt.kind());
                assertEquals(0, receipt.account().account());
                assertNotNull(receipt.successorRmdTreatment());
                assertEquals(survivor, receipt.owner());
                equal(rmd, receipt.gross());
            }
            var transfers = row.sources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).toList();
            assertEquals(1, transfers.size());
            var conversion = transfers.getFirst();
            assertEquals(survivor, conversion.owner());
            assertEquals(1, conversion.account().account());
            assertEquals(3, conversion.destination().account());
            assertEquals(survivor, history.accounts().get(3).owner());
            equal(n("20000"), conversion.gross());
            equal(conversion.gross(), conversion.taxable());
            equal(conversion.gross(), row.requestedRoth());
            equal(row.requestedRoth(), row.roth());
            equal(row.roth(), survivor == AccountOwnership.PRIMARY ? row.primaryRoth() : row.spouseRoth());
            equal(ZERO, year.getRothConversionShortfall());
            equal(n(i == 0 ? "80000" : "60000"), row.balances().get(1).endingBalance());
            equal(n(i == 0 ? "30000" : "50000"), row.balances().get(3).endingBalance());
            equal(rmd.add(row.roth()), row.agi());
            equal(row.agi(), row.medicare().magi());
            assertEquals(1, row.medicare().participants());
            equal(n("2434.80"), row.medicare().total());
            equal(row.medicare().total(), row.settlement().medicarePremiums());
            equal(row.federalTax().add(row.stateTax()), row.settlement().incomeTaxes());
            equal(row.taxFunding(), row.settlement().taxFundingWithdrawal());
            equal(federal(row.agi(), i == 0, ZERO), row.federalTax());
            var expected = row.beginning().subtract(row.medicare().total()).subtract(row.settlement().incomeTaxes());
            assertTrue(expected.subtract(row.ending()).abs().compareTo(n(".01")) <= 0, row::toString);
            if (history.schemaVersion() == 9) {
                assertFalse(year.stateLocalTaxesDisabled());
                assertEquals(state, row.state().jurisdiction());
                assertEquals(StateTaxCalculationStatus.CALCULATED, row.state().status());
                equal(row.stateTax(), row.state().incomeTax());
                var recipients = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
                recipients.put(survivor, row.agi());
                verifyState(state, row, false, i == 0, row.roth(), recipients);
            }
        }
    }

    static void verify(String profile, CompleteProjectionSnapshot saved) {
        boolean young = profile.contains("Young");
        boolean beneficiary = profile.endsWith("Ben");
        boolean primaryDies = profile.contains("PrimaryDies");
        int death = young ? 2027 : profile.contains("Post") ? 2036 : 2035;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var history = saved.annual();
        boolean detailed = !saved.federalOnly() && !saved.independentEstimator();
        var state = saved.restoreInputs().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        assertEquals(4, saved.version());
        assertEquals(detailed ? (young ? 8 : 9) : saved.independentEstimator() ? 21 : 16, history.schemaVersion());
        assertTrue(saved.federalSuccessionApplied());
        assertTrue(saved.usesFrozenFederalOwnershipForReporting());
        assertEquals(young && !beneficiary, saved.appliesOwnerAccessibleSuccessors());
        assertTrue(saved.inheritancePlanningDisclosure().contains(beneficiary ? "SPOUSE AS BENEFICIARY" : "SPOUSE AS OWNER"));
        assertFalse(saved.inheritancePlanningDisclosure().contains("Florida Basic"));
        assertNull(history.spousal401kRollovers());
        assertNull(history.beneficiary401kObligations());
        assertNull(history.rothSuccession());
        assertEquals(2, history.accounts().size());
        assertEquals(4, history.years().size());
        CompatibilityLedger.verifySuccession(saved);
        var years = saved.restoreProjection().getYears();
        for (int index = 0; index < years.size(); index++) {
            var year = years.get(index);
            var row = history.years().get(index);
            int when = row.year();
            boolean joint = when <= death;
            assertEquals((young ? 2026 : 2034) + index, when);
            assertEquals(when, year.getCalendarYear());
            assertEquals(joint ? "MARRIED_FILING_JOINTLY" : "SINGLE", row.medicare().bracket().filingStatus().name());
            int covered = young ? 0 : when < death ? 2 : 1;
            assertEquals(covered, row.medicare().participants());
            equal(n("2434.80").multiply(BigDecimal.valueOf(covered)), row.medicare().total());
            equal(row.medicare().total(), row.settlement().medicarePremiums());
            equal(row.agi(), row.medicare().magi());
            equal(ZERO, row.roth());
            equal(ZERO, row.rmdBefore());
            equal(row.rmd(), row.rmdDuring());
            equal(row.rmd(), row.settlement().projectedPeriodRmdCash());
            equal(n("30000"), row.expenses());
            equal(row.federalTax().add(row.stateTax()), row.settlement().incomeTaxes());
            equal(row.taxFunding(), row.settlement().taxFundingWithdrawal());
            equal(row.withdrawal(), row.rmd().add(row.settlement().spendingWithdrawal()).add(row.taxFunding()));
            var total = row.balances().stream().map(RetainedProjectionSnapshot.Balance::endingBalance)
                    .reduce(row.retainedEnding(), BigDecimal::add);
            equal(saved.independentEstimator() ? total : cents(total), row.ending());
            var expected = row.beginning().subtract(row.expenses()).subtract(row.medicare().total())
                    .subtract(row.federalTax()).subtract(row.stateTax());
            assertTrue(expected.subtract(total).abs().compareTo(n(".01")) <= 0, row::toString);
            var original = ZERO;
            var recipients = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
            var rmd = ZERO;
            for (var receipt : row.sources()) {
                assertNull(receipt.niit());
                assertNull(receipt.calculationMode());
                if (receipt.account() == null) continue;
                var owner = history.accounts().get(receipt.account().account()).owner();
                assertEquals(when < death ? owner : survivor, receipt.owner());
                if (when == death) assertEquals(survivor, owner);
                assertEquals(owner != receipt.owner(), receipt.successorOrdinaryTreatment() != null
                        || receipt.successorRmdTreatment() != null);
                equal(receipt.gross(), receipt.taxable());
                recipients.merge(receipt.owner(), receipt.gross(), BigDecimal::add);
                if (receipt.kind() == IncomeSourceAttribution.Kind.RMD) rmd = rmd.add(receipt.gross());
                if (owner == receipt.owner()) original = original.add(receipt.gross());
            }
            equal(row.agi(), recipients.values().stream().reduce(ZERO, BigDecimal::add));
            equal(row.rmd(), rmd);
            verifyMinimum(history, index, year, death, primaryDies, beneficiary);
            if (detailed) {
                equal(federal(row.agi(), joint, ZERO), row.federalTax());
                assertFalse(year.stateLocalTaxesDisabled());
                assertEquals(state, row.state().jurisdiction());
                assertEquals(StateTaxCalculationStatus.CALCULATED, row.state().status());
                equal(row.stateTax(), row.state().incomeTax());
                verifyState(state, row, young, joint, original, recipients);
            }
        }
    }

    private static void verifyMinimum(RetainedProjectionSnapshot history, int index,
            com.daviddunn.retirementplanner.domain.projection.ProjectionYear year, int death,
            boolean primaryDies, boolean beneficiary) {
        var row = history.years().get(index);
        int when = row.year();
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        if (when < 2035) {
            equal(ZERO, row.rmd());
        } else {
            var previous = history.years().get(index - 1).balances();
            var own = previous.get(primaryDies ? 1 : 0).endingBalance();
            var other = previous.get(primaryDies ? 0 : 1).endingBalance();
            var divisor = n(when == 2035 ? "24.6" : when == 2036 ? "23.7" : "22.9");
            var minimum = own.divide(divisor, 2, HALF_UP);
            if (when < death) {
                minimum = minimum.add(other.divide(divisor, 2, HALF_UP));
            } else if (when > death && beneficiary) {
                var obligation = year.beneficiaryIraRmd();
                assertEquals(death + 1, obligation.firstDistributionYear());
                assertEquals(survivor, obligation.beneficiary());
                equal(other, obligation.priorBalance());
                equal(n(when == 2036 ? "14.1" : "13.3"), obligation.divisor());
                equal(other.divide(obligation.divisor(), 2, HALF_UP), obligation.requiredAmount());
                minimum = minimum.add(obligation.requiredAmount());
            } else if (when > death) {
                minimum = own.add(other).divide(divisor, 2, HALF_UP);
            }
            equal(minimum, row.rmd());
        }
    }

    static void verifyOriginalRoth(String profile, CompleteProjectionSnapshot saved) {
        boolean mixed = profile.contains("Full");
        boolean pensions = mixed && !profile.contains("NoPen");
        boolean beneficiary = profile.endsWith("Ben");
        boolean primaryDies = profile.contains("PrimaryDies");
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var history = saved.annual();
        var state = saved.restoreInputs().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        assertEquals(4, saved.version());
        assertEquals(saved.federalOnly() ? 16 : saved.independentEstimator() ? 21 : 22, history.schemaVersion());
        assertEquals(mixed ? 6 : 4, history.accounts().size());
        assertEquals(4, history.years().size());
        assertNull(history.beneficiary401kObligations());
        assertNull(history.spousal401kRollovers());
        assertTrue(history.rothSuccession().transfers().isEmpty());
        assertEquals(1, history.rothSuccession().ownAccounts().size());
        var event = history.rothSuccession().ownAccounts().getFirst();
        int destination = (mixed ? 4 : 2) + (primaryDies ? 1 : 0);
        assertEquals(destination ^ 1, event.source().account());
        assertEquals(deceased, event.originalOwner());
        assertEquals(survivor, event.survivor());
        assertEquals(2035, event.modeledDeathYear());
        assertEquals(java.time.LocalDate.of(2036, 1, 1), event.effectiveDate());
        equal(n("50000"), event.openingPrincipal());
        assertTrue(saved.rothConversionDisclosure().contains("original sources $75,000.00"));
        CompatibilityLedger.verifySuccession(saved);
        var replay = saved.restoreProjection().getYears();
        for (int i = 0; i < 4; i++) {
            var row = history.years().get(i);
            boolean before = i == 0;
            boolean joint = i < 2;
            assertEquals(2034 + i, row.year());
            var year = replay.get(i);
            verifyMinimum(history, i, year, 2035, primaryDies, beneficiary);
            equal(ZERO, row.rmdBefore());
            equal(row.rmd(), row.rmdDuring());
            equal(row.rmd(), row.settlement().projectedPeriodRmdCash());
            equal(n(before ? "0" : "25000"), row.requestedRoth());
            equal(row.requestedRoth(), row.roth());
            equal(row.roth(), primaryDies ? row.spouseRoth() : row.primaryRoth());
            equal(ZERO, primaryDies ? row.primaryRoth() : row.spouseRoth());
            equal(n("50000"), row.balances().get(event.source().account()).endingBalance());
            equal(n("50000").add(n("25000").multiply(BigDecimal.valueOf(i))), row.balances().get(destination).endingBalance());
            var recipients = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
            var expectedPensions = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
            if (pensions) {
                expectedPensions.put(survivor, n("36000"));
                expectedPensions.put(deceased, n(before ? "36000" : "18000"));
            }
            var social = mixed ? n(before ? "33048" : "18360") : ZERO;
            if (mixed) {
                equal(social, row.socialSecurity().householdBenefit());
                equal(n("100000"), row.balances().get(2).endingBalance());
                equal(n(pensions ? "100000" : "98178.40"), row.balances().get(3).endingBalance());
                for (int position : new int[]{2, 3}) {
                    var authority = row.balances().get(position).taxableSuccession();
                    if (before) assertNull(authority);
                    else {
                        assertEquals(survivor, authority.survivor());
                        assertEquals(2035, authority.deathYear());
                    }
                }
            }
            boolean conditional = profile.contains("FullSched");
            var benefit = conditional ? taxableBenefit(profile, saved, row, survivor, 2035) : ZERO;
            equal(social.add(pensions ? n(before ? "72000" : "54000") : ZERO).add(benefit), row.income());
            if (conditional) {
                equal(n(before ? "28090.80" : "15606"), row.taxableSocialSecurity());
                equal(row.income(), row.settlement().guaranteedIncome());
                equal(row.retainedBeginning().add(row.settlement().retainedHouseholdSurplus()), row.retainedEnding());
                equal(ZERO, row.taxFunding());
            }
            var original = ZERO;
            var rmd = ZERO;
            var converted = ZERO;
            for (var receipt : row.sources()) {
                assertNull(receipt.niit());
                assertNull(receipt.calculationMode());
                if (receipt.pension() != null) {
                    var owner = receipt.pension().owner();
                    equal(expectedPensions.remove(owner), receipt.gross());
                    assertEquals(before ? owner : survivor, receipt.owner());
                } else if (receipt.account() != null) {
                    int position = receipt.account().account();
                    var owner = history.accounts().get(position).owner();
                    assertEquals(before ? owner : survivor, receipt.owner());
                    if (owner == AccountOwnership.JOINT) {
                        assertTrue(before && mixed && !pensions);
                        assertEquals(3, position);
                        equal(n("1821.60"), receipt.gross());
                        continue;
                    }
                    if (i == 1) assertEquals(survivor, owner);
                    if (receipt.destination() != null) {
                        equal(row.rmd(), rmd);
                        assertEquals(primaryDies ? 1 : 0, position);
                        assertEquals(destination, receipt.destination().account());
                        converted = converted.add(receipt.gross());
                    }
                    if (receipt.kind() == IncomeSourceAttribution.Kind.RMD) rmd = rmd.add(receipt.gross());
                    if (owner == receipt.owner()) original = original.add(receipt.gross());
                } else continue;
                equal(receipt.gross(), receipt.taxable());
                recipients.merge(receipt.owner(), receipt.gross(), BigDecimal::add);
            }
            assertTrue(expectedPensions.isEmpty());
            equal(row.roth(), converted);
            equal(row.rmd(), rmd);
            equal(row.agi(), recipients.values().stream().reduce(row.taxableSocialSecurity().add(benefit), BigDecimal::add));
            equal(row.agi(), row.medicare().magi());
            assertEquals(joint ? "MARRIED_FILING_JOINTLY" : "SINGLE", row.medicare().bracket().filingStatus().name());
            assertEquals(before ? 2 : 1, row.medicare().participants());
            equal(n(before ? "4869.60" : pensions && !joint ? beneficiary || conditional ? "5319.60" : "3583.20" : "2434.80"),
                    row.medicare().total());
            equal(row.medicare().total(), row.settlement().medicarePremiums());
            equal(row.federalTax().add(row.stateTax()), row.settlement().incomeTaxes());
            equal(row.taxFunding(), row.settlement().taxFundingWithdrawal());
            equal(row.withdrawal(), row.rmd().add(row.settlement().spendingWithdrawal()).add(row.taxFunding()));
            var total = row.balances().stream().map(RetainedProjectionSnapshot.Balance::endingBalance)
                    .reduce(row.retainedEnding(), BigDecimal::add);
            var expected = row.beginning().add(row.income()).subtract(n("30000")).subtract(row.medicare().total())
                    .subtract(row.federalTax()).subtract(row.stateTax());
            assertTrue(expected.subtract(total).abs().compareTo(n(".01")) <= 0, () -> expected + " vs " + total);
            equal(saved.independentEstimator() ? total : cents(total), row.ending());
            if (history.schemaVersion() == 22) {
                equal(federal(row.agi(), joint, ZERO), row.federalTax());
                assertEquals(state, row.state().jurisdiction());
                assertEquals(StateTaxCalculationStatus.CALCULATED, row.state().status());
                equal(row.stateTax(), row.state().incomeTax());
                verifyState(state, row, false, joint, original, recipients);
            }
        }
    }

    private static BigDecimal taxableBenefit(String profile, CompleteProjectionSnapshot saved, Annual row,
            AccountOwnership survivor, int deathYear) {
        boolean date = profile.contains("CondDate");
        boolean lump = profile.contains("Lump");
        boolean paid = date ? row.year() < deathYear : lump ? row.year() == deathYear : row.year() >= deathYear;
        var receipts = row.sources().stream().filter(s -> s.conditionalBenefit() != null).toList();
        assertEquals(paid ? 1 : 0, receipts.size());
        if (!paid) return ZERO;

        var source = receipts.getFirst();
        var receipt = source.conditionalBenefit();
        var definition = saved.restoreInputs().getConditionalBenefits().getFirst();
        assertEquals(definition.id(), receipt.benefitId());
        assertEquals(definition.trigger(), receipt.trigger());
        assertEquals(date ? "FIXED_DATE" : "DEATH", receipt.trigger().type().name());
        assertEquals(java.time.LocalDate.of(date ? 2026 : deathYear, 1, 1), receipt.eventDate());
        assertEquals(row.year(), receipt.year());
        assertEquals(lump ? 0 : 12, receipt.months());
        assertEquals(lump ? IncomeSourceAttribution.Kind.CONDITIONAL_LUMP_SUM
                : IncomeSourceAttribution.Kind.CONDITIONAL_RECURRING, source.kind());
        assertEquals(date ? AccountOwnership.PRIMARY : survivor, source.owner());
        assertEquals(source.owner().name(), receipt.recipient().name());
        assertEquals("FULLY_TAXABLE_ORDINARY_NON_PENSION", receipt.taxCharacter().name());
        var amount = n(lump ? "10000" : "6000");
        equal(amount, source.gross());
        equal(amount, source.taxable());
        equal(amount, receipt.gross());
        equal(amount, receipt.taxable());
        equal(ZERO, receipt.excluded());
        return amount;
    }

    static void verifyIncome(String profile, CompleteProjectionSnapshot saved) {
        boolean primaryDies = profile.contains("PrimaryDies");
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        boolean both = profile.contains("Both");
        boolean pension = profile.contains("Pension");
        boolean brokerage = profile.contains("Broker");
        boolean detailed = !saved.federalOnly() && !saved.independentEstimator();
        var state = saved.restoreInputs().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        var history = saved.annual();
        assertEquals(4, saved.version());
        assertEquals(detailed ? 8 : saved.independentEstimator() ? 21 : 16, history.schemaVersion());
        assertEquals(brokerage ? 3 : 2, history.accounts().size());
        assertEquals(4, history.years().size());
        assertTrue(saved.inheritancePlanningDisclosure().contains(profile.endsWith("Ben")
                ? "SPOUSE AS BENEFICIARY" : "SPOUSE AS OWNER"));
        CompatibilityLedger.verifySuccession(saved);
        var opening = n(brokerage ? "1100000" : "1000000");
        for (var row : history.years()) {
            boolean before = row.year() == 2026;
            boolean joint = row.year() <= 2027;
            boolean principal = profile.contains("CondLife") && row.year() == 2027;
            var expectedPensions = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
            if (both) expectedPensions.put(survivor, n("36000"));
            if (pension && (before || profile.contains("Surv"))) {
                expectedPensions.put(deceased, n(before ? "36000" : "18000"));
            }
            boolean conditional = profile.contains("CondDeath") || profile.contains("CondDate");
            var benefit = conditional ? taxableBenefit(profile, saved, row, survivor, 2027) : ZERO;
            var income = expectedPensions.values().stream().reduce(principal ? n("10000") : benefit, BigDecimal::add);
            equal(income, row.income());
            equal(ZERO, row.roth());
            equal(ZERO, row.rmd());
            assertEquals(before ? 2 : 1, row.medicare().participants());
            assertEquals(joint ? "MARRIED_FILING_JOINTLY" : "SINGLE", row.medicare().bracket().filingStatus().name());
            equal(n(before ? "4869.60" : "2434.80"), row.medicare().total());
            equal(row.agi(), row.medicare().magi());
            var recipients = new EnumMap<AccountOwnership, BigDecimal>(AccountOwnership.class);
            var taxable = ZERO;
            var original = ZERO;
            var funding = ZERO;
            int benefits = 0;
            for (var source : row.sources()) {
                assertNull(source.niit());
                assertNull(source.calculationMode());
                if (source.pension() != null) {
                    var owner = source.pension().owner();
                    equal(expectedPensions.remove(owner), source.gross());
                    assertEquals(before ? owner : survivor, source.owner());
                    equal(source.gross(), source.taxable());
                } else if (source.conditionalBenefit() != null) {
                    if (!conditional) {
                        benefits++;
                        assertEquals(survivor, source.owner());
                        equal(n("10000"), source.conditionalBenefit().excluded());
                        equal(ZERO, source.taxable());
                    }
                } else if (source.account() != null) {
                    if (source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING) funding = funding.add(source.gross());
                    var owner = history.accounts().get(source.account().account()).owner();
                    assertEquals(before ? owner : survivor, source.owner());
                    if (owner == AccountOwnership.JOINT) {
                        assertTrue(brokerage);
                        assertNull(source.taxable());
                        continue;
                    }
                    recipients.merge(source.owner(), source.gross(), BigDecimal::add);
                    if (row.year() == 2027) assertEquals(survivor, owner);
                    assertEquals(owner != source.owner(), source.successorOrdinaryTreatment() != null);
                    if (owner == source.owner()) original = original.add(source.gross());
                    equal(source.gross(), source.taxable());
                }
                taxable = taxable.add(source.taxable());
            }
            assertTrue(expectedPensions.isEmpty());
            assertEquals(principal ? 1 : 0, benefits);
            equal(taxable, row.agi());
            equal(funding, row.taxFunding());
            if (conditional) {
                assertTrue(funding.signum() > 0);
                equal(row.taxFunding(), row.settlement().taxFundingWithdrawal());
                equal(row.medicare().total(), row.settlement().medicarePremiums());
                equal(row.withdrawal(), row.settlement().spendingWithdrawal().add(funding));
                equal(benefit, row.settlement().guaranteedIncome());
                equal(row.settlement().retainedHouseholdSurplus(), row.retainedEnding());
                assertTrue(row.retainedEnding().compareTo(n(".01")) < 0);
            }
            equal(row.federalTax().add(row.stateTax()), row.settlement().incomeTaxes());
            var total = row.balances().stream().map(RetainedProjectionSnapshot.Balance::endingBalance)
                    .reduce(row.retainedEnding(), BigDecimal::add);
            var expected = opening.add(income).subtract(n("30000")).subtract(row.medicare().total())
                    .subtract(row.federalTax()).subtract(row.stateTax());
            assertTrue(expected.subtract(total).abs().compareTo(n(".01")) <= 0, () -> expected + " vs " + total);
            opening = total;
            if (brokerage) equal(n(switch (row.year()) {
                case 2026 -> "65130.40";
                case 2027 -> "32695.60";
                case 2028 -> "260.80";
                default -> "0";
            }), row.balances().getLast().endingBalance());
            if (detailed) {
                equal(federal(row.agi(), joint, ZERO), row.federalTax());
                assertEquals(state, row.state().jurisdiction());
                assertEquals(StateTaxCalculationStatus.CALCULATED, row.state().status());
                equal(row.stateTax(), row.state().incomeTax());
                if (conditional || state == StateTaxJurisdiction.MI) verifyState(state, row, false, joint, original, recipients);
                if (state == StateTaxJurisdiction.IL && pension && income.signum() > 0) {
                    assertTrue(row.state().limitations().toString().contains("conservatively taxed"));
                }
            }
        }
    }

    private static void verifyState(StateTaxJurisdiction state, Annual row, boolean young, boolean joint,
            BigDecimal original, EnumMap<AccountOwnership, BigDecimal> recipients) {
        // The shared states remove the federally included Social Security amount.
        var agi = row.agi().subtract(row.taxableSocialSecurity());
        var notes = row.state().limitations().toString();
        if (state == StateTaxJurisdiction.MI) {
            equal(young ? ZERO : original, row.michiganDeduction());
            for (var decision : row.state().michigan().decisions()) {
                var source = decision.source();
                if (source.pension() != null) {
                    assertEquals("UNKNOWN", decision.qualification().name());
                    assertEquals("PENSION_SOURCE_QUALIFICATION_UNAVAILABLE", decision.reason());
                    equal(ZERO, decision.eligibleAmount());
                } else if (source.successorRmdTreatment() != null || source.successorOrdinaryTreatment() != null) {
                    assertEquals("UNKNOWN", decision.qualification().name());
                    assertEquals("SUCCESSOR_RETIREMENT_QUALIFICATION_UNAVAILABLE", decision.reason());
                    equal(ZERO, decision.eligibleAmount());
                } else {
                    assertEquals(young ? "NONQUALIFYING" : "QUALIFYING", decision.qualification().name());
                    equal(young ? ZERO : source.gross(), decision.eligibleAmount());
                }
            }
            equal(agi.subtract(row.michiganDeduction()).subtract(n(joint ? "11800" : "5900"))
                    .max(ZERO).multiply(n(".0425")), row.stateTax());
            return;
        }
        var enhancedSenior = !young && row.year() <= 2028 ? n(joint ? "12000" : "6000") : ZERO;
        var expected = switch (state) {
            case AK, FL, NV, NH, SD, TN, TX, WY -> {
                assertTrue(notes.contains(state.displayName()));
                if (state != StateTaxJurisdiction.FL) {
                    assertTrue(notes.contains("no-general-individual-income-tax-2026-v1"));
                    assertTrue(notes.contains(Integer.toString(row.year())));
                }
                yield ZERO;
            }
            case AZ -> flat(agi.subtract(enhancedSenior), young ? joint ? "32200" : "16100" : joint ? "36400" : "18200", ".025");
            case NC -> flat(agi, joint ? "25500" : "12750",
                    row.year() == 2026 ? ".0399" : row.year() <= 2029 ? ".0349" : ".0299");
            case PA, IA -> {
                assertFalse(young);
                yield ZERO;
            }
            case IL -> {
                assertFalse(notes.contains("no Illinois subtraction"));
                var pensions = row.sources().stream().filter(s -> s.pension() != null)
                        .map(RetainedProjectionSnapshot.Income::gross).reduce(ZERO, BigDecimal::add);
                if (pensions.signum() > 0) assertTrue(notes.contains("conservatively taxed"));
                var benefits = row.sources().stream().filter(s -> s.conditionalBenefit() != null)
                        .map(RetainedProjectionSnapshot.Income::taxable).reduce(ZERO, BigDecimal::add);
                yield flat(pensions.add(benefits), joint ? "7850" : "3925", ".0495");
            }
            case KY -> {
                var aboveCap = agi.subtract(pool(recipients, "31110"));
                var base = aboveCap.subtract(n(row.year() == 2026 ? "3360" : "3470")).max(ZERO);
                yield cents(base.multiply(n(".035")).subtract(young ? ZERO : n(joint ? "80" : "40")).max(ZERO));
            }
            case GA -> flat(young ? agi : agi.subtract(pool(recipients, "70000")), joint ? "30000" : "15000", ".0499");
            case MS -> young ? flat(agi, joint ? "26600" : "18300", switch (row.year()) {
                case 2026 -> ".04";
                case 2027 -> ".0375";
                case 2028 -> ".035";
                case 2029 -> ".0325";
                default -> throw new AssertionError(row.year());
            }) : ZERO;
            case OK -> {
                var base = agi.subtract(pool(recipients, "10000")).subtract(n(joint ? "14700" : "7350"));
                yield cents(above(base, joint ? "7500" : "3750", ".025")
                        .add(above(base, joint ? "9800" : "4900", ".01"))
                        .add(above(base, joint ? "14400" : "7200", ".01")));
            }
            case VA -> {
                var age = young ? ZERO : n(joint ? "24000" : "12000")
                        .subtract(agi.subtract(n(joint ? "75000" : "50000")).max(ZERO)).max(ZERO);
                var adjusted = agi.subtract(age);
                if (adjusted.compareTo(n(joint ? "23900" : "11950")) < 0) yield ZERO;
                var standard = n(switch (row.year()) {
                    case 2026 -> "8750";
                    case 2027 -> "9200";
                    case 2028, 2029 -> "9300";
                    default -> "3000";
                });
                var base = adjusted.subtract(standard.add(n(young ? "930" : "1730")).multiply(n(joint ? "2" : "1")));
                yield cents(above(base, "0", ".02").add(above(base, "3000", ".01"))
                        .add(above(base, "5000", ".02")).add(above(base, "17000", ".0075")));
            }
            case AL -> {
                var qualified = new EnumMap<>(recipients);
                var ordinary = agi;
                for (var receipt : row.sources()) {
                    if (receipt.pension() != null && receipt.pension().planClassification()
                            == com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.DEFINED_BENEFIT_414J) {
                        ordinary = ordinary.subtract(receipt.gross());
                        qualified.merge(receipt.owner(), receipt.gross().negate(), BigDecimal::add);
                    }
                }
                var adjusted = ordinary.subtract(young ? ZERO : pool(qualified, "6000"));
                var steps = adjusted.subtract(n("25500")).max(ZERO).divide(n("500"), 0, RoundingMode.DOWN);
                var standard = n(joint ? "8500" : "3000").subtract(steps.multiply(n(joint ? "175" : "25")))
                        .max(n(joint ? "5000" : "2500"));
                var additional = young ? ZERO : n(joint ? row.year() == 2026 ? "3300" : "3400" : "2100");
                var eligible = federal(row.agi(), joint, additional.add(enhancedSenior));
                var base = adjusted.subtract(standard).subtract(n(joint ? "3000" : "1500")).subtract(eligible);
                yield cents(above(base, "0", ".02").add(above(base, joint ? "1000" : "500", ".02"))
                        .add(above(base, joint ? "6000" : "3000", ".01")));
            }
            default -> throw new AssertionError(state);
        };
        assertEquals(0, expected.compareTo(row.stateTax()), () -> state + " " + row.year() + " "
                + expected + " vs " + row.stateTax() + " " + notes);
    }

    private static BigDecimal federal(BigDecimal agi, boolean joint, BigDecimal additional) {
        var taxable = agi.subtract(n(joint ? "32200" : "16100")).subtract(additional);
        return above(taxable, "0", ".10").add(above(taxable, joint ? "24800" : "12400", ".02"))
                .add(above(taxable, joint ? "100800" : "50400", ".10"))
                .add(above(taxable, joint ? "211400" : "105700", ".02"));
    }

    private static BigDecimal pool(EnumMap<AccountOwnership, BigDecimal> recipients, String cap) {
        return recipients.values().stream().map(amount -> amount.min(n(cap))).reduce(ZERO, BigDecimal::add);
    }

    private static BigDecimal above(BigDecimal amount, String threshold, String rate) {
        return amount.subtract(n(threshold)).max(ZERO).multiply(n(rate));
    }

    private static BigDecimal flat(BigDecimal amount, String deduction, String rate) {
        return cents(above(amount, deduction, rate));
    }

    private static BigDecimal cents(BigDecimal amount) {
        return amount.setScale(2, HALF_UP);
    }

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    private static void equal(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), () -> expected + " vs " + actual);
    }
}
