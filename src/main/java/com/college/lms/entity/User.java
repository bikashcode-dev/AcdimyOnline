package com.college.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // STUDENT or EDUCATOR

    @Column(length = 6)
    private String loginOtp;

    private LocalDateTime loginOtpExpiresAt;

    // Courses created by this educator
    @OneToMany(mappedBy = "educator", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Course> createdCourses = new ArrayList<>();

    // Courses enrolled by this student
    @ManyToMany(mappedBy = "enrolledStudents")
    @Builder.Default
    private List<Course> enrolledCourses = new ArrayList<>();

    public enum Role {
        STUDENT, EDUCATOR, ADMIN
    }
}
