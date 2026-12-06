package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;

import java.time.LocalDate;
import java.util.UUID;

/** A planning attestation for a specific original employer source and receiving IRA. */
public record SpousalRothRolloverAuthorization(
        UUID sourceId,
        UUID destinationId,
        AccountOwnership deceased,
        AccountOwnership survivor,
        LocalDate deathDate,
        LocalDate effectiveDate,
        boolean spouseEntitlementConfirmed,
        boolean directRolloverPermitted,
        boolean distributionAvailable,
        boolean fullBalanceEligible,
        int version) {

    public static final int FEDERAL_ASSUMPTION_VERSION = 2;

    public boolean authorizes(RothEmployerAccount source, RothIRA destination, LocalDate modeledDeath) {
        return authorizes(source, destination, modeledDeath, false);
    }

    boolean authorizes(RothEmployerAccount source, RothIRA destination, LocalDate modeledDeath, boolean federalOnly) {
        boolean explicit = version == 1 && spouseEntitlementConfirmed && directRolloverPermitted
                && distributionAvailable && fullBalanceEligible;
        boolean modeled = federalOnly && version == FEDERAL_ASSUMPTION_VERSION && !spouseEntitlementConfirmed && !directRolloverPermitted
                && !distributionAvailable && !fullBalanceEligible;
        return (explicit || modeled) && sourceId != null && destinationId != null && !sourceId.equals(destinationId)
                && sourceId.equals(source.getRothRolloverLinkageId())
                && destinationId.equals(destination.getRothRolloverLinkageId())
                && deceased == source.getOwnership() && survivor == destination.getOwnership()
                && deceased != survivor && deceased != AccountOwnership.JOINT && survivor != AccountOwnership.JOINT
                && modeledDeath != null && modeledDeath.getDayOfYear() == 1
                && modeledDeath.equals(deathDate) && modeledDeath.plusYears(1).equals(effectiveDate);
    }
}
