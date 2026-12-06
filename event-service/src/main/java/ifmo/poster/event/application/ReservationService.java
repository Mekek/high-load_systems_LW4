package ifmo.poster.event.application;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.event.ReserveTicketsRequest;
import ifmo.poster.contracts.event.TicketReservationDto;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.event.config.EventProperties;
import ifmo.poster.event.domain.TicketReservation;
import ifmo.poster.event.domain.TicketReservationHold;
import ifmo.poster.event.domain.TicketType;
import ifmo.poster.event.application.port.in.ReservationUseCase;
import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.application.port.out.ReservationHoldRecords;
import ifmo.poster.event.application.port.out.ReservationRecords;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ReservationService implements ReservationUseCase {

    private final EventService eventService;
    private final TicketTypeService ticketTypeService;
    private final ReservationRecords reservationRepository;
    private final ReservationHoldRecords holdRepository;
    private final SeatRecords seatRepository;
    private final TransactionalOperator transactionalOperator;
    private final EventProperties eventProperties;

    @Override
    public Mono<TicketReservationDto> reserve(ReserveTicketsRequest request) {
        int minQuantity = eventProperties.reservation().minQuantity();
        int maxQuantity = eventProperties.reservation().maxQuantity();
        if (request.quantity() < minQuantity || request.quantity() > maxQuantity) {
            return Mono.error(new IllegalArgumentException(
                    "quantity должен быть от " + minQuantity + " до " + maxQuantity
            ));
        }
        
        Mono<TicketReservationDto> pipeline = eventService.requireEvent(request.eventId())
                .flatMap(event -> {
                    if (event.getStatus() != EventStatus.ACTIVE) {
                        return Mono.error(new ConflictException(
                                "Резерв доступен только для ACTIVE событий"
                        ));
                    }
                    return ticketTypeService.requireTicketType(request.ticketTypeId())
                            .flatMap(ticketType -> createReservation(event.getId(), ticketType, request.quantity()));
                });
                
        return transactionalOperator.transactional(pipeline);
    }

    @Override
    public Mono<Void> cancel(String reservationId) {
        Mono<Void> pipeline = reservationRepository.findByPublicId(reservationId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Резерв не найден: reservationId=" + reservationId
                )))
                .flatMap(reservation -> {
                    if ("CANCELLED".equals(reservation.getStatus())) {
                        return Mono.empty();
                    }
                    reservation.setStatus("CANCELLED");
                    return reservationRepository.save(reservation)
                            .thenMany(seatRepository.findByReservationId(reservationId))
                            .concatMap(seat -> {
                                seat.setReservationId(null);
                                return seatRepository.save(seat);
                            })
                            .then();
                });
        return transactionalOperator.transactional(pipeline);
    }

    private Mono<TicketReservationDto> createReservation(Long eventId, TicketType ticketType, int quantity) {
        String publicId = UUID.randomUUID().toString();
        TicketReservation reservation = new TicketReservation(
                publicId,
                eventId,
                ticketType.getId(),
                quantity,
                ticketType.getPrice()
        );
        return reservationRepository.save(reservation)
                .flatMap(saved -> bindAvailableSeats(saved, publicId, quantity)
                        .then(createHolds(saved.getId(), quantity))
                        .flatMap(holdIds -> Mono.just(new TicketReservationDto(
                                publicId,
                                eventId,
                                ticketType.getId(),
                                quantity,
                                ticketType.getPrice(),
                                holdIds
                        ))));
    }

    private Mono<Void> bindAvailableSeats(TicketReservation reservation, String publicId, int quantity) {
        return seatRepository.findAvailableForUpdate(reservation.getEventId(), reservation.getTicketTypeId(), quantity)
                .collectList()
                .flatMap(seats -> {
                    if (seats.size() < quantity) {
                        return Mono.error(new ConflictException(
                                "Недостаточно свободных мест: нужно=" + quantity
                                        + ", доступно=" + seats.size()
                        ));
                    }
                    return Flux.fromIterable(seats)
                            .concatMap(seat -> {
                                seat.setReservationId(publicId);
                                return seatRepository.save(seat);
                            })
                            .then();
                });
    }

    private Mono<List<Long>> createHolds(Long reservationId, int quantity) {
        return Flux.range(0, quantity)
                .concatMap(ignored -> {
                    TicketReservationHold hold = new TicketReservationHold(reservationId);
                    return holdRepository.save(hold);
                })
                .map(TicketReservationHold::getId)
                .collectList();
    }
}