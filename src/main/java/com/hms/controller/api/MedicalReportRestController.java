package com.hms.controller.api;

import com.hms.dto.MedicalReportDto;
import com.hms.service.MedicalReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class MedicalReportRestController {

    @Autowired
    private MedicalReportService medicalReportService;

    @PostMapping("/upload")
    public ResponseEntity<MedicalReportDto> uploadReport(@RequestParam("patientId") Long patientId,
                                                         @RequestParam(value = "doctorId", required = false) Long doctorId,
                                                         @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(medicalReportService.uploadReport(patientId, doctorId, file));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalReportDto>> getReportsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(medicalReportService.getReportsByPatient(patientId));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadReport(@PathVariable Long id) throws IOException {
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
