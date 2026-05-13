package com.college.lms.service;

public interface OtpDeliveryService {

    boolean sendLoginOtp(String email, String name, String otp);
}
