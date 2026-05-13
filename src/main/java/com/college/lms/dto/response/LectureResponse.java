package com.college.lms.dto.response;

import com.college.lms.entity.Lecture;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectureResponse {
    private Long id;
    private String title;
    private String videoUrl;
    private String description;
    private int orderNumber;
    private Long courseId;

    public static LectureResponse from(Lecture lecture) {
        return LectureResponse.builder()
                .id(lecture.getId())
                .title(lecture.getTitle())
                .videoUrl(lecture.getVideoUrl())
                .description(lecture.getDescription())
                .orderNumber(lecture.getOrderNumber())
                .courseId(lecture.getCourse().getId())
                .build();
    }
}
