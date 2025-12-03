package com.banquanao.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banquanao.backend.entity.Users;

public interface UserRepository extends JpaRepository<Users, Long> {
    Users findByEmail(String email);
}
