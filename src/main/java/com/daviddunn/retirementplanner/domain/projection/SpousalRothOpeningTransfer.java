package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.RothEmployerAccount;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Applies an authorized internal opening transfer without creating a cash or income receipt. */
record SpousalRothOpeningTransfer(
        RothEmployerAccount source,
        RothIRA destination,
        LocalDate effectiveDate,
        BigDecimal amount,
        ProjectedPortfolio portfolio) {

    static SpousalRothOpeningTransfer apply(AccountPortfolio accounts, ProjectedPortfolio opening,
            RothEmployerAccount source, LocalDate death, LocalDate openingDate, AccountOwnership survivor) {
        return apply(accounts, opening, source, death, openingDate, survivor, false);
    }

    static SpousalRothOpeningTransfer apply(AccountPortfolio accounts, ProjectedPortfolio opening,
            RothEmployerAccount source, LocalDate death, LocalDate openingDate, AccountOwnership survivor, boolean federalOnly) {
        RothIRA destination = SpousalRothRolloverLinkage.requireAuthorizedDestination(accounts, source, death, survivor, federalOnly);
        if (!death.plusYears(1).equals(openingDate)) {
            throw new IllegalArgumentException("The Roth rollover must use its confirmed January opening date.");
        }
        if (opening.getAccountBalances().stream().filter(balance -> balance.getAccount() == source).count() != 1
                || opening.getAccountBalances().stream().filter(balance -> balance.getAccount() == destination).count() != 1) {
            throw new IllegalArgumentException("Roth rollover requires distinct, unique projected occurrences.");
        }
        BigDecimal principal = opening.getBalance(source);
        var afterTransfer = opening.withBalance(source, BigDecimal.ZERO)
                .withBalance(destination, opening.getBalance(destination).add(principal));
        return new SpousalRothOpeningTransfer(source, destination, openingDate, principal, afterTransfer);
    }
}
