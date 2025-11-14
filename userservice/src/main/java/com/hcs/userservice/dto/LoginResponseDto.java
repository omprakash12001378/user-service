package com.hcs.userservice.dto;

import lombok.*;

import java.util.Set;
import java.util.UUID;

/**
 * DTO for Login Response with JWT Token
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {

    private UUID userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private Set<String> roles;
    private Set<String> permissions;
}

