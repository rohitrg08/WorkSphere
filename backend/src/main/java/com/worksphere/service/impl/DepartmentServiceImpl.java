package com.worksphere.service.impl;

import com.worksphere.dto.request.DepartmentRequest;
import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.DepartmentResponse;
import com.worksphere.dto.response.EmployeeResponse;
import com.worksphere.entity.Department;
import com.worksphere.entity.User;
import com.worksphere.exception.BadRequestException;
import com.worksphere.exception.DuplicateResourceException;
import com.worksphere.exception.ResourceNotFoundException;
import com.worksphere.mapper.DepartmentMapper;
import com.worksphere.mapper.EmployeeMapper;
import com.worksphere.repository.DepartmentRepository;
import com.worksphere.repository.EmployeeRepository;
import com.worksphere.repository.UserRepository;
import com.worksphere.service.AuditLogService;
import com.worksphere.service.DepartmentService;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link DepartmentService}.
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;
    private final AuditLogService auditLogService;

    public DepartmentServiceImpl(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            DepartmentMapper departmentMapper,
            EmployeeMapper employeeMapper,
            AuditLogService auditLogService
    ) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request, String actorEmail) {
        String name = request.getDepartmentName().trim();
        if (departmentRepository.existsByDepartmentNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Department '" + name + "' already exists");
        }

        Department department = new Department();
        department.setDepartmentName(name);
        department.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        Department saved = departmentRepository.save(department);

        User actor = userRepository.findByEmail(actorEmail).orElse(null);
        auditLogService.log(actor, "CREATED", "DEPARTMENT", saved.getId(), "Created department " + saved.getDepartmentName());

        return departmentMapper.toResponse(saved, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll(Sort.by(Sort.Direction.ASC, "departmentName")).stream()
                .map(dept -> departmentMapper.toResponse(dept, employeeRepository.countByDepartmentId(dept.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        Department dept = findDepartment(id);
        long count = employeeRepository.countByDepartmentId(id);
        return departmentMapper.toResponse(dept, count);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getDepartmentEmployees(Long departmentId) {
        findDepartment(departmentId);
        return employeeRepository.findByDepartmentId(departmentId).stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request, String actorEmail) {
        Department dept = findDepartment(id);
        String newName = request.getDepartmentName().trim();

        departmentRepository.findByDepartmentNameIgnoreCase(newName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Department '" + newName + "' already exists");
                });

        dept.setDepartmentName(newName);
        dept.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        Department saved = departmentRepository.save(dept);

        User actor = userRepository.findByEmail(actorEmail).orElse(null);
        auditLogService.log(actor, "UPDATED", "DEPARTMENT", saved.getId(), "Updated department " + saved.getDepartmentName());

        return departmentMapper.toResponse(saved, employeeRepository.countByDepartmentId(id));
    }

    @Override
    @Transactional
    public ApiMessageResponse deleteDepartment(Long id, String actorEmail) {
        Department dept = findDepartment(id);
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BadRequestException("Cannot delete department '" + dept.getDepartmentName()
                    + "' while employees are assigned to it");
        }
        departmentRepository.delete(dept);

        User actor = userRepository.findByEmail(actorEmail).orElse(null);
        auditLogService.log(actor, "DELETED", "DEPARTMENT", id, "Deleted department " + dept.getDepartmentName());

        return new ApiMessageResponse("Department deleted successfully");
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }
}
