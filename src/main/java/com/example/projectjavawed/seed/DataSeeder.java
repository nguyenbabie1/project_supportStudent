package com.example.projectjavawed.seed;

import com.example.projectjavawed.model.entity.Department;
import com.example.projectjavawed.model.entity.LabRoomType;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.entity.UserProfile;
import com.example.projectjavawed.model.enums.UserRole;
import com.example.projectjavawed.repository.DepartmentRepository;
import com.example.projectjavawed.repository.LabRoomTypeRepository;
import com.example.projectjavawed.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final LabRoomTypeRepository labRoomTypeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            DepartmentRepository departmentRepository,
            LabRoomTypeRepository labRoomTypeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.departmentRepository = departmentRepository;
        this.labRoomTypeRepository = labRoomTypeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDepartments();
        seedLabRoomTypes();
        seedAdminUser();
    }

    private void seedDepartments() {
        List<String> departmentNames = List.of(
                "Công nghệ thông tin",
                "Kỹ thuật phần mềm",
                "Hệ thống thông tin",
                "Khoa học dữ liệu"
        );

        for (String name : departmentNames) {
            if (departmentRepository.findByName(name).isEmpty()) {
                Department d = new Department();
                d.setName(name);
                departmentRepository.save(d);
            }
        }
    }

    private void seedLabRoomTypes() {
        List<String> types = List.of(
                "Phòng thực hành máy tính",
                "Phòng lab mạng",
                "Phòng lab phần cứng",
                "Phòng lab IoT"
        );
        for (String name : types) {
            if (labRoomTypeRepository.findByName(name).isEmpty()) {
                LabRoomType t = new LabRoomType();
                t.setName(name);
                labRoomTypeRepository.save(t);
            }
        }
    }

    private void seedAdminUser() {
        String username = "admin";
        if (userRepository.findByUsername(username).isPresent()) return;

        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.admin);

        UserProfile profile = new UserProfile();
        profile.setUser(admin);
        profile.setFullName("Administrator");
        admin.setProfile(profile);

        userRepository.save(admin);
    }
}

