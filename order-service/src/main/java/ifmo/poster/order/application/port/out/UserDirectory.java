package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.user.UserDto;
import reactor.core.publisher.Mono;

public interface UserDirectory {

    Mono<UserDto> getById(Long userId);
}
