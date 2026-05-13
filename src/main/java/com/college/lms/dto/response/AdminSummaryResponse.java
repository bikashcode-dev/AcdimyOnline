package com.college.lms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminSummaryResponse {
    private long users;
    private long students;
    private long educators;
    private long admins;
    private long courses;
    private long assignments;
    private long quizzes;
}
