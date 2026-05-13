package com.college.lms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpChallengeResponse {
    private String email;
    private String maskedEmail;
    private LocalDateTime expiresAt;
    private String deliveryMode;
    private String otpPreview;
}
