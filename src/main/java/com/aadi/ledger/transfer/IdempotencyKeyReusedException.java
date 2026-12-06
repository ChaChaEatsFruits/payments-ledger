package com.aadi.ledger.transfer;

public class IdempotencyKeyReusedException extends RuntimeException {
    public IdempotencyKeyReusedException(String idempotencyKey) {
        super("Idempotency key "+idempotencyKey+" is alredy in use");
    }
}
