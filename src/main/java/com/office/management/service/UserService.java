package com.office.management.service;

import com.office.management.dto.UserDTO;
import com.office.management.entity.Employee;
import com.office.management.entity.Role;
import com.office.management.entity.User;
import com.office.management.entity.UserStatus;
import com.office.management.exception.DuplicateResourceException;
import com.office.management.exception.InvalidRequestException;
import com.office.management.exception.ResourceNotFoundException;
import com.office.management.exception.UnauthorizedException;
import com.office.management.mapper.UserMapper;
import com.office.management.repository.EmployeeRepository;
import com.office.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDTO.Response createUser(UserDTO.Request request) {
        log.info("Creating new user with username: {}", request.getUsername());

        // Validate unique constraints
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        // Create user entity
        User user = userMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        // Link to employee if provided
        if (request.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee", "id", request.getEmployeeId()));

            // Check if employee already has a user account
            userRepository.findByEmployeeId(request.getEmployeeId())
                    .ifPresent(existingUser -> {
                        throw new DuplicateResourceException(
                            "User account already exists for employee: " + request.getEmployeeId());
                    });

            user.setEmployee(employee);
        }

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getUserId());

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserDTO.Response updateUser(UUID userId, UserDTO.Update request) {
        log.info("Updating user with ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate email uniqueness if changed
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("User", "email", request.getEmail());
            }
        }

        // Update fields
        userMapper.updateEntityFromDto(request, user);

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", userId);

        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    public UserDTO.Response updateUserStatus(UUID userId, UserStatus status) {
        log.info("Updating user status: {} to {}", userId, status);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setStatus(status);
        User updatedUser = userRepository.save(user);

        log.info("User status updated successfully: {}", userId);
        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    public void changePassword(String username, UserDTO.PasswordChange request) {
        log.info("Changing password for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        // Validate new password is different
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new InvalidRequestException("New password must be different from current password");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", username);
    }

    @Transactional
    public void assignRole(UUID userId, Role role) {
        log.info("Assigning role {} to user {}", role, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setRole(role);
        userRepository.save(user);

        log.info("Role assigned successfully");
    }

    @Transactional
    public void updateLastLogin(String username) {
        log.debug("Updating last login for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserDTO.Response getUserById(UUID userId) {
        log.debug("Fetching user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserDTO.Response getUserByUsername(String username) {
        log.debug("Fetching user by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserDTO.Response> getAllUsers() {
        log.debug("Fetching all users");

        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserDTO.Response> getUsersByRole(Role role) {
        log.debug("Fetching users by role: {}", role);

        return userRepository.findByRole(role).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserDTO.Response> getUsersByStatus(UserStatus status) {
        log.debug("Fetching users by status: {}", status);

        return userRepository.findByStatus(status).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long getUserCount() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long getUserCountByRole(Role role) {
        return userRepository.countByRole(role);
    }

    @Transactional
    public void deleteUser(UUID userId) {
        log.info("Deleting user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        userRepository.delete(user);
        log.info("User deleted successfully: {}", userId);
    }
}
