package com.scheduling.transfers.fee;

import java.math.BigDecimal;

public final class CalculatedFee {

    private final BigDecimal amount;
    private final FeeRule rule;

    public CalculatedFee(BigDecimal amount, FeeRule rule) {
        this.amount = amount;
        this.rule = rule;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public FeeRule getRule() {
        return rule;
    }
}
