package com.hms.controller.web;

import com.hms.dto.DoctorDto;
import com.hms.entity.User;
import com.hms.security.CustomUserDetails;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/doctor")
public class DoctorWebController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        DoctorDto doctor = doctorService.getDoctorByUsername(user.getUsername());
        model.addAttribute("doctor", doctor);
        model.addAttribute("appointments", appointmentService.getAppointmentsByDoctor(doctor.getId()));
        model.addAttribute("username", user.getUsername());
        return "doctor/DoctorDashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        DoctorDto doctor = doctorService.getDoctorByUsername(user.getUsername());
        model.addAttribute("doctor", doctor);
        return "doctor/Profile";
    }

    @PostMapping("/appointment/update")
    public String updateStatus(@RequestParam Long appointmentId,
                               @RequestParam String status) {
        appointmentService.updateStatus(appointmentId, status);
        return "redirect:/doctor/dashboard?updated=true";
    }
}
