package com.cloudbank.transaction.api;

import com.cloudbank.common.dto.ApiResponse;
import com.cloudbank.transaction.domain.BankTransaction;
import com.cloudbank.transaction.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<BankTransaction>> transfer(@RequestBody TransferRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Transfer settled",
                service.transfer(request.fromAccountId(), request.toAccountId(), request.amount())));
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<ApiResponse<List<BankTransaction>>> ledger(@PathVariable UUID accountId) {
        return ResponseEntity.ok(ApiResponse.ok("Ledger retrieved", service.accountLedger(accountId)));
    }

    public record TransferRequest(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
    }
}
