package com.booking.cruise.controller;
 
import com.booking.cruise.dto.RegisterUserDto;
import com.booking.cruise.entity.*;
import com.booking.cruise.repository.*;
import com.booking.cruise.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
 

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
 
@Controller
@RequestMapping("/admin")
public class AdminController {
 
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
 
   
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private AuthService authService;
 
    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && role.equalsIgnoreCase("ADMIN");
    }
 
    // --- DASHBOARD ---
    @GetMapping("/dashboard")
    public String showAdminDashboard(
            @RequestParam(required = false) ReservationStatus filterStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            // CHANGED: Default sort is now by ID (stable), not Status
            @RequestParam(defaultValue = "reservationId") String sortField,
            // CHANGED: Default is descending (newest first)
            @RequestParam(defaultValue = "desc") String sortDir,  
            HttpSession session,
            Model model) {
 
        if (!isAdmin(session)) return "redirect:/login?error=unauthorized";
 
        try {
            // 1. Setup Sorting
            Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                    ? Sort.by(sortField).ascending()
                    : Sort.by(sortField).descending();
 
            // 2. Setup Pagination
            Pageable pageable = PageRequest.of(page, size, sort);
 
            // 3. Fetch Data
            Page<CabinReservation> reservationPage;
            if (filterStatus != null) {
                reservationPage = reservationRepository.findByStatus(filterStatus, pageable);
            } else {
                reservationPage = reservationRepository.findAll(pageable);
            }
 
            // 4. Fetch Payments
            List<Payment> payments = paymentRepository.findAll();
            Map<String, Payment> paymentMap = payments.stream()
                .filter(p -> p != null && p.getReservation() != null && p.getReservation().getReservationId() != null)
                .collect(Collectors.toMap(
                    p -> String.valueOf(p.getReservation().getReservationId()),
                    p -> p,
                    (existing, replacement) -> existing
                ));
 
            // 5. Global Status
            Double totalRevenue = reservationRepository.calculateTotalRevenue(ReservationStatus.CONFIRMED);
            long confirmedCount = reservationRepository.countConfirmedBookings(ReservationStatus.CONFIRMED);
 
            // 6. Model Attributes
            model.addAttribute("reservations", reservationPage);
            model.addAttribute("paymentMap", paymentMap);
            model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
            model.addAttribute("totalBookings", confirmedCount);
            
            // UI Helpers
            model.addAttribute("statusValues", ReservationStatus.values());
            model.addAttribute("currentFilter", filterStatus);
            model.addAttribute("currentPage", page);
            model.addAttribute("sortField", sortField);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
 
            return "admin-dashboard";
 
        } catch (Exception e) {
            logger.error("Dashboard Error: ", e);
            model.addAttribute("errorMessage", "Error: " + e.getMessage());
            return "error";
        }
    }
 
    // --- UPDATE STATUS ---
    @PostMapping("/update-status")
    public String updateReservationStatus(@RequestParam Integer reservationId,
                                          @RequestParam ReservationStatus status,
                                          HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
 
        reservationRepository.findById(reservationId).ifPresent(res -> {
            res.setStatus(status);
            reservationRepository.save(res);
 
            
        });
 
        // Redirects to dashboard (which now defaults to sorting by ID, keeping the row stable)
        return "redirect:/admin/dashboard";
    }
 
    // --- OTHER METHODS ---
    @GetMapping("/bookings/pending")
    public String viewPendingBookings(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("pendingReservations", reservationRepository.findByStatus(ReservationStatus.PENDING));
        return "pending-bookings";
    }
 
    @GetMapping("/register")
    public String showAdminRegister(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        return "admin-register";
    }
 
    @PostMapping("/register")
    public String registerNewAdmin(@ModelAttribute("user") User user,
                                   @RequestParam("confirmPassword") String confirmPassword,
                                   HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            return "admin-register";
        }
        try {
            RegisterUserDto dto = new RegisterUserDto();
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setPassword(user.getPassword());
            dto.setRole("ADMIN");
            authService.register(dto);
            return "redirect:/admin/dashboard?success=AdminCreated";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin-register";
        }
    }
}