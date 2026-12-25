package com.codecrafthub.exception;

/** Thrown when courses.json can't be read or written. Becomes a 500 response. */
public class CourseStorageException extends RuntimeException {

    // "cause" keeps the original error, so the log shows what really went wrong.
    public CourseStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
