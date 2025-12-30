package com.booking.cruise.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.booking.cruise.entity.CruisePackage;
import com.booking.cruise.entity.Itinerary;
import com.booking.cruise.service.CruiseService;
import com.booking.cruise.service.ItineraryService;

@Controller
@RequestMapping("/itineraries")
public class ItineraryController {
    @Autowired
    private ItineraryService itineraryService;
    @Autowired
    private CruiseService cruiseService;

    @GetMapping("/add/{cruiseId}")
    public String showAddForm(@PathVariable Integer cruiseId, Model model) {
        model.addAttribute("itinerary", new Itinerary());
        model.addAttribute("cruiseId", cruiseId);
        return "itinerary-add";
    }

    @PostMapping("/add")
    public String addItinerary(@ModelAttribute Itinerary itinerary, @RequestParam Integer cruiseId) {
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);
        itinerary.setCruise(cruise);
        itineraryService.addItinerary(itinerary);
        return "redirect:/itineraries/list/" + cruiseId;
    }

    @GetMapping("/list/{cruiseId}")
    public String listItineraries(@PathVariable Integer cruiseId, Model model) {
        List<Itinerary> itineraries = itineraryService.getItineraryByCruise(cruiseId);
        model.addAttribute("itineraries", itineraries);
        model.addAttribute("cruiseId", cruiseId);
        return "itinerary-list";
    }

    @GetMapping("/edit/{itineraryId}")
    public String showEditForm(@PathVariable Integer itineraryId, Model model) {
        Itinerary itinerary = itineraryService.getItineraryById(itineraryId);
        model.addAttribute("itinerary", itinerary);
        model.addAttribute("cruiseId", itinerary.getCruise().getId());
        return "itinerary-edit";
    }

    @PostMapping("/update")
    public String updateItinerary(@ModelAttribute Itinerary itinerary, @RequestParam Integer cruiseId) {
        CruisePackage cruise = cruiseService.getCruiseById(cruiseId);
        itinerary.setCruise(cruise);
        itineraryService.updateItinerary(itinerary);
        return "redirect:/itineraries/list/" + cruiseId;
    }

    @GetMapping("/delete/{itineraryId}")
    public String deleteItinerary(@PathVariable Integer itineraryId) {
        Itinerary itinerary = itineraryService.getItineraryById(itineraryId);
        Integer cruiseId = itinerary.getCruise().getId();
        itineraryService.deleteItinerary(itineraryId);
        return "redirect:/itineraries/list/" + cruiseId;
    }
}
