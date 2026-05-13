package com.college.lms.controller;

import com.college.lms.dto.response.*;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AdminSummaryResponse>> summary(@RequestParam Long adminId) {
        requireAdmin(adminId);
        List<User> users = userRepository.findAll();
        AdminSummaryResponse response = AdminSummaryResponse.builder()
                .users(users.size())
                .students(users.stream().filter(user -> user.getRole() == User.Role.STUDENT).count())
                .educators(users.stream().filter(user -> user.getRole() == User.Role.EDUCATOR).count())
                .admins(users.stream().filter(user -> user.getRole() == User.Role.ADMIN).count())
                .courses(courseRepository.count())
                .assignments(assignmentRepository.count())
                .quizzes(quizRepository.count())
                .build();
        return ResponseEntity.ok(ApiResponse.success("Admin summary fetched", response));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> users(@RequestParam Long adminId) {
        requireAdmin(adminId);
        return ResponseEntity.ok(ApiResponse.success("Users fetched",
                userRepository.findAll().stream().map(UserResponse::from).toList()));
    }

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> courses(@RequestParam Long adminId) {
        requireAdmin(adminId);
        return ResponseEntity.ok(ApiResponse.success("Courses fetched",
                courseRepository.findAll().stream().map(CourseResponse::from).toList()));
    }

    private void requireAdmin(Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new BadRequestException("Admin user not found"));
        if (admin.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("Only admins can access this endpoint");
        }
    }
}
