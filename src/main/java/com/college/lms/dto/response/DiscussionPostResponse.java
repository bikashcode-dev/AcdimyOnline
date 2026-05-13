package com.college.lms.dto.response;

import com.college.lms.entity.DiscussionPost;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionPostResponse {
    private Long id;
    private String message;
    private LocalDateTime createdAt;
    private Long courseId;
    private Long parentId;
    private String authorName;
    private String authorRole;

    public static DiscussionPostResponse from(DiscussionPost post) {
        return DiscussionPostResponse.builder()
                .id(post.getId())
                .message(post.getMessage())
                .createdAt(post.getCreatedAt())
                .courseId(post.getCourse().getId())
                .parentId(post.getParent() == null ? null : post.getParent().getId())
                .authorName(post.getAuthor().getName())
                .authorRole(post.getAuthor().getRole().name())
                .build();
    }
}
