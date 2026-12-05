package com.worksphere.service;

import com.worksphere.dto.request.ProfileUpdateRequest;
import com.worksphere.dto.response.UserProfileResponse;
import com.worksphere.enums.RoleName;

/**
 * Service for authenticated user profile updates and administrative role management.
 */
public interface UserService {

    UserProfileResponse getProfile(String userEmail);

    UserProfileResponse updateProfile(String userEmail, ProfileUpdateRequest request);

    UserProfileResponse updateUserRole(Long userId, RoleName roleName, String adminEmail);
}
