package com.booking.cruise.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
 
import com.booking.cruise.entity.Role;
import com.booking.cruise.entity.User;
import com.booking.cruise.repository.UserRepository;
 
import jakarta.annotation.PostConstruct;
 
@Component
public class DataLoader {
 
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
 
    public DataLoader(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
 
    @PostConstruct
    public void loadDefaults() {
        // Create ADMIN if not exists
        if (userRepository.findByEmail("admin123@cruise.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin123@cruise.com");
            admin.setRole(Role.ADMIN);
            admin.setUsername("admin");
            //admin.setMobileNumber("1234567890");
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
        }
    }
}
 
 