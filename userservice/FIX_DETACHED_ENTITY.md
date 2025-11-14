# Fix Applied - Detached Entity Issue

## Problem
Application was failing to start with error:
```
org.springframework.dao.InvalidDataAccessApiUsageException: detached entity passed to persist: com.hcs.userservice.entity.Permission
```

## Root Cause
The issue occurred in the `DataInitializer` when trying to save `Role` entities with associated `Permission` entities. The problem was:

1. **Cascade Type Issue**: Using `CascadeType.PERSIST` in the many-to-many relationship between Role and Permission
2. **Detached Entities**: When fetching permissions from the database and adding them to a new role using the Builder pattern, the permissions were in a detached state

## Solution Applied

### 1. Fixed DataInitializer.java
Changed from using Builder pattern with detached entities to:
- Create Role entity first
- Save it to get managed entity
- Add permissions to the managed entity
- Save again to persist the relationships

**Before:**
```java
Role role = Role.builder()
    .name(RoleName.ROLE_ADMIN)
    .permissions(new HashSet<>(permissionRepository.findAll()))
    .build();
roleRepository.save(role);
```

**After:**
```java
Role role = new Role();
role.setName(RoleName.ROLE_ADMIN);
role.setIsActive(true);
role = roleRepository.save(role); // Save first to make it managed

// Add permissions to managed entity
for (Permission permission : permissionRepository.findAll()) {
    role.getPermissions().add(permission);
}
roleRepository.save(role); // Save again to persist relationships
```

### 2. Fixed Role.java Entity
Removed `CascadeType.PERSIST` from the permissions relationship:

**Before:**
```java
@ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
```

**After:**
```java
@ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE})
```

### 3. Fixed User.java Entity
Removed `CascadeType.PERSIST` from the roles relationship:

**Before:**
```java
@ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
```

**After:**
```java
@ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE})
```

## Why This Works

1. **Two-Step Saving**: By saving the Role first, it becomes a managed entity. Then we can add the already-persisted Permission entities to it.

2. **Removed PERSIST Cascade**: Since Permissions are already in the database, we don't want to try to persist them again. We only need MERGE to update the relationship.

3. **Proper Entity State Management**: This approach respects JPA entity lifecycle states (transient → managed → detached).

## Testing

After applying these fixes, the application should start successfully and:
1. Create all permissions
2. Create all roles with proper permission assignments
3. Create the default admin user

Run the application:
```cmd
mvn spring-boot:run
```

Expected output:
```
Created permission: USER_CREATE
Created permission: USER_READ
...
Created role: ROLE_SUPER_ADMIN
Created role: ROLE_ADMIN
...
Admin user created successfully
```

## Files Modified

1. `src/main/java/com/hcs/userservice/config/DataInitializer.java`
2. `src/main/java/com/hcs/userservice/entity/Role.java`
3. `src/main/java/com/hcs/userservice/entity/User.java`

## Prevention

To avoid similar issues in the future:
- Always be careful with cascade types in many-to-many relationships
- When associating already-persisted entities, use MERGE instead of PERSIST
- Consider using a two-step save approach for complex relationships
- Test data initialization separately before full application startup

---

**Status**: ✅ FIXED - Application should now start successfully!

