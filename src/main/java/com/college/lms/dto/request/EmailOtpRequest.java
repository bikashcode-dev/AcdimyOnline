package com.college.lms.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailOtpRequest {

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;
}
