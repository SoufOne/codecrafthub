package com.codecrafthub.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;

import java.util.List;

/**
 * Turns exceptions into JSON error responses, in one place.
 * Each method handles the exception type named in its @ExceptionHandler.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** The JSON body of every error: {"status": 404, "error": "Not Found", "messages": ["..."]} */
    public record ErrorResponse(int status, String error, List<String> messages) {
    }

    /** 404: there is no course with that id. */
    @ExceptionHandler(CourseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(CourseNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
    }

    /** 400: required fields are missing or blank. Lists every problem at once. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMissingFields(MethodArgumentNotValidException ex) {
        List<String> messages = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .sorted()
                .toList();
        return build(HttpStatus.BAD_REQUEST, messages);
    }

    /** 400: the body isn't valid JSON, or a value has the wrong format. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        String message = "Request body is missing or is not valid JSON";

        // When one field caused the problem, Jackson tells us which one.
        if (ex.getCause() instanceof JacksonException cause && !cause.getPath().isEmpty()) {
            String field = cause.getPath().getLast().getPropertyName();
            message = switch (field) {
                case "status" -> "status must be exactly one of: \"Not Started\", \"In Progress\", \"Completed\"";
                case "target_date" -> "target_date must be a real date in the format YYYY-MM-DD";
                case null, default -> "Invalid value for field: " + field;
            };
        }
        return build(HttpStatus.BAD_REQUEST, List.of(message));
    }

    /** 400: the id in the URL isn't a number, e.g. /api/courses/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleBadId(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, List.of(ex.getName() + " must be a whole number"));
    }

    /** 500: courses.json couldn't be read or written. Details go to the log, not to the client. */
    @ExceptionHandler(CourseStorageException.class)
    public ResponseEntity<ErrorResponse> handleStorage(CourseStorageException ex) {
        log.error("Course storage error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, List.of(ex.getMessage()));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, List<String> messages) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), messages));
    }
}
