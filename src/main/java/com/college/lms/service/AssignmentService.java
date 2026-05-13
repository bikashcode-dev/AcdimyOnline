package com.college.lms.service;

import com.college.lms.dto.request.AssignmentRequest;
import com.college.lms.dto.request.GradeSubmissionRequest;
import com.college.lms.dto.request.SubmissionRequest;
import com.college.lms.dto.response.AssignmentResponse;
import com.college.lms.dto.response.SubmissionResponse;

import java.util.List;

public interface AssignmentService {
    AssignmentResponse createAssignment(Long educatorId, Long courseId, AssignmentRequest request);
    AssignmentResponse updateAssignment(Long educatorId, Long assignmentId, AssignmentRequest request);
    void deleteAssignment(Long educatorId, Long assignmentId);
    List<AssignmentResponse> getAssignmentsByCourse(Long courseId);
    AssignmentResponse getAssignmentById(Long assignmentId);
    SubmissionResponse submitAssignment(Long studentId, Long assignmentId, SubmissionRequest request);
    SubmissionResponse gradeSubmission(Long educatorId, Long submissionId, GradeSubmissionRequest request);
    List<SubmissionResponse> getSubmissionsForAssignment(Long educatorId, Long assignmentId);
}
