package com.hcs.userservice.repository;

import com.hcs.userservice.entity.Role;
import com.hcs.userservice.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Role entity
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Find role by name
     */
    Optional<Role> findByName(RoleName name);

    /**
     * Check if role exists by name
     */
    boolean existsByName(RoleName name);
}

