package com.aadi.ledger.account;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.math.BigDecimal;
@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Long accountId,BigDecimal balance,BigDecimal requested){
        super("Account "+accountId+ " has "+balance+", cannot debit "+requested);
    }
}
