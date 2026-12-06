package com.aadi.ledger.transfer;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long transferId;

    @Column(nullable = false)
    private Long accountId;

    //negative = money left this account(debit), postive=money arrived (credit)
    @Column(nullable = false,precision = 19,scale=2)
    private BigDecimal amount;

    protected LedgerEntry(){}

    public LedgerEntry(Long transferId,Long accountId,BigDecimal amount){
        this.accountId=accountId;
        this.transferId=transferId;
        this.amount=amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Long getId() {
        return id;
    }

    public Long getTransferId() {
        return transferId;
    }

    public Long getAccountId() {
        return accountId;
    }
}
