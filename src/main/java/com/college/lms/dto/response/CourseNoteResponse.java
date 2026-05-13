package com.college.lms.dto.response;

import com.college.lms.entity.CourseNote;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseNoteResponse {
    private Long id;
    private String title;
    private String description;
    private String fileUrl;
    private String fileName;
    private LocalDateTime createdAt;
    private Long courseId;
    private String educatorName;

    public static CourseNoteResponse from(CourseNote note) {
        return CourseNoteResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .description(note.getDescription())
                .fileUrl(note.getFileUrl())
                .fileName(note.getFileName())
                .createdAt(note.getCreatedAt())
                .courseId(note.getCourse().getId())
                .educatorName(note.getEducator().getName())
                .build();
    }
}
