package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;

import java.time.Year;
import java.util.Objects;

/** Annual authority for a taxable or cash occurrence whose input owner changes at first death. */
public record TaxableAccountSuccession(String policy, int deathYear, AccountOwnership decedent,
                                       AccountOwnership survivor) {
    public static final String POLICY = "TAXABLE-CASH-SPOUSE-SUCCESSION-V1";

    public TaxableAccountSuccession {
        Year.of(deathYear);
        Objects.requireNonNull(decedent);
        Objects.requireNonNull(survivor);
        if (!POLICY.equals(policy) || deathYear <= 0 || decedent == survivor
                || decedent == AccountOwnership.JOINT || survivor == AccountOwnership.JOINT) {
            throw new IllegalArgumentException("Invalid taxable account survivor authority.");
        }
    }

    public static TaxableAccountSuccession resolve(EffectiveHouseholdDeathView deaths, int year) {
        var primary = deaths.state(AccountOwnership.PRIMARY, year);
        var spouse = deaths.state(AccountOwnership.SPOUSE, year);
        if (primary == EffectiveHouseholdDeathView.PersonState.DECEASED
                && spouse == EffectiveHouseholdDeathView.PersonState.ALIVE) {
            return new TaxableAccountSuccession(POLICY, deaths.firstDeathYear().orElseThrow().getValue(),
                    AccountOwnership.PRIMARY, AccountOwnership.SPOUSE);
        }
        if (spouse == EffectiveHouseholdDeathView.PersonState.DECEASED
                && primary == EffectiveHouseholdDeathView.PersonState.ALIVE) {
            return new TaxableAccountSuccession(POLICY, deaths.firstDeathYear().orElseThrow().getValue(),
                    AccountOwnership.SPOUSE, AccountOwnership.PRIMARY);
        }
        return null;
    }

    public boolean appliesTo(AccountType type, AccountOwnership originalOwner) {
        var treatment = type.getTaxTreatment();
        return (treatment == TaxTreatment.CASH || treatment == TaxTreatment.TAXABLE)
                && (originalOwner == decedent || originalOwner == AccountOwnership.JOINT);
    }
}
