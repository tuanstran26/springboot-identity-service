package com.tuanstran.tenant_management.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.tuanstran.tenant_management.entity.Permission;
import com.tuanstran.tenant_management.dto.request.PermissionRequest;
import com.tuanstran.tenant_management.dto.response.PermissionResponse;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse permissionToPermissionResponse(Permission permission);
    List<PermissionResponse> listToPermissionResponseList(List<Permission> permissions);
}
