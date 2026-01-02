package com.pm.patientservice.mapper.impl;

import org.springframework.stereotype.Component;

import com.pm.patientservice.dto.PatientRequestDto;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;

@Component
public class PatientMapperImpl implements PatientMapper {

    @Override
    public Patient fromDto(PatientRequestDto dto) {
        return new Patient(
                null,
                dto.name(),
                dto.email(),
                dto.address(),
                dto.dateOfBirth(),
                dto.registeredDate());
    }

    @Override
    public PatientResponseDTO toDto(Patient patient) {
        return new PatientResponseDTO(
                patient.getId().toString(),
                patient.getName(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getDateOfBirth().toString());
    }

}
