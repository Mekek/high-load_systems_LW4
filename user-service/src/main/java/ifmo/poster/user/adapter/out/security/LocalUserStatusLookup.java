package ifmo.poster.user.adapter.out.security;

import ifmo.poster.contracts.user.UserDto;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocalUserStatusLookup {

    private final UserAccountRepository userAccountRepository;

    public UserDto findById(Long id) {
        return userAccountRepository.findById(id)
                .map(UserMapper::toContract)
                .orElse(null);
    }
}
