package ifmo.poster.notification.config;

import ifmo.poster.security.JwtSupport;
import ifmo.poster.security.RemoteUserStatusValidator;
import ifmo.poster.security.SecurityErrorHandlers;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class SecurityConfig {
    @Bean
    RemoteUserStatusValidator userStatusValidator(
            ObjectProvider<WebClient.Builder> builderProvider,
            @Value("${security.internal.user-service-url:http://user-service:8081}") String userServiceUrl,
            @Value("${security.internal.token}") String internalToken,
            @Value("${security.internal.user-status-check-enabled:true}") boolean enabled
    ) {
        return new RemoteUserStatusValidator(
                builderProvider.getIfAvailable(WebClient::builder), userServiceUrl, internalToken, enabled
        );
    }

    @Bean
    SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            RemoteUserStatusValidator userStatusValidator
    ) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/actuator/health", "/v3/api-docs/**").permitAll()
                        .anyExchange().authenticated())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(SecurityErrorHandlers.authenticationEntryPoint())
                        .accessDeniedHandler(SecurityErrorHandlers.accessDeniedHandler()))
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.jwtAuthenticationConverter(
                        JwtSupport.authenticationConverter(userStatusValidator::validate))))
                .build();
    }

    @Bean
    ReactiveJwtDecoder jwtDecoder(
            @Value("${security.jwt.jwk-set-uri:}") String jwkSetUri,
            @Value("${security.jwt.public-key:}") String publicKeyPem
    ) {
        return JwtSupport.resourceServerDecoder(jwkSetUri, publicKeyPem);
    }
}
