package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.AccountReference;
import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.model.AccountType;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Federal-only V1 authority for omissions from the modeled investment income base. */
public final class BoundedNiitAuthority {
    public static final String POLICY = "LEGACY_ADVANCED_FEDERAL_BOUNDED_NIIT_FROZEN_RULES_V1";

    private final Set<AccountReference> brokerageAccounts;

    public BoundedNiitAuthority(List<Account> originalAccounts) {
        brokerageAccounts = originalAccounts.stream()
                .filter(account -> account.getType() == AccountType.BROKERAGE)
                .map(AccountReference::capture).collect(Collectors.toUnmodifiableSet());
    }

    boolean includesBrokerage(AccountReference account) {
        return brokerageAccounts.contains(account);
    }

    boolean isBrokerageWithdrawal(IncomeSourceAttribution source) {
        return isBrokerageDebit(source);
    }

    static boolean isBrokerageDebit(IncomeSourceAttribution source) {
        return source.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL
                && source.account().map(reference -> reference.type() == AccountType.BROKERAGE).orElse(false);
    }

    void requireBrokerageWithdrawal(IncomeSourceAttribution source) {
        if (source.account().filter(this::includesBrokerage).isEmpty() || !hasUnknownGainProceeds(source)) {
            throw new NiitUnsupportedInputException("Brokerage proceeds require an original account, a spending or funding debit, and unknown taxable gain.");
        }
    }

    /** Shared receipt evidence only. Using this exclusion does not enable NIIT. */
    static boolean hasUnknownGainProceeds(IncomeSourceAttribution source) {
        return isBrokerageDebit(source) && source.grossAmount().signum() > 0
                && source.modeledTaxableAmount().isEmpty() && source.owner().isPresent() && source.destination().isEmpty()
                && (source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW
                    || source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING);
    }

    /** Applicability in the completed year, separate from the recognized amounts in its NIIT receipt. */
    public record Exclusions(boolean brokerage, boolean cashGrowth, boolean retainedSurplusGrowth) {
        public String annualDisclosure() {
            var sources = new java.util.ArrayList<String>();
            if (brokerage) sources.add("Brokerage income and gains");
            if (cashGrowth) sources.add("taxable cash growth");
            if (retainedSurplusGrowth) sources.add("retained surplus growth");
            return sources.isEmpty() ? "No activity in the excluded categories this year."
                    : "Excluded this year: " + String.join(", ", sources) + ".";
        }

        public String disclosure() {
            return "Limited-scope NIIT is calculated on supported modeled investment income. "
                    + "Brokerage investment income and embedded gains, unclassified taxable cash growth, "
                    + "and retained surplus growth are outside this model. "
                    + "Federal taxable income, MAGI, NIIT, applicable state tax estimates and other MAGI-dependent results "
                    + "may differ from actual outcomes.";
        }
    }
}
