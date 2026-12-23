package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;

import com.scheduling.transfers.fee.FeeRule;

public class FeeRuleResponse {

    private final int fromDay;
    private final int toDay;
    private final BigDecimal fixedAmount;
    private final BigDecimal percentage;

    private FeeRuleResponse(FeeRule rule) {
        this.fromDay = rule.getFromDay();
        this.toDay = rule.getToDay();
        this.fixedAmount = rule.getFixedAmount();
        this.percentage = rule.getPercentage();
    }

    public static FeeRuleResponse from(FeeRule rule) {
        return new FeeRuleResponse(rule);
    }

    public int getFromDay() {
        return fromDay;
    }

    public int getToDay() {
        return toDay;
    }

    public BigDecimal getFixedAmount() {
        return fixedAmount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}
