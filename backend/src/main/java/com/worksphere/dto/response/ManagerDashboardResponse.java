package com.worksphere.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Project-portfolio analytics payload for the Project Manager dashboard.
 */
public class ManagerDashboardResponse {

    private long assignedProjects;
    private long totalTeamMembers;
    private long totalTasks;
    private Map<String, Long> tasksByStatus;
    private long overdueTasks;
    private List<ProjectSummary> projectSummaries;
    private List<DeadlineItem> upcomingDeadlines;

    public ManagerDashboardResponse() {
    }

    public long getAssignedProjects() {
        return assignedProjects;
    }

    public void setAssignedProjects(long assignedProjects) {
        this.assignedProjects = assignedProjects;
    }

    public long getTotalTeamMembers() {
        return totalTeamMembers;
    }

    public void setTotalTeamMembers(long totalTeamMembers) {
        this.totalTeamMembers = totalTeamMembers;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Map<String, Long> getTasksByStatus() {
        return tasksByStatus;
    }

    public void setTasksByStatus(Map<String, Long> tasksByStatus) {
        this.tasksByStatus = tasksByStatus;
    }

    public long getOverdueTasks() {
        return overdueTasks;
    }

    public void setOverdueTasks(long overdueTasks) {
        this.overdueTasks = overdueTasks;
    }

    public List<ProjectSummary> getProjectSummaries() {
        return projectSummaries;
    }

    public void setProjectSummaries(List<ProjectSummary> projectSummaries) {
        this.projectSummaries = projectSummaries;
    }

    public List<DeadlineItem> getUpcomingDeadlines() {
        return upcomingDeadlines;
    }

    public void setUpcomingDeadlines(List<DeadlineItem> upcomingDeadlines) {
        this.upcomingDeadlines = upcomingDeadlines;
    }

    public static class ProjectSummary {
        private Long projectId;
        private String projectName;
        private double completionPercentage;
        private long totalTasks;
        private long overdueTasks;
        private LocalDate endDate;

        public ProjectSummary() {
        }

        public ProjectSummary(Long projectId, String projectName, double completionPercentage,
                              long totalTasks, long overdueTasks, LocalDate endDate) {
            this.projectId = projectId;
            this.projectName = projectName;
            this.completionPercentage = completionPercentage;
            this.totalTasks = totalTasks;
            this.overdueTasks = overdueTasks;
            this.endDate = endDate;
        }

        public Long getProjectId() {
            return projectId;
        }

        public void setProjectId(Long projectId) {
            this.projectId = projectId;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public double getCompletionPercentage() {
            return completionPercentage;
        }

        public void setCompletionPercentage(double completionPercentage) {
            this.completionPercentage = completionPercentage;
        }

        public long getTotalTasks() {
            return totalTasks;
        }

        public void setTotalTasks(long totalTasks) {
            this.totalTasks = totalTasks;
        }

        public long getOverdueTasks() {
            return overdueTasks;
        }

        public void setOverdueTasks(long overdueTasks) {
            this.overdueTasks = overdueTasks;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }
    }

    public static class DeadlineItem {
        private Long taskId;
        private String title;
        private LocalDate dueDate;
        private String project;

        public DeadlineItem() {
        }

        public DeadlineItem(Long taskId, String title, LocalDate dueDate, String project) {
            this.taskId = taskId;
            this.title = title;
            this.dueDate = dueDate;
            this.project = project;
        }

        public Long getTaskId() {
            return taskId;
        }

        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public String getProject() {
            return project;
        }

        public void setProject(String project) {
            this.project = project;
        }
    }
}
