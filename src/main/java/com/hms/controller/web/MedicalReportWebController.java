package com.hms.controller.web;

import com.hms.dto.DoctorDto;
import com.hms.dto.PatientDto;
import com.hms.entity.User;
import com.hms.security.CustomUserDetails;
import com.hms.service.DoctorService;
import com.hms.service.MedicalReportService;
import com.hms.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
public class MedicalReportWebController {

    @Autowired
    private MedicalReportService medicalReportService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/patient/reports")
    @PreAuthorize("hasRole('PATIENT')")
    public String viewPatientReports(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        User user = userDetails.getUser();
        PatientDto patient = patientService.getPatientByUsername(user.getUsername());
        model.addAttribute("reports", medicalReportService.getReportsByPatient(patient.getId()));
        model.addAttribute("patient", patient);
        return "patient/MyReports";
    }

    @PostMapping("/patient/reports/upload")
    @PreAuthorize("hasRole('PATIENT')")
    public String patientUploadReport(@AuthenticationPrincipal CustomUserDetails userDetails,
                                      @RequestParam("file") MultipartFile file) {
        User user = userDetails.getUser();
        PatientDto patient = patientService.getPatientByUsername(user.getUsername());
        if (!file.isEmpty()) {
            medicalReportService.uploadReport(patient.getId(), null, file);
        }
        return "redirect:/patient/reports?uploaded=true";
    }

    @GetMapping("/doctor/reports/patient/{patientId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public String viewPatientReportsByDoctor(@PathVariable Long patientId,
                                             @AuthenticationPrincipal CustomUserDetails userDetails,
                                             Model model) {
        User user = userDetails.getUser();
        // Lookup doctor
        DoctorDto doctor = doctorService.getAllDoctors().stream()
                .filter(d -> d.getUser().getUsername().equals(user.getUsername()))
                .findFirst().orElse(null);

        PatientDto patient = patientService.getPatientById(patientId);
        model.addAttribute("reports", medicalReportService.getReportsByPatient(patientId));
        model.addAttribute("patient", patient);
        model.addAttribute("doctor", doctor);
        return "doctor/PatientReports";
    }

    @PostMapping("/doctor/reports/upload")
    @PreAuthorize("hasRole('DOCTOR')")
    public String doctorUploadReport(@RequestParam("patientId") Long patientId,
                                     @RequestParam("doctorId") Long doctorId,
                                     @RequestParam("file") MultipartFile file) {
        if (!file.isEmpty()) {
            medicalReportService.uploadReport(patientId, doctorId, file);
        }
        return "redirect:/doctor/reports/patient/" + patientId + "?uploaded=true";
    }

    @GetMapping("/reports/download/{id}")
    @ResponseBody
    public ResponseEntity<Resource> downloadReportFile(@PathVariable Long id) throws IOException {
        Path filePath = medicalReportService.getReportFilePath(id);
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() || resource.isReadable()) {
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            throw new RuntimeException("Could not read file!");
        }
    }
}
