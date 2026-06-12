package com.tuanstran.tenant_management.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.tuanstran.tenant_management.entity.User;
import com.tuanstran.tenant_management.dto.request.UserCreationRequest;
import com.tuanstran.tenant_management.dto.request.UserUpdateRequest;
import com.tuanstran.tenant_management.dto.response.UserResponse;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreationRequest userCreationRequest);

    UserResponse userMapToUserResponse(User user);

    List<UserResponse> listUserMapToListUserResponse(List<User> user);


       @Mapping(target = "roles", ignore = true)
    User toUpdateUser(@MappingTarget User user, UserUpdateRequest userUpdateRequest);
}
