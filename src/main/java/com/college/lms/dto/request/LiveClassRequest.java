package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LiveClassRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Subject name is required")
    private String subject;

    @NotBlank(message = "Live URL is required")
    private String liveUrl;
}
