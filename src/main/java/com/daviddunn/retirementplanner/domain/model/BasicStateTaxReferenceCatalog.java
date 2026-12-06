package com.daviddunn.retirementplanner.domain.model;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Editor reference data for a release. It has no projection or tax calculation behavior. */
public record BasicStateTaxReferenceCatalog(
        int schemaVersion, String catalogVersion, int referenceTaxYear, String publishedOn,
        String rateMethodology, String maintenancePolicy, List<Entry> states) {

    public BasicStateTaxReferenceCatalog {
        check(schemaVersion == 1, "Unsupported catalog schema version.");
        text(catalogVersion, "Catalog version");
        text(rateMethodology, "Rate methodology");
        text(maintenancePolicy, "Maintenance policy");
        check(referenceTaxYear >= 1900 && referenceTaxYear <= 9999, "Invalid reference tax year.");
        var published = date(publishedOn);
        check(published.getYear() >= referenceTaxYear, "Publication predates the reference year.");
        states = List.copyOf(states);
        check(!states.isEmpty(), "Catalog must contain at least one state.");
        var seen = new HashSet<StateTaxJurisdiction>();
        for (var state : states) {
            check(seen.add(state.code()), "Duplicate state reference: " + state.code().name());
            check(state.referenceTaxYear() == referenceTaxYear, "State reference tax year differs from catalog.");
            check(!date(state.sourcesVerifiedOn()).isAfter(published), "Source verification follows publication.");
        }
    }

    public Optional<Entry> lookup(StateTaxJurisdiction residence) {
        Objects.requireNonNull(residence);
        return states.stream().filter(entry -> entry.code() == residence).findFirst();
    }

    public enum Treatment { EXCLUDED, GENERALLY_INCLUDED, PARTIALLY_EXCLUDED, CONDITIONAL, NOT_VERIFIED }

    public enum RateType { NO_INDIVIDUAL_INCOME_TAX, FLAT_STATUTORY_RATE, REPRESENTATIVE_PLANNING_RATE, USER_ENTRY_REQUIRED }

    public enum Confidence { VERIFIED_GENERAL, OFFICIAL_CONDITIONAL, INSUFFICIENT_EVIDENCE }

    public enum Field {
        RATE("Planning state tax rate"),
        SOCIAL_SECURITY("Social Security inclusion"),
        PENSION_ANNUITY("Pension/annuity inclusion"),
        PRETAX_DISTRIBUTIONS("Traditional retirement distribution inclusion"),
        ROTH_CONVERSIONS("Roth conversion inclusion"),
        DEDUCTION("Starting annual deduction");

        private final String label;

        Field(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public record Rate(RateType type, BigDecimal suggestedPercent) {
        public Rate {
            Objects.requireNonNull(type, "Rate classification is required.");
            switch (type) {
                case NO_INDIVIDUAL_INCOME_TAX -> equal(suggestedPercent, BigDecimal.ZERO, "Zero state tax requires an explicit zero rate.");
                case FLAT_STATUTORY_RATE -> {
                    check(suggestedPercent != null && suggestedPercent.signum() >= 0
                            && suggestedPercent.compareTo(BigDecimal.valueOf(20)) <= 0,
                            "Flat rate must be in the approved 0–20% planning range.");
                }
                case REPRESENTATIVE_PLANNING_RATE, USER_ENTRY_REQUIRED ->
                        check(suggestedPercent == null, "This rate classification requires manual entry in V1.");
            }
        }
    }

    public record Category(Treatment treatment, BigDecimal suggestedInclusionPercent, boolean requiresUserReview) {
        public Category {
            Objects.requireNonNull(treatment, "Income treatment is required.");
            if (suggestedInclusionPercent != null) {
                check(suggestedInclusionPercent.signum() >= 0
                        && suggestedInclusionPercent.compareTo(BigDecimal.valueOf(100)) <= 0,
                        "Income inclusion must be in the 0–100% range.");
            }
            switch (treatment) {
                case EXCLUDED -> {
                    if (suggestedInclusionPercent != null) equal(suggestedInclusionPercent, BigDecimal.ZERO,
                            "Excluded income must have zero inclusion.");
                }
                case GENERALLY_INCLUDED -> {
                    if (suggestedInclusionPercent != null) equal(suggestedInclusionPercent, BigDecimal.valueOf(100),
                            "Generally included income must have full inclusion.");
                }
                case PARTIALLY_EXCLUDED, CONDITIONAL, NOT_VERIFIED ->
                        check(suggestedInclusionPercent == null, "Conditional or unverified treatment cannot supply a percentage.");
            }
            check(suggestedInclusionPercent != null || requiresUserReview, "Unresolved income treatment requires user review.");
        }
    }

    public record Deduction(BigDecimal suggestedAmount, String guidance) {
        public Deduction {
            check(suggestedAmount == null || suggestedAmount.signum() >= 0, "Suggested deduction must be nonnegative.");
            text(guidance, "Deduction guidance");
        }
    }

    public record Source(String url, List<Field> covers) {
        public Source {
            text(url, "Source URL");
            URI uri = URI.create(url);
            check("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getHost().contains(".") && uri.getUserInfo() == null, "Expected an absolute HTTPS source URL.");
            covers = unique(covers, "source fields");
            check(!covers.isEmpty(), "Source coverage is required.");
        }
    }

    public record Entry(
            StateTaxJurisdiction code, String displayName, int referenceTaxYear, boolean incomeTaxApplies,
            Rate rate, Category socialSecurity, Category pensionAnnuity, Category pretaxDistributions,
            Category rothConversions, Deduction deduction, boolean conditionalRules, Confidence confidence,
            List<Field> requiredReviewFields, List<Source> officialReferences, String sourcesVerifiedOn,
            List<String> limitations) {

        public Entry {
            Objects.requireNonNull(code, "State code is required.");
            check(code.displayName().equals(displayName), "State display name does not match state code.");
            Objects.requireNonNull(rate);
            Objects.requireNonNull(deduction);
            Objects.requireNonNull(confidence);
            requiredReviewFields = unique(requiredReviewFields, "review fields");
            officialReferences = List.copyOf(officialReferences);
            limitations = List.copyOf(limitations);
            limitations.forEach(note -> text(note, "Limitation"));
            date(sourcesVerifiedOn);
            check(!officialReferences.isEmpty(), "Official source metadata is required.");
            var sources = new HashSet<String>();
            var covered = new HashSet<Field>();
            for (var source : officialReferences) {
                check(sources.add(source.url()), "Duplicate source URL.");
                covered.addAll(source.covers());
            }
            var categories = Map.of(Field.SOCIAL_SECURITY, socialSecurity, Field.PENSION_ANNUITY, pensionAnnuity,
                    Field.PRETAX_DISTRIBUTIONS, pretaxDistributions, Field.ROTH_CONVERSIONS, rothConversions);
            boolean conditionalTreatment = categories.values().stream().anyMatch(category ->
                    category.treatment() == Treatment.CONDITIONAL || category.treatment() == Treatment.PARTIALLY_EXCLUDED);
            check(!conditionalTreatment || conditionalRules, "Conditional treatment must be flagged.");
            check(confidence != Confidence.OFFICIAL_CONDITIONAL || conditionalRules, "Conditional confidence requires a conditional flag.");
            check(!(conditionalRules || confidence != Confidence.VERIFIED_GENERAL) || !limitations.isEmpty(),
                    "Conditional or uncertain references require a limitation.");
            check(incomeTaxApplies != (rate.type() == RateType.NO_INDIVIDUAL_INCOME_TAX),
                    "Rate classification contradicts income-tax applicability.");
            if (!incomeTaxApplies) {
                check(!conditionalRules && confidence == Confidence.VERIFIED_GENERAL
                        && categories.values().stream().allMatch(category -> category.treatment() == Treatment.EXCLUDED
                                && category.suggestedInclusionPercent() != null),
                        "A no-tax record requires documented zero inclusions.");
                check(deduction.suggestedAmount() == null || deduction.suggestedAmount().signum() == 0,
                        "A no-tax record cannot suggest a positive deduction.");
            }
            if (rate.type() == RateType.FLAT_STATUTORY_RATE) {
                check(!limitations.isEmpty(), "A statutory rate requires a state-base limitation.");
            }
            var required = new ArrayList<Field>();
            if (rate.suggestedPercent() == null) required.add(Field.RATE);
            categories.forEach((field, category) -> {
                if (category.requiresUserReview()) required.add(field);
            });
            check(requiredReviewFields.containsAll(required), "Required review fields are missing.");

            var values = suggestions(rate, socialSecurity, pensionAnnuity, pretaxDistributions, rothConversions, deduction);
            check(confidence != Confidence.INSUFFICIENT_EVIDENCE || values.isEmpty(),
                    "Unverified reference cannot supply numeric suggestions.");
            check(covered.containsAll(values.keySet()), "Each numeric suggestion requires official source coverage.");
            check(!(conditionalRules && values.containsKey(Field.DEDUCTION)),
                    "Conditional records cannot suggest a general deduction amount.");
        }

        public Map<Field, BigDecimal> suggestions() {
            return suggestions(rate, socialSecurity, pensionAnnuity, pretaxDistributions, rothConversions, deduction);
        }

        private static Map<Field, BigDecimal> suggestions(Rate rate, Category ss, Category pension, Category pretax,
                Category roth, Deduction deduction) {
            var values = new EnumMap<Field, BigDecimal>(Field.class);
            put(values, Field.RATE, rate.suggestedPercent());
            put(values, Field.SOCIAL_SECURITY, ss.suggestedInclusionPercent());
            put(values, Field.PENSION_ANNUITY, pension.suggestedInclusionPercent());
            put(values, Field.PRETAX_DISTRIBUTIONS, pretax.suggestedInclusionPercent());
            put(values, Field.ROTH_CONVERSIONS, roth.suggestedInclusionPercent());
            put(values, Field.DEDUCTION, deduction.suggestedAmount());
            return Map.copyOf(values);
        }

        private static void put(Map<Field, BigDecimal> values, Field field, BigDecimal amount) {
            if (amount != null) values.put(field, amount);
        }
    }

    private static <T> List<T> unique(List<T> values, String description) {
        var copy = List.copyOf(values);
        check(new HashSet<>(copy).size() == copy.size(), "Duplicate " + description + ".");
        return copy;
    }

    private static LocalDate date(String value) {
        text(value, "ISO date");
        check(value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"), "Expected an ISO calendar date.");
        var date = LocalDate.parse(value);
        check(date.getYear() >= 1900, "Reference dates must be in 1900 or later.");
        return date;
    }

    private static void text(String value, String label) {
        check(value != null && !value.isBlank(), label + " is required.");
    }

    private static void equal(BigDecimal value, BigDecimal expected, String message) {
        check(value != null && value.compareTo(expected) == 0, message);
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }
}
