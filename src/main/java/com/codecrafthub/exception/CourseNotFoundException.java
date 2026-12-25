package com.codecrafthub.exception;

/** Thrown when no course has the requested id. Becomes a 404 response. */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long id) {
        super("Course not found with id: " + id);
    }
}
