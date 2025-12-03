package com.banquanao.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banquanao.backend.entity.Roles;

public interface RoleRepository extends  JpaRepository<Roles, Long> {
    
}
