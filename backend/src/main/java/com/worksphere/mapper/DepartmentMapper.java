package com.worksphere.mapper;

import com.worksphere.dto.response.DepartmentResponse;
import com.worksphere.entity.Department;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Department} entities to {@link DepartmentResponse} DTOs.
 */
@Component
public class DepartmentMapper {

    public DepartmentResponse toResponse(Department department, long employeeCount) {
        if (department == null) {
            return null;
        }
        DepartmentResponse response = new DepartmentResponse();
        response.setId(department.getId());
        response.setDepartmentName(department.getDepartmentName());
        response.setDescription(department.getDescription());
        response.setEmployeeCount(employeeCount);
        response.setCreatedAt(department.getCreatedAt());
        return response;
    }
}
