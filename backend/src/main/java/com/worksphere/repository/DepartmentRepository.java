package com.worksphere.repository;

import com.worksphere.entity.Department;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Data access repository for {@link Department} entities.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByDepartmentNameIgnoreCase(String departmentName);

    boolean existsByDepartmentNameIgnoreCase(String departmentName);

    /**
     * Returns [departmentName, activeEmployeeCount] pairs for dashboard distribution charts
     * in a single aggregation query (avoids N+1 queries).
     */
    @Query("""
            SELECT d.departmentName, COUNT(e.id)
            FROM Department d
            LEFT JOIN d.employees e ON e.employmentStatus = com.worksphere.enums.EmploymentStatus.ACTIVE
            GROUP BY d.id, d.departmentName
            ORDER BY d.departmentName ASC
            """)
    List<Object[]> countActiveEmployeesByDepartment();
}
