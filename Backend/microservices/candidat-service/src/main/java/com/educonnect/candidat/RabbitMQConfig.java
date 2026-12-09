package com.educonnect.candidat;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ du service Candidat.
 *
 * <p>La queue est declaree au demarrage du service. Elle est durable afin de
 * conserver les messages lorsque le service Candidat est arrete.</p>
 */
@Configuration
public class RabbitMQConfig {

    public static final String JOB_QUEUE = "jobQueue";

    @Bean
    public Queue jobQueue() {
        return new Queue(JOB_QUEUE, true);
    }
}
