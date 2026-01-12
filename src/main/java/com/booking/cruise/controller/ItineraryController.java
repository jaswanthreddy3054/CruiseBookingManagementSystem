package com.booking.cruise.controller;
 
import java.util.List;
 
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
 
import com.booking.cruise.entity.CruisePackage;

import com.booking.cruise.entity.Itinerary;

import com.booking.cruise.service.CruiseService;

import com.booking.cruise.service.ItineraryService;
 
import jakarta.servlet.http.HttpSession;
 
@Controller

@RequestMapping("/itineraries")

public class ItineraryController {
 
    @Autowired private ItineraryService itineraryService;

    @Autowired private CruiseService cruiseService;
 
    // HELPER: Strict Admin Check

    private boolean isAdmin(HttpSession session) {

        String role = (String) session.getAttribute("role");

        return "ADMIN".equalsIgnoreCase(role);

    }
 
    

    @GetMapping("/list/{cruiseId}")

    public String listItineraries(@PathVariable Integer cruiseId, Model model) {

        // 1. Fetch the Itineraries as usual

        List<Itinerary> itineraries = itineraryService.getItineraryByCruise(cruiseId);

        // 2. Fetch the Cruise Package details to get the Name

        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);

        // 3. Add both to the model

        model.addAttribute("itineraries", itineraries);

        model.addAttribute("cruise", cruise); // Pass the whole object

        model.addAttribute("cruiseId", cruiseId); // Keep this for the "Add Day" links

        return "itinerary-list";

    }
 
    // --- SECURED ADMIN ACTIONS ---
 
    @GetMapping("/add/{cruiseId}")

    public String showAddForm(@PathVariable Integer cruiseId, Model model, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login"; // SECURITY ADDED
 
        model.addAttribute("itinerary", new Itinerary());

        model.addAttribute("cruiseId", cruiseId);

        return "itinerary-add";

    }
 
    @PostMapping("/add")

    public String addItinerary(@ModelAttribute Itinerary itinerary, 

                               @RequestParam Integer cruiseId, 

                               HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login"; // SECURITY ADDED
 
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);

        itinerary.setCruise(cruise);

        itineraryService.addItinerary(itinerary);

        return "redirect:/itineraries/list/" + cruiseId;

    }
 
    @GetMapping("/edit/{itineraryId}")

    public String showEditForm(@PathVariable Integer itineraryId, Model model, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login"; // SECURITY ADDED
 
        Itinerary itinerary = itineraryService.getItineraryById(itineraryId);

        model.addAttribute("itinerary", itinerary);

        model.addAttribute("cruiseId", itinerary.getCruise().getId());

        return "itinerary-edit";

    }
 
    @PostMapping("/update")

    public String updateItinerary(@ModelAttribute Itinerary itinerary, 

                                  @RequestParam Integer cruiseId, 

                                  HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login"; // SECURITY ADDED
 
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);

        itinerary.setCruise(cruise);

        itineraryService.updateItinerary(itinerary);

        return "redirect:/itineraries/list/" + cruiseId;

    }
 
    @GetMapping("/delete/{itineraryId}")

    public String deleteItinerary(@PathVariable Integer itineraryId, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login"; // SECURITY ADDED
 
        Itinerary itinerary = itineraryService.getItineraryById(itineraryId);

        Integer cruiseId = itinerary.getCruise().getId();

        itineraryService.deleteItinerary(itineraryId);

        return "redirect:/itineraries/list/" + cruiseId;

    }

}
 