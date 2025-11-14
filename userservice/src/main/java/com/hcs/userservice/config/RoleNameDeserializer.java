package com.hcs.userservice.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.hcs.userservice.entity.RoleName;

import java.io.IOException;

/**
 * Custom deserializer for RoleName enum
 * Automatically adds "ROLE_" prefix if not present
 */
public class RoleNameDeserializer extends JsonDeserializer<RoleName> {

    @Override
    public RoleName deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getText().trim().toUpperCase();

        // If the value doesn't start with "ROLE_", add it
        if (!value.startsWith("ROLE_")) {
            value = "ROLE_" + value;
        }

        try {
            return RoleName.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid role name: " + p.getText() +
                ". Valid roles are: SUPER_ADMIN, ADMIN, DOCTOR, NURSE, PATIENT, RECEPTIONIST, PHARMACIST, LAB_TECHNICIAN, RADIOLOGIST, ACCOUNTANT"
            );
        }
    }
}

