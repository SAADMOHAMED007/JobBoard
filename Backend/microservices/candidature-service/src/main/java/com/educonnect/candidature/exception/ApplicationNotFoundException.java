package com.educonnect.candidature.exception;

public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException(Long id) {
        super("Candidature " + id + " introuvable.");
    }
}
