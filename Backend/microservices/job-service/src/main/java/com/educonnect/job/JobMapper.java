package com.educonnect.job;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class JobMapper {

    public Job toEntity(JobRequest request) {
        Job job = new Job();
        job.setName(request.name().trim());
        job.setDescription(request.description());
        job.setAvailable(request.available() == null ? Boolean.TRUE : request.available());
        job.setDate(request.date() == null ? LocalDate.now() : request.date());
        return job;
    }

    public JobResponse toResponse(Job job) {
        return new JobResponse(job.getId(), job.getName(), job.getDescription(),
                job.getAvailable(), job.getDate());
    }
}
