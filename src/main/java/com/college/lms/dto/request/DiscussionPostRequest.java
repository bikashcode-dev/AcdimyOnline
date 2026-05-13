package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiscussionPostRequest {
    @NotBlank(message = "Message is required")
    private String message;
    private Long parentId;
}
