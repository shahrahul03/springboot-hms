package com.hms.service.impl;

import com.hms.dto.AppointmentDto;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.AppointmentService;
import com.hms.service.EmailService;
import com.hms.util.MapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MapperUtil mapper;

    @Autowired
    private EmailService emailService;

    @Override
    public List<AppointmentDto> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(mapper::mapToAppointmentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentDto bookAppointment(AppointmentDto dto) {
        Patient p = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + dto.getPatientId()));
        Doctor d = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + dto.getDoctorId()));

        Appointment appt = new Appointment();
        appt.setPatient(p);
        appt.setDoctor(d);
        appt.setDate(dto.getDate());
        appt.setTime(dto.getTime());
        appt.setStatus("Pending");

        Appointment saved = appointmentRepository.save(appt);

        // Trigger Email Integration
        try {
            emailService.sendAppointmentConfirmation(p.getUser().getUsername(), p.getName(), saved.getDate(), saved.getTime());
        } catch (Exception e) {
            System.err.println("Failed to send appointment confirmation email: " + e.getMessage());
        }

        return mapper.mapToAppointmentDto(saved);
    }

    @Override
    public List<AppointmentDto> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(mapper::mapToAppointmentDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentDto> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(mapper::mapToAppointmentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean updateStatus(Long appointmentId, String status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));
        appointment.setStatus(status);
        appointmentRepository.save(appointment);

        // Send Status Update Email
        try {
            Patient p = appointment.getPatient();
            emailService.sendAppointmentStatusUpdate(p.getUser().getUsername(), p.getName(), status);
        } catch (Exception e) {
            System.err.println("Failed to send appointment status update email: " + e.getMessage());
        }

        return true;
    }

    @Override
    public AppointmentDto getAppointmentById(Long id) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
        return mapper.mapToAppointmentDto(appt);
    }
}
