package com.tuanstran.tenant_management.configuration;

import java.util.HashSet;


import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.tuanstran.tenant_management.entity.User;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.tuanstran.tenant_management.entity.Role;
import com.tuanstran.tenant_management.repository.RoleRepository;
import com.tuanstran.tenant_management.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository) {
        return args -> {
            if (userRepository.findUserByUsername("admin").isEmpty()) {
                HashSet<Role> roles = new HashSet<>();
                roles.add(roleRepository.findById("ADMIN")
                        .orElseThrow(() -> new RuntimeException("Admin role not found")));
                User user = User.builder().username("admin").password(passwordEncoder.encode("admin"))
                        .roles(roles)
                        .build();
                userRepository.save(user);
            }
        };
    }

}
