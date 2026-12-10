package com.cinema.outbox;

import com.cinema.infrastructure.outbox.OutboxEventEntity;
import com.cinema.infrastructure.outbox.OutboxEventJpaRepository;
import com.cinema.infrastructure.outbox.OutboxEventProcessor;
import com.cinema.infrastructure.outbox.OutboxProcessorJob;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxProcessorTest {
    @Mock OutboxEventJpaRepository repo;
    @Mock OutboxEventProcessor processor;
    @Mock org.springframework.transaction.PlatformTransactionManager txManager;
    OutboxProcessorJob job;

    @org.junit.jupiter.api.BeforeEach
    void init() {
        job = new OutboxProcessorJob(repo, processor, txManager);
    }

    @Test
    void shouldMarkProcessed() {
        OutboxEventEntity e = new OutboxEventEntity();
        e.setId(UUID.randomUUID());
        e.setStatus("PENDING");
        e.setPayload("{}");
        e.setEventType("ReservationConfirmedEvent");
        e.setCreatedAt(Instant.now());
        e.setRetryCount(0);

        when(repo.claimBatch(20)).thenReturn(List.of(e));
        when(repo.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById(e.getId())).thenReturn(java.util.Optional.of(e));

        job.processOutbox();
        verify(processor, times(1)).process(any());
        verify(repo, atLeastOnce()).save(any());
    }
}
