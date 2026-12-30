package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.RothEmployerAccount;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Scope and annual source access for the Roth employer opening-transfer route. */
record RothEmployerSuccession(AccountPortfolio accounts, List<RothEmployerAccount> sources,
        List<RothIRA> inheritedIras, boolean traditionalIras, boolean traditionalEmployers,
        AccountOwnership deceased, AccountOwnership survivor, LocalDate death, boolean federalAuthority) {

    static RothEmployerSuccession requireSupported(RetirementPlan plan, boolean floridaBasic) {
        return requireSupported(plan, floridaBasic, false, false);
    }

    static RothEmployerSuccession federalOriginalRothIra(RetirementPlan plan) {
        return requireSupported(plan, true, true, true);
    }

    static RothEmployerSuccession federalRothEmployer(RetirementPlan plan) {
        return requireSupported(plan, true, false, true);
    }

    private static RothEmployerSuccession requireSupported(RetirementPlan plan, boolean integrated,
            boolean iraOnly, boolean federalOnly) {
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                assumptions.getDeathScenarioAssumptions(), Optional.empty());
        var death = deaths.firstDeathYear().map(year -> year.atDay(1)).orElse(null);
        if (!integrated || !plan.getHousehold().hasSpouse() || death == null
                || death.getYear() < assumptions.getProjectionStartDate().getYear()
                || death.getYear() >= SpousalIraRmdPolicy.finalRequestYear(plan)
                || deaths.deathDate(AccountOwnership.PRIMARY).isPresent()
                        == deaths.deathDate(AccountOwnership.SPOUSE).isPresent()) {
            throw new IllegalArgumentException(
                    iraOnly ? "Original Roth IRA succession requires one modeled spousal death and a following projection year."
                            : "Roth employer succession requires one modeled Florida Basic spousal death and a following projection year.");
        }
        SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
        var deceased = deaths.deathDate(AccountOwnership.PRIMARY).isPresent()
                ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var accounts = plan.getAccountPortfolio();
        var sources = new ArrayList<RothEmployerAccount>();
        var inheritedIras = new ArrayList<RothIRA>();
        boolean traditionalIras = false;
        boolean traditionalEmployers = false;
        for (var account : accounts.getAccounts(deceased)) {
            if (!account.getType().requiresIndividualOwnership()
                    || !SpousalInheritanceAdmission.hasFinancialExposure(account)) {
                continue;
            }
            switch (account.getType()) {
                case ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B -> {
                    if (!federalOnly && account.getType().requiresExpandedEmployerFederalProfile()) throw unsupportedAccount(account);
                    if (iraOnly) throw new IllegalArgumentException("Federal-only succession excludes employer Roth accounts.");
                    var source = (RothEmployerAccount) account;
                    SpousalRothRolloverLinkage.requireAuthorizedDestination(accounts, source, death, survivor, federalOnly);
                    sources.add(source);
                }
                case ROTH_IRA -> {
                    if (account.getOpeningRmdAccountData() != null) {
                        throw new IllegalArgumentException("An original Roth IRA cannot have an unresolved opening minimum.");
                    }
                    inheritedIras.add((RothIRA) account);
                }
                case TRADITIONAL_IRA, ROLLOVER_IRA -> traditionalIras = true;
                case SEP_IRA, SIMPLE_IRA -> {
                    if (!federalOnly) throw unsupportedAccount(account);
                    traditionalIras = true;
                }
                case TRADITIONAL_401K -> traditionalEmployers = true;
                case TRADITIONAL_403B, TRADITIONAL_GOVERNMENTAL_457B -> {
                    if (!federalOnly) throw unsupportedAccount(account);
                    traditionalEmployers = true;
                }
                default -> throw unsupportedAccount(account);
            }
        }
        if (federalOnly && sources.isEmpty() && inheritedIras.isEmpty()) return null;
        if (sources.isEmpty() && inheritedIras.isEmpty()) {
            throw new IllegalArgumentException("No eligible original Roth account requires succession.");
        }
        return new RothEmployerSuccession(accounts, List.copyOf(sources), List.copyOf(inheritedIras),
                traditionalIras, traditionalEmployers, deceased, survivor, death, federalOnly);
    }

    private static IllegalArgumentException unsupportedAccount(
            com.daviddunn.retirementplanner.domain.financial.Account account) {
        return new IllegalArgumentException("Unsupported deceased retirement account in Roth succession: "
                + account.getName() + " (" + account.getType() + ", original owner "
                + account.getOwnership() + "). This account family is outside the supported route.");
    }

    IncomeSourceAttribution attribute(IncomeSourceAttribution source, int year) {
        var reference = source.account().orElse(null);
        if (reference == null || reference.type() != AccountType.ROTH_IRA || reference.owner() != deceased
                || year < death.getYear() || source.grossAmount().signum() == 0) {
            return source;
        }
        if (inheritedIras.stream().noneMatch(ira -> IncomeSourceAttribution.AccountReference.capture(ira).equals(reference))) {
            throw new IllegalArgumentException("The Roth IRA withdrawal does not match an admitted source.");
        }
        return source.inYear(year).forSuccessorOrdinary(RetirementOwnershipDisposition.rothIraSuccessor(
                Year.of(year), reference, survivor, death.plusYears(1)));
    }

    ProjectedPortfolio applyOpeningTransfers(ProjectedPortfolio opening, int year,
            List<RothSuccessionExecutionEvidence.OwnAccount> owners,
            List<RothSuccessionExecutionEvidence.Transfer> transfers) {
        if (year != death.getYear() + 1) {
            return opening;
        }
        for (var ira : inheritedIras) {
            owners.add(new RothSuccessionExecutionEvidence.OwnAccount(
                    IncomeSourceAttribution.AccountReference.capture(ira), survivor, death.plusYears(1),
                    opening.getBalance(ira)));
        }
        var updated = opening;
        for (var source : sources) {
            var transfer = SpousalRothOpeningTransfer.apply(accounts, updated, source, death, death.plusYears(1), survivor, federalAuthority);
            transfers.add(new RothSuccessionExecutionEvidence.Transfer(
                    IncomeSourceAttribution.AccountReference.capture(source),
                    IncomeSourceAttribution.AccountReference.capture(transfer.destination()),
                    transfer.effectiveDate(), transfer.amount(), updated.getBalance(transfer.destination()),
                    source.getSpousalRothRolloverAuthorization()));
            updated = transfer.portfolio();
        }
        return updated;
    }

    WithdrawalStrategy restrict(WithdrawalStrategy strategy, int year) {
        if (year < death.getYear()) {
            return strategy;
        }
        return portfolio -> strategy.orderAccounts(portfolio).stream()
                .filter(balance -> balance.getAccount().getOwnership() != deceased
                        || switch (balance.getAccount().getType()) {
                            case ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B -> false;
                            case ROTH_IRA -> year > death.getYear() && inheritedIras.contains(balance.getAccount());
                            default -> true;
                        })
                .toList();
    }
}
