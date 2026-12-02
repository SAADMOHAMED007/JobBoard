package com.educonnect.candidature.dto;

public record CandidateDto(
        Long id,
        String firstname,
        String lastname,
        String email,
        AddressDto address) {
}
