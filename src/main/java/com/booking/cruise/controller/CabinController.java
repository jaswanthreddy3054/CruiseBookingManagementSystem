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

    @Autowired private CruiseService cruiseService;
    @Autowired private UserRepository userRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private PaymentRepository paymentRepository;

    // 1. CONFIRM BOOKING (Initial creation before payment)
    @PostMapping("/confirm")
    public String processBooking(@RequestParam("cruiseId") int cruiseId, 
                                 @RequestParam("cabinType") String cabinType, 
                                 HttpSession session, Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        User user = userRepository.findByUsername(username).orElseThrow();
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);
        
        // Calculate price for display on payment page
        double finalPrice = cruise.getPrice();
        if(cabinType.equalsIgnoreCase("Deluxe")) finalPrice += 5000;
        else if(cabinType.equalsIgnoreCase("Suite")) finalPrice += 15000;

        // Create the PENDING reservation
        CabinReservation res = new CabinReservation();
        res.setCustomer(user);
        res.setCruise(cruise);
        // Convert string from form to Enum safely
        res.setCabinType(CabinType.valueOf(cabinType.trim().toUpperCase()));
        res.setBookingDate(LocalDate.now());
        res.setStatus(ReservationStatus.PENDING);
        CabinReservation savedRes = reservationRepository.save(res);

        // Pass data to the payment page
        model.addAttribute("reservationId", savedRes.getReservationId());
        model.addAttribute("cruise", cruise);
        model.addAttribute("cabinType", cabinType);
        model.addAttribute("totalPrice", finalPrice);
        
        return "payment-page";
    }

    // 2. PROCESS PAYMENT (Finalize the booking)
    
    
    @PostMapping("/process-payment")
    public String processPayment(@RequestParam Integer reservationId, 
                                 @RequestParam String cardHolderName,
                                 @RequestParam String cardNumber, 
                                 @RequestParam String expiryDate,
                                 @RequestParam String cvv) {
        
        return reservationRepository.findById(reservationId).map(res -> {
            Payment payment = new Payment();
            payment.setReservation(res);
            payment.setCardHolderName(cardHolderName);
            payment.setCardNumber(cardNumber);
            payment.setExpiryDate(expiryDate);
            payment.setCvv(cvv);
            
            double amount = res.getCruise().getPrice();
            if(res.getCabinType() == CabinType.DELUXE) {
                amount += 5000;
            } else if(res.getCabinType() == CabinType.SUITE) { 
                amount += 15000;
            }
            
            payment.setPaymentAmount(amount);
            payment.setPaymentStatus("SUCCESS");
            paymentRepository.save(payment);
            
            // CHANGE: Do NOT set to CONFIRMED. Keep it PENDING for Admin to review.
            // res.setStatus(ReservationStatus.CONFIRMED); <-- REMOVED
            // res.setStatus(ReservationStatus.PENDING); <-- It is already PENDING from creation
            
            return "redirect:/reservations/success?id=" + reservationId;
        }).orElse("redirect:/error");
    }
    
    
    // 3. SUCCESS PAGE (Fixed to match your HTML file)
    @GetMapping("/success")
    public String showSuccessPage(@RequestParam("id") Integer id, Model model) {
        // FIX 1: Map 'id' to 'reservationId' because success.html uses ${reservationId}
        model.addAttribute("reservationId", id);
        
        // FIX 2: Return "success" because your file is named 'success.html'
        // (Do NOT return "booking-success", that file does not exist)
        return "success"; 
    }
    
    // 4. MY BOOKINGS LIST
    @GetMapping("/my-bookings")
    public String showMyBookings(HttpSession session, Model model) {
        String username = (String) session.getAttribute("user");
        if (username == null) return "redirect:/login";

        User user = userRepository.findByUsername(username).orElseThrow();
        List<CabinReservation> userBookings = reservationRepository.findByCustomer(user);
        
        model.addAttribute("bookings", userBookings);
        return "my-bookings";
    }
    
    // 5. SHOW BOOKING FORM (Step 1)
    @GetMapping("/book")
    public String showBookingForm(@RequestParam("cruiseId") int cruiseId, HttpSession session, Model model) {
        if (session.getAttribute("user") == null) return "redirect:/login";
        
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);
        model.addAttribute("cruise", cruise);
        return "booking-form";
    }
    
    
    
    
}