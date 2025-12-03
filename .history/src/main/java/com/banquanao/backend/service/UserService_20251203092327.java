package com.banquanao.backend.service;



import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value; // <-- THÊM DÒNG NÀY
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.banquanao.backend.repository.ResetPasswordTokenRepository;
import com.banquanao.backend.repository.UserRepository;
import com.banquanao.backend.repository.UserRoleRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    @Autowired
    private JavaMailSender mailSender;

     @Autowired
    private ResetPasswordTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final  PasswordEncoder passwordEncoder;
    private  final  UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;

    @Value("${file.upload-dir}") // <-- INJECT ĐƯỜNG DẪN TỪ application.properties
    private String uploadDir;

    public UserService(UserRepository userRepository,PasswordEncoder passwordEncoder, UserRoleRepository userRoleRepository,RoleRepository roleRepository,EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder=passwordEncoder;
        this.userRoleRepository=userRoleRepository;
        this.roleRepository=roleRepository;
        this.enrollmentRepository=enrollmentRepository;
    }


    public List<Users> getAllUser() {
        return userRepository.findAll();
    }

    public List<Users> getAllTeacher(){
       List<Users> teachers= userRepository.findDistinctByUserRoles_Role_Name("ROLE_TEACHER");
       teachers.forEach(user -> {
           if (user.getTeacher() != null) {
               user.getTeacher().getIntroduce();
           }
       });
       return teachers;
    }
        public List<Users> getAllStudent(){
       List<Users> students= userRepository.findDistinctByUserRoles_Role_Name("ROLE_STUDENT");
       return students;
    }
     public Teachers updateIntroduce(String introduce) {
        Users user = getUserLogined(); // hoặc gọi trực tiếp getUserLogined()

        if (user.getTeacher() == null) {
            throw new RuntimeException("Người dùng này không phải là giảng viên");
        }

        Teachers teacher = user.getTeacher();

        teacher.setIntroduce(introduce != null ? introduce.trim() : "");
        teacherRepository.save(teacher);

        return teacher;
    }
    public Users getUserById(int id) {
        return userRepository.findById(id).orElse(null);
    }
    public void deleteUser(int id) {
        userRepository.deleteById(id);
    }

       public Users getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Users) {
            return (Users) principal;
        } else if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
          
            String email = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            return userRepository.findByEmail(email).orElse(null);
        }
        return null; 
    }

public boolean isTeacher(Users user) {
    if (user == null) return false; 
    return userRoleRepository.findByUserId(user.getId())
            .stream()
            .anyMatch(ur -> ur.getRole().getName().equalsIgnoreCase("ROLE_TEACHER"));
}

public String getIntroduce(Users user){
    if (user == null) return null; 
    Optional<Teachers> teachers = teacherRepository.findByUser(user);
    return teachers.map(Teachers::getIntroduce).orElse(null);
}

    public boolean isStudent(Users user) {
        if (user == null) return false;
        return userRoleRepository.findByUserId(user.getId())
                .stream()
                .anyMatch(ur -> ur.getRole().getName().equalsIgnoreCase("ROLE_STUDENT"));
    }

@Transactional
public void updateUser(int userId, Users userInput, MultipartFile avatarFile) {
    Users user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    user.setName(userInput.getName());
    user.setEmail(userInput.getEmail());
    user.setPhone(userInput.getPhone());
    user.setBirthday(userInput.getBirthday());

    if (avatarFile != null && !avatarFile.isEmpty()) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath); 

            String filename = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename); 
            avatarFile.transferTo(filePath.toFile());
            user.setAvatar(filename);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi upload ảnh: " + e.getMessage(), e);
        }
    }

    userRepository.save(user);
}

    @Transactional
    public void updateTeacherByUserId(int userId, Users userUpdates, String introduce, MultipartFile avatarFile) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User (Teacher) not found with id: " + userId));

        user.setName(userUpdates.getName());
        user.setPhone(userUpdates.getPhone());
        user.setBirthday(userUpdates.getBirthday());
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                Path uploadPath = Paths.get(uploadDir);
                Files.createDirectories(uploadPath);
                String filename = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                avatarFile.transferTo(filePath.toFile());
                user.setAvatar(filename);
            } catch (Exception e) {
                throw new RuntimeException("Lỗi upload ảnh: " + e.getMessage(), e);
            }
        }
        userRepository.save(user); 
        Teachers teacher = teacherRepository.findByUser(user).orElse(null);

        if (teacher == null) {
            teacher = new Teachers();
            teacher.setUser(user);
            teacher.setIntroduce("");
        }

        if (introduce != null) {
            teacher.setIntroduce(introduce);
        }
        teacherRepository.save(teacher);
    }

    // tạo tài khoản cho  học sinh
    @Transactional
    public void createAccountStudent(Users user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        Roles studentRole = roleRepository.findByName("ROLE_STUDENT");
        if (studentRole == null) throw new RuntimeException("Student role not found");

        userRoles userRole = new userRoles();
        userRole.setUser(user);
        userRole.setRole(studentRole);
        userRoleRepository.save(userRole);
    }

   // thay đổi passw
    public void changePassword(int id, String oldPassword, String newPassword) {
        Users currentUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }
        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(currentUser);
    }

     @Transactional
public void createTeacherAccount(Users user, MultipartFile avatarFile) {
    // Encode password
    user.setPassword(passwordEncoder.encode(user.getPassword()));

    // Save user trước
    Users savedUser = userRepository.save(user);

    // Gán role
    Roles teacherRole = roleRepository.findByName("ROLE_TEACHER");
    if (teacherRole == null) throw new RuntimeException("Teacher role not found");

    userRoles userRole = new userRoles();
    userRole.setUser(savedUser);
    userRole.setRole(teacherRole);
    userRoleRepository.save(userRole);

    // Tạo teacher
    Teachers teacher = new Teachers();
    teacher.setUser(savedUser);
    teacher.setIntroduce("");
    teacherRepository.save(teacher);

    // Upload avatar nếu có
    if (avatarFile != null && !avatarFile.isEmpty()) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);

            String filename = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);
            avatarFile.transferTo(filePath.toFile());

            savedUser.setAvatar(filename);
            userRepository.save(savedUser); // Cập nhật avatar
        } catch (Exception e) {
            throw new RuntimeException("Lỗi upload avatar: " + e.getMessage(), e);
        }
    }
}



    public void sendResetEmail(String email) {
        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        String token = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(15);

        ResetPasswordToken resetToken = new ResetPasswordToken(token, expiry, user);
        tokenRepository.save(resetToken);

        String resetUrl = "http://localhost:5173/login?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Tạo Lại Mật Khẩu");
        message.setText("Bấm vào đường link sau để tạo lại mật khẩu: " + resetUrl +
                "\nLưu ý : đường dẫn này chỉ có hiệu lực trong 15 phút.");
        
        mailSender.send(message);
    }

    public void resetPassword(String token, String newPassword) {
        ResetPasswordToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));

        if (resetToken.getExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        Users user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        tokenRepository.delete(resetToken);
    }
public Users getUserLogined() {
    Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    String username;

    if (principal instanceof UserDetails) {
        username = ((UserDetails) principal).getUsername();
    } else {
        username = principal.toString();
    }

    System.out.println("Principal: " + principal);
    System.out.println("Username/email from principal: " + username);

    Optional<Users> user = userRepository.findByEmail(username);
    if (user.isEmpty()) {
        throw new RuntimeException("User not found with email: " + username);
    }
    return user.get();
}

        public Optional<Users> getProfileForStudent(){
            return  userRepository.findById(getUserLogined().getId());
        }
        @Transactional
public void updateUserProfile(int userId, Users userInput, MultipartFile avatarFile) { // Thêm MultipartFile
    Users user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    // Cập nhật các trường được phép sửa
    user.setName(userInput.getName());
    user.setPhone(userInput.getPhone());
    user.setBirthday(userInput.getBirthday());

    // Xử lý upload avatar nếu có
    if (avatarFile != null && !avatarFile.isEmpty()) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath); 

            String filename = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename); 
            avatarFile.transferTo(filePath.toFile());
            user.setAvatar(filename);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi upload ảnh: " + e.getMessage(), e);
        }
    }

    userRepository.save(user);
}
//lấy danh sách học sinh cho teacher
 public List<Users> getAllStudentsForTeacher() {
    
        // Kiểm tra user có phải giáo viên không
        if (getUserLogined().getTeacher() == null) {
            throw new RuntimeException("Người dùng này không phải là giáo viên");
        }

        Teachers teacher = getUserLogined().getTeacher();

        List<Enrollments> enrollments =
                enrollmentRepository.findByCourse_TeacherAndStatus(teacher, "COMPLETED");

        return enrollments.stream()
                .map(Enrollments::getUser)
                .distinct()
                .toList();
    }

    public Long countStudentsForTeacher() {
        if (getUserLogined().getTeacher() == null) {
            throw new RuntimeException("Người dùng này không phải là giáo viên");
        }

        Teachers teacher = getUserLogined().getTeacher();
        List<Users> students = getAllStudentsForTeacher();
        return (long) students.size();
    }
    // Trong UserService.java

// Phương thức để cập nhật thông tin Users (tên, sđt, ngày sinh)
@Transactional
public void updateUserPersonalInfo(int userId, Users userUpdates) {
    Users user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

    user.setName(userUpdates.getName());
    user.setPhone(userUpdates.getPhone());
    user.setBirthday(userUpdates.getBirthday());
    // Giữ email không đổi vì nó không được gửi trong userUpdates
    userRepository.save(user);
}

// Phương thức để cập nhật avatar
@Transactional
public void updateUserAvatar(int userId, MultipartFile avatarFile) {
    Users user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

    if (avatarFile != null && !avatarFile.isEmpty()) {
        try {
            Path uploadPath = Paths.get(uploadDir); // uploadDir là biến của bạn
            Files.createDirectories(uploadPath);
            String filename = System.currentTimeMillis() + "_" + avatarFile.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);
            avatarFile.transferTo(filePath.toFile());
            user.setAvatar(filename);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi upload ảnh: " + e.getMessage(), e);
        }
    }
    userRepository.save(user);
}
@Transactional
    public void updateTeacherIntroduce(int userId, String introduce) {
        Users user = userRepository.findById(userId) // Lấy User để tìm Teacher
                .orElseThrow(() -> new RuntimeException("User (Teacher) not found with id: " + userId));

        Teachers teacher = teacherRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Teacher profile not found for user id: " + userId));

        teacher.setIntroduce(introduce);
        teacherRepository.save(teacher);
    }

}
