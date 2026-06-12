package com.tuanstran.tenant_management.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tuanstran.tenant_management.dto.request.UserCreationRequest;
import com.tuanstran.tenant_management.dto.request.UserUpdateRequest;
import com.tuanstran.tenant_management.dto.response.UserResponse;
import com.tuanstran.tenant_management.entity.Role;
import com.tuanstran.tenant_management.entity.User;
import com.tuanstran.tenant_management.exception.AppException;
import com.tuanstran.tenant_management.exception.ErrorCode;
import com.tuanstran.tenant_management.mapper.UserMapper;
import com.tuanstran.tenant_management.repository.RoleRepository;
import com.tuanstran.tenant_management.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class UserService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;

    public UserResponse createRequest(UserCreationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.EXISTED_USER);
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        Role role = roleRepository.findById("USER").orElseThrow(() -> new RuntimeException("Role not found"));
        Set<Role> list = new HashSet<>();
        list.add(role);
        user.setRoles(list);
        return userMapper.userMapToUserResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        List<User> list = userRepository.findAll();
        return userMapper.listUserMapToListUserResponse(list);
    }

    @PreAuthorize("@userService.isOwner(#id, authentication.name)")
    public UserResponse getUserByID(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.userMapToUserResponse(user);
    }

    public boolean isOwner(UUID id, String username) {
        return userRepository.findById(id)
                .map(user -> user.getUsername().equals(username))
                .orElse(false);
    }

    public UserResponse getOwnInfo() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        User user = userRepository.findUserByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.NO_USER_FOUND));
        return userMapper.userMapToUserResponse(user);

    }

    public UserResponse updateUser(UUID id, UserUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user = userMapper.toUpdateUser(user, request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        List<Role> listRole = roleRepository.findAllById(request.getRoles());
        Set<Role> updateRoles = new HashSet<>(listRole);
        user.setRoles(updateRoles);
        user = userRepository.save(user);
        return userMapper.userMapToUserResponse(user);
    }

    public void deleteUser(UUID id) {
        userRepository.deleteById(id);
    }

}
