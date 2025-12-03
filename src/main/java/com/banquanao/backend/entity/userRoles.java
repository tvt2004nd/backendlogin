package com.banquanao.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class userRoles {
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
@JsonBackReference(value="user-userRoles")
@JoinColumn(name="user_id", nullable=false)
private Users user;

@ManyToOne
@JsonBackReference(value="role-userRoles")
@JoinColumn(name="role_id", nullable=false)
private Roles role;

public Long getId() {
    return id;
}

public void setId(Long id) {
    this.id = id;
}

public Users getUser() {
    return user;
}

public void setUser(Users user) {
    this.user = user;
}

public Roles getRole() {
    return role;
}

public void setRole(Roles role) {
    this.role = role;
}
}
