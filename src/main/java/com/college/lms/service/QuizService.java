package com.college.lms.service;

import com.college.lms.dto.request.QuizRequest;
import com.college.lms.dto.request.QuizSubmitRequest;
import com.college.lms.dto.response.QuizResponse;
import com.college.lms.dto.response.QuizResultResponse;

import java.util.List;

public interface QuizService {
    QuizResponse createQuiz(Long educatorId, Long courseId, QuizRequest request);
    void deleteQuiz(Long educatorId, Long quizId);
    List<QuizResponse> getQuizzesByCourse(Long courseId);
    QuizResponse getQuizById(Long quizId);
    QuizResultResponse submitQuiz(Long studentId, Long quizId, QuizSubmitRequest request);
}
