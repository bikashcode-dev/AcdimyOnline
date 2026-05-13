package com.college.lms.controller;

import com.college.lms.dto.request.DiscussionPostRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.DiscussionPostResponse;
import com.college.lms.entity.Course;
import com.college.lms.entity.DiscussionPost;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.DiscussionPostRepository;
import com.college.lms.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discussions")
@RequiredArgsConstructor
public class DiscussionController {

    private final DiscussionPostRepository discussionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<DiscussionPostResponse>>> getCourseDiscussion(@PathVariable Long courseId) {
        List<DiscussionPostResponse> posts = discussionRepository.findByCourseIdOrderByCreatedAtAsc(courseId).stream()
                .map(DiscussionPostResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Discussion fetched", posts));
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<DiscussionPostResponse>> createPost(
            @PathVariable Long courseId,
            @RequestParam Long authorId,
            @Valid @RequestBody DiscussionPostRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + authorId));

        boolean canPost = author.getRole() == User.Role.ADMIN
                || course.getEducator().getId().equals(authorId)
                || course.getEnrolledStudents().contains(author);
        if (!canPost) {
            throw new BadRequestException("You must be enrolled in this course to post");
        }

        DiscussionPost parent = null;
        if (request.getParentId() != null) {
            parent = discussionRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent post not found"));
        }

        DiscussionPost post = DiscussionPost.builder()
                .message(request.getMessage())
                .course(course)
                .author(author)
                .parent(parent)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Post added", DiscussionPostResponse.from(discussionRepository.save(post))));
    }
}
