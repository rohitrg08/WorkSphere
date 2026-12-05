package com.worksphere.dto.request;

import com.worksphere.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for updating a task's workflow status ({@code PATCH /api/tasks/{id}/status}).
 */
public class TaskStatusUpdateRequest {

    @NotNull(message = "Task status is required")
    private TaskStatus status;

    public TaskStatusUpdateRequest() {
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
