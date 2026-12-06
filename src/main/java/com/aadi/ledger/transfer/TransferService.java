package com.aadi.ledger.transfer;

import com.aadi.ledger.account.Account;
import com.aadi.ledger.account.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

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
    public Transfer transfer(String idempotencyKey,Long fromAccountId, Long toAccountId, BigDecimal amount){
        Optional<Transfer> existing=transferRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()){
            Transfer prev=existing.get();
            if (prev.getFromAccountId().equals(fromAccountId) && prev.getToAccountId().equals(toAccountId)
                    && prev.getAmount().compareTo(amount)==0){
                return prev;
            }
            else {
                throw new IdempotencyKeyReusedException(idempotencyKey);
            }
        }


        if (fromAccountId.equals(toAccountId)){
            throw new SameAccountTransferException();
        }
        Account fromAccount;
        Account toAccount;
        if (fromAccountId<toAccountId){
            fromAccount=accountService.getAccountForUpdate(fromAccountId);
            toAccount=accountService.getAccountForUpdate(toAccountId);
        }
        else {
            toAccount=accountService.getAccountForUpdate(toAccountId);
            fromAccount=accountService.getAccountForUpdate(fromAccountId);
        }


        fromAccount.debit(amount);
        toAccount.credit(amount);
        Transfer transferEntry= transferRepository.save(new Transfer(idempotencyKey,fromAccountId,toAccountId,amount));

        LedgerEntry debit=new LedgerEntry(transferEntry.getId(), fromAccountId,amount.negate());
        LedgerEntry credit=new LedgerEntry(transferEntry.getId(),toAccountId,amount);
        ledgerEntryRepository.save(debit);
        ledgerEntryRepository.save(credit);
        return transferEntry;
    }
}
