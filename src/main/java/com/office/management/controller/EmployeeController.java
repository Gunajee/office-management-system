package com.office.management.controller;

import com.office.management.dto.EmployeeDTO;
import com.office.management.entity.EmployeeStatus;
import com.office.management.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeDTO.Response> createEmployee(
            @Valid @RequestBody EmployeeDTO.Request request) {
        log.info("POST /api/employees - Creating new employee");
        EmployeeDTO.Response response = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmployeeDTO.Response> updateEmployee(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeDTO.Update request) {
        log.info("PUT /api/employees/{} - Updating employee", id);
        EmployeeDTO.Response response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmployeeDTO.Response> updateEmployeeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeDTO.StatusUpdate request) {
        log.info("PATCH /api/employees/{}/status - Updating status to {}", id, request.getStatus());
        EmployeeDTO.Response response = employeeService.updateEmployeeStatus(id, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/manager/{managerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, String>> assignManager(
            @PathVariable UUID id, @PathVariable UUID managerId) {
        log.info("PUT /api/employees/{}/manager/{} - Assigning manager", id, managerId);
        employeeService.assignReportingManager(id, managerId);
        return ResponseEntity.ok(Map.of("message", "Manager assigned successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<EmployeeDTO.Response> getEmployeeById(
            @PathVariable UUID id) {
        log.info("GET /api/employees/{} - Fetching employee", id);
        EmployeeDTO.Response response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<EmployeeDTO.Response> getEmployeeByCode(
            @PathVariable String code) {
        log.info("GET /api/employees/code/{} - Fetching employee", code);
        EmployeeDTO.Response response = employeeService.getEmployeeByCode(code);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<?> getAllEmployees(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false, defaultValue = "firstName") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir) {
        
        log.info("GET /api/employees - Fetching employees");

        if (page != null && size != null) {
            Sort sort = sortDir.equalsIgnoreCase("DESC") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<EmployeeDTO.Response> response = employeeService.getAllEmployees(pageable);
            return ResponseEntity.ok(response);
        } else {
            List<EmployeeDTO.Response> response = employeeService.getAllEmployees();
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<EmployeeDTO.Response>> getEmployeesByStatus(
           @PathVariable EmployeeStatus status) {
        log.info("GET /api/employees/status/{} - Fetching employees", status);
        List<EmployeeDTO.Response> response = employeeService.getEmployeesByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<EmployeeDTO.Response>> getEmployeesByDepartment(
           @PathVariable String department) {
        log.info("GET /api/employees/department/{} - Fetching employees", department);
        List<EmployeeDTO.Response> response = employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/manager/{managerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<EmployeeDTO.Response>> getEmployeesByManager(
            @PathVariable UUID managerId) {
        log.info("GET /api/employees/manager/{} - Fetching employees", managerId);
        List<EmployeeDTO.Response> response = employeeService.getEmployeesByManager(managerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<List<EmployeeDTO.Response>> searchEmployees(String query) {
        log.info("GET /api/employees/search?query={} - Searching employees", query);
        List<EmployeeDTO.Response> response = employeeService.searchEmployees(query);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<EmployeeDTO.Response>> filterEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) EmployeeStatus status) {
        log.info("GET /api/employees/filter - Filtering employees");
        List<EmployeeDTO.Response> response = employeeService.filterEmployees(department, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<String>> getAllDepartments() {
        log.info("GET /api/employees/departments - Fetching all departments");
        List<String> response = employeeService.getAllDepartments();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Long>> getEmployeeCount() {
        log.info("GET /api/employees/count - Getting employee count");
        long count = employeeService.getEmployeeCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteEmployee(@PathVariable UUID id) {
        log.info("DELETE /api/employees/{} - Deleting employee", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
    }
}
