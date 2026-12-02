package com.educonnect.candidature.dto;

public record ApplicationDetailsResponse(
        ApplicationResponse application,
        CandidateDto candidate,
        JobDto job) {
}
