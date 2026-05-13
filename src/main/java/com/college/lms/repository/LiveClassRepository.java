package com.college.lms.repository;

import com.college.lms.entity.LiveClass;
import com.college.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {
    List<LiveClass> findByIsLiveTrueOrderByCreatedAtDesc();
    Optional<LiveClass> findByTeacherAndIsLiveTrue(User teacher);
}
