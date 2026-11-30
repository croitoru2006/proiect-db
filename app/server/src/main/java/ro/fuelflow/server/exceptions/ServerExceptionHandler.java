package ro.fuelflow.server.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class ServerExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(ServerExceptionHandler.class);

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> authentication(AuthenticationException e, HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, "Date de autentificare incorecte.", e, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> json(HttpMessageNotReadableException e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Cererea trebuie sa contina un JSON valid cu username si password.", e, request);
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ProblemDetail> databaseUnavailable(DataAccessResourceFailureException e, HttpServletRequest request) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Baza de date nu este disponibila.", e, request);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ProblemDetail> database(DataAccessException e, HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Datele pentru autentificare nu pot fi citite.", e, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> access(AccessDeniedException e, HttpServletRequest request) {
        return error(HttpStatus.FORBIDDEN, "Acces nepermis.", e, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> method(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "Loginul se apeleaza prin POST.", e, request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> contentType(HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Trimite cererea cu Content-Type application/json.", e, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> unexpected(Exception e, HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Eroare interna la autentificare. Verifica logul serverului.", e, request);
    }

    private ResponseEntity<ProblemDetail> error(HttpStatus status, String message, Exception e, HttpServletRequest request) {
        // Clientul primeste mesajul scurt. Cauza tehnica ramane in logul serverului.
        if (status.is5xxServerError()) {
            logger.error("{} {} -> HTTP {} | {}", request.getMethod(), request.getRequestURI(), status.value(), e.getClass().getSimpleName());
            logger.debug("Cauza erorii de server", e);
        } else {
            logger.warn("{} {} -> HTTP {} | {}", request.getMethod(), request.getRequestURI(), status.value(), e.getClass().getSimpleName());
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, message);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("flowId", MDC.get("flow"));
        return ResponseEntity.status(status).body(problem);
    }
}
