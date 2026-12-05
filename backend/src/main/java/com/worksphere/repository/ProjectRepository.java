package com.worksphere.repository;

import com.worksphere.entity.Project;
import com.worksphere.enums.ProjectPriority;
import com.worksphere.enums.ProjectStatus;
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
 * Data access repository for {@link Project} entities.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = {"manager", "manager.user"})
    Optional<Project> findWithManagerById(Long id);

    long countByManagerId(Long managerId);

    @EntityGraph(attributePaths = {"manager", "manager.user"})
    List<Project> findByManagerId(Long managerId);

    @EntityGraph(attributePaths = {"manager", "manager.user"})
    @Query("""
            SELECT p FROM Project p
            WHERE (:status IS NULL OR p.status = :status)
              AND (:priority IS NULL OR p.priority = :priority)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(p.projectName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Project> searchProjects(
            @Param("status") ProjectStatus status,
            @Param("priority") ProjectPriority priority,
            @Param("search") String search,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"manager", "manager.user"})
    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members pm
            WHERE (p.manager.id = :employeeId OR pm.employee.id = :employeeId)
              AND (:status IS NULL OR p.status = :status)
              AND (:priority IS NULL OR p.priority = :priority)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(p.projectName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Project> searchProjectsForEmployee(
            @Param("employeeId") Long employeeId,
            @Param("status") ProjectStatus status,
            @Param("priority") ProjectPriority priority,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countProjectsGroupedByStatus();
}
