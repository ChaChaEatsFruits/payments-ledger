package com.aadi.ledger.account;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable=false,precision=19,scale=2)
    private BigDecimal balance;

    protected Account(){

    }
    public Account(String ownerName,BigDecimal balance){
        this.ownerName=ownerName;
        this.balance=balance;
    }

    public Long getId(){ return id; }
    public String getOwnerName(){ return ownerName; }
    public BigDecimal getBalance(){ return balance; }

    public void debit(BigDecimal amount){
        if (balance.compareTo(amount)<0){
            throw new InsufficientFundsException(id,balance,amount);
        }
        else{
            balance=balance.subtract(amount);
        }
    }

    public void credit(BigDecimal amount){
        balance=balance.add(amount);
    }
}
