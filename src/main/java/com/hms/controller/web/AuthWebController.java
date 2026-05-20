package com.hms.controller.web;

import com.hms.dto.PatientDto;
import com.hms.service.PatientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthWebController {

    private static final Logger log = LoggerFactory.getLogger(AuthWebController.class);

    @Autowired
    private PatientService patientService;

    @GetMapping("/")
    public String home() {
        return "HomePage";
    }

    @GetMapping("/about")
    public String about() {
        return "AboutPage";
    }

    @GetMapping("/contact")
    public String contact() {
        return "ContactPage";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            Model model) {
        if (error != null) model.addAttribute("error", "Invalid username or password.");
        if (logout != null) model.addAttribute("msg", "You have been logged out successfully.");
        if (registered != null) model.addAttribute("msg", "Registration successful. Please login.");
        return "LoginForm";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("patientDto", new PatientDto());
        return "RegisterForm";
    }

    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("patientDto") PatientDto patientDto,
                                      BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "RegisterForm";
        }

        try {
            patientService.registerPatient(patientDto);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "RegisterForm";
        }

        return "redirect:/login?registered=true";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String subject,
                                @RequestParam String message,
                                Model model) {
        log.info("Contact form submission from {} <{}>: {}", name, email, subject);
        model.addAttribute("msg", "Thank you for your message! We will get back to you shortly.");
        return "ContactPage";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/403";
    }
}
