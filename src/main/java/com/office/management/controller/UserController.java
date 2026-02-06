package com.office.management.controller;

import com.office.management.dto.UserDTO;
import com.office.management.entity.Role;
import com.office.management.entity.UserStatus;
import com.office.management.security.CustomUserDetailsService;
import com.office.management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO.Response> createUser(@Valid @RequestBody UserDTO.Request request) {
        log.info("POST /api/users - Creating new user");
        UserDTO.Response response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO.Response> updateUser(@PathVariable UUID id, @Valid @RequestBody UserDTO.Update request) {
        log.info("PUT /api/users/{} - Updating user", id);
        UserDTO.Response response = userService.updateUser(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO.Response> updateUserStatus(@PathVariable UUID id,
            @Valid @RequestBody UserDTO.StatusUpdate request) {
        log.info("PATCH /api/users/{}/status - Updating status to {}", id, request.getStatus());
        UserDTO.Response response = userService.updateUserStatus(id, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> assignRole(@PathVariable UUID id, Role role) {
        log.info("PUT /api/users/{}/role - Assigning role {}", id, role);
        userService.assignRole(id, role);
        return ResponseEntity.ok(Map.of("message", "Role assigned successfully"));
    }

    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody UserDTO.PasswordChange request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        log.info("PUT /api/users/change-password - Changing password for {}", username);
        userService.changePassword(username, request);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO.Response> getUserById(@PathVariable UUID id) {
        log.info("GET /api/users/{} - Fetching user", id);
        UserDTO.Response response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO.Response> getUserByUsername(@PathVariable String username) {
        log.info("GET /api/users/username/{} - Fetching user", username);
        UserDTO.Response response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO.Response> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        log.info("GET /api/users/me - Fetching current user: {}", username);
        UserDTO.Response response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO.Response>> getAllUsers() {
        log.info("GET /api/users - Fetching all users");
        List<UserDTO.Response> response = userService.getAllUsers();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO.Response>> getUsersByRole(@PathVariable Role role) {
        log.info("GET /api/users/role/{} - Fetching users", role);
        List<UserDTO.Response> response = userService.getUsersByRole(role);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO.Response>> getUsersByStatus(@PathVariable UserStatus status) {
        log.info("GET /api/users/status/{} - Fetching users", status);
        List<UserDTO.Response> response = userService.getUsersByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getUserCount() {
        log.info("GET /api/users/count - Getting user count");
        long count = userService.getUserCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable UUID id) {
        log.info("DELETE /api/users/{} - Deleting user", id);
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }
}
