package com.pm.patientservice.dto;

import java.time.LocalDate;

import com.pm.patientservice.dto.validators.CreatePatientValidationGroup;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record PatientRequestDto(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name must not exceed 100 characters") String name,
        @NotBlank(message = "Email is required") @Email(message = "Email should be valid") String email,
        @NotBlank(message = "Address is required") String address,
        @NotNull(message = "Date of birth is required") @Past(message = "Date of birth must be valid") LocalDate dateOfBirth,
        @NotNull(groups = CreatePatientValidationGroup.class, message = "Registered date is required") LocalDate registeredDate) {
    public PatientRequestDto {
        if (registeredDate == null) {
            registeredDate = LocalDate.now();
        }
    }
}
