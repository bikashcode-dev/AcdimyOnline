package com.college.lms.service.impl;

import com.college.lms.dto.request.CourseRequest;
import com.college.lms.dto.response.CourseResponse;
import com.college.lms.entity.Course;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public CourseResponse createCourse(Long educatorId, CourseRequest request) {
        User educator = getEducator(educatorId);

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .educator(educator)
                .build();

        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    @Override
    public CourseResponse updateCourse(Long educatorId, Long courseId, CourseRequest request) {
        Course course = getCourseOwnedByEducator(educatorId, courseId);
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    @Override
    public void deleteCourse(Long educatorId, Long courseId) {
        Course course = getCourseOwnedByEducator(educatorId, courseId);
        courseRepository.delete(course);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(CourseResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public CourseResponse getCourseById(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        return CourseResponse.from(course);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CourseResponse> getCoursesByEducator(Long educatorId) {
        User educator = getEducator(educatorId);
        return courseRepository.findByEducator(educator).stream()
                .map(CourseResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public CourseResponse enrollStudent(Long studentId, Long courseId) {
        User student = getStudent(studentId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        // Prevent duplicate enrollment
        if (course.getEnrolledStudents().contains(student)) {
            throw new BadRequestException("Student is already enrolled in this course");
        }

        course.getEnrolledStudents().add(student);
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    @Override
    public List<CourseResponse> getEnrolledCourses(Long studentId) {
        User student = getStudent(studentId);
        return courseRepository.findByEnrolledStudentsContaining(student).stream()
                .map(CourseResponse::from)
                .collect(Collectors.toList());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private User getEducator(Long educatorId) {
        User user = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (user.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can perform this action");
        }
        return user;
    }

    private User getStudent(Long studentId) {
        User user = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));
        if (user.getRole() != User.Role.STUDENT) {
            throw new BadRequestException("Only students can perform this action");
        }
        return user;
    }

    private Course getCourseOwnedByEducator(Long educatorId, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        if (!course.getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this course");
        }
        return course;
    }
}
