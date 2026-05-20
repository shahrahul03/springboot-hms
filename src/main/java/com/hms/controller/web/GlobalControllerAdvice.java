package com.hms.controller.web;

import com.hms.entity.User;
import com.hms.repository.DoctorRepository;
import com.hms.service.PatientService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientService patientService;

    @ModelAttribute("currentPath")
    public String getCurrentPath(HttpServletRequest request) {
        if (request == null) return "";
        String uri = request.getRequestURI();
        return uri != null ? uri : "";
    }

    @ModelAttribute("displayName")
    public String getDisplayName(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        String username = authentication.getName();

        var authorities = authentication.getAuthorities();
        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "Admin";
        }

        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"))) {
            var doctorOpt = doctorRepository.findByUserUsername(username);
            if (doctorOpt.isPresent()) {
                return "Dr. " + doctorOpt.get().getName();
            }
            return "Dr. " + username;
        }

        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"))) {
            try {
                var patient = patientService.getPatientByUsername(username);
                if (patient != null && patient.getName() != null) {
                    return patient.getName();
                }
            } catch (Exception e) {
                // fallback
            }
            return username;
        }

        return username;
    }
}
