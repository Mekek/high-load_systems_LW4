package ifmo.poster.order.adapter.out.persistence;

import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.order.application.port.out.OwnedTicket;
import ifmo.poster.order.application.port.out.TicketQuery;
import ifmo.poster.order.dto.TicketResponse;
import ifmo.poster.order.entity.Ticket;
import ifmo.poster.order.mapper.OrderMapper;
import ifmo.poster.order.repository.TicketRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JpaTicketQuery implements TicketQuery {

    private final TicketRepository ticketRepository;

    @Override
    public Optional<OwnedTicket> findDetailedById(Long id) {
        return ticketRepository.findDetailedById(id).map(ticket -> new OwnedTicket(
                OrderMapper.toTicketResponse(ticket),
                ownerId(ticket)
        ));
    }

    @Override
    public Page<TicketResponse> findAll(Long ownerId, Long eventId, TicketStatus status, int page, int size) {
        Pagination.validate(page, size);
        PageRequest pageable = PageRequest.of(page, size);
        Page<Ticket> tickets = ownerId == null
                ? findForAdmin(eventId, status, pageable)
                : findForOwner(ownerId, eventId, status, pageable);
        return tickets.map(OrderMapper::toTicketResponse);
    }

    private Page<Ticket> findForAdmin(Long eventId, TicketStatus status, PageRequest pageable) {
        if (eventId != null && status != null) {
            return ticketRepository.findByEventIdAndStatus(eventId, status, pageable);
        }
        if (eventId != null) {
            return ticketRepository.findByEventId(eventId, pageable);
        }
        if (status != null) {
            return ticketRepository.findByStatus(status, pageable);
        }
        return ticketRepository.findAll(pageable);
    }

    private Page<Ticket> findForOwner(Long userId, Long eventId, TicketStatus status, PageRequest pageable) {
        if (eventId != null && status != null) {
            return ticketRepository.findByOrderUserIdAndEventIdAndStatus(userId, eventId, status, pageable);
        }
        if (eventId != null) {
            return ticketRepository.findByOrderUserIdAndEventId(userId, eventId, pageable);
        }
        if (status != null) {
            return ticketRepository.findByOrderUserIdAndStatus(userId, status, pageable);
        }
        return ticketRepository.findByOrderUserId(userId, pageable);
    }

    private Long ownerId(Ticket ticket) {
        if (ticket.getOrderItem() == null || ticket.getOrderItem().getOrder() == null) {
            return null;
        }
        return ticket.getOrderItem().getOrder().getUserId();
    }
}
