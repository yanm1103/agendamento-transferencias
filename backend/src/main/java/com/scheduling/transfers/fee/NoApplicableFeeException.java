package com.scheduling.transfers.fee;

public class NoApplicableFeeException extends RuntimeException {

    public NoApplicableFeeException(long days) {
        super("No fee bracket applies to a transfer in " + days + " day(s)");
    }
}
