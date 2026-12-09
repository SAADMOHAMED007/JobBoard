package com.educonnect.job;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobProducer jobProducer;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(jobRepository, new JobMapper(), jobProducer);
    }

    @Test
    void sauvegardeLOffrePuisPublieLeNomSauvegarde() {
        JobRequest request = new JobRequest("Développeur Java", "Description", true,
                LocalDate.of(2026, 12, 9));
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> {
            Job job = invocation.getArgument(0);
            job.setId(42L);
            return job;
        });

        JobResponse response = jobService.create(request);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.name()).isEqualTo("Développeur Java");
        verify(jobRepository).save(any(Job.class));
        verify(jobProducer).envoyerNotification("Nouvelle offre disponible : Développeur Java");
    }

    @Test
    void nePublieRienSiLaPersistanceEchoue() {
        JobRequest request = new JobRequest("Développeur Java", "Description", true,
                LocalDate.of(2026, 12, 9));
        when(jobRepository.save(any(Job.class))).thenThrow(new IllegalStateException("base indisponible"));

        assertThatThrownBy(() -> jobService.create(request))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(jobProducer);
    }

    @Test
    void refuseUneOffreSansNom() {
        JobRequest request = new JobRequest("  ", "Description", true, LocalDate.of(2026, 12, 9));

        assertThatThrownBy(() -> jobService.create(request))
                .isInstanceOf(IllegalArgumentException.class);

        verify(jobRepository, never()).save(any(Job.class));
        verifyNoInteractions(jobProducer);
    }

    @Test
    void retourneUneOffreExistante() {
        Job job = new Job("Ingénieur logiciel", "Backend", true, LocalDate.of(2026, 12, 2));
        job.setId(2L);
        when(jobRepository.findById(2L)).thenReturn(Optional.of(job));

        Optional<JobResponse> response = jobService.getJob(2L);

        assertThat(response).isPresent();
        assertThat(response.get().name()).isEqualTo("Ingénieur logiciel");
    }
}
