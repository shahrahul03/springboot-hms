package com.hms.controller.web;

import com.hms.dto.AppointmentDto;
import com.hms.dto.PatientDto;
import com.hms.dto.UserDto;
import com.hms.entity.User;
import com.hms.security.CustomUserDetails;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/patient")
public class PatientWebController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping("/home")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        PatientDto patientDto = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("patient", patientDto);
        return "patient/PatientHome";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        PatientDto patientDto = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("patient", patientDto);
        return "patient/Profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @ModelAttribute("patient") PatientDto dto,
                                @RequestParam(required = false) String newPassword,
                                @RequestParam(required = false) String confirmPassword,
                                Model model) {
        User user = userDetails.getUser();
        PatientDto current = patientService.getPatientByUsername(user.getUsername());
        dto.setId(current.getId());
        if (newPassword != null && !newPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "Passwords do not match!");
                model.addAttribute("patient", current);
                return "patient/Profile";
            }
            UserDto userDto = new UserDto();
            userDto.setUsername(user.getUsername());
            userDto.setPassword(newPassword);
            dto.setUser(userDto);
        }
        try {
            patientService.updatePatient(dto);
            model.addAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        PatientDto updated = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("patient", updated);
        return "patient/Profile";
    }

    @GetMapping("/book-appointment")
    public String bookAppointment(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("appointment", new AppointmentDto());
        return "patient/BookAppointment";
    }

    @PostMapping("/book")
    public String bookAppointment(@ModelAttribute("appointment") AppointmentDto appointmentDto,
                                  @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        PatientDto patientDto = patientService.getPatientByUsername(user.getUsername());
        appointmentDto.setPatientId(patientDto.getId());
        appointmentService.bookAppointment(appointmentDto);
        return "redirect:/patient/appointments?booked=true";
    }

    @GetMapping("/appointments")
    public String myAppointments(@RequestParam(required = false) String booked,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 Model model) {
        User user = userDetails.getUser();
        PatientDto patientDto = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("appointments", appointmentService.getAppointmentsByPatient(patientDto.getId()));
        if ("true".equals(booked)) {
            model.addAttribute("success", "Appointment booked successfully!");
        }
        return "patient/MyAppointments";
    }
}
