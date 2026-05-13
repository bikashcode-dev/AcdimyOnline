package com.college.lms.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Map;

@Data
public class QuizSubmitRequest {
    // Map of questionId -> student's answer ("A", "B", "C", or "D")
    @NotEmpty(message = "Answers cannot be empty")
    private Map<Long, String> answers;
}
