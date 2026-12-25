package com.codecrafthub.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * The response of GET /api/courses/stats.
 * A record is a short way to write a class that only holds data.
 */
public record CourseStats(
        int total,
        @JsonProperty("by_status") Map<CourseStatus, Integer> byStatus) {
}
