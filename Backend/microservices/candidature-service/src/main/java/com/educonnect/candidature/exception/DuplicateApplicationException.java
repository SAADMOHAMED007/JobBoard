package com.educonnect.candidature.exception;

public class DuplicateApplicationException extends RuntimeException {

    public DuplicateApplicationException() {
        super("Ce candidat a déjà postulé à cette offre.");
    }
}
