-- ============================================================
-- WorkSphere Database Schema
-- MySQL 8.x
-- ============================================================
-- Run this script AFTER creating the database:
--   CREATE DATABASE worksphere_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   USE worksphere_db;
-- ============================================================

-- 1. ROLES
-- Stores the three application roles: ADMIN, PROJECT_MANAGER, EMPLOYEE
CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed default roles
INSERT INTO roles (role_name, description) VALUES
    ('ADMIN', 'Full system access — manages employees, departments, projects'),
    ('PROJECT_MANAGER', 'Manages assigned projects, team members, and tasks'),
    ('EMPLOYEE', 'Views and works on assigned tasks')
ON DUPLICATE KEY UPDATE description = VALUES(description);


-- 2. USERS
-- Authentication table — loaded by Spring Security on every request
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,          -- BCrypt hash
    role_id    BIGINT        NOT NULL,
    enabled    BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 3. DEPARTMENTS
CREATE TABLE IF NOT EXISTS departments (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100)  NOT NULL UNIQUE,
    description     VARCHAR(500),
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 4. EMPLOYEES
-- HR / profile data linked 1-to-1 with users
CREATE TABLE IF NOT EXISTS employees (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id           BIGINT       NOT NULL UNIQUE,
    employee_code     VARCHAR(20)  NOT NULL UNIQUE,
    phone             VARCHAR(20),
    department_id     BIGINT,
    designation       VARCHAR(100),
    joining_date      DATE,
    employment_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE, TERMINATED

    CONSTRAINT fk_employees_user       FOREIGN KEY (user_id)       REFERENCES users(id),
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments(id),
    INDEX idx_employees_department (department_id),
    INDEX idx_employees_status     (employment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 5. PROJECTS
CREATE TABLE IF NOT EXISTS projects (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(200)   NOT NULL,
    description  TEXT,
    manager_id   BIGINT,                                       -- FK to employees (the PM)
    start_date   DATE,
    end_date     DATE,
    budget       DECIMAL(15,2),
    priority     VARCHAR(20)    NOT NULL DEFAULT 'MEDIUM',     -- LOW, MEDIUM, HIGH, CRITICAL
    status       VARCHAR(20)    NOT NULL DEFAULT 'PLANNING',   -- PLANNING, ACTIVE, ON_HOLD, COMPLETED, CANCELLED
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id) REFERENCES employees(id),
    INDEX idx_projects_manager (manager_id),
    INDEX idx_projects_status  (status),
    INDEX idx_projects_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 6. PROJECT_MEMBERS  (Many-to-Many join table)
CREATE TABLE IF NOT EXISTS project_members (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id  BIGINT    NOT NULL,
    employee_id BIGINT    NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pm_project  FOREIGN KEY (project_id)  REFERENCES projects(id)  ON DELETE CASCADE,
    CONSTRAINT fk_pm_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT uk_project_member UNIQUE (project_id, employee_id),
    INDEX idx_pm_project  (project_id),
    INDEX idx_pm_employee (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 7. TASKS
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200)  NOT NULL,
    description TEXT,
    project_id  BIGINT        NOT NULL,
    assigned_to BIGINT,                                        -- FK to employees
    created_by  BIGINT        NOT NULL,                        -- FK to users (PM or Admin who created)
    priority    VARCHAR(20)   NOT NULL DEFAULT 'MEDIUM',       -- LOW, MEDIUM, HIGH, CRITICAL
    status      VARCHAR(20)   NOT NULL DEFAULT 'TODO',         -- TODO, IN_PROGRESS, IN_REVIEW, BLOCKED, COMPLETED, CANCELLED
    start_date  DATE,
    due_date    DATE,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_tasks_project  FOREIGN KEY (project_id)  REFERENCES projects(id)  ON DELETE CASCADE,
    CONSTRAINT fk_tasks_assignee FOREIGN KEY (assigned_to) REFERENCES employees(id),
    CONSTRAINT fk_tasks_creator  FOREIGN KEY (created_by)  REFERENCES users(id),
    INDEX idx_tasks_project  (project_id),
    INDEX idx_tasks_assignee (assigned_to),
    INDEX idx_tasks_status   (status),
    INDEX idx_tasks_due_date (due_date),
    INDEX idx_tasks_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 8. COMMENTS
CREATE TABLE IF NOT EXISTS comments (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id      BIGINT NOT NULL,
    user_id      BIGINT NOT NULL,
    comment_text TEXT   NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_comments_task FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_comments_task (task_id),
    INDEX idx_comments_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 9. NOTIFICATIONS
CREATE TABLE IF NOT EXISTS notifications (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id           BIGINT       NOT NULL,
    message           VARCHAR(500) NOT NULL,
    notification_type VARCHAR(50)  NOT NULL,     -- TASK_ASSIGNED, PROJECT_ASSIGNED, DEADLINE_APPROACHING, etc.
    is_read           BOOLEAN      NOT NULL DEFAULT FALSE,
    reference_id      BIGINT,                    -- ID of the related entity (task, project, etc.)
    reference_type    VARCHAR(50),               -- Entity type: TASK, PROJECT, COMMENT
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notifications_user    (user_id),
    INDEX idx_notifications_read    (user_id, is_read),
    INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 10. AUDIT_LOGS
CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    action      VARCHAR(100) NOT NULL,           -- CREATED, UPDATED, DELETED, LOGIN, LOGOUT
    entity_type VARCHAR(50)  NOT NULL,           -- USER, EMPLOYEE, PROJECT, TASK, etc.
    entity_id   BIGINT,
    details     TEXT,                             -- JSON or free-text description of the change
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_audit_user       (user_id),
    INDEX idx_audit_entity     (entity_type, entity_id),
    INDEX idx_audit_created    (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 11. REFRESH_TOKENS
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,     -- SHA-256 hash of the actual token
    expires_at TIMESTAMP    NOT NULL,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_refresh_user  (user_id),
    INDEX idx_refresh_expiry (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- 12. PASSWORD_RESET_TOKENS
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP    NOT NULL,
    used_at    TIMESTAMP    NULL,                -- NULL if not yet used
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_reset_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
