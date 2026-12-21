package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.IrmaaRules;

import java.math.BigDecimal;
import java.util.NavigableSet;
import java.util.TreeSet;

/** One year's retries. Only the aggregate premium enters the next deterministic funding pass. */
final class MedicareSettlement {
    private final NavigableSet<BigDecimal> attempted = new TreeSet<>();

    boolean retry(int year, BigDecimal funded, BigDecimal priced, IrmaaRules rules,
            FilingStatus status, boolean survivorIraPeriod) {
        if (funded.compareTo(priced) == 0) return false;
        attempted.add(funded);
        boolean cycle = attempted.contains(priced);
        // Initial zero pass plus at most one funded trial per applicable tier.
        if (!cycle && attempted.size() <= rules.getBrackets().stream()
                .filter(bracket -> bracket.getFilingStatus() == status).count()) {
            return true;
        }
        String detail = "Medicare funding did not converge in " + year
                + (cycle ? " (premium cycle)." : " (IRMAA tier limit reached).")
                + " Funded premium " + funded + ", repriced premium " + priced + ".";
        if (survivorIraPeriod) {
            throw new SpousalIraRmdUnavailable(year,
                    SpousalIraRmdUnavailable.Reason.MEDICARE_FUNDING_NONCONVERGENCE, detail);
        }
        throw new IllegalStateException(detail);
    }
}
