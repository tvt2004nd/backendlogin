package com.banquanao.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banquanao.backend.entity.Roles;

public interface RoleRepository extends  JpaRepository<Roles, Long> {
    Optional<Roles> findByName(String name);
}
