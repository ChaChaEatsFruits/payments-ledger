package com.aadi.ledger.account;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long accountId)
    {
        super("Account "+accountId+" not found");
    }
}
