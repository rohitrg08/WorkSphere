package com.worksphere.enums;

/**
 * Standard user roles supported by WorkSphere RBAC.
 * Stored in the {@code roles} table and prefixed with {@code ROLE_}
 * when exposed as Spring Security {@code GrantedAuthority}.
 */
public enum RoleName {
    ADMIN,
    PROJECT_MANAGER,
    EMPLOYEE
}
