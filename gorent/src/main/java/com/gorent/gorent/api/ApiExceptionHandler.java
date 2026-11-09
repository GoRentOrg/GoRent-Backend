package com.gorent.gorent.api;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Turns errors on API requests into the contract's error format (contract §8).
 *
 * <p><b>API requests</b> ({@code /api/...}) get RFC 9457 Problem Details
 * ({@code application/problem+json}) with two extra fields:</p>
 * <ul>
 *   <li>{@code code} — a stable, machine-readable error code the frontend checks
 *       (e.g. {@code VALIDATION_FAILED}, {@code NOT_FOUND});</li>
 *   <li>{@code errors} — for validation errors only: one entry per broken field rule, as
 *       {@code {"field", "code", "message"}}, with field codes such as {@code REQUIRED},
 *       {@code TOO_SHORT} or {@code TOO_WEAK}.</li>
 * </ul>
 *
 * <p><b>Page requests</b> (every other URL) are passed on unchanged, so Spring Boot's normal
 * error handling shows the browser an HTML error page (contract §8 "Pages vs. API").</p>
 *
 * <p>Covers the errors raised at the communication layer. Errors from security ({@code 401},
 * {@code 403}, {@code 429} — team leader) and business logic ({@code 409} — task #51) use the
 * same format and codes from contract §8 when those layers are built.</p>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** One broken field rule, as listed in the {@code errors} array (contract §8). */
    public record FieldErrorDetail(String field, String code, String message) {
    }

    /** Validation annotation → field error code (contract §8). {@code @Size} is decided separately. */
    private static final Map<String, String> FIELD_CODES = Map.of(
            "NotBlank", "REQUIRED",
            "NotNull", "REQUIRED",
            "AssertTrue", "REQUIRED",
            "Pattern", "INVALID_FORMAT",
            "Email", "INVALID_FORMAT",
            "StrongPassword", "TOO_WEAK");

    /**
     * Handles every error. Page requests are rethrown, which hands them back to Spring Boot's
     * default error handling (HTML error page). API requests get the contract's format.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handle(Exception ex, WebRequest request) throws Exception {
        if (!isApiRequest(request)) {
            throw ex;
        }

        ProblemDetail problem;
        HttpHeaders headers = new HttpHeaders();

        if (ex instanceof MethodArgumentNotValidException invalid) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Some fields are invalid.");
            problem.setTitle("Validation failed");
            problem.setProperty("errors", toFieldErrors(invalid.getBindingResult().getFieldErrors()));
        } else if (ex instanceof HttpMessageNotReadableException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                    "The request body is not valid JSON or has a value of the wrong type.");
            problem.setTitle("Bad Request");
        } else if (ex instanceof NoResourceFoundException || ex instanceof NoHandlerFoundException) {
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No API endpoint exists at this URL.");
            problem.setTitle("Not Found");
        } else if (ex instanceof ErrorResponse standard) {
            // Spring MVC's own errors (404, 405, 415, ...) already carry a status and Problem Details body.
            problem = standard.getBody();
            headers.addAll(standard.getHeaders()); // e.g. the "Allow" header on 405
        } else {
            log.error("Unexpected error on {}", request.getDescription(false), ex);
            problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred. Please try again later.");
            problem.setTitle("Internal Server Error");
        }

        HttpStatusCode status = HttpStatusCode.valueOf(problem.getStatus());
        problem.setProperty("code", errorCode(ex, status));
        return ResponseEntity.status(status).headers(headers).body(problem);
    }

    /** Exception → top-level error code (contract §8). */
    private static String errorCode(Exception ex, HttpStatusCode status) {
        if (ex instanceof MethodArgumentNotValidException) return "VALIDATION_FAILED";
        if (ex instanceof HttpMessageNotReadableException) return "MALFORMED_REQUEST";
        if (ex instanceof NoResourceFoundException || ex instanceof NoHandlerFoundException) return "NOT_FOUND";
        if (ex instanceof HttpRequestMethodNotSupportedException) return "METHOD_NOT_ALLOWED";
        if (ex instanceof HttpMediaTypeNotSupportedException) return "UNSUPPORTED_MEDIA_TYPE";
        return switch (status.value()) {
            case 400 -> "MALFORMED_REQUEST";
            case 404 -> "NOT_FOUND";
            case 405 -> "METHOD_NOT_ALLOWED";
            case 415 -> "UNSUPPORTED_MEDIA_TYPE";
            default -> "INTERNAL_ERROR";
        };
    }

    /**
     * Converts Spring's field errors to the contract's {@code errors} entries. If a field is
     * missing ({@code REQUIRED}), its other errors are dropped — only the first is useful.
     */
    private static List<FieldErrorDetail> toFieldErrors(List<FieldError> fieldErrors) {
        List<FieldErrorDetail> all = new ArrayList<>();
        for (FieldError fe : fieldErrors) {
            all.add(new FieldErrorDetail(fe.getField(), fieldCode(fe), fe.getDefaultMessage()));
        }
        Set<String> requiredFields = new HashSet<>();
        for (FieldErrorDetail e : all) {
            if ("REQUIRED".equals(e.code())) requiredFields.add(e.field());
        }
        all.removeIf(e -> requiredFields.contains(e.field()) && !"REQUIRED".equals(e.code()));
        all.sort(Comparator.comparing(FieldErrorDetail::field).thenComparing(FieldErrorDetail::code));
        return all.stream().distinct().toList();
    }

    /** The field error code for one broken rule, e.g. {@code @Size} → TOO_SHORT or TOO_LONG. */
    private static String fieldCode(FieldError fe) {
        String annotation = fe.getCode();
        if ("Size".equals(annotation)) {
            int min = (int) fe.unwrap(ConstraintViolation.class)
                    .getConstraintDescriptor().getAttributes().get("min");
            Object value = fe.getRejectedValue();
            int length = value == null ? 0 : value.toString().length();
            return length < min ? "TOO_SHORT" : "TOO_LONG";
        }
        return FIELD_CODES.getOrDefault(annotation, "INVALID_FORMAT");
    }

    private static boolean isApiRequest(WebRequest request) {
        if (request instanceof ServletWebRequest servlet) {
            String path = servlet.getRequest().getRequestURI();
            return path.equals("/api") || path.startsWith("/api/");
        }
        return false;
    }
}
