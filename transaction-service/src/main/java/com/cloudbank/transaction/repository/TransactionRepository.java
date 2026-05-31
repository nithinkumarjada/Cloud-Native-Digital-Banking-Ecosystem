package com.cloudbank.transaction.repository;

import com.cloudbank.transaction.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<BankTransaction, UUID> {
    List<BankTransaction> findByFromAccountIdOrToAccountId(UUID fromAccountId, UUID toAccountId);
}
