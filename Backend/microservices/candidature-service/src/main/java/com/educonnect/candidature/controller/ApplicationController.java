package com.educonnect.candidature.controller;

import com.educonnect.candidature.dto.ApplicationDetailsResponse;
import com.educonnect.candidature.dto.ApplicationRequest;
import com.educonnect.candidature.dto.ApplicationResponse;
import com.educonnect.candidature.dto.UpdateApplicationRequest;
import com.educonnect.candidature.entity.Application;
import com.educonnect.candidature.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<ApplicationResponse> list(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return applicationService.findApplications(candidateId, jobId);
    }

    @GetMapping("/{id}")
    public ApplicationDetailsResponse get(@PathVariable Long id) {
        Application application = applicationService.getApplication(id);
        return new ApplicationDetailsResponse(
                new ApplicationResponse(application.getId(), application.getCandidateId(), application.getJobId(),
                        application.getMotivation(), application.getApplicationDate()),
                applicationService.getCandidate(application.getCandidateId()),
                applicationService.getJob(application.getJobId()));
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.create(request));
    }

    @PutMapping("/{id}")
    public ApplicationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateApplicationRequest request) {
        return applicationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
