package com.educonnect.candidat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * Consommateur asynchrone des notifications d'offres d'emploi.
 */
@Service
public class JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(JobConsumer.class);

    @RabbitListener(queues = RabbitMQConfig.JOB_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
        log.info("Notification recue depuis RabbitMQ : {}", message);
    }
}
