package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.UUID;

/** Binds an explicit planning attestation to the current first eligible Roth IRA. */
public final class SpousalRothRolloverLinkage {
    private SpousalRothRolloverLinkage() {
    }

    public static RothIRA firstDestination(AccountPortfolio portfolio, AccountOwnership survivor) {
        return portfolio.getAccounts(survivor).stream()
                .filter(account -> account.getType() == AccountType.ROTH_IRA)
                .map(RothIRA.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "A Roth IRA owned by the surviving spouse is required to receive the modeled Roth 401(k) rollover. "
                                + "Add an eligible Roth IRA for the survivor, using a $0 opening balance if appropriate, "
                                + "then confirm the rollover."));
    }

    /**
     * Call only after affirmative confirmation of spouse entitlement, direct rollover permission,
     * availability at the effective date and eligibility of the full remaining balance.
     */
    public static void confirm(AccountPortfolio portfolio, Roth401K source, LocalDate death,
            AccountOwnership survivor, RothIRA confirmedDestination) {
        RothIRA destination = firstDestination(portfolio, survivor);
        requireValidSource(portfolio, source, death, survivor);
        if (destination != confirmedDestination) {
            throw new IllegalArgumentException("The Roth IRA destination changed. Confirm the rollover again.");
        }
        requireUniqueIdentities(portfolio);
        if (source.getRothRolloverLinkageId() == null) {
            source.bindRothRolloverLinkage(UUID.randomUUID());
        }
        if (destination.getRothRolloverLinkageId() == null) {
            destination.bindRothRolloverLinkage(UUID.randomUUID());
        }
        source.authorizeSpousalRothRollover(new SpousalRothRolloverAuthorization(
                source.getRothRolloverLinkageId(), destination.getRothRolloverLinkageId(),
                source.getOwnership(), survivor, death, death.plusYears(1), true, true, true, true, 1));
    }

    public static RothIRA requireAuthorizedDestination(AccountPortfolio portfolio, Roth401K source,
            LocalDate death, AccountOwnership survivor) {
        RothIRA destination = firstDestination(portfolio, survivor);
        requireValidSource(portfolio, source, death, survivor);
        requireUniqueIdentities(portfolio);
        var authorization = source.getSpousalRothRolloverAuthorization();
        if (authorization == null || !authorization.authorizes(source, destination, death)) {
            throw new IllegalArgumentException(
                    "Confirm the Roth 401(k) rollover for the current modeled death and receiving Roth IRA.");
        }
        return destination;
    }

    private static void requireValidSource(AccountPortfolio portfolio, Roth401K source,
            LocalDate death, AccountOwnership survivor) {
        if (source.getType() != AccountType.ROTH_401K || !portfolio.getAccounts().contains(source)
                || survivor == null || survivor == AccountOwnership.JOINT
                || source.getOwnership() == AccountOwnership.JOINT || source.getOwnership() == survivor
                || death == null || death.getDayOfYear() != 1) {
            throw new IllegalArgumentException("The Roth 401(k) source, survivor, and modeled death must agree.");
        }
        if (source.getOpeningRmdAccountData() != null) {
            throw new IllegalArgumentException("Roth 401(k) opening RMD evidence must be resolved before confirming a rollover.");
        }
    }

    private static void requireUniqueIdentities(AccountPortfolio portfolio) {
        var identities = new HashSet<UUID>();
        for (Account account : portfolio.getAccounts()) {
            UUID id = switch (account) {
                case RothIRA ira -> ira.getRothRolloverLinkageId();
                case Roth401K employer -> employer.getRothRolloverLinkageId();
                default -> null;
            };
            if (id != null && !identities.add(id)) {
                throw new IllegalArgumentException("Duplicate Roth rollover account linkage identity.");
            }
        }
    }
}
