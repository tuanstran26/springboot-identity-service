package com.tuanstran.tenant_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tuanstran.tenant_management.entity.InvalidatedToken;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {

}
