package com.eventsphere.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eventsphere.dto.RegisterRequest;
import com.eventsphere.entity.User;
import com.eventsphere.entity.UserRole;
import com.eventsphere.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegisterRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                "Email is already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        user.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );

        user.setPhone(request.getPhone());

        // Public registration always creates a normal user.
        user.setRole(UserRole.USER);

        return repository.save(user);
    }
}