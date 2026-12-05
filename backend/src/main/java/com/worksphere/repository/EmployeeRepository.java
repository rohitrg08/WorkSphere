package com.worksphere.repository;

import com.worksphere.entity.Employee;
import com.worksphere.enums.EmploymentStatus;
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
 * Data access repository for {@link Employee} entities.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Employee> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Employee> findWithDetailsById(Long id);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByDepartmentId(Long departmentId);

    long countByEmploymentStatus(EmploymentStatus status);

    long countByDepartmentId(Long departmentId);

    List<Employee> findByDepartmentId(Long departmentId);

    /**
     * Paginated employee search and filter query.
     * Uses EntityGraph to load user, role, and department without N+1 queries.
     */
    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    @Query("""
            SELECT e FROM Employee e
            JOIN e.user u
            LEFT JOIN e.department d
            WHERE (:departmentId IS NULL OR d.id = :departmentId)
              AND (:status IS NULL OR e.employmentStatus = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(e.designation) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Employee> searchEmployees(
            @Param("departmentId") Long departmentId,
            @Param("status") EmploymentStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
