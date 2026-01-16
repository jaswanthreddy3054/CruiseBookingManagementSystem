package com.booking.cruise.controller;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // <-- NECESSARY IMPORT

import com.booking.cruise.dto.RegisterUserDto;
import com.booking.cruise.entity.User;
import com.booking.cruise.repository.UserRepository;
import com.booking.cruise.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
 
@Controller
public class AuthController {
 
    @Autowired private AuthService authService;
    @Autowired private UserRepository userRepository;
   
 
    // --- LOGIN METHODS ---
 
    @GetMapping("/login")
    public String loginPage() { return "login"; }
 
    @PostMapping("/login")
    public String loginUser(@RequestParam String username,
                            @RequestParam String password,
                            @RequestParam String role,
                            HttpSession session) {
        
        if (authService.login(username, password, role)) {
            // Set session attributes securely
            session.setAttribute("user", username);
            session.setAttribute("role", role.toUpperCase()); // Normalize role
            
            return "redirect:/";
            
        }
        return "redirect:/login?error=true";
    }
 
    // --- REGISTER METHODS ---
 
    @GetMapping("/register")
    public String registerPage(Model model) {
        // Use model.containsAttribute to ensure that the DTO flashed back after an error is retained
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new RegisterUserDto());
        }
        return "register";
    }
 
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") RegisterUserDto dto,
                               @RequestParam String confirmPassword, // Capture confirmPassword from the form
                               RedirectAttributes redirectAttributes) {
 
        // 1. Check if Username already exists (Assuming authService or userRepository exposes this check)
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            redirectAttributes.addFlashAttribute("usernameError", "This username is already taken. Please choose another.");
            redirectAttributes.addFlashAttribute("user", dto); // Keep DTO data for form repopulation
            return "redirect:/register";
        }
 
        // 2. Check if Email already exists (Assuming authService or userRepository exposes this check)
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            redirectAttributes.addFlashAttribute("emailError", "This email address is already registered.");
            redirectAttributes.addFlashAttribute("user", dto);
            return "redirect:/register";
        }
        
        // 3. Check for Password Mismatch
        if (!dto.getPassword().equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("passwordError", "Passwords do not match. Please try again.");
            // Clear passwords before flashing back the DTO for security
            dto.setPassword(null);
            redirectAttributes.addFlashAttribute("user", dto);
            return "redirect:/register";
        }
 
        // 4. If all checks pass, register the user
        authService.register(dto);
        // Add success message for display on the login page
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please log in.");
        return "redirect:/login";
    }
 
    // --- OTHER METHODS ---
 
//    @GetMapping("/profile")
//    public String profile(HttpSession session, Model model) {
//        String username = (String) session.getAttribute("user");
//        if (username == null) return "redirect:/login";
//        
//       
//        User user = userRepository.findByUsername(username)
//            .orElseThrow(() -> new RuntimeException("User not found in session"));
//        
//        model.addAttribute("user", user);
//        return "profile";
//    }
// 
//    @PostMapping("/logout")
//    public String logout(HttpSession session) {
//        session.invalidate();
//        return "redirect:/login?logout=true";
//    }
    
    
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model, HttpServletResponse response) {
        // 1. Security Check: If no session, go to login
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        // 2. CACHE KILLER: Tell browser NOT to save this page in its history
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1
        response.setHeader("Pragma", "no-cache"); // HTTP 1.0
        response.setHeader("Expires", "0"); // Proxies

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found in session"));
        
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletResponse response) {
        session.invalidate();
        // Set headers to clear cache
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        // Redirecting back to the GetMapping above
        return "redirect:/login?logout=true";
    }
   
    
 // --- PROFILE UPDATE LOGIC ---

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String email, 
                                @RequestParam String phone,
                                HttpSession session, 
                                RedirectAttributes redirectAttributes) {
        
        // 1. Get current logged-in user
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        // 2. Find the user in DB
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Update the fields
        user.setEmail(email);
        user.setPhone(phone); // This ensures the phone number is actually saved

        // 4. Save back to DB
        userRepository.save(user);

        // 5. Success Message
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        
        return "redirect:/profile";
    }
    
}