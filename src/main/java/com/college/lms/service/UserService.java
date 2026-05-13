package com.college.lms.service;

import com.college.lms.dto.request.EmailOtpRequest;
import com.college.lms.dto.request.LoginRequest;
import com.college.lms.dto.request.OtpLoginRequest;
import com.college.lms.dto.request.OtpVerifyRequest;
import com.college.lms.dto.request.RegisterRequest;
import com.college.lms.dto.response.OtpChallengeResponse;
import com.college.lms.dto.response.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    OtpChallengeResponse requestRegistrationOtp(RegisterRequest request);

    UserResponse verifyRegistrationOtp(OtpVerifyRequest request);

    UserResponse login(LoginRequest request);

    OtpChallengeResponse requestLoginOtp(OtpLoginRequest request);

    OtpChallengeResponse requestEmailLoginOtp(EmailOtpRequest request);

    UserResponse verifyLoginOtp(OtpVerifyRequest request);

    UserResponse getProfile(Long userId);
}
