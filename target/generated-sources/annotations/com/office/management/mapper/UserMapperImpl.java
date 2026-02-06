package com.office.management.mapper;

import com.office.management.dto.UserDTO;
import com.office.management.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-06T06:34:38+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.4 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Override
    public User toEntity(UserDTO.Request request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.passwordHash( request.getPassword() );
        user.username( request.getUsername() );
        user.email( request.getEmail() );
        user.role( request.getRole() );

        return user.build();
    }

    @Override
    public UserDTO.Response toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserDTO.Response.ResponseBuilder response = UserDTO.Response.builder();

        response.employee( employeeMapper.toResponse( user.getEmployee() ) );
        response.userId( user.getUserId() );
        response.username( user.getUsername() );
        response.email( user.getEmail() );
        response.role( user.getRole() );
        response.status( user.getStatus() );
        response.lastLogin( user.getLastLogin() );
        response.createdAt( user.getCreatedAt() );
        response.updatedAt( user.getUpdatedAt() );

        return response.build();
    }

    @Override
    public void updateEntityFromDto(UserDTO.Update dto, User user) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getEmail() != null ) {
            user.setEmail( dto.getEmail() );
        }
        if ( dto.getRole() != null ) {
            user.setRole( dto.getRole() );
        }
    }
}
