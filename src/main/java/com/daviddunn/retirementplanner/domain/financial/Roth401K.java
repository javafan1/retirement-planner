package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public class Roth401K extends Account {

    private UUID rothRolloverLinkageId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public UUID getRothRolloverLinkageId() {
        return rothRolloverLinkageId;
    }

    @JsonProperty("rothRolloverLinkageId")
    void bindRothRolloverLinkage(UUID identity) {
        if (rothRolloverLinkageId != null && !rothRolloverLinkageId.equals(identity)) {
            throw new IllegalArgumentException("Cannot replace a Roth rollover linkage identity.");
        }
        rothRolloverLinkageId = identity;
    }

    private SpousalRothRolloverAuthorization spousalRothRolloverAuthorization;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public SpousalRothRolloverAuthorization getSpousalRothRolloverAuthorization() {
        return spousalRothRolloverAuthorization;
    }

    @JsonProperty("spousalRothRolloverAuthorization")
    void authorizeSpousalRothRollover(SpousalRothRolloverAuthorization authorization) {
        spousalRothRolloverAuthorization = authorization;
    }

    @JsonCreator
    public Roth401K(
            @JsonProperty("name") String name,
            @JsonProperty("ownership") AccountOwnership ownership,
            @JsonProperty("currentBalance") BigDecimal currentBalance) {

        super(name, ownership, currentBalance, AccountType.ROTH_401K);
    }

    @Override
    public AccountType getType() {
        return AccountType.ROTH_401K;
    }

}
