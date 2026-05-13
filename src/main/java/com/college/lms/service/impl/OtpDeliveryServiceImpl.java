package com.college.lms.service.impl;

import com.college.lms.service.OtpDeliveryService;
import com.college.lms.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OtpDeliveryServiceImpl implements OtpDeliveryService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Override
    public boolean sendLoginOtp(String email, String name, String otp) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            throw new BadRequestException("OTP mail service is not configured");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("EduFlow LMS Login OTP");
            message.setText(
                    "Hello " + name + ",\n\n" +
                    "Your EduFlow LMS login OTP is: " + otp + "\n" +
                    "This OTP will expire in 5 minutes.\n\n" +
                    "If you did not request this login, you can ignore this email."
            );
            mailSender.send(message);
            return true;
        } catch (Exception exception) {
            log.warn("Failed to send OTP mail to {}: {}", email, exception.getMessage());
            throw new BadRequestException("Failed to send OTP email. Please check mail configuration");
        }
    }
}
