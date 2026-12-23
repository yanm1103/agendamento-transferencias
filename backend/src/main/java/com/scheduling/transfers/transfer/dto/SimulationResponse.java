package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;

public class SimulationResponse {

    private final BigDecimal fee;
    private final BigDecimal totalAmount;

    public SimulationResponse(BigDecimal amount, BigDecimal fee) {
        this.fee = fee;
        this.totalAmount = amount.add(fee);
    }

    public BigDecimal getFee() {
        return fee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
