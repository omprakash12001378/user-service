package com.hcs.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO for User Login
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequestDto {

    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail;

    @NotBlank(message = "Password is required")
    private String password;
}

