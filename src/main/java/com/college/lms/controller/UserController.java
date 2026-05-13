package com.college.lms.controller;

import com.college.lms.dto.request.EmailOtpRequest;
import com.college.lms.dto.request.LoginRequest;
import com.college.lms.dto.request.OtpLoginRequest;
import com.college.lms.dto.request.OtpVerifyRequest;
import com.college.lms.dto.request.RegisterRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.OtpChallengeResponse;
import com.college.lms.dto.response.UserResponse;
import com.college.lms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * POST /api/users/register     *  a new student or educator.

     * Body: { "name": "Alice", "email": "alice@example.com",
     *         "password": "secret", "role": "STUDENT" }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/register/request-otp")
    public ResponseEntity<ApiResponse<OtpChallengeResponse>> requestRegistrationOtp(
            @Valid @RequestBody RegisterRequest request) {
        OtpChallengeResponse response = userService.requestRegistrationOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Registration OTP sent successfully", response));
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<ApiResponse<UserResponse>> verifyRegistrationOtp(
            @Valid @RequestBody OtpVerifyRequest request) {
        UserResponse response = userService.verifyRegistrationOtp(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully", response));
    }

    /**
     * POST /api/users/login
     * Login and receive user profile (no JWT — simple session-less login for college project).
     *
     * Body: { "email": "alice@example.com", "password": "secret" }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        UserResponse response = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/login/request-otp")
    public ResponseEntity<ApiResponse<OtpChallengeResponse>> requestLoginOtp(
            @Valid @RequestBody OtpLoginRequest request) {
        OtpChallengeResponse response = userService.requestLoginOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", response));
    }

    @PostMapping("/login/request-email-otp")
    public ResponseEntity<ApiResponse<OtpChallengeResponse>> requestEmailLoginOtp(
            @Valid @RequestBody EmailOtpRequest request) {
        OtpChallengeResponse response = userService.requestEmailLoginOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Login OTP sent successfully", response));
    }

    @PostMapping("/login/verify-otp")
    public ResponseEntity<ApiResponse<UserResponse>> verifyLoginOtp(
            @Valid @RequestBody OtpVerifyRequest request) {
        UserResponse response = userService.verifyLoginOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully", response));
    }

    /**
     * GET /api/users/{id}
     * Get a user's profile by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@PathVariable Long id) {
        UserResponse response = userService.getProfile(id);
        return ResponseEntity.ok(ApiResponse.success("User profile fetched", response));
    }
}
