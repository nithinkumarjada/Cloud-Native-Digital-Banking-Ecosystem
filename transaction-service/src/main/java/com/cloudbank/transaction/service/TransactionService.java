package com.cloudbank.transaction.service;

import com.cloudbank.common.event.AccountCreatedEvent;
import com.cloudbank.common.event.MoneyTransferredEvent;
import com.cloudbank.transaction.domain.BankTransaction;
import com.cloudbank.transaction.repository.TransactionRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionService(TransactionRepository repository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public BankTransaction transfer(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        BankTransaction transaction = repository.save(new BankTransaction(fromAccountId, toAccountId, amount));
        kafkaTemplate.send("banking.money.transferred", transaction.getId().toString(),
                new MoneyTransferredEvent(transaction.getId(), fromAccountId, toAccountId, amount, Instant.now()));
        return transaction;
    }

    public List<BankTransaction> accountLedger(UUID accountId) {
        return repository.findByFromAccountIdOrToAccountId(accountId, accountId);
    }

    @KafkaListener(topics = "banking.account.created", groupId = "transaction-service")
    public void onAccountCreated(AccountCreatedEvent event) {
        // Hook for welcome credits, fraud profile warm-up, or ledger initialization.
    }
}
