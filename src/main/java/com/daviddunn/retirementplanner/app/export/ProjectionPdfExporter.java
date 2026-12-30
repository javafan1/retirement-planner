package com.daviddunn.retirementplanner.app.export;

import com.daviddunn.retirementplanner.domain.model.DeathScenarioAssumptions;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjection;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ProjectionPdfExporter {

    private static final float PAGE_WIDTH =
            PDRectangle.LETTER.getHeight();

    private static final float PAGE_HEIGHT =
            PDRectangle.LETTER.getWidth();

    private static final float MARGIN = 36;

    private static final float CONTENT_WIDTH =
            PAGE_WIDTH - (MARGIN * 2);

    private static final float ROW_HEIGHT = 18;

    private static final float FONT_SIZE = 8;

    private static final float HEADER_FONT_SIZE = 20;

    private static final float SECTION_FONT_SIZE = 12;

    /*
     * Colors chosen to resemble the Results Summary UI.
     */
    private static final PDColor BLUE =
            new PDColor(
                    new float[]{0.18f, 0.39f, 0.67f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor LIGHT_BLUE =
            new PDColor(
                    new float[]{0.91f, 0.95f, 0.98f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor PURPLE =
            new PDColor(
                    new float[]{0.42f, 0.29f, 0.60f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor LIGHT_PURPLE =
            new PDColor(
                    new float[]{0.95f, 0.92f, 0.98f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor ORANGE =
            new PDColor(
                    new float[]{0.90f, 0.52f, 0.12f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor LIGHT_ORANGE =
            new PDColor(
                    new float[]{0.99f, 0.95f, 0.88f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor GREEN =
            new PDColor(
                    new float[]{0.25f, 0.55f, 0.35f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor LIGHT_GREEN =
            new PDColor(
                    new float[]{0.91f, 0.97f, 0.92f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor GRAY =
            new PDColor(
                    new float[]{0.45f, 0.45f, 0.45f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor LIGHT_GRAY =
            new PDColor(
                    new float[]{0.94f, 0.94f, 0.94f},
                    PDDeviceRGB.INSTANCE);

    private static final PDColor WHITE =
            new PDColor(
                    new float[]{1f, 1f, 1f},
                    PDDeviceRGB.INSTANCE);

    private static final PDType1Font FONT_NORMAL =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA);

    private static final PDType1Font FONT_BOLD =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD);

    private ProjectionPdfReport report;
    private PDDocument document;

    private PDPage page;

    private PDPageContentStream content;

    private float currentY;


    public void export(
            RetirementPlan plan,
            Projection projection,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections,
            ProjectionPdfReport report,
            Path file)
            throws IOException {

        if (plan == null) {
            throw new IllegalArgumentException(
                    "Retirement plan is required.");
        }


        if (projection == null
                || projection.isEmpty()) {

            throw new IllegalArgumentException(
                    "Projection cannot be empty.");
        }

        if (projection.getYears().getFirst().arkansasValidationTax().isPresent()) {
            ArkansasValidationReport.capture(projection).writePdf(file,
                    report == null ? "" : report.inheritancePlanningDisclosure());
            return;
        }
        if (nonInvestableProjections == null) {
            nonInvestableProjections =
                    List.of();
        }

        this.report = java.util.Objects.requireNonNull(report);
        if (report.charts().years().isEmpty()) throw new IllegalArgumentException("Chart data is required.");
        document = new PDDocument();

        try {

            startPage();

            writeTitle(
                    plan,
                    projection);

            writeKeyResults(
                    projection,
                    nonInvestableProjections);

            writeBaselineComparison();
            finishPage();
            new ProjectionPdfCharts(report).appendTo(document);
            startPage();
            writeProjectionTable(projection, nonInvestableProjections);
            writeStateTaxTable(projection, plan.getHousehold().hasSpouse());
            finishPage();
            startPage();
            var firstYear = projection.getYears().getFirst();
            writeKeyAssumptions(plan, firstYear.stateLocalTaxesDisabled() ? null : firstYear.getStateTaxJurisdiction(),
                    firstYear.basicEstimatedStateTax().isPresent());
            if (firstYear.stateLocalTaxesDisabled()) {
                writeKeyValue("State and local income taxes", "Disabled ($0)", GRAY);
                writeKeyValue("Selected residence", firstYear.getStateTaxJurisdiction().displayName(), GRAY);
                if (report.independentTaxDisclosure().isEmpty()) {
                    writeKeyValue("Federal calculation mode",
                            com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(projection).label(), GRAY);
                }
            }
            if (!report.inheritancePlanningDisclosure().isEmpty()) {
                writeKeyValue("Inheritance planning", report.inheritancePlanningDisclosure(), GRAY);
            }
            if (!report.rothConversionDisclosure().isEmpty()) {
                writeKeyValue("Roth conversions", report.rothConversionDisclosure(), GRAY);
            }
            if (plan.getHousehold().hasSpouse() && !report.taxableSurvivorshipDisclosure().isEmpty()) {
                writeKeyValue("Applied account policy", report.taxableSurvivorshipDisclosure(), GRAY);
            }
            writeTaxableSuccession(projection);
            for (var balance : firstYear.getEndingAccountSnapshots()) {
                var account = balance.getAccount();
                if (account.getType().isSepOrSimpleIra() || account.getType().requiresExpandedEmployerFederalProfile()) {
                    writeKeyValue(account.getType().toString(), account.getName()
                            + " (original owner: " + account.getOwnership() + ")", GRAY);
                }
            }
            writeRetirementSuccessionReceipts(projection, firstYear.basicEstimatedStateTax().isPresent()
                    || !report.independentTaxDisclosure().isEmpty()
                    || firstYear.stateLocalTaxesDisabled() && plan.getFinancialCalculationMode()
                            == com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
            if (!report.independentTaxDisclosure().isEmpty()) {
                writeSectionHeading("INDEPENDENT TAX POLICY", BLUE);
                writeKeyValue("Accepted source", report.independentTaxDisclosure(), GRAY);
                if (firstYear.basicEstimatedStateTax().isPresent() && plan.getHousehold().hasSpouse()) {
                    writeHouseholdEstimate(projection);
                }
                boolean scopeDisplayed = false;
                for (var year : projection.getYears()) for (var source : year.getIncomeSources()) {
                    if (source.niit().isPresent()) {
                        var receipt = source.niit().orElseThrow();
                        var exclusions = receipt.boundedExclusions();
                        if (exclusions != null) {
                            if (!scopeDisplayed) writeKeyValue("NIIT modeling", exclusions.disclosure(), GRAY);
                            scopeDisplayed = true;
                            writeKeyValue(year.getCalendarYear() + " / Household RMD",
                                    conditionalMoney(year.getRequiredMinimumDistribution()), GRAY);
                            writeKeyValue(year.getCalendarYear() + " / NIIT scope", exclusions.annualDisclosure(), GRAY);
                        }
                        writeKeyValue(year.getCalendarYear() + " / Federal NIIT",
                                conditionalMoney(receipt.tax()), GRAY);
                    }
                }
            }
            writeConditionalBenefits(plan,projection);
            finishPage();
            addPageNumbers();
            document.save(
                    file.toFile());

        } finally {

            document.close();
        }
    }

    private void writeTaxableSuccession(Projection projection) throws IOException {
        var seen = java.util.Collections.newSetFromMap(
                new java.util.IdentityHashMap<com.daviddunn.retirementplanner.domain.financial.Account, Boolean>());
        boolean heading = false;
        for (var year : projection.getYears()) {
            for (var balance : year.getEndingAccountSnapshots()) {
                var authority = balance.taxableSuccession();
                if (authority == null || !seen.add(balance.getAccount())) continue;
                if (!heading) {
                    ensureSpace(55);
                    writeSectionHeading("TAXABLE AND CASH ACCOUNT OWNERSHIP", BLUE);
                    heading = true;
                }
                var account = balance.getAccount();
                writeKeyValue(account.getName(), "Original owner: " + account.getOwnership()
                        + ". Effective owner: " + authority.survivor()
                        + " from January 1, " + authority.deathYear() + ".", GRAY);
            }
        }
    }

    private void writeRetirementSuccessionReceipts(Projection projection, boolean includeAllReceipts) throws IOException {
        var deathYear = com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_401K_V1;
        var iraDeathYear = com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_IRA_V1;
        var treatments = projection.getYears().stream().flatMap(year -> year.getIncomeSources().stream())
                .flatMap(source -> source.successorRmd().stream()).map(receipt -> receipt.treatment()).toList();
        boolean combinedDeathYear = treatments.contains(deathYear) && treatments.contains(iraDeathYear);
        boolean showEmployerRollovers = includeAllReceipts && projection.getYears().stream()
                .anyMatch(year -> !year.spousal401kRollovers().isEmpty() || !year.beneficiary401kRmds().isEmpty());
        for (var year : projection.getYears()) {
            if (showEmployerRollovers) {
                for (var rollover : year.spousal401kRollovers()) {
                    var original = rollover.source();
                    writeKeyValue(year.getCalendarYear() + " / Pretax direct rollover",
                            original.type() + " " + original.name() + " (" + original.owner() + ") to "
                                    + rollover.survivor() + " virtual Traditional IRA, "
                                    + conditionalMoney(rollover.eligibleTransferredBalance()), GRAY);
                }
            }
            for (var source : year.getIncomeSources()) {
                var account = source.account().orElse(null);
                if (includeAllReceipts
                        && account != null && source.destination().isPresent()
                        && source.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION) {
                    writeKeyValue(year.getCalendarYear() + " / Roth conversion",
                            com.daviddunn.retirementplanner.app.projection.RothConversionReporting.transfer(source) + ", "
                                    + conditionalMoney(source.grossAmount()), GRAY);
                    continue;
                }
                if (account == null || (!includeAllReceipts && !combinedDeathYear
                        && account.type() != com.daviddunn.retirementplanner.domain.model.AccountType.ROLLOVER_IRA
                        && !account.type().isSepOrSimpleIra()
                        && !account.type().requiresExpandedEmployerFederalProfile()
                        && !(year.stateLocalTaxesDisabled()
                            && account.type() == com.daviddunn.retirementplanner.domain.model.AccountType.TRADITIONAL_403B))
                        || (source.successorRmd().isEmpty() && source.successorOrdinary().isEmpty()
                            && source.successorConversion().isEmpty())) continue;
                String label = year.basicEstimatedStateTax().isPresent() && source.successorOrdinary().isPresent()
                        ? source.purpose().name().replace('_', ' ') : source.kind().name().replace('_', ' ');
                writeKeyValue(year.getCalendarYear() + " / " + account.type() + " " + label,
                        account.name() + " (" + account.owner() + ") to " + source.owner().orElseThrow()
                                + ", " + conditionalMoney(source.grossAmount()), GRAY);
            }
        }
    }

    /** Original supplied frozen inputs plus completed receipts only; no evaluator or projection. */
    private void writeConditionalBenefits(RetirementPlan plan, Projection projection) throws IOException {
        if (plan.getIndependentTaxPolicy() == null && plan.getFinancialCalculationMode() != null) {
            ensureSpace(55);
            writeSectionHeading("FINANCIAL CALCULATION MODE", BLUE);
            writeKeyValue("Original mode", plan.getFinancialCalculationMode().label(), GRAY);
            var bounded = projection.getYears().stream().flatMap(year -> year.getIncomeSources().stream())
                    .flatMap(source -> source.niit().stream()).map(
                            com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation::boundedExclusions)
                    .filter(java.util.Objects::nonNull).findFirst();
            writeKeyValue("NIIT modeling", bounded.map(
                    com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions::disclosure)
                    .orElseGet(() -> plan.getFinancialCalculationMode().disclosure()), GRAY);
            for (var year : projection.getYears()) for (var source : year.getIncomeSources()) if (source.niit().isPresent()) {
                var evidence = source.niit().orElseThrow();
                writeKeyValue(year.getCalendarYear()+" / Federal NIIT",conditionalMoney(evidence.tax())
                        + " included in federal tax; MAGI " + conditionalMoney(evidence.magi()) + "; threshold " + conditionalMoney(evidence.threshold()),GRAY);
                if (evidence.boundedExclusions() != null) {
                    writeKeyValue(year.getCalendarYear() + " / NIIT scope", evidence.boundedExclusions().annualDisclosure(), GRAY);
                }
            }
        }
        var premiums = com.daviddunn.retirementplanner.app.projection.ContractualPremiumDisclosures.lines(plan.getHousehold(), "Original plan");
        if (!premiums.isEmpty()) {
            ensureSpace(55);
            writeSectionHeading("CONTRACTUAL INSURANCE PREMIUMS", BLUE);
            for (var premium : premiums) writeKeyValue("Contractual expense", premium, GRAY);
        }
        if (plan.getConditionalBenefits().isEmpty()) return;
        ensureSpace(55);
        writeSectionHeading("CONDITIONAL BENEFITS",BLUE);
        boolean lifePrincipal = com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefits.hasExcludedPrincipal(plan.getConditionalBenefits());
        boolean annuities = com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefits.hasAnnuity(plan.getConditionalBenefits());
        writeKeyValue("Planning scope", lifePrincipal || annuities
                ? "Original tax characters apply independently; household retained non-qualified cash. Future triggers are not current income."
                : "Fully taxable non-pension receipts; household retained non-qualified cash. Future triggers are not current income.",GRAY);
        if (lifePrincipal) {
            writeKeyValue("Excluded principal", com.daviddunn.retirementplanner.app.projection.ConditionalBenefitDisclosures.LIFE_PRINCIPAL_SCOPE,GRAY);
            writeKeyValue("Original qualification assertion", com.daviddunn.retirementplanner.app.projection.ConditionalBenefitDisclosures.LIFE_QUALIFICATION,GRAY);
        }
        if (annuities) {
            for (var line : com.daviddunn.retirementplanner.app.projection.ConditionalBenefitDisclosures.lines(plan,"Original plan"))
                if (line.contains("annuity tax facts") || line.contains("Already purchased nonqualified")) writeKeyValue("Nonqualified annuity",line,GRAY);
        }
        for (var definition : plan.getConditionalBenefits()) {
            String trigger = definition.trigger().type().toString() + (definition.trigger().date() == null
                    ? " / " + definition.trigger().person() + (definition.trigger().age() == null ? "" : " age " + definition.trigger().age())
                    : " / " + definition.trigger().date());
            String timing = (definition.notBefore() == null ? "" : "; not before " + definition.notBefore())
                    + (definition.endDate() == null ? "" : "; end " + definition.endDate())
                    + (definition.coverageStart() == null && definition.coverageEnd() == null ? "" : "; covered trigger "
                    + (definition.coverageStart() == null ? "any start" : definition.coverageStart()) + " to "
                    + (definition.coverageEnd() == null ? "no end" : definition.coverageEnd()));
            writeKeyValue(definition.label(),conditionalMoney(definition.grossAmount())
                    + (definition.paymentPattern() == com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PaymentPattern.MONTHLY_RECURRING ? " per month" : " one-time lump sum")
                    + "; recipient " + definition.recipient() + "; trigger " + trigger
                    + (definition.paymentPattern() == com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PaymentPattern.MONTHLY_RECURRING
                    ? "; annual escalation " + String.format(java.util.Locale.US,"%.2f%%",definition.annualEscalationRate().movePointRight(2)) + " from first eligible payment year" : "") + timing
                    + (lifePrincipal || annuities ? "; tax character " + definition.taxCharacter() : ""),GRAY);
        }
        boolean any = false;
        for (var year : projection.getYears()) for (var source : year.getIncomeSources()) if (source.conditionalBenefit().isPresent()) {
            var receipt = source.conditionalBenefit().orElseThrow(); any = true;
            writeKeyValue(year.getCalendarYear() + " / " + receipt.label(),
                    (receipt.pattern() == com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PaymentPattern.ONE_TIME_LUMP_SUM ? "Lump sum; event " + receipt.eventDate() : "Monthly income; " + receipt.months() + (receipt.annuityBasis() == null ? " payments; " : " eligible payments; ") + receipt.paymentStart() + " through " + receipt.paymentEnd())
                    + "; recipient " + receipt.recipient() + "; gross " + conditionalMoney(receipt.gross()) + "; taxable " + conditionalMoney(receipt.taxable())
                    + (receipt.annuityBasis() != null ? "; investment recovery " + conditionalMoney(receipt.excluded())
                        + "; closing recoverable investment " + conditionalMoney(receipt.annuityBasis().closing())
                        : lifePrincipal ? "; excluded principal " + conditionalMoney(receipt.excluded()) : ""),GRAY);
        }
        if (annuities && plan.getFinancialCalculationMode() == null) for(var year : projection.getYears()) for(var source : year.getIncomeSources()) if(source.niit().isPresent()) {
            var evidence = source.niit().orElseThrow();
            writeKeyValue(year.getCalendarYear()+" / Federal NIIT",conditionalMoney(evidence.tax())
                    + " included in federal tax; MAGI " + conditionalMoney(evidence.magi()) + "; threshold " + conditionalMoney(evidence.threshold())
                    + "; taxable annuity income " + conditionalMoney(evidence.taxableAnnuities()) + "; taxable interest " + conditionalMoney(evidence.taxableInterest()),GRAY);
        }
        if (!any) writeKeyValue("Completed projection receipts","No conditional receipt facts are recorded in the original annual data. Definitions alone do not establish execution.",GRAY);
    }
    private static String conditionalMoney(BigDecimal amount) { return String.format(java.util.Locale.US,"$%,.2f",amount); }


    private void startPage()
            throws IOException {

        page =
                new PDPage(
                        new PDRectangle(PAGE_WIDTH, PAGE_HEIGHT));

        document.addPage(page);

        content =
                new PDPageContentStream(
                        document,
                        page);

        currentY =
                PAGE_HEIGHT - MARGIN;
    }


    private void finishPage()
            throws IOException {

        if (content != null) {
            content.close();
            content = null;
        }
    }


    private void ensureSpace(float height) throws IOException {
        if (currentY < MARGIN + height) { finishPage(); startPage(); }
    }

    private void addPageNumbers() throws IOException { PdfReportSupport.pageNumbers(document); }

    private void writeBaselineComparison() throws IOException {
        var baseline = report.baselineComparison();
        if (baseline != null && baseline.calculationMode() != null)
            writeKeyValue("Comparison calculation mode", baseline.calculationMode().label() + ". Both candidates use this policy. " + baseline.calculationMode().disclosure(), GRAY);
        if (baseline == null) return;
        writeSectionHeading("BASELINE COMPARISON - " + baseline.getCalendarYear(), BLUE);
        String[] titles = {"Investment Growth", "Total Income", "Total Taxes", "Peak Annual Tax",
                "Investable Assets", "Total Net Worth", "Investable After-Tax Estate"};
        BigDecimal[] old = {baseline.getBaselineInvestmentGrowth(), baseline.getBaselineTotalIncome(),
                baseline.getBaselineTotalTaxes(), baseline.getBaselinePeakAnnualTax(), baseline.getBaselineEndingInvestableAssets(),
                baseline.getBaselineNetWorth(), baseline.getBaselineAfterTaxEstate()};
        BigDecimal[] current = {baseline.getCurrentInvestmentGrowth(), baseline.getCurrentTotalIncome(),
                baseline.getCurrentTotalTaxes(), baseline.getCurrentPeakAnnualTax(), baseline.getCurrentEndingInvestableAssets(),
                baseline.getCurrentNetWorth(), baseline.getCurrentAfterTaxEstate()};
        BigDecimal[] changes = {baseline.getInvestmentGrowthChange(), baseline.getTotalIncomeChange(), baseline.getTotalTaxesChange(),
                baseline.getPeakAnnualTaxChange(), baseline.getEndingInvestableAssetsChange(), baseline.getNetWorthChange(), baseline.getAfterTaxEstateChange()};
        float[] widths = {240, 160, 160, 160};
        writeTableHeader(new String[]{"Metric", "Baseline", "Current", "Change"}, widths);
        for (int i = 0; i < titles.length; i++) writeTableRow(new String[]{titles[i], money(old[i]), money(current[i]), money(changes[i])}, widths);
    }
    // ============================================================
    // Title
    // ============================================================

    private void writeTitle(
            RetirementPlan plan,
            Projection projection)
            throws IOException {

        writeText(
                "RETIREMENT PLAN PROJECTION REPORT",
                MARGIN,
                currentY,
                FONT_BOLD,
                HEADER_FONT_SIZE,
                BLUE);

        currentY -= 25;
        writeText("Plan: " + report.planName(), MARGIN, currentY, FONT_NORMAL, 10, GRAY);
        currentY -= 16;

        String period =
                projection.getYears()
                        .get(0)
                        .getCalendarYear()
                        + " - "
                        + projection.getYears()
                        .get(
                                projection.getYears().size() - 1)
                        .getCalendarYear();

        writeText(
                "Projection Period: "
                        + period,
                MARGIN,
                currentY,
                FONT_NORMAL,
                10,
                GRAY);

        currentY -= 14;

        writeText(
                "Generated: "
                        + LocalDate.now(),
                MARGIN,
                currentY,
                FONT_NORMAL,
                9,
                GRAY);

        currentY -= 24;

        drawHorizontalRule(
                BLUE);
    }


    // ============================================================
    // Key Results
    // ============================================================

    private void writeKeyResults(
            Projection projection,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections)
            throws IOException {

        currentY -= 16;

        writeSectionHeading(
                "EXECUTIVE RESULTS SUMMARY",
                BLUE);

        ProjectionYear last =
                projection.getYears()
                        .get(
                                projection.getYears().size() - 1);

        BigDecimal peakAssets =
                projection.getYears()
                        .stream()
                        .map(
                                ProjectionYear::
                                        getEndingInvestableAssets)
                        .max(
                                BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);

        var endingPoint = report.charts().years().getLast();
        BigDecimal endingNonInvestable = endingPoint.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.NON_INVESTABLE_ASSETS);
        BigDecimal netWorth = endingPoint.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.TOTAL_NET_WORTH);
        float gap = 12;
        float cardWidth = (CONTENT_WIDTH - gap * 2) / 3;
        float cardHeight = 80;
        String[] titles = {"AVERAGE EFFECTIVE TAX RATE", "ENDING INVESTABLE ASSETS", "HOME EQUITY / OTHER ASSETS",
                "TOTAL NET WORTH", "AFTER-TAX ESTATE HEIR VALUE", "PEAK INVESTABLE ASSETS"};
        String[] values = {percent(report.averageEffectiveTaxRate()), compactMoney(last.getEndingInvestableAssets()),
                compactMoney(endingNonInvestable), compactMoney(netWorth), compactMoney(report.afterTaxEstateHeirValue()), compactMoney(peakAssets)};
        PDColor[] backgrounds = {LIGHT_ORANGE, LIGHT_BLUE, LIGHT_ORANGE, LIGHT_BLUE, LIGHT_PURPLE, LIGHT_GREEN};
        PDColor[] accents = {ORANGE, BLUE, ORANGE, BLUE, PURPLE, GREEN};
        for (int i = 0; i < titles.length; i++) writeMetricCard(MARGIN + (i % 3) * (cardWidth + gap),
                currentY - cardHeight - (i / 3) * (cardHeight + gap), cardWidth, cardHeight,
                titles[i], values[i], backgrounds[i], accents[i]);
        currentY -= cardHeight * 2 + gap + 20;
        writeKeyValue("Final-Year Effective Tax Rate", percent(last.getCombinedEffectiveTaxRate()), ORANGE);
        writeKeyValue("After-Tax Estate Heir Value", "Includes home equity / other assets; chart estate values are investable only.", GRAY);        currentY -= 8;
    }


    // ============================================================
    // Key Assumptions
    // ============================================================

    private void writeKeyAssumptions(
            RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction resultJurisdiction, boolean basicEstimate)
            throws IOException {

        writeSectionHeading(
                "KEY ASSUMPTIONS",
                BLUE);

        PlanningAssumptions assumptions =
                plan.getPlanningAssumptions();

        writeKeyValue(
                "Investment Return",
                percent(
                        assumptions
                                .getEconomicAssumptions()
                                .getExpectedAnnualInvestmentReturn()),
                GRAY);

        writeKeyValue(
                "General Inflation",
                percent(
                        assumptions
                                .getEconomicAssumptions()
                                .getGeneralInflationRate()),
                GRAY);

        writeKeyValue(
                "Healthcare Inflation",
                percent(
                        assumptions
                                .getEconomicAssumptions()
                                .getHealthcareInflationRate()),
                GRAY);

        writeKeyValue(
                "Social Security COLA",
                percent(
                        assumptions
                                .getEconomicAssumptions()
                                .getSocialSecurityColaRate()),
                GRAY);

        var socialSecurityReduction = assumptions.getEconomicAssumptions().getSocialSecurityBenefitReductionPercent();
        if (socialSecurityReduction.signum() > 0) {
            writeKeyValue("Social Security benefit reduction",
                    socialSecurityReduction.stripTrailingZeros().toPlainString() + "% beginning "
                            + assumptions.getEconomicAssumptions().getSocialSecurityBenefitReductionEffectiveYear(), GRAY);
        }

        DeathScenarioAssumptions death =
                assumptions
                        .getDeathScenarioAssumptions();

        writeKeyValue(
                "Death Scenario",
                plan.getHousehold().hasSpouse() ? death.getDeathScenario().toString() : "Primary lifetime / configured horizon",
                GRAY);

        if (death.getDeathYear() != null) {

            writeKeyValue(
                    "Death Year",
                    death.getDeathYear()
                            .toString(),
                    GRAY);
        }

        if (plan.getHousehold().hasSpouse() && death.getDeathScenario() != com.daviddunn.retirementplanner.domain.model.DeathScenario.BOTH_SURVIVE
                && death.getSurvivorClaimingAge() != null) {

            var choices = com.daviddunn.retirementplanner.domain.income.SurvivorBenefitClaimingPolicy.choices(
                    plan.getHousehold(), death.getDeathScenario(), death.getDeathYear());

            writeKeyValue(
                    "Survivor Benefit Claiming Age",
                    choices.immediateAtDeath() ? "Immediate at death (Age " + choices.ages().getFirst() + ")"
                            : death.getSurvivorClaimingAge().toString(),
                    GRAY);
        }

        RothConversionRequest roth =
                plan.getRothConversionRequest();

        if (roth == null) {

            writeKeyValue(
                    "Roth Conversion",
                    "Not configured",
                    GRAY);

        } else {

            writeKeyValue(
                    "Roth Conversion",
                    roth.isEnabled()
                            ? "Enabled"
                            : "Disabled",
                    GRAY);

            if (roth.isEnabled()) {

                writeKeyValue(
                        "Roth Start Year",
                        Integer.toString(
                                roth.getStartYear()),
                        GRAY);

                writeKeyValue(
                        "Roth Annual Amount",
                        money(
                                roth.getAnnualAmount()),
                        GRAY);

                writeKeyValue(
                        "Roth Frequency",
                        roth.getFrequency()
                                .toString(),
                        GRAY);

                writeKeyValue(
                        "Roth Strategy",
                        roth.getStrategy()
                                .toString(),
                        GRAY);
            }
        }

        var tax = assumptions.getTaxAssumptions();
        writeKeyValue("Filing Status", tax.getFilingStatus().toString(), GRAY);
        writeKeyValue("Federal Bracket Growth", percent(tax.getFederalTaxBracketGrowthRate()), GRAY);
        writeKeyValue("Standard Deduction Growth", percent(tax.getStandardDeductionGrowthRate()), GRAY);
        // NC retained results must not acquire the active editor's later jurisdiction.
        var jurisdiction = resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS
                || resultJurisdiction == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL
                ? resultJurisdiction : assumptions.getStateTaxAssumptions().jurisdiction();
        if (basicEstimate) {
            writeKeyValue("State of Residence", resultJurisdiction.displayName(), GRAY);
            writeKeyValue("State Tax Calculation", plan.getHousehold().hasSpouse()
                    ? "Household estimate" : "Estimated State Income Tax (Basic)", GRAY);
        } else if (resultJurisdiction != null) {
            writeKeyValue("State of Residence", jurisdiction.displayName(), GRAY);
        writeKeyValue("State Tax Calculation", "Simplified state estimate; full-year resident", GRAY);
        if (jurisdiction.usesNoGeneralIndividualIncomeTaxModel()) {
            writeKeyValue(jurisdiction.displayName() + " State Income Tax",
                    "$0 (no individual income tax)", GRAY);
        }
        }
        writeKeyValue("Estimated Heir Tax Rate", percent(tax.getEstimatedHeirTaxRateOnTaxDeferredAssets()), GRAY);
        writeKeyValue("Future Federal Marginal Adjustment", percent(tax.getFutureFederalMarginalRateAdjustment())
                + (tax.getFutureFederalMarginalRateEffectiveYear() == null ? " / not scheduled" : " / effective " + tax.getFutureFederalMarginalRateEffectiveYear()), GRAY);
        if (RothConversionRequest.usesVersionedExecution(roth)) {
            writeKeyValue("Roth End Year", Integer.toString(roth.getScheduling().conversionEndYear()), GRAY);
            writeKeyValue("When RMDs Begin", roth.getScheduling().rmdSchedulingPolicy().label(), GRAY);
            if (roth.getSourcePolicy() != null)
                writeKeyValue("Roth Sources", "Includes eligible survivor-owned traditional IRAs", GRAY);
            if (roth.getCustomTargetTaxableIncome() != null)
                writeKeyValue("Roth Taxable Income Target", money(roth.getCustomTargetTaxableIncome()), GRAY);
        } else if (roth != null) {
            writeKeyValue("Roth Stop Rule", roth.getStopRule() == null ? "Legacy unspecified (no RMD stop)"
                    : roth.getStopRule().toString(), GRAY);
        }
        for (var person : plan.getHousehold().members()) {
            writeKeyValue("Household Member", person.getFullName() + " / born " + person.getBirthDate(), GRAY);
            for (var income : person.getIncomeSources()) {
                if (income instanceof com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome ss) {
                    writeKeyValue(person.getFirstName() + " - Social Security Claiming Age", Integer.toString(ss.getClaimingAge()), GRAY);
                    writeKeyValue("Full Retirement Monthly Benefit", money(ss.getFullRetirementMonthlyBenefit()), GRAY);
                    writeKeyValue("Social Security Start / Benefit Valuation Year", ss.getStartDate() + " / " + ss.getBenefitValuationYear(), GRAY);
                }
            }
        }
        if (!plan.getHousehold().hasSpouse()) {
            for (var source : plan.getHousehold().getPrimaryPerson().getIncomeSources()) {
                if (source instanceof com.daviddunn.retirementplanner.domain.income.Pension pension)
                    writeKeyValue("Primary Pension", money(pension.getMonthlyBenefit()) + "/month; COLA " + percent(pension.getAnnualColaRate()), GRAY);
            }
            for (var account : plan.getAccountPortfolio().getAccounts())
                writeKeyValue("Account / Owner", account.getName() + " / " + account.getOwnership() + " / " + money(account.getCurrentBalance()), GRAY);
        }
        currentY -= 10;
    }


    // ============================================================
    // Projection Table
    // ============================================================

    private void writeProjectionTable(
            Projection projection,
            List<NonInvestableAssetProjection>
                    nonInvestableProjections)
            throws IOException {

        writeSectionHeading(
                "PROJECTION SUMMARY",
                BLUE);

        /*
         * Keep the table compact enough to fit
         * comfortably on a portrait page.
         */
        float[] widths = {
                40,     // Year
                34,     // Age
                66,     // Beginning
                58,     // Growth
                58,     // Income
                58,     // Expenses
                58,     // Tax
                66,     // Ending
                66,     // Non-Investable
                66      // Net Worth
        };

        String[] headers = {
                "Year",
                "Age",
                "Beginning",
                "Growth",
                "Income",
                "Expenses",
                "Tax",
                "Ending",
                "Non-Invest.",
                "Net Worth"
        };

        float tableWidth = 0;
        for (float width : widths) tableWidth += width;
        for (int i = 0; i < widths.length; i++) widths[i] *= CONTENT_WIDTH / tableWidth;
        writeTableHeader(
                headers,
                widths);

        for (ProjectionYear year :
                projection.getYears()) {

            if (currentY <
                    MARGIN + ROW_HEIGHT * 2) {

                finishPage();

                startPage();

                writeText(
                        "RETIREMENT PLAN PROJECTION REPORT",
                        MARGIN,
                        currentY,
                        FONT_BOLD,
                        14,
                        BLUE);

                currentY -= 22;

                writeTableHeader(
                        headers,
                        widths);
            }

            var point = report.charts().years().stream().filter(p -> p.year() == year.getCalendarYear()).findFirst().orElseThrow();
            BigDecimal nonInvestable = point.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.NON_INVESTABLE_ASSETS);
            BigDecimal netWorth = point.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.TOTAL_NET_WORTH);
            String[] values = {

                    Integer.toString(
                            year.getCalendarYear()),

                    Integer.toString(
                            year.getPrimaryPersonAge()),

                    compactMoney(
                            year.getBeginningInvestableAssets()),

                    compactMoney(
                            year.getInvestmentGrowth()),

                    compactMoney(
                            year.getGuaranteedIncome()),

                    compactMoney(
                            year.getAnnualExpenses()),

                    compactMoney(
                            year.getTotalIncomeTax()),

                    compactMoney(
                            year.getEndingInvestableAssets()),

                    compactMoney(
                            nonInvestable),

                    compactMoney(
                            netWorth)
            };

            writeTableRow(
                    values,
                    widths);
        }
    }


    // ============================================================
    // Table Helpers
    // ============================================================

    private void writeStateTaxTable(Projection projection, boolean married) throws IOException {
        if (projection.getYears().getFirst().stateLocalTaxesDisabled()) return;
        currentY -= 12;
        if (projection.getFirstYear().basicEstimatedStateTax().isPresent()) {
            writeSectionHeading(married ? "ESTIMATED HOUSEHOLD STATE INCOME TAX" : "ESTIMATED STATE INCOME TAX (BASIC)", BLUE);
            writeStateTaxRows(projection, married ? "Household estimate" : "Basic estimate");
            return;
        }
        writeSectionHeading("STATE INCOME TAX - FULL-YEAR RESIDENCY", BLUE);
        var iowa = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA)
                .findFirst();
        if (iowa.isPresent()) {
            var disclosures = projection.getYears().stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().limit(3))
                    .distinct().toList();
            for (var limitation : disclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var arizonaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().limit(3))
                .distinct().toList();
        if (!arizonaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Arizona Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : arizonaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var northCarolinaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual North Carolina base:")))
                .distinct().toList();
        if (!northCarolinaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("North Carolina Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : northCarolinaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var kentuckyDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Kentucky base:")))
                .distinct().toList();
        if (!kentuckyDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Kentucky Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : kentuckyDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var georgiaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Georgia base:")))
                .distinct().toList();
        if (!georgiaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Georgia Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : georgiaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var oklahomaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Oklahoma base:")))
                .distinct().toList();
        if (!oklahomaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Oklahoma Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : oklahomaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var alabamaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream())
                .distinct().toList();
        if (!alabamaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Alabama Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : alabamaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }

        var mississippiDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Mississippi base:")))
                .distinct().toList();
        if (!mississippiDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Mississippi Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : mississippiDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        var virginiaDisclosures = projection.getYears().stream()
                .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA)
                .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Virginia base:")))
                .distinct().toList();
        if (!virginiaDisclosures.isEmpty()) {
            ensureSpace(14);
            writeText("Virginia Planning Limitations", MARGIN, currentY, FONT_NORMAL, 9, GRAY);
            currentY -= 14;
            for (var limitation : virginiaDisclosures) {
                for (var line : PdfReportSupport.wrap(limitation, CONTENT_WIDTH, 9)) {
                    ensureSpace(14);
                    writeText(line, MARGIN, currentY, FONT_NORMAL, 9, GRAY);
                    currentY -= 12;
                }
                currentY -= 4;
            }
        }
        ensureSpace(ROW_HEIGHT * 2);
        writeText("State personal income tax only; local taxes and some credits/relief are outside the estimate.",
                MARGIN, currentY, FONT_NORMAL, FONT_SIZE, GRAY);
        currentY -= ROW_HEIGHT;
        writeStateTaxRows(projection, "Simplified estimate");
    }

    private void writeHouseholdEstimate(Projection projection) throws IOException {
        writeKeyValue("Household estimate",
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.HOUSEHOLD_ESTIMATOR_DISCLOSURE, GRAY);
        for (var year : projection.getYears()) {
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            writeKeyValue(year.getCalendarYear() + " / Household deduction", money(estimate.annualDeduction()), GRAY);
            for (var source : year.getIncomeSources()) {
                if (source.pension().isEmpty()) continue;
                var original = source.pension().orElseThrow().originalOwner();
                var recipient = source.owner().orElseThrow();
                writeKeyValue(year.getCalendarYear() + (original == recipient ? " / Pension" : " / Survivor pension"),
                        original + " to " + recipient + " " + money(source.grossAmount()), GRAY);
            }
        }
    }

    private void writeStateTaxRows(Projection projection, String calculation) throws IOException {
        float[] widths = {60, 140, 160, 140};
        String[] headers = {"Year", "State", "Calculation", "State Income Tax"};
        writeTableHeader(headers, widths);
        for (var year : projection.getYears()) {
            if (currentY < MARGIN + ROW_HEIGHT * 2) {
                finishPage();
                startPage();
                writeTableHeader(headers, widths);
            }
            writeTableRow(new String[]{Integer.toString(year.getCalendarYear()),
                    year.getStateTaxJurisdiction().displayName(), calculation, money(year.getStateIncomeTax())}, widths);
        }
    }

    private void writeTableHeader(
            String[] headers,
            float[] widths)
            throws IOException {

        float totalWidth = 0;

        for (float width : widths) {
            totalWidth += width;
        }

        float x = MARGIN;

        drawFilledRectangle(
                MARGIN,
                currentY - 14,
                totalWidth,
                20,
                BLUE);

        for (int i = 0;
             i < headers.length;
             i++) {

            writeText(
                    headers[i],
                    x + 3,
                    currentY - 8,
                    FONT_BOLD,
                    FONT_SIZE,
                    WHITE);

            x += widths[i];
        }

        currentY -= 22;
    }


    private void writeTableRow(
            String[] values,
            float[] widths)
            throws IOException {

        float totalWidth = 0;

        for (float width : widths) {
            totalWidth += width;
        }

        /*
         * Alternating row shading.
         */
        boolean shaded =
                ((int)
                        ((PAGE_HEIGHT - currentY)
                                / ROW_HEIGHT))
                        % 2 == 0;

        if (shaded) {

            drawFilledRectangle(
                    MARGIN,
                    currentY - 13,
                    totalWidth,
                    ROW_HEIGHT,
                    LIGHT_GRAY);
        }

        float x = MARGIN;

        for (int i = 0;
             i < values.length;
             i++) {

            writeText(
                    values[i],
                    x + 3,
                    currentY - 9,
                    FONT_NORMAL,
                    FONT_SIZE,
                    GRAY);

            x += widths[i];
        }

        currentY -= ROW_HEIGHT;
    }


    // ============================================================
    // Metric Cards
    // ============================================================

    private void writeMetricCard(
            float x,
            float y,
            float width,
            float height,
            String title,
            String value,
            PDColor background,
            PDColor accent)
            throws IOException {

        drawFilledRectangle(
                x,
                y,
                width,
                height,
                background);

        /*
         * Accent bar on left side.
         */
        drawFilledRectangle(
                x,
                y,
                4,
                height,
                accent);

        writeText(
                title,
                x + 10,
                y + height - 17,
                FONT_BOLD,
                9,
                accent);

        writeText(
                value,
                x + 10,
                y + 17,
                FONT_BOLD,
                20,
                accent);
    }


    // ============================================================
    // General Helpers
    // ============================================================

    private void writeSectionHeading(
            String text,
            PDColor color)
            throws IOException {

        currentY -= 4;

        writeText(
                text,
                MARGIN,
                currentY,
                FONT_BOLD,
                SECTION_FONT_SIZE,
                color);

        currentY -= 5;

        drawHorizontalRule(
                color);

        currentY -= 12;
    }


    private void writeKeyValue(
            String label,
            String value,
            PDColor color)
            throws IOException {

        var labels = PdfReportSupport.wrap(label, 268, 9);
        var values = PdfReportSupport.wrap(value, CONTENT_WIDTH - 280, 9);
        int lines = Math.max(labels.size(), values.size());
        ensureSpace(lines * 12 + 6);
        for (int i = 0; i < labels.size(); i++) writeText(labels.get(i), MARGIN, currentY - 12 * i, FONT_NORMAL, 9, GRAY);
        for (int i = 0; i < values.size(); i++) writeText(values.get(i), MARGIN + 280, currentY - 12 * i, FONT_BOLD, 9, color);
        currentY -= lines * 12 + 4;
    }
    private void writeText(
            String text,
            float x,
            float y,
            PDType1Font font,
            float fontSize,
            PDColor color)
            throws IOException {

        content.beginText();

        content.setFont(
                font,
                fontSize);

        content.setNonStrokingColor(
                color);

        content.newLineAtOffset(
                x,
                y);

        content.showText(
                sanitize(text));

        content.endText();
    }


    private void drawFilledRectangle(
            float x,
            float y,
            float width,
            float height,
            PDColor color)
            throws IOException {

        content.setNonStrokingColor(
                color);

        content.addRect(
                x,
                y,
                width,
                height);

        content.fill();
    }


    private void drawHorizontalRule(
            PDColor color)
            throws IOException {

        content.setStrokingColor(
                color);

        content.setLineWidth(
                1.2f);

        content.moveTo(
                MARGIN,
                currentY);

        content.lineTo(
                PAGE_WIDTH - MARGIN,
                currentY);

        content.stroke();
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
                .map(
                        NonInvestableAssetProjection::
                                getTotalValue)
                .orElse(
                        BigDecimal.ZERO);
    }


    private String compactMoney(
            BigDecimal value) {

        if (value == null) {
            return "0";
        }

        BigDecimal absolute =
                value.abs();

        if (absolute.compareTo(
                new BigDecimal("1000000")) >= 0) {

            return value
                    .divide(
                            new BigDecimal("1000000"),
                            1,
                            java.math.RoundingMode.HALF_UP)
                    .toPlainString()
                    + "m";
        }

        if (absolute.compareTo(
                new BigDecimal("1000")) >= 0) {

            return value
                    .divide(
                            new BigDecimal("1000"),
                            0,
                            java.math.RoundingMode.HALF_UP)
                    .toPlainString()
                    + "K";
        }

        return value
                .setScale(
                        0,
                        java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }


    private String money(
            BigDecimal value) {

        if (value == null) {
            return "$0.00";
        }

        return String.format(
                "$%,.2f",
                value.doubleValue());
    }


    private String percent(
            BigDecimal value) {

        if (value == null) {
            return "0.00%";
        }

        return String.format(
                "%.2f%%",
                value.doubleValue() * 100);
    }


    private String sanitize(
            String text) {

        return PdfReportSupport.safe(text)
                .replace("–", "-")
                .replace("—", "-")
                .replace("’", "'")
                .replace("“", "\"")
                .replace("”", "\"");
    }
}
