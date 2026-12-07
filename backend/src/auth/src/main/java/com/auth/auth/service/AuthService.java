package com.auth.auth.service;

import com.auth.auth.dto.*;
import com.auth.auth.entity.*;
import com.auth.auth.repo.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder,
         AuthenticationManager authManager, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    public void registerClient(RegisterRequest request) {

        register(
            request,
            Role.CLIENT,
            Status.ACTIVE
        );
    }

    public void registerOrganizer(RegisterRequest request) {

        register(
            request,
            Role.ORGANIZER,
            Status.PENDING
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public User registerAdmin(RegisterRequest request) {
        return register(request, Role.ADMIN, Status.ACTIVE);
    }

    private User register(RegisterRequest request, Role role, Status status) {

        String email = request.email()
            .trim().toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already exists"
            );
        }

        User user = new User();

        user.setName(request.name());
        user.setEmail(email);
        user.setPhone(request.phone());

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
        }
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setStatus(status);
        try {
            return repository.saveAndFlush(user);
        } catch (DataIntegrityViolationException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql
                        && (sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", failure);
                }
            }
            throw failure;
        }
    }

    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException | AccountStatusException failure) {
            throw invalidCredentials();
        }

        User user = repository.findByEmail(email)
            .orElseThrow(this::invalidCredentials);

        if (user.getStatus() != Status.ACTIVE) {
            throw invalidCredentials();
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
            token,
          "Bearer",  
            900
        );
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials or inactive account");
    }
}
