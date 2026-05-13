package com.college.lms.dto.response;

import com.college.lms.entity.Course;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String educatorName;
    private Long educatorId;
    private int totalLectures;
    private int enrolledStudents;

    public static CourseResponse from(Course course) {
        List<?> lectures = course.getLectures();
        List<?> enrolledStudents = course.getEnrolledStudents();

        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .educatorName(course.getEducator().getName())
                .educatorId(course.getEducator().getId())
                .totalLectures(lectures == null ? 0 : lectures.size())
                .enrolledStudents(enrolledStudents == null ? 0 : enrolledStudents.size())
                .build();
    }
}
