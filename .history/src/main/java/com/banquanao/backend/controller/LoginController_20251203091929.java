package com.banquanao.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backendAPI.DTO.LoginRequest;
import com.example.backendAPI.domain.Users;
import com.example.backendAPI.security.CustomUserDetails;
import com.example.backendAPI.security.CustomUserDetailsService;
import com.example.backendAPI.security.JwtTokenProvider;
import com.example.backendAPI.service.UserService;



@RestController
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final  CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider; 
    private final UserService userService;
    public LoginController(UserService userService,AuthenticationManager authenticationManage,CustomUserDetailsService userDetailsService,JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.authenticationManager=authenticationManage;
        this.userDetailsService=userDetailsService;
        this.jwtTokenProvider=jwtTokenProvider;
    }
// On your Spring Boot controller
// On your Spring Boot controller
@PostMapping("/register")
public ResponseEntity<String> registerAccount(@RequestBody Map<String, Object> data) {
    Users user = new Users();
    user.setName((String) data.get("name"));
    user.setEmail((String) data.get("email"));
    user.setPassword((String) data.get("password"));

    userService.createAccountStudent(user);
    return ResponseEntity.ok("đăng kí thành công");
}

    @PostMapping("/auth/login")
        public ResponseEntity<?> login(@RequestBody LoginRequest request) {
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
                );

                CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                String token = jwtTokenProvider.generateToken(userDetails);

                return ResponseEntity.ok(Map.of(
                    "token", token,
                    "email", userDetails.getUsername(),
                    "roles", userDetails.getAuthorities()
                ));
            } catch (Exception e) {
                 e.printStackTrace(); 
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
    }
}

    @PostMapping("/forgot-password")
public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
    try {
        String email = request.get("email");
        userService.sendResetEmail(email); // gọi sang service
        return ResponseEntity.ok(Map.of("message", "Password reset link has been sent to your email."));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
}
    @GetMapping("/reset-password")
    public ResponseEntity<?> getResetToken(@RequestParam("token") String token) {

        return ResponseEntity.ok(Map.of("token", token));
    }

@PostMapping("/reset-password")
public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
    try {
        String token = request.get("token");
        String newPassword = request.get("newPassword");
        userService.resetPassword(token, newPassword);
        return ResponseEntity.ok(Map.of("message", "Password has been successfully reset."));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
}

    
    
    
}
