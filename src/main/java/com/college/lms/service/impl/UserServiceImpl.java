package com.college.lms.service.impl;

import com.college.lms.dto.request.EmailOtpRequest;
import com.college.lms.dto.request.LoginRequest;
import com.college.lms.dto.request.OtpLoginRequest;
import com.college.lms.dto.request.OtpVerifyRequest;
import com.college.lms.dto.request.RegisterRequest;
import com.college.lms.dto.response.OtpChallengeResponse;
import com.college.lms.dto.response.UserResponse;
import com.college.lms.entity.PendingRegistration;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.PendingRegistrationRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.AuthTokenService;
import com.college.lms.service.OtpDeliveryService;
import com.college.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRegistrationRepository;
    private final OtpDeliveryService otpDeliveryService;
    private final AuthTokenService authTokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email already registered: " + normalizedEmail);
        }

        User user = User.builder()
                .name(request.getName())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User saved = userRepository.save(user);
        return UserResponse.from(saved, authTokenService.issueToken(saved));
    }

    @Override
    public OtpChallengeResponse requestRegistrationOtp(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email already registered: " + normalizedEmail);
        }

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);

        PendingRegistration pendingRegistration = pendingRegistrationRepository.findByEmail(normalizedEmail)
                .orElse(PendingRegistration.builder().email(normalizedEmail).createdAt(LocalDateTime.now()).build());
        pendingRegistration.setName(request.getName());
        pendingRegistration.setPassword(passwordEncoder.encode(request.getPassword()));
        pendingRegistration.setRole(request.getRole());
        pendingRegistration.setOtp(otp);
        pendingRegistration.setOtpExpiresAt(expiresAt);
        pendingRegistrationRepository.save(pendingRegistration);

        otpDeliveryService.sendLoginOtp(normalizedEmail, request.getName(), otp);
        return buildOtpChallenge(normalizedEmail, expiresAt);
    }

    @Override
    public UserResponse verifyRegistrationOtp(OtpVerifyRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        String normalizedOtp = normalizeOtp(request.getOtp());

        PendingRegistration pendingRegistration = pendingRegistrationRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("No pending registration found for this email"));

        if (pendingRegistration.getOtpExpiresAt().isBefore(LocalDateTime.now())) {
            pendingRegistrationRepository.delete(pendingRegistration);
            throw new BadRequestException("Registration OTP expired. Please request a new one");
        }

        if (!pendingRegistration.getOtp().equals(normalizedOtp)) {
            throw new BadRequestException("Invalid OTP");
        }

        if (userRepository.existsByEmail(pendingRegistration.getEmail())) {
            pendingRegistrationRepository.delete(pendingRegistration);
            throw new BadRequestException("Email already registered: " + pendingRegistration.getEmail());
        }

        User user = User.builder()
                .name(pendingRegistration.getName())
                .email(pendingRegistration.getEmail())
                .password(pendingRegistration.getPassword())
                .role(pendingRegistration.getRole())
                .build();

        User saved = userRepository.save(user);
        pendingRegistrationRepository.delete(pendingRegistration);
        return UserResponse.from(saved, authTokenService.issueToken(saved));
    }

    @Override
    public UserResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordMatches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        migratePasswordIfLegacy(user, request.getPassword());

        return UserResponse.from(user, authTokenService.issueToken(user));
    }

    @Override
    public OtpChallengeResponse requestLoginOtp(OtpLoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordMatches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }
        migratePasswordIfLegacy(user, request.getPassword());

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);
        user.setLoginOtp(otp);
        user.setLoginOtpExpiresAt(expiresAt);
        userRepository.save(user);

        otpDeliveryService.sendLoginOtp(user.getEmail(), user.getName(), otp);
        return buildOtpChallenge(user.getEmail(), expiresAt);
    }

    @Override
    public OtpChallengeResponse requestEmailLoginOtp(EmailOtpRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("No account found for this email"));

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);
        user.setLoginOtp(otp);
        user.setLoginOtpExpiresAt(expiresAt);
        userRepository.save(user);

        otpDeliveryService.sendLoginOtp(user.getEmail(), user.getName(), otp);
        return buildOtpChallenge(user.getEmail(), expiresAt);
    }

    @Override
    public UserResponse verifyLoginOtp(OtpVerifyRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        String normalizedOtp = normalizeOtp(request.getOtp());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid OTP request"));

        if (user.getLoginOtp() == null || user.getLoginOtpExpiresAt() == null) {
            throw new BadRequestException("OTP not requested yet");
        }

        if (user.getLoginOtpExpiresAt().isBefore(LocalDateTime.now())) {
            clearOtp(user);
            userRepository.save(user);
            throw new BadRequestException("OTP expired. Please request a new one");
        }

        if (!user.getLoginOtp().equals(normalizedOtp)) {
            throw new BadRequestException("Invalid OTP");
        }

        clearOtp(user);
        userRepository.save(user);
        return UserResponse.from(user, authTokenService.issueToken(user));
    }

    @Override
    public UserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return UserResponse.from(user);
    }

    private String generateOtp() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
    }

    private OtpChallengeResponse buildOtpChallenge(String email, LocalDateTime expiresAt) {
        return OtpChallengeResponse.builder()
                .email(email)
                .maskedEmail(maskEmail(email))
                .expiresAt(expiresAt)
                .deliveryMode("EMAIL")
                .otpPreview(null)
                .build();
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return email;
        }

        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (local.length() <= 2) {
            return local.charAt(0) + "*" + domain;
        }

        return local.charAt(0) + "*".repeat(local.length() - 2) + local.charAt(local.length() - 1) + domain;
    }

    private void clearOtp(User user) {
        user.setLoginOtp(null);
        user.setLoginOtpExpiresAt(null);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeOtp(String otp) {
        return otp == null ? null : otp.replaceAll("\\D", "");
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        return storedPassword.equals(rawPassword);
    }

    private void migratePasswordIfLegacy(User user, String rawPassword) {
        String storedPassword = user.getPassword();
        if (storedPassword != null && !storedPassword.startsWith("$2")) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
        }
    }
}
