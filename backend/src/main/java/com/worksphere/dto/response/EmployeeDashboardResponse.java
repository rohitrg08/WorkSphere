package com.worksphere.dto.response;

import java.util.List;
import java.util.Map;

/**
 * Personal workload analytics payload for the Employee dashboard.
 */
public class EmployeeDashboardResponse {

    private long assignedProjects;
    private long totalTasks;
    private Map<String, Long> tasksByStatus;
    private long overdueTasks;
    private double completionPercentage;
    private List<ManagerDashboardResponse.DeadlineItem> upcomingDeadlines;
    private List<NotificationResponse> recentNotifications;

    public EmployeeDashboardResponse() {
    }

    public long getAssignedProjects() {
        return assignedProjects;
    }

    public void setAssignedProjects(long assignedProjects) {
        this.assignedProjects = assignedProjects;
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

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public List<ManagerDashboardResponse.DeadlineItem> getUpcomingDeadlines() {
        return upcomingDeadlines;
    }

    public void setUpcomingDeadlines(List<ManagerDashboardResponse.DeadlineItem> upcomingDeadlines) {
        this.upcomingDeadlines = upcomingDeadlines;
    }

    public List<NotificationResponse> getRecentNotifications() {
        return recentNotifications;
    }

    public void setRecentNotifications(List<NotificationResponse> recentNotifications) {
        this.recentNotifications = recentNotifications;
    }
}
