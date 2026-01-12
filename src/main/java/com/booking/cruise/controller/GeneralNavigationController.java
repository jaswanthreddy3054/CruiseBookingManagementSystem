package com.booking.cruise.controller;


import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
 
@Controller

public class GeneralNavigationController {
 
    // --- Company Links ---
 
    // Handles the "Home" link from the footer: http://localhost:8080/cruise/

    
 
    // Handles the "Privacy Policy" link: http://localhost:8080/privacy

    @GetMapping("/privacy")

    public String showPrivacyPage() {

        // You must have a file named 'privacy.html' in your templates folder

        return "privacy";

    }
 
    // Handles the "Terms of Service" link: http://localhost:8080/terms

    @GetMapping("/terms")

    public String showTermsPage() {

        // You must have a file named 'terms.html' in your templates folder

        return "terms";

    }
 
    // --- Support Links ---
 
    // Handles the "FAQ" link: http://localhost:8080/faq

    @GetMapping("/faq")

    public String showFaqPage() {

        // You must have a file named 'faq.html' in your templates folder

        return "faq";

    }

    // Handles the "Contact Us" link: http://localhost:8080/contact

    @GetMapping("/contact")

    public String showContactPage() {

        // You must have a file named 'contact.html' in your templates folder

        return "contact";

    }

 
    // The /support link usually requires more complex logic, so ensure your existing

    // support controller is correctly mapped to "/support".

}
 