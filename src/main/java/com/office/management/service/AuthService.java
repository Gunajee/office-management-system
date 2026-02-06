package com.office.management.service;

import com.office.management.dto.AuthDTO;
import com.office.management.dto.UserDTO;
import com.office.management.entity.Role;
import com.office.management.entity.User;
import com.office.management.entity.UserStatus;
import com.office.management.exception.DuplicateResourceException;
import com.office.management.exception.UnauthorizedException;
import com.office.management.mapper.UserMapper;
import com.office.management.repository.UserRepository;
import com.office.management.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Transactional
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Generate JWT token
            String token = jwtUtil.generateToken(authentication.getName());

            // Get user details
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new UnauthorizedException("User not found"));

            // Check if user is active
            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new UnauthorizedException("User account is disabled");
            }

            // Update last login
            userService.updateLastLogin(request.getUsername());

            UserDTO.Response userResponse = userMapper.toResponse(user);

            log.info("Login successful for user: {}", request.getUsername());

            return AuthDTO.LoginResponse.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(jwtUtil.getExpirationTime())
                    .user(userResponse)
                    .build();

        } catch (BadCredentialsException e) {
            log.error("Failed login attempt for user: {}", request.getUsername());
            throw new UnauthorizedException("Invalid username or password");
        } catch (AuthenticationException e) {
            log.error("Authentication failed for user: {}", request.getUsername(), e);
            throw new UnauthorizedException("Authentication failed: " + e.getMessage());
        }
    }

    @Transactional
    public UserDTO.Response register(AuthDTO.RegisterRequest request) {
        log.info("Registration attempt for user: {}", request.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(Role.EMPLOYEE) // Default role
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", request.getUsername());

        return userMapper.toResponse(savedUser);
    }
}
