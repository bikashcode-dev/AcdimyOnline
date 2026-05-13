package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentRequest {

    @NotBlank(message = "Assignment title is required")
    private String title;

    private String description;

    private String resourceFileUrl;

    private String resourceFileName;

    private LocalDateTime dueDate;
}
