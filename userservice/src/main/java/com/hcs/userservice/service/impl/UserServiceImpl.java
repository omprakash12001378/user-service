package com.hcs.userservice.service.impl;

import com.hcs.userservice.dto.*;
import com.hcs.userservice.entity.Role;
import com.hcs.userservice.entity.RoleName;
import com.hcs.userservice.entity.User;
import com.hcs.userservice.exception.InvalidOperationException;
import com.hcs.userservice.exception.ResourceAlreadyExistsException;
import com.hcs.userservice.exception.ResourceNotFoundException;
import com.hcs.userservice.repository.RoleRepository;
import com.hcs.userservice.repository.UserRepository;
import com.hcs.userservice.security.JwtTokenProvider;
import com.hcs.userservice.security.UserPrincipal;
import com.hcs.userservice.service.UserService;
import com.hcs.userservice.service.NotificationProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of UserService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final ModelMapper modelMapper;
    private final NotificationProducerService notificationProducerService;

    @Override
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        log.info("Registering new user with username: {}", registrationDto.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists: " + registrationDto.getUsername());
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists: " + registrationDto.getEmail());
        }

        // Create new user
        User user = User.builder()
                .username(registrationDto.getUsername())
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .firstName(registrationDto.getFirstName())
                .lastName(registrationDto.getLastName())
                .phoneNumber(registrationDto.getPhoneNumber())
                .dateOfBirth(registrationDto.getDateOfBirth())
                .address(registrationDto.getAddress())
                .city(registrationDto.getCity())
                .state(registrationDto.getState())
                .country(registrationDto.getCountry())
                .postalCode(registrationDto.getPostalCode())
                .isActive(true)
                .isEmailVerified(false)
                .isLocked(false)
                .failedLoginAttempts(0)
                .passwordChangedAt(LocalDateTime.now())
                .build();

        // Assign roles
        Set<Role> roles = new HashSet<>();
        for (RoleName roleName : registrationDto.getRoles()) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
            roles.add(role);
        }
        user.setRoles(roles);

        // Save user
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        // Send notification
        try {
            Map<String, Object> notificationData = new HashMap<>();
            notificationData.put("username", savedUser.getUsername());
            notificationData.put("firstName", savedUser.getFirstName());
            notificationData.put("lastName", savedUser.getLastName());
            notificationData.put("email", savedUser.getEmail());
            notificationData.put("password", registrationDto.getPassword()); // Send plain password for welcome email
            notificationData.put("roles", savedUser.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toList()));

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .userId(savedUser.getId())
                    .eventType("USER_REGISTRATION")
                    .recipientEmail(savedUser.getEmail())
                    .recipientName(savedUser.getFirstName() + " " + savedUser.getLastName())
                    .subject("Welcome to Healthcare Management System")
                    .templateName("user-registration")
                    .data(notificationData)
                    .timestamp(LocalDateTime.now())
                    .build();

            notificationProducerService.sendNotification(notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send registration notification", e);
        }

        return mapToResponseDto(savedUser);
    }

    @Override
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        log.info("User login attempt: {}", loginRequestDto.getUsernameOrEmail());

        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getUsernameOrEmail(),
                        loginRequestDto.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Update last login time
        User user = userRepository.findByUsernameOrEmail(loginRequestDto.getUsernameOrEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setLastLogin(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        log.info("User logged in successfully: {}", user.getUsername());

        return LoginResponseDto.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationTime())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .permissions(user.getRoles().stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(permission -> permission.getName())
                        .collect(Collectors.toSet()))
                .build();
    }

    @Override
    public LoginResponseDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto) {
        log.info("Refreshing access token");

        String refreshToken = refreshTokenRequestDto.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new InvalidOperationException("Invalid refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Create new authentication
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                UserPrincipal.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .password(user.getPassword())
                        .isActive(user.getIsActive())
                        .isLocked(user.getIsLocked())
                        .isEmailVerified(user.getIsEmailVerified())
                        .build(),
                null
        );

        String newAccessToken = tokenProvider.generateAccessToken(authentication);

        log.info("Access token refreshed for user: {}", username);

        return LoginResponseDto.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationTime())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .permissions(user.getRoles().stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(permission -> permission.getName())
                        .collect(Collectors.toSet()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(UUID userId) {
        log.info("Fetching user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return mapToResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        return mapToResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        return mapToResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        log.info("Fetching all users");

        return userRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllActiveUsers() {
        log.info("Fetching all active users");

        return userRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDto updateUser(UUID userId, UserUpdateDto userUpdateDto) {
        log.info("Updating user with ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Update fields if provided
        if (userUpdateDto.getFirstName() != null) {
            user.setFirstName(userUpdateDto.getFirstName());
        }
        if (userUpdateDto.getLastName() != null) {
            user.setLastName(userUpdateDto.getLastName());
        }
        if (userUpdateDto.getEmail() != null && !userUpdateDto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userUpdateDto.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already exists: " + userUpdateDto.getEmail());
            }
            user.setEmail(userUpdateDto.getEmail());
            user.setIsEmailVerified(false); // Need to verify new email
        }
        if (userUpdateDto.getPhoneNumber() != null) {
            user.setPhoneNumber(userUpdateDto.getPhoneNumber());
        }
        if (userUpdateDto.getDateOfBirth() != null) {
            user.setDateOfBirth(userUpdateDto.getDateOfBirth());
        }
        if (userUpdateDto.getAddress() != null) {
            user.setAddress(userUpdateDto.getAddress());
        }
        if (userUpdateDto.getCity() != null) {
            user.setCity(userUpdateDto.getCity());
        }
        if (userUpdateDto.getState() != null) {
            user.setState(userUpdateDto.getState());
        }
        if (userUpdateDto.getCountry() != null) {
            user.setCountry(userUpdateDto.getCountry());
        }
        if (userUpdateDto.getPostalCode() != null) {
            user.setPostalCode(userUpdateDto.getPostalCode());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", userId);

        return mapToResponseDto(updatedUser);
    }

    @Override
    public void changePassword(UUID userId, PasswordChangeDto passwordChangeDto) {
        log.info("Changing password for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Verify current password
        if (!passwordEncoder.matches(passwordChangeDto.getCurrentPassword(), user.getPassword())) {
            throw new InvalidOperationException("Current password is incorrect");
        }

        // Verify new password and confirm password match
        if (!passwordChangeDto.getNewPassword().equals(passwordChangeDto.getConfirmPassword())) {
            throw new InvalidOperationException("New password and confirm password do not match");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(passwordChangeDto.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", userId);
    }

    @Override
    public void deactivateUser(UUID userId) {
        log.info("Deactivating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsActive(false);
        userRepository.save(user);

        log.info("User deactivated: {}", userId);
    }

    @Override
    public void activateUser(UUID userId) {
        log.info("Activating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsActive(true);
        userRepository.save(user);

        log.info("User activated: {}", userId);
    }

    @Override
    public void lockUser(UUID userId) {
        log.info("Locking user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsLocked(true);
        userRepository.save(user);

        log.info("User locked: {}", userId);
    }

    @Override
    public void unlockUser(UUID userId) {
        log.info("Unlocking user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsLocked(false);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        log.info("User unlocked: {}", userId);
    }

    @Override
    public void deleteUser(UUID userId) {
        log.info("Deleting user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        userRepository.delete(user);

        log.info("User deleted: {}", userId);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InvalidOperationException("No authenticated user found");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userPrincipal.getId()));

        return mapToResponseDto(user);
    }

    @Override
    public void verifyEmail(UUID userId) {
        log.info("Verifying email for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setIsEmailVerified(true);
        userRepository.save(user);

        log.info("Email verified for user: {}", userId);
    }

    /**
     * Helper method to map User entity to UserResponseDto
     */
    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .dateOfBirth(user.getDateOfBirth())
                .address(user.getAddress())
                .city(user.getCity())
                .state(user.getState())
                .country(user.getCountry())
                .postalCode(user.getPostalCode())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()))
                .isActive(user.getIsActive())
                .isEmailVerified(user.getIsEmailVerified())
                .isLocked(user.getIsLocked())
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

