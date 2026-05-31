package com.cloudbank.account.service;

import com.cloudbank.account.domain.Account;
import com.cloudbank.account.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceTest {
    @Test
    void opensAccountAndPublishesEvent() {
        AccountRepository repository = mock(AccountRepository.class);
        KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
        when(repository.save(any(Account.class))).thenAnswer(invocation -> withId(invocation.getArgument(0)));

        AccountService service = new AccountService(repository, kafkaTemplate);
        Account account = service.openAccount("customer-1", BigDecimal.valueOf(1000));

        ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
        assertEquals("customer-1", account.getCustomerId());
        assertEquals(BigDecimal.valueOf(1000), account.getBalance());
        verify(kafkaTemplate).send(eq("banking.account.created"), any(), event.capture());
    }

    private Account withId(Account account) throws Exception {
        Field id = Account.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(account, UUID.randomUUID());
        return account;
    }
}
