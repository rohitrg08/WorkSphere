package com.worksphere.mapper;

import com.worksphere.dto.response.TaskResponse;
import com.worksphere.entity.Employee;
import com.worksphere.entity.Task;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Task} entities to {@link TaskResponse} DTOs.
 */
@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setStatus(task.getStatus());
        response.setStartDate(task.getStartDate());
        response.setDueDate(task.getDueDate());
        response.setOverdue(task.isOverdue());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        if (task.getProject() != null) {
            response.setProjectId(task.getProject().getId());
            response.setProjectName(task.getProject().getProjectName());
        }
        if (task.getCreatedBy() != null) {
            response.setCreatedByName(task.getCreatedBy().getFullName());
        }
        Employee assignee = task.getAssignedTo();
        if (assignee != null && assignee.getUser() != null) {
            response.setAssignedTo(new TaskResponse.AssigneeSummary(
                    assignee.getId(),
                    assignee.getUser().getFullName(),
                    assignee.getUser().getEmail()
            ));
        }
        return response;
    }
}
