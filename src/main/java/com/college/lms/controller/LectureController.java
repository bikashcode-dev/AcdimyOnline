package com.college.lms.controller;

import com.college.lms.dto.request.LectureRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.LectureResponse;
import com.college.lms.service.LectureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lectures")
@RequiredArgsConstructor
public class LectureController {

    private final LectureService lectureService;

    /**
     * GET /api/lectures/course/{courseId}
     * Get all lectures for a course (ordered by orderNumber).
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<LectureResponse>>> getLecturesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Lectures fetched",
                lectureService.getLecturesByCourse(courseId)));
    }

    /**
     * GET /api/lectures/{id}
     * Get a single lecture by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LectureResponse>> getLecture(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Lecture fetched",
                lectureService.getLectureById(id)));
    }

    /**
     * POST /api/lectures/course/{courseId}?educatorId=1
     * Educator adds a video lecture to their course.
     *
     * Body: { "title": "Intro to OOP", "videoUrl": "https://youtube.com/watch?v=...",
     *         "description": "...", "orderNumber": 1 }
     */
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<LectureResponse>> addLecture(
            @PathVariable Long courseId,
            @RequestParam Long educatorId,
            @Valid @RequestBody LectureRequest request) {
        LectureResponse response = lectureService.addLecture(educatorId, courseId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Lecture added successfully", response));
    }

    /**
     * PUT /api/lectures/{id}?educatorId=1
     * Educator updates a lecture.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LectureResponse>> updateLecture(
            @PathVariable Long id,
            @RequestParam Long educatorId,
            @Valid @RequestBody LectureRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Lecture updated",
                lectureService.updateLecture(educatorId, id, request)));
    }

    /**
     * DELETE /api/lectures/{id}?educatorId=1
     * Educator deletes a lecture.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLecture(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        lectureService.deleteLecture(educatorId, id);
        return ResponseEntity.ok(ApiResponse.success("Lecture deleted"));
    }

    /**
     * POST /api/lectures/{id}/complete?studentId=2
     * Student marks a lecture as completed.
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Void>> markComplete(
            @PathVariable Long id,
            @RequestParam Long studentId) {
        lectureService.markLectureComplete(studentId, id);
        return ResponseEntity.ok(ApiResponse.success("Lecture marked as complete"));
    }
}
