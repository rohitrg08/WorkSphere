-- ============================================================
-- WorkSphere — Phase 3 SQL Verification & Sample Queries
-- Run in MySQL Workbench or MySQL CLI against worksphere_db
-- ============================================================

-- 1. Verify all 12 tables exist
SHOW TABLES;

-- 2. Verify seeded roles
SELECT id, role_name, description FROM roles ORDER BY id;

-- 3. Insert sample departments
INSERT INTO departments (department_name, description) VALUES
    ('Software Development', 'Designs, builds, and maintains software products'),
    ('Human Resources', 'Talent acquisition, onboarding, and employee relations'),
    ('Quality Assurance', 'Manual and automated software testing'),
    ('Finance', 'Budgeting, payroll, and financial reporting'),
    ('Marketing', 'Brand awareness, growth, and communications'),
    ('IT Support', 'Infrastructure, networking, and internal helpdesk')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 4. Verify foreign key constraints across schema
SELECT
    TABLE_NAME,
    CONSTRAINT_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'worksphere_db'
  AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME, CONSTRAINT_NAME;

-- 5. Employee count per department (matches DepartmentRepository JPQL)
SELECT
    d.department_name,
    COUNT(e.id) AS active_employee_count
FROM departments d
LEFT JOIN employees e
       ON e.department_id = d.id
      AND e.employment_status = 'ACTIVE'
GROUP BY d.id, d.department_name
ORDER BY d.department_name;

-- 6. Project completion percentage calculation (matches ProjectMapper logic)
SELECT
    p.id,
    p.project_name,
    p.status,
    COUNT(t.id) AS total_tasks,
    SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_tasks,
    ROUND(
        COALESCE(SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(t.id), 0), 0),
        1
    ) AS completion_percentage
FROM projects p
LEFT JOIN tasks t ON t.project_id = p.id
GROUP BY p.id, p.project_name, p.status;

-- 7. Overdue tasks report
SELECT
    t.id,
    t.title,
    p.project_name,
    u.full_name AS assigned_employee,
    t.priority,
    t.status,
    t.due_date
FROM tasks t
JOIN projects p ON t.project_id = p.id
LEFT JOIN employees e ON t.assigned_to = e.id
LEFT JOIN users u ON e.user_id = u.id
WHERE t.due_date < CURDATE()
  AND t.status NOT IN ('COMPLETED', 'CANCELLED')
ORDER BY t.due_date ASC;
