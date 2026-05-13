package com.college.lms.controller;

import com.college.lms.dto.request.AssignmentRequest;
import com.college.lms.dto.request.GradeSubmissionRequest;
import com.college.lms.dto.request.SubmissionRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.AssignmentResponse;
import com.college.lms.dto.response.FileUploadResponse;
import com.college.lms.dto.response.SubmissionResponse;
import com.college.lms.service.AssignmentService;
import com.college.lms.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final FileStorageService fileStorageService;

    /**
     * GET /api/assignments/course/{courseId}
     * Get all assignments for a course.
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getAssignmentsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Assignments fetched",
                assignmentService.getAssignmentsByCourse(courseId)));
    }

    @PostMapping(value = "/files/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadAssignmentFile(@RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileStorageService.uploadDocument(file);
        return ResponseEntity.ok(ApiResponse.success("Document uploaded successfully", response));
    }

    /**
     * GET /api/assignments/{id}
     * Get a single assignment by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Assignment fetched",
                assignmentService.getAssignmentById(id)));
    }

    /**
     * POST /api/assignments/course/{courseId}?educatorId=1
     * Educator creates an assignment for their course.

     * Body: { "title": "Week 1 Assignment", "description": "...", "dueDate": "2025-12-31T23:59:59" }
     */
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> createAssignment(
            @PathVariable Long courseId,
            @RequestParam Long educatorId,
            @Valid @RequestBody AssignmentRequest request) {
        AssignmentResponse response = assignmentService.createAssignment(educatorId, courseId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created", response));
    }

    /**
     * PUT /api/assignments/{id}?educatorId=1
     * Educator updates an assignment.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> updateAssignment(
            @PathVariable Long id,
            @RequestParam Long educatorId,
            @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Assignment updated",
                assignmentService.updateAssignment(educatorId, id, request)));
    }

    /**
     * DELETE /api/assignments/{id}?educatorId=1
     * Educator deletes an assignment.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        assignmentService.deleteAssignment(educatorId, id);
        return ResponseEntity.ok(ApiResponse.success("Assignment deleted"));
    }

    /**
     * POST /api/assignments/{id}/submit?studentId=2
     * Student submits an assignment (text or file URL).

     * Body: { "textContent": "My answer here...", "fileUrl": "https://..." }
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submitAssignment(
            @PathVariable Long id,
            @RequestParam Long studentId,
            @RequestBody SubmissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment submitted",
                        assignmentService.submitAssignment(studentId, id, request)));
    }

    /**
     * GET /api/assignments/{id}/submissions?educatorId=1
     * Educator views all submissions for an assignment.
     */
    @GetMapping("/{id}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        return ResponseEntity.ok(ApiResponse.success("Submissions fetched",
                assignmentService.getSubmissionsForAssignment(educatorId, id)));
    }

    @PutMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<ApiResponse<SubmissionResponse>> gradeSubmission(
            @PathVariable Long submissionId,
            @RequestParam Long educatorId,
            @Valid @RequestBody GradeSubmissionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Submission graded",
                assignmentService.gradeSubmission(educatorId, submissionId, request)));
    }
}
