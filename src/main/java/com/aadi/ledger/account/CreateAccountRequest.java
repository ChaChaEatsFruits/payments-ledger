package com.aadi.ledger.account;
import java.math.BigDecimal;
public record CreateAccountRequest(String ownerName,BigDecimal initialBalance) {

}
