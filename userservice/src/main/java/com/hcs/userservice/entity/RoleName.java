package com.hcs.userservice.entity;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.hcs.userservice.config.RoleNameDeserializer;

/**
 * Enum representing different roles in the healthcare system
 */
@JsonDeserialize(using = RoleNameDeserializer.class)
public enum RoleName {
    ROLE_SUPER_ADMIN,    // Full system access
    ROLE_ADMIN,          // Administrative access
    ROLE_DOCTOR,         // Doctor specific access
    ROLE_NURSE,          // Nurse specific access
    ROLE_PATIENT,        // Patient specific access
    ROLE_RECEPTIONIST,   // Front desk access
    ROLE_PHARMACIST,     // Pharmacy access
    ROLE_LAB_TECHNICIAN, // Laboratory access
    ROLE_RADIOLOGIST,    // Radiology access
    ROLE_ACCOUNTANT      // Financial access
}

