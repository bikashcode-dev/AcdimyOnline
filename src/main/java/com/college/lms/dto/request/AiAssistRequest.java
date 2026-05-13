package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiAssistRequest {

    @NotBlank(message = "Mode is required")
    private String mode;

    @NotBlank(message = "Prompt is required")
    private String prompt;

    private String topic;
    private String target;
    private String currentTitle;
    private String currentDescription;
    private String currentText;
    private String audience;
}
