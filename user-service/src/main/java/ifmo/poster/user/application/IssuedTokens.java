package ifmo.poster.user.application;

public record IssuedTokens(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
}
