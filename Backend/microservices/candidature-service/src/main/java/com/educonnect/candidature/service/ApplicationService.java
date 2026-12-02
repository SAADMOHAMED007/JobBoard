package com.educonnect.candidature.service;

import com.educonnect.candidature.dto.ApplicationRequest;
import com.educonnect.candidature.dto.ApplicationResponse;
import com.educonnect.candidature.dto.CandidateDto;
import com.educonnect.candidature.dto.JobDto;
import com.educonnect.candidature.dto.UpdateApplicationRequest;
import com.educonnect.candidature.entity.Application;
import com.educonnect.candidature.exception.ApplicationNotFoundException;
import com.educonnect.candidature.exception.DuplicateApplicationException;
import com.educonnect.candidature.exception.FutureApplicationDateException;
import com.educonnect.candidature.exception.JobUnavailableException;
import com.educonnect.candidature.feign.CandidatClient;
import com.educonnect.candidature.feign.JobClient;
import com.educonnect.candidature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(
            ApplicationRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> findApplications(Long candidateId, Long jobId) {
        List<Application> applications;
        if (candidateId != null && jobId != null) {
            applications = repository.findByCandidateIdAndJobId(candidateId, jobId)
                    .map(List::of)
                    .orElseGet(List::of);
        } else if (candidateId != null) {
            applications = repository.findByCandidateId(candidateId);
        } else if (jobId != null) {
            applications = repository.findByJobId(jobId);
        } else {
            applications = repository.findAll();
        }
        return applications.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Application getApplication(Long id) {
        return repository.findById(id).orElseThrow(() -> new ApplicationNotFoundException(id));
    }

    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        candidatClient.getCandidate(request.candidateId());
        JobDto job = jobClient.getJob(request.jobId());
        if (Boolean.FALSE.equals(job.available())) {
            throw new JobUnavailableException(request.jobId());
        }
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new DuplicateApplicationException();
        }
        LocalDate applicationDate = request.applicationDate() == null ? LocalDate.now() : request.applicationDate();
        validateDate(applicationDate);
        Application application = new Application(
                request.candidateId(), request.jobId(), request.motivation(), applicationDate);
        return toResponse(repository.save(application));
    }

    @Transactional
    public ApplicationResponse update(Long id, UpdateApplicationRequest request) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
        if (request.applicationDate() != null) {
            validateDate(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }
        application.setMotivation(request.motivation());
        return toResponse(repository.save(application));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ApplicationNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CandidateDto getCandidate(Long candidateId) {
        return candidatClient.getCandidate(candidateId);
    }

    @Transactional(readOnly = true)
    public JobDto getJob(Long jobId) {
        return jobClient.getJob(jobId);
    }

    private void validateDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new FutureApplicationDateException();
        }
    }

    private ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getCandidateId(),
                application.getJobId(),
                application.getMotivation(),
                application.getApplicationDate());
    }
}
