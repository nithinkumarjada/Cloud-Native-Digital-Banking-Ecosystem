package com.cloudbank.account.service;

import com.cloudbank.account.domain.Account;
import com.cloudbank.account.repository.AccountRepository;
import com.cloudbank.common.event.AccountCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AccountService(AccountRepository repository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Account openAccount(String customerId, BigDecimal openingBalance) {
        Account account = repository.save(new Account(customerId, generateIban(), openingBalance));
        kafkaTemplate.send("banking.account.created", account.getId().toString(),
                new AccountCreatedEvent(account.getId(), customerId, openingBalance, Instant.now()));
        return account;
    }

    public List<Account> listByCustomer(String customerId) {
        return repository.findByCustomerId(customerId);
    }

    private String generateIban() {
        return "US" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }
}
