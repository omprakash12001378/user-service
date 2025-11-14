package com.hcs.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO for Token Refresh Request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshTokenRequestDto {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}

