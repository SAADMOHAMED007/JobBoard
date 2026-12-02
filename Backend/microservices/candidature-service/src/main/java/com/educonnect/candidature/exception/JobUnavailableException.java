package com.educonnect.candidature.exception;

public class JobUnavailableException extends RuntimeException {

    public JobUnavailableException(Long id) {
        super("L'offre " + id + " n'est pas disponible.");
    }
}
