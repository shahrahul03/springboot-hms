package com.hms.service.impl;

import com.hms.dto.MedicalReportDto;
import com.hms.entity.Doctor;
import com.hms.entity.MedicalReport;
import com.hms.entity.Patient;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.DoctorRepository;
import com.hms.repository.MedicalReportRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.FileStorageService;
import com.hms.service.MedicalReportService;
import com.hms.util.MapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalReportServiceImpl implements MedicalReportService {

    @Autowired
    private MedicalReportRepository medicalReportRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MapperUtil mapper;

    @Override
    public List<MedicalReportDto> getAllReports() {
        return medicalReportRepository.findAll().stream()
                .map(mapper::mapToMedicalReportDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalReportDto> getReportsByPatient(Long patientId) {
        return medicalReportRepository.findByPatientId(patientId).stream()
                .map(mapper::mapToMedicalReportDto)
                .collect(Collectors.toList());
    }

    @Override
    public MedicalReportDto getReportById(Long id) {
        MedicalReport report = medicalReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical report not found with ID: " + id));
        return mapper.mapToMedicalReportDto(report);
    }

    @Override
    @Transactional
    public MedicalReportDto uploadReport(Long patientId, Long doctorId, MultipartFile file) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        Doctor doctor = null;
        if (doctorId != null) {
            doctor = doctorRepository.findById(doctorId).orElse(null);
        }

        // Store file using Secure FileStorageService
        String storedFileName = fileStorageService.storeFile(file);

        // Get extension / file type
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toUpperCase();

        MedicalReport report = new MedicalReport();
        report.setFileName(originalFileName);
        report.setFileType(extension);
        report.setFilePath(storedFileName);
        report.setPatient(patient);
        report.setUploadedBy(doctor);

        MedicalReport saved = medicalReportRepository.save(report);
        return mapper.mapToMedicalReportDto(saved);
    }

    @Override
    public Path getReportFilePath(Long id) {
        MedicalReport report = medicalReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical report not found with ID: " + id));
        return fileStorageService.getFilePath(report.getFilePath());
    }
}
