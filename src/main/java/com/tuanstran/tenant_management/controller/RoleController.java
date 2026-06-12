package com.tuanstran.tenant_management.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tuanstran.tenant_management.dto.request.RoleRequest;
import com.tuanstran.tenant_management.dto.response.ApiResponse;
import com.tuanstran.tenant_management.dto.response.RoleResponse;
import com.tuanstran.tenant_management.services.RoleService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {

    RoleService roleService;

    @PostMapping("/create")
    ApiResponse<RoleResponse> createRole(@RequestBody RoleRequest request) {
        ApiResponse<RoleResponse> apiResponse = new ApiResponse<>();
        RoleResponse response = roleService.createRole(request);
        apiResponse.setResult(response);
        apiResponse.setMessage("Permission created successfully");
        return apiResponse;
    }

    @GetMapping("/get-all")
    ApiResponse<List<RoleResponse>> returnRoleList() {
        ApiResponse<List<RoleResponse>> apiResponse = new ApiResponse<>();
        var list = roleService.returnListRole();
        apiResponse.setResult(list);
        return apiResponse;
    }

    @DeleteMapping("/delete/{name}")
    ApiResponse<String> deleteRole(@PathVariable String name) {
        ApiResponse<String> apiresponse = new ApiResponse<>();
        roleService.deleteRole(name);
        apiresponse.setMessage("Delete role sucessfully");
        return apiresponse;
    }

    @PutMapping("/update")
    ApiResponse<RoleResponse> updateRole(@RequestBody RoleRequest request) {
        ApiResponse<RoleResponse> apiResponse = new ApiResponse<>();
        RoleResponse roleResponse = roleService.updateRole(request);
        apiResponse.setResult(roleResponse);
        return apiResponse;
    }

}
