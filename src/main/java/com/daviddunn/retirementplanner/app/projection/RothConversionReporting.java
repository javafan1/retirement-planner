package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;

import java.math.BigDecimal;
import java.util.Locale;

import static com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION;

/** Receipt labels for accepted results. An election alone never establishes an executed conversion. */
public final class RothConversionReporting {
    private RothConversionReporting() { }

    public static String transfer(IncomeSourceAttribution receipt) {
        var from = receipt.account().orElseThrow();
        var to = receipt.destination().orElseThrow();
        return transfer(from.name() + " / " + from.type(), from.owner(), receipt.owner().orElseThrow(),
                to.name() + " / " + to.type(), to.owner());
    }

    public static String transfer(RetainedProjectionSnapshot annual, RetainedProjectionSnapshot.Income receipt) {
        var from = annual.accounts().get(receipt.account().account());
        var to = annual.accounts().get(receipt.destination().account());
        return transfer(from.name() + " / " + from.type(), from.owner(), receipt.owner(),
                to.name() + " / " + to.type(), to.owner());
    }

    private static String transfer(String source, AccountOwnership original, AccountOwnership effective,
                                   String destination, AccountOwnership recipient) {
        String owner = original == effective ? "Original source " + source + " (" + original + ")"
                : "Successor source " + source + " (original " + original + ", effective " + effective + ")";
        return owner + " to " + destination + " (" + recipient + ")";
    }

    public static String totals(RetainedProjectionSnapshot annual) {
        BigDecimal original = BigDecimal.ZERO;
        BigDecimal successor = BigDecimal.ZERO;
        for (var year : annual.years()) {
            for (var receipt : year.sources()) {
                if (receipt.kind() != ROTH_CONVERSION || receipt.account() == null || receipt.owner() == null) continue;
                if (annual.accounts().get(receipt.account().account()).owner() == receipt.owner()) {
                    original = original.add(receipt.gross());
                } else {
                    successor = successor.add(receipt.gross());
                }
            }
        }
        if (original.signum() == 0 && successor.signum() == 0) return "";
        return String.format(Locale.US, "Actual Roth conversions from original sources $%,.2f and successor sources $%,.2f.",
                original, successor);
    }
}
