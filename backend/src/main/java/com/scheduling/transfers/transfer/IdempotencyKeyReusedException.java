package com.scheduling.transfers.transfer;

public class IdempotencyKeyReusedException extends RuntimeException {

    public IdempotencyKeyReusedException() {
        super("Idempotency key was already used for a different transfer");
    }
}
