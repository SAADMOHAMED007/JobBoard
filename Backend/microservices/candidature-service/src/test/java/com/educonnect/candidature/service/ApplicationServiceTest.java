package com.educonnect.candidature.service;

import com.educonnect.candidature.dto.ApplicationRequest;
import com.educonnect.candidature.dto.JobDto;
import com.educonnect.candidature.exception.DuplicateApplicationException;
import com.educonnect.candidature.exception.FutureApplicationDateException;
import com.educonnect.candidature.exception.JobUnavailableException;
import com.educonnect.candidature.feign.CandidatClient;
import com.educonnect.candidature.feign.JobClient;
import com.educonnect.candidature.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository repository;

    @Mock
    private CandidatClient candidatClient;

    @Mock
    private JobClient jobClient;

    @InjectMocks
    private ApplicationService applicationService;

    @Test
    void createsApplicationWithTodayWhenDateIsMissing() {
        when(jobClient.getJob(2L)).thenReturn(availableJob(2L));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = applicationService.create(new ApplicationRequest(1L, 2L, "Motivation", null));

        assertEquals(LocalDate.now(), response.applicationDate());
        assertEquals(1L, response.candidateId());
        verify(candidatClient).getCandidate(1L);
    }

    @Test
    void rejectsUnavailableJobBeforeCheckingForDuplicates() {
        when(jobClient.getJob(1L)).thenReturn(new JobDto(1L, "Java", "Backend", false, LocalDate.now()));

        assertThrows(JobUnavailableException.class,
                () -> applicationService.create(new ApplicationRequest(1L, 1L, "Motivation", null)));

        verify(repository, never()).existsByCandidateIdAndJobId(1L, 1L);
    }

    @Test
    void rejectsDuplicateApplications() {
        when(jobClient.getJob(1L)).thenReturn(availableJob(1L));
        when(repository.existsByCandidateIdAndJobId(1L, 1L)).thenReturn(true);

        assertThrows(DuplicateApplicationException.class,
                () -> applicationService.create(new ApplicationRequest(1L, 1L, "Motivation", null)));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsFutureApplicationDateAfterRemoteValidation() {
        when(jobClient.getJob(1L)).thenReturn(availableJob(1L));

        assertThrows(FutureApplicationDateException.class,
                () -> applicationService.create(new ApplicationRequest(1L, 1L, "Motivation",
                        LocalDate.now().plusDays(1))));

        verify(repository).existsByCandidateIdAndJobId(1L, 1L);
        verify(repository, never()).save(any());
    }

    private JobDto availableJob(Long id) {
        return new JobDto(id, "Java", "Backend", true, LocalDate.now());
    }
}
