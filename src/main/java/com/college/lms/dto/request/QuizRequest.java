package com.college.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class QuizRequest {

    @NotBlank(message = "Quiz title is required")
    private String title;

    @NotEmpty(message = "At least one question is required")
    private List<QuizQuestionRequest> questions;
}
