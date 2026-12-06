package com.aadi.ledger.account;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import java.util.List;

//handles http requests and methods returns are turned into JSON
@RestController
@RequestMapping("/accounts")


public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService=accountService;
    }

    @GetMapping
    public List<Account> getAccounts(){
        return accountService.listAccounts();
    }

    @GetMapping("/{id}")
    public Account getAccount(@PathVariable Long id){
        return accountService.getAccount(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account createAccount(@Valid @RequestBody CreateAccountRequest request){

        return accountService.createAccount(request.ownerName(), request.initialBalance());
    }
}
