package com.pm.patientservice.dto;

import java.util.Optional;

public record SuccessResponseDto(
        int status,
        String message,
        Optional<String> details) {

}
