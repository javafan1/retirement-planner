package com.daviddunn.retirementplanner.ui;

import com.daviddunn.retirementplanner.domain.analysis.AnalysisCancelledException;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.UnsupportedExecutionException;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.SurvivorIraConversionSources;
import com.daviddunn.retirementplanner.ui.rmd.OpeningRmdWorkflowService;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionUnavailableException;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.regex.Pattern;

/**
 * User-facing messages for projection failures.
 * Domain-specific failures remain actionable; unexpected failures are kept
 * concise while their stack traces remain observable to developers.
 */
public final class ProjectionFailureMessages {

    // The compatibility register pins the original worker messages. Translate only the
    // pension limitation, keeping the year, refusal codes and any other reasons intact.
    private static String pensionExplanation(StateTaxUnavailableException failure, String text) {
        String limitation = switch (failure.result().jurisdiction()) {
            case PA -> "Pension legal-plan qualification is unavailable, including survivor-plan qualification.";
            case IA -> "Pension legal-plan qualification is unavailable, including survivor qualification.";
            default -> null;
        };
        if (limitation == null) return text;
        return text.replace(limitation, "Aledrix cannot verify whether the pension plan qualifies under "
                + failure.result().jurisdiction().displayName() + " tax rules. "
                + "No selection or date in the current Pension editor can establish eligibility.");
    }

    public static String stateTaxReason(StateTaxUnavailableException failure) {
        return pensionExplanation(failure, failure.getMessage());
    }

    public static String detailedFailure(RetirementPlan plan, Throwable cause, boolean hasAcceptedProjection) {
        return "Detailed state calculation unavailable. " + detailedReason(plan, cause)
                + (hasAcceptedProjection ? " Previous results retained." : "");
    }

    /** Preserve the historical refusal in the worker while explaining the narrower profile in the editor. */
    public static String detailedReason(RetirementPlan plan, Throwable failure) {
        if (failure instanceof StateTaxUnavailableException unavailable) {
            return stateTaxReason(unavailable);
        }
        var reason = Objects.toString(failure.getMessage(), "Review the plan inputs.");
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null && policy.detailedRequested()
                && com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy.MICHIGAN_PROFILE_ONLY.equals(reason)) {
            var state = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
            if (state == StateTaxJurisdiction.AR) {
                return "Arkansas requires its controlled state calculation. This independent configuration is unavailable.";
            }
            if (state.usesNoGeneralIndividualIncomeTaxModel() && plan.getHousehold().hasSpouse()) {
                return "Detailed calculation for " + state.displayName() + " with joint filing requires both spouses "
                        + "to survive, one primary domestic single-life annuity and primary Traditional IRA, Roth IRA "
                        + "and funded Brokerage accounts. Only a one-time fixed conversion is supported. "
                        + "The optional primary pension requires that conversion. Other income is unsupported.";
            }
            if (state.productionAdmitted() && state != StateTaxJurisdiction.AR) {
                return "Detailed calculation for " + state.displayName() + " requires a single filer with one primary "
                        + "Traditional IRA, no opening RMD data, no other income and no enabled Roth conversion.";
            }
        }
        return reason;
    }

    private static final String OPENING_RMD_PREFIX =
            "Opening RMD information";
    private static final int MAX_CAUSES = 16;
    private static final Pattern TECHNICAL_DETAIL = Pattern.compile(
            "\\b(?:[a-z_$][\\w$]*\\.)+[A-Z][\\w$]*\\b"
                    + "|\\b[A-Z][\\w$]*(?:Exception|Error)\\b|\\bat\\s+[^\\s]+\\([^)]*:\\d+\\)");

    static final String ARKANSAS_CONDITIONAL_INCOME = """
            This Arkansas projection includes conditional income that Aledrix cannot yet calculate.

            Arkansas supports qualifying personal life insurance death principal as a one-time lump sum to the other modeled household member in Basic mode. The benefit requires a personal-policy qualification confirmation.

            Your plan and any previously accepted results have been preserved.

            Review the entries under View → Income → Conditional Benefits.

            To change the modeled state of residence, open View → Assumptions and find State of Residence under Income Tax Assumptions.""";

    static final String ARKANSAS_UNEXPECTED_FAILURE = """
            The projection could not be completed. Your existing plan and previously accepted results have not been replaced.

            Review the application log for details.""";

    private ProjectionFailureMessages() {
    }

    public static boolean isOpeningRmdValidation(Exception exception) {
        Objects.requireNonNull(exception, "Exception is required.");

        String message = exception.getMessage();
        return message != null && (message.startsWith(OPENING_RMD_PREFIX)
                || message.endsWith("already distributed amount cannot exceed its annual RMD requirement."));
    }

    static Optional<String> federalEditFailure(RetirementPlan plan, Throwable failure) {
        var start = plan.getPlanningAssumptions().getProjectionStartDate();
        var schedule = findCause(failure, RothConversionRequest.SchedulingUnavailable.class);
        var source = findCause(failure, SurvivorIraConversionSources.Unavailable.class);
        String reason;
        if (schedule.isPresent() || source.isPresent()) {
            reason = schedule.isPresent() ? schedule.get().getMessage() : source.get().getMessage();
            var request = plan.getRothConversionRequest();
            if (schedule.isPresent() && request != null && request.getSourcePolicy() != null) {
                reason += " The saved survivor IRA source also requires eligible Spouse-as-Owner succession.";
            }
            reason += " Review the planning horizon and Roth Conversions. Restore the supported inputs"
                    + " or explicitly disable conversions and apply if that reflects your intent.";
        } else if (failure instanceof SpousalIraRmdUnavailable refusal) {
            reason = refusal.getMessage();
            switch (refusal.reason()) {
                case INVALID_OWNERSHIP_CHRONOLOGY -> {
                    var death = plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathYear();
                    if (death == null || !java.time.LocalDate.of(death, 1, 1).isBefore(start)) return Optional.empty();
                    reason += " The modeled death on January 1, " + death + " precedes " + start
                            + ". Start on or before the death or correct the death year."
                            + " Opening balances cannot establish prior succession.";
                }
                case INCOMPATIBLE_ACCOUNT_HISTORY, UNRESOLVED_MANDATORY_DISTRIBUTION -> {
                    if (start.equals(java.time.LocalDate.of(refusal.year(), 1, 1))) {
                        reason += " At an opening on the date of death, the prior December 31 balance must"
                                + " match the opening position and no opening-year payment can precede the start.";
                    }
                    reason += " Confirm earlier RMD obligations only if resolved.";
                }
                default -> { return Optional.empty(); }
            }
        } else if (failure instanceof Exception ex && isOpeningRmdValidation(ex)) {
            reason = ex.getMessage();
        } else {
            return Optional.empty();
        }
        var stale = OpeningRmdWorkflowService.staleAccounts(plan);
        if (!stale.isEmpty()) {
            var first = stale.getFirst();
            reason += "\n\n" + first.getName() + " has opening RMD information for "
                    + first.getOpeningRmdAccountData().getDistributionYear() + ". In Assumptions → Review Opening RMD Information,"
                    + " review the affected accounts. For " + start.getYear() + ", use actual December 31, "
                    + (start.getYear() - 1) + " balances and only amounts paid in " + start.getYear()
                    + " before " + start + ". Remove an outdated record only if it no longer applies.";
        } else if (schedule.isEmpty() && source.isEmpty()) {
            reason += " Review Assumptions → Opening RMD Information.";
        }
        return Optional.of(reason);
    }

    public static String unexpectedProjectionFailureMessage() {
        return "The projection could not be completed because of an unexpected error.\n\n"
                + "Your plan data has not been changed.";
    }

    public static String insufficientFundingMessage(
            com.daviddunn.retirementplanner.domain.projection.FundingFailure failure) {
        Objects.requireNonNull(failure, "Funding failure is required.");
        return "The projection could not be completed because required withdrawals exceeded eligible funds in "
                + failure.calendarYear() + ". First unsatisfied allocation: required "
                + com.daviddunn.retirementplanner.util.CurrencyFormatter.format(failure.requiredAmount())
                + ", eligible funds " + com.daviddunn.retirementplanner.util.CurrencyFormatter.format(failure.availableAmount())
                + ", shortfall " + com.daviddunn.retirementplanner.util.CurrencyFormatter.format(failure.shortfallAmount())
                + ". This is the first allocation shortfall, not total lifetime unmet spending. "
                + "Your plan is preserved. Edit the plan and retry; no completed projection is available.";
    }

    public static java.util.Optional<String> stateTaxUnavailableMessage(Exception exception) {
        Objects.requireNonNull(exception);
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ArkansasProjectionUnavailableException unavailable) {
                return java.util.Optional.of(arkansasUnavailableMessage(unavailable));
            }
            if (cause instanceof StateTaxUnavailableException unavailable) {
                return java.util.Optional.of("State income tax cannot be reliably estimated for "
                        + unavailable.result().jurisdiction() + " in " + unavailable.taxYear() + ".\n\n"
                        + pensionExplanation(unavailable, String.join("\n", unavailable.result().limitations()))
                        + "\n\nNo projection was completed. Your plan data has not been changed.");
            }
        }
        return java.util.Optional.empty();
    }

    public static java.util.Optional<ArkansasProjectionUnavailableException> arkansasFailure(Throwable exception) {
        return findCause(exception, ArkansasProjectionUnavailableException.class);
    }

    static Optional<String> medicareFailure(Throwable failure) {
        return findCause(failure, UnsupportedOperationException.class)
                .map(Throwable::getMessage)
                .filter(message -> message.startsWith("Medicare IRMAA rules are unavailable for "))
                .or(() -> findCause(failure, IllegalStateException.class)
                        .map(Throwable::getMessage)
                        .filter(message -> message.startsWith("Medicare funding did not converge in ")));
    }

    static boolean isArkansasConditionalIncomeRefusal(Throwable failure) {
        return findCause(failure, UnsupportedExecutionException.class)
                .flatMap(UnsupportedExecutionException::unsupportedState)
                .filter(StateTaxJurisdiction.AR::equals).isPresent();
    }

    static boolean isCancelled(Throwable failure) {
        return findCause(failure, CancellationException.class).isPresent()
                || findCause(failure, AnalysisCancelledException.class).isPresent();
    }

    private static <T extends Throwable> Optional<T> findCause(Throwable failure, Class<T> type) {
        for (int depth = 0; failure != null && depth < MAX_CAUSES; depth++, failure = failure.getCause()) {
            if (type.isInstance(failure)) return Optional.of(type.cast(failure));
        }
        return Optional.empty();
    }

    public static String arkansasUnavailableMessage(ArkansasProjectionUnavailableException failure) {
        return arkansasUnavailableMessage(failure, failure.detail());
    }

    static String arkansasProjectionWarningMessage(ArkansasProjectionUnavailableException failure) {
        String detail = failure.detail();
        if (detail != null && TECHNICAL_DETAIL.matcher(detail).find()) detail = "";
        return arkansasUnavailableMessage(failure, detail);
    }

    private static String arkansasUnavailableMessage(ArkansasProjectionUnavailableException failure, String sourceDetail) {
        String explanation = switch (failure.issue().kind()) {
            case PENSION_ORIGIN -> "Verify the original retirement income source for the affected pensions using the plan documents.";
            case RETIREMENT_SOURCE -> "This retirement arrangement requires different tax treatment than the supported ordinary sources.";
            case RECEIPT_TIMING -> "The projected receipt dates do not establish which payments occur before age 59½.";
            case ADDITIONAL_TAX -> "The additional tax on early distributions cannot be established from the available evidence.";
            case LOW_INCOME -> "Arkansas low-income rules could change this year's estimate. The available rules cannot establish the amount.";
            case BASIS -> "The taxable portion cannot be established without sufficient basis evidence.";
            case NIIT -> "The available investment-income evidence is incomplete for the net investment income tax.";
            case LIFE_PRINCIPAL_EVIDENCE -> "The life insurance payment could not be verified against the original benefit and modeled death.";
            case POLICY -> "The year or filing scope is outside the reviewed Arkansas planning policy.";
            case FUNDING_BUDGET -> "The funding calculation reached its proof limit before it could establish a withdrawal amount.";
            case FUNDING_PROOF -> "The funding calculation could not establish a supported withdrawal amount.";
            case TARGET_BUDGET -> "The targeted Roth conversion reached its proof limit.";
            case TARGET_PROOF -> "The calculation could not verify a targeted Roth conversion.";
            case SOURCE_OR_TAX -> "The available source or tax evidence is incomplete or inconsistent.";
        };
        var detail = Objects.toString(sourceDetail, "").replaceAll("\\s+", " ").strip();
        if (detail.length() > 240) detail = detail.substring(0, 239) + "…";
        return "Arkansas state income tax is unavailable for " + failure.year() + ". " + explanation
                + (detail.isBlank() ? "" : " " + detail);
    }
}
