package com.college.lms.service.impl;

import com.college.lms.dto.request.AssignmentRequest;
import com.college.lms.dto.request.GradeSubmissionRequest;
import com.college.lms.dto.request.SubmissionRequest;
import com.college.lms.dto.response.AssignmentResponse;
import com.college.lms.dto.response.SubmissionResponse;
import com.college.lms.entity.Assignment;
import com.college.lms.entity.AssignmentSubmission;
import com.college.lms.entity.Course;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.AssignmentRepository;
import com.college.lms.repository.AssignmentSubmissionRepository;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public AssignmentResponse createAssignment(Long educatorId, Long courseId, AssignmentRequest request) {
        Course course = getCourseOwnedByEducator(educatorId, courseId);

        Assignment assignment = Assignment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .resourceFileUrl(request.getResourceFileUrl())
                .resourceFileName(request.getResourceFileName())
                .dueDate(request.getDueDate())
                .course(course)
                .build();

        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    @Override
    public AssignmentResponse updateAssignment(Long educatorId, Long assignmentId, AssignmentRequest request) {
        Assignment assignment = getAssignmentOwnedByEducator(educatorId, assignmentId);
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setResourceFileUrl(request.getResourceFileUrl());
        assignment.setResourceFileName(request.getResourceFileName());
        assignment.setDueDate(request.getDueDate());
        return AssignmentResponse.from(assignmentRepository.save(assignment));
    }

    @Override
    public void deleteAssignment(Long educatorId, Long assignmentId) {
        Assignment assignment = getAssignmentOwnedByEducator(educatorId, assignmentId);
        assignmentRepository.delete(assignment);
    }

    @Override
    public List<AssignmentResponse> getAssignmentsByCourse(Long courseId) {
        return assignmentRepository.findByCourseId(courseId).stream()
                .map(AssignmentResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public AssignmentResponse getAssignmentById(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));
        return AssignmentResponse.from(assignment);
    }

    @Override
    public SubmissionResponse submitAssignment(Long studentId, Long assignmentId, SubmissionRequest request) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != User.Role.STUDENT) {
            throw new BadRequestException("Only students can submit assignments");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));

        // Ensure student is enrolled in the course
        boolean isEnrolled = assignment.getCourse().getEnrolledStudents().contains(student);
        if (!isEnrolled) {
            throw new BadRequestException("You must be enrolled in the course to submit assignments");
        }

        // Must provide at least text or file URL
        if (isBlank(request.getTextContent()) && isBlank(request.getFileUrl())) {
            throw new BadRequestException("Please provide text content or a file URL for submission");
        }

        // Allow re-submission: update if already submitted
        AssignmentSubmission submission = submissionRepository
                .findByAssignmentIdAndStudentId(assignmentId, studentId)
                .orElse(new AssignmentSubmission());

        submission.setTextContent(request.getTextContent());
        submission.setFileUrl(request.getFileUrl());
        submission.setFileName(request.getFileName());
        submission.setAssignment(assignment);
        submission.setStudent(student);

        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Override
    public SubmissionResponse gradeSubmission(Long educatorId, Long submissionId, GradeSubmissionRequest request) {
        AssignmentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));

        if (!submission.getAssignment().getCourse().getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this assignment submission");
        }

        submission.setGrade(request.getGrade());
        submission.setFeedback(request.getFeedback());
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Override
    public List<SubmissionResponse> getSubmissionsForAssignment(Long educatorId, Long assignmentId) {
        Assignment assignment = getAssignmentOwnedByEducator(educatorId, assignmentId);
        return submissionRepository.findByAssignmentId(assignment.getId()).stream()
                .map(SubmissionResponse::from)
                .collect(Collectors.toList());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Course getCourseOwnedByEducator(Long educatorId, Long courseId) {
        User educator = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (educator.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can manage assignments");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        if (!course.getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this course");
        }
        return course;
    }

    private Assignment getAssignmentOwnedByEducator(Long educatorId, Long assignmentId) {
        User educator = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (educator.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can manage assignments");
        }
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));
        if (!assignment.getCourse().getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this assignment");
        }
        return assignment;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isBlank();
    }
}
