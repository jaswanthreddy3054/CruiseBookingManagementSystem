package com.booking.cruise.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.booking.cruise.service.AuthService;
import com.booking.cruise.service.CruiseService;
import com.booking.cruise.*;
import com.booking.cruise.dto.LoginDto;
import com.booking.cruise.dto.RegisterUserDto;
import com.booking.cruise.entity.User;
import com.booking.cruise.repository.UserRepository;
@Controller
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepository;
    private final CruiseService cruiseService; // To show packages on home

    public AuthController(AuthService authService, UserRepository userRepository, CruiseService cruiseService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.cruiseService = cruiseService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("cruises", cruiseService.getAllCruises());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String loginUser(@RequestParam String username, @RequestParam String password, 
                            @RequestParam String role, HttpSession session) {
        if (authService.login(username, password, role)) {
            session.setAttribute("user", username);
            session.setAttribute("role", role);
            return "redirect:/";
        }
        return "redirect:/login?error=true";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new RegisterUserDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") RegisterUserDto dto) {
        authService.register(dto);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";
        model.addAttribute("user", userRepository.findByUsername(username).orElseThrow());
        return "profile";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}