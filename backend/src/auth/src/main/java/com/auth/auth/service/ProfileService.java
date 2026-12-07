package com.auth.auth.service;

import com.auth.auth.dto.ProfileResponse;
import com.auth.auth.dto.UpdateProfileRequest;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;
import com.auth.auth.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class ProfileService {
    private final UserRepository repository;

    public ProfileService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(long id) {
        return ProfileResponse.from(requireActive(repository.findById(id)));
    }

    @Transactional
    public ProfileResponse updateProfile(long id, UpdateProfileRequest request) {
        if (request.name() == null && request.phone() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a name or phone");
        }
        User user = requireActive(repository.findById(id));
        if (request.name() != null) {
            String name = request.name().strip();
            if (name.length() < 3) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must contain at least 3 characters");
            }
            user.setName(name);
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        return ProfileResponse.from(user);
    }

    private User requireActive(Optional<User> user) {
        return user.filter(account -> account.getStatus() == Status.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is inactive"));
    }
}
