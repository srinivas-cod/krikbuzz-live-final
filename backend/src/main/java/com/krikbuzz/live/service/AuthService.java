package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.AuthDtos.*;
import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.UserRepository;
import com.krikbuzz.live.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        User user = new User(
                UUID.randomUUID().toString(),
                request.name().trim(),
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                Role.FAN,
                Instant.now()
        );
        userRepository.save(user);
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, new UserInfo(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name()));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, new UserInfo(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name()));
    }
}
