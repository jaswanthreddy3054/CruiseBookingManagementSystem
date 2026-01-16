package com.booking.cruise.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestParam;

import com.booking.cruise.entity.CruisePackage;

import com.booking.cruise.entity.SupportTicket;

import com.booking.cruise.entity.User;

import com.booking.cruise.repository.CruiseRepository;

import com.booking.cruise.repository.TicketRepository;

import com.booking.cruise.repository.UserRepository;

 
import jakarta.servlet.http.HttpSession;

@Controller

public class SupportController {

    @Autowired private TicketRepository ticketRepository;

    @Autowired private UserRepository userRepository;

    @Autowired private CruiseRepository cruiseRepository;

    // --- PASSENGER: Show Support Form ---

    @GetMapping("/support")

    public String showSupportForm(HttpSession session, Model model) {

        if (session.getAttribute("user") == null) return "redirect:/login";

        List<CruisePackage> allCruises = cruiseRepository.findAll();

        model.addAttribute("cruises", allCruises);

        return "support-form";

    }

    // --- PASSENGER: Raise Ticket ---

    @PostMapping("/support/raise")

    public String raiseTicket(@RequestParam String cruiseName,

                              @RequestParam String cabinType,

                              @RequestParam String subject,

                              @RequestParam String description,

                              HttpSession session) {

        String username = (String) session.getAttribute("user");

        User user = userRepository.findByUsername(username).orElse(null);

        // 2. If user is not present, redirect to register
        if (user == null) {
            return "redirect:/register";
        }
        
        SupportTicket ticket = new SupportTicket();

        ticket.setUser(user);

        ticket.setCruiseName(cruiseName);

        ticket.setCabinType(cabinType);

        ticket.setSubject(subject);

        ticket.setDescription(description);

        // Ensure default status is set

        if (ticket.getStatus() == null) ticket.setStatus("Pending");

        ticketRepository.save(ticket);

        return "redirect:/my-support?ticketRaised=true";

    }

    // --- ADMIN: View All Tickets ( With Pagination & Sorting) ---

    @GetMapping("/admin/support/list")

    public String adminListTickets(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "8") int size,

            @RequestParam(defaultValue = "status") String sortField,

            @RequestParam(defaultValue = "asc") String sortDir,

            HttpSession session, 

            Model model) {

        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/login";

        // 1. Setup Sorting

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) 

                    ? Sort.by(sortField).ascending() 

                    : Sort.by(sortField).descending();
 
        // 2. Setup Pagination

        Pageable pageable = PageRequest.of(page, size, sort);

        // 3. Fetch Data

        Page<SupportTicket> ticketPage = ticketRepository.findAll(pageable);

        // 4. Pass Data to View

        model.addAttribute("tickets", ticketPage);

        model.addAttribute("currentPage", page);

        model.addAttribute("sortField", sortField);

        model.addAttribute("sortDir", sortDir);

        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "admin-support-list"; 

    }
 


    // --- ADMIN: Update Status ---

    @PostMapping("/admin/tickets/update")

    public String updateStatus(@RequestParam Long ticketId, @RequestParam String status) {

        SupportTicket ticket = ticketRepository.findById(ticketId).orElse(null);

        if(ticket != null) {
        	
        	ticket.setStatus(status); 

            ticketRepository.save(ticket);

            return "redirect:/admin/support/list?updated=true";
            
        }
         return "redirect:/admin/support/list";

    }

    // --- USER: My Support Tab ---

    @GetMapping("/my-support")

    public String userSupportTab(HttpSession session, Model model) {

        String username = (String) session.getAttribute("user");

        if (username == null) return "redirect:/login";

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) return "redirect:/register";
        
        model.addAttribute("myTickets", ticketRepository.findByUser(user));

        return "user-support-tab";

    }

}
 