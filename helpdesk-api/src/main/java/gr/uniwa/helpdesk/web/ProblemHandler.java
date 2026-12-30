package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.domain.AlreadyClaimedException;
import gr.uniwa.helpdesk.domain.InvalidTransitionException;
import gr.uniwa.helpdesk.service.TicketNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

/**
 * Όλα τα σφάλματα ως RFC 9457 Problem Details (application/problem+json) με επιπλέον πεδίο "code" (ADR-016).
 * Κληρονομεί τον ResponseEntityExceptionHandler, ώστε και τα σφάλματα του ίδιου του Spring MVC
 * (λάθος JSON, άγνωστη μέθοδος, 404 route κ.λπ.) να βγαίνουν στην ίδια μορφή.
 */
@RestControllerAdvice
class ProblemHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(TicketNotFoundException.class)
    ProblemDetail notFound(TicketNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail forbidden(AccessDeniedException e) {
        return problem(HttpStatus.FORBIDDEN, "FORBIDDEN", e.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail unauthorized(AuthenticationException e) {
        return problem(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Λάθος στοιχεία σύνδεσης");
    }

    @ExceptionHandler(InvalidTransitionException.class)
    ProblemDetail invalidTransition(InvalidTransitionException e) {
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "INVALID_TRANSITION", e.getMessage());
        pd.setProperty("from", e.from());
        pd.setProperty("to", e.to());
        return pd;
    }

    @ExceptionHandler(AlreadyClaimedException.class)
    ProblemDetail alreadyClaimed(AlreadyClaimedException e) {
        return problem(HttpStatus.CONFLICT, "ALREADY_CLAIMED", e.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail concurrentUpdate(OptimisticLockingFailureException e) {
        return problem(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION",
                "Το ticket άλλαξε στο μεταξύ από άλλον χρήστη· φορτώστε το ξανά");
    }

    /** 400 από @Valid: προσθέτουμε code και λίστα πεδίων. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail pd = ex.getBody();
        pd.setTitle("Μη έγκυρα δεδομένα");
        pd.setProperty("code", "VALIDATION_FAILED");
        pd.setProperty("errors", ex.getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(), "message", String.valueOf(fe.getDefaultMessage())))
                .toList());
        return handleExceptionInternal(ex, pd, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setProperty("code", code);
        return pd;
    }
}
