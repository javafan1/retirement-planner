package com.daviddunn.retirementplanner.domain.roth;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.AccountReference;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

/** Run-local conversion authority derived from admitted R2 membership. */
public final class SurvivorIraConversionSources {
    public static final SurvivorIraConversionSources NONE = new SurvivorIraConversionSources(Map.of(), null);

    private final Map<AccountReference, RetirementOwnershipDisposition> dispositions;
    private final AnnualRetirementOwnership ownership;

    private SurvivorIraConversionSources(Map<AccountReference, RetirementOwnershipDisposition> dispositions,
            AnnualRetirementOwnership ownership) {
        this.dispositions = dispositions;
        this.ownership = ownership;
    }

    public static SurvivorIraConversionSources from(AnnualRetirementOwnership ownership) {
        return new SurvivorIraConversionSources(ownership.accounts().entrySet().stream()
                .filter(entry -> entry.getKey().type().getRmdAccountCategory() == com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory.IRA
                        && entry.getKey().inheritedInformation().isEmpty()
                        && entry.getValue().treatment() == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1)
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue)), ownership);
    }

    RetirementOwnershipDisposition find(AccountReference source) {
        return dispositions.get(source);
    }

    boolean isEmpty() {
        return dispositions.isEmpty();
    }

    void requireAge(RetirementOwnershipDisposition disposition) {
        var owner = disposition.effectiveRmdOwner().orElseThrow();
        var birth = ownership.birthDates().get(owner);
        if (birth == null || birth.plusYears(59).plusMonths(6).isAfter(LocalDate.of(disposition.year().getValue(), 1, 1))) {
            throw new Unavailable("Survivor IRA conversion requires age 59½ on January 1 of the conversion year.");
        }
    }

    public static final class Unavailable extends IllegalArgumentException {
        public Unavailable(String message) {
            super(message);
        }
    }
}
