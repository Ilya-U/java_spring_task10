package com.example.springbootsimpletasktracker.mapper;

import com.example.springbootsimpletasktracker.entity.User;
import com.example.springbootsimpletasktracker.web.model.request.UpsertUserRequest;
import com.example.springbootsimpletasktracker.web.model.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;


@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    User requestToUser(UpsertUserRequest request);

    
    UserResponse userToResponse(User user);
}