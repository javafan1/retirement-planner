package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Read-only account rows backed by retained occurrence indexes. */
final class AccountProjectionLedger {
    record Activity(String description, BigDecimal in, BigDecimal out, BigDecimal taxable) {}

    private record Authority(String person, String status, String detail) {
        private static final Authority UNAVAILABLE = new Authority("Unavailable", "Unavailable", "");

        Authority(String person, String status) {
            this(person, status, "");
        }
    }

    record Row(int occurrence, int year, String name, String type, AccountOwnership originalOwner,
               String effectiveOwner, String status, String authorityDetail, BigDecimal opening, BigDecimal closing,
               List<Activity> activity) {
        BigDecimal netChange() {
            return opening == null || closing == null ? null : closing.subtract(opening);
        }
        BigDecimal recordedIn() {
            return sum(true);
        }

        BigDecimal recordedOut() {
            return sum(false);
        }

        private BigDecimal sum(boolean inbound) {
            return activity.stream().map(event -> inbound ? event.in() : event.out())
                    .filter(java.util.Objects::nonNull).reduce(BigDecimal::add).orElse(null);
        }
    }

    private final RetainedProjectionSnapshot annual;
    private final List<Integer> calendarYears;
    private final List<List<Row>> rows;

    AccountProjectionLedger(CompleteProjectionSnapshot snapshot) {
        annual = snapshot.annual();
        calendarYears = annual.years().stream().map(RetainedProjectionSnapshot.Annual::year).toList();
        var frozen = snapshot.restoreInputs();
        var death = frozen.getPlanningAssumptions().getDeathScenarioAssumptions();
        var deceased = death.getDeathScenario() == DeathScenario.PRIMARY_DIES ? AccountOwnership.PRIMARY
                : death.getDeathScenario() == DeathScenario.SPOUSE_DIES ? AccountOwnership.SPOUSE : null;
        var openingAccounts = frozen.getAccountPortfolio().getAccounts();
        var ownership = annual.traditionalOwnershipForReporting(snapshot);
        List<List<Row>> years = new ArrayList<>();
        for (int yearIndex = 0; yearIndex < annual.years().size(); yearIndex++) {
            var year = annual.years().get(yearIndex);
            var closingBalances = balances(year);
            var taxableSuccession = new java.util.HashMap<Integer,
                    com.daviddunn.retirementplanner.domain.projection.TaxableAccountSuccession>();
            for (var balance : year.balances()) {
                if (balance.taxableSuccession() != null) taxableSuccession.put(balance.account(), balance.taxableSuccession());
            }
            var priorBalances = yearIndex == 0 ? java.util.Map.<Integer, BigDecimal>of()
                    : balances(annual.years().get(yearIndex - 1));
            var movements = activities(year);
            var dispositions = deceased != null && death.getDeathYear() != null && year.year() >= death.getDeathYear()
                    ? ownership.apply(year.year()) : List.<RetirementOwnershipDisposition>of();
            List<Row> yearRows = new ArrayList<>();
            for (int index = 0; index < annual.accounts().size(); index++) {
                var account = annual.accounts().get(index);
                var opening = priorBalances.get(index);
                if (yearIndex == 0 && closingBalances.containsKey(index) && index < openingAccounts.size()) {
                    var input = openingAccounts.get(index);
                    if (input.getType() == account.type() && input.getOwnership() == account.owner()
                            && input.getName().equals(account.name())
                            && input.getCurrentBalance().compareTo(account.currentBalance()) == 0) {
                        opening = account.currentBalance();
                    }
                }
                var closing = closingBalances.get(index);
                boolean depleted = closing != null && closing.signum() == 0
                        && (opening != null && opening.signum() > 0
                            || yearIndex > 0 && years.getLast().get(index).status().equals("Depleted"));
                Authority authority = closing == null ? Authority.UNAVAILABLE
                        : new Authority(account.owner().toString(), depleted ? "Depleted" : "Active");
                var taxable = taxableSuccession.get(index);
                if (taxable != null) {
                    authority = new Authority(taxable.survivor().toString(), depleted ? "Depleted" : "Survivor owned",
                            "Modeled survivor ownership since January 1, " + taxable.deathYear());
                } else if (account.type().requiresIndividualOwnership() && account.owner() == deceased
                        && death.getDeathYear() != null && year.year() >= death.getDeathYear()) {
                    authority = successor(index, year, death.getDeathYear(), dispositions);
                }
                yearRows.add(new Row(index, year.year(), account.name(), account.type().toString(), account.owner(),
                        authority.person(), authority.status(), authority.detail(), opening, closing,
                        List.copyOf(movements.getOrDefault(index, List.of()))));
            }
            years.add(List.copyOf(yearRows));
        }
        rows = List.copyOf(years);
    }

    List<Integer> years() {
        return calendarYears;
    }

    List<Row> rows(int yearIndex) {
        return rows.get(yearIndex);
    }

    List<Row> history(int occurrence) {
        return rows.stream().map(year -> year.get(occurrence)).toList();
    }

    private static java.util.Map<Integer, BigDecimal> balances(RetainedProjectionSnapshot.Annual year) {
        var result = new java.util.HashMap<Integer, BigDecimal>();
        for (var balance : year.balances()) result.put(balance.account(), balance.endingBalance());
        return result;
    }

    private Authority successor(int index, RetainedProjectionSnapshot.Annual year, int deathYear,
            List<RetirementOwnershipDisposition> dispositions) {
        if (annual.rothSuccession() != null) {
            for (var account : annual.rothSuccession().ownAccounts()) {
                if (account.source().account() == index) {
                    return year.year() < account.effectiveDate().getYear()
                            ? new Authority("Unavailable", "Restricted", "Survivor ownership begins " + account.effectiveDate())
                            : new Authority(account.survivor().toString(), "Spouse as Owner",
                                    "Survivor ownership effective " + account.effectiveDate());
                }
            }
            for (var event : annual.rothSuccession().transfers()) {
                if (event.source().account() == index) {
                    return year.year() < event.effectiveDate().getYear()
                            ? new Authority("Unavailable", "Restricted", "Rollover effective " + event.effectiveDate())
                            : new Authority(event.authorization().survivor() + " (recipient)", "Transferred out",
                                    "Nontaxable rollover from " + accountLabel(index) + " to "
                                            + accountLabel(event.destination().account()) + " on " + event.effectiveDate());
                }
            }
        }
        if (annual.spousal401kRollovers() != null) {
            for (var event : annual.spousal401kRollovers()) {
                if (event.source().account() == index && year.year() >= event.effectiveDate().getYear()) {
                    String detail = annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA
                            || annual.schemaVersion() == RetainedProjectionSnapshot.DETAILED_RETIREMENT_SCHEMA
                            || annual.schemaVersion() == RetainedProjectionSnapshot.BASIC_ESTIMATED_SCHEMA
                            ? "Virtual successor IRA in the original " + annual.accounts().get(index).type() + " occurrence effective "
                            : annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_403B_SCHEMA
                            ? "Virtual successor IRA in the original employer occurrence effective "
                            : annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EMPLOYER_SCHEMA
                            ? "Virtual successor IRA in the original 401(k) occurrence effective "
                            : "Modeled traditional IRA rollover effective ";
                    return new Authority(event.survivor().toString(), "Spouse as Owner", detail + event.effectiveDate());
                }
            }
        }
        if (index < dispositions.size()) {
            var disposition = dispositions.get(index);
            if (disposition != null) {
                var recipient = disposition.effectiveRmdRecipient().orElse(null);
                if (recipient != null) {
                    return switch (disposition.status()) {
                        case ELIGIBLE_SUCCESSOR_OWNERSHIP -> new Authority(recipient.toString(), "Spouse as Owner", disposition.spouseAsOwnerEffectiveDate().map(date -> "Survivor ownership effective " + date).orElse(""));
                        case ELIGIBLE_SPOUSAL_BENEFICIARY -> new Authority(recipient + " (beneficiary)", "Spouse as Beneficiary");
                        case DEATH_YEAR_RECIPIENT -> new Authority(recipient + " (RMD recipient)", "Death-year RMD");
                        default -> Authority.UNAVAILABLE;
                    };
                }
                var refusal = disposition.refusalReason().orElse(null);
                if (refusal == RetirementOwnershipDisposition.RefusalReason.BEFORE_EFFECTIVE_YEAR
                        || year.year() == deathYear && refusal == RetirementOwnershipDisposition.RefusalReason.UNSUPPORTED_EFFECTIVE_DATE
                        && disposition.originalAccount().type().getRmdAccountCategory()
                            == com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory.IRA) {
                    return new Authority("Unavailable", "Restricted", "Successor authority is not yet effective.");
                }
            }
        }
        for (var receipt : year.sources()) {
            if (receipt.account() == null || receipt.account().account() != index || receipt.owner() == null) continue;
            var treatment = receipt.successorOrdinaryTreatment() != null
                    ? receipt.successorOrdinaryTreatment() : receipt.successorRmdTreatment();
            if (treatment == null) continue;
            return switch (treatment) {
                case MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1 -> new Authority(receipt.owner().toString(), "Spouse as Owner");
                case MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1, MODELED_SPOUSAL_BENEFICIARY_401K_SINGLE_LIFE_V1,
                        MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1, MODELED_SPOUSAL_BENEFICIARY_457B_SINGLE_LIFE_V1 ->
                        new Authority(receipt.owner() + " (beneficiary)", "Spouse as Beneficiary");
                default -> Authority.UNAVAILABLE;
            };
        }
        return Authority.UNAVAILABLE;
    }

    private java.util.Map<Integer, List<Activity>> activities(RetainedProjectionSnapshot.Annual year) {
        var result = new java.util.HashMap<Integer, List<Activity>>();
        for (var receipt : year.sources()) {
            if (receipt.account() == null) continue;
            int index = receipt.account().account();
            switch (receipt.kind()) {
                case ROTH_CONVERSION -> {
                    add(result, index, new Activity("Roth conversion out", null, receipt.gross(), receipt.taxable()));
                    if (receipt.destination() != null) {
                        add(result, receipt.destination().account(),
                                new Activity("Roth conversion in", receipt.gross(), null, null));
                    }
                }
                case RMD -> add(result, index, new Activity("RMD withdrawal", null, receipt.gross(), receipt.taxable()));
                case OPENING_RMD -> add(result, index,
                        new Activity("RMD paid before projection (" + receipt.gross().toPlainString() + ")",
                                null, null, receipt.taxable()));
                case ORDINARY_WITHDRAWAL, ORDINARY_RETIREMENT_WITHDRAWAL -> {
                    String purpose = receipt.purpose() == Purpose.TAX_FUNDING ? "Tax funding" : "Spending withdrawal";
                    if (receipt.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL
                            && receipt.owner() != annual.accounts().get(index).owner()) {
                        purpose += " (" + receipt.owner() + ")";
                    }
                    add(result, index, new Activity(purpose, null, receipt.gross(), receipt.taxable()));
                }
                default -> { }
            }
        }
        if (annual.rothSuccession() != null) {
            for (var event : annual.rothSuccession().ownAccounts()) {
                if (event.effectiveDate().getYear() == year.year()) {
                    add(result, event.source().account(),
                            new Activity("Survivor ownership effective " + event.effectiveDate(), null, null, null));
                }
            }
            for (var event : annual.rothSuccession().transfers()) {
                if (event.effectiveDate().getYear() != year.year()) continue;
                int from = event.source().account();
                int to = event.destination().account();
                add(result, from, new Activity("Tax-free rollover to " + accountLabel(to) + " on " + event.effectiveDate(),
                        null, event.amount(), BigDecimal.ZERO));
                add(result, to, new Activity("Tax-free rollover from " + accountLabel(from) + " on " + event.effectiveDate(),
                        event.amount(), null, null));
            }
        }
        if (annual.spousal401kRollovers() != null) {
            for (var event : annual.spousal401kRollovers()) {
                if (event.effectiveDate().getYear() == year.year()) {
                    add(result, event.source().account(), new Activity(
                            "Traditional rollover treatment in the original occurrence on " + event.effectiveDate()
                                    + " (" + event.eligibleTransferredBalance().toPlainString() + ")", null, null, BigDecimal.ZERO));
                }
            }
        }
        return result;
    }

    private String accountLabel(int occurrence) {
        return annual.accounts().get(occurrence).name() + " (#" + (occurrence + 1) + ")";
    }

    private static void add(java.util.Map<Integer, List<Activity>> result, int occurrence, Activity activity) {
        result.computeIfAbsent(occurrence, key -> new ArrayList<>()).add(activity);
    }
}
