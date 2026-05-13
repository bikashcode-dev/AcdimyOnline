package com.college.lms.controller;

import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.ProgressResponse;
import com.college.lms.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    /**
     * GET /api/progress?studentId=2&courseId=1
     * Get a student's progress in a specific course.
     *
     * Returns: completed lectures, total lectures, and percentage.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<ProgressResponse>> getProgress(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        ProgressResponse response = progressService.getCourseProgress(studentId, courseId);
        return ResponseEntity.ok(ApiResponse.success("Progress fetched", response));
    }
}
