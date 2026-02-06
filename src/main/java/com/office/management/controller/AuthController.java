package com.office.management.controller;

import com.office.management.dto.AuthDTO;
import com.office.management.dto.UserDTO;
import com.office.management.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthDTO.LoginResponse> login(@Valid @RequestBody AuthDTO.LoginRequest request) {
        log.info("POST /api/auth/login - Login attempt for: {}", request.getUsername());
        AuthDTO.LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO.Response> register(@Valid @RequestBody AuthDTO.RegisterRequest request) {
        log.info("POST /api/auth/register - Registration attempt for: {}", request.getUsername());
        UserDTO.Response response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
