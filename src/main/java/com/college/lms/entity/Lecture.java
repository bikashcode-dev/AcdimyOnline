package com.college.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lectures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lecture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String videoUrl;

    private String description;

    private int orderNumber; // Order of lecture in course

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // Track which students completed this lecture
    @ManyToMany
    @JoinTable(
        name = "lecture_completions",
        joinColumns = @JoinColumn(name = "lecture_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private List<User> completedByStudents = new ArrayList<>();
}
