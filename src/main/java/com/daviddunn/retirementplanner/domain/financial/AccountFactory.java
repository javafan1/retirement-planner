package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.List;

public final class AccountFactory {

    private AccountFactory() {
    }

    public static Account create(
            AccountType type,
            String name,
            AccountOwnership ownership,
            BigDecimal balance) {

        Objects.requireNonNull(type);
        Objects.requireNonNull(name);
        Objects.requireNonNull(ownership);
        Objects.requireNonNull(balance);

        return switch (type) {

            case TRADITIONAL_IRA ->
                    new TraditionalIRA(
                            name,
                            ownership,
                            balance);

            case SEP_IRA -> new SepIRA(name, ownership, balance);
            case SIMPLE_IRA -> new SimpleIRA(name, ownership, balance);

            case ROTH_IRA ->
                    new RothIRA(
                            name,
                            ownership,
                            balance);

            case ROLLOVER_IRA ->
                    new RolloverIRA(
                            name,
                            ownership,
                            balance);

            case TRADITIONAL_401K ->
                    new Traditional401K(
                            name,
                            ownership,
                            balance);

            case TRADITIONAL_403B ->
                    new Traditional403B(
                            name,
                            ownership,
                            balance);

            case TRADITIONAL_GOVERNMENTAL_457B -> new TraditionalGovernmental457B(name, ownership, balance);

            case ROTH_403B -> new Roth403B(name, ownership, balance);
            case ROTH_GOVERNMENTAL_457B -> new RothGovernmental457B(name, ownership, balance);

            case ROTH_401K ->
                    new Roth401K(
                            name,
                            ownership,
                            balance);

            case BROKERAGE ->
                    new BrokerageAccount(
                            name,
                            ownership,
                            balance);

            case CHECKING ->
                    new CheckingAccount(
                            name,
                            ownership,
                            balance);

            case CERTIFICATE_OF_DEPOSIT ->
                    new CertificateOfDepositAccount(name, ownership, balance);

            case MONEY_MARKET ->
                    new MoneyMarketAccount(name, ownership, balance);

            case TREASURY_BILLS ->
                    new TreasuryBillsAccount(name, ownership, balance);

            case TAXABLE_OTHER ->
                    new TaxableOtherAccount(name, ownership, balance);

            case SAVINGS ->
                    new SavingsAccount(
                            name,
                            ownership,
                            balance);

            default ->
                    throw new UnsupportedOperationException(
                            "Account type not yet implemented: " + type);
        };
    }

    public static Account createInherited(
            AccountType type,
            String name,
            AccountOwnership ownership,
            BigDecimal balance,
            InheritedAccountInformation inheritedAccountInformation) {

        Objects.requireNonNull(type);
        Objects.requireNonNull(name);
        Objects.requireNonNull(ownership);
        Objects.requireNonNull(balance);
        Objects.requireNonNull(inheritedAccountInformation);

        return switch (type) {

            case INHERITED_TRADITIONAL_IRA ->
                    new InheritedTraditionalIRA(
                            name,
                            ownership,
                            balance,
                            inheritedAccountInformation);

            case INHERITED_ROTH_IRA ->
                    new InheritedRothIRA(
                            name,
                            ownership,
                            balance,
                            inheritedAccountInformation);

            default ->
                    throw new IllegalArgumentException(
                            "Not an inherited account type: " + type);
        };
    }

    public static List<AccountType> getSupportedTypes() {

        return java.util.List.of(
                AccountType.TRADITIONAL_IRA,
                AccountType.SEP_IRA,
                AccountType.SIMPLE_IRA,
                AccountType.ROLLOVER_IRA,
                AccountType.TRADITIONAL_401K,
                AccountType.TRADITIONAL_403B,
                AccountType.TRADITIONAL_GOVERNMENTAL_457B,
                AccountType.ROTH_IRA,
                AccountType.ROTH_401K,
                AccountType.ROTH_403B,
                AccountType.ROTH_GOVERNMENTAL_457B,
                AccountType.BROKERAGE,
                AccountType.CHECKING,
                AccountType.SAVINGS,
                AccountType.CERTIFICATE_OF_DEPOSIT,
                AccountType.MONEY_MARKET,
                AccountType.TREASURY_BILLS,
                AccountType.TAXABLE_OTHER,
                AccountType.INHERITED_TRADITIONAL_IRA,
                AccountType.INHERITED_ROTH_IRA
        );
    }

}
