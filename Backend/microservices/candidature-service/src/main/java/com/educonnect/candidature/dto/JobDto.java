package com.educonnect.candidature.dto;

import java.time.LocalDate;

public record JobDto(
        Long id,
        String name,
        String description,
        Boolean available,
        LocalDate date) {
}
