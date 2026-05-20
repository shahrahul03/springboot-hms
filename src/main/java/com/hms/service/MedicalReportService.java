package com.hms.service;

import com.hms.dto.MedicalReportDto;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

public interface MedicalReportService {
    List<MedicalReportDto> getAllReports();
    List<MedicalReportDto> getReportsByPatient(Long patientId);
    MedicalReportDto getReportById(Long id);
    MedicalReportDto uploadReport(Long patientId, Long doctorId, MultipartFile file);
    Path getReportFilePath(Long id);
}
