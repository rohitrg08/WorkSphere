package com.worksphere.dto.response;

import java.util.List;
import java.util.Map;

/**
 * Organization-wide analytics payload for the Admin dashboard.
 */
public class AdminDashboardResponse {

    private long totalEmployees;
    private long activeEmployees;
    private long totalDepartments;
    private long totalProjects;
    private Map<String, Long> projectsByStatus;
    private long totalTasks;
    private Map<String, Long> tasksByStatus;
    private long overdueTasks;
    private List<DepartmentDistribution> employeesByDepartment;
    private List<ProjectResponse> recentProjects;

    public AdminDashboardResponse() {
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public long getActiveEmployees() {
        return activeEmployees;
    }

    public void setActiveEmployees(long activeEmployees) {
        this.activeEmployees = activeEmployees;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public void setTotalProjects(long totalProjects) {
        this.totalProjects = totalProjects;
    }

    public Map<String, Long> getProjectsByStatus() {
        return projectsByStatus;
    }

    public void setProjectsByStatus(Map<String, Long> projectsByStatus) {
        this.projectsByStatus = projectsByStatus;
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

    public List<DepartmentDistribution> getEmployeesByDepartment() {
        return employeesByDepartment;
    }

    public void setEmployeesByDepartment(List<DepartmentDistribution> employeesByDepartment) {
        this.employeesByDepartment = employeesByDepartment;
    }

    public List<ProjectResponse> getRecentProjects() {
        return recentProjects;
    }

    public void setRecentProjects(List<ProjectResponse> recentProjects) {
        this.recentProjects = recentProjects;
    }

    public static class DepartmentDistribution {
        private String department;
        private long count;

        public DepartmentDistribution() {
        }

        public DepartmentDistribution(String department, long count) {
            this.department = department;
            this.count = count;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }
    }
}
