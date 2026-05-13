package com.college.lms.service.impl;

import com.college.lms.dto.response.ProgressResponse;
import com.college.lms.entity.Course;
import com.college.lms.entity.Lecture;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.LectureRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LectureRepository lectureRepository;

    @Override
    public ProgressResponse getCourseProgress(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != User.Role.STUDENT) {
            throw new BadRequestException("Progress tracking is only for students");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        boolean isEnrolled = course.getEnrolledStudents().contains(student);
        if (!isEnrolled) {
            throw new BadRequestException("You are not enrolled in this course");
        }

        // Count total lectures in the course
        List<Lecture> allLectures = lectureRepository.findByCourseIdOrderByOrderNumber(courseId);
        int total = allLectures.size();

        // Count how many lectures this student has completed
        long completed = allLectures.stream()
                .filter(lecture -> lecture.getCompletedByStudents().contains(student))
                .count();

        double percentage = total > 0 ? ((double) completed / total) * 100 : 0;

        return ProgressResponse.builder()
                .courseId(courseId)
                .courseTitle(course.getTitle())
                .completedLectures((int) completed)
                .totalLectures(total)
                .progressPercentage(Math.round(percentage * 100.0) / 100.0)
                .build();
    }
}
