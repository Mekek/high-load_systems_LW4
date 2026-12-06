package ifmo.poster.order.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ifmo.poster.contracts.enums.OrderStatus;
import ifmo.poster.contracts.enums.Role;
import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.order.application.OrderService;
import ifmo.poster.order.application.port.out.EventCatalog;
import ifmo.poster.order.application.port.out.OrderStore;
import ifmo.poster.order.application.port.out.UserDirectory;
import ifmo.poster.order.domain.OrderItemDraft;
import ifmo.poster.order.domain.OrderDraft;
import ifmo.poster.order.domain.CustomerOrder;
import ifmo.poster.security.AuthenticatedUser;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ifmo.poster.contracts.exception.ForbiddenException;
import ifmo.poster.contracts.support.PageResult;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class OrderAuthorizationTest {

    @Mock
    UserDirectory userClientService;

    @Mock
    EventCatalog eventClientService;

    @Mock
    OrderStore persistenceService;

    OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userClientService, eventClientService, persistenceService,
                org.mockito.Mockito.mock(ifmo.poster.order.application.port.out.OrderEventPublisher.class));
    }

    @Test
    void ordinaryUserCannotCreateOrderForSomeoneElse() {
        var request = new OrderDraft(
                2L,
                List.of(new OrderItemDraft(10L, 20L, 1))
        );

        StepVerifier.create(orderService.create(request, user(1L)))
                .expectError(ForbiddenException.class)
                .verify();

        verifyNoInteractions(userClientService, eventClientService, persistenceService);
    }

    @Test
    void ordinaryUserListIsAlwaysLimitedToOwnOrders() {
        when(persistenceService.findAll(1L, 0, 20)).thenReturn(new PageResult<>(List.of(), 0));

        StepVerifier.create(orderService.findAll(999L, 0, 20, user(1L)))
                .expectNextCount(1)
                .verifyComplete();

        verify(persistenceService).findAll(1L, 0, 20);
    }

    @Test
    void ordinaryUserCannotReadSomeoneElsesOrder() {
        when(persistenceService.getById(10L)).thenReturn(new CustomerOrder(
                10L,
                2L,
                OrderStatus.PENDING,
                LocalDateTime.now(),
                List.of()
        ));

        StepVerifier.create(orderService.getById(10L, user(1L)))
                .expectError(ForbiddenException.class)
                .verify();
    }

    @Test
    void adminCanListAllOrders() {
        when(persistenceService.findAll(null, 0, 20)).thenReturn(new PageResult<>(List.of(), 0));
        AuthenticatedUser admin = new AuthenticatedUser(100L, "admin", Role.ADMIN);

        StepVerifier.create(orderService.findAll(null, 0, 20, admin))
                .expectNextCount(1)
                .verifyComplete();

        verify(persistenceService).findAll(null, 0, 20);
    }

    @Test
    void lockedOrDisabledUserCannotCreateOrder() {
        var request = new OrderDraft(
                1L,
                List.of(new OrderItemDraft(10L, 20L, 1))
        );
        when(userClientService.getById(1L)).thenReturn(
                Mono.just(new UserDto(1L, "user-1", "u@e.com", Role.USER, true, true))
        );

        StepVerifier.create(orderService.create(request, user(1L)))
                .expectError(ForbiddenException.class)
                .verify();

        verifyNoInteractions(eventClientService, persistenceService);
    }

    private AuthenticatedUser user(Long id) {
        return new AuthenticatedUser(id, "user-" + id, Role.USER);
    }
}
