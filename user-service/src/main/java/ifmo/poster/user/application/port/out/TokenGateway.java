package ifmo.poster.user.application.port.out;

import ifmo.poster.user.application.IssuedTokens;
import ifmo.poster.user.domain.UserAccount;
import reactor.core.publisher.Mono;

public interface TokenGateway {

    IssuedTokens issue(UserAccount user);

    Mono<DecodedRefreshToken> decodeRefresh(String refreshToken);
}
