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

    public boolean authorizes(Roth401K source, RothIRA destination, LocalDate modeledDeath) {
        return version == 1 && sourceId != null && destinationId != null && !sourceId.equals(destinationId)
                && sourceId.equals(source.getRothRolloverLinkageId())
                && destinationId.equals(destination.getRothRolloverLinkageId())
                && deceased == source.getOwnership() && survivor == destination.getOwnership()
                && deceased != survivor && deceased != AccountOwnership.JOINT && survivor != AccountOwnership.JOINT
                && modeledDeath != null && modeledDeath.getDayOfYear() == 1
                && modeledDeath.equals(deathDate) && modeledDeath.plusYears(1).equals(effectiveDate)
                && spouseEntitlementConfirmed && directRolloverPermitted
                && distributionAvailable && fullBalanceEligible;
    }
}
