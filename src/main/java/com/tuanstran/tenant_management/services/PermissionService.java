package com.tuanstran.tenant_management.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tuanstran.tenant_management.dto.request.PermissionRequest;
import com.tuanstran.tenant_management.dto.response.PermissionResponse;
import com.tuanstran.tenant_management.entity.Permission;
import com.tuanstran.tenant_management.mapper.PermissionMapper;
import com.tuanstran.tenant_management.repository.PermissionRepository;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {

    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;

    public PermissionResponse createPermission(PermissionRequest request) {
        Permission permission = permissionMapper.toPermission(request);
        permission = permissionRepository.save(permission);

        return permissionMapper.permissionToPermissionResponse(permission);
    }

    public List<PermissionResponse> returnListPermission() {
        List<Permission> listPermission = permissionRepository.findAll();
        return permissionMapper.listToPermissionResponseList(listPermission);
    }

    public void deletePermission(String name) {
        permissionRepository.deleteById(name);
    }
}
