package com.worksphere.service;

import com.worksphere.dto.request.DepartmentRequest;
import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.DepartmentResponse;
import com.worksphere.dto.response.EmployeeResponse;
import java.util.List;

/**
 * Service for managing organizational departments.
 */
public interface DepartmentService {

    DepartmentResponse createDepartment(DepartmentRequest request, String actorEmail);

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(Long id);

    List<EmployeeResponse> getDepartmentEmployees(Long departmentId);

    DepartmentResponse updateDepartment(Long id, DepartmentRequest request, String actorEmail);

    ApiMessageResponse deleteDepartment(Long id, String actorEmail);
}
