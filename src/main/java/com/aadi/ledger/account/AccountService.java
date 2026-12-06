package com.aadi.ledger.account;

import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository=accountRepository;
    }

    public List<Account> listAccounts(){
        return accountRepository.findAll();
    }

    public Account createAccount(String ownerName, BigDecimal initialBalance){
        Account acc=new Account(ownerName,initialBalance);
        return accountRepository.save(acc);
    }

    public Account getAccount(Long id){
        return accountRepository.findById(id)
                .orElseThrow(()->new AccountNotFoundException(id));
    }

    public Account getAccountForUpdate(Long id){
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(()-> new AccountNotFoundException(id));
    }
}
