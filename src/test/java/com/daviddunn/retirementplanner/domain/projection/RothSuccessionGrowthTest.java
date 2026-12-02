package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.Roth401K;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RothSuccessionGrowthTest {
    @Test
    void reconcilesCentVisibleGrowthAndAssignsOnlyTheRoundingResidual() {
        var first = position("First", "100000000000");
        var second = position("Second", "100000000000");
        var last = position("Last", "100000000000");
        var depleted = position("Depleted", "0");
        var opening = new ProjectedPortfolio(List.of(first, second, last, depleted));
        var growth = money("15000000000");
        var closing = opening.withExactGrowth(growth, BigDecimal.ZERO);

        assertMoney("105000000000.010", closing.getBalance(last.getAccount()));
        assertMoney("104999999999.995", closing.getBalance(first.getAccount()));
        assertMoney("315000000000", closing.getTotalBalance());
        assertMoney("314999999999.985", opening.withGrowth(growth, BigDecimal.ZERO).getTotalBalance());
        assertSame(depleted, closing.getAccountBalances().getLast());

        var reordered = new ProjectedPortfolio(List.of(last, second, first, depleted));
        assertMoney("105000000000.010", reordered.withExactGrowth(growth, BigDecimal.ZERO)
                .getBalance(first.getAccount()));
        assertEquals(closing.getTotalBalance(), opening.withExactGrowth(growth, BigDecimal.ZERO).getTotalBalance());
    }

    @Test
    void reconcilesUnequalAccountsAndRetainedAssetsDuringALoss() {
        var first = position("First", "20");
        var last = position("Last", "80");
        var opening = new ProjectedPortfolio(List.of(first, last), money("10"));
        var closing = opening.withExactGrowth(money("-25"), money("-2.50"));

        assertMoney("15", closing.getBalance(first.getAccount()));
        assertMoney("60", closing.getBalance(last.getAccount()));
        assertMoney("7.50", closing.getRetainedNonQualifiedAssets());
        assertMoney("82.50", closing.getTotalBalance());
        assertMoney("0", opening.withExactGrowth(money("-100"), money("-10")).getTotalBalance());
        assertThrows(IllegalArgumentException.class,
                () -> opening.withExactGrowth(money("-100.01"), BigDecimal.ZERO));
    }

    @Test
    void refusesWhenASevereLossAndRoundedSharesWouldOverdrawTheResidualAccount() {
        var opening = new ProjectedPortfolio(List.of(
                position("First", "1"), position("Second", "1"), position("Last", "1")));
        assertThrows(IllegalArgumentException.class,
                () -> opening.withExactGrowth(money("-3"), BigDecimal.ZERO));
    }

    @Test
    void conservesAnOpeningRolloverBeforeApplyingGrowthOnce() {
        var source = new Roth401K("Source", AccountOwnership.SPOUSE, money("50000"));
        var destination = new RothIRA("Destination", AccountOwnership.PRIMARY, money("40000"));
        var accounts = new AccountPortfolio(List.of(source, destination));
        var opening = ProjectedPortfolio.from(accounts);
        var death = LocalDate.of(2030, 1, 1);
        SpousalRothRolloverLinkage.confirm(accounts, source, death, AccountOwnership.PRIMARY, destination);

        assertThrows(IllegalArgumentException.class, () -> SpousalRothOpeningTransfer.apply(
                accounts, opening, source, death, death, AccountOwnership.PRIMARY));
        var transfer = SpousalRothOpeningTransfer.apply(
                accounts, opening, source, death, death.plusYears(1), AccountOwnership.PRIMARY);
        assertSame(source, transfer.source());
        assertSame(destination, transfer.destination());
        assertMoney("50000", transfer.amount());
        assertMoney("0", transfer.portfolio().getBalance(source));
        assertMoney("90000", transfer.portfolio().getBalance(destination));
        assertMoney("90000", transfer.portfolio().getTotalBalance());
        var closing = transfer.portfolio().withExactGrowth(money("4500"), BigDecimal.ZERO);
        assertMoney("94500", closing.getBalance(destination));
        assertMoney("50000", opening.getBalance(source));
        assertMoney("40000", destination.getCurrentBalance());
    }

    private static ProjectedAccountBalance position(String name, String amount) {
        var balance = money(amount);
        return new ProjectedAccountBalance(new RothIRA(name, AccountOwnership.PRIMARY, balance), balance);
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), () -> "Actual " + actual);
    }
}
