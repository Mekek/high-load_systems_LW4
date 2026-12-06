package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.event.TicketReservationDto;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.order.domain.OrderDraft;
import ifmo.poster.order.domain.CustomerOrder;
import java.util.List;

public interface OrderStore {

    void clearAllData();

    CustomerOrder createPendingOrder(OrderDraft request, List<TicketReservationDto> reservations);

    CustomerOrder getById(Long id);

    PageResult<CustomerOrder> findAll(Long userId, int page, int size);

    CustomerOrder confirm(Long id);

    CustomerOrder markCancelled(Long id);

    List<String> reservationIdsForCancellation(Long orderId);
}
