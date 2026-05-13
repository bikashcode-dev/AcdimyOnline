package com.college.lms.service;

import com.college.lms.dto.request.CourseRequest;
import com.college.lms.dto.response.CourseResponse;

import java.util.List;

public interface CourseService {
    CourseResponse createCourse(Long educatorId, CourseRequest request);
    CourseResponse updateCourse(Long educatorId, Long courseId, CourseRequest request);
    void deleteCourse(Long educatorId, Long courseId);
    List<CourseResponse> getAllCourses();
    CourseResponse getCourseById(Long courseId);
    List<CourseResponse> getCoursesByEducator(Long educatorId);
    CourseResponse enrollStudent(Long studentId, Long courseId);
    List<CourseResponse> getEnrolledCourses(Long studentId);
}
