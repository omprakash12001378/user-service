package com.hcs.doctorService.controller;

import com.hcs.doctorService.dto.DoctorRegistrationDto;
import com.hcs.doctorService.dto.DoctorResponseDto;
import com.hcs.doctorService.dto.DoctorUpdateDto;
import com.hcs.doctorService.entity.Specialization;
import com.hcs.doctorService.kafka.NotificationProducer;
import com.hcs.doctorService.service.DoctorService;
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
 * REST Controller for Doctor operations
 */
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Slf4j
public class DoctorController {

    private final DoctorService doctorService;
    private final NotificationProducer notificationProducer;

    /**
     * Register a new doctor
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerDoctor(
            @Valid @RequestBody DoctorRegistrationDto registrationDto) {
        log.info("Doctor registration request received for user ID: {}", registrationDto.getUserId());

        DoctorResponseDto doctor = doctorService.registerDoctor(registrationDto);

        // Send notification event
        try {
            Map<String, Object> notificationEvent = new HashMap<>();
            notificationEvent.put("userId", doctor.getUserId());
            notificationEvent.put("type", "DOCTOR_REGISTRATION");
            notificationEvent.put("channel", "BOTH");
            notificationEvent.put("subject", "Doctor Profile Created Successfully");
            notificationEvent.put("message", "Welcome to our healthcare network!");
            notificationEvent.put("recipientEmail", doctor.getEmail());
            notificationEvent.put("recipientName", "Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
            notificationEvent.put("templateData", Map.of(
                "specialization", doctor.getSpecialization(),
                "email", doctor.getEmail(),
                "contactNumber", doctor.getPhoneNumber() != null ? doctor.getPhoneNumber() : ""
            ));

            notificationProducer.sendNotification("doctor-registration", notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send doctor registration notification", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor registered successfully");
        response.put("data", doctor);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get doctor by ID
     */
    @GetMapping("/{doctorId}")
    public ResponseEntity<Map<String, Object>> getDoctorById(@PathVariable UUID doctorId) {
        log.info("Get doctor by ID request: {}", doctorId);

        DoctorResponseDto doctor = doctorService.getDoctorById(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctor);

        return ResponseEntity.ok(response);
    }

    /**
     * Get doctor by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getDoctorByUserId(@PathVariable UUID userId) {
        log.info("Get doctor by user ID request: {}", userId);

        DoctorResponseDto doctor = doctorService.getDoctorByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctor);

        return ResponseEntity.ok(response);
    }

    /**
     * Get doctor by doctor number
     */
    @GetMapping("/number/{doctorNumber}")
    public ResponseEntity<Map<String, Object>> getDoctorByDoctorNumber(@PathVariable String doctorNumber) {
        log.info("Get doctor by doctor number request: {}", doctorNumber);

        DoctorResponseDto doctor = doctorService.getDoctorByDoctorNumber(doctorNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctor);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all doctors
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDoctors() {
        log.info("Get all doctors request");

        List<DoctorResponseDto> doctors = doctorService.getAllDoctors();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active doctors
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getAllActiveDoctors() {
        log.info("Get all active doctors request");

        List<DoctorResponseDto> doctors = doctorService.getAllActiveDoctors();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get available doctors
     */
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableDoctors() {
        log.info("Get available doctors request");

        List<DoctorResponseDto> doctors = doctorService.getAvailableDoctors();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get doctors by specialization
     */
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<Map<String, Object>> getDoctorsBySpecialization(
            @PathVariable Specialization specialization) {
        log.info("Get doctors by specialization request: {}", specialization);

        List<DoctorResponseDto> doctors = doctorService.getDoctorsBySpecialization(specialization);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get doctors by department
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<Map<String, Object>> getDoctorsByDepartment(@PathVariable String department) {
        log.info("Get doctors by department request: {}", department);

        List<DoctorResponseDto> doctors = doctorService.getDoctorsByDepartment(department);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Search doctors
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchDoctors(@RequestParam String query) {
        log.info("Search doctors request with query: {}", query);

        List<DoctorResponseDto> doctors = doctorService.searchDoctors(query);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", doctors);
        response.put("count", doctors.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Update doctor
     */
    @PutMapping("/{doctorId}")
    public ResponseEntity<Map<String, Object>> updateDoctor(
            @PathVariable UUID doctorId,
            @Valid @RequestBody DoctorUpdateDto updateDto) {
        log.info("Update doctor request for ID: {}", doctorId);

        DoctorResponseDto doctor = doctorService.updateDoctor(doctorId, updateDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor updated successfully");
        response.put("data", doctor);

        return ResponseEntity.ok(response);
    }

    /**
     * Activate doctor
     */
    @PatchMapping("/{doctorId}/activate")
    public ResponseEntity<Map<String, Object>> activateDoctor(@PathVariable UUID doctorId) {
        log.info("Activate doctor request for ID: {}", doctorId);

        doctorService.activateDoctor(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor activated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate doctor
     */
    @PatchMapping("/{doctorId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateDoctor(@PathVariable UUID doctorId) {
        log.info("Deactivate doctor request for ID: {}", doctorId);

        doctorService.deactivateDoctor(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor deactivated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Set availability status
     */
    @PatchMapping("/{doctorId}/availability")
    public ResponseEntity<Map<String, Object>> setAvailabilityStatus(
            @PathVariable UUID doctorId,
            @RequestParam Boolean isAvailable) {
        log.info("Set availability status for doctor {}: {}", doctorId, isAvailable);

        doctorService.setAvailabilityStatus(doctorId, isAvailable);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor availability status updated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Delete doctor
     */
    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Map<String, Object>> deleteDoctor(@PathVariable UUID doctorId) {
        log.info("Delete doctor request for ID: {}", doctorId);

        doctorService.deleteDoctor(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor deleted successfully");

        return ResponseEntity.ok(response);
    }
}

