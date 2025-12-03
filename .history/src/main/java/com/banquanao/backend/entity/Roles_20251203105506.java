package com.banquanao.backend.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Roles {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @OneToMany(mappedBy = "role")
    @JsonManagedReference(value="role-userRoles")
    private List<userRoles> userRoles;
    
    public Roles(String name) {
        this.name = name;
    }

    public Roles() {
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public List<userRoles> getUserRoles() {
        return userRoles;
    }
    public void setUserRoles(List<userRoles> userRoles) {
        this.userRoles = userRoles;
    }
}

