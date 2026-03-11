package com.financialclearing.account.api.controller;

import com.financialclearing.account.api.dto.AccountResponse;
import com.financialclearing.account.api.dto.CreateAccountRequest;
import com.financialclearing.account.domain.model.Account;
import com.financialclearing.account.domain.port.inbound.CreateAccountUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;

    public AccountController(CreateAccountUseCase createAccountUseCase) {
        this.createAccountUseCase = createAccountUseCase;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        Account account = createAccountUseCase.createAccount(
                request.ownerId(),
                request.initialBalance(),
                request.currency()
        );
        AccountResponse response = new AccountResponse(
                account.getAccountId().value(),
                account.getOwnerId(),
                account.getAvailableBalance(),
                account.getReservedBalance(),
                account.getCurrency(),
                account.getStatus().name(),
                account.getCreatedAt()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
