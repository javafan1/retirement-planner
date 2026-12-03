package com.daviddunn.retirementplanner.app.export;

import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjection;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ProjectionCsvExporter {

    public void export(
            Projection projection,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections,
            Path file)
            throws IOException {

        if (projection == null
                || projection.isEmpty()) {

            throw new IllegalArgumentException(
                    "Projection cannot be empty.");
        }

        if (projection.getYears().getFirst().arkansasValidationTax().isPresent()) {
            ArkansasValidationReport.capture(projection).writeCsv(file);
            return;
        }
        if (nonInvestableProjections == null) {
            nonInvestableProjections =
                    List.of();
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(file)) {

            boolean stateEnabled = !projection.getYears().getFirst().stateLocalTaxesDisabled();
            boolean individual = !projection.getYears().getFirst().getSocialSecurityResult().hasSpouse();
            boolean iowa = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction()
                    == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA;
            boolean arizona = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction()
                    == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ;
            boolean northCarolina = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction()
                    == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC;
            boolean kentucky = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction()
                    == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY;
            boolean georgia = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA;
            boolean oklahoma = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK;
            boolean mississippi = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS;
            boolean alabama = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL;
            boolean virginia = stateEnabled && projection.getYears().getFirst().getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA;
            if (individual) writeIndividualHeader(writer, iowa, arizona, northCarolina, kentucky, georgia, virginia, oklahoma, mississippi, alabama); else writeHeader(writer, iowa, arizona, northCarolina, kentucky, georgia, virginia, oklahoma, mississippi, alabama);

            for (ProjectionYear year :
                    projection.getYears()) {

                if (individual) writeIndividualYear(writer, year, nonInvestableProjections); else writeYear(
                        writer,
                        year,
                        nonInvestableProjections);
            }
        }
    }


    private void writeHeader(
            BufferedWriter writer, boolean iowa, boolean arizona, boolean northCarolina, boolean kentucky, boolean georgia, boolean virginia, boolean oklahoma, boolean mississippi, boolean alabama)
            throws IOException {

        writer.write(
                "Projection Year,"
                        + "Calendar Year,"
                        + "Primary Age,"
                        + "Beginning Investable Assets,"
                        + "Investment Growth,"
                        + "Guaranteed Income,"
                        + "Primary Own Social Security,"
                        + "Spouse Own Social Security,"
                        + "Primary Survivor Candidate,"
                        + "Spouse Survivor Candidate,"
                        + "Primary Selected Social Security Benefit,"
                        + "Spouse Selected Social Security Benefit,"
                        + "Household Social Security,"
                        + "Annual Expenses,"
                        + "Cash Flow Need,"
                        + "Portfolio Withdrawal,"
                        + "Required Minimum Distribution,"
                        + "RMD Distributed Before Projection,"
                        + "RMD Distributed In Projection,"
                        + "Excess RMD,"
                        + "Beginning Retained Non-Qualified Assets,"
                        + "Retained Non-Qualified Asset Growth,"
                        + "Retained Household Surplus,"
                        + "Retained from Excess RMD,"
                        + "Retained from Guaranteed Income,"
                        + "Tax Funding Withdrawal,"
                        + "Requested Roth Conversion,"
                        + "Primary Roth Conversion,"
                        + "Spouse Roth Conversion,"
                        + "Roth Conversion,"
                        + "Roth Conversion Shortfall,"
                        + "Ending Retained Non-Qualified Assets,"
                        + "Ending Investable Assets,"
                        + "Non-Investable Assets,"
                        + "Net Worth,"
                        + "Adjusted Gross Income,"
                        + "Taxable Social Security,"
                        + "Federal Taxable Income,"
                        + "Federal Standard Deduction,"
                        + "Federal Income Tax,"
                        + "Michigan Retirement Income,"
                        + "Michigan Retirement Deduction,"
                        + "Michigan Taxable Income,"
                        + "State Income Tax,"
                        + "Total Income Tax,"
                        + "Combined Effective Tax Rate,"
                        + "Annual Medicare Premium,"
                        + "Monthly Part B Premium,"
                        + "Monthly Part D Premium,"
                        + "IRMAA Bracket,"
                        + "Estimated Heir Tax,"
                        + "After-Tax Estate Value,State of Residence,State Tax Calculation");

        if (iowa) writer.write(",Iowa Planning Limitations");
        if (arizona) writer.write(",Arizona Planning Limitations");
        if (northCarolina) writer.write(",North Carolina Planning Limitations");
        if (kentucky) writer.write(",Kentucky Planning Limitations");
        if (georgia) writer.write(",Georgia Planning Limitations");
        if (oklahoma) writer.write(",Oklahoma Planning Limitations");
        if (mississippi) writer.write(",Mississippi Planning Limitations");
        if (alabama) writer.write(",Alabama Planning Limitations");
        if (virginia) writer.write(",Virginia Planning Limitations");
        writer.newLine();
    }


    private void writeYear(
            BufferedWriter writer,
            ProjectionYear year,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections)
            throws IOException {

        BigDecimal nonInvestableValue =
                getNonInvestableAssetValue(
                        year.getCalendarYear(),
                        nonInvestableProjections);

        BigDecimal netWorth =
                year.getEndingInvestableAssets()
                        .add(nonInvestableValue);

        writeRow(
                writer,
                year,

                year.getProjectionYear(),
                year.getCalendarYear(),
                year.getPrimaryPersonAge(),

                year.getBeginningInvestableAssets(),
                year.getInvestmentGrowth(),
                year.getGuaranteedIncome(),
                year.getSocialSecurityResult()
                        .primaryOwnBenefit(),
                year.getSocialSecurityResult()
                        .spouseOwnBenefit(),
                year.getSocialSecurityResult()
                        .primarySurvivorCandidate(),
                year.getSocialSecurityResult()
                        .spouseSurvivorCandidate(),
                year.getSocialSecurityResult()
                        .primarySelection()
                        .getDisplayName(),
                year.getSocialSecurityResult()
                        .spouseSelection()
                        .getDisplayName(),
                year.getSocialSecurityResult()
                        .householdBenefit(),
                year.getAnnualExpenses(),
                year.getCashFlowNeed(),
                year.getPortfolioWithdrawal(),
                year.getRequiredMinimumDistribution(),
                year.getRmdDistributedBeforeProjection(),
                year.getRmdDistributedInProjection(),
                year.getExcessRmd(),
                year.getBeginningRetainedNonQualifiedAssets(),
                year.getRetainedNonQualifiedAssetGrowth(),
                year.getRetainedHouseholdSurplus(),
                year.getRetainedFromExcessRmd(),
                year.getRetainedFromGuaranteedIncome(),
                year.getTaxFundingWithdrawal(),
                year.getRequestedRothConversion(),
                year.getPrimaryRothConversion(),
                year.getSpouseRothConversion(),
                year.getRothConversion(),
                year.getRothConversionShortfall(),
                year.getEndingRetainedNonQualifiedAssets(),
                year.getEndingInvestableAssets(),

                nonInvestableValue,
                netWorth,

                year.getAdjustedGrossIncome(),
                year.getTaxableSocialSecurity(),
                year.getFederalTaxableIncome(),
                year.getFederalStandardDeduction(),
                year.getFederalIncomeTax(),

                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganRetirementIncome() : null,
                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganRetirementDeduction() : null,
                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganTaxableIncome() : null,
                year.getStateIncomeTax(),
                year.getTotalIncomeTax(),
                year.getCombinedEffectiveTaxRate(),

                year.getAnnualMedicarePremium(),
                year.getMonthlyPartBPremium(),
                year.getMonthlyPartDPremium(),
                year.getIrmaaBracketDisplay(),

                year.getEstimatedHeirTax(),
                year.getAfterTaxEstateValue(), year.getStateTaxJurisdiction().name(), year.stateLocalTaxesDisabled() ? "DISABLED" : "SIMPLIFIED_STATE_ESTIMATE");
    }


    private void writeIndividualHeader(
            BufferedWriter writer, boolean iowa, boolean arizona, boolean northCarolina, boolean kentucky, boolean georgia, boolean virginia, boolean oklahoma, boolean mississippi, boolean alabama)
            throws IOException {

        writer.write(
                "Projection Year,"
                        + "Calendar Year,"
                        + "Primary Age,"
                        + "Beginning Investable Assets,"
                        + "Investment Growth,"
                        + "Guaranteed Income,"
                        + "Primary Own Social Security,"
                        + "Primary Selected Social Security Benefit,"
                        + "Household Social Security,"
                        + "Annual Expenses,"
                        + "Cash Flow Need,"
                        + "Portfolio Withdrawal,"
                        + "Required Minimum Distribution,"
                        + "RMD Distributed Before Projection,"
                        + "RMD Distributed In Projection,"
                        + "Excess RMD,"
                        + "Beginning Retained Non-Qualified Assets,"
                        + "Retained Non-Qualified Asset Growth,"
                        + "Retained Household Surplus,"
                        + "Retained from Excess RMD,"
                        + "Retained from Guaranteed Income,"
                        + "Tax Funding Withdrawal,"
                        + "Requested Roth Conversion,"
                        + "Primary Roth Conversion,"
                        + "Roth Conversion,"
                        + "Roth Conversion Shortfall,"
                        + "Ending Retained Non-Qualified Assets,"
                        + "Ending Investable Assets,"
                        + "Non-Investable Assets,"
                        + "Net Worth,"
                        + "Adjusted Gross Income,"
                        + "Taxable Social Security,"
                        + "Federal Taxable Income,"
                        + "Federal Standard Deduction,"
                        + "Federal Income Tax,"
                        + "Michigan Retirement Income,"
                        + "Michigan Retirement Deduction,"
                        + "Michigan Taxable Income,"
                        + "State Income Tax,"
                        + "Total Income Tax,"
                        + "Combined Effective Tax Rate,"
                        + "Annual Medicare Premium,"
                        + "Monthly Part B Premium,"
                        + "Monthly Part D Premium,"
                        + "IRMAA Bracket,"
                        + "Estimated Heir Tax,"
                        + "After-Tax Estate Value,State of Residence,State Tax Calculation");

        if (iowa) writer.write(",Iowa Planning Limitations");
        if (arizona) writer.write(",Arizona Planning Limitations");
        if (northCarolina) writer.write(",North Carolina Planning Limitations");
        if (kentucky) writer.write(",Kentucky Planning Limitations");
        if (georgia) writer.write(",Georgia Planning Limitations");
        if (virginia) writer.write(",Virginia Planning Limitations");
        if (oklahoma) writer.write(",Oklahoma Planning Limitations");
        if (mississippi) writer.write(",Mississippi Planning Limitations");
        if (alabama) writer.write(",Alabama Planning Limitations");
        writer.newLine();
    }


    private void writeIndividualYear(
            BufferedWriter writer,
            ProjectionYear year,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections)
            throws IOException {

        BigDecimal nonInvestableValue =
                getNonInvestableAssetValue(
                        year.getCalendarYear(),
                        nonInvestableProjections);

        BigDecimal netWorth =
                year.getEndingInvestableAssets()
                        .add(nonInvestableValue);

        writeRow(
                writer,
                year,

                year.getProjectionYear(),
                year.getCalendarYear(),
                year.getPrimaryPersonAge(),

                year.getBeginningInvestableAssets(),
                year.getInvestmentGrowth(),
                year.getGuaranteedIncome(),
                year.getSocialSecurityResult()
                        .primaryOwnBenefit(),
                year.getSocialSecurityResult()
                        .primarySelection()
                        .getDisplayName(),
                year.getSocialSecurityResult()
                        .householdBenefit(),
                year.getAnnualExpenses(),
                year.getCashFlowNeed(),
                year.getPortfolioWithdrawal(),
                year.getRequiredMinimumDistribution(),
                year.getRmdDistributedBeforeProjection(),
                year.getRmdDistributedInProjection(),
                year.getExcessRmd(),
                year.getBeginningRetainedNonQualifiedAssets(),
                year.getRetainedNonQualifiedAssetGrowth(),
                year.getRetainedHouseholdSurplus(),
                year.getRetainedFromExcessRmd(),
                year.getRetainedFromGuaranteedIncome(),
                year.getTaxFundingWithdrawal(),
                year.getRequestedRothConversion(),
                year.getPrimaryRothConversion(),

                year.getRothConversion(),
                year.getRothConversionShortfall(),
                year.getEndingRetainedNonQualifiedAssets(),
                year.getEndingInvestableAssets(),

                nonInvestableValue,
                netWorth,

                year.getAdjustedGrossIncome(),
                year.getTaxableSocialSecurity(),
                year.getFederalTaxableIncome(),
                year.getFederalStandardDeduction(),
                year.getFederalIncomeTax(),

                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganRetirementIncome() : null,
                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganRetirementDeduction() : null,
                !year.stateLocalTaxesDisabled() && year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI ? year.getMichiganTaxableIncome() : null,
                year.getStateIncomeTax(),
                year.getTotalIncomeTax(),
                year.getCombinedEffectiveTaxRate(),

                year.getAnnualMedicarePremium(),
                year.getMonthlyPartBPremium(),
                year.getMonthlyPartDPremium(),
                year.getIrmaaBracketDisplay(),

                year.getEstimatedHeirTax(),
                year.getAfterTaxEstateValue(), year.getStateTaxJurisdiction().name(), year.stateLocalTaxesDisabled() ? "DISABLED" : "SIMPLIFIED_STATE_ESTIMATE");
    }


    private BigDecimal getNonInvestableAssetValue(
            int calendarYear,
            List<NonInvestableAssetProjection>
                    projections) {

        return projections.stream()
                .filter(projection ->
                        projection.getCalendarYear()
                                == calendarYear)
                .findFirst()
                .map(NonInvestableAssetProjection::
                        getTotalValue)
                .orElse(BigDecimal.ZERO);
    }


    private void writeRow(
            BufferedWriter writer,
            ProjectionYear year,
            Object... values)
            throws IOException {

        for (int i = 0;
             i < values.length;
             i++) {

            if (i > 0) {
                writer.write(",");
            }

            writer.write(
                    escape(
                            values[i]));
        }

        if (!year.stateLocalTaxesDisabled() && (year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS
                || year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL)) {
            writer.write(",");
            writer.write(escape(String.join(" ", year.stateTaxCalculation().orElseThrow().limitations())));
        }
        writer.newLine();
    }


    private String escape(
            Object value) {

        if (value == null) {
            return "";
        }

        String text =
                value.toString();

        if (text.contains(",")
                || text.contains("\"")
                || text.contains("\n")
                || text.contains("\r")) {

            return "\""
                    + text.replace(
                    "\"",
                    "\"\"")
                    + "\"";
        }

        return text;
    }
}
