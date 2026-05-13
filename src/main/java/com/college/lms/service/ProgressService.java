package com.college.lms.service;

import com.college.lms.dto.response.ProgressResponse;

public interface ProgressService {
    ProgressResponse getCourseProgress(Long studentId, Long courseId);
}
