package com.college.lms.dto.response;

import com.college.lms.entity.LiveClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiveClassResponse {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private String title;
    private String description;
    private String subject;
    private String liveUrl;
    private boolean isLive;
    private LocalDateTime createdAt;

    public static LiveClassResponse from(LiveClass liveClass) {
        return LiveClassResponse.builder()
                .id(liveClass.getId())
                .teacherId(liveClass.getTeacher().getId())
                .teacherName(liveClass.getTeacherName())
                .title(liveClass.getTitle())
                .description(liveClass.getDescription())
                .subject(liveClass.getSubject())
                .liveUrl(liveClass.getLiveUrl())
                .isLive(liveClass.isLive())
                .createdAt(liveClass.getCreatedAt())
                .build();
    }
}
