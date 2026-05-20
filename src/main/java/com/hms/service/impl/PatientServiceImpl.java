package com.hms.service.impl;

import com.hms.dto.PatientDto;
import com.hms.entity.Patient;
import com.hms.entity.User;
import com.hms.enums.Role;
import com.hms.exception.DuplicateUserException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;
import com.hms.service.PatientService;
import com.hms.service.EmailService;
import com.hms.util.MapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private MapperUtil mapper;

    @Override
    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(mapper::mapToPatientDto)
                .collect(Collectors.toList());
    }

    @Override
    public PatientDto getPatientById(Long id) {
        Patient p = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + id));
        return mapper.mapToPatientDto(p);
    }

    @Override
    public PatientDto getPatientByUsername(String username) {
        Patient p = patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with username: " + username));
        return mapper.mapToPatientDto(p);
    }

    @Override
    @Transactional
    public PatientDto updatePatient(PatientDto dto) {
        Patient patient = patientRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + dto.getId()));
        patient.setName(dto.getName());
        patient.setGender(dto.getGender());
        patient.setContact(dto.getContact());
        if (dto.getUser() != null && dto.getUser().getPassword() != null && !dto.getUser().getPassword().isEmpty()) {
            patient.getUser().setPassword(passwordEncoder.encode(dto.getUser().getPassword()));
        }
        Patient saved = patientRepository.save(patient);
        return mapper.mapToPatientDto(saved);
    }

    @Override
    @Transactional
    public PatientDto registerPatient(PatientDto patientDto) {
        if (userRepository.findByUsername(patientDto.getUser().getUsername()).isPresent()) {
            throw new DuplicateUserException("Username is already taken!");
        }

        // Create User Entity
        User user = new User();
        user.setUsername(patientDto.getUser().getUsername());
        user.setPassword(passwordEncoder.encode(patientDto.getUser().getPassword()));
        user.setRole(Role.PATIENT);
        user.setActive(true);

        // Create Patient Entity
        Patient patient = new Patient();
        patient.setName(patientDto.getName());
        patient.setGender(patientDto.getGender());
        patient.setContact(patientDto.getContact());
        patient.setUser(user);

        Patient saved = patientRepository.save(patient);

        // Send confirmation email
        try {
            emailService.sendRegistrationEmail(user.getUsername(), patient.getName());
        } catch (Exception e) {
            System.err.println("Failed to send registration email: " + e.getMessage());
        }

        return mapper.mapToPatientDto(saved);
    }
}
