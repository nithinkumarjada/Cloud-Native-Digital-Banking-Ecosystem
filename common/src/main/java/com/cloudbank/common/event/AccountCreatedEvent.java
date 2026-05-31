package com.cloudbank.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountCreatedEvent(UUID accountId, String customerId, BigDecimal openingBalance, Instant occurredAt) {
}
