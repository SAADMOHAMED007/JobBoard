package com.educonnect.candidat;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CandidateContractController {

    @GetMapping("/mic1/candidates/{id}")
    public CandidateResponse getCandidate(@PathVariable Long id) {
        if (id != 1L) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable.");
        }
        return new CandidateResponse(
                1L,
                "Badia",
                "Abouhdid",
                "badia@example.com",
                new AddressResponse(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L));
    }

    public record CandidateResponse(
            Long id,
            String firstname,
            String lastname,
            String email,
            AddressResponse address) {
    }

    public record AddressResponse(
            Long id,
            String street,
            String houseNumber,
            String zipCode,
            Long candidateId) {
    }
}
