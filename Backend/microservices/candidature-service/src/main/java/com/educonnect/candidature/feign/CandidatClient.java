package com.educonnect.candidature.feign;

import com.educonnect.candidature.dto.CandidateDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "candidat-service")
public interface CandidatClient {

    @GetMapping("/mic1/candidates/{id}")
    CandidateDto getCandidate(@PathVariable("id") Long id);
}
