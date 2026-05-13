package com.college.lms.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GradeSubmissionRequest {

    @Min(value = 0, message = "Grade cannot be negative")
    @Max(value = 100, message = "Grade cannot be above 100")
    private Integer grade;

    private String feedback;
}
