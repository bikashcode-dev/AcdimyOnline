package com.college.lms.service.impl;

import com.college.lms.dto.request.LectureRequest;
import com.college.lms.dto.response.LectureResponse;
import com.college.lms.entity.Course;
import com.college.lms.entity.Lecture;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.LectureRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.LectureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LectureServiceImpl implements LectureService {

    private final LectureRepository lectureRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public LectureResponse addLecture(Long educatorId, Long courseId, LectureRequest request) {
        Course course = getCourseOwnedByEducator(educatorId, courseId);

        Lecture lecture = Lecture.builder()
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                .description(request.getDescription())
                .orderNumber(request.getOrderNumber())
                .course(course)
                .build();

        return LectureResponse.from(lectureRepository.save(lecture));
    }

    @Override
    public LectureResponse updateLecture(Long educatorId, Long lectureId, LectureRequest request) {
        Lecture lecture = getLectureOwnedByEducator(educatorId, lectureId);
        lecture.setTitle(request.getTitle());
        lecture.setVideoUrl(request.getVideoUrl());
        lecture.setDescription(request.getDescription());
        lecture.setOrderNumber(request.getOrderNumber());
        return LectureResponse.from(lectureRepository.save(lecture));
    }

    @Override
    public void deleteLecture(Long educatorId, Long lectureId) {
        Lecture lecture = getLectureOwnedByEducator(educatorId, lectureId);
        lectureRepository.delete(lecture);
    }

    @Override
    public List<LectureResponse> getLecturesByCourse(Long courseId) {
        return lectureRepository.findByCourseIdOrderByOrderNumber(courseId).stream()
                .map(LectureResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public LectureResponse getLectureById(Long lectureId) {
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture not found with id: " + lectureId));
        return LectureResponse.from(lecture);
    }

    @Override
    public void markLectureComplete(Long studentId, Long lectureId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != User.Role.STUDENT) {
            throw new BadRequestException("Only students can mark lectures as complete");
        }

        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture not found with id: " + lectureId));

        // Avoid duplicate completions
        if (!lecture.getCompletedByStudents().contains(student)) {
            lecture.getCompletedByStudents().add(student);
            lectureRepository.save(lecture);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Course getCourseOwnedByEducator(Long educatorId, Long courseId) {
        User educator = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (educator.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can manage lectures");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        if (!course.getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this course");
        }
        return course;
    }

    private Lecture getLectureOwnedByEducator(Long educatorId, Long lectureId) {
        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new ResourceNotFoundException("Lecture not found with id: " + lectureId));
        if (!lecture.getCourse().getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this lecture's course");
        }
        return lecture;
    }
}
