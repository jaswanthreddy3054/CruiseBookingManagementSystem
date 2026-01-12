package com.booking.cruise.controller;
 
import com.booking.cruise.entity.CruisePackage;
import com.booking.cruise.entity.Feedback; // Import the Feedback Entity
import com.booking.cruise.repository.FeedbackRepository; // Import the Feedback Repository
import com.booking.cruise.service.CruiseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
 
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
 
@Controller
public class CruiseController {
    
    private final CruiseService cruiseService;
    private final FeedbackRepository feedbackRepository; // Inject the Repository
 
    // Constructor Injection for all dependencies
    @Autowired
    public CruiseController(CruiseService cruiseService, FeedbackRepository feedbackRepository) {
        this.cruiseService = cruiseService;
        this.feedbackRepository = feedbackRepository;
    }
 
    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equalsIgnoreCase(role);
    }
 
    // --- EXISTING CRUISE METHODS ---
 
    @GetMapping("/")
    public String home(Model model) {
        // 1. Get packages list and limit it
        List<CruisePackage> cruiseList = cruiseService.getAllPackagesSorted("newest");
        List<CruisePackage> limitedList = cruiseList.stream()
                                                    .limit(8)
                                                    .collect(Collectors.toList());
        model.addAttribute("cruises", limitedList);
        
        // 2. *** CRUCIAL FIX: Add an empty Feedback object for Thymeleaf form binding in index.html ***
        model.addAttribute("feedback", new Feedback());
        
        return "index";
    }
    
    @GetMapping("/packages/list")
    public String listPackages(@RequestParam(required = false) String sort, Model model) {
        List<CruisePackage> cruiseList = cruiseService.getAllPackagesSorted(sort);
        model.addAttribute("cruises", cruiseList);
        return "cruise-list";
    }
 
    @GetMapping("/packages/search")
    public String searchPackages(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(required = false) String duration,
                                 Model model) {
        List<CruisePackage> allCruises = cruiseService.getAllPackagesSorted("newest");
        List<CruisePackage> filtered = allCruises.stream()
            .filter(c -> keyword == null || keyword.isEmpty() ||
                         c.getDestination().toLowerCase().contains(keyword.toLowerCase()) ||
                         c.getName().toLowerCase().contains(keyword.toLowerCase()))
            .filter(c -> date == null || (c.getStartDate() != null && !c.getStartDate().isBefore(date)))
            .collect(Collectors.toList());
 
        if (duration != null && !duration.isEmpty()) {
            if (duration.equals("3")) {
                filtered = filtered.stream().filter(c -> c.getDuration() <= 5).collect(Collectors.toList());
            } else if (duration.equals("7")) {
                filtered = filtered.stream().filter(c -> c.getDuration() > 5).collect(Collectors.toList());
            }
        }
        model.addAttribute("cruises", filtered);
        return "cruise-list";
    }
 
    @GetMapping("/packages/details/{id}")
    public String details(@PathVariable int id, Model model) {
        CruisePackage cruise = cruiseService.getCruiseById(id);
        if (cruise == null) return "redirect:/packages/list";
        model.addAttribute("cruise", cruise);
        return "cruise-details";
    }
 
    @GetMapping("/packages/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("cruisePackage", new CruisePackage());
        return "add-package";
    }
 
    @PostMapping("/packages/save")

    public String saveCruise(@ModelAttribute("cruisePackage") CruisePackage cruise,

                             HttpSession session, Model model, RedirectAttributes redirectAttributes) {

        // 1. Security Check

        if (!isAdmin(session)) return "redirect:/login";

        try {

            // --- FIX START: Set Default Status if Missing ---

            // If the form didn't send a status (which happens on "Create New"), default to AVAILABLE

            if (cruise.getStatus() == null || cruise.getStatus().isEmpty()) {

                cruise.setStatus("AVAILABLE");

            }

            // --- FIX END ---
 
            // 2. Save Logic

            cruiseService.saveCruiseWithImage(cruise);

            // 3. Success Response

            redirectAttributes.addFlashAttribute("success", "Package created successfully!");

            return "redirect:/packages/list";

        } catch (Exception e) {

            // 4. Error Handling

            model.addAttribute("error", "Error: " + e.getMessage());

            return "add-package";

        }

    }
 
 
    @GetMapping("/packages/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("cruisePackage", cruiseService.getCruiseById(id));
        return "edit-package";
    }
 
    @PostMapping("/packages/update")
    public String updatePackage(@ModelAttribute("cruisePackage") CruisePackage cruise,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        
        if (!isAdmin(session)) return "redirect:/login";

        try {
            // Log for debugging (you can remove this later)
            System.out.println("Updating Cruise ID: " + cruise.getId());
            System.out.println("Start Point: " + cruise.getStartPoint());

            if (imageFile != null && !imageFile.isEmpty()) {
                cruiseService.saveCruiseWithImage(cruise, imageFile);
            } else {
                cruiseService.updateCruiseOnly(cruise);
            }

            redirectAttributes.addFlashAttribute("success", "Package updated successfully!");
            return "redirect:/packages/list";

        } catch (Exception e) {
            e.printStackTrace(); 
            model.addAttribute("error", "Update Error: " + e.getMessage());
            return "edit-package";
        }
    }
 
    @GetMapping("/packages/delete/{id}")
    public String deletePackage(@PathVariable("id") int id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            cruiseService.deleteCruise(id);
            redirectAttributes.addFlashAttribute("success", "Package deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Could not delete package.");
             // Log exception professionally
        }
        return "redirect:/packages/list";
    }
    
    // --- NEW FEEDBACK SUBMISSION METHOD ---
    
    /**
     * Handles the POST request from the footer's feedback form.
     * Delegates the save operation directly to the JPA Repository.
     */
    @PostMapping("/feedback/submit")
    public String submitFeedback(@ModelAttribute Feedback feedback, RedirectAttributes redirectAttributes) {
        
        try {
            // 1. Save the feedback entity to the database
            feedbackRepository.save(feedback);
            
            // 2. Add success flash message
            redirectAttributes.addFlashAttribute(
                "feedbackSuccess",
                "Thank you for your feedback! It has been successfully submitted."
            );
        } catch (Exception e) {
             // 3. Handle failure professionally
             redirectAttributes.addFlashAttribute(
                "feedbackError",
                "We were unable to submit your feedback at this time. Please try again."
            );
             // In a real application, a Logger (e.g., SLF4J) should be used here.
        }
 
        // 4. Redirect back to the home page (which is mapped to /)
        return "redirect:/";
    }
    
    
    
    

    
//    @GetMapping("/admin/feedbacks")
//    public String viewFeedbacks(Model model) {
//        List<Feedback> feedbacks = feedbackRepository.findAll();
//        model.addAttribute("feedbacks", feedbacks);
//        // Add this to prevent the footer form on the layout from crashing
//        model.addAttribute("feedback", new Feedback()); 
//        return "admin-feedbacks";
//    }
    
    @GetMapping("/admin/feedbacks")
    public String showFeedbacks(Model model) {
        // OLD: List<Feedback> feedbacks = feedbackRepository.findAll();
        
        // NEW: Fetch sorted data (Recent first)
        List<Feedback> feedbacks = feedbackRepository.findAllByOrderBySubmissionDateDesc();
        
        model.addAttribute("feedbacks", feedbacks);
        return "admin-feedbacks";
    }
    
}