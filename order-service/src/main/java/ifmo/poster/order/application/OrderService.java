package ifmo.poster.order.application;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.enums.OrderStatus;
import ifmo.poster.contracts.event.ReserveTicketsRequest;
import ifmo.poster.contracts.event.TicketReservationDto;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.order.domain.OrderItemDraft;
import ifmo.poster.order.domain.OrderDraft;
import ifmo.poster.order.domain.CustomerOrder;
import ifmo.poster.order.application.port.out.EventCatalog;
import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.application.port.out.OrderStore;
import ifmo.poster.order.application.port.out.UserDirectory;
import ifmo.poster.security.AuthenticatedUser;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.contracts.exception.ForbiddenException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final UserDirectory userClientService;
    private final EventCatalog eventClientService;
    private final OrderStore persistenceService;
    private final OrderEventPublisher orderEventPublisher;

    public Mono<CustomerOrder> create(OrderDraft request, AuthenticatedUser actor) {
        if (!actor.isAdmin() && !actor.owns(request.userId())) {
            return Mono.error(new ForbiddenException("Нельзя создать заказ для другого пользователя"));
        }
        return userClientService.getById(request.userId())
                .flatMap(user -> {
                    if (!user.isActive()) {
                        return Mono.error(new ForbiddenException(
                                "Учётная запись пользователя отключена или заблокирована"
                        ));
                    }
                    return reserveAll(request.items());
                })
                .flatMap(reservations -> blocking(() -> persistenceService.createPendingOrder(request, reservations))
                        .onErrorResume(error -> compensate(reservations).then(Mono.error(error))))
                .doOnNext(orderEventPublisher::orderCreated);
    }

    public Mono<List<CustomerOrder>> createBulk(
            List<OrderDraft> requests,
            AuthenticatedUser actor
    ) {
        return Flux.fromIterable(requests)
                .concatMap(request -> create(request, actor))
                .collectList();
    }

    public Mono<Void> clearAllData() {
        return Mono.<Void>fromRunnable(persistenceService::clearAllData)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CustomerOrder> getById(Long id, AuthenticatedUser actor) {
        return blocking(() -> persistenceService.getById(id))
                .map(response -> requireOwnerOrAdmin(response, actor));
    }

    public Mono<PageResult<CustomerOrder>> findAll(
            Long userId,
            int page,
            int size,
            AuthenticatedUser actor
    ) {
        Long effectiveUserId = actor.isAdmin() ? userId : actor.id();
        return blocking(() -> persistenceService.findAll(effectiveUserId, page, size));
    }

    public Mono<CustomerOrder> updateStatus(
            Long id,
            OrderStatus status,
            AuthenticatedUser actor
    ) {
        return getById(id, actor).flatMap(existing -> {
            if (status == OrderStatus.CONFIRMED) {
                if (!actor.isAdmin()) {
                    return Mono.error(new ForbiddenException(
                            "Подтверждать заказы может только admin"
                    ));
                }
                return blocking(() -> persistenceService.confirm(id))
                        .doOnNext(orderEventPublisher::orderStatusChanged);
            }
            if (status == OrderStatus.CANCELLED) {
                return cancel(existing, actor);
            }
            return Mono.error(new ConflictException(
                    "Поддерживаются только статусы CONFIRMED и CANCELLED"
            ));
        });
    }

    public Mono<CustomerOrder> cancel(CustomerOrder order, AuthenticatedUser actor) {
        if (!actor.isAdmin() && !actor.owns(order.userId())) {
            return Mono.error(new ForbiddenException(
                    "Нельзя отменить чужой заказ"
            ));
        }

        // isActive проверяет право покупателя оформить/вести заказ; admin может отменить и inactive.
        Mono<List<String>> reservationIds = actor.isAdmin()
                ? blocking(() -> persistenceService.reservationIdsForCancellation(order.id()))
                : userClientService.getById(order.userId()).flatMap(user -> {
                    if (!user.isActive()) {
                        return Mono.error(new ForbiddenException(
                                "Учётная запись пользователя отключена или заблокирована"
                        ));
                    }
                    return blocking(() -> persistenceService.reservationIdsForCancellation(order.id()));
                });

        return reservationIds
                .flatMapMany(Flux::fromIterable)
                .concatMap(reservationId -> eventClientService.cancelReservation(reservationId)
                        .onErrorResume(error -> {
                            log.warn(
                                    "Не удалось отменить резерв {}: {}",
                                    reservationId,
                                    error.toString()
                            );
                            return Mono.empty();
                        }))
                .then(blocking(() -> persistenceService.markCancelled(order.id())))
                .doOnNext(orderEventPublisher::orderStatusChanged);
    }

    private Mono<List<TicketReservationDto>> reserveAll(List<OrderItemDraft> items) {
        List<TicketReservationDto> reserved = new ArrayList<>();
        return Flux.fromIterable(items)
                .concatMap(item -> validateAndReserve(item)
                        .doOnNext(reserved::add)
                        .onErrorResume(error -> compensate(reserved).then(Mono.error(error))))
                .collectList();
    }

    private Mono<TicketReservationDto> validateAndReserve(OrderItemDraft item) {
        return eventClientService.getById(item.eventId())
                .flatMap(event -> {
                    if (event.status() != EventStatus.ACTIVE) {
                        return Mono.error(new ConflictException(
                                "Событие недоступно для заказа: id=" + item.eventId()
                        ));
                    }
                    return eventClientService.reserve(new ReserveTicketsRequest(
                            item.eventId(),
                            item.ticketTypeId(),
                            item.quantity()
                    ));
                });
    }

    private Mono<Void> compensate(List<TicketReservationDto> reservations) {
        return Flux.fromIterable(reservations)
                .concatMap(reservation -> eventClientService.cancelReservation(reservation.reservationId())
                        .onErrorResume(error -> {
                            log.warn(
                                    "Компенсация резерва {} не удалась: {}",
                                    reservation.reservationId(),
                                    error.toString()
                            );
                            return Mono.empty();
                        }))
                .then();
    }

    private <T> Mono<T> blocking(java.util.concurrent.Callable<T> action) {
        return Mono.fromCallable(action).subscribeOn(Schedulers.boundedElastic());
    }

    private CustomerOrder requireOwnerOrAdmin(CustomerOrder response, AuthenticatedUser actor) {
        if (!actor.isAdmin() && !actor.owns(response.userId())) {
            throw new ForbiddenException("Нельзя просматривать чужой заказ");
        }
        return response;
    }
}
