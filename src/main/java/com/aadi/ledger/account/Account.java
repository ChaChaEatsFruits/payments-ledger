package com.aadi.ledger.account;
import java.math.BigDecimal;
public class Account {
    private final Long id;
    private final String ownerName;
    private BigDecimal balance;

    public Account(Long id,String ownerName,BigDecimal balance){
        this.id=id;
        this.ownerName=ownerName;
        this.balance=balance;
    }

    public Long getId(){ return id; }
    public String getOwnerName(){ return ownerName; }
    public BigDecimal getBalance(){ return balance; }
}
