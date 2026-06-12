package com.tuanstran.tenant_management.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import com.tuanstran.tenant_management.dto.request.UserCreationRequest;
import com.tuanstran.tenant_management.dto.request.UserUpdateRequest;
import com.tuanstran.tenant_management.dto.response.ApiResponse;
import com.tuanstran.tenant_management.dto.response.UserResponse;
import com.tuanstran.tenant_management.services.UserService;

import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/create")
    ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreationRequest request) {
        ApiResponse<UserResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.createRequest(request));
        return apiResponse;

    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-all")
    ApiResponse<List<UserResponse>> getAllUsers() {
        ApiResponse<List<UserResponse>> apiResponse = new ApiResponse<>();
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Username: {}", authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info(grantedAuthority.getAuthority()));
        System.out.println("Show authentication authority:" + authentication.getAuthorities().toString());
        apiResponse.setResult(userService.getAllUsers());
        return apiResponse;
    }

    @GetMapping("/get-user/{userId}")
    ApiResponse<UserResponse> getUser(@PathVariable("userId") UUID userId) {
        ApiResponse<UserResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.getUserByID(userId));
        return apiResponse;
    }

    @GetMapping("/get-own-info")
    ApiResponse<UserResponse> getOwnInfo() {
        ApiResponse<UserResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.getOwnInfo());
        return apiResponse;
    }

    @PutMapping("/update/{userId}")
    ApiResponse<UserResponse> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody UserUpdateRequest request) {
        ApiResponse<UserResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(userService.updateUser(userId, request));
        return apiResponse;
    }

    @DeleteMapping("/delete/{userId}")
    ApiResponse<String> deleteUser(@PathVariable("userId") UUID userId) {
        userService.deleteUser(userId);

        ApiResponse<String> apiResponse = new ApiResponse<>();
        apiResponse.setResult("Delete user successfully");

        return apiResponse;
    }
}
