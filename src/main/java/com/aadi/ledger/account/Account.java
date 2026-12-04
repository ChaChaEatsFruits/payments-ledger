package com.aadi.ledger.account;
import jakarta.persistence.*;

import java.math.BigDecimal;
import jakarta.persistence.*;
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
}
