package com.educonnect.candidature.exception;

import com.educonnect.candidature.dto.ErrorResponse;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApplicationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleApplicationNotFound(ApplicationNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> handleRemoteNotFound(FeignException.NotFound exception) {
        return response(HttpStatus.NOT_FOUND, "Candidat ou offre d'emploi introuvable dans le service distant.");
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ErrorResponse> handleRetryable(RetryableException exception) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "Un service distant est indisponible.");
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ErrorResponse> handleDecode(DecodeException exception) {
        return response(HttpStatus.BAD_GATEWAY, "La réponse d'un service distant est invalide.");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeign(FeignException exception) {
        int status = exception.status();
        if (status >= 400 && status <= 599) {
            return response(HttpStatusCode.valueOf(status), "Le service distant a retourné une erreur.");
        }
        return response(HttpStatus.SERVICE_UNAVAILABLE, "Un service distant est indisponible.");
    }

    @ExceptionHandler(JobUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleJobUnavailable(JobUnavailableException exception) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DuplicateApplicationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateApplicationException exception) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException exception) {
        return response(HttpStatus.CONFLICT, "Une candidature existe déjà pour ce candidat et cette offre.");
    }

    @ExceptionHandler(FutureApplicationDateException.class)
    public ResponseEntity<ErrorResponse> handleFutureDate(FutureApplicationDateException exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ErrorResponse> handleValidation(Exception exception) {
        return response(HttpStatus.BAD_REQUEST, "Les données fournies sont invalides.");
    }

    private ResponseEntity<ErrorResponse> response(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(message));
    }
}
