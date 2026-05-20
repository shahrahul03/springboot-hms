package com.hms.service;

import com.hms.dto.PrescriptionDto;
import java.io.ByteArrayInputStream;
import java.util.List;

public interface PrescriptionService {
    List<PrescriptionDto> getAllPrescriptions();
    List<PrescriptionDto> getPrescriptionsByPatient(Long patientId);
    List<PrescriptionDto> getPrescriptionsByDoctor(Long doctorId);
    PrescriptionDto getPrescriptionById(Long id);
    PrescriptionDto createPrescription(PrescriptionDto dto);
    ByteArrayInputStream downloadPrescriptionPdf(Long id);
}
