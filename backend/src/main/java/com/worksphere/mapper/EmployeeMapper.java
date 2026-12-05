package com.worksphere.mapper;

import com.worksphere.dto.response.EmployeeResponse;
import com.worksphere.entity.Employee;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Employee} entities to {@link EmployeeResponse} DTOs.
 */
@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee employee, long activeProjects, long pendingTasks) {
        if (employee == null) {
            return null;
        }
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setEmployeeCode(employee.getEmployeeCode());
        response.setPhone(employee.getPhone());
        response.setDesignation(employee.getDesignation());
        response.setJoiningDate(employee.getJoiningDate());
        response.setEmploymentStatus(employee.getEmploymentStatus());
        response.setActiveProjects(activeProjects);
        response.setPendingTasks(pendingTasks);

        if (employee.getUser() != null) {
            response.setUserId(employee.getUser().getId());
            response.setFullName(employee.getUser().getFullName());
            response.setEmail(employee.getUser().getEmail());
            if (employee.getUser().getRole() != null) {
                response.setRole(employee.getUser().getRole().getRoleName().name());
            }
        }
        if (employee.getDepartment() != null) {
            response.setDepartmentId(employee.getDepartment().getId());
            response.setDepartment(employee.getDepartment().getDepartmentName());
        }
        return response;
    }

    public EmployeeResponse toResponse(Employee employee) {
        return toResponse(employee, 0L, 0L);
    }
}
