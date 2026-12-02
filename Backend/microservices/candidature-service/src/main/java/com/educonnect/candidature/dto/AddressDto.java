package com.educonnect.candidature.dto;

public record AddressDto(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId) {
}
