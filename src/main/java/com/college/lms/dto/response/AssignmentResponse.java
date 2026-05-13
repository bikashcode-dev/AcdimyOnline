package com.college.lms.dto.response;

import com.college.lms.entity.Assignment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    private Long id;
    private String title;
    private String description;
    private String resourceFileUrl;
    private String resourceFileName;
    private LocalDateTime dueDate;
    private Long courseId;
    private String courseTitle;

    public static AssignmentResponse from(Assignment assignment) {
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .description(assignment.getDescription())
                .resourceFileUrl(assignment.getResourceFileUrl())
                .resourceFileName(assignment.getResourceFileName())
                .dueDate(assignment.getDueDate())
                .courseId(assignment.getCourse().getId())
                .courseTitle(assignment.getCourse().getTitle())
                .build();
    }
}
