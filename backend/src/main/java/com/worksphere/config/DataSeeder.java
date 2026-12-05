package com.worksphere.config;

import com.worksphere.entity.Department;
import com.worksphere.entity.Employee;
import com.worksphere.entity.Role;
import com.worksphere.entity.User;
import com.worksphere.enums.EmploymentStatus;
import com.worksphere.enums.RoleName;
import com.worksphere.repository.DepartmentRepository;
import com.worksphere.repository.EmployeeRepository;
import com.worksphere.repository.RoleRepository;
import com.worksphere.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotent startup seeder ensuring required {@link Role} records exist and optionally
 * creating an initial Admin account + default departments in development.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(
            RoleRepository roleRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.enabled:true}") boolean seedEnabled,
            @Value("${app.seed.admin-email:admin@worksphere.dev}") String adminEmail,
            @Value("${app.seed.admin-password:Admin@12345}") String adminPassword
    ) {
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        if (!seedEnabled) {
            return;
        }
        Department engineeringDept = seedDefaultDepartments();
        seedDefaultAdmin(engineeringDept);
    }

    private void seedRoles() {
        ensureRole(RoleName.ADMIN, "Full system access — manages employees, departments, projects");
        ensureRole(RoleName.PROJECT_MANAGER, "Manages assigned projects, team members, and tasks");
        ensureRole(RoleName.EMPLOYEE, "Views and works on assigned tasks");
    }

    private void ensureRole(RoleName roleName, String description) {
        if (roleRepository.findByRoleName(roleName).isEmpty()) {
            roleRepository.save(new Role(roleName, description));
            log.info("Seeded role: {}", roleName);
        }
    }

    private Department seedDefaultDepartments() {
        List<String[]> defaults = List.of(
                new String[]{"Software Development", "Designs, builds, and maintains software products"},
                new String[]{"Human Resources", "Talent acquisition, onboarding, and employee relations"},
                new String[]{"Quality Assurance", "Manual and automated software testing"},
                new String[]{"Finance", "Budgeting, payroll, and financial reporting"},
                new String[]{"Marketing", "Brand awareness, growth, and communications"},
                new String[]{"IT Support", "Infrastructure, networking, and internal helpdesk"}
        );

        Department primary = null;
        for (String[] entry : defaults) {
            Department dept = departmentRepository.findByDepartmentNameIgnoreCase(entry[0])
                    .orElseGet(() -> {
                        Department created = new Department();
                        created.setDepartmentName(entry[0]);
                        created.setDescription(entry[1]);
                        return departmentRepository.save(created);
                    });
            if (primary == null) {
                primary = dept;
            }
        }
        return primary;
    }

    private void seedDefaultAdmin(Department defaultDepartment) {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        Role adminRole = roleRepository.findByRoleName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role not initialized"));

        User adminUser = new User();
        adminUser.setFullName("System Administrator");
        adminUser.setEmail(adminEmail);
        adminUser.setPassword(passwordEncoder.encode(adminPassword));
        adminUser.setRole(adminRole);
        adminUser.setEnabled(true);
        User savedUser = userRepository.save(adminUser);

        Employee adminEmployee = new Employee();
        adminEmployee.setUser(savedUser);
        adminEmployee.setEmployeeCode("EMP0001");
        adminEmployee.setDepartment(defaultDepartment);
        adminEmployee.setDesignation("System Administrator");
        adminEmployee.setJoiningDate(LocalDate.now());
        adminEmployee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        employeeRepository.save(adminEmployee);

        log.info("Seeded initial ADMIN account: {}", adminEmail);
    }
}
