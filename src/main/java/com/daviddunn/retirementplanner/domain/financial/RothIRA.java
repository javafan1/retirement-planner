
package com.daviddunn.retirementplanner.domain.financial;

import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public class RothIRA extends Account {

    private UUID rothRolloverLinkageId;
    private boolean modeledDestination;

    void retainModeledDestination(RothIRA original) {
        modeledDestination |= original.modeledDestination;
    }

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    public boolean isModeledDestination() {
        return modeledDestination;
    }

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

    public RothIRA(String name, AccountOwnership ownership, BigDecimal currentBalance) {
        this(name, ownership, currentBalance, false);
    }

    @JsonCreator
    public RothIRA(
            @JsonProperty("name") String name,
            @JsonProperty("ownership") AccountOwnership ownership,
            @JsonProperty("currentBalance") BigDecimal currentBalance,
            @JsonProperty("modeledDestination") boolean modeledDestination) {

        super(name, ownership, currentBalance, AccountType.ROTH_IRA);
        this.modeledDestination = modeledDestination;
    }

    @Override
    public AccountType getType() {
        return AccountType.ROTH_IRA;
    }


}
