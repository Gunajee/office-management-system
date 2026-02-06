package com.office.management.config;


import com.office.management.entity.*;
import com.office.management.repository.EmployeeRepository;
import com.office.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (userRepository.count() == 0) {
                log.info("Initializing sample data...");

                // Create Admin Employee
                Employee adminEmployee = Employee.builder()
                        .employeeCode("EMP001")
                        .firstName("Admin")
                        .lastName("User")
                        .email("admin@zenfuture.in")
                        .phoneNumber("1234567890")
                        .dateOfBirth(LocalDate.of(1990, 1, 1))
                        .dateOfJoining(LocalDate.of(2020, 1, 1))
                        .department("IT")
                        .designation("System Administrator")
                        .status(EmployeeStatus.ACTIVE)
                        .build();
                adminEmployee = employeeRepository.save(adminEmployee);

                // Create Admin User
                User adminUser = User.builder()
                        .username("admin")
                        .passwordHash(passwordEncoder.encode("Admin@123"))
                        .email("admin@zenfuture.in")
                        .role(Role.ADMIN)
                        .status(UserStatus.ACTIVE)
                        .employee(adminEmployee)
                        .build();
                userRepository.save(adminUser);

                // Create Manager Employee
                Employee managerEmployee = Employee.builder()
                        .employeeCode("EMP002")
                        .firstName("Manager")
                        .lastName("User")
                        .email("manager@zenfuture.com")
                        .phoneNumber("1234567891")
                        .dateOfBirth(LocalDate.of(1985, 5, 15))
                        .dateOfJoining(LocalDate.of(2021, 3, 1))
                        .department("Sales")
                        .designation("Sales Manager")
                        .status(EmployeeStatus.ACTIVE)
                        .reportingManager(adminEmployee)
                        .build();
                managerEmployee = employeeRepository.save(managerEmployee);

                // Create Manager User
                User managerUser = User.builder()
                        .username("manager")
                        .passwordHash(passwordEncoder.encode("Manager@123"))
                        .email("manager@zenfuture.com")
                        .role(Role.MANAGER)
                        .status(UserStatus.ACTIVE)
                        .employee(managerEmployee)
                        .build();
                userRepository.save(managerUser);

                // Create Employee
                Employee employee = Employee.builder()
                        .employeeCode("EMP003")
                        .firstName("Employee")
                        .lastName("User")
                        .email("employee@zenfuture.com")
                        .phoneNumber("1234567892")
                        .dateOfBirth(LocalDate.of(1995, 8, 20))
                        .dateOfJoining(LocalDate.of(2022, 6, 15))
                        .department("Sales")
                        .designation("Sales Executive")
                        .status(EmployeeStatus.ACTIVE)
                        .reportingManager(managerEmployee)
                        .build();
                employee = employeeRepository.save(employee);

                // Create Employee User
                User employeeUser = User.builder()
                        .username("employee")
                        .passwordHash(passwordEncoder.encode("Employee@123"))
                        .email("employee@zenfuture.com")
                        .role(Role.EMPLOYEE)
                        .status(UserStatus.ACTIVE)
                        .employee(employee)
                        .build();
                userRepository.save(employeeUser);

                // Create additional employees without user accounts
                Employee emp4 = Employee.builder()
                        .employeeCode("EMP004")
                        .firstName("Tony")
                        .lastName("Stark")
                        .email("tony.stark@zenfuture.com")
                        .phoneNumber("1234567893")
                        .dateOfBirth(LocalDate.of(1992, 3, 10))
                        .dateOfJoining(LocalDate.of(2023, 1, 10))
                        .department("IT")
                        .designation("Software Developer")
                        .status(EmployeeStatus.ACTIVE)
                        .reportingManager(adminEmployee)
                        .build();
                employeeRepository.save(emp4);

                Employee emp5 = Employee.builder()
                        .employeeCode("EMP005")
                        .firstName("Natasha")
                        .lastName("Romanoff")
                        .email("natasha.r@zenfuture.com")
                        .phoneNumber("1234567894")
                        .dateOfBirth(LocalDate.of(1988, 11, 25))
                        .dateOfJoining(LocalDate.of(2021, 9, 1))
                        .department("HR")
                        .designation("HR Manager")
                        .status(EmployeeStatus.ACTIVE)
                        .build();
                employeeRepository.save(emp5);

                log.info("Sample data initialized successfully!");
                log.info("=".repeat(60));
                log.info("DEFAULT USERS:");
                log.info("Admin - username: admin, password: Admin@123");
                log.info("Manager - username: manager, password: Manager@123");
                log.info("Employee - username: employee, password: Employee@123");
                log.info("=".repeat(60));
            }
        };
    }
}

