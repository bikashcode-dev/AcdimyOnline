package com.college.lms.service;

import com.college.lms.dto.request.LectureRequest;
import com.college.lms.dto.response.LectureResponse;

import java.util.List;

public interface LectureService {
    LectureResponse addLecture(Long educatorId, Long courseId, LectureRequest request);
    LectureResponse updateLecture(Long educatorId, Long lectureId, LectureRequest request);
    void deleteLecture(Long educatorId, Long lectureId);
    List<LectureResponse> getLecturesByCourse(Long courseId);
    LectureResponse getLectureById(Long lectureId);
    void markLectureComplete(Long studentId, Long lectureId);
}
