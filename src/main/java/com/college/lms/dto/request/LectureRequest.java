package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LectureRequest {

    @NotBlank(message = "Lecture title is required")
    private String title;

    @NotBlank(message = "Video URL is required")
    private String videoUrl;

    private String description;

    @NotNull(message = "Order number is required")
    private Integer orderNumber;
}
