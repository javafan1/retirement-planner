package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PaymentPattern;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.TaxCharacter;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.TriggerType;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;

import java.util.EnumSet;
import java.util.Optional;

/** Financial inventory only. Federal evidence and state qualification are independent checks. */
public enum DetailedRetirementProfile {
    ORDINARY_SEP,
    IRA_SUCCESSION,
    DIRECT_IRA,
    DIRECT_IRA_DEATH_YEAR,
    SCHEDULED_ORIGINAL_ROTH_IRA,
    EXPANDED_SUCCESSION;

    public static Optional<DetailedRetirementProfile> select(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        if (policy == null || !policy.detailedWithoutNiit()) return Optional.empty();
        var conversion = plan.getRothConversionRequest();
        boolean enabled = conversion != null && conversion.isEnabled();
        var benefits = plan.getConditionalBenefits();
        if (benefits.size() > 1) return Optional.empty();
        boolean hasBenefit = !benefits.isEmpty();
        var benefit = hasBenefit ? benefits.getFirst() : null;
        boolean taxable = hasBenefit && benefit.taxCharacter() == TaxCharacter.FULLY_TAXABLE_ORDINARY_NON_PENSION;
        if (hasBenefit && !benefit.excludesLifePrincipal() && !taxable) return Optional.empty();
        boolean deathPayment = taxable && benefit.trigger().type() == TriggerType.DEATH;
        boolean fixedMonthly = taxable && benefit.trigger().type() == TriggerType.FIXED_DATE
                && benefit.paymentPattern() == PaymentPattern.MONTHLY_RECURRING;
        if (taxable && !deathPayment && !fixedMonthly) return Optional.empty();

        var accounts = plan.getAccountPortfolio().getAccounts();
        var household = plan.getHousehold();
        var assumptions = plan.getPlanningAssumptions();
        var filing = assumptions.getTaxAssumptions().getFilingStatus();
        if (!household.hasSpouse()) {
            if (!enabled && !hasBenefit && filing == FilingStatus.SINGLE && accounts.size() == 1
                    && household.getPrimaryPerson().getIncomeSources().isEmpty()
                    && accounts.getFirst().getType() == AccountType.SEP_IRA
                    && accounts.getFirst().getOwnership() == AccountOwnership.PRIMARY
                    && accounts.getFirst().getOpeningRmdAccountData() == null) {
                return Optional.of(ORDINARY_SEP);
            }
            return Optional.empty();
        }

        if (filing != FilingStatus.MARRIED_FILING_JOINTLY
                || FederalRetirementDecision.exposedDeath(plan).isEmpty()) return Optional.empty();
        var socialSecurity = EnumSet.noneOf(AccountOwnership.class);
        var pensionOwners = EnumSet.noneOf(AccountOwnership.class);
        boolean pensions = false;
        for (var person : household.peopleByOwner().entrySet()) {
            for (var income : person.getValue().getIncomeSources()) {
                if (income.getOwnership() != person.getKey()) return Optional.empty();
                if (income instanceof SocialSecurityIncome ss) {
                    if (ss.getFullRetirementMonthlyBenefit().signum() > 0 && !socialSecurity.add(person.getKey())) {
                        return Optional.empty();
                    }
                    continue;
                }
                if (!(income instanceof Pension pension)) return Optional.empty();
                if (enabled && !pensionOwners.add(person.getKey())) return Optional.empty();
                switch (pension.getSourceOrigin()) {
                    case UNKNOWN, EMPLOYER_RETIREMENT_PLAN -> pensions = true;
                    default -> { return Optional.empty(); }
                }
            }
        }

        var deceased = assumptions.getDeathScenarioAssumptions().getDeathScenario() == DeathScenario.PRIMARY_DIES
                ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        boolean mixed = socialSecurity.size() == 2 && (!pensions || pensionOwners.size() == 2);
        // Only the two-pension mixed inventory can combine a scheduled conversion and a survivor payment.
        boolean scheduledBenefit = enabled && mixed && pensions && deathPayment
                && benefit.paymentPattern() == PaymentPattern.MONTHLY_RECURRING
                && conversion.getFrequency() == RothConversionFrequency.ANNUAL
                && conversion.getStrategy() == RothConversionStrategy.FIXED_AMOUNT;
        if (enabled && RothConversionRequest.usesVersionedExecution(conversion)
                && (!hasBenefit || scheduledBenefit)
                && (mixed || socialSecurity.isEmpty() && !pensions)
                && scheduledOriginalRothInventory(plan, deceased, mixed)) {
            return Optional.of(SCHEDULED_ORIGINAL_ROTH_IRA);
        }
        if (!socialSecurity.isEmpty() || hasBenefit && pensions) return Optional.empty();
        var originals = EnumSet.noneOf(AccountOwnership.class);
        var products = EnumSet.noneOf(AccountType.class);
        // The policy starts in the first distribution year. The worker separately checks the April RBD.
        boolean deathYearPolicy = ProjectionEngine.modeledIraDeathYear(plan);
        for (var account : accounts) {
            var type = account.getType();
            var owner = account.getOwnership();
            if (!type.allowsOwnership(owner)) return Optional.empty();
            switch (type) {
                case TRADITIONAL_IRA -> originals.add(owner);
                case ROTH_IRA -> {
                    if (owner == deceased || account.getOpeningRmdAccountData() != null) return Optional.empty();
                }
                case CHECKING -> {
                    if (owner != AccountOwnership.JOINT) return Optional.empty();
                }
                case BROKERAGE -> {
                    if (owner != AccountOwnership.JOINT) return Optional.empty();
                }
                case SAVINGS, CERTIFICATE_OF_DEPOSIT, MONEY_MARKET, TREASURY_BILLS, TAXABLE_OTHER -> {
                    if (!deathYearPolicy || owner != AccountOwnership.JOINT) return Optional.empty();
                }
                case ROLLOVER_IRA, SEP_IRA, SIMPLE_IRA, TRADITIONAL_401K, TRADITIONAL_403B,
                     TRADITIONAL_GOVERNMENTAL_457B, ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B -> {
                    if (!deathYearPolicy || owner != deceased) return Optional.empty();
                }
                default -> { return Optional.empty(); }
            }
            if (!type.isRothEmployerPlan() && !type.isPretaxEmployerPlan()
                    || SpousalInheritanceAdmission.hasFinancialExposure(account)) {
                products.add(type);
            }
        }
        if (originals.size() != 2) return Optional.empty();
        if (enabled) {
            // Opening post-RBD death with one original IRA each, a living destination and joint cash.
            if (!RothConversionRequest.usesVersionedExecution(conversion) || pensions || hasBenefit
                    || accounts.size() != 4 || !products.contains(AccountType.ROTH_IRA)
                    || !products.contains(AccountType.CHECKING)
                    || assumptions.getDeathScenarioAssumptions().getDeathYear() != assumptions.getProjectionStartDate().getYear()
                    || !ProjectionEngine.modeledPostRbd(plan)) return Optional.empty();
            return Optional.of(DIRECT_IRA_DEATH_YEAR);
        }
        // Only the direct pair uses ordinary pension, a conditional benefit or joint Brokerage
        // before the first distribution year. Expanded portfolios retain their own evidence rules.
        boolean brokerage = !deathYearPolicy && products.contains(AccountType.BROKERAGE);
        if ((pensions || hasBenefit) && (deathYearPolicy || brokerage)) return Optional.empty();
        if (accounts.size() == originals.size() + (brokerage ? 1 : 0)
                && accounts.stream().noneMatch(account -> account.getOpeningRmdAccountData() != null)
                && household.peopleByOwner().values().stream().allMatch(person ->
                        SpousalIraRmdPolicy.supportedCohort(person.getBirthDate()))) {
            return Optional.of(deathYearPolicy ? DIRECT_IRA_DEATH_YEAR : DIRECT_IRA);
        }
        if (pensions || hasBenefit || brokerage) return Optional.empty();
        if (!deathYearPolicy) {
            return products.contains(AccountType.ROTH_IRA) && products.contains(AccountType.CHECKING)
                    && accounts.stream().noneMatch(account -> account.getOpeningRmdAccountData() != null)
                    ? Optional.of(IRA_SUCCESSION) : Optional.empty();
        }
        // A receiving survivor Roth IRA may still require consent and creation during setup.
        return products.stream().anyMatch(AccountType::isRothEmployerPlan)
                && products.stream().anyMatch(AccountType::isPretaxEmployerPlan)
                && products.stream().anyMatch(AccountType::isSepOrSimpleIra)
                ? Optional.of(EXPANDED_SUCCESSION) : Optional.empty();
    }

    private static boolean scheduledOriginalRothInventory(RetirementPlan plan, AccountOwnership deceased, boolean mixed) {
        if (!ProjectionEngine.modeledIraDeathYear(plan) || ProjectionEngine.modeledPostRbd(plan)) return false;
        var traditional = EnumSet.noneOf(AccountOwnership.class);
        var roth = EnumSet.noneOf(AccountOwnership.class);
        var joint = EnumSet.noneOf(AccountType.class);
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            var owner = account.getOwnership();
            if (!account.getType().allowsOwnership(owner) || account.getOpeningRmdAccountData() != null) return false;
            switch (account.getType()) {
                case TRADITIONAL_IRA -> {
                    if (!traditional.add(owner)) return false;
                }
                case ROTH_IRA -> {
                    if (!roth.add(owner) || owner == deceased && !SpousalInheritanceAdmission.hasFinancialExposure(account)) {
                        return false;
                    }
                }
                case CHECKING, BROKERAGE -> {
                    if (!mixed || owner != AccountOwnership.JOINT || !joint.add(account.getType())) return false;
                }
                default -> { return false; }
            }
        }
        return traditional.size() == 2 && roth.size() == 2 && (!mixed || joint.size() == 2);
    }
}
