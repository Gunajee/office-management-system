package com.office.management.service;

import com.office.management.dto.EmployeeDTO;
import com.office.management.entity.Employee;
import com.office.management.entity.EmployeeStatus;
import com.office.management.exception.DuplicateResourceException;
import com.office.management.exception.InvalidRequestException;
import com.office.management.exception.ResourceNotFoundException;
import com.office.management.mapper.EmployeeMapper;
import com.office.management.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Transactional
    public EmployeeDTO.Response createEmployee(EmployeeDTO.Request request) {
        log.info("Creating new employee with email: {}", request.getEmail());

        // Validate unique constraints
        if (request.getEmployeeCode() != null && 
            employeeRepository.existsByEmployeeCode(request.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee", "employeeCode", request.getEmployeeCode());
        }

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", request.getEmail());
        }

        // Create employee entity
        Employee employee = employeeMapper.toEntity(request);

        // Set reporting manager if provided
        if (request.getReportingManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getReportingManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Manager", "id", request.getReportingManagerId()));
            
            // Validate manager is active
            if (manager.getStatus() != EmployeeStatus.ACTIVE) {
                throw new InvalidRequestException("Cannot assign an inactive manager");
            }
            
            employee.setReportingManager(manager);
        }

        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Employee created successfully with ID: {}", savedEmployee.getEmployeeId());

        return employeeMapper.toResponse(savedEmployee);
    }

    @Transactional
    public EmployeeDTO.Response updateEmployee(UUID employeeId, EmployeeDTO.Update request) {
        log.info("Updating employee with ID: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        // Validate email uniqueness if changed
        if (request.getEmail() != null && !request.getEmail().equals(employee.getEmail())) {
            if (employeeRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("Employee", "email", request.getEmail());
            }
        }

        // Update fields
        employeeMapper.updateEntityFromDto(request, employee);

        // Update reporting manager if provided
        if (request.getReportingManagerId() != null) {
            if (request.getReportingManagerId().equals(employeeId)) {
                throw new InvalidRequestException("Employee cannot be their own manager");
            }

            Employee manager = employeeRepository.findById(request.getReportingManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Manager", "id", request.getReportingManagerId()));
            
            if (manager.getStatus() != EmployeeStatus.ACTIVE) {
                throw new InvalidRequestException("Cannot assign an inactive manager");
            }
            
            employee.setReportingManager(manager);
        }

        Employee updatedEmployee = employeeRepository.save(employee);
        log.info("Employee updated successfully: {}", employeeId);

        return employeeMapper.toResponse(updatedEmployee);
    }

    @Transactional
    public EmployeeDTO.Response updateEmployeeStatus(UUID employeeId, EmployeeStatus status) {
        log.info("Updating employee status: {} to {}", employeeId, status);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        employee.setStatus(status);
        Employee updatedEmployee = employeeRepository.save(employee);

        log.info("Employee status updated successfully: {}", employeeId);
        return employeeMapper.toResponse(updatedEmployee);
    }

    @Transactional
    public void assignReportingManager(UUID employeeId, UUID managerId) {
        log.info("Assigning manager {} to employee {}", managerId, employeeId);

        if (employeeId.equals(managerId)) {
            throw new InvalidRequestException("Employee cannot be their own manager");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        Employee manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", managerId));

        if (manager.getStatus() != EmployeeStatus.ACTIVE) {
            throw new InvalidRequestException("Cannot assign an inactive manager");
        }

        employee.setReportingManager(manager);
        employeeRepository.save(employee);

        log.info("Manager assigned successfully");
    }

    @Transactional(readOnly = true)
    public EmployeeDTO.Response getEmployeeById(UUID employeeId) {
        log.debug("Fetching employee by ID: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        return employeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeDTO.Response getEmployeeByCode(String employeeCode) {
        log.debug("Fetching employee by code: {}", employeeCode);

        Employee employee = employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "employeeCode", employeeCode));

        return employeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> getAllEmployees() {
        log.debug("Fetching all employees");

        return employeeRepository.findAll().stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<EmployeeDTO.Response> getAllEmployees(Pageable pageable) {
        log.debug("Fetching employees with pagination: {}", pageable);

        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> getEmployeesByStatus(EmployeeStatus status) {
        log.debug("Fetching employees by status: {}", status);

        return employeeRepository.findByStatus(status).stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> getEmployeesByDepartment(String department) {
        log.debug("Fetching employees by department: {}", department);

        return employeeRepository.findByDepartment(department).stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> getEmployeesByManager(UUID managerId) {
        log.debug("Fetching employees by manager ID: {}", managerId);

        // Verify manager exists
        employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", managerId));

        return employeeRepository.findByReportingManagerId(managerId).stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> searchEmployees(String searchTerm) {
        log.debug("Searching employees with term: {}", searchTerm);

        return employeeRepository.searchEmployees(searchTerm).stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeDTO.Response> filterEmployees(String department, EmployeeStatus status) {
        log.debug("Filtering employees - Department: {}, Status: {}", department, status);

        if (department != null && status != null) {
            return employeeRepository.findByDepartmentAndStatus(department, status).stream()
                    .map(employeeMapper::toResponse)
                    .collect(Collectors.toList());
        } else if (department != null) {
            return getEmployeesByDepartment(department);
        } else if (status != null) {
            return getEmployeesByStatus(status);
        } else {
            return getAllEmployees();
        }
    }

    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        log.debug("Fetching all departments");
        return employeeRepository.findAllDepartments();
    }

    @Transactional(readOnly = true)
    public long getEmployeeCount() {
        return employeeRepository.count();
    }

    @Transactional(readOnly = true)
    public long getEmployeeCountByDepartment(String department) {
        return employeeRepository.countByDepartment(department);
    }

    @Transactional
    public void deleteEmployee(UUID employeeId) {
        log.info("Deleting employee: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        // Check if employee has subordinates
        List<Employee> subordinates = employeeRepository.findByReportingManagerId(employeeId);
        if (!subordinates.isEmpty()) {
            throw new InvalidRequestException(
                "Cannot delete employee with active subordinates. Please reassign them first.");
        }

        employeeRepository.delete(employee);
        log.info("Employee deleted successfully: {}", employeeId);
    }
}
