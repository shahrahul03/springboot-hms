package com.hms.controller.web;

import com.hms.dto.AppointmentDto;
import com.hms.dto.PatientDto;
import com.hms.dto.PrescriptionDto;
import com.hms.entity.User;
import com.hms.security.CustomUserDetails;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;
import com.hms.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;

@Controller
public class PrescriptionWebController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/doctor/prescribe/{appointmentId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public String showPrescribeForm(@PathVariable Long appointmentId, Model model) {
        AppointmentDto appointment = appointmentService.getAppointmentById(appointmentId);
        PrescriptionDto prescription = new PrescriptionDto();
        prescription.setAppointmentId(appointment.getId());
        prescription.setPatientId(appointment.getPatientId());
        prescription.setPatientName(appointment.getPatientName());
        prescription.setDoctorId(appointment.getDoctorId());
        prescription.setDoctorName(appointment.getDoctorName());

        model.addAttribute("prescription", prescription);
        return "doctor/Prescribe";
    }

    @PostMapping("/doctor/prescribe")
    @PreAuthorize("hasRole('DOCTOR')")
    public String savePrescription(@Valid @ModelAttribute("prescription") PrescriptionDto prescription,
                                   BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "doctor/Prescribe";
        }
        prescriptionService.createPrescription(prescription);
        // Mark appointment as Completed automatically when prescribed!
        appointmentService.updateStatus(prescription.getAppointmentId(), "Completed");
        return "redirect:/doctor/dashboard?prescribed=true";
    }

    @GetMapping("/patient/prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    public String viewPatientPrescriptions(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        PatientDto patient = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("prescriptions", prescriptionService.getPrescriptionsByPatient(patient.getId()));
        return "patient/MyPrescriptions";
    }

    @GetMapping("/prescriptions/download/{id}")
    @ResponseBody
    public ResponseEntity<InputStreamResource> downloadPrescriptionPdf(@PathVariable Long id) {
        ByteArrayInputStream bis = prescriptionService.downloadPrescriptionPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=prescription-" + id + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }
}
