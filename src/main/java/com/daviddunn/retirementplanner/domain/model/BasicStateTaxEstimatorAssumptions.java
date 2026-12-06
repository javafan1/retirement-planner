package com.daviddunn.retirementplanner.domain.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;

/** Saved editing inputs only. Percentages are percentage points (for example, 4.25 means 4.25%). */
@JsonDeserialize(using = BasicStateTaxEstimatorAssumptions.Reader.class)
public record BasicStateTaxEstimatorAssumptions(
        int configurationVersion,
        StateTaxJurisdiction jurisdiction,
        BigDecimal planningRate,
        BigDecimal socialSecurityInclusion,
        BigDecimal pensionAnnuityInclusion,
        BigDecimal pretaxDistributionInclusion,
        BigDecimal rothConversionInclusion,
        BigDecimal startingDeduction,
        boolean indexDeduction,
        Review review) {

    public static final int VERSION = 1;

    public enum Review { DRAFT, ACCEPTED }

    public enum Readiness { UNCONFIGURED, NEEDS_REVIEW, ACCEPTED, RESIDENCE_MISMATCH }

    public BasicStateTaxEstimatorAssumptions {
        if (configurationVersion != VERSION) throw new IllegalArgumentException("Unsupported Basic estimator configuration version.");
        Objects.requireNonNull(jurisdiction, "State of residence is required.");
        Objects.requireNonNull(review, "Configuration review state is required.");
        percentage(planningRate, 20, "Planning state tax rate");
        percentage(socialSecurityInclusion, 100, "Social Security inclusion");
        percentage(pensionAnnuityInclusion, 100, "Pension/annuity inclusion");
        percentage(pretaxDistributionInclusion, 100, "Traditional retirement distribution inclusion");
        percentage(rothConversionInclusion, 100, "Roth conversion inclusion");
        if (startingDeduction != null && startingDeduction.signum() < 0) {
            throw new IllegalArgumentException("Starting annual state deduction must be nonnegative.");
        }
    }

    private static void percentage(BigDecimal amount, int maximum, String label) {
        if (amount == null || amount.signum() < 0 || amount.compareTo(BigDecimal.valueOf(maximum)) > 0) {
            throw new IllegalArgumentException(label + " must be between 0% and " + maximum + "%.");
        }
    }

    public static Readiness readiness(BasicStateTaxEstimatorAssumptions saved, StateTaxJurisdiction residence) {
        Objects.requireNonNull(residence);
        if (saved == null) return Readiness.UNCONFIGURED;
        if (saved.jurisdiction != residence) return Readiness.RESIDENCE_MISMATCH;
        return saved.review == Review.ACCEPTED ? Readiness.ACCEPTED : Readiness.NEEDS_REVIEW;
    }

    /** Parse exact decimals and reject coercion even with the legacy plan mapper. */
    public static final class Reader extends JsonDeserializer<BasicStateTaxEstimatorAssumptions> {
        @Override
        public BasicStateTaxEstimatorAssumptions deserialize(JsonParser parser, DeserializationContext context)
                throws IOException {
            require(parser, JsonToken.START_OBJECT, context);
            int version = 0;
            StateTaxJurisdiction state = null;
            BigDecimal rate = null, ss = null, pension = null, pretax = null, conversion = null, deduction = null;
            Boolean indexed = null;
            Review review = null;
            var fields = new HashSet<String>();
            try {
                while (parser.nextToken() == JsonToken.FIELD_NAME) {
                    String name = parser.currentName();
                    if (!fields.add(name)) throw new IllegalArgumentException("Duplicate Basic estimator field.");
                    parser.nextToken();
                    switch (name) {
                        case "configurationVersion" -> {
                            require(parser, JsonToken.VALUE_NUMBER_INT, context);
                            version = parser.getIntValue();
                        }
                        case "jurisdiction" -> {
                            require(parser, JsonToken.VALUE_STRING, context);
                            state = StateTaxJurisdiction.valueOf(parser.getText());
                        }
                        case "planningRate" -> rate = decimal(parser, context);
                        case "socialSecurityInclusion" -> ss = decimal(parser, context);
                        case "pensionAnnuityInclusion" -> pension = decimal(parser, context);
                        case "pretaxDistributionInclusion" -> pretax = decimal(parser, context);
                        case "rothConversionInclusion" -> conversion = decimal(parser, context);
                        case "startingDeduction" -> deduction = parser.hasToken(JsonToken.VALUE_NULL)
                                ? null : decimal(parser, context);
                        case "indexDeduction" -> {
                            if (!parser.hasToken(JsonToken.VALUE_TRUE) && !parser.hasToken(JsonToken.VALUE_FALSE)) {
                                throw new IllegalArgumentException("Deduction indexing must be a boolean.");
                            }
                            indexed = parser.getBooleanValue();
                        }
                        case "review" -> {
                            require(parser, JsonToken.VALUE_STRING, context);
                            review = Review.valueOf(parser.getText());
                        }
                        default -> throw new IllegalArgumentException("Unknown Basic estimator configuration field.");
                    }
                }
                require(parser, JsonToken.END_OBJECT, context);
                if (indexed == null) throw new IllegalArgumentException("Deduction indexing is required.");
                return new BasicStateTaxEstimatorAssumptions(version, state, rate, ss, pension, pretax, conversion,
                        deduction, indexed, review);
            } catch (IllegalArgumentException | NullPointerException invalid) {
                return context.reportInputMismatch(BasicStateTaxEstimatorAssumptions.class,
                        "Invalid Basic estimator configuration.");
            }
        }

        private static BigDecimal decimal(JsonParser parser, DeserializationContext context) throws IOException {
            if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT) && !parser.hasToken(JsonToken.VALUE_NUMBER_FLOAT)) {
                return context.reportInputMismatch(BasicStateTaxEstimatorAssumptions.class,
                        "Basic estimator percentages and currency must be finite JSON numbers.");
            }
            return parser.getDecimalValue();
        }

        private static void require(JsonParser parser, JsonToken token, DeserializationContext context) throws IOException {
            if (!parser.hasToken(token)) {
                context.reportInputMismatch(BasicStateTaxEstimatorAssumptions.class, "Malformed Basic estimator configuration.");
            }
        }
    }
}
