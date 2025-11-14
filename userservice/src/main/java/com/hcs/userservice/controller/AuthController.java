package com.hcs.userservice.controller;

import com.hcs.userservice.dto.LoginRequestDto;
import com.hcs.userservice.dto.LoginResponseDto;
import com.hcs.userservice.dto.RefreshTokenRequestDto;
import com.hcs.userservice.dto.UserRegistrationDto;
import com.hcs.userservice.dto.UserResponseDto;
import com.hcs.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for authentication operations
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        log.info("Registration request received for username: {}", registrationDto.getUsername());

        UserResponseDto userResponse = userService.registerUser(registrationDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("data", userResponse);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Authenticate user and generate JWT tokens
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequestDto loginRequestDto) {
        log.info("Login request received for: {}", loginRequestDto.getUsernameOrEmail());

        LoginResponseDto loginResponse = userService.login(loginRequestDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("data", loginResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token using refresh token
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(
            @Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) {
        log.info("Token refresh request received");

        LoginResponseDto loginResponse = userService.refreshToken(refreshTokenRequestDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Token refreshed successfully");
        response.put("data", loginResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Logout user (client-side token removal)
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        log.info("Logout request received");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logout successful");

        return ResponseEntity.ok(response);
    }
}

