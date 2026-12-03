package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.event.TicketReservationDto;
import ifmo.poster.order.dto.CreateOrderRequest;
import ifmo.poster.order.dto.OrderResponse;
import java.util.List;
import org.springframework.data.domain.Page;

public interface OrderStore {

    void clearAllData();

    OrderResponse createPendingOrder(CreateOrderRequest request, List<TicketReservationDto> reservations);

    OrderResponse getById(Long id);

    Page<OrderResponse> findAll(Long userId, int page, int size);

    OrderResponse confirm(Long id);

    OrderResponse markCancelled(Long id);

    List<String> reservationIdsForCancellation(Long orderId);
}
