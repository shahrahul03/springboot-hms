package com.hms.service;

import com.hms.dto.AppointmentDto;
import java.util.List;

public interface AppointmentService {
    AppointmentDto bookAppointment(AppointmentDto dto);
    List<AppointmentDto> getAppointmentsByPatient(Long patientId);
    List<AppointmentDto> getAppointmentsByDoctor(Long doctorId);
    List<AppointmentDto> getAllAppointments();
    boolean updateStatus(Long appointmentId, String status);
    AppointmentDto getAppointmentById(Long id);
}
