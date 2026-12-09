package com.educonnect.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class JobProducerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private JobProducer jobProducer;

    @Test
    void publieLeMessageDansLaQueueJobQueue() {
        String message = "Nouvelle offre disponible : Développeur Java";

        jobProducer.envoyerNotification(message);

        verify(rabbitTemplate).convertAndSend("jobQueue", message);
    }
}
