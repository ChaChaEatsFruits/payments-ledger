package com.aadi.ledger.account;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {
    @Test
    void debitLessThanBalanceReducesIt(){
        Account account=new Account("Aadi",new BigDecimal("100.00"));

        account.debit(new BigDecimal("30.00"));

        assertThat(account.getBalance()).isEqualByComparingTo("70.00");
    }

    @Test
    void debitEqualToBalanceLeavesZero(){
        Account account=new Account("Aadi",new BigDecimal("100.00"));

        account.debit(new BigDecimal("100.00"));

        assertThat(account.getBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void debitMoreThanBalanceThrows(){
        Account account=new Account("Aadi",new BigDecimal("100.00"));
        assertThrows(InsufficientFundsException.class, ()->account.debit(new BigDecimal("200.00")));
    }
}
