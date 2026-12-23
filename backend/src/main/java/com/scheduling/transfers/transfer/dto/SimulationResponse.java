package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;

import com.scheduling.transfers.fee.CalculatedFee;

public class SimulationResponse {

    private final BigDecimal fee;
    private final FeeRuleResponse feeRule;
    private final BigDecimal totalAmount;

    public SimulationResponse(BigDecimal amount, CalculatedFee fee) {
        this.fee = fee.getAmount();
        this.feeRule = FeeRuleResponse.from(fee.getRule());
        this.totalAmount = amount.add(fee.getAmount());
    }

    public BigDecimal getFee() {
        return fee;
    }

    public FeeRuleResponse getFeeRule() {
        return feeRule;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
