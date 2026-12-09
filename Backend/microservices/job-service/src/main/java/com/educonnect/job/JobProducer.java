package com.educonnect.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Producteur des notifications RabbitMQ publiees par le service Job.
 */
@Service
public class JobProducer {

    public static final String JOB_QUEUE = "jobQueue";

    private static final Logger log = LoggerFactory.getLogger(JobProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public JobProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend(JOB_QUEUE, message);
        log.info("Notification envoyée à RabbitMQ : {}", message);
    }
}
