package com.ecommerce.usermanagement.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shared.dto.UserDto;
import com.ecommerce.shared.enums.UserRole;
import com.ecommerce.usermanagement.dto.AuthResponse;
import com.ecommerce.usermanagement.dto.LoginRequest;
import com.ecommerce.usermanagement.dto.RefreshTokenRequest;
import com.ecommerce.usermanagement.dto.RegisterRequest;
import com.ecommerce.usermanagement.entity.RefreshToken;
import com.ecommerce.usermanagement.entity.User;
import com.ecommerce.usermanagement.exception.AuthenticationException;
import com.ecommerce.usermanagement.exception.UserAlreadyExistsException;
import com.ecommerce.usermanagement.repository.UserRepository;
import com.ecommerce.usermanagement.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken: " + request.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered: " + request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .role(UserRole.CUSTOMER) // Default role for new registrations
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getUsername());

        // Generate tokens
        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return AuthResponse.of(accessToken, refreshToken.getToken(), jwtService.getJwtExpiration(), toUserDto(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword()));
        } catch (BadCredentialsException e) {
            throw new AuthenticationException("Invalid username/email or password");
        }

        // Find user
        User user = userRepository
                .findByUsernameOrEmail(request.getUsernameOrEmail(), request.getUsernameOrEmail())
                .orElseThrow(() -> new AuthenticationException("User not found"));

        // Update last login timestamp
        userRepository.updateLastLoginAt(user.getId());

        // Generate tokens
        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        log.info("User logged in: {}", user.getUsername());

        return AuthResponse.of(accessToken, refreshToken.getToken(), jwtService.getJwtExpiration(), toUserDto(user));
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken());
        refreshToken = refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();

        // Generate new access token
        String accessToken = jwtService.generateToken(user);

        log.debug("Token refreshed for user: {}", user.getUsername());

        return AuthResponse.of(
                accessToken, refreshToken.getToken(), jwtService.getJwtExpiration(), toUserDto(user));
    }

    @Transactional
    public void logout(User user) {
        refreshTokenService.deleteByUser(user);
        log.info("User logged out: {}", user.getUsername());
    }

    private UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
