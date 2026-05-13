package com.college.lms.dto.request;

import lombok.Data;

@Data
public class SubmissionRequest {
    // Student can submit text, a file URL, or both
    private String textContent;
    private String fileUrl;
    private String fileName;
}
