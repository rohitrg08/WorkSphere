package com.worksphere.repository;

import com.worksphere.entity.Task;
import com.worksphere.enums.TaskPriority;
import com.worksphere.enums.TaskStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Data access repository for {@link Task} entities.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @EntityGraph(attributePaths = {"project", "project.manager", "assignedTo", "assignedTo.user", "createdBy"})
    Optional<Task> findWithDetailsById(Long id);

    long countByProjectId(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    @Query("""
            SELECT COUNT(t) FROM Task t
            WHERE t.project.id = :projectId
              AND t.dueDate < :today
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            """)
    long countOverdueByProjectId(@Param("projectId") Long projectId, @Param("today") LocalDate today);

    @Query("""
            SELECT COUNT(t) FROM Task t
            WHERE t.assignedTo.id = :employeeId
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            """)
    long countPendingByEmployeeId(@Param("employeeId") Long employeeId);

    @EntityGraph(attributePaths = {"project", "assignedTo", "assignedTo.user", "createdBy"})
    @Query("""
            SELECT t FROM Task t
            WHERE (:projectId IS NULL OR t.project.id = :projectId)
              AND (:assignedToId IS NULL OR t.assignedTo.id = :assignedToId)
              AND (:managerId IS NULL OR t.project.manager.id = :managerId)
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:overdueOnly = false OR (
                    t.dueDate < :today
                    AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
              ))
              AND (:search IS NULL OR :search = ''
                   OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Task> searchTasks(
            @Param("projectId") Long projectId,
            @Param("assignedToId") Long assignedToId,
            @Param("managerId") Long managerId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("overdueOnly") boolean overdueOnly,
            @Param("today") LocalDate today,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT t.status, COUNT(t) FROM Task t GROUP BY t.status")
    List<Object[]> countTasksGroupedByStatus();

    @Query("SELECT t.status, COUNT(t) FROM Task t WHERE t.project.manager.id = :managerId GROUP BY t.status")
    List<Object[]> countTasksGroupedByStatusForManager(@Param("managerId") Long managerId);

    @Query("SELECT t.status, COUNT(t) FROM Task t WHERE t.assignedTo.id = :employeeId GROUP BY t.status")
    List<Object[]> countTasksGroupedByStatusForEmployee(@Param("employeeId") Long employeeId);

    @Query("""
            SELECT COUNT(t) FROM Task t
            WHERE t.dueDate < :today
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            """)
    long countAllOverdue(@Param("today") LocalDate today);

    @Query("""
            SELECT COUNT(t) FROM Task t
            WHERE t.project.manager.id = :managerId
              AND t.dueDate < :today
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            """)
    long countOverdueForManager(@Param("managerId") Long managerId, @Param("today") LocalDate today);

    @Query("""
            SELECT COUNT(t) FROM Task t
            WHERE t.assignedTo.id = :employeeId
              AND t.dueDate < :today
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            """)
    long countOverdueForEmployee(@Param("employeeId") Long employeeId, @Param("today") LocalDate today);

    @EntityGraph(attributePaths = {"project"})
    @Query("""
            SELECT t FROM Task t
            WHERE t.project.manager.id = :managerId
              AND t.dueDate BETWEEN :today AND :untilDate
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            ORDER BY t.dueDate ASC
            """)
    List<Task> findUpcomingDeadlinesForManager(
            @Param("managerId") Long managerId,
            @Param("today") LocalDate today,
            @Param("untilDate") LocalDate untilDate
    );

    @EntityGraph(attributePaths = {"project"})
    @Query("""
            SELECT t FROM Task t
            WHERE t.assignedTo.id = :employeeId
              AND t.dueDate BETWEEN :today AND :untilDate
              AND t.status NOT IN (com.worksphere.enums.TaskStatus.COMPLETED, com.worksphere.enums.TaskStatus.CANCELLED)
            ORDER BY t.dueDate ASC
            """)
    List<Task> findUpcomingDeadlinesForEmployee(
            @Param("employeeId") Long employeeId,
            @Param("today") LocalDate today,
            @Param("untilDate") LocalDate untilDate
    );
}
