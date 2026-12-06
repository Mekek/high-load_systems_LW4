package ifmo.poster.order.adapter.out.client;

import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.order.application.port.out.UserDirectory;
import ifmo.poster.order.adapter.out.client.ClientFallbackSupport;
import ifmo.poster.order.adapter.out.client.UserClient;
import ifmo.poster.order.config.ClientsProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class UserClientService implements UserDirectory {

    private final UserClient userClient;
    private final ClientsProperties clientsProperties;

    @Retry(name = "userService")
    @CircuitBreaker(name = "userService", fallbackMethod = "getByIdFallback")
    public Mono<UserDto> getById(Long userId) {
        return Mono.fromCallable(() -> userClient.getById(userId))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserDto> getByIdFallback(Long userId, Throwable cause) {
        return ClientFallbackSupport.unavailableOrPropagate(
                clientsProperties.userService().serviceId(),
                "userId=" + userId,
                cause
        );
    }
}
