package com.banquanao.backend.security;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.banquanao.backend.entity.Users;



public class CustomUserDetails implements UserDetails {

    private final Users user;

    public CustomUserDetails(Users user) {
        this.user = user;
    }


@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return user.getUserRoles().stream()
        .map(userRole -> new SimpleGrantedAuthority(userRole.getRole().getName().toUpperCase()))
        .collect(Collectors.toList());
}


    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail(); 
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // ✅ Getter cho phần còn lại nếu cần dùng thêm
    public Users getUser() {
        return user;
    }
}