package com.booking.booking.config;

import java.io.IOException;
import java.security.interfaces.RSAPublicKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class JwtConfig {
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.public-key}") Resource resource) throws IOException {
        RSAPublicKey publicKey;
        try (var input = resource.getInputStream()) {
            publicKey = RsaKeyConverters.x509().convert(input);
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer("event-ticketing-auth"),
            this::validateUserToken
        ));
        return decoder;
    }

    private OAuth2TokenValidatorResult validateUserToken(Jwt jwt) {
        try {
            if (jwt.getExpiresAt() != null && Long.parseLong(jwt.getSubject()) > 0) {
                return OAuth2TokenValidatorResult.success();
            }
        } catch (NumberFormatException ignored) {
            // User IDs issued by Auth are numeric.
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error(
            "invalid_token", "Token must contain a valid user ID and expiration", null
        ));
    }
}
