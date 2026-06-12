package com.tuanstran.tenant_management.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tuanstran.tenant_management.dto.request.PermissionRequest;
import com.tuanstran.tenant_management.dto.response.ApiResponse;
import com.tuanstran.tenant_management.dto.response.PermissionResponse;
import com.tuanstran.tenant_management.entity.Permission;
import com.tuanstran.tenant_management.services.PermissionService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionController {

    PermissionService permissionService;

    @PostMapping("/create")
    ApiResponse<PermissionResponse> createPermission(@RequestBody PermissionRequest request) {
        ApiResponse<PermissionResponse> apiResponse = new ApiResponse<>();
        PermissionResponse response = permissionService.createPermission(request);
        apiResponse.setResult(response);
        apiResponse.setMessage("Permission created successfully");
        return apiResponse;
    }

    @GetMapping("/get-all")
    ApiResponse<List<PermissionResponse>> returnPermissionList() {
        ApiResponse<List<PermissionResponse>> apiResponse = new ApiResponse<>();
        var list = permissionService.returnListPermission();
        apiResponse.setResult(list);
        return apiResponse;
    }

    @DeleteMapping("/delete/{name}")
    ApiResponse<String> deletePermission(@PathVariable String name) {
        ApiResponse<String> apiresponse = new ApiResponse<>();
        permissionService.deletePermission(name);
        apiresponse.setMessage("Delete permission sucessfully");
        return apiresponse;
    }

}
