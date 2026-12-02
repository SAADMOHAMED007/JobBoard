package com.educonnect.candidature.exception;

public class FutureApplicationDateException extends RuntimeException {

    public FutureApplicationDateException() {
        super("La date de candidature ne peut pas être dans le futur.");
    }
}
