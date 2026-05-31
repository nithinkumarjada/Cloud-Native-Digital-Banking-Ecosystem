package com.cloudbank.transaction.service;

import com.cloudbank.transaction.domain.BankTransaction;
import com.cloudbank.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransactionServiceTest {
    @Test
    void settlesTransferAndPublishesEvent() {
        TransactionRepository repository = mock(TransactionRepository.class);
        KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
        when(repository.save(any(BankTransaction.class))).thenAnswer(invocation -> withId(invocation.getArgument(0)));

        UUID from = UUID.randomUUID();
        UUID to = UUID.randomUUID();
        TransactionService service = new TransactionService(repository, kafkaTemplate);

        BankTransaction transaction = service.transfer(from, to, BigDecimal.valueOf(25));

        assertEquals(from, transaction.getFromAccountId());
        assertEquals(to, transaction.getToAccountId());
        verify(kafkaTemplate).send(any(), any(), any());
    }

    @Test
    void rejectsNegativeTransfer() {
        TransactionService service = new TransactionService(mock(TransactionRepository.class), mock(KafkaTemplate.class));

        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(UUID.randomUUID(), UUID.randomUUID(), BigDecimal.valueOf(-1)));
    }

    private BankTransaction withId(BankTransaction transaction) throws Exception {
        Field id = BankTransaction.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(transaction, UUID.randomUUID());
        return transaction;
    }
}
