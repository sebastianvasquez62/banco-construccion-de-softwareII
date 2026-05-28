package com.example.gestionbanco.adapters.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.Currency;
import com.example.gestionbanco.domain.ports.in.account.CreateBankAccountUseCase;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final CreateBankAccountUseCase createAccount;

    public AccountController(CreateBankAccountUseCase createAccount) {
        this.createAccount = createAccount;
    }

    @PostMapping("/open")
    public ResponseEntity<BankAccount> open(@RequestParam String holderId,
                                            @RequestParam AccountType accountType,
                                            @RequestParam Currency currency,
                                            @RequestParam Long operatorUserId) {
        BankAccount saved = createAccount.openAccount(holderId, accountType, currency, operatorUserId);
        return ResponseEntity.ok(saved);
    }
}
