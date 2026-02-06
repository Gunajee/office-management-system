package com.office.management.mapper;

import com.office.management.dto.EmployeeDTO;
import com.office.management.entity.Employee;
import org.mapstruct.*;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmployeeMapper {

    @Mapping(target = "reportingManager", ignore = true)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Employee toEntity(EmployeeDTO.Request request);

    @Mapping(target = "fullName", expression = "java(employee.getFullName())")
    @Mapping(target = "reportingManager", source = "reportingManager", qualifiedByName = "toManagerInfo")
    EmployeeDTO.Response toResponse(Employee employee);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "reportingManager", ignore = true)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "employeeCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dateOfJoining", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(EmployeeDTO.Update dto, @MappingTarget Employee employee);

    @Named("toManagerInfo")
    default EmployeeDTO.ManagerInfo toManagerInfo(Employee manager) {
        if (manager == null) {
            return null;
        }
        return EmployeeDTO.ManagerInfo.builder()
                .employeeId(manager.getEmployeeId())
                .employeeCode(manager.getEmployeeCode())
                .fullName(manager.getFullName())
                .email(manager.getEmail())
                .designation(manager.getDesignation())
                .build();
    }
}
