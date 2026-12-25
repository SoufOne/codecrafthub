package com.codecrafthub.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One course. Jackson converts objects of this class to JSON and back.
 *
 * - @JsonProperty maps a camelCase Java field to a snake_case JSON field.
 * - @NotBlank / @NotNull are checked when the controller parameter has @Valid.
 */
@JsonPropertyOrder({"id", "name", "description", "target_date", "status", "created_at"})
public class Course {

    // Set by CourseService. An id sent by the client is ignored.
    private Long id;

    // @NotBlank rejects null, "" and "   ".
    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "description is required")
    private String description;

    // LocalDate is a date without a time. Strict (non-lenient) parsing also
    // rejects dates that don't exist, such as 2027-02-30.
    @NotNull(message = "target_date is required")
    @JsonProperty("target_date")
    @JsonFormat(pattern = "uuuu-MM-dd", lenient = OptBoolean.FALSE)
    private LocalDate targetDate;

    @NotNull(message = "status is required")
    private CourseStatus status;

    // Set by CourseService. Instant is a moment in UTC, e.g. 2027-01-15T09:30:00Z.
    @JsonProperty("created_at")
    private Instant createdAt;

    // Jackson creates an empty Course with this constructor, then fills in the fields.
    public Course() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public void setStatus(CourseStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
