package com.worksphere.mapper;

import com.worksphere.dto.response.AuthResponse;
import com.worksphere.dto.response.UserProfileResponse;
import com.worksphere.entity.Employee;
import com.worksphere.entity.User;
import org.springframework.stereotype.Component;

/**
 * Maps {@link User} entities to authentication and profile DTOs.
 */
@Component
public class UserMapper {

    public AuthResponse.UserSummary toUserSummary(User user) {
        if (user == null) {
            return null;
        }
        Long employeeId = user.getEmployee() != null ? user.getEmployee().getId() : null;
        String roleName = user.getRole() != null ? user.getRole().getRoleName().name() : null;
        return new AuthResponse.UserSummary(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roleName,
                employeeId
        );
    }

    public UserProfileResponse toProfileResponse(User user) {
        if (user == null) {
            return null;
        }
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        if (user.getRole() != null) {
            response.setRole(user.getRole().getRoleName().name());
        }
        Employee emp = user.getEmployee();
        if (emp != null) {
            response.setEmployeeId(emp.getId());
            response.setEmployeeCode(emp.getEmployeeCode());
            response.setPhone(emp.getPhone());
            response.setDesignation(emp.getDesignation());
            response.setJoiningDate(emp.getJoiningDate());
            if (emp.getDepartment() != null) {
                response.setDepartment(emp.getDepartment().getDepartmentName());
            }
        }
        return response;
    }
}
