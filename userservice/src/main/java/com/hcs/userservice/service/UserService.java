package com.hcs.userservice.service;

import com.hcs.userservice.dto.*;
import com.hcs.userservice.entity.User;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for User operations
 */
public interface UserService {

    /**
     * Register a new user
     */
    UserResponseDto registerUser(UserRegistrationDto registrationDto);

    /**
     * Authenticate user and generate JWT tokens
     */
    LoginResponseDto login(LoginRequestDto loginRequestDto);

    /**
     * Refresh access token using refresh token
     */
    LoginResponseDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto);

    /**
     * Get user by ID
     */
    UserResponseDto getUserById(UUID userId);

    /**
     * Get user by username
     */
    UserResponseDto getUserByUsername(String username);

    /**
     * Get user by email
     */
    UserResponseDto getUserByEmail(String email);

    /**
     * Get all users
     */
    List<UserResponseDto> getAllUsers();

    /**
     * Get all active users
     */
    List<UserResponseDto> getAllActiveUsers();

    /**
     * Update user
     */
    UserResponseDto updateUser(UUID userId, UserUpdateDto userUpdateDto);

    /**
     * Change password
     */
    void changePassword(UUID userId, PasswordChangeDto passwordChangeDto);

    /**
     * Deactivate user
     */
    void deactivateUser(UUID userId);

    /**
     * Activate user
     */
    void activateUser(UUID userId);

    /**
     * Lock user account
     */
    void lockUser(UUID userId);

    /**
     * Unlock user account
     */
    void unlockUser(UUID userId);

    /**
     * Delete user
     */
    void deleteUser(UUID userId);

    /**
     * Get current authenticated user
     */
    UserResponseDto getCurrentUser();

    /**
     * Verify email
     */
    void verifyEmail(UUID userId);
}

