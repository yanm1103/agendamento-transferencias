package com.scheduling.transfers.fee;

import java.math.BigDecimal;
import java.util.Objects;

public final class FeeBracket {

    private final int fromDay;
    private final int toDay;

    // Usando BigDecimal aqui pois a alternativa que talvez fosse mais óbvia, double, poderia introduzir erro no cálculo.
    // Por exemplo, em double, 0.1 + 0.2 != 0.3
    private final BigDecimal fixedAmount;
    private final BigDecimal percentage;

    public FeeBracket(int fromDay, int toDay, BigDecimal fixedAmount, BigDecimal percentage) {
        if (fromDay < 0 || toDay < fromDay) {
            throw new IllegalArgumentException("Invalid day range: " + fromDay + " to " + toDay);
        }
        this.fromDay = fromDay;
        this.toDay = toDay;
        this.fixedAmount = requireNonNegative(fixedAmount, "fixedAmount");
        this.percentage = requireNonNegative(percentage, "percentage");
    }

    public boolean covers(long days) {
        return days >= fromDay && days <= toDay;
    }

    boolean overlaps(FeeBracket other) {
        return fromDay <= other.toDay && other.fromDay <= toDay;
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

    @Override
    public String toString() {
        return fromDay + "-" + toDay;
    }

    private static BigDecimal requireNonNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name + " is required");
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        return value;
    }
}
