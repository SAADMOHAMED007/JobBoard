package com.educonnect.candidat;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class JobConsumerTest {

    @Test
    void ecouteLaQueueJobQueue() throws NoSuchMethodException {
        Method method = JobConsumer.class.getMethod("recevoirNotification", String.class);
        RabbitListener listener = method.getAnnotation(RabbitListener.class);

        assertThat(listener).isNotNull();
        assertThat(listener.queues()).containsExactly("jobQueue");
    }
}
