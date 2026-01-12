package com.booking.cruise.service;

import com.booking.cruise.entity.Role;
import com.booking.cruise.entity.User;
import com.booking.cruise.repository.UserRepository;
import com.booking.cruise.dto.RegisterUserDto;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(); // Initialize encoder
    }

    public void register(RegisterUserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) 
            throw new RuntimeException("Username taken");
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        
        // REAL WORLD: Hash the password before saving
        String hashedPassword = passwordEncoder.encode(dto.getPassword());
        user.setPassword(hashedPassword);
        
        user.setRole(Role.valueOf(dto.getRole().toUpperCase()));
        userRepository.save(user);
    }

    public boolean login(String username, String password, String role) {
        return userRepository.findByUsername(username)
                .map(u -> passwordEncoder.matches(password, u.getPassword()) && 
                          u.getRole().name().equalsIgnoreCase(role))
                .orElse(false);
    }
}