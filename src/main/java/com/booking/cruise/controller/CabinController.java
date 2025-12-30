package com.booking.cruise.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.booking.cruise.entity.CabinReservation;
import com.booking.cruise.entity.CabinType;
import com.booking.cruise.entity.CruisePackage;
import com.booking.cruise.entity.Payment;
import com.booking.cruise.entity.ReservationStatus;
import com.booking.cruise.entity.User;
import com.booking.cruise.repository.PaymentRepository;
import com.booking.cruise.repository.ReservationRepository;
import com.booking.cruise.repository.UserRepository;
import com.booking.cruise.service.CruiseService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/reservations")
public class CabinController {

    @Autowired 
    private CruiseService cruiseService;
    
    @Autowired 
    private UserRepository userRepository;
    
    
    // FIXED: Added these two injections to solve the red-line errors
    @Autowired 
    private ReservationRepository reservationRepository;
    
    @Autowired 
    private PaymentRepository paymentRepository;

    @GetMapping("/book")
    public String showBookingForm(@RequestParam("cruiseId") int cruiseId, HttpSession session, Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        model.addAttribute("cruise", cruiseService.getCruiseById(cruiseId));
        return "booking-form";
    }
    
    @PostMapping("/confirm")
    public String processBooking(@RequestParam int cruiseId, 
                                 @RequestParam String cabinType, 
                                 HttpSession session, 
                                 Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);
        double finalPrice = cruise.getPrice();
        
        // Match logic with the booking form premiums
        if(cabinType.equals("Deluxe")) finalPrice += 5000;
        else if(cabinType.equals("Suite")) finalPrice += 15000;

        model.addAttribute("cruise", cruise);
        model.addAttribute("cabinType", cabinType);
        model.addAttribute("totalPrice", finalPrice);
        
        return "payment-page";
    }
    
    @PostMapping("/process-payment")
    public String completeBooking(@RequestParam int cruiseId, 
                                  @RequestParam String cabinType, 
                                  @RequestParam double amount, 
                                  HttpSession session) {
        
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        // 1. Find User and Cruise
        User user = userRepository.findByUsername(username).orElseThrow();
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);

        // 2. Create and Save Reservation
        CabinReservation res = new CabinReservation();
        res.setCustomer(user);
        res.setCruise(cruise);
        res.setCabinType(CabinType.valueOf(cabinType));
        res.setBookingDate(LocalDate.now());
    res.setStatus(ReservationStatus.PENDING);
        
        // FIXED: Using lowercase 'reservationRepository' instance
        reservationRepository.save(res);

        // 3. Create Payment Record
        Payment payment = new Payment();
        payment.setReservation(res);
        payment.setPaymentAmount(amount);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentStatus("SUCCESS");
        
        // FIXED: Using lowercase 'paymentRepository' instance
        paymentRepository.save(payment);

        return "redirect:/reservations/success?id=" + res.getReservationId();    
    }
    
    @GetMapping("/success")
    public String success(@RequestParam("id") Integer reservationId, Model model) {
        model.addAttribute("reservationId", reservationId);
        return "success";
    }
    
    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<CabinReservation> bookings = reservationRepository.findByCustomer(user);
        model.addAttribute("bookings", bookings);
        
        return "my-bookings";
    }
    
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        String role = (String) session.getAttribute("role");
        // Simplified check to handle case sensitivity
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            return "redirect:/login";
        }

        List<CabinReservation> allReservations = reservationRepository.findAll();
        
        double totalRevenue = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .mapToDouble(r -> {
                    double base = r.getCruise().getPrice();
                    // Using the Enum directly for comparison
                    if (r.getCabinType() == CabinType.Deluxe) return base + 5000;
                    if (r.getCabinType() == CabinType.Suite) return base + 15000;
                    return base;
                }).sum();

        model.addAttribute("reservations", allReservations);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalBookings", allReservations.size());
        
        return "admin-dashboard";
    }
}