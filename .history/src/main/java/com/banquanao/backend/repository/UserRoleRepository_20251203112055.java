package com.banquanao.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.banquanao.backend.entity.userRoles;

@Repository
public interface UserRoleRepository extends  JpaRepository<userRoles, Long>{
     boolean existsByUserIdAndRoleId(Long userId, Long roleId);
}
