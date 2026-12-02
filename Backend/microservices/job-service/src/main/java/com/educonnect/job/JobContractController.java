package com.educonnect.job;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
public class JobContractController {

    private final ConcurrentMap<Long, JobResponse> jobs = new ConcurrentHashMap<>();

    public JobContractController() {
        jobs.put(1L, new JobResponse(1L, "Développeur Java",
                "Développement d'applications Java et Spring Boot", true, LocalDate.of(2026, 12, 2)));
        jobs.put(2L, new JobResponse(2L, "Ingénieur logiciel",
                "Conception et développement de services backend", true, LocalDate.of(2026, 12, 2)));
    }

    @GetMapping("/api/jobs/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        JobResponse job = jobs.get(id);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre d'emploi introuvable.");
        }
        return job;
    }

    @PatchMapping("/api/jobs/{id}/availability")
    public JobResponse updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        JobResponse updated = jobs.computeIfPresent(id,
                (jobId, current) -> new JobResponse(current.id(), current.name(), current.description(),
                        available, current.date()));
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre d'emploi introuvable.");
        }
        return updated;
    }

    public record JobResponse(Long id, String name, String description, Boolean available, LocalDate date) {
    }
}
