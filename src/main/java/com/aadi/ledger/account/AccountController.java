package com.aadi.ledger.account;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

import java.util.List;

//handles http requests and methods returns are turned into JSON
@RestController
@RequestMapping("/accounts")


public class AccountController {
    @GetMapping("")
    public List<Account> getAccounts(){
        return List.of(new Account(42L,"Aadi",new BigDecimal("1000.00")),
                new Account(43L,"Abhi",new BigDecimal("1000.00")));
    }


    @GetMapping("/{id}")
    public Account getAccount(@PathVariable Long id){
        return new Account(id,"Aadi",new BigDecimal("1000.00"));
    }
}
