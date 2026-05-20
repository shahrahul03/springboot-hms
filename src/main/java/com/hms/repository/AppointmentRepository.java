package com.hms.repository;
import com.hms.entity.Appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Get all appointments for a specific patient
    List<Appointment> findByPatientId(Long patientId);

    // Get all appointments for a specific doctor
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByStatus(String status);
    List<Appointment> findByDate(String date);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, String status);
    List<Appointment> findByPatientIdAndStatus(Long patientId, String status);

    long countByStatus(String status);
}
