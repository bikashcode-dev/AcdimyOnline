package com.college.lms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistResponse {
    private String reply;
    private String suggestedTitle;
    private String suggestedDescription;
    private String suggestedText;
}
