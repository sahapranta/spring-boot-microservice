package com.pm.patientservice.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pm.patientservice.dto.PatientRequestDto;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exceptions.DuplicateResourceException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final PatientMapper patientMapper;
    private final KafkaProducer kafkaProducer;

    public PatientService(
            PatientRepository patientRepository,
            PatientMapper patientMapper,
            BillingServiceGrpcClient billingServiceGrpcClient,
            KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    public List<PatientResponseDTO> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        return patients.stream()
                .map(patientMapper::toDto)
                .toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDto patientRequestDto) {
        if (patientRepository.existsByEmail(patientRequestDto.email())) {
            throw new DuplicateResourceException("Email already exists: " +
                    patientRequestDto.email());
        }

        Patient savedPatient = patientRepository.save(
                patientMapper.fromDto(patientRequestDto));

        billingServiceGrpcClient.createBillingAccount(
                savedPatient.getId().toString(),
                savedPatient.getName(),
                savedPatient.getEmail());

        kafkaProducer.sendEvent(savedPatient);

        return patientMapper.toDto(savedPatient);
    }

    public PatientResponseDTO getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + id));
        return patientMapper.toDto(patient);
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDto dto) {
        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + id));

        if (!existingPatient.getEmail().equals(dto.email()) &&
                patientRepository.existsByEmail(dto.email())) {
            throw new DuplicateResourceException("Email already exists: " + dto.email());
        }

        existingPatient.setName(dto.name());
        existingPatient.setEmail(dto.email());
        existingPatient.setAddress(dto.address());
        existingPatient.setDateOfBirth(dto.dateOfBirth());
        existingPatient.setRegisteredDate(dto.registeredDate());

        Patient updatedPatient = patientRepository.save(existingPatient);
        return patientMapper.toDto(updatedPatient);
    }

    public void deletePatient(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new IllegalArgumentException("Patient not found with id: " + id);
        }
        patientRepository.deleteById(id);
    }
}
