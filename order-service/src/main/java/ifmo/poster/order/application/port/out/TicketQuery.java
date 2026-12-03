package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.order.dto.TicketResponse;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface TicketQuery {

    Optional<OwnedTicket> findDetailedById(Long id);

    Page<TicketResponse> findAll(Long ownerId, Long eventId, TicketStatus status, int page, int size);
}
