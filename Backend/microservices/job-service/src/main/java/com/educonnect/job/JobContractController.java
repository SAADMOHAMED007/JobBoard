package com.educonnect.job;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class JobContractController {

    private final JobService jobService;

    public JobContractController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/api/jobs")
    public ResponseEntity<JobResponse> create(@RequestBody JobRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    @GetMapping("/api/jobs/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        return jobService.getJob(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre d'emploi introuvable."));
    }

    @PatchMapping("/api/jobs/{id}/availability")
    public JobResponse updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return jobService.updateAvailability(id, available)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre d'emploi introuvable."));
    }
}
