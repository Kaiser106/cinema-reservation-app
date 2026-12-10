package com.cinema.application.features.reservation.commands.create;

import com.cinema.application.cqrs.CommandHandler;
import com.cinema.application.features.session.ports.SessionReadRepository;
import com.cinema.application.shared.exception.BusinessException;
import com.cinema.application.shared.exception.ErrorCodes;
import com.cinema.application.shared.ports.OutboxRepository;
import com.cinema.domain.reservation.model.Reservation;
import com.cinema.domain.reservation.model.ReservationSeat;
import com.cinema.domain.reservation.model.ReservationStatus;
import com.cinema.domain.reservation.repository.ReservationRepository;
import com.cinema.domain.reservation.repository.SeatAvailabilityRepository;
import com.cinema.domain.session.model.Session;
import com.cinema.domain.shared.vobj.Money;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;

@Component
public class CreateReservationCommandHandler implements CommandHandler<CreateReservationCommand, UUID> {
    private final SeatAvailabilityRepository seatAvailabilityRepository;
    private final SessionReadRepository sessionReadRepository;
    private final ReservationRepository reservationRepository;
    private final OutboxRepository outboxRepository;

    public CreateReservationCommandHandler(SeatAvailabilityRepository seatAvailabilityRepository, SessionReadRepository sessionReadRepository,
                                           ReservationRepository reservationRepository, OutboxRepository outboxRepository) {
        this.seatAvailabilityRepository = seatAvailabilityRepository;
        this.sessionReadRepository = sessionReadRepository;
        this.reservationRepository = reservationRepository;
        this.outboxRepository = outboxRepository;
    }

    @Override
    @Transactional
    public UUID handle(CreateReservationCommand command) {
        Session session = sessionReadRepository.findById(command.sessionId())
                .orElseThrow(() -> new BusinessException("SESSION_NOT_FOUND", "error.session.notFound"));

        // PRIMARY concurrency strategy: DB-level pessimistic locks.
        // Locking session + seat rows in transaction prevents double-booking across app instances.
        seatAvailabilityRepository.lockSessionAndSeats(command.sessionId(), command.seatIds());

        if (seatAvailabilityRepository.hasReservedSeat(command.sessionId(), command.seatIds())) {
            throw new BusinessException(ErrorCodes.RESERVATION_SEAT_ALREADY_RESERVED, "error.reservation.seatAlreadyReserved");
        }

        Instant createdAt = Instant.now();
        Instant expiresAt = createdAt.plusSeconds(15 * 60);
        Reservation reservation = Reservation.rehydrate(
                UUID.randomUUID(),
                command.userId(),
                command.sessionId(),
                createdAt,
                expiresAt,
                ReservationStatus.PENDING,
                Money.of(BigDecimal.ZERO),
                new ArrayList<>()
        );
        for (Long seatId : command.seatIds()) {
            reservation.addSeat(new ReservationSeat(UUID.randomUUID(), seatId, command.sessionId(), session.getPrice()));
        }

        Reservation saved = reservationRepository.save(reservation);

        // Transactional outbox write happens in SAME transaction as reservation write.
        outboxRepository.storeAll(saved.pullDomainEvents());
        return saved.id();
    }
}
