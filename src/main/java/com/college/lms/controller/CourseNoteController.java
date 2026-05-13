package com.college.lms.controller;

import com.college.lms.dto.request.CourseNoteRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.CourseNoteResponse;
import com.college.lms.entity.Course;
import com.college.lms.entity.CourseNote;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.CourseNoteRepository;
import com.college.lms.repository.CourseRepository;
import com.college.lms.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class CourseNoteController {

    private final CourseNoteRepository noteRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<CourseNoteResponse>>> getCourseNotes(@PathVariable Long courseId) {
        List<CourseNoteResponse> notes = noteRepository.findByCourseIdOrderByCreatedAtDesc(courseId).stream()
                .map(CourseNoteResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Notes fetched", notes));
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<CourseNoteResponse>> createNote(
            @PathVariable Long courseId,
            @RequestParam Long educatorId,
            @Valid @RequestBody CourseNoteRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        User educator = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (educator.getRole() != User.Role.EDUCATOR || !course.getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("Only the course educator can add notes");
        }

        CourseNote note = CourseNote.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .fileUrl(request.getFileUrl())
                .fileName(request.getFileName())
                .course(course)
                .educator(educator)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Note added", CourseNoteResponse.from(noteRepository.save(note))));
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<ApiResponse<Void>> deleteNote(@PathVariable Long noteId, @RequestParam Long educatorId) {
        CourseNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + noteId));
        if (!note.getCourse().getEducator().getId().equals(educatorId)) {
            throw new BadRequestException("Only the course educator can delete this note");
        }
        noteRepository.delete(note);
        return ResponseEntity.ok(ApiResponse.success("Note deleted"));
    }
}
