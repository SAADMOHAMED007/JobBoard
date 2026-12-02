package com.educonnect.candidature.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record UpdateApplicationRequest(
        @NotBlank String motivation,
        LocalDate applicationDate) {
}
