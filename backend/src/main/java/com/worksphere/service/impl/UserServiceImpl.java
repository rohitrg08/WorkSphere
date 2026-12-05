package com.worksphere.service.impl;

import com.worksphere.dto.request.ProfileUpdateRequest;
import com.worksphere.dto.response.UserProfileResponse;
import com.worksphere.entity.Role;
import com.worksphere.entity.User;
import com.worksphere.enums.RoleName;
import com.worksphere.exception.ResourceNotFoundException;
import com.worksphere.mapper.UserMapper;
import com.worksphere.repository.RoleRepository;
import com.worksphere.repository.UserRepository;
import com.worksphere.service.AuditLogService;
import com.worksphere.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link UserService}.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserMapper userMapper,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(String userEmail, ProfileUpdateRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        user.setFullName(request.getFullName().trim());
        if (user.getEmployee() != null) {
            user.getEmployee().setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        }
        User updated = userRepository.save(user);
        auditLogService.log(updated, "UPDATED", "USER", updated.getId(), "Updated personal profile");
        return userMapper.toProfileResponse(updated);
    }

    @Override
    @Transactional
    public UserProfileResponse updateUserRole(Long userId, RoleName roleName, String adminEmail) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Role newRole = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "roleName", roleName));

        targetUser.setRole(newRole);
        User updated = userRepository.save(targetUser);

        User admin = userRepository.findByEmail(adminEmail).orElse(null);
        auditLogService.log(admin, "ROLE_UPDATED", "USER", updated.getId(),
                "Changed role of " + updated.getEmail() + " to " + roleName.name());

        return userMapper.toProfileResponse(updated);
    }
}
