package com.hcs.doctorService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Doctor Entity
 */
@Entity
@Table(name = "doctors",
       indexes = {
           @Index(name = "idx_doctor_user_id", columnList = "user_id"),
           @Index(name = "idx_doctor_email", columnList = "email"),
           @Index(name = "idx_doctor_specialization", columnList = "specialization"),
           @Index(name = "idx_doctor_license", columnList = "license_number")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId; // Reference to User from UserService

    @Column(name = "doctor_number", unique = true, nullable = false, length = 50)
    private String doctorNumber; // e.g., DOC-2025-00001

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "gender", length = 10)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "specialization", nullable = false, length = 100)
    @Enumerated(EnumType.STRING)
    private Specialization specialization;

    @Column(name = "qualification", length = 200)
    private String qualification; // e.g., MBBS, MD, MS

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "license_number", unique = true, nullable = false, length = 100)
    private String licenseNumber;

    @Column(name = "license_issuing_authority", length = 200)
    private String licenseIssuingAuthority;

    @Column(name = "license_expiry_date")
    private LocalDate licenseExpiryDate;

    @ElementCollection
    @CollectionTable(name = "doctor_certifications", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "certification")
    @Builder.Default
    private Set<String> certifications = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "doctor_languages", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "language")
    @Builder.Default
    private Set<String> languagesSpoken = new HashSet<>();

    @Column(name = "consultation_fee", precision = 10, scale = 2)
    private BigDecimal consultationFee;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    @Column(name = "availability_start_time")
    private LocalTime availabilityStartTime;

    @Column(name = "availability_end_time")
    private LocalTime availabilityEndTime;

    @ElementCollection
    @CollectionTable(name = "doctor_working_days", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "working_day")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<DayOfWeek> workingDays = new HashSet<>();

    @Column(name = "biography", columnDefinition = "TEXT")
    private String biography;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_available_for_consultation", nullable = false)
    @Builder.Default
    private Boolean isAvailableForConsultation = true;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating; // Average rating out of 5

    @Column(name = "total_reviews")
    @Builder.Default
    private Integer totalReviews = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Helper method to get full name
    public String getFullName() {
        return "Dr. " + firstName + " " + lastName;
    }
}

