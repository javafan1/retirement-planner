package com.daviddunn.retirementplanner.app.export;

import com.daviddunn.retirementplanner.domain.baseline.ProjectionComparison;
import com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel;
import java.math.BigDecimal;
import java.util.Objects;

/** PDF-only result-time presentation inputs; no JavaFX nodes or calculations. */
public record ProjectionPdfReport(String planName, ProjectionChartModel charts,
        BigDecimal averageEffectiveTaxRate, BigDecimal afterTaxEstateHeirValue,
        ProjectionComparison baselineComparison, String inheritancePlanningDisclosure, String taxableSurvivorshipDisclosure,
        String independentTaxDisclosure, String rothConversionDisclosure) {
    public ProjectionPdfReport(String planName, ProjectionChartModel charts, BigDecimal averageEffectiveTaxRate,
            BigDecimal afterTaxEstateHeirValue, ProjectionComparison baselineComparison, String inheritancePlanningDisclosure,
            String taxableSurvivorshipDisclosure, String independentTaxDisclosure) {
        this(planName, charts, averageEffectiveTaxRate, afterTaxEstateHeirValue, baselineComparison,
                inheritancePlanningDisclosure, taxableSurvivorshipDisclosure, independentTaxDisclosure, "");
    }
    public ProjectionPdfReport(String planName, ProjectionChartModel charts, BigDecimal averageEffectiveTaxRate,
            BigDecimal afterTaxEstateHeirValue, ProjectionComparison baselineComparison) {
        this(planName, charts, averageEffectiveTaxRate, afterTaxEstateHeirValue, baselineComparison, "");
    }
    public ProjectionPdfReport(String planName, ProjectionChartModel charts, BigDecimal averageEffectiveTaxRate,
            BigDecimal afterTaxEstateHeirValue, ProjectionComparison baselineComparison, String inheritancePlanningDisclosure) {
        this(planName, charts, averageEffectiveTaxRate, afterTaxEstateHeirValue, baselineComparison,
                inheritancePlanningDisclosure, "");
    }
    public ProjectionPdfReport(String planName, ProjectionChartModel charts, BigDecimal averageEffectiveTaxRate,
            BigDecimal afterTaxEstateHeirValue, ProjectionComparison baselineComparison, String inheritancePlanningDisclosure,
            String taxableSurvivorshipDisclosure) {
        this(planName, charts, averageEffectiveTaxRate, afterTaxEstateHeirValue, baselineComparison,
                inheritancePlanningDisclosure, taxableSurvivorshipDisclosure, "");
    }

    public ProjectionPdfReport {
        Objects.requireNonNull(rothConversionDisclosure);
        Objects.requireNonNull(independentTaxDisclosure);
        Objects.requireNonNull(taxableSurvivorshipDisclosure);
        Objects.requireNonNull(planName);
        Objects.requireNonNull(charts);
        Objects.requireNonNull(averageEffectiveTaxRate);
        Objects.requireNonNull(afterTaxEstateHeirValue);
        Objects.requireNonNull(inheritancePlanningDisclosure);
    }
}
