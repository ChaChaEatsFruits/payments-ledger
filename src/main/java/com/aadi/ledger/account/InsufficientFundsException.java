package com.aadi.ledger.account;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Long accountId,BigDecimal balance,BigDecimal requested){
        super("Account "+accountId+ " has "+balance+", cannot debit "+requested);
    }
}
