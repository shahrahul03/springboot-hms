package com.hms.service;

import com.hms.dto.DoctorDto;
import java.util.List;

public interface DoctorService {
    List<DoctorDto> getAllDoctors();
    DoctorDto getDoctorById(Long id);
    DoctorDto saveDoctor(DoctorDto doctorDto);
    void deleteDoctor(Long id);
    DoctorDto getDoctorByUsername(String username);
}
