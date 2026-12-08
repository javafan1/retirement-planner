package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FrozenNiitRulesTest {
    @Test
    void pricesWithVerifiedFrozenBytesAndRejectsTampering() {
        var rules = FrozenNiitRules.captureBundled();
        var calculation = new NetInvestmentIncomeTaxCalculator(rules).calculate(
                FilingStatus.MARRIED_FILING_JOINTLY, new BigDecimal("300000"), new BigDecimal("5760"), BigDecimal.ZERO);
        assertEquals(new BigDecimal("218.88"), calculation.tax());
        assertThrows(IllegalArgumentException.class,
                () -> new FrozenNiitRules(rules.format(), rules.payload() + " ", rules.sha256()));
        assertThrows(IllegalArgumentException.class,
                () -> new FrozenNiitRules("future", rules.payload(), rules.sha256()));
        assertThrows(IllegalArgumentException.class,
                () -> new FrozenNiitRules(rules.format(), null, rules.sha256()));
        assertThrows(IllegalArgumentException.class,
                () -> new FrozenNiitRules(rules.format(), rules.payload(), "0".repeat(64)));
        for (String tampered : new String[]{rules.payload().replace("250000", "250001"),
                rules.payload().replace("0.038", "0.039")}) {
            assertNotEquals(rules.payload(), tampered);
            assertThrows(IllegalArgumentException.class,
                    () -> new FrozenNiitRules(rules.format(), tampered, rules.sha256()));
        }
        assertThrows(IllegalArgumentException.class, () -> new NetInvestmentIncomeTaxCalculation(
                calculation.model(), calculation.filingStatus(), calculation.magi(), calculation.taxableAnnuities(),
                calculation.taxableInterest(), calculation.deductions(), calculation.magiAdjustment(),
                calculation.threshold().add(BigDecimal.ONE), calculation.rate(), calculation.tax(), rules));
    }
}
