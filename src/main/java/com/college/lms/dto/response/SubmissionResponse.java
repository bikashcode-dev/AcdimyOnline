package com.college.lms.dto.response;

import com.college.lms.entity.AssignmentSubmission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionResponse {
    private Long id;
    private String textContent;
    private String fileUrl;
    private String fileName;
    private Integer grade;
    private String feedback;
    private LocalDateTime submittedAt;
    private Long assignmentId;
    private String studentName;

    public static SubmissionResponse from(AssignmentSubmission submission) {
        return SubmissionResponse.builder()
                .id(submission.getId())
                .textContent(submission.getTextContent())
                .fileUrl(submission.getFileUrl())
                .fileName(submission.getFileName())
                .grade(submission.getGrade())
                .feedback(submission.getFeedback())
                .submittedAt(submission.getSubmittedAt())
                .assignmentId(submission.getAssignment().getId())
                .studentName(submission.getStudent().getName())
                .build();
    }
}
