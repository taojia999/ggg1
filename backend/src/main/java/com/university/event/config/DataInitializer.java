package com.university.event.config;

import com.university.event.entity.User;
import com.university.event.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        createAdminIfNotExists();
        createStudentIfNotExists("20210001", "张三", "计算机学院");
        createStudentIfNotExists("20210002", "李四", "计算机学院");
        createTeacherIfNotExists("teacher01", "王老师", "计算机学院");
    }
    
    private void createAdminIfNotExists() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setName("系统管理员");
            admin.setRole(User.UserRole.ADMIN);
            admin.setStatus(User.UserStatus.ACTIVE);
            admin.setCollege("信息中心");
            userRepository.save(admin);
            System.out.println(">>> 管理员账号已创建: admin / admin123");
        }
    }
    
    private void createStudentIfNotExists(String studentId, String name, String college) {
        if (userRepository.findByUsername(studentId).isEmpty()) {
            User student = new User();
            student.setUsername(studentId);
            student.setPassword(passwordEncoder.encode("123456"));
            student.setName(name);
            student.setStudentId(studentId);
            student.setCollege(college);
            student.setRole(User.UserRole.STUDENT);
            student.setStatus(User.UserStatus.ACTIVE);
            student.setPhone("1380013800" + studentId.charAt(studentId.length() - 1));
            student.setEmail(name.toLowerCase() + "@university.edu.cn");
            userRepository.save(student);
            System.out.println(">>> 学生账号已创建: " + studentId + " / 123456");
        }
    }
    
    private void createTeacherIfNotExists(String username, String name, String college) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User teacher = new User();
            teacher.setUsername(username);
            teacher.setPassword(passwordEncoder.encode("123456"));
            teacher.setName(name);
            teacher.setCollege(college);
            teacher.setRole(User.UserRole.TEACHER);
            teacher.setStatus(User.UserStatus.ACTIVE);
            teacher.setPhone("13800138003");
            teacher.setEmail(name.toLowerCase() + "@university.edu.cn");
            userRepository.save(teacher);
            System.out.println(">>> 教师账号已创建: " + username + " / 123456");
        }
    }
}
