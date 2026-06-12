package com.tuanstran.tenant_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tuanstran.tenant_management.entity.Role;

public interface  RoleRepository extends JpaRepository<Role, String>  {
    
}
