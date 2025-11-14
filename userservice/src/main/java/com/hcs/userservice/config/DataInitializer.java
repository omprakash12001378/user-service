package com.hcs.userservice.config;

import com.hcs.userservice.entity.Permission;
import com.hcs.userservice.entity.Role;
import com.hcs.userservice.entity.RoleName;
import com.hcs.userservice.entity.User;
import com.hcs.userservice.repository.PermissionRepository;
import com.hcs.userservice.repository.RoleRepository;
import com.hcs.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Data initialization component to seed default roles, permissions, and admin user
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Initializing default data...");

        // Initialize permissions
        initializePermissions();

        // Initialize roles
        initializeRoles();

        // Initialize admin user
        initializeAdminUser();

        log.info("Data initialization completed");
    }

    private void initializePermissions() {
        log.info("Initializing permissions...");

        String[][] permissionsData = {
            // User permissions
            {"USER_CREATE", "Create users", "User", "CREATE"},
            {"USER_READ", "Read users", "User", "READ"},
            {"USER_UPDATE", "Update users", "User", "UPDATE"},
            {"USER_DELETE", "Delete users", "User", "DELETE"},

            // Patient permissions
            {"PATIENT_CREATE", "Create patients", "Patient", "CREATE"},
            {"PATIENT_READ", "Read patients", "Patient", "READ"},
            {"PATIENT_UPDATE", "Update patients", "Patient", "UPDATE"},
            {"PATIENT_DELETE", "Delete patients", "Patient", "DELETE"},

            // Doctor permissions
            {"DOCTOR_CREATE", "Create doctors", "Doctor", "CREATE"},
            {"DOCTOR_READ", "Read doctors", "Doctor", "READ"},
            {"DOCTOR_UPDATE", "Update doctors", "Doctor", "UPDATE"},
            {"DOCTOR_DELETE", "Delete doctors", "Doctor", "DELETE"},

            // Appointment permissions
            {"APPOINTMENT_CREATE", "Create appointments", "Appointment", "CREATE"},
            {"APPOINTMENT_READ", "Read appointments", "Appointment", "READ"},
            {"APPOINTMENT_UPDATE", "Update appointments", "Appointment", "UPDATE"},
            {"APPOINTMENT_DELETE", "Delete appointments", "Appointment", "DELETE"},

            // Report permissions
            {"REPORT_CREATE", "Create reports", "Report", "CREATE"},
            {"REPORT_READ", "Read reports", "Report", "READ"},
            {"REPORT_UPDATE", "Update reports", "Report", "UPDATE"},
            {"REPORT_DELETE", "Delete reports", "Report", "DELETE"}
        };

        for (String[] permData : permissionsData) {
            if (!permissionRepository.existsByName(permData[0])) {
                Permission permission = Permission.builder()
                        .name(permData[0])
                        .description(permData[1])
                        .resource(permData[2])
                        .action(permData[3])
                        .isActive(true)
                        .build();
                permissionRepository.save(permission);
                log.info("Created permission: {}", permData[0]);
            }
        }
    }

    private void initializeRoles() {
        log.info("Initializing roles...");

        // Super Admin Role - Full access
        if (!roleRepository.existsByName(RoleName.ROLE_SUPER_ADMIN)) {
            Role superAdminRole = new Role();
            superAdminRole.setName(RoleName.ROLE_SUPER_ADMIN);
            superAdminRole.setDescription("Super Administrator with full system access");
            superAdminRole.setIsActive(true);

            // Fetch all permissions and add them
            Set<Permission> allPermissions = new HashSet<>(permissionRepository.findAll());
            superAdminRole.setPermissions(allPermissions);

            roleRepository.save(superAdminRole);
            log.info("Created role: ROLE_SUPER_ADMIN");
        }

        // Admin Role
        if (!roleRepository.existsByName(RoleName.ROLE_ADMIN)) {
            Role adminRole = new Role();
            adminRole.setName(RoleName.ROLE_ADMIN);
            adminRole.setDescription("Administrator with management access");
            adminRole.setIsActive(true);

            // Add specific permissions
            Set<Permission> adminPermissions = new HashSet<>();
            for (String permName : Arrays.asList("USER_READ", "USER_UPDATE", "PATIENT_CREATE", "PATIENT_READ",
                         "PATIENT_UPDATE", "DOCTOR_READ", "APPOINTMENT_READ", "REPORT_READ")) {
                permissionRepository.findByName(permName).ifPresent(adminPermissions::add);
            }
            adminRole.setPermissions(adminPermissions);

            roleRepository.save(adminRole);
            log.info("Created role: ROLE_ADMIN");
        }

        // Doctor Role
        if (!roleRepository.existsByName(RoleName.ROLE_DOCTOR)) {
            Role doctorRole = new Role();
            doctorRole.setName(RoleName.ROLE_DOCTOR);
            doctorRole.setDescription("Doctor with patient and appointment access");
            doctorRole.setIsActive(true);

            Set<Permission> doctorPermissions = new HashSet<>();
            for (String permName : Arrays.asList("PATIENT_READ", "PATIENT_UPDATE", "APPOINTMENT_READ",
                         "APPOINTMENT_UPDATE", "REPORT_CREATE", "REPORT_READ", "REPORT_UPDATE")) {
                permissionRepository.findByName(permName).ifPresent(doctorPermissions::add);
            }
            doctorRole.setPermissions(doctorPermissions);

            roleRepository.save(doctorRole);
            log.info("Created role: ROLE_DOCTOR");
        }

        // Nurse Role
        if (!roleRepository.existsByName(RoleName.ROLE_NURSE)) {
            Role nurseRole = new Role();
            nurseRole.setName(RoleName.ROLE_NURSE);
            nurseRole.setDescription("Nurse with limited access");
            nurseRole.setIsActive(true);

            Set<Permission> nursePermissions = new HashSet<>();
            for (String permName : Arrays.asList("PATIENT_READ", "APPOINTMENT_READ", "REPORT_READ")) {
                permissionRepository.findByName(permName).ifPresent(nursePermissions::add);
            }
            nurseRole.setPermissions(nursePermissions);

            roleRepository.save(nurseRole);
            log.info("Created role: ROLE_NURSE");
        }

        // Patient Role
        if (!roleRepository.existsByName(RoleName.ROLE_PATIENT)) {
            Role patientRole = new Role();
            patientRole.setName(RoleName.ROLE_PATIENT);
            patientRole.setDescription("Patient with basic access");
            patientRole.setIsActive(true);

            Set<Permission> patientPermissions = new HashSet<>();
            for (String permName : Arrays.asList("APPOINTMENT_CREATE", "APPOINTMENT_READ", "REPORT_READ")) {
                permissionRepository.findByName(permName).ifPresent(patientPermissions::add);
            }
            patientRole.setPermissions(patientPermissions);

            roleRepository.save(patientRole);
            log.info("Created role: ROLE_PATIENT");
        }

        // Receptionist Role
        if (!roleRepository.existsByName(RoleName.ROLE_RECEPTIONIST)) {
            Role receptionistRole = new Role();
            receptionistRole.setName(RoleName.ROLE_RECEPTIONIST);
            receptionistRole.setDescription("Receptionist with front desk access");
            receptionistRole.setIsActive(true);

            Set<Permission> receptionistPermissions = new HashSet<>();
            for (String permName : Arrays.asList("PATIENT_CREATE", "PATIENT_READ", "PATIENT_UPDATE",
                         "APPOINTMENT_CREATE", "APPOINTMENT_READ", "APPOINTMENT_UPDATE")) {
                permissionRepository.findByName(permName).ifPresent(receptionistPermissions::add);
            }
            receptionistRole.setPermissions(receptionistPermissions);

            roleRepository.save(receptionistRole);
            log.info("Created role: ROLE_RECEPTIONIST");
        }

        // Create other roles with minimal permissions
        for (RoleName roleName : Arrays.asList(RoleName.ROLE_PHARMACIST,
                                                RoleName.ROLE_LAB_TECHNICIAN,
                                                RoleName.ROLE_RADIOLOGIST,
                                                RoleName.ROLE_ACCOUNTANT)) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = new Role();
                role.setName(roleName);
                role.setDescription(roleName.name().replace("ROLE_", "").replace("_", " "));
                role.setIsActive(true);
                roleRepository.save(role);
                log.info("Created role: {}", roleName);
            }
        }
    }

    private void initializeAdminUser() {
        log.info("Initializing admin user...");

        if (!userRepository.existsByUsername("admin")) {
            Role superAdminRole = roleRepository.findByName(RoleName.ROLE_SUPER_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Super Admin role not found"));

            User adminUser = User.builder()
                    .username("admin")
                    .email("admin@healthcare.com")
                    .password(passwordEncoder.encode("Admin@123456"))
                    .firstName("System")
                    .lastName("Administrator")
                    .phoneNumber("+1234567890")
                    .isActive(true)
                    .isEmailVerified(true)
                    .isLocked(false)
                    .failedLoginAttempts(0)
                    .passwordChangedAt(LocalDateTime.now())
                    .build();

            adminUser.getRoles().add(superAdminRole);
            userRepository.save(adminUser);

            log.info("Admin user created successfully");
            log.info("Username: admin");
            log.info("Password: Admin@123456");
            log.info("Please change the password after first login");
        }
    }
}

