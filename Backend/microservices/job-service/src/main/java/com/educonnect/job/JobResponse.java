package com.educonnect.job;

import java.time.LocalDate;

public record JobResponse(
        Long id,
        String name,
        String description,
        Boolean available,
        LocalDate date) {
}
