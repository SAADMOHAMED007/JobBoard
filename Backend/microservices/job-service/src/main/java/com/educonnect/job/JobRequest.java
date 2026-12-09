package com.educonnect.job;

import java.time.LocalDate;

public record JobRequest(
        String name,
        String description,
        Boolean available,
        LocalDate date) {
}
