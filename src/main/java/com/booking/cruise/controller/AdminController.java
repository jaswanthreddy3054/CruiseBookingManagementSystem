package com.booking.cruise.controller;

import com.booking.cruise.entity.Role;

import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.booking.cruise.repository.ReservationRepository;
import com.booking.cruise.entity.CabinReservation;
import com.booking.cruise.entity.Payment;
import com.booking.cruise.entity.ReservationStatus;

import org.springframework.web.bind.annotation.*;

import com.booking.cruise.entity.User;
import com.booking.cruise.repository.PaymentRepository;
import com.booking.cruise.repository.UserRepository;


@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;

    public AdminController(UserRepository userRepository, ReservationRepository reservationRepository, PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/add-user")
    public String showAddAdminForm(Model model) {
        // Optionally add a User object to the model if using a form-backing bean
        // model.addAttribute("user", new User());
        return "admin-add-user";
    }

    @PostMapping("/add-user")
    public String addAdmin(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String role) {
        // Check if username or email already exists
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            // Optionally add error handling here
            return "redirect:/admin/add-user?error=exists";
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password); // For production, hash the password!
        user.setRole(Role.valueOf(role));
        userRepository.save(user);
        return "redirect:/admin/dashboard";
    }
    
    
    
//    @GetMapping("/dashboard")
//    public String showDashboard() {
//        return "redirect:/reservations/admin/dashboard";
//    }
//    
    
    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(Model model) {
        List<CabinReservation> reservations = reservationRepository.findAll();
        List<Payment> payments = paymentRepository.findAll();

        Map<Integer, Payment> paymentMap = payments.stream()
            .collect(Collectors.toMap(p -> p.getReservation().getReservationId(), p -> p));

        model.addAttribute("reservations", reservations);
        model.addAttribute("paymentMap", paymentMap);

        // Add totalRevenue, totalBookings, pendingCount as needed
        return "admin-dashboard";
    }

    
    
}