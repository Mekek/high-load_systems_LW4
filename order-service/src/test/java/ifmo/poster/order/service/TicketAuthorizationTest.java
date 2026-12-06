package ifmo.poster.order.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.contracts.enums.Role;
import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.order.application.TicketService;
import ifmo.poster.order.application.port.out.OwnedTicket;
import ifmo.poster.order.application.port.out.TicketQuery;
import ifmo.poster.order.domain.SoldTicket;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ifmo.poster.contracts.exception.ForbiddenException;
import ifmo.poster.contracts.support.PageResult;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class TicketAuthorizationTest {

    @Mock
    TicketQuery ticketQuery;

    TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(ticketQuery);
    }

    @Test
    void ordinaryUserCannotReadSomeoneElsesTicket() {
        when(ticketQuery.findDetailedById(5L)).thenReturn(Optional.of(ownedBy(2L)));

        StepVerifier.create(ticketService.getById(5L, user(1L)))
                .expectError(ForbiddenException.class)
                .verify();
    }

    @Test
    void ordinaryUserListsOnlyOwnTickets() {
        when(ticketQuery.findAll(1L, null, null, 0, 10))
                .thenReturn(new PageResult<>(List.of(ticketResponse()), 1));

        StepVerifier.create(ticketService.findAll(null, null, 0, 10, user(1L)))
                .expectNextMatches(page -> page.totalElements() == 1)
                .verifyComplete();

        verify(ticketQuery).findAll(1L, null, null, 0, 10);
    }

    @Test
    void adminCanListAllTickets() {
        when(ticketQuery.findAll(null, null, null, 0, 10))
                .thenReturn(new PageResult<>(List.of(ticketResponse(), ticketResponse()), 2));

        StepVerifier.create(ticketService.findAll(
                        null,
                        null,
                        0,
                        10,
                        new AuthenticatedUser(99L, "boss", Role.ADMIN)
                ))
                .expectNextMatches(page -> page.totalElements() == 2)
                .verifyComplete();

        verify(ticketQuery).findAll(null, null, null, 0, 10);
    }

    private AuthenticatedUser user(Long id) {
        return new AuthenticatedUser(id, "user-" + id, Role.USER);
    }

    private OwnedTicket ownedBy(Long userId) {
        return new OwnedTicket(ticketResponse(), userId);
    }

    private SoldTicket ticketResponse() {
        return new SoldTicket(5L, 1L, 10L, 1L, TicketStatus.SOLD);
    }
}
