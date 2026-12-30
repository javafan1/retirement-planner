package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverAuthorization;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.AccountReference;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Run-local occurrences for subsequent certification against frozen inputs and annual rows. */
public record RothSuccessionExecutionEvidence(String traditionalPolicy, List<OwnAccount> ownAccounts, List<Transfer> transfers) {
    public static final String POLICY = "FL-BASIC-SPOUSAL-ROTH-SUCCESSION-EXACT-GROWTH-V1";

    public static final String FEDERAL_IRA_POLICY = "FEDERAL-SPOUSAL-ROTH-IRA-SUCCESSION-EXACT-GROWTH-V1";

    public RothSuccessionExecutionEvidence {
        ownAccounts = List.copyOf(ownAccounts);
        transfers = List.copyOf(transfers);
    }

    public static final String EMPLOYER_SUCCESSION = "SPOUSAL-DESIGNATED-ROTH-TRANSFER-V1";

    public String policy() {
        if (FederalRetirementIntegration.POLICY.equals(traditionalPolicy) && !transfers.isEmpty()) {
            return EMPLOYER_SUCCESSION;
        }
        if (ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY.equals(traditionalPolicy)) return traditionalPolicy;
        return FederalRetirementIntegration.POLICY.equals(traditionalPolicy) ? FEDERAL_IRA_POLICY : POLICY;
    }

    public record OwnAccount(AccountReference source, AccountOwnership survivor, LocalDate effectiveDate,
            BigDecimal openingPrincipal) {}

    public record Transfer(AccountReference source, AccountReference destination, LocalDate effectiveDate,
            BigDecimal amount, BigDecimal destinationOpeningPrincipal,
            SpousalRothRolloverAuthorization authorization) {}
}
