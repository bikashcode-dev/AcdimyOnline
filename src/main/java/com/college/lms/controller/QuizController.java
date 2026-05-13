package com.college.lms.controller;

import com.college.lms.dto.request.QuizRequest;
import com.college.lms.dto.request.QuizSubmitRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.QuizResponse;
import com.college.lms.dto.response.QuizResultResponse;
import com.college.lms.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    /**
     * GET /api/quizzes/course/{courseId}
     * Get all quizzes for a course (questions shown WITHOUT correct answers).
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> getQuizzesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Quizzes fetched",
                quizService.getQuizzesByCourse(courseId)));
    }

    /**
     * GET /api/quizzes/{id}
     * Get a single quiz (questions WITHOUT correct answers).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> getQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Quiz fetched",
                quizService.getQuizById(id)));
    }

    /**
     * POST /api/quizzes/course/{courseId}?educatorId=1
     * Educator creates an MCQ quiz with questions.
     *
     * Body:
     * {
     *   "title": "Java Quiz 1",
     *   "questions": [
     *     {
     *       "questionText": "What is JVM?",
     *       "optionA": "Java Virtual Machine",
     *       "optionB": "Java Visual Mode",
     *       "optionC": "Java Version Manager",
     *       "optionD": "None of the above",
     *       "correctAnswer": "A"
     *     }
     *   ]
     * }
     */
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(
            @PathVariable Long courseId,
            @RequestParam Long educatorId,
            @Valid @RequestBody QuizRequest request) {
        QuizResponse response = quizService.createQuiz(educatorId, courseId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz created", response));
    }

    /**
     * DELETE /api/quizzes/{id}?educatorId=1
     * Educator deletes a quiz.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        quizService.deleteQuiz(educatorId, id);
        return ResponseEntity.ok(ApiResponse.success("Quiz deleted"));
    }

    /**
     * POST /api/quizzes/{id}/submit?studentId=2
     * Student submits answers — score is calculated automatically.
     *
     * Body: { "answers": { "1": "A", "2": "C", "3": "B" } }
     *   where key = questionId, value = selected option ("A"/"B"/"C"/"D")
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<QuizResultResponse>> submitQuiz(
            @PathVariable Long id,
            @RequestParam Long studentId,
            @Valid @RequestBody QuizSubmitRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Quiz submitted",
                quizService.submitQuiz(studentId, id, request)));
    }
}
