package com.college.lms.service;

import com.college.lms.entity.User;

public interface AuthTokenService {

    String issueToken(User user);
}
