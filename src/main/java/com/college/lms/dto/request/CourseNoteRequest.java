package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseNoteRequest {
    @NotBlank(message = "Note title is required")
    private String title;
    private String description;
    private String fileUrl;
    private String fileName;
}
