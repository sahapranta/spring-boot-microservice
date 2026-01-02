package com.pm.patientservice.dto;

public record ErrorResponseDto(
        int status,
        String message,
        String details) {
}
