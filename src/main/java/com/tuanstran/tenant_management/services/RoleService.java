package com.tuanstran.tenant_management.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.tuanstran.tenant_management.dto.request.RoleRequest;
import com.tuanstran.tenant_management.dto.response.RoleResponse;
import com.tuanstran.tenant_management.entity.Permission;
import com.tuanstran.tenant_management.entity.Role;
import com.tuanstran.tenant_management.mapper.RoleMapper;
import com.tuanstran.tenant_management.repository.PermissionRepository;
import com.tuanstran.tenant_management.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    public RoleResponse createRole(RoleRequest request) {
        Role role = roleMapper.toRole(request);
        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));
        role = roleRepository.save(role);

        return roleMapper.roleToRoleResponse(role);
    }

    public List<RoleResponse> returnListRole() {
        List<Role> listRole = roleRepository.findAll();
        return roleMapper.listToRoleResponseList(listRole);
    }

    public void deleteRole(String name) {
        roleRepository.deleteById(name);
    }

    public RoleResponse updateRole(RoleRequest request){
        Role role = roleRepository.findById(request.getName()).orElseThrow(()-> new RuntimeException("Role not found"));
        Set<Permission> permissions = new HashSet<>(permissionRepository.findAllById(request.getPermissions()));
        role.setPermissions(permissions);
        role = roleRepository.save(role);
        return roleMapper.roleToRoleResponse(role);
    }
}
