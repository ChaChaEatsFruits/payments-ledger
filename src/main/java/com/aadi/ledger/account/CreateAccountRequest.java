package com.aadi.ledger.account;
import java.math.BigDecimal;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
public record CreateAccountRequest(
    @NotBlank String ownerName,
    @NotNull @PositiveOrZero @Digits(integer=17,fraction=2)
    BigDecimal initialBalance){
}
