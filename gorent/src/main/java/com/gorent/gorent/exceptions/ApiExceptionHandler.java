package com.gorent.gorent.exceptions;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(UserExistsException.class)
    public ResponseEntity<Map<String, String>> handler(UserExistsException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "error", "User already exists",
                        "byEmail", String.valueOf(ex.byEmail()),
                        "byUsername", String.valueOf(ex.byUsername()),
                        "temp", String.valueOf(ex.isTemp())));
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public Object handler(org.springframework.web.server.ResponseStatusException ex,
                          jakarta.servlet.http.HttpServletRequest request,
                          jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        // A person opening a page in the browser gets the normal error page; API calls keep the JSON answer.
        String path = request.getRequestURI();
        String accept = request.getHeader("Accept");
        boolean browserPage = path != null && !path.startsWith("/api/")
                && accept != null && accept.contains("text/html");
        if (browserPage) {
            response.sendError(ex.getStatusCode().value());
            return null;
        }
        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of("error", ex.getReason() == null ? "Request failed" : ex.getReason()));
    }

    @ExceptionHandler(DeletionException.class)
    public ResponseEntity<Map<String, String>> handler(DeletionException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage() == null ? "This account cannot be deleted right now" : ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.validation.BindException.class)
    public ResponseEntity<Map<String, Object>> handler(org.springframework.validation.BindException ex) {
        Map<String, String> fields = new java.util.LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        String first = fields.isEmpty() ? "Invalid request" : fields.entrySet().iterator().next().getValue();
        return ResponseEntity.badRequest().body(Map.of("error", first, "fields", fields));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleTooLarge(MaxUploadSizeExceededException ex) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONTENT_TOO_LARGE, "File too large (max 5 MB per image)");
    }
}
