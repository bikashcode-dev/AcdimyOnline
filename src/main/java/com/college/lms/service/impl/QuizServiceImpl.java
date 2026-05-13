package com.college.lms.service.impl;

import com.college.lms.dto.request.QuizRequest;
import com.college.lms.dto.request.QuizSubmitRequest;
import com.college.lms.dto.response.QuizResponse;
import com.college.lms.dto.response.QuizResultResponse;
import com.college.lms.entity.*;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.*;
import com.college.lms.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public QuizResponse createQuiz(Long educatorId, Long courseId, QuizRequest request) {
        Course course = getCourseOwnedByEducator(educatorId, courseId);

        // Build the quiz
        Quiz quiz = Quiz.builder()
                .title(request.getTitle())
                .course(course)
                .build();

        Quiz savedQuiz = quizRepository.save(quiz);

        // Build and save each question
        List<QuizQuestion> questions = request.getQuestions().stream()
                .map(q -> QuizQuestion.builder()
                        .questionText(q.getQuestionText())
                        .optionA(q.getOptionA())
                        .optionB(q.getOptionB())
                        .optionC(q.getOptionC())
                        .optionD(q.getOptionD())
                        .correctAnswer(q.getCorrectAnswer())
                        .quiz(savedQuiz)
                        .build())
                .collect(Collectors.toList());

        questionRepository.saveAll(questions);
        savedQuiz.setQuestions(questions);

        return QuizResponse.from(savedQuiz);
    }

    @Override
    public void deleteQuiz(Long educatorId, Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));
        if (!quiz.getCourse().getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this quiz");
        }
        quizRepository.delete(quiz);
    }

    @Override
    public List<QuizResponse> getQuizzesByCourse(Long courseId) {
        return quizRepository.findByCourseId(courseId).stream()
                .map(QuizResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public QuizResponse getQuizById(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));
        return QuizResponse.from(quiz);
    }

    @Override
    public QuizResultResponse submitQuiz(Long studentId, Long quizId, QuizSubmitRequest request) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != User.Role.STUDENT) {
            throw new BadRequestException("Only students can submit quizzes");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));

        // Ensure student is enrolled in the course
        boolean isEnrolled = quiz.getCourse().getEnrolledStudents().contains(student);
        if (!isEnrolled) {
            throw new BadRequestException("You must be enrolled in the course to attempt this quiz");
        }

        // Auto-grade: compare student answers to correct answers
        List<QuizQuestion> questions = questionRepository.findByQuizId(quizId);
        Map<Long, String> studentAnswers = request.getAnswers();

        int score = 0;
        for (QuizQuestion question : questions) {
            String studentAnswer = studentAnswers.get(question.getId());
            if (question.getCorrectAnswer().equals(studentAnswer)) {
                score++;
            }
        }

        int total = questions.size();
        double percentage = total > 0 ? ((double) score / total) * 100 : 0;

        // Save the attempt
        QuizAttempt attempt = QuizAttempt.builder()
                .quiz(quiz)
                .student(student)
                .score(score)
                .totalQuestions(total)
                .build();

        attemptRepository.save(attempt);

        return QuizResultResponse.builder()
                .quizId(quizId)
                .quizTitle(quiz.getTitle())
                .score(score)
                .totalQuestions(total)
                .percentage(Math.round(percentage * 100.0) / 100.0)
                .build();
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private Course getCourseOwnedByEducator(Long educatorId, Long courseId) {
        User educator = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (educator.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can manage quizzes");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        if (!course.getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("You are not the owner of this course");
        }
        return course;
    }
}
