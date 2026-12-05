package com.worksphere.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * Request payload for reassigning a task to an employee ({@code PATCH /api/tasks/{id}/assign}).
 */
public class TaskAssignRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    public TaskAssignRequest() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}
