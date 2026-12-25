package com.codecrafthub.controller;

import com.codecrafthub.model.Course;
import com.codecrafthub.model.CourseStats;
import com.codecrafthub.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Connects HTTP requests to CourseService. It contains no course logic of its own.
 *
 * - @RestController: return values are converted to JSON automatically.
 * - @RequestMapping: every URL in this class starts with /api/courses.
 * - @RequestBody: converts the request's JSON into a Course.
 * - @Valid: checks the @NotBlank / @NotNull rules before the method runs.
 * - @PathVariable: takes the {id} part from the URL.
 *
 * Errors are handled in GlobalExceptionHandler, so there is no try/catch here.
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    // Spring creates the CourseService and passes it in ("dependency injection").
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** POST /api/courses -> 201 Created, with a Location header pointing to the new course. */
    @PostMapping
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course) {
        Course created = courseService.createCourse(course);
        URI location = URI.create("/api/courses/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    /** GET /api/courses -> 200 OK, with a list (empty if there are no courses). */
    @GetMapping
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    /**
     * GET /api/courses/stats -> 200 OK, with the total and the number of courses per status.
     * Spring prefers an exact path over a variable one, so "stats" is never treated as an {id}.
     */
    @GetMapping("/stats")
    public CourseStats getStats() {
        return courseService.getStats();
    }

    /** GET /api/courses/1 -> 200 OK, or 404 Not Found. */
    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    /** PUT /api/courses/1 -> 200 OK, or 404. PUT replaces the course, so send all fields. */
    @PutMapping("/{id}")
    public Course updateCourse(@PathVariable Long id, @Valid @RequestBody Course course) {
        return courseService.updateCourse(id, course);
    }

    /** DELETE /api/courses/1 -> 204 No Content (success, nothing to return), or 404. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
