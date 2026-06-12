package com.tuanstran.tenant_management.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.tuanstran.tenant_management.dto.request.RoleRequest;
import com.tuanstran.tenant_management.dto.response.RoleResponse;
import com.tuanstran.tenant_management.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse roleToRoleResponse(Role role);

    List<RoleResponse> listToRoleResponseList(List<Role> roles);
}
