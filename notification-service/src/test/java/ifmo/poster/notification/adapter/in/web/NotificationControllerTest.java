package ifmo.poster.notification.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

class NotificationControllerTest {

    private final NotificationUseCase useCase = mock(NotificationUseCase.class);
    private final NotificationController controller = new NotificationController(useCase);
    private final Notification notification = new Notification(
            3L, UUID.randomUUID(), 7L, "Title", "Message", false, Instant.now());

    @Test
    void getsAndMarksNotificationAsRead() {
        when(useCase.get(3L, 7L, false)).thenReturn(notification);
        when(useCase.markRead(3L, 7L, false)).thenReturn(notification.markRead());

        NotificationResponse found = controller.get(3L, jwt(7L, "USER")).block();
        NotificationResponse marked = controller.markRead(3L, jwt(7L, "USER")).block();

        assertThat(found).isEqualTo(NotificationResponse.from(notification));
        assertThat(marked.read()).isTrue();
    }

    @Test
    void returnsPageAndTotalCountForAdmin() {
        MockServerHttpResponse response = new MockServerHttpResponse();
        when(useCase.count(1L, true, 7L)).thenReturn(1L);
        when(useCase.findAll(1L, true, 7L, 0, 20)).thenReturn(List.of(notification));

        List<NotificationResponse> result = controller
                .findAll(7L, 0, 20, response, jwt(1L, "ADMIN")).block();

        assertThat(result).containsExactly(NotificationResponse.from(notification));
        assertThat(response.getHeaders().getFirst(Pagination.TOTAL_COUNT_HEADER)).isEqualTo("1");
        verify(useCase).findAll(1L, true, 7L, 0, 20);
    }

    @Test
    void exceptionHandlerCreatesExpectedProblemDetails() {
        NotificationExceptionHandler handler = new NotificationExceptionHandler();

        assertThat(handler.notFound(new ResourceNotFoundException("missing")).getStatus()).isEqualTo(404);
        assertThat(handler.forbidden(new AccessDeniedException("denied")).getStatus()).isEqualTo(403);
        assertThat(handler.badRequest(new IllegalArgumentException("bad")).getStatus()).isEqualTo(400);
    }

    private static Jwt jwt(long userId, String role) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("test-user")
                .claim("userId", userId)
                .claim("role", role)
                .claim("type", "access")
                .build();
    }
}
