package com.hms.service;

import com.hms.dto.PatientDto;
import java.util.List;

public interface PatientService {
    PatientDto registerPatient(PatientDto patientDto);
    List<PatientDto> getAllPatients();
    PatientDto getPatientById(Long id);
    PatientDto getPatientByUsername(String username);
    PatientDto updatePatient(PatientDto patientDto);
}
