package com.hcs.doctorService.repository;

import com.hcs.doctorService.entity.Doctor;
import com.hcs.doctorService.entity.Specialization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Doctor Entity
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByUserId(UUID userId);

    Optional<Doctor> findByDoctorNumber(String doctorNumber);

    Optional<Doctor> findByEmail(String email);

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    List<Doctor> findByIsActive(Boolean isActive);

    List<Doctor> findBySpecialization(Specialization specialization);

    List<Doctor> findByIsAvailableForConsultation(Boolean isAvailableForConsultation);

    List<Doctor> findBySpecializationAndIsActive(Specialization specialization, Boolean isActive);

    List<Doctor> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    List<Doctor> findByDepartment(String department);

    boolean existsByUserId(UUID userId);

    boolean existsByEmail(String email);

    boolean existsByDoctorNumber(String doctorNumber);

    boolean existsByLicenseNumber(String licenseNumber);
}

