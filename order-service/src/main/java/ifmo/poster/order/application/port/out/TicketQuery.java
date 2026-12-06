package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.order.domain.SoldTicket;
import java.util.Optional;

public interface TicketQuery {

    Optional<OwnedTicket> findDetailedById(Long id);

    PageResult<SoldTicket> findAll(Long ownerId, Long eventId, TicketStatus status, int page, int size);
}
