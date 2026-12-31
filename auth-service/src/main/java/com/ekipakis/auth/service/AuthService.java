package com.ekipakis.auth.service;

import com.ekipakis.auth.dto.AuthResponse;
import com.ekipakis.auth.dto.LoginRequest;
import com.ekipakis.auth.dto.RegisterRequest;
import com.ekipakis.auth.dto.RegisterResponse;
import com.ekipakis.auth.entity.Role;
import com.ekipakis.auth.entity.User;
import com.ekipakis.auth.exception.AuthenticationException;
import com.ekipakis.auth.exception.BusinessException;
import com.ekipakis.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public RegisterResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new BusinessException(
                    "Bu e-posta adresi zaten kullanılıyor."
            );
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .role(Role.UYE)
                .build();

        User savedUser =
                userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {

        User user =
                userRepository
                        .findByEmail(request.getEmail())
                        .orElseThrow(() ->
                                new AuthenticationException(
                                        "E-posta veya şifre hatalı."
                                )
                        );

        boolean passwordCorrect =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                );

        if (!passwordCorrect) {

            throw new AuthenticationException(
                    "E-posta veya şifre hatalı."
            );
        }

        String token =
                jwtService.generateToken(
                        user.getId(),
                        user.getEmail(),
                        user.getRole().name()
                );

        return new AuthResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}