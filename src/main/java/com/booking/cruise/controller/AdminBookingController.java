//package com.booking.cruise.controller;
//
//import com.booking.cruise.entity.CabinReservation;
//import com.booking.cruise.entity.ReservationStatus;
//import com.booking.cruise.repository.ReservationRepository;
//import com.booking.cruise.entity.Payment;
//import com.booking.cruise.repository.PaymentRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.util.List;
//
//@Controller
//@RequestMapping("/admin/bookings")
//public class AdminBookingController {
//
//
//
//
//
//
//
//
//
//
//    
//
//    @Autowired
//    private ReservationRepository reservationRepository;
//    @Autowired
//    private PaymentRepository paymentRepository;
//
//    @GetMapping("/pending")
//    public String viewPendingBookings(Model model) {
//        List<CabinReservation> pendingReservations = reservationRepository.findByStatus(ReservationStatus.PENDING);
//        // Fetch payments for each reservation
//        List<Payment> payments = paymentRepository.findAll();
//        model.addAttribute("pendingReservations", pendingReservations);
//        model.addAttribute("payments", payments);
//        return "pending-bookings";
//    }
//
//    @PostMapping("/approve")
//    public String approveBooking(@RequestParam("id") Integer reservationId) {
//        CabinReservation reservation = reservationRepository.findById(reservationId).orElse(null);
//        if (reservation != null && reservation.getStatus() == ReservationStatus.PENDING) {
//            reservation.setStatus(ReservationStatus.CONFIRMED);
//            reservationRepository.save(reservation);
//        }
//        return "redirect:/admin/bookings/pending";
//    }
//
//    @PostMapping("/reject")
//    public String rejectBooking(@RequestParam("id") Integer reservationId) {
//        CabinReservation reservation = reservationRepository.findById(reservationId).orElse(null);
//        if (reservation != null && reservation.getStatus() == ReservationStatus.PENDING) {
//            reservation.setStatus(ReservationStatus.CANCELLED);
//            reservationRepository.save(reservation);
//        }
//        return "redirect:/admin/bookings/pending";
//    }
//}
