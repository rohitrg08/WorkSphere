package com.worksphere.mapper;

import com.worksphere.dto.response.ProjectMemberResponse;
import com.worksphere.dto.response.ProjectResponse;
import com.worksphere.entity.Employee;
import com.worksphere.entity.Project;
import com.worksphere.entity.ProjectMember;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Project} and {@link ProjectMember} entities to response DTOs.
 */
@Component
public class ProjectMapper {

    public ProjectResponse toResponse(
            Project project,
            long totalTasks,
            long completedTasks,
            List<ProjectMemberResponse> members
    ) {
        if (project == null) {
            return null;
        }
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setProjectName(project.getProjectName());
        response.setDescription(project.getDescription());
        response.setStartDate(project.getStartDate());
        response.setEndDate(project.getEndDate());
        response.setBudget(project.getBudget());
        response.setPriority(project.getPriority());
        response.setStatus(project.getStatus());
        response.setTotalTasks(totalTasks);
        response.setCompletedTasks(completedTasks);
        response.setCompletionPercentage(calculateCompletionPercentage(totalTasks, completedTasks));
        response.setMembers(members);
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());

        Employee manager = project.getManager();
        if (manager != null && manager.getUser() != null) {
            response.setManager(new ProjectResponse.ManagerSummary(
                    manager.getId(),
                    manager.getUser().getFullName(),
                    manager.getUser().getEmail()
            ));
        }
        return response;
    }

    public ProjectMemberResponse toMemberResponse(ProjectMember pm) {
        if (pm == null) {
            return null;
        }
        ProjectMemberResponse response = new ProjectMemberResponse();
        response.setAssignedAt(pm.getAssignedAt());
        Employee emp = pm.getEmployee();
        if (emp != null) {
            response.setEmployeeId(emp.getId());
            response.setEmployeeCode(emp.getEmployeeCode());
            response.setDesignation(emp.getDesignation());
            if (emp.getUser() != null) {
                response.setFullName(emp.getUser().getFullName());
                response.setEmail(emp.getUser().getEmail());
            }
        }
        return response;
    }

    private double calculateCompletionPercentage(long totalTasks, long completedTasks) {
        if (totalTasks <= 0) {
            return 0.0;
        }
        return Math.round((completedTasks * 1000.0) / totalTasks) / 10.0;
    }
}
