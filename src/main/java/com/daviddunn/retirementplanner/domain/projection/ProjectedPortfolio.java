package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class ProjectedPortfolio {

    private final List<ProjectedAccountBalance> accountBalances;
    private final BigDecimal retainedNonQualifiedAssets;
    private final TaxableAccountSuccession taxableSuccession;

    public ProjectedPortfolio(
            List<ProjectedAccountBalance> accountBalances) {

        this(
                accountBalances,
                BigDecimal.ZERO);
    }

    public ProjectedPortfolio(
            List<ProjectedAccountBalance> accountBalances,
            BigDecimal retainedNonQualifiedAssets) {
        this(accountBalances, retainedNonQualifiedAssets, null);
    }

    private ProjectedPortfolio(List<ProjectedAccountBalance> accountBalances,
            BigDecimal retainedNonQualifiedAssets, TaxableAccountSuccession taxableSuccession) {
        this.taxableSuccession = taxableSuccession;
        Objects.requireNonNull(
                accountBalances,
                "Projected account balances are required.");

        this.retainedNonQualifiedAssets =
                Objects.requireNonNull(
                        retainedNonQualifiedAssets,
                        "Retained non-qualified assets are required.");

        if (retainedNonQualifiedAssets.signum() < 0) {
            throw new IllegalArgumentException(
                    "Retained non-qualified assets cannot be negative.");
        }

        this.accountBalances =
                List.copyOf(accountBalances);
    }

    /*
     * Creates the initial projection snapshot from
     * the user's actual account portfolio.
     *
     * No Account objects are modified.
     */
    public static ProjectedPortfolio from(
            AccountPortfolio portfolio) {

        Objects.requireNonNull(
                portfolio,
                "Account portfolio is required.");

        List<ProjectedAccountBalance> balances =
                new ArrayList<>();

        for (Account account :
                portfolio.getAccounts()) {

            balances.add(
                    new ProjectedAccountBalance(
                            account,
                            account.getCurrentBalance()));
        }

        return new ProjectedPortfolio(
                balances);
    }

    ProjectedPortfolio withTaxableSuccession(TaxableAccountSuccession succession) {
        return Objects.equals(taxableSuccession, succession) ? this
                : new ProjectedPortfolio(accountBalances, retainedNonQualifiedAssets, succession);
    }

    TaxableAccountSuccession taxableSuccession(Account account) {
        return taxableSuccession != null && taxableSuccession.appliesTo(account.getType(), account.getOwnership())
                ? taxableSuccession : null;
    }

    IncomeSourceAttribution withdrawalReceipt(Account account, BigDecimal amount, IncomeSourceAttribution.Purpose purpose) {
        var receipt = IncomeSourceAttribution.withdrawal(account, amount,
                IncomeSourceAttribution.withdrawalKind(account), purpose);
        var authority = taxableSuccession(account);
        return authority == null ? receipt : receipt.forTaxableSuccessor(authority);
    }

    public BigDecimal getUnallocatedCash() {
        return getRetainedNonQualifiedAssets();
    }

    public BigDecimal getRetainedNonQualifiedAssets() {
        return retainedNonQualifiedAssets;
    }

    public List<ProjectedAccountBalance> getAccountBalances() {
        return accountBalances;
    }

    public BigDecimal getTotalBalance() {

        return getAccountBalanceTotal().add(
                retainedNonQualifiedAssets);
    }

    public BigDecimal getAccountBalanceTotal() {

        return accountBalances
                .stream()
                .map(ProjectedAccountBalance::getBalance)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);
    }

    public BigDecimal getBalance(
            AccountOwnership ownership,
            RmdAccountCategory category) {

        Objects.requireNonNull(
                ownership,
                "Account ownership is required.");

        Objects.requireNonNull(
                category,
                "RMD account category is required.");

        return accountBalances
                .stream()
                .filter(projected ->
                        projected
                                .getAccount()
                                .getOwnership()
                                == ownership)
                .filter(projected ->
                        projected
                                .getAccount()
                                .getType()
                                .isSubjectToOwnerRmd())
                .filter(projected ->
                        projected
                                .getAccount()
                                .getType()
                                .getRmdAccountCategory()
                                == category)
                .map(ProjectedAccountBalance::getBalance)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);
    }

    public ProjectedPortfolio withBalance(
            Account account,
            BigDecimal newBalance) {

        Objects.requireNonNull(
                account,
                "Account is required.");

        Objects.requireNonNull(
                newBalance,
                "New balance is required.");

        if (newBalance.signum() < 0) {
            throw new IllegalArgumentException(
                    "Projected account balance cannot be negative.");
        }

        List<ProjectedAccountBalance> updatedBalances =
                accountBalances
                        .stream()
                        .map(projected -> {

                            if (projected.getAccount() == account) {

                                return new ProjectedAccountBalance(
                                        account,
                                        newBalance);
                            }

                            return projected;
                        })
                        .toList();

        return new ProjectedPortfolio(
                updatedBalances,
                retainedNonQualifiedAssets, taxableSuccession);
    }

    public BigDecimal getBalance(
            Account account) {

        Objects.requireNonNull(
                account,
                "Account is required.");

        return accountBalances
                .stream()
                .filter(projected ->
                        projected.getAccount() == account)
                .map(ProjectedAccountBalance::getBalance)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Account is not part of projected portfolio."));
    }

    public ProjectedPortfolio applyGrowth(
            BigDecimal annualReturnRate) {

        Objects.requireNonNull(
                annualReturnRate,
                "Annual return rate is required.");

        List<ProjectedAccountBalance> updatedBalances =
                accountBalances
                        .stream()
                        .map(projected -> {

                            BigDecimal currentBalance =
                                    projected.getBalance();

                            BigDecimal growth =
                                    currentBalance.multiply(
                                            annualReturnRate);

                            BigDecimal newBalance =
                                    currentBalance.add(growth);

                            return new ProjectedAccountBalance(
                                    projected.getAccount(),
                                    newBalance);
                        })
                        .toList();

        return new ProjectedPortfolio(
                updatedBalances,
                retainedNonQualifiedAssets.multiply(
                        BigDecimal.ONE.add(annualReturnRate)), taxableSuccession);
    }

    public ProjectedPortfolio withAdditionalCash(
            BigDecimal amount) {

        return withAdditionalRetainedNonQualifiedAssets(amount);
    }

    public ProjectedPortfolio withAdditionalRetainedNonQualifiedAssets(
            BigDecimal amount) {

        Objects.requireNonNull(
                amount,
                "Cash amount is required.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Cash amount cannot be negative.");
        }

        return new ProjectedPortfolio(
                accountBalances,
                retainedNonQualifiedAssets.add(amount), taxableSuccession);
    }

    public ProjectedPortfolio withRetainedNonQualifiedAssetWithdrawal(
            BigDecimal amount) {

        Objects.requireNonNull(amount, "Withdrawal amount is required.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Withdrawal amount cannot be negative.");
        }

        if (amount.compareTo(retainedNonQualifiedAssets) > 0) {
            throw new IllegalArgumentException(
                    "Withdrawal cannot exceed retained non-qualified assets.");
        }

        return new ProjectedPortfolio(
                accountBalances,
                retainedNonQualifiedAssets.subtract(amount), taxableSuccession);
    }

    public ProjectedPortfolio withWithdrawal(
            Account account,
            BigDecimal amount) {

        Objects.requireNonNull(
                account,
                "Account is required.");

        Objects.requireNonNull(
                amount,
                "Withdrawal amount is required.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Withdrawal amount cannot be negative.");
        }

        BigDecimal currentBalance =
                getBalance(account);

        if (amount.compareTo(currentBalance) > 0) {
            throw new IllegalArgumentException(
                    "Withdrawal cannot exceed projected account balance.");
        }

        BigDecimal newBalance =
                currentBalance.subtract(amount);

        return withBalance(
                account,
                newBalance);
    }

    public ProjectedPortfolio withGrowth(
            BigDecimal growthAmount) {

        Objects.requireNonNull(
                growthAmount,
                "Growth amount is required.");

        if (getAccountBalanceTotal().signum() == 0) {
            return withGrowth(
                    BigDecimal.ZERO,
                    growthAmount);
        }

        return withGrowth(
                growthAmount,
                BigDecimal.ZERO);
    }

    /*
     * Applies the already-calculated aggregate investment
     * growth to its two projected asset components. Retained
     * RMD assets earn the same general investment return as
     * accounts, but must not have their growth attributed to
     * an account (especially a tax-deferred account).
     */
    public ProjectedPortfolio withGrowth(
            BigDecimal accountGrowth,
            BigDecimal retainedNonQualifiedAssetGrowth) {

        Objects.requireNonNull(
                accountGrowth,
                "Account growth is required.");

        Objects.requireNonNull(
                retainedNonQualifiedAssetGrowth,
                "Retained non-qualified asset growth is required.");

        BigDecimal accountTotal = getAccountBalanceTotal();

        if (accountTotal.signum() == 0) {
            if (accountGrowth.signum() != 0) {
                throw new IllegalArgumentException(
                        "Account growth requires a positive account balance.");
            }

            return new ProjectedPortfolio(
                    accountBalances,
                    retainedNonQualifiedAssets.add(
                            retainedNonQualifiedAssetGrowth), taxableSuccession);
        }

        List<ProjectedAccountBalance> updatedBalances =
                accountBalances
                        .stream()
                        .map(projected -> {

                            BigDecimal share =
                                    projected
                                            .getBalance()
                                            .divide(
                                                    accountTotal,
                                                    12,
                                                    RoundingMode.HALF_UP);

                            BigDecimal accountBalanceGrowth =
                                    accountGrowth
                                            .multiply(share);

                            BigDecimal newBalance =
                                    projected
                                            .getBalance()
                                            .add(accountBalanceGrowth);

                            return new ProjectedAccountBalance(
                                    projected.getAccount(),
                                    newBalance);
                        })
                        .toList();

        return new ProjectedPortfolio(
                updatedBalances,
                retainedNonQualifiedAssets.add(
                        retainedNonQualifiedAssetGrowth), taxableSuccession);
    }




    /**
     * Allocates growth for the versioned Roth succession policy. The last positive opening
     * occurrence receives the residual from rounding proportional shares.
     */
    ProjectedPortfolio withExactGrowth(
            BigDecimal accountGrowth,
            BigDecimal retainedNonQualifiedAssetGrowth) {

        Objects.requireNonNull(accountGrowth, "Account growth is required.");
        Objects.requireNonNull(retainedNonQualifiedAssetGrowth, "Retained asset growth is required.");

        BigDecimal openingTotal = getAccountBalanceTotal();
        if (openingTotal.signum() == 0) {
            return withGrowth(accountGrowth, retainedNonQualifiedAssetGrowth);
        }
        if (openingTotal.add(accountGrowth).signum() < 0) {
            throw new IllegalArgumentException("Account growth cannot reduce principal below zero.");
        }

        int residualIndex = accountBalances.size() - 1;
        while (accountBalances.get(residualIndex).getBalance().signum() == 0) {
            residualIndex--;
        }

        BigDecimal allocatedGrowth = BigDecimal.ZERO;
        int roundedShares = 0;
        List<ProjectedAccountBalance> updatedBalances = new ArrayList<>(accountBalances.size());
        for (int index = 0; index < accountBalances.size(); index++) {
            ProjectedAccountBalance projected = accountBalances.get(index);
            BigDecimal openingBalance = projected.getBalance();
            if (openingBalance.signum() == 0) {
                updatedBalances.add(projected);
                continue;
            }

            BigDecimal growth;
            if (index == residualIndex) {
                growth = accountGrowth.subtract(allocatedGrowth);
                BigDecimal difference = growth.multiply(openingTotal)
                        .subtract(accountGrowth.multiply(openingBalance)).abs();
                BigDecimal roundingBound = accountGrowth.abs().multiply(openingTotal)
                        .multiply(BigDecimal.valueOf(5L * roundedShares, 13));
                if (difference.compareTo(roundingBound) > 0) {
                    throw new IllegalStateException("Account growth residual exceeds proportional rounding.");
                }
            } else {
                BigDecimal share = openingBalance.divide(openingTotal, 12, RoundingMode.HALF_UP);
                growth = accountGrowth.multiply(share);
                roundedShares++;
            }
            allocatedGrowth = allocatedGrowth.add(growth);
            updatedBalances.add(new ProjectedAccountBalance(
                    projected.getAccount(), openingBalance.add(growth)));
        }

        return new ProjectedPortfolio(updatedBalances,
                retainedNonQualifiedAssets.add(retainedNonQualifiedAssetGrowth), taxableSuccession);
    }
}
