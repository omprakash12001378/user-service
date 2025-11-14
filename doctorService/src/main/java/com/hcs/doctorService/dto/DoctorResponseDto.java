package com.hcs.doctorService.dto;

import com.hcs.doctorService.entity.DayOfWeek;
import com.hcs.doctorService.entity.Gender;
import com.hcs.doctorService.entity.Specialization;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

/**
 * DTO for Doctor Response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorResponseDto {

    private UUID id;
    private UUID userId;
    private String doctorNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Specialization specialization;
    private String qualification;
    private Integer experienceYears;
    private String licenseNumber;
    private String licenseIssuingAuthority;
    private LocalDate licenseExpiryDate;
    private Set<String> certifications;
    private Set<String> languagesSpoken;
    private BigDecimal consultationFee;
    private String department;
    private String roomNumber;
    private LocalTime availabilityStartTime;
    private LocalTime availabilityEndTime;
    private Set<DayOfWeek> workingDays;
    private String biography;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private Boolean isActive;
    private Boolean isAvailableForConsultation;
    private BigDecimal rating;
    private Integer totalReviews;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // User details from UserService
    private UserDto user;
}

