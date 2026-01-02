package com.pm.patientservice.mapper;

import com.pm.patientservice.dto.PatientRequestDto;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.model.Patient;

public interface PatientMapper {
    Patient fromDto(PatientRequestDto dto);
    PatientResponseDTO toDto(Patient patient);
}
