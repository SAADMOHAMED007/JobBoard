package com.educonnect.candidature;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "server.port=0",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
class CandidatureServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
