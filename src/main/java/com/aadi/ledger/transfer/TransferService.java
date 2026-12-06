package com.aadi.ledger.transfer;

import com.aadi.ledger.account.Account;
import com.aadi.ledger.account.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {
    private final AccountService accountService;
    private final TransferRepository transferRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransferService(AccountService accountService,
                           TransferRepository transferRepository,
                           LedgerEntryRepository ledgerEntryRepository){
        this.accountService=accountService;
        this.transferRepository=transferRepository;
        this.ledgerEntryRepository=ledgerEntryRepository;
    }

    //atomicity
    @Transactional
    public Transfer transfer(Long fromAccountId, Long toAccountId, BigDecimal amount){
        if (fromAccountId.equals(toAccountId)){
            throw new SameAccountTransferException();
        }
        Account fromAccount=accountService.getAccount(fromAccountId);
        Account toAccount=accountService.getAccount(toAccountId);

        fromAccount.debit(amount);
        toAccount.credit(amount);
        Transfer transferEntry= transferRepository.save(new Transfer(fromAccountId,toAccountId,amount));

        LedgerEntry debit=new LedgerEntry(transferEntry.getId(), fromAccountId,amount.negate());
        LedgerEntry credit=new LedgerEntry(transferEntry.getId(),toAccountId,amount);
        ledgerEntryRepository.save(debit);
        ledgerEntryRepository.save(credit);
        return transferEntry;
    }
}
