package com.office.management.mapper;

import com.office.management.dto.EmployeeDTO;
import com.office.management.entity.Employee;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-06T06:34:38+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.4 (Oracle Corporation)"
)
@Component
public class EmployeeMapperImpl implements EmployeeMapper {

    @Override
    public Employee toEntity(EmployeeDTO.Request request) {
        if ( request == null ) {
            return null;
        }

        Employee.EmployeeBuilder employee = Employee.builder();

        employee.employeeCode( request.getEmployeeCode() );
        employee.firstName( request.getFirstName() );
        employee.lastName( request.getLastName() );
        employee.email( request.getEmail() );
        employee.phoneNumber( request.getPhoneNumber() );
        employee.dateOfBirth( request.getDateOfBirth() );
        employee.dateOfJoining( request.getDateOfJoining() );
        employee.department( request.getDepartment() );
        employee.designation( request.getDesignation() );
        employee.status( request.getStatus() );

        return employee.build();
    }

    @Override
    public EmployeeDTO.Response toResponse(Employee employee) {
        if ( employee == null ) {
            return null;
        }

        EmployeeDTO.Response.ResponseBuilder response = EmployeeDTO.Response.builder();

        response.reportingManager( toManagerInfo( employee.getReportingManager() ) );
        response.employeeId( employee.getEmployeeId() );
        response.employeeCode( employee.getEmployeeCode() );
        response.firstName( employee.getFirstName() );
        response.lastName( employee.getLastName() );
        response.email( employee.getEmail() );
        response.phoneNumber( employee.getPhoneNumber() );
        response.dateOfBirth( employee.getDateOfBirth() );
        response.dateOfJoining( employee.getDateOfJoining() );
        response.department( employee.getDepartment() );
        response.designation( employee.getDesignation() );
        response.status( employee.getStatus() );
        response.createdAt( employee.getCreatedAt() );
        response.updatedAt( employee.getUpdatedAt() );

        response.fullName( employee.getFullName() );

        return response.build();
    }

    @Override
    public void updateEntityFromDto(EmployeeDTO.Update dto, Employee employee) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getFirstName() != null ) {
            employee.setFirstName( dto.getFirstName() );
        }
        if ( dto.getLastName() != null ) {
            employee.setLastName( dto.getLastName() );
        }
        if ( dto.getEmail() != null ) {
            employee.setEmail( dto.getEmail() );
        }
        if ( dto.getPhoneNumber() != null ) {
            employee.setPhoneNumber( dto.getPhoneNumber() );
        }
        if ( dto.getDateOfBirth() != null ) {
            employee.setDateOfBirth( dto.getDateOfBirth() );
        }
        if ( dto.getDepartment() != null ) {
            employee.setDepartment( dto.getDepartment() );
        }
        if ( dto.getDesignation() != null ) {
            employee.setDesignation( dto.getDesignation() );
        }
    }
}
