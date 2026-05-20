package com.hms.controller.api;

import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.entity.Prescription;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsRestController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPatients", patientRepository.count());
        stats.put("totalDoctors", doctorRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("totalPrescriptions", prescriptionRepository.count());

        stats.put("approvedAppointments", appointmentRepository.countByStatus("Approved"));
        stats.put("pendingAppointments", appointmentRepository.countByStatus("Pending"));
        stats.put("rejectedAppointments", appointmentRepository.countByStatus("Rejected"));
        stats.put("completedAppointments", appointmentRepository.countByStatus("Completed"));

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/monthly-trends")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyTrends() {
        List<Appointment> all = appointmentRepository.findAll();
        List<Patient> patients = patientRepository.findAll();

        Map<String, Long> apptByMonth = new LinkedHashMap<>();
        Map<String, Long> patientByMonth = new LinkedHashMap<>();

        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        for (String m : months) {
            apptByMonth.put(m, 0L);
            patientByMonth.put(m, 0L);
        }

        for (Appointment a : all) {
            if (a.getCreatedAt() != null) {
                String key = months[a.getCreatedAt().getMonthValue() - 1];
                apptByMonth.merge(key, 1L, Long::sum);
            }
        }

        for (Patient p : patients) {
            if (p.getCreatedAt() != null) {
                String key = months[p.getCreatedAt().getMonthValue() - 1];
                patientByMonth.merge(key, 1L, Long::sum);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (String m : months) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("month", m);
            entry.put("appointments", apptByMonth.get(m));
            entry.put("patients", patientByMonth.get(m));
            result.add(entry);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/doctor-performance")
    public ResponseEntity<List<Map<String, Object>>> getDoctorPerformance() {
        List<Doctor> doctors = doctorRepository.findAll();
        List<Appointment> allAppts = appointmentRepository.findAll();

        Map<Long, List<Appointment>> byDoctor = allAppts.stream()
                .collect(Collectors.groupingBy(a -> a.getDoctor().getId()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Doctor d : doctors) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("name", d.getName());
            entry.put("specialization", d.getSpecialization());
            entry.put("appointments", (long) byDoctor.getOrDefault(d.getId(), Collections.emptyList()).size());
            result.add(entry);
        }

        result.sort((a, b) -> Long.compare((Long) b.get("appointments"), (Long) a.get("appointments")));

        return ResponseEntity.ok(result);
    }
}
