package com.auth.auth.config; 

import com.auth.auth.entity.Status;
import com.auth.auth.repo.UserRepository;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import java.io.IOException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Bean
    RSAPublicKey jwtPublicKey(@Value("${jwt.public-key}") Resource resource) throws IOException {
        try (var input = resource.getInputStream()) {
            return RsaKeyConverters.x509().convert(input);
        }
    }

    @Bean
    public JwtEncoder jwtEncoder(RSAPublicKey publicKey, @Value("${jwt.private-key}") Resource resource)
            throws IOException {
        RSAPrivateKey privateKey;
        try (var input = resource.getInputStream()) {
            privateKey = RsaKeyConverters.pkcs8().convert(input);
        }
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(
                new JWKSet(rsaKey)
            )
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(RSAPublicKey publicKey, UserRepository repository) {

        NimbusJwtDecoder decoder =
            NimbusJwtDecoder
                .withPublicKey(publicKey)
                .build();

        var baseValidator = JwtValidators.createDefaultWithIssuer("event-ticketing-auth");
        decoder.setJwtValidator(jwt -> {
            var result = baseValidator.validate(jwt);
            if (result.hasErrors()) {
                return result;
            }
            long userId;
            try {
                userId = Long.parseLong(jwt.getSubject());
            } catch (NumberFormatException invalidSubject) {
                return invalidAccountToken();
            }
            Object versionClaim = jwt.getClaims().getOrDefault("token_version", 0L);
            if (!(versionClaim instanceof Number version)) {
                return invalidAccountToken();
            }
            String role = jwt.getClaimAsString("role");
            return repository.findById(userId)
                .filter(user -> user.getStatus() == Status.ACTIVE
                    && user.getRole().name().equals(role) && user.getTokenVersion() == version.longValue())
                .map(user -> OAuth2TokenValidatorResult.success())
                .orElseGet(this::invalidAccountToken);
        });

        return decoder;
    }

    private OAuth2TokenValidatorResult invalidAccountToken() {
        return OAuth2TokenValidatorResult.failure(
            new OAuth2Error("invalid_token", "Account or role changed", null));
    }
}
