package com.worksphere.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * Request payload for adding an employee to a project.
 */
public class ProjectMemberRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    public ProjectMemberRequest() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}
