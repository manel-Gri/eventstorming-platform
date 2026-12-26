package com.eventstorming.collaboration.infrastructure.web;

import com.eventstorming.collaboration.application.AccessDeniedToWorkshopException;
import com.eventstorming.collaboration.application.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedToWorkshopException.class)
    ProblemDetail forbidden(AccessDeniedToWorkshopException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /** Le Modeling Service ne répond pas ou renvoie une erreur inattendue. */
    @ExceptionHandler(RestClientException.class)
    ProblemDetail modelingUnavailable(RestClientException exception) {
        log.warn("Modeling Service indisponible : {}", exception.toString());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Le service de modélisation est momentanément indisponible. Réessayez dans un instant.");
    }
}
