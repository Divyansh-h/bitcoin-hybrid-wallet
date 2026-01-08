package com.arcane.auth.service;

import com.arcane.auth.dto.AuthResponse;
import com.arcane.auth.dto.LoginRequest;
import com.arcane.auth.dto.RegisterRequest;
import com.arcane.auth.model.User;
import com.arcane.auth.repository.UserRepository;
import com.arcane.common.dto.UserDto;
import com.arcane.common.event.UserRegisteredEvent;
import com.arcane.common.exception.BadRequestException;
import com.arcane.common.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.debug("Registering user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        String role = request.getRole() != null ? request.getRole() : "student";

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .role(role)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {}", user.getId());

        // Publish event to RabbitMQ
        try {
            UserRegisteredEvent event = UserRegisteredEvent.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();
            rabbitTemplate.convertAndSend("user.exchange", "user.registered", event);
            log.debug("Published USER_REGISTERED event for user: {}", user.getId());
        } catch (Exception e) {
            log.warn("Failed to publish user registered event", e);
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());

        return AuthResponse.builder()
                .message("User registered successfully")
                .token(token)
                .user(toUserDto(user))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.debug("Login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user: {}", request.getEmail());
            throw new BadRequestException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName(), user.getRole());
        log.info("User logged in successfully: {}", user.getId());

        return AuthResponse.builder()
                .message("Login successful")
                .token(token)
                .user(toUserDto(user))
                .build();
    }

    private UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .build();
    }
}
