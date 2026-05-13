package com.college.lms.controller;

import com.college.lms.dto.request.CourseRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.CourseResponse;
import com.college.lms.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    /**
     * GET /api/courses
     * List all available courses (visible to everyone).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses() {
        return ResponseEntity.ok(ApiResponse.success("Courses fetched", courseService.getAllCourses()));
    }

    /**
     * GET /api/courses/{id}
     * Get details of a single course.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Course fetched", courseService.getCourseById(id)));
    }

    /**
     * GET /api/courses/educator/{educatorId}
     * Get all courses created by a specific educator.
     */
    @GetMapping("/educator/{educatorId}")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByEducator(
            @PathVariable Long educatorId) {
        return ResponseEntity.ok(ApiResponse.success("Educator courses fetched",
                courseService.getCoursesByEducator(educatorId)));
    }

    /**
     * POST /api/courses?educatorId=1
     * Educator creates a new course.
     *
     * Body: { "title": "Java Basics", "description": "Learn Java from scratch" }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @RequestParam Long educatorId,
            @Valid @RequestBody CourseRequest request) {
        CourseResponse response = courseService.createCourse(educatorId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created successfully", response));
    }

    /**
     * PUT /api/courses/{id}?educatorId=1
     * Educator updates their course.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @RequestParam Long educatorId,
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Course updated",
                courseService.updateCourse(educatorId, id, request)));
    }

    /**
     * DELETE /api/courses/{id}?educatorId=1
     * Educator deletes their course.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        courseService.deleteCourse(educatorId, id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted"));
    }

    /**
     * POST /api/courses/{id}/enroll?studentId=2
     * Student enrolls in a course.
     */
    @PostMapping("/{id}/enroll")
    public ResponseEntity<ApiResponse<CourseResponse>> enrollStudent(
            @PathVariable Long id,
            @RequestParam Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Enrolled successfully",
                courseService.enrollStudent(studentId, id)));
    }

    /**
     * GET /api/courses/enrolled?studentId=2
     * Get all courses a student is enrolled in.
     */
    @GetMapping("/enrolled")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getEnrolledCourses(
            @RequestParam Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Enrolled courses fetched",
                courseService.getEnrolledCourses(studentId)));
    }
}
