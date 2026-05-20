package com.hms.util;

import com.hms.dto.*;
import com.hms.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MapperUtil {

    public UserDto mapToUserDto(User user) {
        if (user == null) return null;
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        return dto;
    }

    public PatientDto mapToPatientDto(Patient patient) {
        if (patient == null) return null;
        PatientDto dto = new PatientDto();
        dto.setId(patient.getId());
        dto.setName(patient.getName());
        dto.setGender(patient.getGender());
        dto.setContact(patient.getContact());
        dto.setUser(mapToUserDto(patient.getUser()));
        return dto;
    }

    public DoctorDto mapToDoctorDto(Doctor doctor) {
        if (doctor == null) return null;
        DoctorDto dto = new DoctorDto();
        dto.setId(doctor.getId());
        dto.setName(doctor.getName());
        dto.setSpecialization(doctor.getSpecialization());
        dto.setAvailableDays(doctor.getAvailableDays());
        dto.setFees(doctor.getFees());
        dto.setUser(mapToUserDto(doctor.getUser()));
        return dto;
    }

    public AppointmentDto mapToAppointmentDto(Appointment appt) {
        if (appt == null) return null;
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appt.getId());
        dto.setDate(appt.getDate());
        dto.setTime(appt.getTime());
        dto.setStatus(appt.getStatus());
        if (appt.getPatient() != null) {
            dto.setPatientId(appt.getPatient().getId());
            dto.setPatientName(appt.getPatient().getName());
        }
        if (appt.getDoctor() != null) {
            dto.setDoctorId(appt.getDoctor().getId());
            dto.setDoctorName(appt.getDoctor().getName());
        }
        return dto;
    }

    public PrescriptionDto mapToPrescriptionDto(Prescription pres) {
        if (pres == null) return null;
        PrescriptionDto dto = new PrescriptionDto();
        dto.setId(pres.getId());
        dto.setMedicineName(pres.getMedicineName());
        dto.setDosage(pres.getDosage());
        dto.setInstructions(pres.getInstructions());
        dto.setDate(pres.getDate());
        if (pres.getAppointment() != null) {
            dto.setAppointmentId(pres.getAppointment().getId());
        }
        if (pres.getPatient() != null) {
            dto.setPatientId(pres.getPatient().getId());
            dto.setPatientName(pres.getPatient().getName());
        }
        if (pres.getDoctor() != null) {
            dto.setDoctorId(pres.getDoctor().getId());
            dto.setDoctorName(pres.getDoctor().getName());
        }
        return dto;
    }

    public MedicalReportDto mapToMedicalReportDto(MedicalReport rep) {
        if (rep == null) return null;
        MedicalReportDto dto = new MedicalReportDto();
        dto.setId(rep.getId());
        dto.setFileName(rep.getFileName());
        dto.setFileType(rep.getFileType());
        dto.setFilePath(rep.getFilePath());
        if (rep.getPatient() != null) {
            dto.setPatientId(rep.getPatient().getId());
            dto.setPatientName(rep.getPatient().getName());
        }
        if (rep.getUploadedBy() != null) {
            dto.setUploadedById(rep.getUploadedBy().getId());
            dto.setUploadedByName(rep.getUploadedBy().getName());
        }
        if (rep.getCreatedAt() != null) {
            dto.setCreatedAt(rep.getCreatedAt().toLocalDate().toString());
        }
        return dto;
    }
}
