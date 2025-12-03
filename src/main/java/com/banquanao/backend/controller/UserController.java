package com.banquanao.backend.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.banquanao.backend.entity.Users;
import com.banquanao.backend.service.UserService;



@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Lấy tất cả user
    @GetMapping("/admin/users")
    public List<Users> getAllUser() {
        return userService.getAllUser();
    }


    
     
    @GetMapping("customer/me")
    public ResponseEntity<?> getCurrentStudent() {
        try {
            Users user = userService.getAuthenticatedUser();

            if (user == null) {
                return ResponseEntity.status(401).body("Unauthorized: No authenticated user found.");
            }
            // For a student, we might just return the user's basic info
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("name", user.getName());
            data.put("email", user.getEmail());
            data.put("phone", user.getPhone());
            data.put("birthday", user.getBirthday());
            data.put("avatar", user.getAvatar() != null && !user.getAvatar().trim().isEmpty()
                    ? "http://localhost:8080/uploads/" + user.getAvatar()
                    : "https://www.google.com/url?sa=i&url=https%3A%2F%2Fsignalvnoise.com%2Fposts%2F3104-behind-the-scenes-reinventing-our-default-profile-pictures&psig=AOvVaw3nXT1-3ekZBPtQsbFcug9r&ust=1761093374050000&source=images&cd=vfe&opi=89978449&ved=0CBUQjRxqFwoTCKCFopmGtJADFQAAAAAdAAAAABAy"); // Default for student

            return ResponseEntity.ok(data);

        } catch (Exception e) {
            System.err.println("Error in getCurrentStudent: " + e.getMessage());
            return ResponseEntity.status(500).body("Internal Server Error: " + e.getMessage());
        }
    }
    // Xóa user
    @DeleteMapping("/admin/user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Xóa thành công");
    }

    // Lấy chi tiết user theo id
    @GetMapping("/admin/user/detail/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable Long id) {
        Users user = userService.getUserById(id);
        return ResponseEntity.ok().body(user);
    }
     @GetMapping("/customer/profile")
    public ResponseEntity<Users> getProfileForCustomer() {
        Users currentUser = userService.getUserLogined(); 
        return ResponseEntity.ok(currentUser);
    }
     @PostMapping("/customer/{stdId}/changePassword")
        public ResponseEntity<String> changePasswordByStudent(
            @PathVariable Long stdId,
            @RequestParam String oldPass,
            @RequestParam String newPass) { 

            try {
                userService.changePassword(stdId, oldPass, newPass);
                return ResponseEntity.ok().body("thay đổi pass thành công");
            } catch (RuntimeException e) {
                // Xử lý lỗi (ví dụ: mật khẩu cũ sai, không tìm thấy người dùng)
                return ResponseEntity.badRequest().body(e.getMessage());
            }
    }
    // Cập nhật thông tin profile của sinh viên (tên, sđt, ngày sinh, avatar)
    @PutMapping("/customer/update/{userId}/profile") 
    public ResponseEntity<?> updateStudentProfile(
            @PathVariable Long userId,
            @RequestParam String name, 
            @RequestParam String phone,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date birthday,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile) { // Thêm avatarFile
        
        try {
            Users userInput = new Users(); 
            userInput.setName(name); 
            userInput.setPhone(phone);
            userInput.setBirthday(birthday);
            
            // Gọi phương thức dịch vụ đã được sửa đổi
            userService.updateUserProfile(userId, userInput, avatarFile); // Truyền avatarFile
            
            return ResponseEntity.ok().body("Cập nhật hồ sơ sinh viên thành công!");
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Lỗi cập nhật: " + e.getMessage());
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống không xác định.");
        }
    }

}

