package com.educonnect.job;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final JobProducer jobProducer;

    public JobService(JobRepository jobRepository, JobMapper jobMapper, JobProducer jobProducer) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
        this.jobProducer = jobProducer;
    }

    /**
     * Persiste l'offre puis publie une notification asynchrone.
     *
     * <p>La methode n'est volontairement pas annotee {@code @Transactional} :
     * {@link JobRepository#save(Object)} realise sa propre transaction et rend
     * la main apres le commit. Le message n'est donc publie qu'une fois l'offre
     * reellement enregistree. La publication et la persistance ne forment pas
     * une transaction atomique (voir README, limitations).</p>
     */
    public JobResponse create(JobRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Le nom de l'offre d'emploi est obligatoire.");
        }

        Job savedJob = jobRepository.save(jobMapper.toEntity(request));
        jobProducer.envoyerNotification("Nouvelle offre disponible : " + savedJob.getName());
        return jobMapper.toResponse(savedJob);
    }

    public Optional<JobResponse> getJob(Long id) {
        return jobRepository.findById(id).map(jobMapper::toResponse);
    }

    public Optional<JobResponse> updateAvailability(Long id, boolean available) {
        return jobRepository.findById(id)
                .map(job -> {
                    job.setAvailable(available);
                    return jobMapper.toResponse(jobRepository.save(job));
                });
    }
}
