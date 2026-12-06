package com.aadi.ledger.transfer;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,length=100)
    private String idempotencyKey;

    @Column(nullable = false)
    private Long fromAccountId;

    @Column(nullable=false)
    private Long toAccountId;

    @Column(nullable = false,precision = 19,scale=2)
    private BigDecimal amount;

    @Column(nullable = false)
    private Instant createdAt;

    protected Transfer(){

    }

    public Transfer(String idempotencyKey,Long fromAccountId,Long toAccountId,BigDecimal amount){
        this.idempotencyKey=idempotencyKey;
        this.fromAccountId=fromAccountId;
        this.toAccountId=toAccountId;
        this.amount=amount;
        this.createdAt=Instant.now();
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
