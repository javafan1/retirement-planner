package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

/** Independent worksheets only for the fixed zero-growth, no-other-income C-A controls. */
final class DetailedRetirementOracles {
    private DetailedRetirementOracles() { }

    static void verify(StateTaxJurisdiction state, String profile, RetainedProjectionSnapshot history,
            RetainedProjectionSnapshot.Annual row, boolean joint) {
        boolean sep = profile.startsWith("product");
        boolean expanded = profile.startsWith("all18");
        var survivor = profile.contains("PrimaryDies") || expanded && !profile.contains("SpouseDies")
                ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var agi = row.agi();
        var taxable = ZERO;
        var illinoisBase = ZERO;
        var original = ZERO;
        var taxFunding = ZERO;
        for (var receipt : row.sources()) {
            if (receipt.account() == null) continue;
            var account = history.accounts().get(receipt.account().account());
            assertEquals(sep ? AccountOwnership.PRIMARY : survivor, receipt.owner());
            if (account.type().getTaxTreatment() != TaxTreatment.TAX_DEFERRED) continue;
            assertEquals(account.owner() != receipt.owner(), receipt.successorRmdTreatment() != null);
            equal(receipt.gross(), receipt.taxable());
            taxable = taxable.add(receipt.gross());
            if (receipt.purpose() == Purpose.TAX_FUNDING) taxFunding = taxFunding.add(receipt.gross());
            if (account.owner() == receipt.owner() && account.type() == AccountType.TRADITIONAL_IRA) {
                original = original.add(receipt.gross());
            }
            switch (account.type()) {
                case SEP_IRA, SIMPLE_IRA, TRADITIONAL_GOVERNMENTAL_457B -> illinoisBase = illinoisBase.add(receipt.gross());
                case TRADITIONAL_IRA, ROLLOVER_IRA, TRADITIONAL_401K, TRADITIONAL_403B -> { }
                default -> fail(account.type().toString());
            }
        }
        equal(agi, taxable);
        equal(row.taxFunding(), taxFunding);
        equal(ZERO, row.rmdBefore());
        equal(row.rmd(), row.rmdDuring());
        if (sep) {
            equal(n("32434.80"), agi.subtract(taxFunding));
            equal(n("1240").add(agi.subtract(n("28500")).multiply(n(".12"))), row.federalTax());
            assertTrue(taxFunding.subtract(row.federalTax()).subtract(row.stateTax()).abs().compareTo(n(".01")) <= 0);
        } else {
            equal(agi, row.rmd());
            equal(row.beginning().subtract(row.federalTax()).subtract(row.stateTax()).subtract(n("2434.80"))
                    .setScale(2, RoundingMode.HALF_UP), row.ending());
        }
        var notes = row.state().limitations().toString();
        var expected = switch (state) {
            case AK, FL, NV, NH, SD, TN, TX, WY -> {
                assertTrue(notes.contains(state.displayName()));
                if (state != StateTaxJurisdiction.FL) {
                    assertTrue(notes.contains("no-general-individual-income-tax-2026-v1"));
                    assertTrue(notes.contains(Integer.toString(row.year())));
                }
                yield ZERO;
            }
            case MI -> {
                equal(original, row.michiganDeduction());
                for (var decision : row.state().michigan().decisions()) {
                    if (decision.source().successorRmdTreatment() != null) {
                        assertEquals("UNKNOWN", decision.qualification().name());
                        equal(ZERO, decision.eligibleAmount());
                    }
                }
                yield agi.subtract(original).subtract(n(joint ? "11800" : "5900")).max(ZERO).multiply(n(".0425"));
            }
            case AZ -> flat(agi, sep ? "24200" : joint ? "36400" : "18200", ".025");
            case NC -> flat(agi, joint ? "25500" : "12750", switch (row.year()) {
                case 2026 -> ".0399";
                case 2027 -> ".0349";
                default -> ".0299";
            });
            case IL -> {
                if (illinoisBase.signum() > 0) assertTrue(notes.contains("no Illinois subtraction"));
                yield flat(illinoisBase, joint ? "7850" : "3925", ".0495");
            }
            case VA -> {
                // 2041 exceeds the full phase-out. Both members are seniors on the joint return.
                if (expanded) {
                    var base = agi.subtract(n(joint ? "33460" : "4730"));
                    yield cents(n("720").add(base.subtract(n("17000")).multiply(n(".0575"))));
                }
                if (sep) {
                    var base = agi.subtract(n(row.year() == 2026 ? "22480" : "22930"));
                    yield cents(n("120").add(base.subtract(n("5000")).multiply(n(".05"))));
                }
                // Adjusted income remains below the single no-tax threshold before standard deduction.
                assertTrue(agi.subtract(n("12000")).compareTo(n("11950")) < 0);
                yield ZERO;
            }
            case KY, GA, OK -> {
                var pool = state == StateTaxJurisdiction.OK ? agi.min(n("10000")) : agi;
                assertTrue(notes.contains("capped retirement subtraction " + pool.toPlainString()), notes);
                // OK 2037: 19,118.96 less 10,000, 6,350 and 1,000 stays in the zero band.
                yield ZERO;
            }
            case AL -> {
                // Single 2037 Beneficiary has 918.96 after the extra federal age deduction.
                var liability = agi.subtract(n("18200")).max(ZERO).multiply(n(".10"));
                var base = agi.subtract(n("10500")).subtract(liability).max(ZERO);
                if (base.signum() == 0) yield ZERO;
                assertTrue(notes.contains("eligible federal liability deduction " + liability.stripTrailingZeros().toPlainString()));
                yield cents(n("110").add(base.subtract(n("3000")).multiply(n(".05"))));
            }
            case PA, IA, MS -> ZERO;
            default -> throw new AssertionError(state);
        };
        assertEquals(0, expected.compareTo(row.stateTax()),
                () -> state + " " + row.year() + " expected " + expected + " got " + row.stateTax() + " " + notes);
    }

    private static BigDecimal flat(BigDecimal amount, String deduction, String rate) {
        return cents(amount.subtract(n(deduction)).max(ZERO).multiply(n(rate)));
    }

    private static BigDecimal cents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    private static void equal(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), () -> expected + " vs " + actual);
    }
}
