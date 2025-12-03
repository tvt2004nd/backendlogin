package com.banquanao.backend.entity;

import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "users")
public class Users {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
private String avatar;
private String name;
private String email;
private String password;
private String phone;
 @DateTimeFormat(pattern = "yyyy-MM-dd") 
 @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Ho_Chi_Minh") 
private  Date birthday;
@OneToMany(mappedBy="user", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
@JsonManagedReference(value="user-userRoles")
private List<userRoles> userRoles;
@OneToMany(mappedBy="user", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
@JsonManagedReference(value="user-reset")
private List<ResetPasswordToken> resetPasswordTokens;
public Long getId() {
    return id;
}
public void setId(Long id) {
    this.id = id;
}
public String getAvatar() {
    return avatar;
}
public void setAvatar(String avatar) {
    this.avatar = avatar;
}
public String getName() {
    return name;
}
public void setName(String name) {
    this.name = name;
}
public String getEmail() {
    return email;
}
public void setEmail(String email) {
    this.email = email;
}
public String getPassword() {
    return password;
}
public void setPassword(String password) {
    this.password = password;
}
public String getPhone() {
    return phone;
}
public void setPhone(String phone) {
    this.phone = phone;
}
public Date getBirthday() {
    return birthday;
}
public void setBirthday(Date birthday) {
    this.birthday = birthday;
}
public List<userRoles> getUserRoles() {
    return userRoles;
}
public void setUserRoles(List<userRoles> userRoles) {
    this.userRoles = userRoles;
}
public List<ResetPasswordToken> getResetPasswordTokens() {
    return resetPasswordTokens;
}
public void setResetPasswordTokens(List<ResetPasswordToken> resetPasswordTokens) {
    this.resetPasswordTokens = resetPasswordTokens;
}
}
