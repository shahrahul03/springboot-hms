package com.hms.service.impl;

import com.hms.dto.DoctorDto;
import com.hms.entity.Doctor;
import com.hms.entity.User;
import com.hms.enums.Role;
import com.hms.exception.DuplicateUserException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;
import com.hms.service.DoctorService;
import com.hms.util.MapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MapperUtil mapper;

    @Override
    public List<DoctorDto> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(mapper::mapToDoctorDto)
                .collect(Collectors.toList());
    }

    @Override
    public DoctorDto getDoctorById(Long id) {
        Doctor d = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
        return mapper.mapToDoctorDto(d);
    }

    @Override
    @Transactional
    public DoctorDto saveDoctor(DoctorDto dto) {
        Doctor doctor;
        if (dto.getId() != null) {
            doctor = doctorRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + dto.getId()));
            doctor.setName(dto.getName());
            doctor.setSpecialization(dto.getSpecialization());
            doctor.setAvailableDays(dto.getAvailableDays());
            doctor.setFees(dto.getFees());
        } else {
            if (userRepository.findByUsername(dto.getUser().getUsername()).isPresent()) {
                throw new DuplicateUserException("Username is already taken!");
            }
            User user = new User();
            user.setUsername(dto.getUser().getUsername());
            user.setPassword(passwordEncoder.encode(dto.getUser().getPassword()));
            user.setRole(Role.DOCTOR);
            user.setActive(true);

            doctor = new Doctor();
            doctor.setUser(user);
            doctor.setName(dto.getName());
            doctor.setSpecialization(dto.getSpecialization());
            doctor.setAvailableDays(dto.getAvailableDays());
            doctor.setFees(dto.getFees());
        }
        Doctor saved = doctorRepository.save(doctor);
        return mapper.mapToDoctorDto(saved);
    }

    @Override
    public DoctorDto getDoctorByUsername(String username) {
        Doctor d = doctorRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with username: " + username));
        return mapper.mapToDoctorDto(d);
    }

    @Override
    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
        doctorRepository.delete(doctor);
    }
}
