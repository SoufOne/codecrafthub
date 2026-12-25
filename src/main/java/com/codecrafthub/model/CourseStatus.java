package com.codecrafthub.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The only three statuses a course can have.
 * Java constants can't contain spaces, so each one carries the label used in JSON.
 */
public enum CourseStatus {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String label;

    CourseStatus(String label) {
        this.label = label;
    }

    /** Java -> JSON: @JsonValue makes Jackson write "Not Started" instead of NOT_STARTED. */
    @JsonValue
    public String getLabel() {
        return label;
    }

    /** JSON -> Java: Jackson calls this method. The text must match a label exactly. */
    @JsonCreator
    public static CourseStatus fromLabel(String label) {
        for (CourseStatus status : values()) {
            if (status.label.equals(label)) {
                return status;
            }
        }
        // GlobalExceptionHandler turns this into a 400 Bad Request response.
        throw new IllegalArgumentException("Invalid status: " + label);
    }
}
