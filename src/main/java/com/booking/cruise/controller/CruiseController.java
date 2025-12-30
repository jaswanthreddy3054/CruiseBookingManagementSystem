package com.booking.cruise.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Comparator;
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
import com.booking.cruise.repository.CruiseRepository;
import com.booking.cruise.service.CruiseService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/packages")
public class CruiseController {
    
    @Autowired 
    private CruiseService cruiseService;
    
    @Autowired
    private CruiseRepository cruiseRepository;
    
    public List<CruisePackage> getAllPackages() {
        return cruiseRepository.findAll();
    }
    	
    
    
    
    
    
    
    @GetMapping("/list")
    public String listPackages(@RequestParam(required = false) String sort, Model model) {
        List<CruisePackage> list = cruiseService.getAllPackages();

        if (list != null && !list.isEmpty()) {
            switch (sort != null ? sort : "") {
                case "priceLow":
                    list.sort(Comparator.comparingDouble(c -> java.util.Objects.requireNonNullElse(c.getPrice(), 0.0)));
                    break;
                case "priceHigh":
                    list.sort((a, b) -> Double.compare(
                        java.util.Objects.requireNonNullElse(b.getPrice(), 0.0),
                        java.util.Objects.requireNonNullElse(a.getPrice(), 0.0)
                    ));
                    break;
                case "duration":
                    list.sort(Comparator.comparingInt(c -> java.util.Objects.requireNonNullElse(c.getDuration(), 0)));
                    break;
                default:
                    Collections.reverse(list); // Newest first
            }
        }

        model.addAttribute("cruises", list);
        return "cruise-list";
    }
    
    
    
    
    
    
    
    @GetMapping("/details/{id}")
    public String details(@PathVariable int id, Model model) {
        // MATCHED: This name must match cruise-details.html
        model.addAttribute("cruise", cruiseService.getCruiseById(id));
        return "cruise-details";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("cruisePackage", new CruisePackage());
        return "add-package";
    }

    @PostMapping("/save")
    public String saveCruise(@ModelAttribute("cruisePackage") CruisePackage cruise) throws IOException {
        if (cruise.getImageFile() != null && !cruise.getImageFile().isEmpty()) {
            String fileName = cruise.getImageFile().getOriginalFilename();
            
            // Define path to project resources (for permanent storage)
            String uploadDir = "src/main/resources/static/assets/images/";
            Path filePath = Paths.get(uploadDir + fileName);
            
            // Ensure directories exist
            Files.createDirectories(filePath.getParent());
            
            // Copy file
            Files.copy(cruise.getImageFile().getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Save relative path for Thymeleaf
            cruise.setImageUrl("/assets/images/" + fileName);
        }
        cruiseService.addCruisePackage(cruise);
        return "redirect:/packages/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !role.equalsIgnoreCase("ADMIN")) return "redirect:/login";

        // MATCHED: Using cruisePackage here too
        model.addAttribute("cruisePackage", cruiseService.getCruiseById(id));
        return "edit-package"; 
    }

    @PostMapping("/update")
    public String updatePackage(@ModelAttribute("cruisePackage") CruisePackage cruise, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !role.equalsIgnoreCase("ADMIN")) return "redirect:/login";

        cruiseService.saveCruise(cruise);
        return "redirect:/reservations/admin/dashboard";
    }
}