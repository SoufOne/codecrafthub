package com.codecrafthub.service;

import com.codecrafthub.exception.CourseNotFoundException;
import com.codecrafthub.exception.CourseStorageException;
import com.codecrafthub.model.Course;
import com.codecrafthub.model.CourseStats;
import com.codecrafthub.model.CourseStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The course logic, including reading and writing courses.json.
 *
 * Every change follows the same steps:
 *   1. read all courses from the file into a list
 *   2. change the list
 *   3. write the whole list back to the file
 *
 * The public methods are "synchronized" so only one runs at a time. Spring handles
 * requests in parallel, and without this two requests could overwrite each other's changes.
 */
@Service
public class CourseService {

    private final JsonMapper jsonMapper; // Jackson's converter between JSON and Java objects
    private final Path file;

    /** Spring passes in its JsonMapper and the app.data-file value from application.properties. */
    public CourseService(JsonMapper jsonMapper, @Value("${app.data-file}") String dataFile) {
        this.jsonMapper = jsonMapper;
        this.file = Path.of(dataFile).toAbsolutePath();
        createFileIfMissing();
    }

    /** Returns every course. */
    public synchronized List<Course> getAllCourses() {
        return readCourses();
    }

    /** Returns one course, or throws CourseNotFoundException. */
    public synchronized Course getCourseById(Long id) {
        List<Course> courses = readCourses();
        return courses.get(findIndex(courses, id));
    }

    /** Counts all courses, and the courses in each status. */
    public synchronized CourseStats getStats() {
        List<Course> courses = readCourses();

        // Start every status at 0, so statuses without courses still appear in the result.
        Map<CourseStatus, Integer> byStatus = new EnumMap<>(CourseStatus.class);
        for (CourseStatus status : CourseStatus.values()) {
            byStatus.put(status, 0);
        }

        // Add 1 to the matching status for each course.
        for (Course course : courses) {
            byStatus.merge(course.getStatus(), 1, Integer::sum);
        }
        return new CourseStats(courses.size(), byStatus);
    }

    /** Adds a course. The id and created_at are always set here, never by the client. */
    public synchronized Course createCourse(Course course) {
        List<Course> courses = readCourses();

        course.setId(nextId(courses));
        course.setCreatedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));

        courses.add(course);
        writeCourses(courses);
        return course;
    }

    /** Replaces a course's details, but keeps its original id and created_at. */
    public synchronized Course updateCourse(Long id, Course updated) {
        List<Course> courses = readCourses();
        int index = findIndex(courses, id);

        updated.setId(id);
        updated.setCreatedAt(courses.get(index).getCreatedAt());

        courses.set(index, updated);
        writeCourses(courses);
        return updated;
    }

    /** Deletes a course, or throws CourseNotFoundException. */
    public synchronized void deleteCourse(Long id) {
        List<Course> courses = readCourses();
        courses.remove(findIndex(courses, id));
        writeCourses(courses);
    }

    // ---------- Helper methods ----------

    /** Finds a course's position in the list. */
    private int findIndex(List<Course> courses, Long id) {
        for (int i = 0; i < courses.size(); i++) {
            // Compare Long objects with equals(), not ==
            if (courses.get(i).getId().equals(id)) {
                return i;
            }
        }
        throw new CourseNotFoundException(id);
    }

    /** The highest existing id plus 1, or 1 when there are no courses. */
    private long nextId(List<Course> courses) {
        long highestId = 0;
        for (Course course : courses) {
            highestId = Math.max(highestId, course.getId());
        }
        return highestId + 1;
    }

    // ---------- File operations ----------

    /** Creates courses.json containing an empty list, [], if it doesn't exist yet. */
    private void createFileIfMissing() {
        if (Files.notExists(file)) {
            writeCourses(new ArrayList<>());
        }
    }

    /** Reads the JSON array from the file into a list of courses. */
    private List<Course> readCourses() {
        createFileIfMissing(); // in case the file was deleted while the app is running
        try {
            String json = Files.readString(file);
            // TypeReference tells Jackson we want a List of Course objects, not just a List.
            return jsonMapper.readValue(json, new TypeReference<ArrayList<Course>>() {
            });
        } catch (IOException | JacksonException e) {
            // IOException: the file can't be read. JacksonException: it isn't valid course JSON.
            throw new CourseStorageException("Could not read the courses file", e);
        }
    }

    /**
     * Writes all courses to the file. We write to a temporary file first and then swap it in,
     * so a crash halfway through can't leave a half-written courses.json.
     */
    private void writeCourses(List<Course> courses) {
        Path tempFile = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            String json = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(courses);
            Files.writeString(tempFile, json);
            Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | JacksonException e) {
            throw new CourseStorageException("Could not write to the courses file", e);
        }
    }
}
