package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** Versioned annual estimated settlement. Its estimate retains both executable policy identifiers. */
@JsonDeserialize(using = BasicEstimatedStateTaxSettlement.Reader.class)
public record BasicEstimatedStateTaxSettlement(
        BasicStateTaxEstimator.AnnualContext context, BasicStateTaxEstimator.Estimate estimate) {
    public BasicEstimatedStateTaxSettlement {
        Objects.requireNonNull(context, "Basic estimate requires its annual context.");
        Objects.requireNonNull(estimate, "Basic estimate evidence is required.");
        var replay = BasicStateTaxEstimator.priceClassified(estimate.assumptions(), estimate.federalIncome(), context);
        if (!replay.equals(estimate)) {
            throw new IllegalArgumentException("Retained Basic state estimate differs from arithmetic replay.");
        }
    }

    public static BasicEstimatedStateTaxSettlement price(BasicStateTaxEstimatorAssumptions assumptions,
            StateTaxJurisdiction residence, TaxIncome income, FederalTaxCalculation federal,
            BasicStateTaxEstimator.AnnualContext context) {
        return new BasicEstimatedStateTaxSettlement(context,
                BasicStateTaxEstimator.evaluate(assumptions, residence, income, federal, context));
    }

    /** Reconcile typed rows independently of the estimate's saved income category amounts. */
    public void validateAnnual(int year, FederalTaxCalculation federal, List<IncomeSourceAttribution> sources,
            BigDecimal openingRmd, BigDecimal distributedRmd, BigDecimal executedConversion) {
        if (year != context.taxYear() || sum(sources, Kind.OPENING_RMD).compareTo(openingRmd) != 0
                || sum(sources, Kind.RMD).compareTo(distributedRmd) != 0
                || sum(sources, Kind.ROTH_CONVERSION).compareTo(executedConversion) != 0) {
            throw new IllegalArgumentException("Basic state estimate does not match the annual distributions or conversion.");
        }
        var receipts = sources.stream().flatMap(source -> source.niit().stream()).toList();
        if (!receipts.equals(federal.niit().stream().toList())
                || federal.niit().filter(value -> value.boundedExclusions() != null).isPresent()
                || sources.stream().anyMatch(source -> source.calculationMode().isPresent()
                        && (!receipts.isEmpty() || source.calculationMode().orElseThrow()
                                == com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED))) {
            throw new IllegalArgumentException("Estimator NIIT evidence differs from its federal calculation.");
        }
        var grossSocialSecurity = sources.stream().filter(row -> row.kind() == Kind.SOCIAL_SECURITY)
                .map(IncomeSourceAttribution::grossAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        var distributions = sum(sources, Kind.OPENING_RMD, Kind.RMD, Kind.ORDINARY_RETIREMENT_WITHDRAWAL);
        var income = new TaxIncome(sum(sources, Kind.PENSION), grossSocialSecurity, distributions,
                executedConversion, sum(sources, Kind.INTEREST), sources)
                .withConditionalOrdinaryIncome(sum(sources, source -> source.conditionalBenefit().isPresent()));
        var replay = BasicStateTaxIncome.classify(income, federal, year);
        var retained = estimate.federalIncome();
        if (replay.socialSecurity().compareTo(retained.socialSecurity()) != 0
                || replay.pensionAnnuity().compareTo(retained.pensionAnnuity()) != 0
                || replay.pretaxDistributions().compareTo(retained.pretaxDistributions()) != 0
                || replay.rothConversions().compareTo(retained.rothConversions()) != 0
                || replay.other().compareTo(retained.other()) != 0
                || replay.federalAgi().compareTo(retained.federalAgi()) != 0) {
            throw new IllegalArgumentException("Basic state estimate does not match annual federal source evidence.");
        }
    }

    private static BigDecimal sum(List<IncomeSourceAttribution> sources, Kind... kinds) {
        return sum(sources, source -> Stream.of(kinds).anyMatch(kind -> source.kind() == kind));
    }

    private static BigDecimal sum(List<IncomeSourceAttribution> sources, Predicate<IncomeSourceAttribution> filter) {
        return sources.stream().filter(filter)
                .map(source -> source.modeledTaxableAmount().orElseThrow(() ->
                        new IllegalArgumentException("Retained Basic state estimate lacks taxable source evidence.")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static final class Reader extends JsonDeserializer<BasicEstimatedStateTaxSettlement> {
        private static final JsonMapper STRICT = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES,
                        DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                        DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS,
                        DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .build();

        private record Wire(BasicStateTaxEstimator.AnnualContext context, BasicStateTaxEstimator.Estimate estimate) {
        }

        @Override
        public BasicEstimatedStateTaxSettlement deserialize(JsonParser parser, DeserializationContext context)
                throws IOException {
            var wire = STRICT.readValue(parser, Wire.class);
            try {
                return new BasicEstimatedStateTaxSettlement(wire.context(), wire.estimate());
            } catch (IllegalArgumentException | NullPointerException invalid) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser,
                        "Invalid Basic estimated settlement evidence.", invalid);
            }
        }
    }
}
