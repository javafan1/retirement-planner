package com.daviddunn.retirementplanner.ui.rmd;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.EffectiveHouseholdDeathView;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdCalculation;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdCalculator;
import com.daviddunn.retirementplanner.domain.rmd.RmdEligibilityCalculator;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.persistence.GovernmentRulesRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * UI-facing workflow support for opening-year RMD data.
 * Financial calculations remain delegated to OpeningRmdCalculator.
 */
public final class OpeningRmdWorkflowService {

    private final OpeningRmdCalculator openingRmdCalculator;
    private final RmdEligibilityCalculator eligibilityCalculator;
    private final GovernmentRules governmentRules;

    public OpeningRmdWorkflowService() {
        this(new OpeningRmdCalculator(),
                new RmdEligibilityCalculator(),
                loadGovernmentRules());
    }

    OpeningRmdWorkflowService(
            OpeningRmdCalculator openingRmdCalculator,
            RmdEligibilityCalculator eligibilityCalculator,
            GovernmentRules governmentRules) {

        this.openingRmdCalculator = Objects.requireNonNull(
                openingRmdCalculator,
                "Opening RMD calculator is required.");
        this.eligibilityCalculator = Objects.requireNonNull(
                eligibilityCalculator,
                "RMD eligibility calculator is required.");
        this.governmentRules = Objects.requireNonNull(
                governmentRules,
                "Government rules are required.");
    }

    public int getDistributionYear(
            RetirementPlan plan) {

        return Objects.requireNonNull(plan, "Retirement plan is required.")
                .getPlanningAssumptions()
                .getProjectionStartDate()
                .getYear();
    }

    public boolean isRequired(
            RetirementPlan plan) {

        return !getApplicableAccounts(plan).isEmpty();
    }

    public boolean hasStaleData(
            RetirementPlan plan) {

        return !staleAccounts(plan).isEmpty();
    }

    // A change of year can move a source out of the ordinary entry grid.
    public static List<Account> staleAccounts(RetirementPlan plan) {
        int year = plan.getPlanningAssumptions().getProjectionStartDate().getYear();
        return plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getType().isSubjectToOwnerRmd())
                .filter(account -> account.getOpeningRmdAccountData() != null
                        && account.getOpeningRmdAccountData().getDistributionYear() != year)
                .toList();
    }

    public boolean canConfirmEarlierYears(RetirementPlan plan, Account account) {
        var owner = plan.getHousehold().peopleByOwner().get(account.getOwnership());
        int previousYear = getDistributionYear(plan) - 1;
        return owner != null && owner.getBirthDate() != null
                && previousYear >= owner.getBirthDate().getYear()
                && eligibilityCalculator.isRmdRequired(owner.getBirthDate(), previousYear, governmentRules)
                && EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                        plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty())
                        .deathDate(account.getOwnership()).isPresent();
    }

    public List<OpeningRmdAccountRow> getApplicableAccounts(
            RetirementPlan plan) {

        Objects.requireNonNull(plan, "Retirement plan is required.");

        int distributionYear = getDistributionYear(plan);

        return plan.getHousehold().peopleByOwner().entrySet().stream()
                .flatMap(entry -> getApplicableAccounts(plan, entry.getValue(), entry.getKey(), distributionYear).stream())
                .toList();
    }

    public OpeningRmdCalculation preview(
            RetirementPlan plan,
            Map<Account, OpeningRmdInput> inputs) {
        return preview(plan, inputs, Map.of());
    }

    public OpeningRmdCalculation preview(
            RetirementPlan plan,
            Map<Account, OpeningRmdInput> inputs,
            Map<Account, OpeningRmdAccountData> removals) {

        return validate(plan, createOpeningData(plan, inputs, removals));
    }

    private OpeningRmdCalculation validate(
            RetirementPlan plan,
            Map<Account, OpeningRmdAccountData> proposedData) {

        Map<Account, OpeningRmdAccountData> existingData =
                captureExistingData(proposedData.keySet());

        try {
            applyData(proposedData);
            return openingRmdCalculator.calculate(
                    plan,
                    getDistributionYear(plan),
                    governmentRules);
        } finally {
            applyData(existingData);
        }
    }

    public void save(
            RetirementPlan plan,
            Map<Account, OpeningRmdInput> inputs) {
        save(plan, inputs, Map.of());
    }

    public void save(
            RetirementPlan plan,
            Map<Account, OpeningRmdInput> inputs,
            Map<Account, OpeningRmdAccountData> removals) {

        Map<Account, OpeningRmdAccountData> proposedData =
                createOpeningData(plan, inputs, removals);

        /*
         * Validate the complete proposed state before changing
         * the plan so Cancel and failed Save leave it unchanged.
         */
        validate(plan, proposedData);
        applyData(proposedData);
    }

    private List<OpeningRmdAccountRow> getApplicableAccounts(
            RetirementPlan plan,
            Person person,
            AccountOwnership ownership,
            int distributionYear) {

        if (person.getBirthDate() == null
                || !eligibilityCalculator.isRmdRequired(
                person.getBirthDate(), distributionYear, governmentRules)) {
            return List.of();
        }

        return plan.getAccountPortfolio()
                .getAccounts(ownership)
                .stream()
                .filter(account -> account.getType().isSubjectToOwnerRmd())
                .map(account -> new OpeningRmdAccountRow(
                        account,
                        ownership,
                        person.getFullName()))
                .toList();
    }

    private Map<Account, OpeningRmdAccountData> createOpeningData(
            RetirementPlan plan,
            Map<Account, OpeningRmdInput> inputs,
            Map<Account, OpeningRmdAccountData> removals) {

        Objects.requireNonNull(inputs, "Opening RMD inputs are required.");

        int distributionYear = getDistributionYear(plan);
        Map<Account, OpeningRmdAccountData> data = new LinkedHashMap<>();

        for (OpeningRmdAccountRow row : getApplicableAccounts(plan)) {
            OpeningRmdInput input = inputs.get(row.account());

            if (input == null) {
                throw new IllegalArgumentException(
                        "Opening RMD information is required for "
                                + row.account().getName() + ".");
            }

            data.put(row.account(), new OpeningRmdAccountData(
                    distributionYear,
                    input.priorDecember31Balance(),
                    input.rmdAlreadyDistributedBeforeProjection(), input.precedingYearsSatisfied()));
        }

        var stale = staleAccounts(plan);
        removals.forEach((account, reviewed) -> {
            if (!stale.contains(account) || data.containsKey(account)
                    || reviewed != account.getOpeningRmdAccountData()) {
                throw new IllegalArgumentException(
                        "Only reviewed, outdated records outside the required entries can be removed.");
            }
            data.put(account, null);
        });
        return data;
    }

    private static Map<Account, OpeningRmdAccountData> captureExistingData(
            Iterable<Account> accounts) {

        Map<Account, OpeningRmdAccountData> data = new LinkedHashMap<>();

        for (Account account : accounts) {
            data.put(account, account.getOpeningRmdAccountData());
        }

        return data;
    }

    private static void applyData(
            Map<Account, OpeningRmdAccountData> data) {

        data.forEach(Account::setOpeningRmdAccountData);
    }

    private static GovernmentRules loadGovernmentRules() {

        try {
            return new GovernmentRulesRepository().load(
                    "/rules/government-rules-2026.json");
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to load government rules for opening RMD information.",
                    ex);
        }
    }

    public record OpeningRmdAccountRow(
            Account account,
            AccountOwnership ownership,
            String ownerName) {

        public OpeningRmdAccountRow {
            Objects.requireNonNull(account, "Account is required.");
            Objects.requireNonNull(ownership, "Account ownership is required.");
            Objects.requireNonNull(ownerName, "Owner name is required.");
        }
    }

    public record OpeningRmdInput(
            BigDecimal priorDecember31Balance,
            BigDecimal rmdAlreadyDistributedBeforeProjection, Boolean precedingYearsSatisfied) {
        public OpeningRmdInput(BigDecimal priorBalance, BigDecimal alreadyDistributed) {
            this(priorBalance, alreadyDistributed, null);
        }

        public OpeningRmdInput {
            Objects.requireNonNull(
                    priorDecember31Balance,
                    "Prior December 31 balance is required.");
            Objects.requireNonNull(
                    rmdAlreadyDistributedBeforeProjection,
                    "RMD already distributed is required.");
        }
    }
}
