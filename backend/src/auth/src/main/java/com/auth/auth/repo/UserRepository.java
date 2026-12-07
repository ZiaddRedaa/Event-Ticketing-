package com.auth.auth.repo;

import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    long countByRoleAndStatus(Role role, Status status);

    Page<User> findAllByRole(
            Role role,
            Pageable pageable
    );

    Page<User> findAllByStatus(
            Status status,
            Pageable pageable
    );

    Page<User> findAllByRoleAndStatus(
            Role role,
            Status status,
            Pageable pageable
    );
}