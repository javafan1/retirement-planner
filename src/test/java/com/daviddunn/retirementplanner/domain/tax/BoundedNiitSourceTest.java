package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.financial.BrokerageAccount;
import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class BoundedNiitSourceTest {
    private static final BigDecimal INTEREST = new BigDecimal("5760");
    private static final BigDecimal IRA_DRAW = new BigDecimal("294240");
    private final BrokerageAccount brokerage = new BrokerageAccount("Synthetic Brokerage", AccountOwnership.PRIMARY,
            new BigDecimal("100000"));
    private final TraditionalIRA ira = new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, new BigDecimal("500000"));
    private final BoundedNiitAuthority authority = new BoundedNiitAuthority(List.of(brokerage, ira));
    private final NetInvestmentIncomeTaxCalculator calculator = new NetInvestmentIncomeTaxCalculator();

    @Test
    void keepsReconciledInterestAndQualifiedDrawWhileRejectingCorruption() {
        var interest = IncomeSourceAttribution.aggregate(Kind.INTEREST, Purpose.INCOME, "Modeled interest",
                INTEREST, Optional.of(INTEREST));
        var retirement = IncomeSourceAttribution.withdrawal(ira, IRA_DRAW, Kind.ORDINARY_RETIREMENT_WITHDRAWAL, Purpose.CASH_FLOW);
        var debit = IncomeSourceAttribution.withdrawal(brokerage, BigDecimal.ONE, Kind.ORDINARY_WITHDRAWAL, Purpose.TAX_FUNDING);
        var income = new TaxIncome(BigDecimal.ZERO, BigDecimal.ZERO, IRA_DRAW, BigDecimal.ZERO, INTEREST);
        var sources = List.of(interest, retirement, debit);
        var priced = calculator.calculate(income.withIncomeSources(sources), FilingStatus.MARRIED_FILING_JOINTLY,
                new BigDecimal("300000"), authority);
        assertEquals(new BigDecimal("218.88"), priced.tax());
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(income.withIncomeSources(sources),
                FilingStatus.MARRIED_FILING_JOINTLY, new BigDecimal("300000")));

        var wrongRetirement = IncomeSourceAttribution.withdrawal(ira, IRA_DRAW.subtract(BigDecimal.ONE),
                Kind.ORDINARY_RETIREMENT_WITHDRAWAL, Purpose.CASH_FLOW);
        var stranger = new BrokerageAccount(brokerage.getName(), AccountOwnership.PRIMARY, brokerage.getCurrentBalance());
        var otherDebit = IncomeSourceAttribution.withdrawal(stranger, BigDecimal.ONE, Kind.ORDINARY_WITHDRAWAL, Purpose.TAX_FUNDING);
        var cash = new CheckingAccount("Synthetic Checking", AccountOwnership.PRIMARY, BigDecimal.TEN);
        var unknownCash = new IncomeSourceAttribution(Kind.ORDINARY_WITHDRAWAL, Purpose.CASH_FLOW,
                Optional.of(AccountOwnership.PRIMARY), Optional.of(IncomeSourceAttribution.AccountReference.capture(cash)),
                Optional.empty(), cash.getName(), BigDecimal.ONE, Optional.empty(), OptionalInt.empty(), Optional.empty());
        var knownZero = new IncomeSourceAttribution(debit.kind(), debit.purpose(), debit.owner(), debit.account(),
                debit.destination(), debit.description(), debit.grossAmount(), Optional.of(BigDecimal.ZERO),
                debit.taxYear(), debit.pension());
        var wrongPurpose = IncomeSourceAttribution.withdrawal(brokerage, BigDecimal.ONE, Kind.ORDINARY_WITHDRAWAL, Purpose.INCOME);
        for (var invalid : List.of(List.of(retirement, debit), List.of(interest, interest, retirement, debit),
                List.of(interest, wrongRetirement, debit), List.of(interest, retirement, otherDebit),
                List.of(interest, retirement, unknownCash), List.of(interest, retirement, knownZero),
                List.of(interest, retirement, wrongPurpose))) {
            assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(income.withIncomeSources(invalid),
                    FilingStatus.MARRIED_FILING_JOINTLY, new BigDecimal("300000"), authority), invalid::toString);
        }
    }
}
