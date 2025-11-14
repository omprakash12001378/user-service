package com.hcs.userservice.controller;

import com.hcs.userservice.dto.LoginRequestDto;
import com.hcs.userservice.dto.LoginResponseDto;
import com.hcs.userservice.dto.PasswordChangeDto;
import com.hcs.userservice.dto.UserRegistrationDto;
import com.hcs.userservice.dto.UserResponseDto;
import com.hcs.userservice.dto.UserUpdateDto;
import com.hcs.userservice.kafka.NotificationProducer;
import com.hcs.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Public Authentication Controller - Root level endpoints
 * Provides endpoints at root level for easier access through gateway
 * Handles all user-related operations
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class PublicAuthController {

    private final UserService userService;
    private final NotificationProducer notificationProducer;

    /**
     * Register a new user - Root level endpoint
     * Accessible at: /api/users/register (via gateway) or direct service
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        log.info("Public registration endpoint - username: {}", registrationDto.getUsername());

        UserResponseDto userResponse = userService.registerUser(registrationDto);

        // Send notification event
        try {
            Map<String, Object> notificationEvent = new HashMap<>();
            notificationEvent.put("userId", userResponse.getId());
            notificationEvent.put("type", "USER_REGISTRATION");
            notificationEvent.put("channel", "BOTH");
            notificationEvent.put("subject", "Welcome to Healthcare Management System");
            notificationEvent.put("message", "Your account has been successfully created!");
            notificationEvent.put("recipientEmail", userResponse.getEmail());
            notificationEvent.put("recipientName", userResponse.getFirstName() + " " + userResponse.getLastName());
            notificationEvent.put("templateData", Map.of(
                "username", userResponse.getUsername(),
                "email", userResponse.getEmail()
            ));

            notificationProducer.sendNotification("user-registration", notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send registration notification", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("data", userResponse);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Authenticate user and generate JWT tokens - Root level endpoint
     * Accessible at: /api/users/login (via gateway) or direct service
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequestDto loginRequestDto) {
        log.info("Public login endpoint - user: {}", loginRequestDto.getUsernameOrEmail());

        LoginResponseDto loginResponse = userService.login(loginRequestDto);

        // Send login alert notification
        try {
            Map<String, Object> notificationEvent = new HashMap<>();
            notificationEvent.put("userId", loginResponse.getUserId());
            notificationEvent.put("type", "LOGIN_ALERT");
            notificationEvent.put("channel", "IN_APP");
            notificationEvent.put("subject", "New Login Detected");
            notificationEvent.put("message", "A new login was detected on your account.");
            notificationEvent.put("recipientEmail", loginResponse.getEmail());
            notificationEvent.put("recipientName", loginResponse.getFirstName() + " " + loginResponse.getLastName());
            notificationEvent.put("templateData", Map.of(
                "loginTime", java.time.LocalDateTime.now().toString(),
                "ipAddress", "Unknown",
                "device", "Web Browser"
            ));

            notificationProducer.sendNotification("login-events", notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send login notification", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("data", loginResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get current authenticated user - Root level endpoint
     * Accessible at: /api/users/me (via gateway) or direct service
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        log.info("Get current user - root endpoint");

        UserResponseDto userResponse = userService.getCurrentUser();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all users - Root level endpoint
     * Accessible at: /api/users (via gateway) or direct service
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        log.info("Get all users - root endpoint");

        List<UserResponseDto> users = userService.getAllUsers();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("count", users.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID - Root level endpoint
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable UUID userId) {
        log.info("Get user by ID - root endpoint: {}", userId);

        UserResponseDto userResponse = userService.getUserById(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user by username - Root level endpoint
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<Map<String, Object>> getUserByUsername(@PathVariable String username) {
        log.info("Get user by username - root endpoint: {}", username);

        UserResponseDto userResponse = userService.getUserByUsername(username);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user by email - Root level endpoint
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<Map<String, Object>> getUserByEmail(@PathVariable String email) {
        log.info("Get user by email - root endpoint: {}", email);

        UserResponseDto userResponse = userService.getUserByEmail(email);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active users - Root level endpoint
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getAllActiveUsers() {
        log.info("Get all active users - root endpoint");

        List<UserResponseDto> users = userService.getAllActiveUsers();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("count", users.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Update user
     */
    @PutMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable UUID userId,
            @Valid @RequestBody UserUpdateDto userUpdateDto) {
        log.info("Update user request - ID: {}", userId);

        UserResponseDto userResponse = userService.updateUser(userId, userUpdateDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User updated successfully");
        response.put("data", userResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * Change password
     */
    @PostMapping("/{userId}/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @PathVariable UUID userId,
            @Valid @RequestBody PasswordChangeDto passwordChangeDto) {
        log.info("Change password request - user: {}", userId);

        userService.changePassword(userId, passwordChangeDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Password changed successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate user
     */
    @PatchMapping("/{userId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateUser(@PathVariable UUID userId) {
        log.info("Deactivate user request - ID: {}", userId);

        userService.deactivateUser(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User deactivated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Activate user
     */
    @PatchMapping("/{userId}/activate")
    public ResponseEntity<Map<String, Object>> activateUser(@PathVariable UUID userId) {
        log.info("Activate user request - ID: {}", userId);

        userService.activateUser(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User activated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Lock user
     */
    @PatchMapping("/{userId}/lock")
    public ResponseEntity<Map<String, Object>> lockUser(@PathVariable UUID userId) {
        log.info("Lock user request - ID: {}", userId);

        userService.lockUser(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User locked successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Unlock user
     */
    @PatchMapping("/{userId}/unlock")
    public ResponseEntity<Map<String, Object>> unlockUser(@PathVariable UUID userId) {
        log.info("Unlock user request - ID: {}", userId);

        userService.unlockUser(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User unlocked successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Verify email
     */
    @PatchMapping("/{userId}/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@PathVariable UUID userId) {
        log.info("Verify email request - user: {}", userId);

        userService.verifyEmail(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Email verified successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Delete user
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable UUID userId) {
        log.info("Delete user request - ID: {}", userId);

        userService.deleteUser(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User deleted successfully");

        return ResponseEntity.ok(response);
    }
}



