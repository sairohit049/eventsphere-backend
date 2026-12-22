package com.eventsphere.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eventsphere.dto.AuthResponse;
import com.eventsphere.dto.LoginRequest;
import com.eventsphere.entity.User;
import com.eventsphere.repository.UserRepository;
import com.eventsphere.security.JwtService;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleIdTokenVerifier googleIdTokenVerifier;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            GoogleIdTokenVerifier googleIdTokenVerifier) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.googleIdTokenVerifier = googleIdTokenVerifier;
    }

    // Existing email/password login
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                    new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    // Google login
    public AuthResponse loginWithGoogle(String idToken) {

        try {
        	 
           

            GoogleIdToken verifiedToken =
                    googleIdTokenVerifier.verify(idToken);
            if (idToken == null || idToken.isBlank()) {
                throw new IllegalArgumentException(
                        "Google ID token is missing"
                );
            }
           
            if (verifiedToken == null) {
                throw new IllegalArgumentException(
                        "Invalid Google ID token");
            }

            GoogleIdToken.Payload payload = verifiedToken.getPayload();

            String email = payload.getEmail();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException(
                        "Google email is not verified");
            }

            String name = (String) payload.get("name");

            User user = userRepository.findByEmail(email)
                    .orElseGet(() -> {

                        User newUser = new User();

                        newUser.setName(name);
                        newUser.setEmail(email);

                        // Google users do not need a normal password.
                        newUser.setPasswordHash(
                                passwordEncoder.encode(
                                        UUID.randomUUID().toString()));

                        return userRepository.save(newUser);
                    });

            String token = jwtService.generateToken(user);

            return new AuthResponse(
                    token,
                    "Google login successful",
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name()
            );

        } catch (GeneralSecurityException | IOException e) {

            throw new IllegalArgumentException(
                    "Google token verification failed");
        }
    }
}