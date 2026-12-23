package com.scheduling.transfers.transfer;

import java.math.BigDecimal;

public class FeeChangedException extends RuntimeException {

    public FeeChangedException(BigDecimal expectedFee, BigDecimal currentFee) {
        super("Fee changed from " + expectedFee + " to " + currentFee);
    }
}
