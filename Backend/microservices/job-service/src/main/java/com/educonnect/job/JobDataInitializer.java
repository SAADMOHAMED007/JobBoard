package com.educonnect.job;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Conserve les deux offres de demonstration historiquement exposees par le
 * service Job (GET /api/jobs/1 et /api/jobs/2).
 */
@Component
public class JobDataInitializer implements CommandLineRunner {

    private final JobRepository jobRepository;

    public JobDataInitializer(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) {
        if (jobRepository.count() > 0) {
            return;
        }
        jobRepository.save(new Job("Développeur Java",
                "Développement d'applications Java et Spring Boot", true, LocalDate.of(2026, 12, 2)));
        jobRepository.save(new Job("Ingénieur logiciel",
                "Conception et développement de services backend", true, LocalDate.of(2026, 12, 2)));
    }
}
