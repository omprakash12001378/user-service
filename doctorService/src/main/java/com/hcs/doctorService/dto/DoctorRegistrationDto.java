package com.hcs.doctorService.dto;

import com.hcs.doctorService.entity.DayOfWeek;
import com.hcs.doctorService.entity.Gender;
import com.hcs.doctorService.entity.Specialization;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

/**
 * DTO for Doctor Registration
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorRegistrationDto {

    // Optional - will be created if not provided
    private UUID userId;

    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,20}$", message = "Phone number should be valid")
    private String phoneNumber;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;

    @NotNull(message = "Specialization is required")
    private Specialization specialization;

    @NotBlank(message = "Qualification is required")
    @Size(max = 200)
    private String qualification;

    @Min(value = 0, message = "Experience years must be positive")
    private Integer experienceYears;

    @NotBlank(message = "License number is required")
    @Size(max = 100)
    private String licenseNumber;

    @Size(max = 200)
    private String licenseIssuingAuthority;

    @Future(message = "License expiry date must be in the future")
    private LocalDate licenseExpiryDate;

    private Set<String> certifications;

    private Set<String> languagesSpoken;

    @DecimalMin(value = "0.0", message = "Consultation fee must be positive")
    private BigDecimal consultationFee;

    @Size(max = 100)
    private String department;

    @Size(max = 20)
    private String roomNumber;

    private LocalTime availabilityStartTime;

    private LocalTime availabilityEndTime;

    private Set<DayOfWeek> workingDays;

    private String biography;

    @Size(max = 500)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 100)
    private String country;

    @Size(max = 20)
    private String postalCode;
}

