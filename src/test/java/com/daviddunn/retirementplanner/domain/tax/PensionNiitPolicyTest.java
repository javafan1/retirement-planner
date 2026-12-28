package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static java.math.BigDecimal.*;
import static org.junit.jupiter.api.Assertions.*;

class PensionNiitPolicyTest {
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void requireTheSelectedSurvivorAndEntireTaxableAmount(boolean bounded) {
        var pension = new Pension("Ordinary", PRIMARY, LocalDate.of(2026, 1, 1), null, TEN, ZERO, ONE);
        var second = new Pension("Second", SPOUSE, pension.getStartDate(), null, ONE, ZERO);
        var payment = new BigDecimal("12");
        var total = new BigDecimal("24");
        var survivor = IncomeSourceAttribution.pension(pension, SPOUSE, payment, 2027);
        var living = IncomeSourceAttribution.pension(second, SPOUSE, payment, 2027);
        var selected = new PensionIncomeResult(total, List.of(survivor, living));
        var calculator = new NetInvestmentIncomeTaxCalculator();
        var scope = bounded ? new BoundedNiitAuthority(List.of()) : null;
        var valid = new TaxIncome(total, ZERO, ZERO, ZERO, ZERO, selected.sources());
        var above = new BigDecimal("300000");
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(valid, FilingStatus.SINGLE, above, scope));
        assertEquals(0, calculator.calculate(valid, FilingStatus.SINGLE, above, scope, 2027, selected).tax().signum());
        var aggregate = IncomeSourceAttribution.aggregate(IncomeSourceAttribution.Kind.PENSION,
                IncomeSourceAttribution.Purpose.INCOME, "Unattributed", payment, Optional.of(payment)).inYear(2027);
        var partial = new IncomeSourceAttribution(survivor.kind(), survivor.purpose(), survivor.owner(),
                survivor.account(), survivor.destination(), survivor.description(), payment, Optional.of(ONE),
                survivor.taxYear(), survivor.pension());
        for (var replacement : List.of(aggregate, partial, living, survivor.inYear(2028),
                IncomeSourceAttribution.pension(pension, PRIMARY, payment, 2027))) {
            assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(
                    valid.withIncomeSources(List.of(replacement, living)), FilingStatus.SINGLE, above, scope, 2027, selected));
        }
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(
                new TaxIncome(payment, ZERO, ZERO, ZERO, ZERO, selected.sources()), FilingStatus.SINGLE, above, scope, 2027, selected));
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(
                valid.withIncomeSources(List.of(living)), FilingStatus.SINGLE, above, scope, 2027, selected));
        var duplicates = new PensionIncomeResult(total, List.of(living, living));
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(
                valid.withIncomeSources(duplicates.sources()), FilingStatus.SINGLE, above, scope, 2027, duplicates));
        pension.setSourceOrigin(RetirementIncomeSourceOrigin.OTHER_OR_SPECIAL_ARRANGEMENT);
        var special = new PensionIncomeResult(total, List.of(IncomeSourceAttribution.pension(pension, SPOUSE, payment, 2027), living));
        assertThrows(NiitUnsupportedInputException.class, () -> calculator.calculate(
                valid.withIncomeSources(special.sources()), FilingStatus.SINGLE, above, scope, 2027, special));
    }
}
