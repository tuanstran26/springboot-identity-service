package com.tuanstran.tenant_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuanstran.tenant_management.entity.Permission;


@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {


}
