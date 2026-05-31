package com.cloudbank.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MoneyTransferredEvent(UUID transactionId, UUID fromAccountId, UUID toAccountId, BigDecimal amount, Instant occurredAt) {
}
