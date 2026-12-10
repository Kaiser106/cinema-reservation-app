package com.cinema.payment;

import com.cinema.application.features.payment.commands.process.ProcessPaymentCommand;
import com.cinema.application.features.payment.commands.process.ProcessPaymentCommandHandler;
import com.cinema.application.features.payment.ports.PaymentGatewayPort;
import com.cinema.application.features.reservation.commands.confirm.ConfirmReservationCommandHandler;
import com.cinema.application.shared.ports.OutboxRepository;
import com.cinema.domain.payment.model.Payment;
import com.cinema.domain.payment.repository.PaymentRepository;
import com.cinema.domain.reservation.model.Reservation;
import com.cinema.domain.reservation.model.ReservationSeat;
import com.cinema.domain.reservation.model.ReservationStatus;
import com.cinema.domain.reservation.repository.ReservationRepository;
import com.cinema.domain.shared.vobj.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentIdempotencyTest {
    @Mock ReservationRepository reservationRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock PaymentGatewayPort paymentGatewayPort;
    @Mock OutboxRepository outboxRepository;
    @Mock ConfirmReservationCommandHandler confirmReservationCommandHandler;

    ProcessPaymentCommandHandler handler;

    @BeforeEach
    void setup() {
        handler = new ProcessPaymentCommandHandler(reservationRepository, paymentRepository, paymentGatewayPort, outboxRepository, confirmReservationCommandHandler);
    }

    @Test
    void duplicateRequestsMustNotCreateDuplicatePayments() {
        UUID userId = UUID.randomUUID();
        UUID reservationId = UUID.randomUUID();
        UUID existingPaymentId = UUID.randomUUID();

        Reservation reservation = Reservation.rehydrate(
                reservationId,
                userId,
                UUID.randomUUID(),
                Instant.now(),
                Instant.now().plusSeconds(1000),
                ReservationStatus.PENDING,
                Money.of(BigDecimal.ZERO),
                List.of()
        );
        reservation.addSeat(new ReservationSeat(UUID.randomUUID(), 1L, reservation.getSessionId(), Money.of(new BigDecimal("50.00"))));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(paymentGatewayPort.pay(any(), any(), any(), any())).thenReturn(new PaymentGatewayPort.PaymentResult(true, "tx-1", null));

        Payment existing = new Payment(existingPaymentId, reservationId, Money.of(new BigDecimal("50.00")), "CARD", "k1");
        existing.markCompleted("tx-1");

        when(paymentRepository.findByIdempotencyKey("k1"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handle(new ProcessPaymentCommand(reservationId, userId, new BigDecimal("50.00"), "CARD", "k1"));
        handler.handle(new ProcessPaymentCommand(reservationId, userId, new BigDecimal("50.00"), "CARD", "k1"));

        verify(paymentRepository, times(1)).save(any());
        verify(paymentGatewayPort, times(1)).pay(any(), any(), any(), any());
    }
}
