package com.hms.controller.api;

import com.hms.dto.AppointmentDto;
import com.hms.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentRestController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public ResponseEntity<List<AppointmentDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @PostMapping("/book")
    public ResponseEntity<AppointmentDto> bookAppointment(@RequestBody AppointmentDto dto) {
        return ResponseEntity.ok(appointmentService.bookAppointment(dto));
    }
}
