package com.hcs.doctorService.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcs.doctorService.client.UserServiceClient;
import com.hcs.doctorService.dto.*;
import com.hcs.doctorService.entity.Doctor;
import com.hcs.doctorService.entity.Specialization;
import com.hcs.doctorService.exception.DuplicateResourceException;
import com.hcs.doctorService.exception.ResourceNotFoundException;
import com.hcs.doctorService.repository.DoctorRepository;
import com.hcs.doctorService.service.DoctorService;
import com.hcs.doctorService.service.NotificationProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserServiceClient userServiceClient;
    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;
    private final NotificationProducerService notificationProducerService;

    @Override
    @Transactional
    public DoctorResponseDto registerDoctor(DoctorRegistrationDto registrationDto) {
        log.info("Registering new doctor");

        UUID userId = registrationDto.getUserId();

        // Create user if userId not provided
        if (userId == null) {
            log.info("Creating new user for doctor: {}", registrationDto.getEmail());
            userId = createUserForDoctor(registrationDto);
            registrationDto.setUserId(userId);
        } else {
            // Validate user exists
            validateUserExists(userId);
        }

        // Check if doctor already exists for this user
        if (doctorRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Doctor already exists for user ID: " + userId);
        }

        // Check if email already exists
        if (doctorRepository.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateResourceException("Doctor with email " + registrationDto.getEmail() + " already exists");
        }

        // Check if license number already exists
        if (doctorRepository.existsByLicenseNumber(registrationDto.getLicenseNumber())) {
            throw new DuplicateResourceException("Doctor with license number " + registrationDto.getLicenseNumber() + " already exists");
        }

        // Create doctor
        Doctor doctor = modelMapper.map(registrationDto, Doctor.class);
        doctor.setDoctorNumber(generateDoctorNumber());
        doctor.setIsActive(true);
        doctor.setIsAvailableForConsultation(true);
        doctor.setRating(null);
        doctor.setTotalReviews(0);

        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor registered successfully with ID: {}", savedDoctor.getId());

        // Send notification
        try {
            Map<String, Object> notificationData = new HashMap<>();
            notificationData.put("doctorNumber", savedDoctor.getDoctorNumber());
            notificationData.put("firstName", savedDoctor.getFirstName());
            notificationData.put("lastName", savedDoctor.getLastName());
            notificationData.put("email", savedDoctor.getEmail());
            notificationData.put("specialization", savedDoctor.getSpecialization().name());
            notificationData.put("licenseNumber", savedDoctor.getLicenseNumber());

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .eventType("DOCTOR_REGISTRATION")
                    .recipientEmail(savedDoctor.getEmail())
                    .recipientName("Dr. " + savedDoctor.getFirstName() + " " + savedDoctor.getLastName())
                    .subject("Welcome to Healthcare Management System - Doctor Portal")
                    .templateName("doctor-registration")
                    .data(notificationData)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            notificationProducerService.sendNotification(notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send doctor registration notification", e);
        }

        return mapToResponseDto(savedDoctor);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorById(UUID doctorId) {
        log.info("Fetching doctor by ID: {}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        return mapToResponseDto(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorByUserId(UUID userId) {
        log.info("Fetching doctor by user ID: {}", userId);
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found for user ID: " + userId));
        return mapToResponseDto(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDto getDoctorByDoctorNumber(String doctorNumber) {
        log.info("Fetching doctor by doctor number: {}", doctorNumber);
        Doctor doctor = doctorRepository.findByDoctorNumber(doctorNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with number: " + doctorNumber));
        return mapToResponseDto(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getAllDoctors() {
        log.info("Fetching all doctors");
        return doctorRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getAllActiveDoctors() {
        log.info("Fetching all active doctors");
        return doctorRepository.findByIsActive(true).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getDoctorsBySpecialization(Specialization specialization) {
        log.info("Fetching doctors by specialization: {}", specialization);
        return doctorRepository.findBySpecializationAndIsActive(specialization, true).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getAvailableDoctors() {
        log.info("Fetching available doctors");
        return doctorRepository.findByIsAvailableForConsultation(true).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> searchDoctors(String searchTerm) {
        log.info("Searching doctors with term: {}", searchTerm);
        return doctorRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(searchTerm, searchTerm)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getDoctorsByDepartment(String department) {
        log.info("Fetching doctors by department: {}", department);
        return doctorRepository.findByDepartment(department).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DoctorResponseDto updateDoctor(UUID doctorId, DoctorUpdateDto updateDto) {
        log.info("Updating doctor with ID: {}", doctorId);
        Doctor doctor = findDoctorById(doctorId);

        // Update only non-null fields
        if (updateDto.getFirstName() != null) doctor.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) doctor.setLastName(updateDto.getLastName());
        if (updateDto.getEmail() != null) {
            if (!doctor.getEmail().equals(updateDto.getEmail()) &&
                doctorRepository.existsByEmail(updateDto.getEmail())) {
                throw new DuplicateResourceException("Email already exists: " + updateDto.getEmail());
            }
            doctor.setEmail(updateDto.getEmail());
        }
        if (updateDto.getPhoneNumber() != null) doctor.setPhoneNumber(updateDto.getPhoneNumber());
        if (updateDto.getDateOfBirth() != null) doctor.setDateOfBirth(updateDto.getDateOfBirth());
        if (updateDto.getGender() != null) doctor.setGender(updateDto.getGender());
        if (updateDto.getSpecialization() != null) doctor.setSpecialization(updateDto.getSpecialization());
        if (updateDto.getQualification() != null) doctor.setQualification(updateDto.getQualification());
        if (updateDto.getExperienceYears() != null) doctor.setExperienceYears(updateDto.getExperienceYears());
        if (updateDto.getLicenseNumber() != null) {
            if (!doctor.getLicenseNumber().equals(updateDto.getLicenseNumber()) &&
                doctorRepository.existsByLicenseNumber(updateDto.getLicenseNumber())) {
                throw new DuplicateResourceException("License number already exists: " + updateDto.getLicenseNumber());
            }
            doctor.setLicenseNumber(updateDto.getLicenseNumber());
        }
        if (updateDto.getLicenseIssuingAuthority() != null) doctor.setLicenseIssuingAuthority(updateDto.getLicenseIssuingAuthority());
        if (updateDto.getLicenseExpiryDate() != null) doctor.setLicenseExpiryDate(updateDto.getLicenseExpiryDate());
        if (updateDto.getCertifications() != null) doctor.setCertifications(updateDto.getCertifications());
        if (updateDto.getLanguagesSpoken() != null) doctor.setLanguagesSpoken(updateDto.getLanguagesSpoken());
        if (updateDto.getConsultationFee() != null) doctor.setConsultationFee(updateDto.getConsultationFee());
        if (updateDto.getDepartment() != null) doctor.setDepartment(updateDto.getDepartment());
        if (updateDto.getRoomNumber() != null) doctor.setRoomNumber(updateDto.getRoomNumber());
        if (updateDto.getAvailabilityStartTime() != null) doctor.setAvailabilityStartTime(updateDto.getAvailabilityStartTime());
        if (updateDto.getAvailabilityEndTime() != null) doctor.setAvailabilityEndTime(updateDto.getAvailabilityEndTime());
        if (updateDto.getWorkingDays() != null) doctor.setWorkingDays(updateDto.getWorkingDays());
        if (updateDto.getBiography() != null) doctor.setBiography(updateDto.getBiography());
        if (updateDto.getAddress() != null) doctor.setAddress(updateDto.getAddress());
        if (updateDto.getCity() != null) doctor.setCity(updateDto.getCity());
        if (updateDto.getState() != null) doctor.setState(updateDto.getState());
        if (updateDto.getCountry() != null) doctor.setCountry(updateDto.getCountry());
        if (updateDto.getPostalCode() != null) doctor.setPostalCode(updateDto.getPostalCode());

        Doctor updatedDoctor = doctorRepository.save(doctor);
        log.info("Doctor updated successfully: {}", doctorId);

        return mapToResponseDto(updatedDoctor);
    }

    @Override
    @Transactional
    public void activateDoctor(UUID doctorId) {
        log.info("Activating doctor: {}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        doctor.setIsActive(true);
        doctorRepository.save(doctor);
        log.info("Doctor activated successfully: {}", doctorId);
    }

    @Override
    @Transactional
    public void deactivateDoctor(UUID doctorId) {
        log.info("Deactivating doctor: {}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        doctor.setIsActive(false);
        doctorRepository.save(doctor);
        log.info("Doctor deactivated successfully: {}", doctorId);
    }

    @Override
    @Transactional
    public void setAvailabilityStatus(UUID doctorId, Boolean isAvailable) {
        log.info("Setting availability status for doctor {}: {}", doctorId, isAvailable);
        Doctor doctor = findDoctorById(doctorId);
        doctor.setIsAvailableForConsultation(isAvailable);
        doctorRepository.save(doctor);
        log.info("Doctor availability status updated: {}", doctorId);
    }

    @Override
    @Transactional
    public void deleteDoctor(UUID doctorId) {
        log.info("Deleting doctor: {}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        doctorRepository.delete(doctor);
        log.info("Doctor deleted successfully: {}", doctorId);
    }

    // Helper methods

    private Doctor findDoctorById(UUID doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
    }

    private UUID createUserForDoctor(DoctorRegistrationDto registrationDto) {
        try {
            // Create user registration request
            Map<String, Object> userRequest = new HashMap<>();
            userRequest.put("firstName", registrationDto.getFirstName());
            userRequest.put("lastName", registrationDto.getLastName());
            userRequest.put("username", registrationDto.getEmail().split("@")[0] + "_" + System.currentTimeMillis());
            userRequest.put("email", registrationDto.getEmail());
            userRequest.put("phoneNumber", registrationDto.getPhoneNumber());
            userRequest.put("password", "Doctor@123"); // Default password
            userRequest.put("roles", Set.of("ROLE_DOCTOR"));

            // Call user service to create user
            ResponseEntity<Map<String, Object>> response = userServiceClient.createUser(userRequest);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody != null && responseBody.get("data") != null) {
                Map<String, Object> userData = (Map<String, Object>) responseBody.get("data");
                String userIdStr = (String) userData.get("id");
                return UUID.fromString(userIdStr);
            }

            throw new RuntimeException("Failed to create user account");
        } catch (Exception e) {
            log.error("Error creating user for doctor: {}", e.getMessage());
            throw new RuntimeException("Failed to create user account: " + e.getMessage());
        }
    }

    private void validateUserExists(UUID userId) {
        try {
            userServiceClient.getUserById(userId);
        } catch (Exception e) {
            log.error("User not found with ID: {}", userId);
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
    }

    private DoctorResponseDto mapToResponseDto(Doctor doctor) {
        DoctorResponseDto dto = modelMapper.map(doctor, DoctorResponseDto.class);

        // Fetch user details via Feign Client
        try {
            var response = userServiceClient.getUserById(doctor.getUserId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Object userData = responseBody.get("data");
                if (userData != null) {
                    UserDto userDto = objectMapper.convertValue(userData, UserDto.class);
                    dto.setUser(userDto);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch user details for doctor {}: {}", doctor.getId(), e.getMessage());
        }

        return dto;
    }

    private String generateDoctorNumber() {
        String year = String.valueOf(Year.now().getValue());
        long count = doctorRepository.count() + 1;
        return String.format("DOC-%s-%05d", year, count);
    }
}

