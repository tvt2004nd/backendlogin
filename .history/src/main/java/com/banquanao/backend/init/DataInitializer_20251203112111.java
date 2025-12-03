package com.banquanao.backend.init;
import com.banquanao.backend.entity.Roles;
import com.banquanao.backend.entity.Users;
import com.banquanao.backend.entity.userRoles;
import com.banquanao.backend.repository.RoleRepository;
import com.banquanao.backend.repository.UserRepository;
import com.banquanao.backend.repository.UserRoleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;

@Configuration

public class DataInitializer {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRolesRepository;
    private final PasswordEncoder passwordEncoder;

    
    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository,
            UserRoleRepository userRolesRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRolesRepository = userRolesRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Bean
    public CommandLineRunner initAdminData() {
        return args -> {

            // 1️⃣ Tạo role ADMIN nếu chưa có
            Roles adminRole = roleRepository.findByName("ROLE_ADMIN").orElse(null);
            if (adminRole == null) {
                adminRole = new Roles();
                adminRole.setName("ROLE_ADMIN");
                adminRole.setUserRoles(new ArrayList<>());
                adminRole = roleRepository.save(adminRole);

                System.out.println(">>> CREATED ROLE: ROLE_ADMIN");
            }

            // 2️⃣ Kiểm tra user admin
            String adminEmail = "admin@gmail.com";

            Users admin = userRepository.findByEmail(adminEmail).orElse(null);

            if (admin == null) {
                admin = new Users();
                admin.setName("Administrator");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setAvatar(null);
                admin.setPhone(null);
                admin.setBirthday(null);

                admin.setUserRoles(new ArrayList<>());
                admin.setResetPasswordTokens(new ArrayList<>());

                admin = userRepository.save(admin);

                System.out.println(">>> CREATED USER: admin@gmail.com / 123456");
            } else {
                System.out.println(">>> ADMIN USER EXISTS — SKIP CREATING USER");
            }

            // 3️⃣ Kiểm tra gán role ADMIN cho admin
            boolean hasAdminRole = userRolesRepository.existsByUserIdAndRoleId(admin.getId(), adminRole.getId());

            if (!hasAdminRole) {
                userRoles ur = new userRoles();
                ur.setUser(admin);
                ur.setRole(adminRole);

                userRolesRepository.save(ur);

                System.out.println(">>> ADMIN ROLE ASSIGNED TO USER admin@gmail.com");
            } else {
                System.out.println(">>> USER ALREADY HAS ROLE_ADMIN");
            }

            System.out.println(">>> ADMIN INIT COMPLETED");
        };
    }
}

