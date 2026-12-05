package com.worksphere.repository;

import com.worksphere.entity.ProjectMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Data access repository for {@link ProjectMember} join entities.
 */
@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    boolean existsByProjectIdAndEmployeeId(Long projectId, Long employeeId);

    Optional<ProjectMember> findByProjectIdAndEmployeeId(Long projectId, Long employeeId);

    @EntityGraph(attributePaths = {"employee", "employee.user", "employee.department"})
    List<ProjectMember> findByProjectId(Long projectId);

    long countByEmployeeId(Long employeeId);

    @Query("""
            SELECT COUNT(DISTINCT pm.employee.id)
            FROM ProjectMember pm
            WHERE pm.project.manager.id = :managerId
            """)
    long countDistinctTeamMembersByManagerId(@Param("managerId") Long managerId);
}
