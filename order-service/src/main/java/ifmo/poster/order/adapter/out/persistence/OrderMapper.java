package ifmo.poster.order.adapter.out.persistence;

import ifmo.poster.order.domain.OrderLine;
import ifmo.poster.order.domain.CustomerOrder;
import ifmo.poster.order.domain.SoldTicket;
import ifmo.poster.order.adapter.out.persistence.Order;
import ifmo.poster.order.adapter.out.persistence.OrderItem;
import ifmo.poster.order.adapter.out.persistence.Ticket;
import java.util.List;

public final class OrderMapper {

    private OrderMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static CustomerOrder toResponse(Order order) {
        List<OrderLine> items = order.getItems().stream()
                .map(OrderMapper::toItemResponse)
                .toList();
        return new CustomerOrder(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getCreatedAt(),
                items
        );
    }

    public static OrderLine toItemResponse(OrderItem item) {
        List<SoldTicket> tickets = item.getTickets().stream()
                .map(OrderMapper::toSoldTicket)
                .toList();
        return new OrderLine(
                item.getId(),
                item.getEventId(),
                item.getTicketTypeId(),
                item.getQuantity(),
                item.getPrice(),
                item.getReservationId(),
                tickets
        );
    }

    public static SoldTicket toSoldTicket(Ticket ticket) {
        Long orderItemId = ticket.getOrderItem() == null ? null : ticket.getOrderItem().getId();
        return new SoldTicket(
                ticket.getId(),
                orderItemId,
                ticket.getEventId(),
                ticket.getTicketTypeId(),
                ticket.getStatus()
        );
    }
}
