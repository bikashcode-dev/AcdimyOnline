package com.college.lms.repository;

import com.college.lms.entity.Lecture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LectureRepository extends JpaRepository<Lecture, Long> {
    List<Lecture> findByCourseIdOrderByOrderNumber(Long courseId);
    long countByCourseId(Long courseId);
}
