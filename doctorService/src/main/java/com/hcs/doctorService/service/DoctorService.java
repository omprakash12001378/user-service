package com.hcs.doctorService.service;

import com.hcs.doctorService.dto.DoctorRegistrationDto;
import com.hcs.doctorService.dto.DoctorResponseDto;
import com.hcs.doctorService.dto.DoctorUpdateDto;
import com.hcs.doctorService.entity.Specialization;

import java.util.List;
import java.util.UUID;

/**
 * Service Interface for Doctor operations
 */
public interface DoctorService {

    DoctorResponseDto registerDoctor(DoctorRegistrationDto registrationDto);

    DoctorResponseDto getDoctorById(UUID doctorId);

    DoctorResponseDto getDoctorByUserId(UUID userId);

    DoctorResponseDto getDoctorByDoctorNumber(String doctorNumber);

    List<DoctorResponseDto> getAllDoctors();

    List<DoctorResponseDto> getAllActiveDoctors();

    List<DoctorResponseDto> getDoctorsBySpecialization(Specialization specialization);

    List<DoctorResponseDto> getAvailableDoctors();

    List<DoctorResponseDto> searchDoctors(String searchTerm);

    List<DoctorResponseDto> getDoctorsByDepartment(String department);

    DoctorResponseDto updateDoctor(UUID doctorId, DoctorUpdateDto updateDto);

    void activateDoctor(UUID doctorId);

    void deactivateDoctor(UUID doctorId);

    void setAvailabilityStatus(UUID doctorId, Boolean isAvailable);

    void deleteDoctor(UUID doctorId);
}

