package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SpousalRothRolloverLinkageTest {
    private static final LocalDate DEATH = LocalDate.of(2030, 1, 1);
    private static final AccountOwnership SURVIVOR = AccountOwnership.PRIMARY;

    @Test
    void federalAssumptionRequiresUnambiguousDestinationAndCannotActAsExplicitPermission() {
        var portfolio = new AccountPortfolio();
        var source = new Roth401K("Source", AccountOwnership.SPOUSE, new BigDecimal("350000"));
        var first = new RothIRA("First", SURVIVOR, BigDecimal.ZERO, true);
        var second = new RothIRA("Second", SURVIVOR, BigDecimal.ZERO);
        portfolio.addAccount(source);
        portfolio.addAccount(first);
        portfolio.addAccount(second);
        assertThrows(IllegalArgumentException.class,
                () -> SpousalRothRolloverLinkage.authorizeFederalAssumption(portfolio, source, DEATH, SURVIVOR));
        assertNull(source.getSpousalRothRolloverAuthorization());
        portfolio.removeAccount(second);
        SpousalRothRolloverLinkage.authorizeFederalAssumption(portfolio, source, DEATH, SURVIVOR);
        assertSame(first, SpousalRothRolloverLinkage.requireAuthorizedDestination(portfolio, source, DEATH, SURVIVOR, true));
        assertThrows(IllegalArgumentException.class,
                () -> SpousalRothRolloverLinkage.requireAuthorizedDestination(portfolio, source, DEATH, SURVIVOR));
        var renamed = new RothIRA("Renamed", SURVIVOR, BigDecimal.ZERO);
        portfolio.replaceAccount(first, renamed);
        assertTrue(renamed.isModeledDestination());
        assertSame(renamed, SpousalRothRolloverLinkage.requireAuthorizedDestination(portfolio, source, DEATH, SURVIVOR, true));
        portfolio.removeAccount(renamed);
        portfolio.addAccount(second);
        assertThrows(IllegalArgumentException.class,
                () -> SpousalRothRolloverLinkage.authorizeFederalAssumption(portfolio, source, DEATH, SURVIVOR));
    }

    @Test
    void keepsLinkageThroughCompatibleEditsAndJsonButNeverRetargetsIdenticalAccounts() throws Exception {
        var portfolio = new AccountPortfolio();
        var source = new Roth401K("Source", AccountOwnership.SPOUSE, new BigDecimal("50000"));
        var first = new RothIRA("Same", SURVIVOR, BigDecimal.ZERO);
        var second = new RothIRA("Same", SURVIVOR, BigDecimal.ZERO);
        portfolio.addAccount(source);
        portfolio.addAccount(first);
        portfolio.addAccount(second);
        SpousalRothRolloverLinkage.confirm(portfolio, source, DEATH, SURVIVOR, first);
        var edited = new RothIRA("Renamed", SURVIVOR, BigDecimal.TEN);
        portfolio.replaceAccount(first, edited);
        assertEquals(first.getRothRolloverLinkageId(), edited.getRothRolloverLinkageId());

        var mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        var restored = mapper.readValue(mapper.writeValueAsBytes(portfolio), AccountPortfolio.class);
        var restoredSource = (Roth401K) restored.getAccounts().getFirst();
        var restoredDestination = restored.getAccounts().get(1);
        assertSame(restoredDestination,
                SpousalRothRolloverLinkage.requireAuthorizedDestination(restored, restoredSource, DEATH, SURVIVOR));
        assertThrows(IllegalArgumentException.class,
                () -> SpousalRothRolloverLinkage.requireAuthorizedDestination(restored, restoredSource,
                        DEATH.plusYears(1), SURVIVOR));
        restored.removeAccount(restoredDestination);
        restored.addAccount(new RothIRA("Renamed", SURVIVOR, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> SpousalRothRolloverLinkage.requireAuthorizedDestination(restored, restoredSource, DEATH, SURVIVOR));
    }
}
