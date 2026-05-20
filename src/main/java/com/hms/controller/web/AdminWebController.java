package com.hms.controller.web;

import com.hms.dto.DoctorDto;
import com.hms.dto.UserDto;
import com.hms.entity.User;
import com.hms.enums.Role;
import com.hms.security.CustomUserDetails;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;
import com.hms.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        model.addAttribute("admin", user);
        return "admin/AdminProfile";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalDoctors", doctorService.getAllDoctors().size());
        model.addAttribute("totalPatients", patientService.getAllPatients().size());
        model.addAttribute("totalAppointments", appointmentService.getAllAppointments().size());
        model.addAttribute("totalPrescriptions", prescriptionService.getAllPrescriptions().size());

        var allAppointments = appointmentService.getAllAppointments();
        model.addAttribute("recentAppointments",
            allAppointments.stream().limit(8).collect(Collectors.toList()));
        model.addAttribute("todayAppointments",
            allAppointments.stream().filter(a -> {
                java.time.LocalDate today = java.time.LocalDate.now();
                return a.getDate() != null && a.getDate().equals(today.toString());
            }).count());

        return "admin/AdminDashboard";
    }

    @GetMapping("/doctors")
    public String viewDoctors(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "admin/ManageDoctors";
    }

    @GetMapping("/add-doctor")
    public String showAddDoctorForm(Model model) {
        DoctorDto doctorDto = new DoctorDto();
        doctorDto.setUser(new UserDto());
        model.addAttribute("doctor", doctorDto);
        return "admin/AddDoctor";
    }

    @PostMapping("/add-doctor")
    public String addDoctor(@Valid @ModelAttribute("doctor") DoctorDto doctorDto,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/AddDoctor";
        }
        if (doctorDto.getUser() != null) {
            doctorDto.getUser().setRole(Role.DOCTOR);
            doctorDto.getUser().setActive(true);
        }
        try {
            doctorService.saveDoctor(doctorDto);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/AddDoctor";
        }
        return "redirect:/admin/doctors?added=true";
    }

    @GetMapping("/delete-doctor/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return "redirect:/admin/doctors?deleted=true";
    }

    @GetMapping("/appointments")
    public String viewAppointments(@RequestParam(required = false) String updated, Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        if ("true".equals(updated)) {
            model.addAttribute("success", "Appointment status updated!");
        }
        return "admin/ManageAppointments";
    }

    @PostMapping("/appointment/update-status")
    public String updateStatus(@RequestParam Long appointmentId, @RequestParam String status) {
        appointmentService.updateStatus(appointmentId, status);
        return "redirect:/admin/appointments?updated=true";
    }
}
