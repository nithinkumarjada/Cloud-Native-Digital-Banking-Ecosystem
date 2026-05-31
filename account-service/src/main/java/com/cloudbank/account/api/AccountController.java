package com.cloudbank.account.api;

import com.cloudbank.account.domain.Account;
import com.cloudbank.account.service.AccountService;
import com.cloudbank.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Account>> open(@RequestBody OpenAccountRequest request, Authentication authentication) {
        String customerId = request.customerId() == null ? authentication.getName() : request.customerId();
        return ResponseEntity.ok(ApiResponse.ok("Account opened", service.openAccount(customerId, request.openingBalance())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Account>>> list(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Accounts retrieved", service.listByCustomer(authentication.getName())));
    }

    public record OpenAccountRequest(String customerId, BigDecimal openingBalance) {
    }
}
