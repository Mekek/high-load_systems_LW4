package ifmo.poster.order.adapter.out.persistence;

import ifmo.poster.contracts.enums.OrderStatus;
import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.contracts.event.TicketReservationDto;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.order.domain.OrderItemDraft;
import ifmo.poster.order.domain.OrderDraft;
import ifmo.poster.order.adapter.out.persistence.Order;
import ifmo.poster.order.adapter.out.persistence.OrderItem;
import ifmo.poster.order.adapter.out.persistence.Ticket;
import ifmo.poster.order.adapter.out.persistence.OrderMapper;
import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.application.port.out.OrderStore;
import ifmo.poster.order.domain.CustomerOrder;
import ifmo.poster.order.adapter.out.persistence.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Локальные JPA-операции заказа. Выделены отдельно, чтобы {@code @Transactional}
 * срабатывал через Spring proxy (не self-invocation из reactive-оркестратора).
 */
@Service
@RequiredArgsConstructor
public class OrderPersistenceService implements OrderStore {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void clearAllData() {
        entityManager.createNativeQuery(
                "TRUNCATE TABLE tickets, order_items, orders, outbox_events RESTART IDENTITY CASCADE"
        ).executeUpdate();
    }

    @Transactional
    public CustomerOrder createPendingOrder(OrderDraft request, List<TicketReservationDto> reservations) {
        if (request.items().size() != reservations.size()) {
            throw new IllegalStateException("Количество резервов не совпадает с позициями заказа");
        }

        Order order = new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> items = new ArrayList<>();
        for (int i = 0; i < request.items().size(); i++) {
            OrderItemDraft itemRequest = request.items().get(i);
            TicketReservationDto reservation = reservations.get(i);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setEventId(itemRequest.eventId());
            item.setTicketTypeId(itemRequest.ticketTypeId());
            item.setQuantity(itemRequest.quantity());
            item.setPrice(reservation.unitPrice());
            item.setReservationId(reservation.reservationId());

            List<Ticket> tickets = new ArrayList<>();
            for (int t = 0; t < itemRequest.quantity(); t++) {
                Ticket ticket = new Ticket();
                ticket.setOrderItem(item);
                ticket.setEventId(itemRequest.eventId());
                ticket.setTicketTypeId(itemRequest.ticketTypeId());
                ticket.setStatus(TicketStatus.RESERVED);
                tickets.add(ticket);
            }
            item.setTickets(tickets);
            items.add(item);
        }
        order.setItems(items);

        Order saved = orderRepository.save(order);
        CustomerOrder result = OrderMapper.toResponse(saved);
        orderEventPublisher.orderCreated(result);
        return result;
    }

    @Transactional(readOnly = true)
    public CustomerOrder getById(Long id) {
        return OrderMapper.toResponse(requireDetailed(id));
    }

    @Transactional(readOnly = true)
    public PageResult<CustomerOrder> findAll(Long userId, int page, int size) {
        Pagination.validate(page, size);
        PageRequest pageable = PageRequest.of(page, size);
        var orders = userId == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByUserId(userId, pageable);
        return new PageResult<>(
                orders.getContent().stream().map(OrderMapper::toResponse).toList(),
                orders.getTotalElements()
        );
    }

    @Transactional
    public CustomerOrder confirm(Long id) {
        Order order = requireDetailed(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ConflictException("Нельзя подтвердить отменённый заказ: id=" + id);
        }
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            return OrderMapper.toResponse(order);
        }
        order.setStatus(OrderStatus.CONFIRMED);
        order.getItems().forEach(item -> item.getTickets()
                .forEach(ticket -> ticket.setStatus(TicketStatus.SOLD)));
        CustomerOrder result = OrderMapper.toResponse(orderRepository.save(order));
        orderEventPublisher.orderStatusChanged(result);
        return result;
    }

    @Transactional
    public CustomerOrder markCancelled(Long id) {
        Order order = requireDetailed(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return OrderMapper.toResponse(order);
        }
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            throw new ConflictException("Подтверждённый заказ нельзя отменить: id=" + id);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.getItems().forEach(item -> item.getTickets()
                .forEach(ticket -> ticket.setStatus(TicketStatus.AVAILABLE)));
        CustomerOrder result = OrderMapper.toResponse(orderRepository.save(order));
        orderEventPublisher.orderStatusChanged(result);
        return result;
    }

    @Transactional(readOnly = true)
    public List<String> reservationIds(Long orderId) {
        return requireDetailed(orderId).getItems().stream()
                .map(OrderItem::getReservationId)
                .filter(id -> id != null && !id.isBlank())
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<String> reservationIdsForCancellation(Long orderId) {
    Order order = requireDetailed(orderId);
    if (order.getStatus() == OrderStatus.CANCELLED) {
        return List.of(); 
    }
    if (order.getStatus() == OrderStatus.CONFIRMED) {
        throw new ConflictException("Подтверждённый заказ нельзя отменить: id=" + orderId);
    }
    return order.getItems().stream()
            .map(OrderItem::getReservationId)
            .filter(id -> id != null && !id.isBlank())
            .toList();
}


    private Order requireDetailed(Long id) {
        return orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден: id=" + id));
    }
}
